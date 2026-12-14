package com.dungeonarena.entity;

import com.dungeonarena.rule.DamageType;

/**
 * Kelas dasar boss dengan dua fase. Saat HP turun ke 50% atau kurang, boss masuk fase 2
 * dan serangannya bertambah.
 */
public abstract class Boss extends Enemy {

    /** Batas HP (proporsi dari maksimum) untuk masuk fase 2. */
    public static final double PHASE_TWO_THRESHOLD = 0.5;

    private static final int FIRST_PHASE = 1;
    private static final int SECOND_PHASE = 2;

    private final int phaseTwoAttackBonus;
    private int phase = FIRST_PHASE;

    protected Boss(String name, int maxHp, int baseAttack, int defense, int speed, int phaseTwoAttackBonus) {
        super(name, maxHp, baseAttack, defense, speed);
        this.phaseTwoAttackBonus = phaseTwoAttackBonus;
    }

    @Override
    protected void onDamaged(int effectiveDamage, DamageType type) {
        if (phase == FIRST_PHASE && currentHp <= maxHp * PHASE_TWO_THRESHOLD) {
            phase = SECOND_PHASE;
        }
    }

    @Override
    public int getAttackPower() {
        return isInSecondPhase() ? baseAttack + phaseTwoAttackBonus : baseAttack;
    }

    /** @return 1 atau 2 */
    public int getPhase() {
        return phase;
    }

    public boolean isInSecondPhase() {
        return phase == SECOND_PHASE;
    }
}
