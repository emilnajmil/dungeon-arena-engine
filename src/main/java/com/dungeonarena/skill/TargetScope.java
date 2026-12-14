package com.dungeonarena.skill;

/**
 * Cakupan target sebuah aksi serangan.
 * [KONSEP] Bagian 3 – Enum kecil agar BattleEngine tidak perlu mengenali skill konkret
 * (mendukung OCP di Bagian 1).
 */
public enum TargetScope {
    /** Menyerang satu target yang dipilih. */
    SINGLE,
    /** Menyerang semua musuh yang masih hidup. */
    ALL_ENEMIES
}
