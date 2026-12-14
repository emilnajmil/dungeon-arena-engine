package com.dungeonarena.skill;

import com.dungeonarena.rule.DamageType;
import com.dungeonarena.rule.SkillRule;

/**
 * Mantra bola api milik Mage (Aria) dengan biaya 15 mana dan cooldown 2 ronde.
 * [KONSEP] Bagian 3 – Contoh utama {@link SkillRule} yang menggantikan magic number & magic string.
 */
@SkillRule(
        displayName = "Fireball",
        manaCost = 15,
        cooldownTurns = 2,
        damageType = DamageType.FIRE
)
public class FireballSkill extends AbstractSkill {

    private final int basePower = 20;

    @Override
    public int getBasePower() {
        return basePower;
    }
}
