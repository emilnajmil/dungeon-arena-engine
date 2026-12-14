package com.dungeonarena.skill;

import com.dungeonarena.rule.DamageType;
import com.dungeonarena.rule.SkillRule;

/**
 * Serangan tebasan fisik dasar milik Knight (Borin).
 * [KONSEP] Bagian 3 – Aturan skill dideklarasikan lewat {@link SkillRule}.
 */
@SkillRule(
        displayName = "Slash",
        manaCost = 0,
        cooldownTurns = 0,
        damageType = DamageType.PHYSICAL
)
public class SlashSkill extends AbstractSkill {

    private final int basePower = 8;

    @Override
    public int getBasePower() {
        return basePower;
    }
}
