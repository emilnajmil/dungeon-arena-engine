package com.dungeonarena.effect;

import com.dungeonarena.entity.Combatant;
import com.dungeonarena.rule.DamageType;

/**
 * Racun: memberi damage setiap awal ronde selama beberapa ronde.
 * Damage dikalikan {@code target.resistanceTo(POISON)}, jadi target yang kebal (resistance 0)
 * tetap <b>menerima</b> efek tanpa exception, hanya tidak terluka (lihat kontrak LSP di {@link Combatant}).
 */
public class PoisonEffect implements StatusEffect {

    private static final String NAME = "Racun";

    private final int damagePerTurn;
    private int remainingTurns;

    /**
     * @param damagePerTurn damage per ronde, harus {@code >= 0}
     * @param durationTurns lama efek dalam ronde, harus {@code > 0}
     */
    public PoisonEffect(int damagePerTurn, int durationTurns) {
        if (damagePerTurn < 0 || durationTurns <= 0) {
            throw new IllegalArgumentException("Racun butuh damage >= 0 dan durasi > 0");
        }
        this.damagePerTurn = damagePerTurn;
        this.remainingTurns = durationTurns;
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public void tick(Combatant target) {
        if (isExpired()) {
            return;
        }
        int damage = (int) Math.round(damagePerTurn * target.resistanceTo(DamageType.POISON));
        target.takeDamage(damage, DamageType.POISON);
        remainingTurns--;
    }

    @Override
    public int getRemainingTurns() {
        return remainingTurns;
    }

    /** @return damage dasar per ronde sebelum resistance */
    public int getDamagePerTurn() {
        return damagePerTurn;
    }
}
