package com.dungeonarena.effect;

/**
 * Penguat sementara yang menambah serangan hero selama beberapa ronde.
 * Disimpan di {@code ArrayList<Buff>} milik Hero dan dihapus memakai {@code Iterator}
 * ketika kedaluwarsa (lihat {@code Hero.removeExpiredBuffs()}).
 */
public class Buff {

    private final String name;
    private final int attackBonus;
    private int remainingTurns;

    /**
     * @param name          nama buff
     * @param attackBonus   tambahan serangan, harus {@code >= 0}
     * @param durationTurns lama buff dalam ronde, harus {@code > 0}
     */
    public Buff(String name, int attackBonus, int durationTurns) {
        if (attackBonus < 0 || durationTurns <= 0) {
            throw new IllegalArgumentException("Buff butuh bonus >= 0 dan durasi > 0");
        }
        this.name = name;
        this.attackBonus = attackBonus;
        this.remainingTurns = durationTurns;
    }

    /** Mengurangi sisa durasi satu ronde (tidak pernah di bawah 0). */
    public void tick() {
        if (remainingTurns > 0) {
            remainingTurns--;
        }
    }

    /** @return {@code true} jika durasi sudah habis */
    public boolean isExpired() {
        return remainingTurns <= 0;
    }

    public String getName() {
        return name;
    }

    public int getAttackBonus() {
        return attackBonus;
    }

    public int getRemainingTurns() {
        return remainingTurns;
    }
}
