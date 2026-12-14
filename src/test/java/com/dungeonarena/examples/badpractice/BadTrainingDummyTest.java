package com.dungeonarena.examples.badpractice;

import com.dungeonarena.combat.DamageCalculator;
import com.dungeonarena.combat.RandomGenerator;
import com.dungeonarena.core.BattleContext;
import com.dungeonarena.effect.PoisonEffect;
import com.dungeonarena.entity.Combatant;
import com.dungeonarena.entity.Hero;
import com.dungeonarena.entity.HeroClass;
import com.dungeonarena.rule.DamageType;
import com.dungeonarena.skill.PoisonArrowSkill;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

/**
 * Pengujian bukti pelanggaran Liskov Substitution Principle (T34).
 * Test ini bertag {@code contoh-pelanggaran}: test justru LOLOS ketika
 * {@link BadTrainingDummy} gagal memenuhi kontrak {@link Combatant}.
 */
@Tag("contoh-pelanggaran")
@ExtendWith(MockitoExtension.class)
class BadTrainingDummyTest {

    @Mock
    private RandomGenerator rng;

    @Test
    @DisplayName("T34: Memberi racun ke BadTrainingDummy melempar UnsupportedOperationException (pelanggaran LSP)")
    void applyStatus_whenPoisoned_throwsUnsupportedOperationException() {
        // Arrange
        Combatant badDummy = new BadTrainingDummy(100);
        PoisonEffect poison = new PoisonEffect(5, 3);

        // Act & Assert
        UnsupportedOperationException ex = assertThrows(
                UnsupportedOperationException.class,
                () -> badDummy.applyStatus(poison)
        );
        assertEquals("Dummy tidak bisa diracun", ex.getMessage());
    }

    @Test
    @DisplayName("T34 (dampak ke skill): PoisonArrowSkill crash saat menyerang BadTrainingDummy yang disubstitusikan sebagai Combatant")
    void execute_whenPoisonArrowTargetsBadTrainingDummy_crashesWithUnsupportedOperationException() {
        // Arrange
        when(rng.nextDouble()).thenReturn(0.90);
        Hero lyra = new Hero("Lyra", HeroClass.ARCHER, 85, 13, 4, 15, 45);
        Combatant badDummy = new BadTrainingDummy(100);
        PoisonArrowSkill poisonArrow = new PoisonArrowSkill();
        BattleContext context = new BattleContext(lyra, badDummy, new DamageCalculator(rng));

        // Act & Assert
        assertThrows(UnsupportedOperationException.class, () -> poisonArrow.execute(context));
    }

    @Test
    @DisplayName("T34 (kontrak HP): takeDamage melebihi HP pada BadTrainingDummy membuat HP negatif (melanggar pascakondisi Combatant)")
    void takeDamage_whenAmountExceedsHp_violatesNonNegativeHpPostcondition() {
        // Arrange
        Combatant badDummy = new BadTrainingDummy(50);

        // Act
        badDummy.takeDamage(120, DamageType.PHYSICAL);

        // Assert
        assertTrue(badDummy.getCurrentHp() < 0, "BadTrainingDummy seharusnya melanggar kontrak dengan HP negatif");
        assertEquals(-70, badDummy.getCurrentHp());
    }
}
