package com.dungeonarena.entity;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dungeonarena.effect.PoisonEffect;
import com.dungeonarena.rule.DamageType;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Pengujian Liskov Substitution Principle (T33): semua subtipe {@link Combatant}
 * dapat disubstitusikan secara seragam tanpa melanggar kontrak.
 */
class LspSubstitutionTest {

    static Stream<Combatant> allCombatants() {
        return Stream.of(
                new Goblin(30),
                new SkeletonArcher(40),
                new TrainingDummy(999),
                new EmberDragon(180),
                new Hero("Borin", HeroClass.KNIGHT, 120, 12, 6, 8, 30),
                new SiegeMech("Ironclad", 150, 14, 8, 6, 100, 5)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("allCombatants")
    @DisplayName("T33: Setiap subtipe Combatant menerima racun dan damage besar tanpa exception serta HP >= 0")
    void combatantContract_whenPoisonedAndDamagedHeavily_neverThrowsAndKeepsHpNonNegative(Combatant unit) {
        // Arrange
        PoisonEffect poison = new PoisonEffect(5, 2);

        // Act & Assert
        assertDoesNotThrow(() -> {
            unit.applyStatus(poison);
            unit.onRoundStart();
            unit.takeDamage(10_000, DamageType.PHYSICAL);
        });
        assertTrue(unit.getCurrentHp() >= 0, "HP tidak boleh negatif untuk " + unit.getName());
        assertEquals(unit.getCurrentHp() > 0, unit.isAlive());
    }

    @Test
    @DisplayName("TrainingDummy memulihkan HP penuh di awal ronde namun tetap menerima efek racun")
    void onRoundStart_forTrainingDummy_healsToFullThenAppliesPoison() {
        // Arrange
        TrainingDummy dummy = new TrainingDummy(999);
        dummy.takeDamage(100, DamageType.PHYSICAL);
        dummy.applyStatus(new PoisonEffect(5, 2));

        // Act
        dummy.onRoundStart();

        // Assert
        assertEquals(994, dummy.getCurrentHp());
        assertTrue(dummy.isAlive());
    }

    @Test
    @DisplayName("SkeletonArcher menerima status racun tanpa exception tetapi tidak terluka (kebal racun)")
    void onRoundStart_forSkeletonArcher_acceptsPoisonWithZeroDamage() {
        // Arrange
        SkeletonArcher skeleton = new SkeletonArcher(40);
        skeleton.applyStatus(new PoisonEffect(5, 2));

        // Act
        skeleton.onRoundStart();

        // Assert
        assertEquals(40, skeleton.getCurrentHp());
        assertEquals(0.0, skeleton.resistanceTo(DamageType.POISON));
    }
}
