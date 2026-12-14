package com.dungeonarena.combat;

import com.dungeonarena.core.BattleContext;
import com.dungeonarena.entity.AbstractCombatant;
import com.dungeonarena.entity.Combatant;
import com.dungeonarena.entity.EmberDragon;
import com.dungeonarena.entity.Goblin;
import com.dungeonarena.entity.Hero;
import com.dungeonarena.entity.HeroClass;
import com.dungeonarena.rule.DamageType;
import com.dungeonarena.skill.ActionResult;
import com.dungeonarena.skill.AttackAction;
import com.dungeonarena.skill.FireballSkill;
import com.dungeonarena.skill.SlashSkill;
import com.dungeonarena.skill.TargetScope;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Pengujian unit untuk {@link DamageCalculator} (T01–T05).
 * [KONSEP] Bagian 5 – Pola 3A (Arrange-Act-Assert), Dependency Injection, Mocking Mockito,
 * dan {@code @ParameterizedTest}.
 */
@ExtendWith(MockitoExtension.class)
class DamageCalculatorTest {

    @Mock
    private RandomGenerator rng;

    @Test
    @DisplayName("T01: Serangan menjadi critical ketika angka acak di bawah peluang critical (0.05 < 0.15)")
    void calculate_whenRandomBelowCritChance_returnsCriticalDamage() {
        // Arrange
        when(rng.nextDouble()).thenReturn(0.05);
        DamageCalculator calculator = new DamageCalculator(rng);
        Combatant attacker = new Hero("Borin", HeroClass.KNIGHT, 100, 12, 5, 10, 20);
        Combatant defender = new Goblin(30); // defense = 2, resistance PHYSICAL = 1.0
        AttackAction slash = new SlashSkill(); // basePower = 8

        // Act
        DamageResult result = calculator.calculate(attacker, 12, defender, slash);

        // Assert
        // raw = 12 + 8 = 20; crit = 20 * 1.5 = 30; afterDefense = 30 - 2 = 28
        assertTrue(result.critical());
        assertEquals(28, result.amount());
        assertEquals(DamageType.PHYSICAL, result.type());
        verify(rng, times(1)).nextDouble();
    }

    @Test
    @DisplayName("T02: Serangan normal ketika angka acak di atas atau sama dengan peluang critical (0.90)")
    void calculate_whenRandomAboveCritChance_returnsNormalDamage() {
        // Arrange
        when(rng.nextDouble()).thenReturn(0.90);
        DamageCalculator calculator = new DamageCalculator(rng);
        Combatant attacker = new Hero("Borin", HeroClass.KNIGHT, 100, 12, 5, 10, 20);
        Combatant defender = new Goblin(30); // defense = 2
        AttackAction slash = new SlashSkill(); // basePower = 8

        // Act
        DamageResult result = calculator.calculate(attacker, 12, defender, slash);

        // Assert
        // raw = 20; non-crit = 20; afterDefense = 20 - 2 = 18
        assertFalse(result.critical());
        assertEquals(18, result.amount());
        assertEquals(DamageType.PHYSICAL, result.type());
        verify(rng, times(1)).nextDouble();
    }

    @Test
    @DisplayName("T03: Damage FIRE ke EmberDragon berkurang setengah karena resistance 0.5")
    void calculate_whenFireAgainstEmberDragon_appliesHalfResistance() {
        // Arrange
        when(rng.nextDouble()).thenReturn(0.90);
        DamageCalculator calculator = new DamageCalculator(rng);
        Combatant attacker = new Hero("Aria", HeroClass.MAGE, 70, 10, 2, 12, 60);
        Combatant dragon = new EmberDragon(180); // defense = 4, FIRE resistance = 0.5
        AttackAction fireball = new FireballSkill(); // basePower = 20

        // Act
        DamageResult result = calculator.calculate(attacker, 10, dragon, fireball);

        // Assert
        // raw = 10 + 20 = 30; typed = 30 * 0.5 = 15; afterDefense = 15 - 4 = 11
        assertFalse(result.critical());
        assertEquals(11, result.amount());
        assertEquals(DamageType.FIRE, result.type());
    }

    @ParameterizedTest(name = "{0} dengan resistance {1} → damage {2}")
    @CsvSource({
            "PHYSICAL, 1.0, 20",
            "FIRE, 0.5, 10",
            "ICE, 1.5, 30",
            "LIGHTNING, 1.0, 20",
            "POISON, 0.0, 0"
    })
    @DisplayName("T04: Damage berskala sesuai tabel resistance untuk setiap DamageType")
    void calculate_forEachDamageTypeAndResistance_scalesAccordingly(
            DamageType type, double resistance, int expectedDamage) {
        // Arrange
        when(rng.nextDouble()).thenReturn(0.90);
        DamageCalculator calculator = new DamageCalculator(rng);
        Combatant attacker = new Hero("Aria", HeroClass.MAGE, 70, 10, 2, 12, 60);
        Combatant defender = new StubCombatant("Target Uji", 100, 0, type, resistance);
        AttackAction fixedAction = new FixedDamageAction(type, 10);

        // Act
        DamageResult result = calculator.calculate(attacker, 10, defender, fixedAction);

        // Assert
        assertFalse(result.critical());
        assertEquals(expectedDamage, result.amount());
        assertEquals(type, result.type());
    }

    @Test
    @DisplayName("T05: Ketika defense lebih besar dari damage, hasil dibatasi minimal 1 (tidak negatif)")
    void calculate_whenDefenseExceedsDamage_returnsMinimumOne() {
        // Arrange
        when(rng.nextDouble()).thenReturn(0.90);
        DamageCalculator calculator = new DamageCalculator(rng);
        Combatant attacker = new Hero("Borin", HeroClass.KNIGHT, 100, 5, 5, 10, 20);
        Combatant heavilyArmored = new StubCombatant("Golem Baja", 100, 100, DamageType.PHYSICAL, 1.0);
        AttackAction slash = new SlashSkill(); // basePower = 8

        // Act
        DamageResult result = calculator.calculate(attacker, 5, heavilyArmored, slash);

        // Assert
        assertFalse(result.critical());
        assertEquals(1, result.amount());
    }

    /** Stub Combatant sederhana untuk menguji kombinasi defense dan resistance secara terisolasi. */
    private static final class StubCombatant extends AbstractCombatant {
        private final DamageType resistedType;
        private final double resistanceValue;

        private StubCombatant(String name, int maxHp, int defense,
                              DamageType resistedType, double resistanceValue) {
            super(name, maxHp, 0, defense, 1);
            this.resistedType = resistedType;
            this.resistanceValue = resistanceValue;
        }

        @Override
        public double resistanceTo(DamageType type) {
            return type == resistedType ? resistanceValue : 1.0;
        }
    }

    /** Stub AttackAction dengan DamageType dan basePower tetap untuk parameterized test. */
    private record FixedDamageAction(DamageType type, int power) implements AttackAction {
        @Override
        public String getName() {
            return "TestAction-" + type.name();
        }

        @Override
        public DamageType getDamageType() {
            return type;
        }

        @Override
        public int getBasePower() {
            return power;
        }

        @Override
        public TargetScope getTargetScope() {
            return TargetScope.SINGLE;
        }

        @Override
        public ActionResult execute(BattleContext context) {
            throw new UnsupportedOperationException("Tidak dipakai di test kalkulasi langsung");
        }
    }
}
