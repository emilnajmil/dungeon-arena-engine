package com.dungeonarena.log;

/**
 * Tujuan penulisan log pertempuran (konsol, file, atau mock saat test).
 * [KONSEP] Bagian 5 – Interface untuk dependency injection: BattleLog menerima CombatLogger
 * lewat konstruktor, sehingga test bisa memakai mock dan memverifikasi panggilan
 * tanpa menyentuh sistem berkas.
 */
public interface CombatLogger {

    /**
     * Menulis satu baris log.
     *
     * @param message isi log
     */
    void log(String message);

    /** Menutup sumber daya yang dipakai logger (jika ada). */
    void close();
}
