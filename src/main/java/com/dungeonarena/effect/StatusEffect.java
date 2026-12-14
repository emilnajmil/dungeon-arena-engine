package com.dungeonarena.effect;

import com.dungeonarena.entity.Combatant;

/**
 * Efek status yang menempel pada sebuah {@link Combatant} selama beberapa ronde.
 * [KONSEP] Bagian 1 – Abstraksi: pemilik efek tidak perlu tahu jenis efek konkret.
 */
public interface StatusEffect {

    /** @return nama efek untuk log, misalnya {@code "Racun"} */
    String getName();

    /**
     * Menjalankan efek satu kali di awal ronde, lalu mengurangi sisa durasi.
     *
     * @param target pemilik efek
     */
    void tick(Combatant target);

    /** @return sisa ronde efek ini aktif */
    int getRemainingTurns();

    /** @return {@code true} jika efek sudah habis dan boleh dihapus */
    default boolean isExpired() {
        return getRemainingTurns() <= 0;
    }
}
