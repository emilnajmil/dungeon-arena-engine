package com.dungeonarena.entity;

import com.dungeonarena.rule.DamageType;

/**
 * Wahana taktis "Ironclad". Memakai <b>fuel</b> (bukan mana) untuk skill-nya.
 * [KONSEP] Bagian 1 – Abstraksi: unit non-hero tetap sebuah {@link Combatant}, sehingga
 * engine dan {@code AttackAction} berlaku sama untuknya.
 * Mesin kebal racun ({@code resistanceTo(POISON) == 0}) tetapi tetap menerima efek (LSP).
 */
public class SiegeMech extends AbstractCombatant {

    private static final double POISON_IMMUNE = 0.0;

    private final int maxFuel;
    private final int armorPlating;
    private int fuel;

    /**
     * @param name         nama mech
     * @param maxHp        HP maksimum
     * @param baseAttack   serangan dasar
     * @param defense      pertahanan dasar
     * @param speed        kecepatan
     * @param maxFuel      kapasitas bahan bakar, harus {@code >= 0}
     * @param armorPlating pelat baja tambahan yang menambah pertahanan, harus {@code >= 0}
     */
    public SiegeMech(String name, int maxHp, int baseAttack, int defense, int speed,
                     int maxFuel, int armorPlating) {
        super(name, maxHp, baseAttack, defense, speed);
        if (maxFuel < 0 || armorPlating < 0) {
            throw new IllegalArgumentException("Fuel dan armor tidak boleh negatif");
        }
        this.maxFuel = maxFuel;
        this.fuel = maxFuel;
        this.armorPlating = armorPlating;
    }

    /** @return pertahanan dasar ditambah pelat baja */
    @Override
    public int getDefense() {
        return defense + armorPlating;
    }

    @Override
    public double resistanceTo(DamageType type) {
        return type == DamageType.POISON ? POISON_IMMUNE : super.resistanceTo(type);
    }

    /**
     * @param amount jumlah fuel yang dipakai, harus {@code 0 <= amount <= getFuel()}
     */
    public void consumeFuel(int amount) {
        if (amount < 0 || amount > fuel) {
            throw new IllegalArgumentException("Pemakaian fuel tidak valid: " + amount);
        }
        fuel -= amount;
    }

    /** @param amount jumlah isi ulang, harus {@code >= 0}; dipotong pada kapasitas */
    public void refuel(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Isi ulang fuel tidak boleh negatif: " + amount);
        }
        fuel = Math.min(maxFuel, fuel + amount);
    }

    public int getFuel() {
        return fuel;
    }

    public int getMaxFuel() {
        return maxFuel;
    }

    public int getArmorPlating() {
        return armorPlating;
    }
}
