package com.dungeonarena.combat;

import com.dungeonarena.entity.Combatant;
import com.dungeonarena.rule.DamageType;
import com.dungeonarena.skill.AttackAction;

import java.util.Objects;

/**
 * Kalkulator damage pertempuran.
 * [KONSEP] Bagian 1 – Dependency Injection melalui konstruktor ({@link RandomGenerator}).
 * [KONSEP] Bagian 5 – Sengaja ditulis sebagai satu method {@link #calculate} yang panjang pada Fase 3
 * agar dapat di-refactor menjadi beberapa method kecil pada Fase 10 dengan pengaman unit test.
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
        int rawDamage = attackPower + action.getBasePower();
        double resistance = defender.resistanceTo(type);
        double typedDamage = rawDamage * resistance;

        boolean critical = rng.nextDouble() < CRIT_CHANCE;
        double critMultiplier = critical ? CRIT_MULTIPLIER : 1.0;
        long scaledDamage = Math.round(typedDamage * critMultiplier);

        int afterDefense = (int) Math.max(0L, scaledDamage - defender.getDefense());
        int finalDamage;
        if (resistance <= 0.0) {
            finalDamage = 0;
        } else {
            finalDamage = Math.max(1, afterDefense);
        }

        return new DamageResult(finalDamage, critical, type);
    }
}
