package com.dungeonarena.core;

import com.dungeonarena.entity.Combatant;
import com.dungeonarena.entity.Goblin;
import com.dungeonarena.skill.FireballSkill;
import com.dungeonarena.skill.FrostBoltSkill;
import com.dungeonarena.skill.SlashSkill;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pengujian unit untuk {@link ActionPlan} dan {@link PlannedAction} (T21–T22).
 * [KONSEP] Bagian 2 – Verifikasi pembatalan aksi terakhir memakai {@link java.util.ListIterator}.
 */
@ExtendWith(MockitoExtension.class)
class ActionPlanTest {

    @Mock
    Combatant borin;

    @Mock
    Combatant aria;

    @Mock
    Combatant lyra;

    @Test
    @DisplayName("T21: Menambah 3 rencana lalu undoLast menghapus rencana ke-3 dan menyisakan 2")
    void undoLast_afterAddingThreePlannedActions_removesThirdAndLeavesTwo() {
        // Arrange
        ActionPlan plan = new ActionPlan();
        Goblin goblin = new Goblin(30);
        PlannedAction first = new PlannedAction(borin, new SlashSkill(), goblin);
        PlannedAction second = new PlannedAction(aria, new FireballSkill(), goblin);
        PlannedAction third = new PlannedAction(lyra, new FrostBoltSkill(), goblin);
        plan.add(first);
        plan.add(second);
        plan.add(third);

        // Act
        Optional<PlannedAction> undone = plan.undoLast();

        // Assert
        assertTrue(undone.isPresent());
        assertEquals(third, undone.get());
        assertEquals(2, plan.size());
        assertEquals(List.of(first, second), plan.getAll());
    }

    @Test
    @DisplayName("T22: undoLast pada rencana kosong mengembalikan Optional.empty()")
    void undoLast_whenPlanIsEmpty_returnsEmptyOptional() {
        // Arrange
        ActionPlan plan = new ActionPlan();

        // Act
        Optional<PlannedAction> undone = plan.undoLast();

        // Assert
        assertTrue(undone.isEmpty());
        assertTrue(plan.isEmpty());
    }
}
