package com.dungeonarena.log;

import com.dungeonarena.rule.TurnPhase;

import java.util.Objects;

/**
 * Satu catatan peristiwa pertempuran yang tidak dapat diubah (immutable).
 * [KONSEP] Bagian 2 – Elemen data yang disimpan di {@link BattleLog} dan ditelusuri
 * maju-mundur melalui {@link BattleHistoryBrowser}.
 *
 * @param round       nomor ronde pertempuran (minimal 0 untuk peristiwa pra-pertempuran)
 * @param phase       fase giliran saat peristiwa terjadi
 * @param actorName   nama pelaku aksi
 * @param description deskripsi singkat peristiwa (misalnya nama skill atau efek)
 * @param amount      besaran numerik terkait (misalnya damage atau pemulihan)
 */
public record BattleEntry(
        int round,
        TurnPhase phase,
        String actorName,
        String description,
        int amount
) {

    public BattleEntry {
        if (round < 0) {
            throw new IllegalArgumentException("Nomor ronde tidak boleh negatif: " + round);
        }
        Objects.requireNonNull(phase, "phase tidak boleh null");
        if (actorName == null || actorName.isBlank()) {
            throw new IllegalArgumentException("actorName tidak boleh kosong");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("description tidak boleh kosong");
        }
    }

    /**
     * Memformat entri menjadi satu baris teks berbahasa Indonesia untuk dicatat ke logger.
     *
     * @return teks ringkas berisi ronde, fase, pelaku, deskripsi, dan besaran
     */
    public String format() {
        return "[Ronde " + round + " | " + phase.getDisplayName() + "] "
                + actorName + ": " + description + " (" + amount + ")";
    }
}
