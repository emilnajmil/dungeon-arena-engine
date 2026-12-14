package com.dungeonarena.log;

import java.util.ArrayList;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Penelusur riwayat pertempuran dua arah (maju dan mundur).
 * [KONSEP] Bagian 2 – Pembungkus {@link ListIterator} untuk navigasi maju-mundur
 * ({@code next()} dan {@code previous()}) tanpa mengekspos struktur daftar internal {@link BattleLog}.
 */
public class BattleHistoryBrowser {

    private final ListIterator<BattleEntry> iterator;

    /**
     * Membuat browser dari salinan daftar entri agar aman terhadap perubahan {@link BattleLog}.
     *
     * @param entries daftar entri riwayat yang akan ditelusuri
     */
    public BattleHistoryBrowser(List<BattleEntry> entries) {
        Objects.requireNonNull(entries, "entries tidak boleh null");
        this.iterator = new ArrayList<>(entries).listIterator();
    }

    /** @return {@code true} jika masih ada entri berikutnya */
    public boolean hasNext() {
        return iterator.hasNext();
    }

    /**
     * Mengambil entri berikutnya dan memajukan kursor.
     *
     * @return entri berikutnya
     * @throws NoSuchElementException jika sudah berada di akhir riwayat
     */
    public BattleEntry next() {
        return iterator.next();
    }

    /** @return {@code true} jika masih ada entri sebelumnya */
    public boolean hasPrevious() {
        return iterator.hasPrevious();
    }

    /**
     * Mengambil entri sebelumnya dan memundurkan kursor.
     *
     * @return entri sebelumnya
     * @throws NoSuchElementException jika sudah berada di awal riwayat
     */
    public BattleEntry previous() {
        return iterator.previous();
    }
}
