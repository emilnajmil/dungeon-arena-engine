package com.dungeonarena.exception;

/**
 * Dilempar ketika item ditambahkan ke LootBag yang sudah penuh.
 * [KONSEP] Bagian 4 – Custom checked exception.
 * [KONSEP] Bagian 2 – Membedakan kapasitas ({@code capacity}) dari jumlah elemen aktif ({@code size()}).
 */
public class InventoryFullException extends GameException {

    private static final long serialVersionUID = 1L;

    private final int capacity;

    /**
     * @param capacity kapasitas maksimum kantong yang sudah tercapai
     */
    public InventoryFullException(int capacity) {
        super(String.format("Inventory penuh (kapasitas %d)", capacity));
        this.capacity = capacity;
    }

    public int getCapacity() {
        return capacity;
    }
}
