package com.dungeonarena.core;

import com.dungeonarena.combat.DamageCalculator;
import com.dungeonarena.combat.DamageResult;
import com.dungeonarena.entity.Combatant;
import com.dungeonarena.entity.Enemy;
import com.dungeonarena.log.BattleLog;
import com.dungeonarena.rule.DamageType;
import com.dungeonarena.rule.TurnPhase;
import com.dungeonarena.skill.ActionResult;
import com.dungeonarena.skill.AttackAction;
import com.dungeonarena.skill.TargetScope;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Mesin loop pertempuran berbasis giliran (turn-based).
 * [KONSEP] Bagian 1 – Open/Closed Principle (OCP): {@code BattleEngine} hanya mengenal abstraksi
 * {@link AttackAction} dan {@link Combatant}, <b>tidak pernah</b> memakai {@code instanceof}
 * atau {@code switch} pada kelas skill maupun musuh konkret. Skill baru (seperti
 * {@code PoisonArrowSkill}) dapat ditambahkan tanpa menyentuh kelas ini.
 * [KONSEP] Bagian 4 – Assertion {@code default: assert false} pada {@code switch (TurnPhase)}
 * untuk mendeteksi cabang fase tak terduga saat pengembangan.
 */
public class BattleEngine {

    private static final AttackAction BASIC_ATTACK = new BasicStrikeAction();

    private final DamageCalculator calculator;
    private final BattleLog battleLog;

    /**
     * @param calculator kalkulator damage yang diinjeksi
     * @param battleLog  pencatat riwayat pertempuran
     */
    public BattleEngine(DamageCalculator calculator, BattleLog battleLog) {
        this.calculator = Objects.requireNonNull(calculator, "calculator");
        this.battleLog = Objects.requireNonNull(battleLog, "battleLog");
    }

    /** @return aksi serangan dasar tanpa biaya mana/cooldown */
    public static AttackAction basicAttack() {
        return BASIC_ATTACK;
    }

    /**
     * Menjalankan satu fase giliran sesuai {@link TurnPhase}.
     *
     * @param phase  fase giliran saat ini
     * @param allies anggota tim pemain (Hero dan/atau SiegeMech)
     * @param room   ruangan pertempuran aktif
     * @param plan   rencana aksi pemain pada ronde ini
     * @param round  nomor ronde (mulai dari 1)
     */
    public void executePhase(TurnPhase phase, List<Combatant> allies, Room room,
                             ActionPlan plan, int round) {
        Objects.requireNonNull(phase, "phase");
        Objects.requireNonNull(allies, "allies");
        Objects.requireNonNull(room, "room");
        Objects.requireNonNull(plan, "plan");

        switch (phase) {
            case START -> handleStartPhase(allies, room, round);
            case PLANNING -> battleLog.record(round, TurnPhase.PLANNING, "Sistem",
                    "Fase perencanaan selesai (" + plan.size() + " aksi)", plan.size());
            case PLAYER_ACTION -> executePlan(plan, round);
            case ENEMY_ACTION -> executeEnemyActions(allies, room, round);
            case END -> handleEndPhase(allies, room, round);
            default -> {
                assert false : "Fase tidak dikenal: " + phase;
            }
        }
    }

    /**
     * Menjalankan seluruh aksi terencana pada fase {@link TurnPhase#PLAYER_ACTION}.
     * Loop hanya memanggil {@link AttackAction#execute(BattleContext)} secara polimorfik (OCP).
     *
     * @param plan  daftar rencana aksi tim
     * @param round nomor ronde
     */
    public void executePlan(ActionPlan plan, int round) {
        Objects.requireNonNull(plan, "plan");
        for (PlannedAction planned : plan.getAll()) {
            executeAction(planned, round);
        }
    }

    /**
     * Mengeksekusi satu {@link PlannedAction} lewat kontrak {@link AttackAction}.
     *
     * @param planned aksi yang direncanakan
     * @param round   nomor ronde
     * @return hasil eksekusi jika pelaku dan minimal satu target masih hidup
     */
    public Optional<ActionResult> executeAction(PlannedAction planned, int round) {
        Objects.requireNonNull(planned, "planned");
        Combatant actor = planned.actor();
        if (!actor.isAlive()) {
            return Optional.empty();
        }
        List<Combatant> aliveTargets = planned.targets().stream()
                .filter(Combatant::isAlive)
                .toList();
        if (aliveTargets.isEmpty()) {
            return Optional.empty();
        }

        BattleContext context = new BattleContext(actor, aliveTargets, calculator);
        ActionResult result = planned.action().execute(context);
        battleLog.record(round, TurnPhase.PLAYER_ACTION, result.actorName(),
                result.summary(), result.totalHpReduced());
        return Optional.of(result);
    }

