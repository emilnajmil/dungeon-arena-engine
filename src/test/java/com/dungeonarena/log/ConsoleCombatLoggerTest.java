package com.dungeonarena.log;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ConsoleCombatLoggerTest {

    @Test
    @DisplayName("ConsoleCombatLogger mencetak pesan dengan awalan [LOG] ke stream yang diinjeksi")
    void log_withMessage_printsPrefixedLine() {
        // Arrange
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        CombatLogger logger = new ConsoleCombatLogger(out);

        // Act
        logger.log("Aria merapal Fireball");

        // Assert
        String printed = buffer.toString(StandardCharsets.UTF_8);
        assertEquals("[LOG] Aria merapal Fireball" + System.lineSeparator(), printed);
    }
}
