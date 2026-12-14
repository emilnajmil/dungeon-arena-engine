package com.dungeonarena.entity;

/**
 * Musuh biasa di ruangan Crypt of Bones. Tidak punya kelemahan khusus.
 */
public class Goblin extends Enemy {

    private static final String NAME = "Goblin";
    private static final int ATTACK = 8;
    private static final int DEFENSE = 2;
    private static final int SPEED = 12;

    /** @param maxHp HP maksimum (dibaca dari file level) */
    public Goblin(int maxHp) {
        super(NAME, maxHp, ATTACK, DEFENSE, SPEED);
    }
}
