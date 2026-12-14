package com.dungeonarena.item;

import java.util.Objects;

/**
 * Kelas dasar semua item loot.
 * [KONSEP] Bagian 2 – Comparable: urutan bawaan item adalah rarity menurun, lalu power menurun,
 * lalu nama (agar urutan stabil). {@code equals}/{@code hashCode} berdasarkan name + rarity;
 * diasumsikan satu pasangan name + rarity selalu punya power yang sama, sehingga
 * {@code compareTo == 0} sejalan dengan {@code equals}.
 */
public abstract class LootItem implements Comparable<LootItem> {

    private final String name;
    private final Rarity rarity;
    private final double weight;
    private final int value;

    /**
     * @param name   nama item
     * @param rarity kelangkaan
     * @param weight berat, harus {@code >= 0}
     * @param value  nilai jual, harus {@code >= 0}
     */
    protected LootItem(String name, Rarity rarity, double weight, int value) {
        if (weight < 0 || value < 0) {
            throw new IllegalArgumentException("Berat dan nilai item tidak boleh negatif");
        }
        this.name = Objects.requireNonNull(name, "name");
        this.rarity = Objects.requireNonNull(rarity, "rarity");
        this.weight = weight;
        this.value = value;
    }

    /** @return kekuatan item (bonus serangan untuk senjata, jumlah pemulihan untuk ramuan) */
    public abstract int getPower();

    @Override
    public int compareTo(LootItem other) {
        int byRarity = Integer.compare(other.rarity.getRank(), rarity.getRank());
        if (byRarity != 0) {
            return byRarity;
        }
        int byPower = Integer.compare(other.getPower(), getPower());
        return byPower != 0 ? byPower : name.compareTo(other.name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LootItem other)) {
            return false;
        }
        return name.equals(other.name) && rarity == other.rarity;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, rarity);
    }

    public String getName() {
        return name;
    }

    public Rarity getRarity() {
        return rarity;
    }

    public double getWeight() {
        return weight;
    }

    public int getValue() {
        return value;
    }

    @Override
    public String toString() {
        return name + " (" + rarity + ", power " + getPower() + ")";
    }
}
