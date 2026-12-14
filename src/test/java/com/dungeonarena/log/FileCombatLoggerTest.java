package com.dungeonarena.log;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class FileCombatLoggerTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("FileCombatLogger menulis setiap pesan sebagai satu baris di file")
    void log_withTwoMessages_writesTwoLines() throws IOException {
        // Arrange
        Path file = tempDir.resolve("logs").resolve("battle.log");
        CombatLogger logger = new FileCombatLogger(file);

        // Act
        logger.log("Ronde 1 dimulai");
        logger.log("Borin menebas Goblin");
        logger.close();

        // Assert
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        assertEquals(List.of("Ronde 1 dimulai", "Borin menebas Goblin"), lines);
    }

    @Test
    @DisplayName("Menulis setelah logger ditutup menghasilkan IllegalStateException")
    void log_afterClose_throwsIllegalStateException() throws IOException {
        // Arrange
        CombatLogger logger = new FileCombatLogger(tempDir.resolve("battle.log"));
        logger.close();

        // Act & Assert
        assertThrows(IllegalStateException.class, () -> logger.log("terlambat"));
    }
}
