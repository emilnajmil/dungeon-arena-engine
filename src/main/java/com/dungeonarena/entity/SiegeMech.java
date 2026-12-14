package com.dungeonarena.entity;

import com.dungeonarena.core.BattleContext;
import com.dungeonarena.exception.InsufficientManaException;
import com.dungeonarena.exception.SkillOnCooldownException;
import com.dungeonarena.rule.DamageType;
import com.dungeonarena.skill.ActionResult;
import com.dungeonarena.skill.AttackAction;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Wahana taktis "Ironclad". Memakai <b>fuel</b> (bukan mana) untuk skill-nya.
 * [KONSEP] Bagian 1 – Abstraksi: unit non-hero tetap sebuah {@link Combatant}, sehingga
 * engine dan {@code AttackAction} berlaku sama untuknya.
 * Mesin kebal racun ({@code resistanceTo(POISON) == 0}) tetapi tetap menerima efek (LSP).
 */
public class SiegeMech extends AbstractCombatant {

    private static final double POISON_IMMUNE = 0.0;

    private final int maxFuel;
    private final int armorPlating;
    private int fuel;
    private final List<AttackAction> skills = new ArrayList<>();
    private int[] cooldowns = new int[0];

    /**
     * @param name         nama mech
     * @param maxHp        HP maksimum
     * @param baseAttack   serangan dasar
     * @param defense      pertahanan dasar
     * @param speed        kecepatan
     * @param maxFuel      kapasitas bahan bakar, harus {@code >= 0}
     * @param armorPlating pelat baja tambahan yang menambah pertahanan, harus {@code >= 0}
     */
    public SiegeMech(String name, int maxHp, int baseAttack, int defense, int speed,
                     int maxFuel, int armorPlating) {
        super(name, maxHp, baseAttack, defense, speed);
        if (maxFuel < 0 || armorPlating < 0) {
            throw new IllegalArgumentException("Fuel dan armor tidak boleh negatif");
        }
        this.maxFuel = maxFuel;
        this.fuel = maxFuel;
        this.armorPlating = armorPlating;
    }

    /** @return pertahanan dasar ditambah pelat baja */
    @Override
    public int getDefense() {
        return defense + armorPlating;
    }

    @Override
    public double resistanceTo(DamageType type) {
        return type == DamageType.POISON ? POISON_IMMUNE : super.resistanceTo(type);
    }

    /**
     * @param amount jumlah fuel yang dipakai, harus {@code 0 <= amount <= getFuel()}
     */
    public void consumeFuel(int amount) {
        if (amount < 0 || amount > fuel) {
            throw new IllegalArgumentException("Pemakaian fuel tidak valid: " + amount);
        }
        fuel -= amount;
    }

    /** @param amount jumlah isi ulang, harus {@code >= 0}; dipotong pada kapasitas */
    public void refuel(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Isi ulang fuel tidak boleh negatif: " + amount);
        }
        fuel = Math.min(maxFuel, fuel + amount);
    }

    /** Menambahkan skill mech (misalnya {@code CannonBarrageSkill}) dan memperpanjang array cooldown. */
    public void addSkill(AttackAction skill) {
        skills.add(Objects.requireNonNull(skill, "skill"));
        cooldowns = Arrays.copyOf(cooldowns, skills.size());
    }

    /**
     * Menjalankan skill mech dengan mengonsumsi fuel dan menetapkan cooldown.
     *
     * @throws InsufficientManaException jika fuel tersisa tidak mencukupi
     * @throws SkillOnCooldownException  jika skill masih dalam masa cooldown
     */
    public ActionResult castSkill(int skillIndex, BattleContext ctx)
            throws InsufficientManaException, SkillOnCooldownException {
        Objects.requireNonNull(ctx, "ctx");
        AttackAction skill = skills.get(skillIndex);
        if (cooldowns[skillIndex] > 0) {
            throw new SkillOnCooldownException(skill.getName(), cooldowns[skillIndex]);
        }
        int cost = skill.getResourceCost();
        if (fuel < cost) {
            throw new InsufficientManaException(name, skill.getName(), cost, fuel);
        }
        ActionResult result = skill.execute(ctx);
        consumeFuel(cost);
        cooldowns[skillIndex] = skill.getCooldownTurns();
        return result;
    }

    @Override
    public void onRoundStart() {
        super.onRoundStart();
        for (int i = 0; i < cooldowns.length; i++) {
            if (cooldowns[i] > 0) {
                cooldowns[i]--;
            }
        }
    }

    public int getFuel() {
        return fuel;
    }

    public int getMaxFuel() {
        return maxFuel;
    }

    public int getArmorPlating() {
        return armorPlating;
    }

    public List<AttackAction> getSkills() {
        return Collections.unmodifiableList(skills);
    }

    public int getCooldown(int skillIndex) {
        return cooldowns[skillIndex];
    }
}
