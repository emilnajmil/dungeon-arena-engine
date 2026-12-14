package com.dungeonarena.skill;

import com.dungeonarena.rule.DamageType;
import com.dungeonarena.rule.SkillRule;

/**
 * Mantra panah es milik Mage (Aria); efektif melawan Ember Dragon yang lemah terhadap ICE.
 * [KONSEP] Bagian 3 – Menggunakan {@link DamageType#ICE} melalui {@link SkillRule}.
 */
@SkillRule(
        displayName = "Frost Bolt",
        manaCost = 12,
        cooldownTurns = 1,
        damageType = DamageType.ICE
)
public class FrostBoltSkill extends AbstractSkill {

    private final int basePower = 16;

    @Override
    public int getBasePower() {
        return basePower;
    }
}
