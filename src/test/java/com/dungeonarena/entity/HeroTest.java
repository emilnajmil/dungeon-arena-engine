package com.dungeonarena.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dungeonarena.effect.Buff;
import com.dungeonarena.exception.InvalidMoveException;
import com.dungeonarena.item.Rarity;
import com.dungeonarena.item.Weapon;
import com.dungeonarena.rule.DamageType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pengujian {@link Hero} untuk aggregation senjata (T11), Iterator buff (T12),
 * atribut terderivasi /totalAttack, dan association target.
 */
class HeroTest {

    @Test
    @DisplayName("T11: equip senjata baru mengembalikan senjata lama yang tetap utuh (aggregation)")
    void equip_whenReplacingWeapon_returnsPreviousWeaponIntact() {
        // Arrange
        Hero borin = new Hero("Borin", HeroClass.KNIGHT, 120, 12, 6, 8, 30);
        Weapon rustySword = new Weapon("Rusty Sword", Rarity.COMMON, 3.5, 10, 2, DamageType.PHYSICAL);
        Weapon frostDagger = new Weapon("Frost Dagger", Rarity.RARE, 1.2, 120, 6, DamageType.ICE);

        // Act
        Weapon firstReplaced = borin.equip(rustySword);
        Weapon secondReplaced = borin.equip(frostDagger);

        // Assert
        assertNull(firstReplaced);
        assertSame(rustySword, secondReplaced);
        assertEquals("Rusty Sword", secondReplaced.getName());
        assertSame(frostDagger, borin.getEquippedWeapon().orElseThrow());
        assertEquals(18, borin.getTotalAttack());
    }

    @Test
    @DisplayName("T12: removeExpiredBuffs menghapus dua buff kedaluwarsa berurutan memakai Iterator")
    void removeExpiredBuffs_whenTwoConsecutiveBuffsExpired_removesBoth() {
        // Arrange
        Hero aria = new Hero("Aria", HeroClass.MAGE, 70, 6, 2, 12, 60);
        Buff expiredFirst = new Buff("Berkah Api", 5, 1);
        Buff expiredSecond = new Buff("Semangat Tempur", 3, 1);
        Buff stillActive = new Buff("Perisai Sihir", 4, 3);
        expiredFirst.tick();
        expiredSecond.tick();
        aria.addBuff(expiredFirst);
        aria.addBuff(expiredSecond);
        aria.addBuff(stillActive);

        // Act
        int removed = aria.removeExpiredBuffs();

        // Assert
        assertEquals(2, removed);
        assertEquals(1, aria.getBuffs().size());
        assertSame(stillActive, aria.getBuffs().get(0));
    }

    @Test
    @DisplayName("setCurrentTarget melempar InvalidMoveException jika target sudah tumbang")
    void setCurrentTarget_whenTargetIsDead_throwsInvalidMoveException() {
        // Arrange
        Hero lyra = new Hero("Lyra", HeroClass.ARCHER, 85, 10, 3, 15, 40);
        Goblin deadGoblin = new Goblin(30);
        deadGoblin.takeDamage(30, DamageType.PHYSICAL);

        // Act & Assert
        assertThrows(InvalidMoveException.class, () -> lyra.setCurrentTarget(deadGoblin));
        assertTrue(lyra.getCurrentTarget().isEmpty());
    }
}
