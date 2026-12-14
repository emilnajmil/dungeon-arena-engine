package com.dungeonarena.rule;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TurnPhaseTest {

    @Test
    @DisplayName("Urutan TurnPhase sesuai alur satu ronde pertempuran")
    void values_always_followRoundOrder() {
        // Arrange
        TurnPhase[] expected = {TurnPhase.START, TurnPhase.PLANNING, TurnPhase.PLAYER_ACTION,
                TurnPhase.ENEMY_ACTION, TurnPhase.END};

        // Act
        TurnPhase[] actual = TurnPhase.values();

        // Assert
        assertArrayEquals(expected, actual);
    }

    @Test
    @DisplayName("valueOf mengembalikan fase dengan nama tampilan berbahasa Indonesia")
    void valueOf_withPlayerAction_returnsIndonesianDisplayName() {
        // Arrange
        String name = "PLAYER_ACTION";

        // Act
        TurnPhase phase = TurnPhase.valueOf(name);

        // Assert
        assertEquals("Aksi pemain", phase.getDisplayName());
    }
}
