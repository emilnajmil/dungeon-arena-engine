package com.dungeonarena.core;

import com.dungeonarena.entity.Combatant;
import com.dungeonarena.skill.AttackAction;

import java.util.List;
import java.util.Objects;

/**
 * Representasi satu aksi yang direncanakan pada fase {@link com.dungeonarena.rule.TurnPhase#PLANNING}.
 * [KONSEP] Bagian 2 – Elemen yang disimpan di {@link ActionPlan} dan dapat dibatalkan
 * dari belakang menggunakan {@link java.util.ListIterator}.
 *
 * @param actor   pelaku aksi
 * @param action  aksi/skill yang dipilih
 * @param targets daftar target (disalin menjadi daftar tidak dapat diubah)
 */
public record PlannedAction(
        Combatant actor,
        AttackAction action,
        List<Combatant> targets
) {

    public PlannedAction {
        Objects.requireNonNull(actor, "actor tidak boleh null");
        Objects.requireNonNull(action, "action tidak boleh null");
        targets = List.copyOf(Objects.requireNonNull(targets, "targets tidak boleh null"));
        if (targets.isEmpty()) {
            throw new IllegalArgumentException("targets minimal harus berisi satu target");
        }
    }

    /** Konstruktor ringkas untuk aksi dengan satu target. */
    public PlannedAction(Combatant actor, AttackAction action, Combatant singleTarget) {
        this(actor, action, List.of(Objects.requireNonNull(singleTarget, "singleTarget tidak boleh null")));
    }
}
