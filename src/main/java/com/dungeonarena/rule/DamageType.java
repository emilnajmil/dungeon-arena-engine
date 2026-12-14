package com.dungeonarena.rule;

/**
 * Jenis damage yang bisa diberikan sebuah serangan.
 * [KONSEP] Bagian 3 – Enum menggantikan magic string seperti {@code "fire"} atau {@code "ice"}.
 * Setiap konstanta membawa data (nama tampilan dan sifat magis) lewat konstruktor enum.
 */
public enum DamageType {
    PHYSICAL("Fisik", false),
    FIRE("Api", true),
    ICE("Es", true),
    LIGHTNING("Petir", true),
    POISON("Racun", false);

    private final String displayName;
    private final boolean magical;

    DamageType(String displayName, boolean magical) {
        this.displayName = displayName;
        this.magical = magical;
    }

    /** @return nama jenis damage dalam bahasa Indonesia */
    public String getDisplayName() {
        return displayName;
    }

    /** @return {@code true} jika damage berasal dari sihir */
    public boolean isMagical() {
        return magical;
    }

    /**
     * Label singkat untuk ditampilkan di menu atau log pertempuran.
     *
     * @return contoh: {@code "Api (magis)"} atau {@code "Fisik"}
     */
    public String label() {
        return magical ? displayName + " (magis)" : displayName;
    }
}
