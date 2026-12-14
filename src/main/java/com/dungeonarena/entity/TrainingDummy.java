package com.dungeonarena.entity;

/**
 * Boneka latihan di Training Hall.
 * [KONSEP] Bagian 1 – Perbaikan LSP (versi benar dari {@code examples.badpractice.BadTrainingDummy}):
 * <ul>
 *   <li>Status effect diterima seperti Combatant lain (racun tetap mengurangi HP).</li>
 *   <li>HP selalu mengikuti kontrak ({@code >= 0}) karena {@code takeDamage} diwarisi apa adanya.</li>
 *   <li>Perilaku khusus "pulih penuh" diletakkan di hook {@link #onRoundStart()} yang memang disediakan kontrak.</li>
 * </ul>
 * Agar dummy "tidak pernah kalah", ruangan memakai batas ronde, bukan mengakali HP.
 */
public class TrainingDummy extends Enemy {

    private static final String NAME = "Training Dummy";
    private static final int ATTACK = 0;
    private static final int DEFENSE = 0;
    private static final int SPEED = 0;

    /** @param maxHp HP maksimum (dibaca dari file level) */
    public TrainingDummy(int maxHp) {
        super(NAME, maxHp, ATTACK, DEFENSE, SPEED);
    }

    /** Pulih penuh dulu, lalu efek status (misalnya racun) tetap bekerja seperti biasa. */
    @Override
    public void onRoundStart() {
        heal(maxHp);
        super.onRoundStart();
    }
}
