package com.dungeonarena.exception;

/**
 * Dilempar ketika mana pelaku tidak cukup untuk merapal skill.
 * [KONSEP] Bagian 4 – Custom checked exception yang membawa data konteks
 * ({@code required}, {@code available}, {@code skillName}) agar pesan ke pemain informatif
 * dan test dapat memeriksa nilainya.
 */
public class InsufficientManaException extends GameException {

    private static final long serialVersionUID = 1L;

    private final String actorName;
    private final String skillName;
    private final int required;
    private final int available;

    /**
     * @param actorName nama hero yang mencoba merapal skill
     * @param skillName nama skill
     * @param required  mana yang dibutuhkan
     * @param available mana yang tersisa
     */
    public InsufficientManaException(String actorName, String skillName, int required, int available) {
        super(String.format("Mana %s tidak cukup untuk %s (butuh %d, tersisa %d)",
                actorName, skillName, required, available));
        this.actorName = actorName;
        this.skillName = skillName;
        this.required = required;
        this.available = available;
    }

    public String getActorName() {
        return actorName;
    }

    public String getSkillName() {
        return skillName;
    }

    public int getRequired() {
        return required;
    }

    public int getAvailable() {
        return available;
    }
}
