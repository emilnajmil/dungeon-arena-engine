package com.dungeonarena.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ExceptionHierarchyTest {

    @Test
    @DisplayName("Exception game turunan GameException bersifat checked")
    void gameExceptions_always_areCheckedExceptions() {
        // Arrange
        Exception[] exceptions = {
                new InsufficientManaException("Aria", "Fireball", 15, 8),
                new SkillOnCooldownException("Fireball", 2),
                new InventoryFullException(5),
                new LevelLoadException("gagal", new IOException("rusak"))
        };

        // Act & Assert
        for (Exception ex : exceptions) {
            assertTrue(ex instanceof GameException, ex.getClass().getSimpleName());
            assertFalse(ex instanceof RuntimeException, ex.getClass().getSimpleName());
        }
    }

    @Test
    @DisplayName("InvalidMoveException bersifat unchecked (turunan RuntimeException)")
    void invalidMoveException_always_isUnchecked() {
        // Arrange & Act
        Exception ex = new InvalidMoveException("Target sudah mati");

        // Assert
        assertTrue(ex instanceof RuntimeException);
    }

    @Test
    @DisplayName("Pesan InsufficientManaException menyebut hero, skill, kebutuhan, dan sisa mana")
    void insufficientMana_withData_buildsFriendlyMessage() {
        // Arrange & Act
        InsufficientManaException ex = new InsufficientManaException("Aria", "Fireball", 15, 8);

        // Assert
        assertEquals("Mana Aria tidak cukup untuk Fireball (butuh 15, tersisa 8)", ex.getMessage());
        assertEquals(15, ex.getRequired());
        assertEquals(8, ex.getAvailable());
        assertEquals("Fireball", ex.getSkillName());
        assertEquals("Aria", ex.getActorName());
    }

    @Test
    @DisplayName("SkillOnCooldownException menyimpan sisa ronde cooldown")
    void skillOnCooldown_withTurnsLeft_storesTurnsLeft() {
        // Arrange & Act
        SkillOnCooldownException ex = new SkillOnCooldownException("Fireball", 2);

        // Assert
        assertEquals(2, ex.getTurnsLeft());
        assertEquals("Fireball masih cooldown (2 ronde lagi)", ex.getMessage());
    }

    @Test
    @DisplayName("LevelLoadException membungkus penyebab asli (exception chaining)")
    void levelLoadException_withCause_keepsCause() {
        // Arrange
        NumberFormatException cause = new NumberFormatException("For input string: \"abc\"");

        // Act
        LevelLoadException ex = new LevelLoadException("Level rusak", cause);

        // Assert
        assertSame(cause, ex.getCause());
    }
}
