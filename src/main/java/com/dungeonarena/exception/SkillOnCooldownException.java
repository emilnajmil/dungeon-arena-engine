package com.dungeonarena.exception;

/**
 * Dilempar ketika skill dipakai padahal masih dalam masa cooldown.
 * [KONSEP] Bagian 4 – Custom checked exception dengan field {@code turnsLeft}.
 */
public class SkillOnCooldownException extends GameException {

    private static final long serialVersionUID = 1L;

    private final String skillName;
    private final int turnsLeft;

    /**
     * @param skillName nama skill yang masih cooldown
     * @param turnsLeft sisa ronde sampai skill bisa dipakai lagi
     */
    public SkillOnCooldownException(String skillName, int turnsLeft) {
        super(String.format("%s masih cooldown (%d ronde lagi)", skillName, turnsLeft));
        this.skillName = skillName;
        this.turnsLeft = turnsLeft;
    }

    public String getSkillName() {
        return skillName;
    }

    public int getTurnsLeft() {
        return turnsLeft;
    }
}
