package com.dungeonarena.item;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RarityTest {

    @Test
    @DisplayName("Rank rarity naik berurutan dari COMMON (1) sampai LEGENDARY (5)")
    void getRank_forEachRarity_increasesFromOneToFive() {
        // Arrange
        Rarity[] rarities = Rarity.values();

        // Act & Assert (memeriksa setiap konstanta)
        assertEquals(5, rarities.length);
        for (int i = 0; i < rarities.length; i++) {
            assertEquals(i + 1, rarities[i].getRank(), "Rank salah untuk " + rarities[i]);
        }
    }
}
