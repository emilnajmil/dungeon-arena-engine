package com.dungeonarena.examples.badpractice;

import com.dungeonarena.effect.StatusEffect;
import com.dungeonarena.entity.Combatant;
import com.dungeonarena.rule.DamageType;

/**
 * CONTOH NEGATIF — JANGAN DIPAKAI OLEH GAME.
 *
 * <p>Kelas ini sengaja dibuat untuk mendemonstrasikan pelanggaran kontrak {@link Combatant}
 * di esai. Kelas ini mengimplementasikan {@link Combatant} secara langsung (bukan mewarisi
 * {@code AbstractCombatant} yang mengunci {@code takeDamage} sebagai {@code final}).
 *
 * <p>[KONSEP] Bagian 1 – Pelanggaran Liskov Substitution Principle (LSP):
 * <ul>
 *   <li>{@link #applyStatus(StatusEffect)} melempar {@link UnsupportedOperationException},
 *       melanggar kontrak bahwa semua {@link Combatant} selalu menerima efek status.</li>
 *   <li>{@link #takeDamage(int, DamageType)} mengurangi HP tanpa membatasi ke 0, sehingga
 *       HP dapat menjadi negatif dan melanggar pascakondisi {@code 0 <= currentHp <= maxHp}.</li>
 * </ul>
 * Bandingkan dengan versi yang benar di {@code com.dungeonarena.entity.TrainingDummy}.
 */
public class BadTrainingDummy implements Combatant {

    private static final String NAME = "Bad Training Dummy";

    private final int maxHp;
    private int currentHp;

    /** @param maxHp HP maksimum boneka latihan versi buruk */
    public BadTrainingDummy(int maxHp) {
        this.maxHp = maxHp;
        this.currentHp = maxHp;
    }

    /**
     * PELANGGARAN LSP: tidak membatasi HP di 0 sehingga HP bisa menjadi negatif
     * saat damage melebihi HP tersisa.
     */
    @Override
    public int takeDamage(int amount, DamageType type) {
        currentHp -= amount;
        return amount;
    }

    /**
     * PELANGGARAN LSP: melempar {@link UnsupportedOperationException} sehingga
     * {@code BattleEngine} atau skill seperti {@code PoisonArrowSkill} crash saat
     * memperlakukan objek ini sebagai {@link Combatant}.
     */
    @Override
    public void applyStatus(StatusEffect effect) {
        throw new UnsupportedOperationException("Dummy tidak bisa diracun");
    }

    @Override
    public String getName() {
        return NAME;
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
    public boolean isAlive() {
        return currentHp > 0;
    }

    @Override
    public int getDefense() {
        return 0;
    }

    @Override
    public int getSpeed() {
        return 0;
    }

    @Override
    public double resistanceTo(DamageType type) {
        return 1.0;
    }

    @Override
    public void onRoundStart() {
        // Tidak melakukan apa pun.
    }
}
