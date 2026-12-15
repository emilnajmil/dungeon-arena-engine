package com.dungeonarena.core;

import com.dungeonarena.entity.Hero;
import com.dungeonarena.entity.HeroClass;
import com.dungeonarena.rule.DamageType;
import com.dungeonarena.skill.SlashSkill;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Pengujian risiko {@link ArrayIndexOutOfBoundsException} dan {@link NullPointerException}
 * pada array primitif serta array objek, beserta bukti pengamanan pada kelas game.
 * [KONSEP] Bagian 2 – Risiko AIOOBE pada array primitif ({@code int[]}) dan NPE pada array objek
 * ({@code Tile[]}) yang belum diinisialisasi elemennya.
 */
class ArrayRiskTest {

    @Test
    @DisplayName("Array primitif int[] (cooldowns): akses indeks == length melempar ArrayIndexOutOfBoundsException")
    void primitiveIntArray_whenAccessedAtLength_throwsArrayIndexOutOfBoundsException() {
        // Arrange
        int[] cooldowns = new int[2];

        // Act & Assert
        assertEquals(0, cooldowns[0]);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> {
            int ignored = cooldowns[cooldowns.length];
        });
    }

    @Test
    @DisplayName("Array objek Tile[] tanpa inisialisasi elemen: memanggil method pada elemen null melempar NullPointerException")
    void uninitializedTileArray_whenCallingMethodOnElement_throwsNullPointerException() {
        // Arrange
        Tile[] uninitializedTiles = new Tile[5];

        // Act & Assert
        assertNull(uninitializedTiles[0]);
        assertThrows(NullPointerException.class, () -> uninitializedTiles[0].getType());
    }

    @Test
    @DisplayName("Room mengisi semua Tile di konstruktor sehingga getTiles() bebas null dan aman diakses")
    void roomConstructor_initializesAllTilesWithoutNullElements() {
        // Arrange
        Room room = new Room("Training Hall", 5);

        // Act
        Tile[] tiles = room.getTiles();

        // Assert
        assertEquals(5, tiles.length);
        for (int i = 0; i < tiles.length; i++) {
            assertNotNull(tiles[i], "Tile pada indeks " + i + " tidak boleh null");
            assertEquals(TileType.FLOOR, tiles[i].getType());
        }
    }

    @Test
    @DisplayName("Akses posisi petak di luar batas melalui Room.addTrap ditolak dengan IllegalArgumentException")
    void addTrap_whenPositionOutOfBounds_throwsIllegalArgumentException() {
        // Arrange
        Room room = new Room("Crypt of Bones", 8);

        // Act & Assert
        assertThrows(IllegalArgumentException.class,
                () -> room.addTrap(room.getTileCount(), "Spike Trap", 8, DamageType.PHYSICAL));
        assertThrows(IllegalArgumentException.class,
                () -> room.addTrap(-1, "Spike Trap", 8, DamageType.PHYSICAL));
    }

    @Test
    @DisplayName("Akses cooldown di luar batas lewat Hero.getCooldown melempar ArrayIndexOutOfBoundsException")
    void getCooldown_whenIndexEqualsSkillCount_throwsArrayIndexOutOfBoundsException() {
        // Arrange
        Hero borin = new Hero("Borin", HeroClass.KNIGHT, 120, 14, 6, 8, 30);
        borin.addSkill(new SlashSkill());
        int outOfBoundsIndex = borin.getSkills().size();

        // Act & Assert
        assertEquals(0, borin.getCooldown(0));
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> borin.getCooldown(outOfBoundsIndex));
    }
}
