package com.dungeonarena.entity;

import com.dungeonarena.combat.DamageCalculator;
import com.dungeonarena.combat.DamageResult;
import com.dungeonarena.combat.RandomGenerator;
import com.dungeonarena.core.BattleContext;
import com.dungeonarena.exception.InsufficientManaException;
import com.dungeonarena.exception.SkillOnCooldownException;
import com.dungeonarena.skill.ActionResult;
import com.dungeonarena.skill.CannonBarrageSkill;
import com.dungeonarena.skill.FireballSkill;
import com.dungeonarena.skill.SlashSkill;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

/**
 * Pengujian unit eksekusi skill, mana, cooldown array primitif, dan dependency attack (T08–T10).
 * [KONSEP] Bagian 5 – Pengujian custom checked exception dan transisi cooldown berpola 3A.
 */
@ExtendWith(MockitoExtension.class)
class HeroSkillTest {

    @Mock
    private RandomGenerator rng;

    @Test
    @DisplayName("T08: Mana kurang (8 vs butuh 15) melempar InsufficientManaException dan mana tidak berubah")
    void castSkill_whenManaInsufficient_throwsExceptionAndPreservesMana() {
        // Arrange
        Hero aria = new Hero("Aria", HeroClass.MAGE, 70, 10, 2, 12, 60);
        aria.consumeMana(52); // tersisa 8 mana
        aria.addSkill(new FireballSkill()); // butuh 15 mana, CD 2
        Goblin goblin = new Goblin(30);
        BattleContext ctx = new BattleContext(aria, goblin, new DamageCalculator(rng));

        // Act
        InsufficientManaException ex = assertThrows(
                InsufficientManaException.class,
                () -> aria.castSkill(0, goblin, ctx));

        // Assert
        assertEquals(15, ex.getRequired());
        assertEquals(8, ex.getAvailable());
        assertEquals("Fireball", ex.getSkillName());
        assertEquals(8, aria.getMana());
        assertEquals(0, aria.getCooldown(0));
    }

    @Test
    @DisplayName("T09: Memakai skill 2x berturut saat cooldown aktif melempar SkillOnCooldownException")
    void castSkill_whenUsedConsecutivelyDuringCooldown_throwsSkillOnCooldownException() throws Exception {
        // Arrange
        when(rng.nextDouble()).thenReturn(0.90);
        Hero aria = new Hero("Aria", HeroClass.MAGE, 70, 10, 2, 12, 60);
        aria.addSkill(new FireballSkill()); // butuh 15 mana, CD 2
        Goblin goblin = new Goblin(100);
        BattleContext ctx = new BattleContext(aria, goblin, new DamageCalculator(rng));
        aria.castSkill(0, goblin, ctx);

        // Act
        SkillOnCooldownException ex = assertThrows(
                SkillOnCooldownException.class,
                () -> aria.castSkill(0, goblin, ctx));

        // Assert
        assertEquals(2, ex.getTurnsLeft());
        assertEquals(2, aria.getCooldown(0));
        assertEquals(45, aria.getMana());
    }

    @Test
    @DisplayName("T10: Setelah 2 ronde berlalu cooldown habis dan skill dapat dipakai lagi")
    void castSkill_afterCooldownExpires_canBeCastAgain() throws Exception {
        // Arrange
        when(rng.nextDouble()).thenReturn(0.90);
        Hero aria = new Hero("Aria", HeroClass.MAGE, 70, 10, 2, 12, 60);
        aria.addSkill(new FireballSkill()); // butuh 15 mana, CD 2
        Goblin goblin = new Goblin(100);
        BattleContext ctx = new BattleContext(aria, goblin, new DamageCalculator(rng));
        aria.castSkill(0, goblin, ctx);

        // Act
        aria.onRoundStart();
        aria.onRoundStart();
        ActionResult secondCast = aria.castSkill(0, goblin, ctx);

        // Assert
        assertEquals("Fireball", secondCast.skillName());
        assertEquals(30, aria.getMana());
        assertEquals(2, aria.getCooldown(0));
        assertTrue(secondCast.totalHpReduced() > 0);
    }

    @Test
    @DisplayName("Dependency: Hero.performAttack memakai DamageCalculator dari parameter untuk menyerang")
    void performAttack_usesDamageCalculatorParameterAndReducesTargetHp() {
        // Arrange
        when(rng.nextDouble()).thenReturn(0.90);
        Hero borin = new Hero("Borin", HeroClass.KNIGHT, 100, 12, 5, 10, 20);
        Goblin goblin = new Goblin(30); // defense 2
        DamageCalculator calculator = new DamageCalculator(rng);

        // Act
        DamageResult result = borin.performAttack(goblin, new SlashSkill(), calculator);

        // Assert
        assertEquals(18, result.amount());
        assertEquals(12, goblin.getCurrentHp());
    }

    @Test
    @DisplayName("SiegeMech memakai CannonBarrageSkill untuk menyerang semua musuh dan mengonsumsi fuel")
    void siegeMechCastSkill_cannonBarrage_hitsAllEnemiesAndConsumesFuel() throws Exception {
        // Arrange
        when(rng.nextDouble()).thenReturn(0.90);
        SiegeMech ironclad = new SiegeMech("Ironclad", 150, 10, 8, 6, 60, 4);
        ironclad.addSkill(new CannonBarrageSkill()); // 20 fuel, CD 2, ALL_ENEMIES
        Goblin goblin = new Goblin(40);
        SkeletonArcher skeleton = new SkeletonArcher(40);
        BattleContext ctx = new BattleContext(
                ironclad, List.of(goblin, skeleton), new DamageCalculator(rng));

        // Act
        ActionResult result = ironclad.castSkill(0, ctx);

        // Assert
        assertEquals(2, result.damageResults().size());
        assertEquals(40, ironclad.getFuel());
        assertEquals(2, ironclad.getCooldown(0));
        assertTrue(goblin.getCurrentHp() < 40);
        assertTrue(skeleton.getCurrentHp() < 40);
    }
}
