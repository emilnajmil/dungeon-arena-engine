package com.dungeonarena.rule;

/**
 * Sumber daya yang dikonsumsi sebuah skill.
 * [KONSEP] Bagian 3 – Enum yang dipakai sebagai elemen anotasi {@code @SkillRule(resource = ...)}.
 * Hero memakai {@link #MANA}, sedangkan SiegeMech memakai {@link #FUEL}.
 */
public enum ResourceType {
    MANA("Mana"),
    FUEL("Bahan bakar");

    private final String displayName;

    ResourceType(String displayName) {
        this.displayName = displayName;
    }

    /** @return nama sumber daya dalam bahasa Indonesia */
    public String getDisplayName() {
        return displayName;
    }
}
