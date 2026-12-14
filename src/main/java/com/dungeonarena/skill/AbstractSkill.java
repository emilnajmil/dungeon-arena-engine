package com.dungeonarena.skill;

import com.dungeonarena.combat.DamageResult;
import com.dungeonarena.core.BattleContext;
import com.dungeonarena.entity.AbstractCombatant;
import com.dungeonarena.entity.Combatant;
import com.dungeonarena.exception.InvalidMoveException;
import com.dungeonarena.rule.DamageType;
import com.dungeonarena.rule.ResourceType;
import com.dungeonarena.rule.SkillRule;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Kerangka dasar bagi semua skill konkret yang diberi anotasi {@link SkillRule}.
 * [KONSEP] Bagian 1 – Abstraksi & OCP: menyediakan alur eksekusi umum; subkelas cukup
 * mendeklarasikan {@link SkillRule}, mengimplementasikan {@link #getBasePower()}, dan
 * opsional meng-override {@link #onHit} untuk efek tambahan.
 */
public abstract class AbstractSkill implements AttackAction {

    private final SkillRule rule;

    protected AbstractSkill() {
        SkillRule annotation = getClass().getAnnotation(SkillRule.class);
        if (annotation == null) {
            throw new IllegalStateException(
                    "Skill " + getClass().getSimpleName() + " tidak memiliki anotasi @SkillRule");
        }
        this.rule = annotation;
    }

    @Override
    public String getName() {
        return rule.displayName();
    }

    @Override
    public DamageType getDamageType() {
        return rule.damageType();
    }

    @Override
    public int getResourceCost() {
        return rule.manaCost();
    }

    @Override
    public int getCooldownTurns() {
        return rule.cooldownTurns();
    }

    @Override
    public ResourceType getResourceType() {
        return rule.resource();
    }

    /** Bawaan: menyerang satu target. Subkelas area dapat meng-override ke {@code ALL_ENEMIES}. */
    @Override
    public TargetScope getTargetScope() {
        return TargetScope.SINGLE;
    }

    @Override
    public ActionResult execute(BattleContext context) {
        Objects.requireNonNull(context, "context");
        Combatant actor = context.getActor();
        List<Combatant> resolvedTargets = resolveTargets(context);
        int attackPower = (actor instanceof AbstractCombatant combatant) ? combatant.getAttackPower() : 0;

        List<DamageResult> results = new ArrayList<>();
        int totalReduced = 0;
        StringBuilder summary = new StringBuilder();

        for (Combatant target : resolvedTargets) {
            DamageResult damage = context.getCalculator().calculate(actor, attackPower, target, this);
            int reduced = target.takeDamage(damage.amount(), damage.type());
            results.add(damage);
            totalReduced += reduced;
            onHit(actor, target, damage, context);

            String line = formatHitMessage(actor, target, damage);
            context.log(line);
            if (!summary.isEmpty()) {
                summary.append("; ");
            }
            summary.append(line);
        }

        return new ActionResult(actor.getName(), getName(), results, totalReduced, summary.toString());
    }

    /**
     * Hook opsional setelah serangan mengenai satu target (misalnya menempelkan racun).
     */
    protected void onHit(Combatant actor, Combatant target, DamageResult result, BattleContext context) {
        // Bawaan: tidak ada efek tambahan.
    }

    private List<Combatant> resolveTargets(BattleContext context) {
        if (getTargetScope() == TargetScope.SINGLE) {
            Combatant primary = context.getPrimaryTarget()
                    .orElseThrow(() -> new InvalidMoveException("Target serangan tidak boleh kosong"));
            if (!primary.isAlive()) {
                throw new InvalidMoveException("Target " + primary.getName() + " sudah tumbang");
            }
            return List.of(primary);
        }

        List<Combatant> aliveTargets = context.getTargets().stream()
                .filter(Combatant::isAlive)
                .toList();
        if (aliveTargets.isEmpty()) {
            throw new InvalidMoveException("Tidak ada target hidup untuk " + getName());
        }
        return aliveTargets;
    }

    private String formatHitMessage(Combatant actor, Combatant target, DamageResult damage) {
        String critTag = damage.critical() ? " (CRITICAL!)" : "";
        return String.format("%s menggunakan %s ke %s: %d damage %s%s",
                actor.getName(), getName(), target.getName(),
                damage.amount(), damage.type().label(), critTag);
    }
}
