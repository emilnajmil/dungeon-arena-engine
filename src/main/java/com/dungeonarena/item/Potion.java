package com.dungeonarena.item;

/**
 * Ramuan penyembuh yang memulihkan HP combatant.
 * [KONSEP] Bagian 2 – Subkelas konkret {@link LootItem} untuk demonstrasi generics
 * {@code LootBag<T extends LootItem>} bersama {@link Weapon}.
 */
public class Potion extends LootItem {

    private final int healAmount;

    /**
     * @param name       nama ramuan
     * @param rarity     kelangkaan
     * @param weight     berat, harus {@code >= 0}
     * @param value      nilai jual, harus {@code >= 0}
     * @param healAmount jumlah HP yang dipulihkan, harus {@code > 0}
     */
    public Potion(String name, Rarity rarity, double weight, int value, int healAmount) {
        super(name, rarity, weight, value);
        if (healAmount <= 0) {
            throw new IllegalArgumentException("Jumlah pemulihan harus lebih dari 0: " + healAmount);
        }
        this.healAmount = healAmount;
    }

    /** @return jumlah pemulihan HP sebagai power ramuan */
    @Override
    public int getPower() {
        return healAmount;
    }

    public int getHealAmount() {
        return healAmount;
    }
}
