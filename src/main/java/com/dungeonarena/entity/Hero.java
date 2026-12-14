package com.dungeonarena.entity;

import com.dungeonarena.combat.DamageCalculator;
import com.dungeonarena.combat.DamageResult;
import com.dungeonarena.core.BattleContext;
import com.dungeonarena.effect.Buff;
import com.dungeonarena.exception.InsufficientManaException;
import com.dungeonarena.exception.InvalidMoveException;
import com.dungeonarena.exception.SkillOnCooldownException;
import com.dungeonarena.item.Weapon;
import com.dungeonarena.skill.ActionResult;
import com.dungeonarena.skill.AttackAction;
import com.dungeonarena.skill.TargetScope;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Hero yang dikendalikan pemain (Borin, Aria, Lyra).
 * [KONSEP] Bagian 1 – Aggregation: {@code equippedWeapon} (0..1) dibuat di luar Hero dan tetap ada
 * walau Hero berganti senjata atau tumbang; {@link #equip(Weapon)} mengembalikan senjata lama.
 * [KONSEP] Bagian 1 – Association: {@code currentTarget} menyimpan lawan yang dipilih pemain.
 * [KONSEP] Bagian 1 – Dependency: {@link #performAttack(Combatant, AttackAction, DamageCalculator)}
 * menerima {@link DamageCalculator} hanya sebagai parameter method tanpa menyimpannya sebagai field.
 * [KONSEP] Bagian 1 – Atribut terderivasi {@code /totalAttack}.
 * [KONSEP] Bagian 2 – Array primitif {@code cooldowns : int[]} sejajar dengan daftar {@code skills},
 * dan {@code ArrayList<Buff>} dinamis; {@link #removeExpiredBuffs()} memakai {@link Iterator#remove()}.
 */
public class Hero extends AbstractCombatant {

    private final HeroClass heroClass;
    private final int maxMana;
    private int mana;
    private Weapon equippedWeapon;
    private final List<AttackAction> skills = new ArrayList<>();
    private int[] cooldowns = new int[0];
    private final ArrayList<Buff> buffs = new ArrayList<>();
    private Combatant currentTarget;

    /**
     * @param name       nama hero
     * @param heroClass  peran hero
     * @param maxHp      HP maksimum
     * @param baseAttack serangan dasar
     * @param defense    pertahanan
     * @param speed      kecepatan
     * @param maxMana    mana maksimum, harus {@code >= 0}
     */
    public Hero(String name, HeroClass heroClass, int maxHp, int baseAttack, int defense, int speed,
                int maxMana) {
        super(name, maxHp, baseAttack, defense, speed);
        if (maxMana < 0) {
            throw new IllegalArgumentException("Mana maksimum tidak boleh negatif: " + maxMana);
        }
        this.heroClass = Objects.requireNonNull(heroClass, "heroClass");
        this.maxMana = maxMana;
        this.mana = maxMana;
    }

    /**
     * Memasang senjata baru (aggregation).
     *
     * @param weapon senjata baru, tidak boleh {@code null}
     * @return senjata lama (bisa {@code null}) yang tetap utuh, misalnya untuk dikembalikan ke LootBag
     */
    public Weapon equip(Weapon weapon) {
        Weapon previous = equippedWeapon;
        equippedWeapon = Objects.requireNonNull(weapon, "weapon");
        return previous;
    }

    /** Atribut terderivasi {@code /totalAttack} = serangan dasar + bonus senjata + bonus buff aktif. */
    public int getTotalAttack() {
        int weaponBonus = equippedWeapon != null ? equippedWeapon.getAttackBonus() : 0;
        int buffBonus = buffs.stream().mapToInt(Buff::getAttackBonus).sum();
        return baseAttack + weaponBonus + buffBonus;
    }

    @Override
    public int getAttackPower() {
        return getTotalAttack();
    }

    /**
     * Menyimpan target pilihan pemain (association).
     *
     * @throws InvalidMoveException jika target sudah tumbang (bug pemrograman, bukan salah pemain)
     */
    public void setCurrentTarget(Combatant target) {
        if (target != null && !target.isAlive()) {
            throw new InvalidMoveException("Target " + target.getName() + " sudah tumbang");
        }
        currentTarget = target;
    }

    public void addBuff(Buff buff) {
        buffs.add(Objects.requireNonNull(buff, "buff"));
    }

    /**
     * Menghapus semua buff kedaluwarsa dengan {@code Iterator.remove()}.
     * Aman walau dua buff kedaluwarsa berurutan (loop indeks biasa akan melewati salah satunya).
     *
     * @return jumlah buff yang dihapus
     */
    public int removeExpiredBuffs() {
        int removed = 0;
        Iterator<Buff> it = buffs.iterator();
        while (it.hasNext()) {
            if (it.next().isExpired()) {
                it.remove();
                removed++;
            }
        }
        return removed;
    }

    /**
     * Menambahkan skill ke daftar skill hero dan memperpanjang array primitif {@code cooldowns}
     * dengan nilai awal 0 (siap dipakai).
     */
    public void addSkill(AttackAction skill) {
        skills.add(Objects.requireNonNull(skill, "skill"));
        cooldowns = Arrays.copyOf(cooldowns, skills.size());
    }

    /**
     * Merapal skill berdasarkan indeks pada daftar {@code skills}.
     * Memeriksa cooldown dan kecukupan mana sebelum eksekusi; jika gagal, mana dan cooldown tidak berubah.
     *
     * @param skillIndex indeks skill pada {@link #getSkills()}
     * @param target     target utama (wajib hidup untuk skill {@code SINGLE})
     * @param ctx        konteks pertempuran berisi kalkulator damage dan logger
     * @return hasil eksekusi skill
     * @throws InsufficientManaException jika mana tersisa lebih kecil dari biaya skill
     * @throws SkillOnCooldownException  jika skill masih dalam masa jeda cooldown
     */
    public ActionResult castSkill(int skillIndex, Combatant target, BattleContext ctx)
            throws InsufficientManaException, SkillOnCooldownException {
        Objects.requireNonNull(ctx, "ctx");
        AttackAction skill = skills.get(skillIndex);
        if (cooldowns[skillIndex] > 0) {
            throw new SkillOnCooldownException(skill.getName(), cooldowns[skillIndex]);
        }
        int cost = skill.getResourceCost();
        if (mana < cost) {
            throw new InsufficientManaException(name, skill.getName(), cost, mana);
        }

        BattleContext executionContext = buildExecutionContext(skill, target, ctx);
        ActionResult result = skill.execute(executionContext);
        consumeMana(cost);
        cooldowns[skillIndex] = skill.getCooldownTurns();
        return result;
    }

    /**
     * Melakukan serangan langsung dengan {@link DamageCalculator} sebagai parameter method.
     * [KONSEP] Bagian 1 – Dependency: {@code Hero} hanya bergantung sementara pada
     * {@code DamageCalculator} selama pemanggilan method ini, tanpa menyimpannya sebagai field.
     */
    public DamageResult performAttack(Combatant target, AttackAction action, DamageCalculator calculator) {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(action, "action");
        Objects.requireNonNull(calculator, "calculator");
        if (!target.isAlive()) {
            throw new InvalidMoveException("Target " + target.getName() + " sudah tumbang");
        }
        DamageResult result = calculator.calculate(this, getTotalAttack(), target, action);
        target.takeDamage(result.amount(), result.type());
        return result;
    }

    private BattleContext buildExecutionContext(AttackAction skill, Combatant target, BattleContext ctx) {
        if (skill.getTargetScope() == TargetScope.SINGLE && target != null) {
            return new BattleContext(this, List.of(target), ctx.getCalculator(),
                    ctx.getLogger().orElse(null));
        }
        return ctx;
    }

    /** Efek status diproses dulu, durasi buff dikurangi, lalu semua cooldown diturunkan 1 ronde. */
    @Override
    public void onRoundStart() {
        super.onRoundStart();
        buffs.forEach(Buff::tick);
        removeExpiredBuffs();
        for (int i = 0; i < cooldowns.length; i++) {
            if (cooldowns[i] > 0) {
                cooldowns[i]--;
            }
        }
    }

    /** @param amount mana yang dipakai, harus {@code 0 <= amount <= getMana()} */
    public void consumeMana(int amount) {
        if (amount < 0 || amount > mana) {
            throw new IllegalArgumentException("Pemakaian mana tidak valid: " + amount);
        }
        mana -= amount;
    }

    /** @param amount mana yang dipulihkan, harus {@code >= 0}; dipotong pada maksimum */
    public void restoreMana(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Pemulihan mana tidak boleh negatif: " + amount);
        }
        mana = Math.min(maxMana, mana + amount);
    }

    public HeroClass getHeroClass() {
        return heroClass;
    }

    public int getMana() {
        return mana;
    }

    public int getMaxMana() {
        return maxMana;
    }

    public Optional<Weapon> getEquippedWeapon() {
        return Optional.ofNullable(equippedWeapon);
    }

    public Optional<Combatant> getCurrentTarget() {
        return Optional.ofNullable(currentTarget);
    }

    /** @return tampilan baca-saja dari buff aktif */
    public List<Buff> getBuffs() {
        return Collections.unmodifiableList(buffs);
    }

    /** @return daftar skill yang dimiliki hero (baca-saja) */
    public List<AttackAction> getSkills() {
        return Collections.unmodifiableList(skills);
    }

    /** @return sisa ronde cooldown untuk skill pada indeks tersebut */
    public int getCooldown(int skillIndex) {
        return cooldowns[skillIndex];
    }

    /** @return salinan defensif array cooldown agar array internal tidak dapat diubah dari luar */
    public int[] getCooldowns() {
        return cooldowns.clone();
    }
}
