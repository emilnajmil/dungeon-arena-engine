package com.dungeonarena.item;

import com.dungeonarena.exception.InventoryFullException;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Kantong loot generik berkapasitas terbatas.
 * [KONSEP] Bagian 2 – Generics dengan type bound ({@code T extends LootItem}), {@link ArrayList}
 * dinamis yang memisahkan {@code size()} dari {@code capacity}, serta wildcard
 * {@code ? extends} (membaca/producer) dan {@code ? super} (menulis/consumer).
 * [KONSEP] Bagian 1 – Atribut terderivasi {@code /totalWeight} dihitung dari seluruh item aktif.
 *
 * @param <T> tipe item yang disimpan, harus subtipe {@link LootItem}
 */
public class LootBag<T extends LootItem> implements Iterable<T> {

    private final ArrayList<T> items;
    private final int capacity;

    /**
     * @param capacity kapasitas maksimum item di dalam kantong, harus {@code > 0}
     */
    public LootBag(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Kapasitas kantong harus lebih dari 0: " + capacity);
        }
        this.capacity = capacity;
        this.items = new ArrayList<>();
    }

    /**
     * Menambahkan item ke kantong jika kapasitas belum penuh.
     *
     * @param item item yang akan dimasukkan
     * @throws InventoryFullException jika {@code size() >= capacity}
     */
    public void add(T item) throws InventoryFullException {
        Objects.requireNonNull(item, "item");
        if (items.size() >= capacity) {
            throw new InventoryFullException(capacity);
        }
        items.add(item);
    }

    /**
     * Menghapus satu kemunculan item dari kantong.
     *
     * @param item item yang akan dihapus
     * @return {@code true} jika item ditemukan dan berhasil dihapus
     */
    public boolean remove(T item) {
        return items.remove(item);
    }

    /** @return jumlah item yang saat ini tersimpan di kantong */
    public int size() {
        return items.size();
    }

    /** @return kapasitas maksimum kantong */
    public int getCapacity() {
        return capacity;
    }

    /** @return {@code true} jika kantong tidak memiliki item */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Atribut terderivasi {@code /totalWeight}: total berat seluruh item di kantong.
     *
     * @return jumlah berat semua item
     */
    public double getTotalWeight() {
        double total = 0.0;
        for (T item : items) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * Menghitung total nilai jual koleksi item apa pun yang merupakan subtipe {@link LootItem}.
     * [KONSEP] Bagian 2 – Upper-bounded wildcard ({@code ? extends LootItem}) untuk membaca koleksi.
     *
     * @param items koleksi sumber item
     * @return total nilai seluruh item
     */
    public static double totalValue(Collection<? extends LootItem> items) {
        Objects.requireNonNull(items, "items");
        double total = 0.0;
        for (LootItem item : items) {
            if (item != null) {
                total += item.getValue();
            }
        }
        return total;
    }

    /**
     * Memindahkan seluruh isi kantong ke wadah tujuan, lalu mengosongkan kantong ini.
     * [KONSEP] Bagian 2 – Lower-bounded wildcard ({@code ? super T}) untuk menulis elemen ke wadah
     * bertipe sama atau supertipe (misalnya {@code LootBag<Weapon>} ke {@code List<LootItem>}).
     *
     * @param destination wadah tujuan penerima item
     */
    public void transferAllTo(Collection<? super T> destination) {
        Objects.requireNonNull(destination, "destination");
        destination.addAll(items);
        items.clear();
    }

    /**
     * Mengembalikan salinan daftar item yang diurutkan memakai comparator yang diberikan.
     *
     * @param comparator aturan pengurutan
     * @return daftar baru berisi item yang sudah terurut
     */
    public List<T> sorted(Comparator<? super T> comparator) {
        Objects.requireNonNull(comparator, "comparator");
        List<T> copy = new ArrayList<>(items);
        copy.sort(comparator);
        return copy;
    }

    /**
     * Mengembalikan salinan daftar item yang diurutkan sesuai urutan bawaan ({@link Comparable}).
     *
     * @return daftar baru berisi item terurut (rarity menurun, lalu power menurun, lalu nama)
     */
    public List<T> sortedNatural() {
        List<T> copy = new ArrayList<>(items);
        Collections.sort(copy);
        return copy;
    }

    @Override
    public Iterator<T> iterator() {
        return Collections.unmodifiableList(items).iterator();
    }
}
