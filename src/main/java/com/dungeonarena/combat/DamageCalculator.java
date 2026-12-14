package com.dungeonarena.combat;

import com.dungeonarena.entity.Combatant;
import com.dungeonarena.rule.DamageType;
import com.dungeonarena.skill.AttackAction;

import java.util.Objects;

/**
 * Kalkulator damage pertempuran.
 * [KONSEP] Bagian 1 – Dependency Injection melalui konstruktor ({@link RandomGenerator}).
 * [KONSEP] Bagian 5 – Method {@link #calculate} telah di-refactor aman pada Fase 10 dari satu
 * method panjang menjadi lima method helper {@code private} tanpa mengubah satu pun unit test.
 */
public class DamageCalculator {

    public static final double CRIT_CHANCE = 0.15;
    public static final double CRIT_MULTIPLIER = 1.5;

    private final RandomGenerator rng;

    /**
     * @param rng sumber angka acak yang diinjeksi untuk peluang critical hit
     */
    public DamageCalculator(RandomGenerator rng) {
        this.rng = Objects.requireNonNull(rng, "rng");
    }

    /**
     * Menghitung damage final berdasarkan attack power, kekuatan dasar skill,
     * resistance target, peluang critical hit, dan defense target.
     *
     * @param attacker    pelaku serangan
     * @param attackPower kekuatan serangan pelaku (termasuk bonus senjata/buff)
     * @param defender    target serangan
     * @param action      aksi/skill yang digunakan
     * @return hasil perhitungan damage
     */
    public DamageResult calculate(Combatant attacker, int attackPower, Combatant defender,
                                  AttackAction action) {
        Objects.requireNonNull(attacker, "attacker");
        Objects.requireNonNull(defender, "defender");
        Objects.requireNonNull(action, "action");
        if (attackPower < 0) {
            throw new IllegalArgumentException("Attack power tidak boleh negatif: " + attackPower);
        }

        DamageType type = action.getDamageType();
        int rawDamage = computeRawDamage(attackPower, action);
        double resistance = defender.resistanceTo(type);
        double typedDamage = applyResistance(rawDamage, resistance);

        // Hitung critical sebelum mengurangi defense target
        boolean critical = rollCritical();
        long scaledDamage = Math.round(typedDamage * (critical ? CRIT_MULTIPLIER : 1.0));
        int afterDefense = applyDefense(scaledDamage, defender.getDefense());
        int finalDamage = clampMinimum(afterDefense, resistance);

        return new DamageResult(finalDamage, critical, type);
    }

    private int computeRawDamage(int attackPower, AttackAction action) {
        return attackPower + action.getBasePower();
    }

    private double applyResistance(int rawDamage, double resistance) {
        return rawDamage * resistance;
    }

    private boolean rollCritical() {
        return rng.nextDouble() < CRIT_CHANCE;
    }

    private int applyDefense(long damage, int defense) {
        return (int) Math.max(0L, damage - defense);
    }

    private int clampMinimum(int damage, double resistance) {
        if (resistance <= 0.0) {
            return 0;
        }
        return Math.max(1, damage);
    }
}
