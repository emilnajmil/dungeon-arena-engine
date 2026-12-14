package com.dungeonarena.entity;

import com.dungeonarena.effect.StatusEffect;
import com.dungeonarena.rule.DamageType;

/**
 * Kontrak semua makhluk yang bisa bertarung (hero, mech, musuh).
 * [KONSEP] Bagian 1 – Abstraksi + LSP: setiap subtipe <b>wajib</b> menghormati kontrak berikut,
 * sehingga {@code BattleEngine} bisa memperlakukan semua Combatant secara seragam.
 *
 * <ul>
 *   <li>{@link #takeDamage}: prekondisi {@code amount >= 0} (jika dilanggar → {@link IllegalArgumentException});
 *       pascakondisi {@code 0 <= getCurrentHp() <= getMaxHp()}. HP <b>tidak pernah</b> negatif.</li>
 *   <li>{@link #applyStatus}: efek <b>selalu diterima</b>. Subtipe boleh punya resistance,
 *       tetapi <b>tidak boleh</b> melempar exception.</li>
 *   <li>{@link #isAlive()} selalu konsisten dengan {@code getCurrentHp() > 0}.</li>
 * </ul>
 */
public interface Combatant {

    String getName();

    int getCurrentHp();

    int getMaxHp();

    /** @return {@code getCurrentHp() > 0} */
    boolean isAlive();

    /** @return pertahanan efektif yang dipakai kalkulator damage */
    int getDefense();

    /** @return kecepatan; makin besar makin cepat mendapat giliran */
    int getSpeed();

    /**
     * Mengurangi HP sebesar damage yang sudah final (sudah dihitung kalkulator/efek).
     *
     * @param amount damage final, harus {@code >= 0}
     * @param type   jenis damage (untuk log dan hook subtipe)
     * @return damage yang benar-benar mengurangi HP (tidak melebihi HP tersisa)
     * @throws IllegalArgumentException jika {@code amount < 0}
     */
    int takeDamage(int amount, DamageType type);

    /**
     * Menempelkan efek status. Selalu diterima, tidak pernah melempar exception.
     *
     * @param effect efek yang ditempelkan, tidak boleh {@code null}
     */
    void applyStatus(StatusEffect effect);

    /**
     * @param type jenis damage
     * @return pengali damage: 1.0 normal, 0.5 tahan, 1.5 lemah, 0 kebal
     */
    double resistanceTo(DamageType type);

    /** Hook yang dipanggil engine di awal setiap ronde (TurnPhase.START). */
    void onRoundStart();
}
