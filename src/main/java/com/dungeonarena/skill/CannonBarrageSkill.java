package com.dungeonarena.skill;

import com.dungeonarena.rule.DamageType;
import com.dungeonarena.rule.ResourceType;
import com.dungeonarena.rule.SkillRule;

/**
 * Tembakan meriam area milik SiegeMech "Ironclad" yang memakai fuel dan menyerang semua musuh.
 * [KONSEP] Bagian 1 – Abstraksi: {@link AttackAction} berlaku sama untuk unit non-hero ({@code SiegeMech}).
 * [KONSEP] Bagian 3 – {@link SkillRule} dengan {@link ResourceType#FUEL}.
 */
@SkillRule(
        displayName = "Cannon Barrage",
        manaCost = 20,
        cooldownTurns = 2,
        damageType = DamageType.FIRE,
        resource = ResourceType.FUEL
)
public class CannonBarrageSkill extends AbstractSkill {

    private final int basePower = 18;

    @Override
    public int getBasePower() {
        return basePower;
    }

    @Override
    public TargetScope getTargetScope() {
        return TargetScope.ALL_ENEMIES;
    }
}
