package com.dungeonarena.entity;

import com.dungeonarena.rule.DamageType;

/**
 * Boss terakhir di Dragon's Lair: lemah terhadap es, tahan api.
 */
public class EmberDragon extends Boss {

    private static final String NAME = "Ember Dragon";
    private static final int ATTACK = 18;
    private static final int DEFENSE = 4;
    private static final int SPEED = 10;
    private static final int ENRAGE_BONUS = 6;
    private static final double ICE_WEAKNESS = 1.5;
    private static final double FIRE_RESISTANCE = 0.5;

    /** @param maxHp HP maksimum (dibaca dari file level) */
    public EmberDragon(int maxHp) {
        super(NAME, maxHp, ATTACK, DEFENSE, SPEED, ENRAGE_BONUS);
    }

    @Override
    public double resistanceTo(DamageType type) {
        return switch (type) {
            case ICE -> ICE_WEAKNESS;
            case FIRE -> FIRE_RESISTANCE;
            default -> super.resistanceTo(type);
        };
    }
}