    /**
     * Menjalankan giliran seluruh musuh yang masih hidup (AI sederhana: menyerang anggota tim
     * yang hidup dengan HP terendah).
     */
    public void executeEnemyActions(List<Combatant> allies, Room room, int round) {
        for (Enemy enemy : room.getEnemies()) {
            if (!enemy.isAlive() || enemy.getAttackPower() <= 0) {
                continue;
            }
            Optional<Combatant> targetOpt = selectLowestHpTarget(allies);
            if (targetOpt.isEmpty()) {
                return;
            }
            Combatant target = targetOpt.get();
            BattleContext context = new BattleContext(enemy, target, calculator);
            ActionResult result = BASIC_ATTACK.execute(context);
            battleLog.record(round, TurnPhase.ENEMY_ACTION, result.actorName(),
                    result.summary(), result.totalHpReduced());
        }
    }

    /**
     * Mengecek apakah masih ada anggota tim pemain yang hidup.
     */
    public boolean hasAliveAlly(List<Combatant> allies) {
        return allies.stream().anyMatch(Combatant::isAlive);
    }

    private void handleStartPhase(List<Combatant> allies, Room room, int round) {
        battleLog.record(round, TurnPhase.START, "Sistem",
                "Ronde " + round + " dimulai di " + room.getName(), 0);
        for (Combatant ally : allies) {
            if (ally.isAlive()) {
                ally.onRoundStart();
            }
        }
        for (Enemy enemy : room.getEnemies()) {
            if (enemy.isAlive()) {
                enemy.onRoundStart();
            }
        }
    }

    private void handleEndPhase(List<Combatant> allies, Room room, int round) {
        String status;
        if (!hasAliveAlly(allies)) {
            status = "Tim tumbang pada ronde " + round;
        } else if (room.isCompleted(round)) {
            status = "Ruangan " + room.getName() + " selesai pada ronde " + round;
        } else {
            status = "Ronde " + round + " berakhir";
        }
        battleLog.record(round, TurnPhase.END, "Sistem", status, 0);
    }

    private Optional<Combatant> selectLowestHpTarget(List<Combatant> allies) {
        return allies.stream()
                .filter(Combatant::isAlive)
                .min(Comparator.comparingInt(Combatant::getCurrentHp));
    }

    /**
     * Aksi serangan fisik dasar (0 mana, 0 cooldown, base power 0) agar serangan biasa
     * maupun serangan musuh tetap melewati kontrak {@link AttackAction}.
     */
    private static final class BasicStrikeAction implements AttackAction {

        @Override
        public String getName() {
            return "Serangan Dasar";
        }

        @Override
        public DamageType getDamageType() {
            return DamageType.PHYSICAL;
        }

        @Override
        public int getBasePower() {
            return 0;
        }

        @Override
        public TargetScope getTargetScope() {
            return TargetScope.SINGLE;
        }

        @Override
        public ActionResult execute(BattleContext context) {
            Combatant actor = context.getActor();
            Combatant target = context.getPrimaryTarget()
                    .orElseThrow(() -> new IllegalStateException("Target serangan dasar kosong"));
            int power = resolveAttackPower(actor);
            DamageResult damage = context.getCalculator().calculate(actor, power, target, this);
            int reduced = target.takeDamage(damage.amount(), damage.type());
            String critTag = damage.critical() ? " (CRITICAL!)" : "";
            String summary = String.format("%s menyerang %s: %d damage %s%s",
                    actor.getName(), target.getName(), damage.amount(),
                    damage.type().label(), critTag);
            return new ActionResult(actor.getName(), getName(), List.of(damage), reduced, summary);
        }

        private int resolveAttackPower(Combatant actor) {
            if (actor instanceof com.dungeonarena.entity.AbstractCombatant combatant) {
                return combatant.getAttackPower();
            }
            return 0;
        }
    }
}
