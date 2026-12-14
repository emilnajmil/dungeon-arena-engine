package com.dungeonarena.entity;

import com.dungeonarena.rule.DamageType;

/**
 * Kerangka pemanah yang kebal racun.
 * [KONSEP] Bagian 1 – LSP yang benar: racun tetap <b>diterima</b> lewat {@code applyStatus()},
 * kekebalan diwujudkan dengan {@code resistanceTo(POISON) == 0}, bukan dengan melempar exception.
 */
public class SkeletonArcher extends Enemy {

    private static final String NAME = "Skeleton Archer";
    private static final int ATTACK = 10;
    private static final int DEFENSE = 1;
    private static final int SPEED = 14;
    private static final double POISON_IMMUNE = 0.0;

    /** @param maxHp HP maksimum (dibaca dari file level) */
    public SkeletonArcher(int maxHp) {
        super(NAME, maxHp, ATTACK, DEFENSE, SPEED);
    }

    @Override
    public double resistanceTo(DamageType type) {
        return type == DamageType.POISON ? POISON_IMMUNE : super.resistanceTo(type);
    }
}
