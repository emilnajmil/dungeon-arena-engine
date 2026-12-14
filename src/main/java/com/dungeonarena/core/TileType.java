package com.dungeonarena.core;

/**
 * Jenis petak (tile) di dalam sebuah ruangan dungeon.
 * [KONSEP] Bagian 3 – Enum menggantikan magic string jenis petak.
 */
public enum TileType {
    FLOOR("Lantai"),
    TRAP("Jebakan"),
    LOOT("Peti Loot"),
    BOSS_GATE("Gerbang Boss");

    private final String displayName;

    TileType(String displayName) {
        this.displayName = displayName;
    }

    /** @return nama jenis petak dalam bahasa Indonesia */
    public String getDisplayName() {
        return displayName;
    }
}
