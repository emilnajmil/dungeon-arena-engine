package com.dungeonarena.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.dungeonarena.entity.Goblin;
import com.dungeonarena.entity.Hero;
import com.dungeonarena.entity.HeroClass;
import com.dungeonarena.entity.TrainingDummy;
import com.dungeonarena.rule.DamageType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Pengujian Composition ({@code Room ◆── Tile[]}, {@code Room ◆── Trap}),
 * Aggregation ({@code Room ◇── Enemy}), dan atribut terderivasi {@code /isCleared}.
 */
class RoomTest {

    @Test
    @DisplayName("getTiles mengembalikan salinan defensif sehingga array internal Room tidak bocor")
    void getTiles_whenCallerMutatesReturnedArray_internalTilesRemainIntact() {
        // Arrange
        Room room = new Room("Crypt of Bones", 8);

        // Act
        Tile[] copy = room.getTiles();
        copy[0] = null;

        // Assert
        assertEquals(8, room.getTileCount());
        assertNotNull(room.getTiles()[0]);
        assertEquals(TileType.FLOOR, room.getTiles()[0].getType());
    }

    @Test
    @DisplayName("destroy memusnahkan seluruh tiles dan traps (composition)")
    void destroy_whenCalled_clearsTilesAndTraps() {
        // Arrange
        Room room = new Room("Crypt of Bones", 8);
        room.addTrap(3, "Spike Trap", 8, DamageType.PHYSICAL);

        // Act
        room.destroy();

        // Assert
        assertTrue(room.isDestroyed());
        assertEquals(0, room.getTileCount());
        assertEquals(0, room.getTiles().length);
        assertTrue(room.getTraps().isEmpty());
        assertThrows(IllegalStateException.class,
                () -> room.addTrap(1, "Late Trap", 5, DamageType.PHYSICAL));
    }

    @Test
    @DisplayName("Trap hanya aktif satu kali dan memberikan damage murni ke korban")
    void trigger_whenSteppedOnTwice_dealsDamageOnlyOnce() {
        // Arrange
        Room room = new Room("Crypt of Bones", 8);
        Trap trap = room.addTrap(3, "Spike Trap", 8, DamageType.PHYSICAL);
        Hero borin = new Hero("Borin", HeroClass.KNIGHT, 120, 12, 6, 8, 30);

        // Act
        int firstHit = trap.trigger(borin);
        int secondHit = trap.trigger(borin);

        // Assert
        assertEquals(8, firstHit);
        assertEquals(0, secondHit);
        assertTrue(trap.isTriggered());
        assertEquals(112, borin.getCurrentHp());
        assertEquals(TileType.TRAP, room.getTiles()[3].getType());
    }

    @Test
    @DisplayName("isCleared bernilai true saat semua musuh tumbang; Training Hall selesai saat batas ronde tercapai")
    void isClearedAndCompleted_whenEnemiesDefeatedOrRoundLimitReached_returnsExpected() {
        // Arrange
        Room crypt = new Room("Crypt of Bones", 8);
        Goblin goblin = new Goblin(30);
        crypt.addEnemy(goblin);

        Room trainingHall = new Room("Training Hall", 5, 3);
        trainingHall.addEnemy(new TrainingDummy(999));

        // Act & Assert
        assertFalse(crypt.isCleared());
        goblin.takeDamage(30, DamageType.PHYSICAL);
        assertTrue(crypt.isCleared());

        assertFalse(trainingHall.isCleared());
        assertFalse(trainingHall.isCompleted(2));
        assertTrue(trainingHall.isCompleted(3));
    }
}
