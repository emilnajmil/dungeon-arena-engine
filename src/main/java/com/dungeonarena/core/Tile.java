package com.dungeonarena.core;

import java.util.Objects;

/**
 * Satu petak di dalam {@link Room}.
 * [KONSEP] Bagian 1 – Sisi "bagian" pada Composition {@code Room ◆── Tile[]}:
 * konstruktor bersifat package-private agar hanya dibuat di dalam {@link Room}
 * dan tidak punya siklus hidup mandiri di luar ruangan.
 */
public class Tile {

    private final int index;
    private TileType type;

    Tile(int index, TileType type) {
        if (index < 0) {
            throw new IllegalArgumentException("Indeks tile tidak boleh negatif: " + index);
        }
        this.index = index;
        this.type = Objects.requireNonNull(type, "type");
    }

    void setType(TileType type) {
        this.type = Objects.requireNonNull(type, "type");
    }

    public int getIndex() {
        return index;
    }

    public TileType getType() {
        return type;
    }

    @Override
    public String toString() {
        return "Tile#" + index + "[" + type.getDisplayName() + "]";
    }
}
