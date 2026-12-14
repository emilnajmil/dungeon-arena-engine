package com.dungeonarena.entity;

import com.dungeonarena.effect.Buff;
import com.dungeonarena.exception.InvalidMoveException;
import com.dungeonarena.item.Weapon;

import java.util.ArrayList;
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
 * [KONSEP] Bagian 1 – Atribut terderivasi {@code /totalAttack}.
 * [KONSEP] Bagian 2 – {@code ArrayList<Buff>} dinamis; {@link #removeExpiredBuffs()} memakai {@link Iterator#remove()}.
 */
public class Hero extends AbstractCombatant {

    private final HeroClass heroClass;
    private final int maxMana;
    private int mana;
    private Weapon equippedWeapon;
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

    /** Efek status diproses dulu, lalu durasi buff dikurangi dan yang kedaluwarsa dihapus. */
    @Override
    public void onRoundStart() {
        super.onRoundStart();
        buffs.forEach(Buff::tick);
        removeExpiredBuffs();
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
}
