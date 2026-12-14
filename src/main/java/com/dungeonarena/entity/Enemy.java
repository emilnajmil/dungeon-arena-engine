package com.dungeonarena.entity;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Kelas dasar semua musuh.
 * [KONSEP] Bagian 1 – Generalisasi: Goblin, SkeletonArcher, TrainingDummy, dan Boss mewarisi Enemy.
 * AI sederhana: menyerang lawan hidup dengan HP terendah.
 */
public abstract class Enemy extends AbstractCombatant {

    protected Enemy(String name, int maxHp, int baseAttack, int defense, int speed) {
        super(name, maxHp, baseAttack, defense, speed);
    }

    /**
     * Memilih target: lawan yang masih hidup dengan HP terendah.
     *
     * @param candidates daftar lawan
     * @param <T>        tipe lawan (Hero, SiegeMech, atau Combatant umum)
     * @return target terpilih, atau kosong jika semua lawan tumbang
     */
    public <T extends Combatant> Optional<T> chooseTarget(List<T> candidates) {
        return candidates.stream()
                .filter(Combatant::isAlive)
                .min(Comparator.comparingInt(Combatant::getCurrentHp));
    }
}
