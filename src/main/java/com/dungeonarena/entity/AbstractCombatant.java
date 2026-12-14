package com.dungeonarena.entity;

import com.dungeonarena.effect.StatusEffect;
import com.dungeonarena.rule.DamageType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Kerangka umum semua Combatant.
 * [KONSEP] Bagian 1 – Abstraksi (kelas abstrak) dan visibilitas UML: atribut {@code protected} (#)
 * untuk subkelas, {@code private} (-) untuk detail internal, method {@code public} (+).
 * Atribut terderivasi {@code /isAlive} dihitung dari {@code currentHp > 0}, tidak disimpan.
 * [KONSEP] Bagian 2 – {@link #onRoundStart()} menghapus efek kedaluwarsa memakai {@link Iterator#remove()}.
 * [KONSEP] Bagian 4 – {@link #takeDamage} memvalidasi argumen publik dengan exception,
 * lalu menjaga invarian internal HP dengan {@code assert}.
 */
public abstract class AbstractCombatant implements Combatant {

    protected final String name;
    protected final int maxHp;
    protected int currentHp;
    protected final int baseAttack;
    protected final int defense;
    protected final int speed;
    private final List<StatusEffect> statusEffects = new ArrayList<>();

    /**
     * @param name       nama tampilan
     * @param maxHp      HP maksimum, harus {@code > 0}
     * @param baseAttack serangan dasar, harus {@code >= 0}
     * @param defense    pertahanan, harus {@code >= 0}
     * @param speed      kecepatan, harus {@code >= 0}
     */
    protected AbstractCombatant(String name, int maxHp, int baseAttack, int defense, int speed) {
        if (maxHp <= 0 || baseAttack < 0 || defense < 0 || speed < 0) {
            throw new IllegalArgumentException("Statistik " + name + " tidak valid");
        }
        this.name = Objects.requireNonNull(name, "name");
        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.baseAttack = baseAttack;
        this.defense = defense;
        this.speed = speed;
    }

    /**
     * Template tetap ({@code final}) agar tidak ada subtipe yang bisa melanggar kontrak HP.
     * Urutan: validasi argumen → potong ke HP tersisa → kurangi HP → assert invarian → hook.
     */
    @Override
    public final int takeDamage(int amount, DamageType type) {
        if (amount < 0) {
            throw new IllegalArgumentException("Damage tidak boleh negatif: " + amount);
        }
        int effective = Math.min(amount, currentHp);
        currentHp -= effective;
        assert currentHp >= 0 && currentHp <= maxHp : "HP keluar batas: " + currentHp;
        onDamaged(effective, type);
        return effective;
    }

    /**
     * Memulihkan HP tanpa melebihi maksimum. Combatant yang sudah tumbang tidak bisa dipulihkan.
     *
     * @param amount jumlah pemulihan, harus {@code >= 0}
     * @return HP yang benar-benar pulih
     */
    public final int heal(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Pemulihan tidak boleh negatif: " + amount);
        }
        if (!isAlive()) {
            return 0;
        }
        int healed = Math.min(amount, maxHp - currentHp);
        currentHp += healed;
        assert currentHp > 0 && currentHp <= maxHp : "HP keluar batas: " + currentHp;
        return healed;
    }

    /** Hook opsional setelah menerima damage, misalnya untuk pergantian fase boss. */
    protected void onDamaged(int effectiveDamage, DamageType type) {
        // Bawaan: tidak melakukan apa pun.
    }

    @Override
    public void applyStatus(StatusEffect effect) {
        statusEffects.add(Objects.requireNonNull(effect, "effect"));
    }

    /** Bawaan: tidak punya kelemahan maupun ketahanan. */
    @Override
    public double resistanceTo(DamageType type) {
        return 1.0;
    }

    /** Menjalankan setiap efek status, lalu menghapus yang kedaluwarsa dengan {@code Iterator}. */
    @Override
    public void onRoundStart() {
        Iterator<StatusEffect> it = statusEffects.iterator();
        while (it.hasNext()) {
            StatusEffect effect = it.next();
            effect.tick(this);
            if (effect.isExpired()) {
                it.remove();
            }
        }
    }

    /** @return tampilan baca-saja dari efek status yang aktif */
    public List<StatusEffect> getStatusEffects() {
        return Collections.unmodifiableList(statusEffects);
    }

    /** @return serangan yang dipakai saat menyerang; subkelas boleh menambah bonus */
    public int getAttackPower() {
        return baseAttack;
    }

    /** Atribut terderivasi {@code /isAlive}. */
    @Override
    public boolean isAlive() {
        return currentHp > 0;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public int getCurrentHp() {
        return currentHp;
    }

    @Override
    public int getMaxHp() {
        return maxHp;
    }

    @Override
    public int getDefense() {
        return defense;
    }

    @Override
    public int getSpeed() {
        return speed;
    }

    @Override
    public String toString() {
        return name + " [HP " + currentHp + "/" + maxHp + "]";
    }
}
