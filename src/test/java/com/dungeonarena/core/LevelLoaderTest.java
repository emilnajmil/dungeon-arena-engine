package com.dungeonarena.core;

import com.dungeonarena.exception.LevelLoadException;
import com.dungeonarena.log.BattleLog;
import com.dungeonarena.log.CombatLogger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.verify;

/**
 * Pengujian unit untuk {@link LevelLoader}: pemuatan file valid, file rusak, file tidak ditemukan,
 * rethrow, exception chaining, serta jaminan blok {@code finally}.
 * Mencakup T29–T31 dari rencana pengujian.
 */
@ExtendWith(MockitoExtension.class)
class LevelLoaderTest {

    @Mock
    private CombatLogger logger;

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("T29: File level valid di @TempDir memuat 3 ruangan, skill, jebakan, dan loot")
    void load_whenValidLevelFile_loadsAllThreeRoomsAndMetadata() throws Exception {
        // Arrange
        Path levelFile = tempDir.resolve("valid-level.txt");
        Files.writeString(levelFile, """
                # Komentar level uji
                SKILLS;com.dungeonarena.skill.SlashSkill,com.dungeonarena.skill.FireballSkill
                ROOM;Training Hall;5;ROUND_LIMIT=3
                ENEMY;TrainingDummy;HP=999
                ROOM;Crypt of Bones;8
                ENEMY;Goblin;HP=30
                ENEMY;SkeletonArcher;HP=40
                TRAP;3;Spike Trap;8;PHYSICAL
                LOOT;Weapon;Frost Dagger;RARE;1.2;120;6;ICE
                LOOT;Potion;Minor Potion;COMMON;0.3;15;25
                ROOM;Dragon's Lair;10
                ENEMY;EmberDragon;HP=180
                """, StandardCharsets.UTF_8);
        BattleLog battleLog = new BattleLog(logger);
        LevelLoader loader = new LevelLoader(battleLog, logger);

        // Act
        LevelData data = loader.load(levelFile);

        // Assert
        assertEquals(2, data.skillClassNames().size());
        assertEquals(3, data.rooms().size());
        assertEquals("Training Hall", data.rooms().get(0).getName());
        assertEquals(3, data.rooms().get(0).getRoundLimit());
        assertEquals(2, data.rooms().get(1).getEnemies().size());
        assertEquals(1, data.rooms().get(1).getTraps().size());
        assertEquals(2, data.rooms().get(1).getLoot().size());
        assertEquals("Dragon's Lair", data.rooms().get(2).getName());
        verify(logger).log(contains("Mulai sesi: load-level"));
        verify(logger).log(contains("Akhir sesi: load-level"));
    }

    @Test
    @DisplayName("T30: File level berangka rusak melempar LevelLoadException (cause NumberFormatException) dan finally tetap menutup sesi log")
    void load_whenBrokenNumericValue_throwsLevelLoadExceptionAndClosesSession() throws Exception {
        // Arrange
        Path brokenFile = tempDir.resolve("broken-level.txt");
        Files.writeString(brokenFile, """
                ROOM;Crypt of Bones;BUKAN_ANGKA
                ENEMY;Goblin;HP=30
                """, StandardCharsets.UTF_8);
        BattleLog battleLog = new BattleLog(logger);
        LevelLoader loader = new LevelLoader(battleLog, logger);

        // Act
        LevelLoadException ex = assertThrows(LevelLoadException.class, () -> loader.load(brokenFile));

        // Assert
        assertInstanceOf(NumberFormatException.class, ex.getCause());
        verify(logger).log(contains("Gagal memuat level"));
        verify(logger).log(contains("Akhir sesi: load-level"));
    }

    @Test
    @DisplayName("T31: File level tidak ada melempar LevelLoadException dengan cause IOException dan sesi log tetap ditutup")
    void load_whenFileDoesNotExist_throwsLevelLoadExceptionWithIoCause() {
        // Arrange
        Path missingFile = tempDir.resolve("tidak-ada.txt");
        BattleLog battleLog = new BattleLog(logger);
        LevelLoader loader = new LevelLoader(battleLog, logger);

        // Act
        LevelLoadException ex = assertThrows(LevelLoadException.class, () -> loader.load(missingFile));

        // Assert
        assertInstanceOf(IOException.class, ex.getCause());
        assertInstanceOf(NoSuchFileException.class, ex.getCause());
        verify(logger).log(contains("Akhir sesi: load-level"));
    }

    @Test
    @DisplayName("loadRaw melakukan rethrow NumberFormatException secara langsung sambil tetap menjalankan finally")
    void loadRaw_whenBrokenNumber_rethrowsNumberFormatExceptionAndClosesSession() throws Exception {
        // Arrange
        Path brokenFile = tempDir.resolve("raw-broken.txt");
        Files.writeString(brokenFile, "ROOM;Test;XYZ\n", StandardCharsets.UTF_8);
        BattleLog battleLog = new BattleLog(logger);
        LevelLoader loader = new LevelLoader(battleLog, logger);

        // Act & Assert
        assertThrows(NumberFormatException.class, () -> loader.loadRaw(brokenFile));
        verify(logger).log(contains("Akhir sesi: load-level"));
    }
}
