package com.dungeonarena.item;

/**
 * Tingkat kelangkaan item loot.
 * [KONSEP] Bagian 3 – Enum dengan field {@code rank} (pengganti magic number 1..5).
 * [KONSEP] Bagian 2 – {@code rank} dipakai sebagai kriteria Comparable/Comparator item.
 */
public enum Rarity {
    COMMON(1),
    UNCOMMON(2),
    RARE(3),
    EPIC(4),
    LEGENDARY(5);

    private final int rank;

    Rarity(int rank) {
        this.rank = rank;
    }

    /** @return peringkat kelangkaan; makin besar makin langka */
    public int getRank() {
        return rank;
    }
}
