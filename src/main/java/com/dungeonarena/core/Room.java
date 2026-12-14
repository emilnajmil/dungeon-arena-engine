package com.dungeonarena.core;

import com.dungeonarena.entity.Enemy;
import com.dungeonarena.item.LootItem;
import com.dungeonarena.rule.DamageType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Satu ruangan di dalam dungeon (misalnya Training Hall, Crypt of Bones, Dragon's Lair).
 * [KONSEP] Bagian 1 – Composition:
 * <ul>
 *   <li>{@code Room ◆── Tile[]}: array {@code tiles} dibuat di dalam konstruktor Room,
 *       getter mengembalikan salinan defensif, dan {@link #destroy()} mengosongkan referensinya.</li>
 *   <li>{@code Room ◆── Trap}: jebakan dibuat lewat {@link #addTrap} milik Room dan ikut musnah di {@link #destroy()}.</li>
 * </ul>
 * [KONSEP] Bagian 1 – Aggregation: {@code Room ◇── Enemy} (musuh dibuat di luar lalu diserahkan ke Room).
 * [KONSEP] Bagian 1 – Atribut terderivasi {@code /isCleared} (semua musuh tumbang).
 * [KONSEP] Bagian 2 – Array objek {@code Tile[]} berukuran tetap ({@code tiles.length}).
 */
public class Room {

    private final String name;
    private final int roundLimit;
    private Tile[] tiles;
    private final List<Trap> traps = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<LootItem> loot = new ArrayList<>();
    private boolean destroyed;

    /**
     * Membuat ruangan tanpa batas ronde.
     *
     * @param name       nama ruangan
     * @param tileLength jumlah petak (panjang ruangan), harus {@code > 0}
     */
    public Room(String name, int tileLength) {
        this(name, tileLength, 0);
    }

    /**
     * @param name       nama ruangan
     * @param tileLength jumlah petak (panjang ruangan), harus {@code > 0}
     * @param roundLimit batas ronde (0 jika tidak ada batas, contoh: Training Hall = 3)
     */
    public Room(String name, int tileLength, int roundLimit) {
        if (tileLength <= 0) {
            throw new IllegalArgumentException("Panjang ruangan harus > 0: " + tileLength);
        }
        if (roundLimit < 0) {
            throw new IllegalArgumentException("Batas ronde tidak boleh negatif: " + roundLimit);
        }
        this.name = Objects.requireNonNull(name, "name");
        this.roundLimit = roundLimit;
        this.tiles = new Tile[tileLength];
        for (int i = 0; i < tileLength; i++) {
            this.tiles[i] = new Tile(i, TileType.FLOOR);
        }
    }

    /**
     * Membuat dan memasang jebakan internal (composition).
     *
     * @param position   indeks petak ({@code 0 <= position < tileCount})
     * @param trapName   nama jebakan
     * @param damage     damage jebakan
     * @param damageType jenis damage
     * @return jebakan yang baru dibuat
     */
    public Trap addTrap(int position, String trapName, int damage, DamageType damageType) {
        ensureActive();
        if (position < 0 || position >= tiles.length) {
            throw new IllegalArgumentException("Posisi jebakan di luar ruangan: " + position);
        }
        Trap trap = new Trap(position, trapName, damage, damageType);
        traps.add(trap);
        tiles[position].setType(TileType.TRAP);
        return trap;
    }

    /** Menambahkan musuh yang dibuat di luar ruangan (aggregation). */
    public void addEnemy(Enemy enemy) {
        ensureActive();
        enemies.add(Objects.requireNonNull(enemy, "enemy"));
    }

    /** Menambahkan item loot yang bisa diambil setelah ruangan selesai. */
    public void addLoot(LootItem item) {
        ensureActive();
        loot.add(Objects.requireNonNull(item, "item"));
    }

    /**
     * Menghancurkan ruangan dan memusnahkan seluruh bagian composition ({@code tiles} dan {@code traps}).
     */
    public void destroy() {
        if (tiles != null) {
            Arrays.fill(tiles, null);
            tiles = null;
        }
        traps.clear();
        destroyed = true;
    }

    /** Atribut terderivasi {@code /isCleared}: bernilai {@code true} jika semua musuh sudah tumbang. */
    public boolean isCleared() {
        return enemies.stream().noneMatch(Enemy::isAlive);
    }

    /**
     * @param currentRound nomor ronde saat ini (mulai dari 1)
     * @return {@code true} jika semua musuh kalah atau batas ronde tercapai
     */
    public boolean isCompleted(int currentRound) {
        return isCleared() || (roundLimit > 0 && currentRound >= roundLimit);
    }

    /** @return salinan defensif array {@code Tile[]} agar array internal tidak bocor */
    public Tile[] getTiles() {
        return tiles == null ? new Tile[0] : Arrays.copyOf(tiles, tiles.length);
    }

    /** @return panjang tetap ruangan ({@code tiles.length}), atau 0 jika sudah dihancurkan */
    public int getTileCount() {
        return tiles == null ? 0 : tiles.length;
    }

    public List<Trap> getTraps() {
        return Collections.unmodifiableList(traps);
    }

    public List<Enemy> getEnemies() {
        return Collections.unmodifiableList(enemies);
    }

    public List<LootItem> getLoot() {
        return Collections.unmodifiableList(loot);
    }

    public String getName() {
        return name;
    }

    public int getRoundLimit() {
        return roundLimit;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    private void ensureActive() {
        if (destroyed) {
            throw new IllegalStateException("Ruangan " + name + " sudah dihancurkan");
        }
    }
}
