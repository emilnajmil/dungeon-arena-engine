package com.dungeonarena.rule;

/**
 * Fase-fase dalam satu ronde pertempuran, sesuai urutan eksekusinya.
 * [KONSEP] Bagian 3 – Enum sebagai pengganti angka/string fase; dipakai pada {@code switch}
 * di BattleEngine dengan {@code default -> assert false}.
 */
public enum TurnPhase {
    START("Awal ronde"),
    PLANNING("Perencanaan"),
    PLAYER_ACTION("Aksi pemain"),
    ENEMY_ACTION("Aksi musuh"),
    END("Akhir ronde");

    private final String displayName;

    TurnPhase(String displayName) {
        this.displayName = displayName;
    }

    /** @return nama fase dalam bahasa Indonesia */
    public String getDisplayName() {
        return displayName;
    }
}
