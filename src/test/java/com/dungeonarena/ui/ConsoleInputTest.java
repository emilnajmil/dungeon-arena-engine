package com.dungeonarena.ui;

import com.dungeonarena.core.PlannedAction;
import com.dungeonarena.exception.InsufficientManaException;
import com.dungeonarena.exception.SkillOnCooldownException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pengujian unit untuk {@link ConsoleInput} dan event handler {@link ConsoleMenu#handleAction}.
 * Mencakup T27–T28 dari rencana pengujian.
 */
class ConsoleInputTest {

    @Test
    @DisplayName("T27: Input non-angka ditangani lewat InputMismatchException lalu menerima angka valid berikutnya")
    void readChoice_whenNonNumericInputFollowedByValidNumber_recoversAndReturnsValidChoice() {
        // Arrange
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        ConsoleInput input = new ConsoleInput(new Scanner("abc\n2\n"), out);

        // Act
        int choice = input.readChoice(1, 3);

        // Assert
        assertEquals(2, choice);
        String printed = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(printed.contains("Input harus berupa angka"));
    }

    @Test
    @DisplayName("T28: Input di luar rentang ditolak lalu menerima angka valid dalam rentang 1–3")
    void readChoice_whenOutOfRangeFollowedByValidNumber_returnsValidChoice() {
        // Arrange
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        ConsoleInput input = new ConsoleInput(new Scanner("9\n1\n"), out);

        // Act
        int choice = input.readChoice(1, 3);

        // Assert
        assertEquals(1, choice);
        String printed = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(printed.contains("antara 1 dan 3"));
    }

    @Test
    @DisplayName("ConsoleMenu.handleAction menangkap InsufficientManaException tanpa menghentikan giliran")
    void handleAction_whenInsufficientMana_printsFriendlyMessageAndReturnsEmpty() {
        // Arrange
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        ConsoleMenu menu = new ConsoleMenu(new ConsoleInput(new Scanner(""), out), out);

        // Act
        Optional<PlannedAction> result = menu.handleAction(() -> {
            throw new InsufficientManaException("Aria", "Fireball", 15, 8);
        });

        // Assert
        assertTrue(result.isEmpty());
        assertTrue(buffer.toString(StandardCharsets.UTF_8).contains("Mana Aria tidak cukup"));
    }

    @Test
    @DisplayName("ConsoleMenu.handleAction menangkap SkillOnCooldownException dan melempar ulang error tak terduga")
    void handleAction_whenCooldownReturnsEmpty_andWhenUnexpectedRethrows() {
        // Arrange
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        ConsoleMenu menu = new ConsoleMenu(new ConsoleInput(new Scanner(""), out), out);

        // Act
        Optional<PlannedAction> cooldownResult = menu.handleAction(() -> {
            throw new SkillOnCooldownException("Fireball", 2);
        });

        // Assert
        assertTrue(cooldownResult.isEmpty());
        assertTrue(buffer.toString(StandardCharsets.UTF_8).contains("cooldown"));
        assertThrows(IllegalStateException.class, () -> menu.handleAction(() -> {
            throw new IllegalStateException("Bug internal");
        }));
    }
}
