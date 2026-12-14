package com.dungeonarena.entity;

/**
 * Kelas (peran) seorang hero.
 * [KONSEP] Bagian 3 – Enum menggantikan string peran seperti {@code "knight"}.
 */
public enum HeroClass {
    KNIGHT("Ksatria"),
    MAGE("Penyihir"),
    ARCHER("Pemanah");

    private final String displayName;

    HeroClass(String displayName) {
        this.displayName = displayName;
    }

    /** @return nama peran dalam bahasa Indonesia */
    public String getDisplayName() {
        return displayName;
    }
}
