package com.dungeonarena.skill;

import com.dungeonarena.combat.DamageCalculator;
import com.dungeonarena.combat.RandomGenerator;
import com.dungeonarena.core.ActionPlan;
import com.dungeonarena.core.BattleContext;
import com.dungeonarena.core.BattleEngine;
import com.dungeonarena.core.LevelData;
import com.dungeonarena.core.LevelLoader;
import com.dungeonarena.core.PlannedAction;
import com.dungeonarena.core.Room;
import com.dungeonarena.entity.Goblin;
import com.dungeonarena.entity.Hero;
import com.dungeonarena.entity.HeroClass;
import com.dungeonarena.entity.SkeletonArcher;
import com.dungeonarena.exception.GameException;
import com.dungeonarena.log.BattleLog;
import com.dungeonarena.log.CombatLogger;
import com.dungeonarena.rule.DamageType;
import com.dungeonarena.rule.ResourceType;
import com.dungeonarena.rule.SkillMetadata;
import com.dungeonarena.rule.SkillRegistry;
import com.dungeonarena.rule.SkillRule;
import com.dungeonarena.rule.TurnPhase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pengujian unit untuk {@link PoisonArrowSkill} sebagai bukti nyata Open/Closed Principle (OCP)
 * dan kelengkapan registrasi skill pada {@code demo-level.txt} (T26 &amp; T32).
 */
@ExtendWith(MockitoExtension.class)
class PoisonArrowSkillTest {

    @Mock
    private RandomGenerator rng;

    @Mock
    private CombatLogger logger;

    @Test
    @DisplayName("T26 (lengkap): Semua 5 skill di demo-level.txt termasuk PoisonArrowSkill memiliki @SkillRule dan terdaftar")
    void registerAll_whenDemoLevelLoaded_registersAllFiveSkillsIncludingPoisonArrow() throws GameException {
        // Arrange
        BattleLog battleLog = new BattleLog(logger);
        LevelLoader loader = new LevelLoader(battleLog, logger);
        SkillRegistry registry = new SkillRegistry();
        Path demoLevel = Path.of("src", "main", "resources", "levels", "demo-level.txt");

        // Act
        LevelData levelData = loader.load(demoLevel);
        registry.registerAll(levelData.skillClassNames());
        SkillMetadata poisonMeta = registry.findByDisplayName("Poison Arrow").orElseThrow();

        // Assert
        assertEquals(5, registry.size());
        for (SkillMetadata meta : registry.getAllMetadata()) {
            assertNotNull(meta.instance().getClass().getAnnotation(SkillRule.class));
        }
        assertEquals(10, poisonMeta.manaCost());
        assertEquals(2, poisonMeta.cooldownTurns());
        assertEquals(DamageType.POISON, poisonMeta.damageType());
        assertEquals(ResourceType.MANA, poisonMeta.resource());
        assertInstanceOf(PoisonArrowSkill.class, poisonMeta.instance());
    }

    @Test
    @DisplayName("T32 (bukti OCP): BattleEngine mengeksekusi PoisonArrowSkill dan menempelkan PoisonEffect tanpa mengubah engine")
    void executePhase_whenPoisonArrowPlanned_appliesDamageAndPoisonEffectWithoutChangingEngine() {
        // Arrange
        when(rng.nextDouble()).thenReturn(0.90);
        DamageCalculator calculator = new DamageCalculator(rng);
        BattleLog battleLog = new BattleLog(logger);
        BattleEngine engine = new BattleEngine(calculator, battleLog);

        Hero lyra = new Hero("Lyra", HeroClass.ARCHER, 85, 13, 4, 15, 45);
        Goblin goblin = new Goblin(60);
        PoisonArrowSkill poisonArrow = new PoisonArrowSkill();

        ActionPlan plan = new ActionPlan();
        plan.add(new PlannedAction(lyra, poisonArrow, goblin));

        // Act
        engine.executePhase(TurnPhase.PLAYER_ACTION, List.of(lyra), new Room("Crypt of Bones", 8), plan, 1);
        int hpAfterHit = goblin.getCurrentHp();
        goblin.onRoundStart();
        int hpAfterPoisonTick1 = goblin.getCurrentHp();
        goblin.onRoundStart();
        goblin.onRoundStart();
        int hpAfterPoisonTick3 = goblin.getCurrentHp();
        goblin.onRoundStart();
        int hpAfterExpired = goblin.getCurrentHp();

        // Assert
        assertTrue(hpAfterHit < 60);
        assertEquals(hpAfterHit - 5, hpAfterPoisonTick1);
        assertEquals(hpAfterHit - 15, hpAfterPoisonTick3);
        assertEquals(hpAfterPoisonTick3, hpAfterExpired);
        assertTrue(goblin.getStatusEffects().isEmpty());
        verify(logger).log(contains("Poison Arrow"));
    }

    @Test
    @DisplayName("PoisonArrowSkill terhadap SkeletonArcher (kebal racun) tetap diterima tanpa exception dengan tick 0 damage")
    void execute_whenTargetIsSkeletonArcher_appliesStatusWithoutExceptionAndDealsZeroPoisonTick() {
        // Arrange
        when(rng.nextDouble()).thenReturn(0.90);
        Hero lyra = new Hero("Lyra", HeroClass.ARCHER, 85, 13, 4, 15, 45);
        SkeletonArcher skeleton = new SkeletonArcher(40);
        PoisonArrowSkill poisonArrow = new PoisonArrowSkill();
        BattleContext context = new BattleContext(lyra, skeleton, new DamageCalculator(rng));

        // Act
        ActionResult result = poisonArrow.execute(context);
        int hpAfterHit = skeleton.getCurrentHp();
        skeleton.onRoundStart();
        int hpAfterPoisonTick = skeleton.getCurrentHp();

        // Assert
        assertEquals(0, result.totalHpReduced());
        assertEquals(40, hpAfterHit);
        assertEquals(40, hpAfterPoisonTick);
        assertEquals(1, skeleton.getStatusEffects().size());
    }
}
