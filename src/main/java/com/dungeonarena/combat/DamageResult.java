package com.dungeonarena.combat;

import com.dungeonarena.rule.DamageType;

import java.util.Objects;

/**
 * Hasil perhitungan satu kali kalkulasi damage.
 *
 * @param amount   nilai damage final setelah resistance, critical, defense, dan batas minimum
 * @param critical {@code true} jika serangan menghasilkan critical hit
 * @param type     jenis damage yang digunakan
 */
public record DamageResult(int amount, boolean critical, DamageType type) {

    public DamageResult {
        if (amount < 0) {
            throw new IllegalArgumentException("Damage tidak boleh negatif: " + amount);
        }
        Objects.requireNonNull(type, "type");
    }
}
