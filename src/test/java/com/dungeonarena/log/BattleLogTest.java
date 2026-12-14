package com.dungeonarena.log;

import com.dungeonarena.rule.TurnPhase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * Pengujian unit untuk {@link BattleLog} dan {@link BattleHistoryBrowser} (T18–T20).
 * [KONSEP] Bagian 5 – Pola 3A (Arrange-Act-Assert), dependency injection, dan mocking {@link CombatLogger}.
 */
@ExtendWith(MockitoExtension.class)
class BattleLogTest {

    @Mock
    CombatLogger logger;

    @Test
    @DisplayName("T18: Browser riwayat menelusuri 3 entri maju lalu mundur dengan urutan benar")
    void historyBrowser_afterRecordingThreeEntries_navigatesForwardAndBackwardInOrder() {
        // Arrange
        BattleLog battleLog = new BattleLog(logger);
        BattleEntry entry1 = new BattleEntry(1, TurnPhase.PLAYER_ACTION, "Borin", "Slash ke Goblin", 12);
        BattleEntry entry2 = new BattleEntry(1, TurnPhase.PLAYER_ACTION, "Aria", "Fireball ke Goblin", 25);
        BattleEntry entry3 = new BattleEntry(1, TurnPhase.ENEMY_ACTION, "Goblin", "Serangan balik ke Borin", 6);
        battleLog.record(entry1);
        battleLog.record(entry2);
        battleLog.record(entry3);

        // Act
        BattleHistoryBrowser browser = battleLog.historyBrowser();
        List<BattleEntry> forward = new ArrayList<>();
        while (browser.hasNext()) {
            forward.add(browser.next());
        }
        List<BattleEntry> backward = new ArrayList<>();
        while (browser.hasPrevious()) {
            backward.add(browser.previous());
        }

        // Assert
        assertEquals(List.of(entry1, entry2, entry3), forward);
        assertEquals(List.of(entry3, entry2, entry1), backward);
        assertFalse(browser.hasPrevious());
        assertTrue(browser.hasNext());
    }

    @Test
    @DisplayName("T19: Mencatat entri memanggil CombatLogger dengan isi pesan yang sesuai")
    void record_whenEntryAdded_invokesInjectedLoggerOnce() {
        // Arrange
        BattleLog battleLog = new BattleLog(logger);

        // Act
        battleLog.record(2, TurnPhase.PLAYER_ACTION, "Aria", "Fireball", 24);

        // Assert
        assertEquals(1, battleLog.size());
        assertEquals(Optional.of("Fireball"), battleLog.last().map(BattleEntry::description));
        verify(logger, times(1)).log(contains("Fireball"));
    }

    @Test
    @DisplayName("T20: Menutup BattleLog memanggil logger.close() tepat satu kali")
    void close_whenCalledOnceOrMore_closesLoggerExactlyOnce() {
        // Arrange
        BattleLog battleLog = new BattleLog(logger);

        // Act
        battleLog.close();
        battleLog.close();

        // Assert
        assertFalse(battleLog.isOpen());
        verify(logger, times(1)).close();
    }

    @Test
    @DisplayName("Mencatat entri setelah BattleLog ditutup melempar IllegalStateException")
    void record_afterClose_throwsIllegalStateException() {
        // Arrange
        BattleLog battleLog = new BattleLog(logger);
        battleLog.close();

        // Act & Assert
        assertThrows(IllegalStateException.class,
                () -> battleLog.record(1, TurnPhase.END, "Borin", "Akhir ronde", 0));
    }

    @Test
    @DisplayName("Browser pada riwayat kosong melempar NoSuchElementException saat next dipanggil")
    void historyBrowser_whenEmpty_throwsOnNextAndPrevious() {
        // Arrange
        BattleLog battleLog = new BattleLog(logger);
        BattleHistoryBrowser browser = battleLog.historyBrowser();

        // Act & Assert
        assertFalse(browser.hasNext());
        assertFalse(browser.hasPrevious());
        assertThrows(NoSuchElementException.class, browser::next);
        assertThrows(NoSuchElementException.class, browser::previous);
    }

    @Test
    @DisplayName("Mengunci perilaku last() dan size() pada banyak entri sebelum refactoring")
    void last_afterMultipleRecords_returnsMostRecentEntryAndAccurateSize() {
        // Arrange
        BattleLog battleLog = new BattleLog(logger);
        BattleEntry first = new BattleEntry(1, TurnPhase.START, "System", "Ronde 1 dimulai", 0);
        BattleEntry middle = new BattleEntry(1, TurnPhase.PLAYER_ACTION, "Borin", "Slash", 14);
        BattleEntry latest = new BattleEntry(1, TurnPhase.END, "System", "Ronde 1 selesai", 0);

        // Act
        battleLog.record(first);
        battleLog.record(middle);
        battleLog.record(latest);

        // Assert
        assertFalse(battleLog.isEmpty());
        assertEquals(3, battleLog.size());
        assertEquals(Optional.of(latest), battleLog.last());
    }

    @Test
    @DisplayName("Riwayat dibatasi maksimal 200 entri dengan membuang entri tertua (ArrayDeque)")
    void record_whenExceedingMaxEntries_evictsOldestEntry() {
        // Arrange
        BattleLog battleLog = new BattleLog(logger);
        int totalEntries = BattleLog.MAX_ENTRIES + 5;

        // Act
        for (int i = 1; i <= totalEntries; i++) {
            battleLog.record(i, TurnPhase.PLAYER_ACTION, "Borin", "Aksi #" + i, i);
        }
        BattleHistoryBrowser browser = battleLog.historyBrowser();
        BattleEntry oldestKept = browser.next();

        // Assert
        assertEquals(BattleLog.MAX_ENTRIES, battleLog.size());
        assertEquals("Aksi #6", oldestKept.description());
        assertEquals(Optional.of("Aksi #" + totalEntries), battleLog.last().map(BattleEntry::description));
    }
}
