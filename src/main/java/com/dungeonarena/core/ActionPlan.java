package com.dungeonarena.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Optional;

/**
 * Daftar rencana aksi tim pada fase {@link com.dungeonarena.rule.TurnPhase#PLANNING}.
 * [KONSEP] Bagian 2 – Memanfaatkan {@link ListIterator} dari ujung belakang daftar
 * ({@code listIterator(size())} → {@code previous()} → {@code remove()}) untuk
 * membatalkan aksi terakhir yang direncanakan pemain.
 */
public class ActionPlan {

    private final List<PlannedAction> planned;

    public ActionPlan() {
        this.planned = new ArrayList<>();
    }

    /**
     * Menambahkan satu aksi terencana ke akhir daftar.
     *
     * @param action aksi yang direncanakan, tidak boleh {@code null}
     */
    public void add(PlannedAction action) {
        planned.add(Objects.requireNonNull(action, "action tidak boleh null"));
    }

    /**
     * Membatalkan dan mengembalikan aksi terakhir yang ditambahkan menggunakan {@link ListIterator}.
     *
     * @return aksi yang dibatalkan, atau {@link Optional#empty()} jika rencana kosong
     */
    public Optional<PlannedAction> undoLast() {
        ListIterator<PlannedAction> iterator = planned.listIterator(planned.size());
        if (!iterator.hasPrevious()) {
            return Optional.empty();
        }
        PlannedAction removed = iterator.previous();
        iterator.remove();
        return Optional.of(removed);
    }

    /** @return tampilan read-only dari seluruh rencana aksi sesuai urutan penambahan */
    public List<PlannedAction> getAll() {
        return Collections.unmodifiableList(planned);
    }

    /** @return jumlah aksi yang direncanakan */
    public int size() {
        return planned.size();
    }

    /** @return {@code true} jika belum ada aksi yang direncanakan */
    public boolean isEmpty() {
        return planned.isEmpty();
    }

    /** Menghapus seluruh rencana aksi (misalnya di akhir ronde). */
    public void clear() {
        planned.clear();
    }
}
