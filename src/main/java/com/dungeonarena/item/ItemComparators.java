package com.dungeonarena.item;

import java.util.Comparator;
import java.util.Objects;

/**
 * Kumpulan comparator siap pakai dan pembantu penggabungan comparator untuk {@link LootItem}.
 * [KONSEP] Bagian 2 – Comparator multi-kriteria (rarity → weight → name) dan metode varargs
 * dengan {@link SafeVarargs}.
 */
public final class ItemComparators {

    /** Mengurutkan item dari rarity tertinggi ke terendah. */
    public static final Comparator<LootItem> BY_RARITY_DESC =
            Comparator.comparingInt((LootItem item) -> item.getRarity().getRank()).reversed();

    /** Mengurutkan item dari berat teringan ke terberat. */
    public static final Comparator<LootItem> BY_WEIGHT_ASC =
            Comparator.comparingDouble(LootItem::getWeight);

    /** Mengurutkan item berdasarkan nama secara alfabetis. */
    public static final Comparator<LootItem> BY_NAME =
            Comparator.comparing(LootItem::getName);

    private ItemComparators() {
    }

    /**
     * Menggabungkan beberapa comparator secara berurutan (kriteria pertama diprioritaskan,
     * kriteria berikutnya menjadi tie-breaker).
     *
     * @param comparators daftar comparator yang akan dirangkai
     * @param <T>         tipe objek yang dibandingkan
     * @return comparator gabungan
     */
    @SafeVarargs
    public static <T> Comparator<T> chain(Comparator<T>... comparators) {
        Objects.requireNonNull(comparators, "comparators");
        if (comparators.length == 0) {
            return (a, b) -> 0;
        }
        Comparator<T> combined = Objects.requireNonNull(comparators[0], "comparator[0]");
        for (int i = 1; i < comparators.length; i++) {
            combined = combined.thenComparing(
                    Objects.requireNonNull(comparators[i], "comparator[" + i + "]"));
        }
        return combined;
    }
}
