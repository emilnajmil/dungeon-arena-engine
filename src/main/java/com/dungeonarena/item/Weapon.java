package com.dungeonarena.item;

import com.dungeonarena.rule.DamageType;

import java.util.Objects;

/**
 * Senjata yang bisa dipasang hero.
 * [KONSEP] Bagian 1 – Sisi "bagian" pada aggregation Hero ◇── Weapon: objek senjata hidup
 * independen dari Hero (bisa berpindah ke LootBag atau hero lain).
 */
public class Weapon extends LootItem {

    private final int attackBonus;
    private final DamageType damageType;

    /**
     * @param name        nama senjata
     * @param rarity      kelangkaan
     * @param weight      berat
     * @param value       nilai jual
     * @param attackBonus tambahan serangan, harus {@code >= 0}
     * @param damageType  jenis damage senjata
     */
    public Weapon(String name, Rarity rarity, double weight, int value, int attackBonus,
                  DamageType damageType) {
        super(name, rarity, weight, value);
        if (attackBonus < 0) {
            throw new IllegalArgumentException("Bonus serangan tidak boleh negatif: " + attackBonus);
        }
        this.attackBonus = attackBonus;
        this.damageType = Objects.requireNonNull(damageType, "damageType");
    }

    /** @return bonus serangan sebagai power senjata */
    @Override
    public int getPower() {
        return attackBonus;
    }

    public int getAttackBonus() {
        return attackBonus;
    }

    public DamageType getDamageType() {
        return damageType;
    }
}
