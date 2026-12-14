package com.dungeonarena.core;

import com.dungeonarena.combat.DamageCalculator;
import com.dungeonarena.combat.DamageResult;
import com.dungeonarena.combat.RandomGenerator;
import com.dungeonarena.entity.Combatant;
import com.dungeonarena.entity.Goblin;
import com.dungeonarena.entity.Hero;
import com.dungeonarena.entity.HeroClass;
import com.dungeonarena.log.BattleLog;
import com.dungeonarena.log.CombatLogger;
import com.dungeonarena.rule.DamageType;
import com.dungeonarena.rule.TurnPhase;
import com.dungeonarena.skill.ActionResult;
import com.dungeonarena.skill.AttackAction;
import com.dungeonarena.skill.TargetScope;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pengujian unit untuk {@link BattleEngine}, termasuk bukti Open/Closed Principle (T32).
 */
@ExtendWith(MockitoExtension.class)
class BattleEngineTest {

    @Mock
    private RandomGenerator rng;

    @Mock
    private CombatLogger logger;

    @Test
    @DisplayName("T32: BattleEngine mengeksekusi skill baru (kelas anonim AttackAction) tanpa modifikasi engine (bukti OCP)")
    void executePlan_whenGivenNewAnonymousAttackAction_executesWithoutModifyingEngine() {
        // Arrange
        DamageCalculator calculator = new DamageCalculator(rng);
        BattleLog battleLog = new BattleLog(logger);
        BattleEngine engine = new BattleEngine(calculator, battleLog);

        Hero aria = new Hero("Aria", HeroClass.MAGE, 70, 10, 3, 12, 60);
        Goblin goblin = new Goblin(40);

        AttackAction fakeArcanePulse = new AttackAction() {
            @Override
            public String getName() {
                return "Arcane Pulse";
            }

            @Override
            public DamageType getDamageType() {
                return DamageType.LIGHTNING;
            }

            @Override
            public int getBasePower() {
                return 15;
            }

            @Override
            public TargetScope getTargetScope() {
                return TargetScope.SINGLE;
            }

            @Override
            public ActionResult execute(BattleContext context) {
                Combatant target = context.getPrimaryTarget().orElseThrow();
                int reduced = target.takeDamage(15, DamageType.LIGHTNING);
                DamageResult dr = new DamageResult(15, false, DamageType.LIGHTNING);
                return new ActionResult(context.getActor().getName(), getName(),
                        List.of(dr), reduced, "Aria melepaskan Arcane Pulse ke Goblin: 15 damage");
            }
        };

        ActionPlan plan = new ActionPlan();
        plan.add(new PlannedAction(aria, fakeArcanePulse, goblin));

        // Act
        engine.executePhase(TurnPhase.PLAYER_ACTION, List.of(aria), new Room("Arena", 5), plan, 1);

        // Assert
        assertEquals(25, goblin.getCurrentHp());
        assertEquals(1, battleLog.size());
        verify(logger).log(contains("Arcane Pulse"));
    }

    @Test
    @DisplayName("AI musuh pada fase ENEMY_ACTION menyerang anggota tim hidup dengan HP terendah")
    void executeEnemyActions_whenMultipleAlliesAlive_targetsLowestHpAlly() {
        // Arrange
        when(rng.nextDouble()).thenReturn(0.90);
        DamageCalculator calculator = new DamageCalculator(rng);
        BattleLog battleLog = new BattleLog(logger);
        BattleEngine engine = new BattleEngine(calculator, battleLog);

        Hero borin = new Hero("Borin", HeroClass.KNIGHT, 120, 14, 4, 8, 30);
        Hero aria = new Hero("Aria", HeroClass.MAGE, 70, 10, 2, 12, 60);
        Room room = new Room("Crypt of Bones", 8);
        room.addEnemy(new Goblin(30));

        // Act
        engine.executePhase(TurnPhase.ENEMY_ACTION, List.of(borin, aria), room, new ActionPlan(), 1);

        // Assert
        assertEquals(120, borin.getCurrentHp());
        assertTrue(aria.getCurrentHp() < 70);
        verify(logger).log(contains("Goblin menyerang Aria"));
    }

    @Test
    @DisplayName("Aksi terencana dilewati dengan aman jika seluruh target sudah tumbang")
    void executeAction_whenTargetAlreadyDefeated_returnsEmpty() {
        // Arrange
        DamageCalculator calculator = new DamageCalculator(rng);
        BattleLog battleLog = new BattleLog(logger);
        BattleEngine engine = new BattleEngine(calculator, battleLog);

        Hero borin = new Hero("Borin", HeroClass.KNIGHT, 120, 14, 4, 8, 30);
        Goblin goblin = new Goblin(10);
        goblin.takeDamage(10, DamageType.PHYSICAL);
        PlannedAction planned = new PlannedAction(borin, BattleEngine.basicAttack(), goblin);

        // Act
        Optional<ActionResult> result = engine.executeAction(planned, 1);

        // Assert
        assertTrue(result.isEmpty());
        assertEquals(0, battleLog.size());
    }
}
