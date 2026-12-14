package com.dungeonarena.log;

import com.dungeonarena.rule.TurnPhase;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Objects;
import java.util.Optional;

/**
 * Penyimpan riwayat peristiwa pertempuran dalam satu sesi permainan.
 * [KONSEP] Bagian 2 – Menggunakan struktur penyimpanan berkapasitas terbatas ({@link ArrayDeque})
 * dan menyediakan {@link BattleHistoryBrowser} berbasis {@link java.util.ListIterator}
 * untuk menelusuri riwayat maju-mundur.
 * [KONSEP] Bagian 5 – Dependency injection: {@link CombatLogger} disuntik lewat konstruktor
 * sehingga dapat di-mock pada unit test. Struktur internal telah di-refactor aman dari
 * {@link ArrayList} ke {@link ArrayDeque} (maksimal {@value #MAX_ENTRIES} entri) pada Fase 10.
 */
public class BattleLog implements AutoCloseable {

    /** Batas maksimum entri riwayat yang disimpan di memori. */
    public static final int MAX_ENTRIES = 200;

    private final Deque<BattleEntry> entries;
    private final CombatLogger logger;
    private boolean open;

    /**
     * Membuat log pertempuran baru dengan logger yang disuntikkan.
     *
     * @param logger tujuan pencatatan log, tidak boleh {@code null}
     */
    public BattleLog(CombatLogger logger) {
        this.logger = Objects.requireNonNull(logger, "logger tidak boleh null");
        this.entries = new ArrayDeque<>(MAX_ENTRIES);
        this.open = true;
    }

    /**
     * Mencatat satu entri baru ke riwayat dan meneruskannya ke {@link CombatLogger}.
     * Jika jumlah entri mencapai {@value #MAX_ENTRIES}, entri tertua dihapus secara otomatis.
     *
     * @param entry entri pertempuran, tidak boleh {@code null}
     * @throws IllegalStateException jika log sudah ditutup
     */
    public void record(BattleEntry entry) {
        ensureOpen();
        Objects.requireNonNull(entry, "entry tidak boleh null");
        if (entries.size() >= MAX_ENTRIES) {
            entries.removeFirst();
        }
        entries.addLast(entry);
        logger.log(entry.format());
    }

    /**
     * Overload praktis untuk mencatat entri baru secara langsung dari komponen-komponennya.
     */
    public void record(int round, TurnPhase phase, String actorName, String description, int amount) {
        record(new BattleEntry(round, phase, actorName, description, amount));
    }

    /** @return jumlah entri yang tersimpan */
    public int size() {
        return entries.size();
    }

    /** @return {@code true} jika belum ada entri yang dicatat */
    public boolean isEmpty() {
        return entries.isEmpty();
    }

    /** @return {@code true} jika log masih terbuka */
    public boolean isOpen() {
        return open;
    }

    /** @return entri terakhir yang dicatat, atau kosong jika riwayat masih kosong */
    public Optional<BattleEntry> last() {
        return Optional.ofNullable(entries.peekLast());
    }

    /**
     * Membuka penelusur riwayat maju-mundur berbasis {@link java.util.ListIterator}.
     *
     * @return instance baru {@link BattleHistoryBrowser}
     */
    public BattleHistoryBrowser historyBrowser() {
        return new BattleHistoryBrowser(new ArrayList<>(entries));
    }

    /**
     * Menandai dimulainya sub-sesi pencatatan (misalnya pemuatan level).
     *
     * @param sessionName nama sesi
     */
    public void openSession(String sessionName) {
        ensureOpen();
        Objects.requireNonNull(sessionName, "sessionName tidak boleh null");
        logger.log("=== Mulai sesi: " + sessionName + " ===");
    }

    /**
     * Menandai berakhirnya sub-sesi pencatatan; aman dipanggil pada blok {@code finally}.
     *
     * @param sessionName nama sesi
     */
    public void closeSession(String sessionName) {
        Objects.requireNonNull(sessionName, "sessionName tidak boleh null");
        if (open) {
            logger.log("=== Akhir sesi: " + sessionName + " ===");
        }
    }

    /**
     * Menutup log dan {@link CombatLogger} di dalamnya. Aman dipanggil lebih dari sekali.
     */
    @Override
    public void close() {
        if (!open) {
            return;
        }
        open = false;
        logger.close();
    }

    private void ensureOpen() {
        if (!open) {
            throw new IllegalStateException("BattleLog sudah ditutup");
        }
    }
}
