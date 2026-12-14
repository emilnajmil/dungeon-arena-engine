package com.dungeonarena.core;

import com.dungeonarena.combat.DamageCalculator;
import com.dungeonarena.entity.Combatant;
import com.dungeonarena.log.CombatLogger;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Konteks eksekusi satu aksi dalam pertempuran.
 * Membawa pelaku, daftar target, kalkulator damage, serta logger opsional agar
 * {@link com.dungeonarena.skill.AttackAction#execute(BattleContext)} memiliki tanda tangan seragam.
 */
public class BattleContext {

    private final Combatant actor;
    private final List<Combatant> targets;
    private final DamageCalculator calculator;
    private final CombatLogger logger;

    /**
     * @param actor      pelaku aksi
     * @param targets    daftar target (minimal satu untuk serangan)
     * @param calculator kalkulator damage yang digunakan
     * @param logger     logger opsional (boleh {@code null})
     */
    public BattleContext(Combatant actor, List<Combatant> targets, DamageCalculator calculator,
                         CombatLogger logger) {
        this.actor = Objects.requireNonNull(actor, "actor");
        this.targets = List.copyOf(Objects.requireNonNull(targets, "targets"));
        this.calculator = Objects.requireNonNull(calculator, "calculator");
        this.logger = logger;
    }

    /** Konstruktor ringkas untuk satu target tanpa logger. */
    public BattleContext(Combatant actor, Combatant target, DamageCalculator calculator) {
        this(actor, List.of(Objects.requireNonNull(target, "target")), calculator, null);
    }

    /** Konstruktor ringkas untuk beberapa target tanpa logger. */
    public BattleContext(Combatant actor, List<Combatant> targets, DamageCalculator calculator) {
        this(actor, targets, calculator, null);
    }

    public Combatant getActor() {
        return actor;
    }

    /** @return daftar target yang tidak bisa dimodifikasi */
    public List<Combatant> getTargets() {
        return Collections.unmodifiableList(targets);
    }

    /** @return target utama (elemen pertama), jika ada */
    public Optional<Combatant> getPrimaryTarget() {
        return targets.isEmpty() ? Optional.empty() : Optional.of(targets.get(0));
    }

    public DamageCalculator getCalculator() {
        return calculator;
    }

    public Optional<CombatLogger> getLogger() {
        return Optional.ofNullable(logger);
    }

    /** Mencatat pesan ke logger bila tersedia. */
    public void log(String message) {
        if (logger != null) {
            logger.log(message);
        }
    }
}
