package com.dungeonarena.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dungeonarena.effect.PoisonEffect;
import com.dungeonarena.rule.DamageType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pengujian kontrak dasar {@link AbstractCombatant} (T06, T07, dan pembersihan status effect).
 */
class AbstractCombatantTest {

    @Test
    @DisplayName("T06: takeDamage melebihi HP menghentikan HP di 0 dan isAlive menjadi false")
    void takeDamage_whenAmountExceedsHp_clampsHpToZeroAndSetsNotAlive() {
        // Arrange
        Combatant goblin = new Goblin(30);

        // Act
        int effective = goblin.takeDamage(50, DamageType.PHYSICAL);

        // Assert
        assertEquals(30, effective);
        assertEquals(0, goblin.getCurrentHp());
        assertFalse(goblin.isAlive());
    }

    @Test
    @DisplayName("T07: takeDamage dengan amount negatif melempar IllegalArgumentException")
    void takeDamage_whenAmountIsNegative_throwsIllegalArgumentException() {
        // Arrange
        Combatant goblin = new Goblin(30);

        // Act & Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> goblin.takeDamage(-5, DamageType.PHYSICAL)
        );
        assertTrue(ex.getMessage().contains("-5"));
        assertEquals(30, goblin.getCurrentHp());
    }

    @Test
    @DisplayName("onRoundStart memproses efek racun dan menghapus efek yang kedaluwarsa dengan Iterator")
    void onRoundStart_whenStatusEffectsExpire_removesExpiredEffectsSafely() {
        // Arrange
        Goblin goblin = new Goblin(30);
        goblin.applyStatus(new PoisonEffect(5, 1));
        goblin.applyStatus(new PoisonEffect(4, 1));

        // Act
        goblin.onRoundStart();

        // Assert
        assertEquals(21, goblin.getCurrentHp());
        assertTrue(goblin.getStatusEffects().isEmpty());
    }

    @Test
    @DisplayName("Boss EmberDragon masuk fase 2 saat HP turun ke 50% atau kurang")
    void takeDamage_whenBossHpDropsToHalf_entersSecondPhase() {
        // Arrange
        EmberDragon dragon = new EmberDragon(180);
        int attackPhaseOne = dragon.getAttackPower();

        // Act
        dragon.takeDamage(90, DamageType.ICE);

        // Assert
        assertTrue(dragon.isInSecondPhase());
        assertEquals(2, dragon.getPhase());
        assertTrue(dragon.getAttackPower() > attackPhaseOne);
        assertEquals(1.5, dragon.resistanceTo(DamageType.ICE));
        assertEquals(0.5, dragon.resistanceTo(DamageType.FIRE));
    }
}
