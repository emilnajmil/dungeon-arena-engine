package com.dungeonarena.skill;

import com.dungeonarena.combat.DamageResult;
import com.dungeonarena.core.BattleContext;
import com.dungeonarena.effect.PoisonEffect;
import com.dungeonarena.entity.Combatant;
import com.dungeonarena.rule.DamageType;
import com.dungeonarena.rule.SkillRule;

/**
 * Serangan panah beracun milik Archer (Lyra) yang memberi damage racun dan
 * menempelkan {@link PoisonEffect} selama 3 ronde.
 *
 * <p>[KONSEP] Bagian 1 – Open/Closed Principle (OCP): skill baru ditambahkan sebagai
 * kelas tersendiri yang mewarisi {@link AbstractSkill} dan didaftarkan di berkas level
 * tanpa mengubah {@code BattleEngine}.
 * <p>[KONSEP] Bagian 3 – {@link SkillRule} mendeklarasikan biaya mana, cooldown, dan
 * {@link DamageType#POISON} tanpa magic number/string.
 */
@SkillRule(
        displayName = "Poison Arrow",
        manaCost = 10,
        cooldownTurns = 2,
        damageType = DamageType.POISON
)
public class PoisonArrowSkill extends AbstractSkill {

    private static final int POISON_DAMAGE_PER_TURN = 5;
    private static final int POISON_DURATION_TURNS = 3;

    private final int basePower = 10;

    @Override
    public int getBasePower() {
        return basePower;
    }

    @Override
    protected void onHit(Combatant actor, Combatant target, DamageResult result, BattleContext context) {
        target.applyStatus(new PoisonEffect(POISON_DAMAGE_PER_TURN, POISON_DURATION_TURNS));
        context.log(String.format("  -> %s terkena efek Racun (%d damage/ronde selama %d ronde).",
                target.getName(), POISON_DAMAGE_PER_TURN, POISON_DURATION_TURNS));
    }
}
