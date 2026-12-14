package com.dungeonarena.ui;

import com.dungeonarena.core.ActionPlan;
import com.dungeonarena.core.BattleContext;
import com.dungeonarena.core.BattleEngine;
import com.dungeonarena.core.PlannedAction;
import com.dungeonarena.core.Room;
import com.dungeonarena.entity.Combatant;
import com.dungeonarena.entity.Enemy;
import com.dungeonarena.entity.Hero;
import com.dungeonarena.entity.SiegeMech;
import com.dungeonarena.exception.GameException;
import com.dungeonarena.exception.InsufficientManaException;
import com.dungeonarena.exception.InventoryFullException;
import com.dungeonarena.exception.SkillOnCooldownException;
import com.dungeonarena.item.ItemComparators;
import com.dungeonarena.item.LootBag;
import com.dungeonarena.item.LootItem;
import com.dungeonarena.item.Potion;
import com.dungeonarena.item.Weapon;
import com.dungeonarena.log.BattleHistoryBrowser;
import com.dungeonarena.log.BattleLog;
import com.dungeonarena.rule.DamageType;
import com.dungeonarena.rule.ResourceType;
import com.dungeonarena.skill.ActionResult;
import com.dungeonarena.skill.AttackAction;
import com.dungeonarena.skill.TargetScope;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Antarmuka menu teks untuk menyusun aksi pemain pada fase {@code TurnPhase.PLANNING},
 * melihat/mengurutkan inventory, menelusuri riwayat pertempuran, dan membatalkan rencana terakhir.
 * [KONSEP] Bagian 4 – Event handler aksi konsol ({@link #handleAction}): menangkap
 * {@code InsufficientManaException | SkillOnCooldownException} (multi-catch), menampilkan pesan
 * ramah agar pemain tidak kehilangan giliran, dan melempar ulang exception tak terduga.
 */
public class ConsoleMenu {

    private final ConsoleInput input;
    private final PrintStream out;

    public ConsoleMenu(ConsoleInput input, PrintStream out) {
        this.input = Objects.requireNonNull(input, "input");
        this.out = Objects.requireNonNull(out, "out");
    }

    /**
     * Memandu pemain menyusun {@link ActionPlan} untuk seluruh anggota tim yang masih hidup.
     */
    public ActionPlan planRound(int roomNumber, Room room, int round, List<Combatant> allies,
                                LootBag<LootItem> inventory, BattleLog battleLog) {
        ActionPlan plan = new ActionPlan();
        List<Combatant> aliveAllies = allies.stream().filter(Combatant::isAlive).toList();
        int index = 0;

        while (index < aliveAllies.size()) {
            Combatant actor = aliveAllies.get(index);
            printTurnHeader(roomNumber, room, round, actor);
            out.println("1. Serang  2. Skill  3. Item  4. Inventory  5. Riwayat  6. Batalkan rencana terakhir");
            int choice = input.readChoice(1, 6);

            switch (choice) {
                case 1 -> {
                    Optional<PlannedAction> basic = planBasicAttack(actor, room);
                    if (basic.isPresent()) {
                        plan.add(basic.get());
                        index++;
                    }
                }
                case 2 -> {
                    Optional<PlannedAction> skillAction = handleAction(
                            () -> planSkillAction(actor, room));
                    if (skillAction.isPresent()) {
                        plan.add(skillAction.get());
                        index++;
                    }
                }
                case 3 -> useOrEquipItem(actor, allies, inventory);
                case 4 -> showInventoryMenu(inventory);
                case 5 -> browseHistory(battleLog);
                case 6 -> {
                    Optional<PlannedAction> undone = plan.undoLast();
                    if (undone.isPresent()) {
                        out.println("[<] Rencana dibatalkan: " + undone.get().actor().getName()
                                + " - " + undone.get().action().getName());
                        if (index > 0) {
                            index--;
                        }
                    } else {
                        out.println("[!] Belum ada rencana aksi yang bisa dibatalkan.");
                    }
                }
                default -> throw new IllegalStateException("Pilihan menu tidak dikenal: " + choice);
            }
        }
        return plan;
    }

    /**
     * Event handler aksi konsol: menangkap {@link InsufficientManaException} dan
     * {@link SkillOnCooldownException} secara ramah tanpa menghilangkan giliran pemain,
     * sedangkan kesalahan tak terduga dicatat lalu di-rethrow.
     *
     * @param actionSupplier pemasok rencana aksi yang mungkin melempar checked exception game
     * @return rencana aksi jika valid, atau kosong jika gagal validasi sumber daya/cooldown
     */
    public Optional<PlannedAction> handleAction(ActionSupplier actionSupplier) {
        Objects.requireNonNull(actionSupplier, "actionSupplier");
        try {
            return actionSupplier.get();
        } catch (InsufficientManaException | SkillOnCooldownException ex) {
            out.println("[!] " + ex.getMessage());
            out.println("    Silakan pilih aksi lain.");
            return Optional.empty();
        } catch (RuntimeException ex) {
            out.println("[ERROR] Terjadi kesalahan tak terduga pada aksi: " + ex.getMessage());
            throw ex;
        }
    }

    /** Kontrak fungsional untuk aksi menu yang dapat melempar exception mana/cooldown. */
    @FunctionalInterface
    public interface ActionSupplier {
        Optional<PlannedAction> get() throws InsufficientManaException, SkillOnCooldownException;
    }

    private Optional<PlannedAction> planBasicAttack(Combatant actor, Room room) {
        Optional<Combatant> target = selectEnemyTarget(room);
        return target.map(t -> new PlannedAction(actor, BattleEngine.basicAttack(), t));
    }

    private Optional<PlannedAction> planSkillAction(Combatant actor, Room room)
            throws InsufficientManaException, SkillOnCooldownException {
        if (actor instanceof Hero hero) {
            return planHeroSkill(hero, room);
        }
        if (actor instanceof SiegeMech mech) {
            return planMechSkill(mech, room);
        }
        out.println("[!] Unit ini tidak memiliki daftar skill.");
        return Optional.empty();
    }

    private Optional<PlannedAction> planHeroSkill(Hero hero, Room room)
            throws InsufficientManaException, SkillOnCooldownException {
        List<AttackAction> skills = hero.getSkills();
        if (skills.isEmpty()) {
            out.println("[!] " + hero.getName() + " tidak memiliki skill.");
            return Optional.empty();
        }
        out.print("Pilih skill (0 batal): ");
        for (int i = 0; i < skills.size(); i++) {
            AttackAction s = skills.get(i);
            String cdText = hero.getCooldown(i) > 0
                    ? "CD tersisa " + hero.getCooldown(i)
                    : "CD " + s.getCooldownTurns();
            out.printf("%d. %s (%d MP, %s)  ", i + 1, s.getName(), s.getResourceCost(), cdText);
        }
        out.println();

        int pick = input.readChoice(0, skills.size());
        if (pick == 0) {
            return Optional.empty();
        }
        int skillIndex = pick - 1;
        AttackAction chosen = skills.get(skillIndex);
        if (hero.getCooldown(skillIndex) > 0) {
            throw new SkillOnCooldownException(chosen.getName(), hero.getCooldown(skillIndex));
        }
        if (hero.getMana() < chosen.getResourceCost()) {
            throw new InsufficientManaException(hero.getName(), chosen.getName(),
                    chosen.getResourceCost(), hero.getMana());
        }

        List<Combatant> targets = resolveTargetsForSkill(chosen, room);
        if (targets.isEmpty()) {
            return Optional.empty();
        }
        AttackAction wrapped = new BoundHeroSkill(hero, skillIndex, chosen);
        return Optional.of(new PlannedAction(hero, wrapped, targets));
    }

    private Optional<PlannedAction> planMechSkill(SiegeMech mech, Room room)
            throws InsufficientManaException, SkillOnCooldownException {
        List<AttackAction> skills = mech.getSkills();
        if (skills.isEmpty()) {
            out.println("[!] " + mech.getName() + " tidak memiliki skill.");
            return Optional.empty();
        }
        out.print("Pilih skill (0 batal): ");
        for (int i = 0; i < skills.size(); i++) {
            AttackAction s = skills.get(i);
            String cdText = mech.getCooldown(i) > 0
                    ? "CD tersisa " + mech.getCooldown(i)
                    : "CD " + s.getCooldownTurns();
            out.printf("%d. %s (%d Fuel, %s)  ", i + 1, s.getName(), s.getResourceCost(), cdText);
        }
        out.println();

        int pick = input.readChoice(0, skills.size());
        if (pick == 0) {
            return Optional.empty();
        }
        int skillIndex = pick - 1;
        AttackAction chosen = skills.get(skillIndex);
        if (mech.getCooldown(skillIndex) > 0) {
            throw new SkillOnCooldownException(chosen.getName(), mech.getCooldown(skillIndex));
        }
        if (mech.getFuel() < chosen.getResourceCost()) {
            throw new InsufficientManaException(mech.getName(), chosen.getName(),
                    chosen.getResourceCost(), mech.getFuel());
        }

        List<Combatant> targets = resolveTargetsForSkill(chosen, room);
        if (targets.isEmpty()) {
            return Optional.empty();
        }
        AttackAction wrapped = new BoundMechSkill(mech, skillIndex, chosen);
        return Optional.of(new PlannedAction(mech, wrapped, targets));
    }

    private List<Combatant> resolveTargetsForSkill(AttackAction skill, Room room) {
        if (skill.getTargetScope() == TargetScope.ALL_ENEMIES) {
            return room.getEnemies().stream()
                    .filter(Enemy::isAlive)
                    .map(e -> (Combatant) e)
                    .toList();
        }
        return selectEnemyTarget(room).map(List::of).orElse(List.of());
    }

    private Optional<Combatant> selectEnemyTarget(Room room) {
        List<Enemy> alive = room.getEnemies().stream().filter(Enemy::isAlive).toList();
        if (alive.isEmpty()) {
            return Optional.empty();
        }
        out.print("Pilih target (0 batal): ");
        for (int i = 0; i < alive.size(); i++) {
            Enemy e = alive.get(i);
            out.printf("%d. %s [HP %d/%d]  ", i + 1, e.getName(), e.getCurrentHp(), e.getMaxHp());
        }
        out.println();
        int pick = input.readChoice(0, alive.size());
        return pick == 0 ? Optional.empty() : Optional.of(alive.get(pick - 1));
    }

    private void useOrEquipItem(Combatant actor, List<Combatant> allies, LootBag<LootItem> inventory) {
        List<LootItem> items = new ArrayList<>();
        inventory.forEach(items::add);
        if (items.isEmpty()) {
            out.println("[!] Inventory kosong.");
            return;
        }
        out.println("Pilih item untuk dipakai/dipasang (0 batal):");
        for (int i = 0; i < items.size(); i++) {
            out.printf("  %d. %s%n", i + 1, items.get(i));
        }
        int pick = input.readChoice(0, items.size());
        if (pick == 0) {
            return;
        }
        LootItem chosen = items.get(pick - 1);
        if (chosen instanceof Potion potion) {
            usePotion(potion, allies, inventory);
        } else if (chosen instanceof Weapon weapon && actor instanceof Hero hero) {
            equipWeapon(hero, weapon, inventory);
        } else {
            out.println("[!] Item ini hanya bisa dipasang oleh Hero.");
        }
    }

    private void usePotion(Potion potion, List<Combatant> allies, LootBag<LootItem> inventory) {
        List<Combatant> alive = allies.stream().filter(Combatant::isAlive).toList();
        out.println("Gunakan " + potion.getName() + " pada siapa?");
        for (int i = 0; i < alive.size(); i++) {
            Combatant c = alive.get(i);
            out.printf("  %d. %s [HP %d/%d]%n", i + 1, c.getName(), c.getCurrentHp(), c.getMaxHp());
        }
        int pick = input.readChoice(1, alive.size());
        Combatant target = alive.get(pick - 1);
        if (target instanceof com.dungeonarena.entity.AbstractCombatant combatant) {
            int healed = combatant.heal(potion.getHealAmount());
            inventory.remove(potion);
            out.printf("[+] %s meminum %s (+%d HP, kini %d/%d)%n",
                    target.getName(), potion.getName(), healed,
                    target.getCurrentHp(), target.getMaxHp());
        }
    }

    private void equipWeapon(Hero hero, Weapon weapon, LootBag<LootItem> inventory) {
        inventory.remove(weapon);
        Weapon previous = hero.equip(weapon);
        out.println("[+] " + hero.getName() + " memasang " + weapon.getName()
                + " (Total Attack: " + hero.getTotalAttack() + ")");
        if (previous != null) {
            try {
                inventory.add(previous);
                out.println("    Senjata lama (" + previous.getName() + ") dikembalikan ke LootBag.");
            } catch (InventoryFullException ex) {
                out.println("[!] " + ex.getMessage());
            }
        }
    }

    private void showInventoryMenu(LootBag<LootItem> inventory) {
        out.printf("=== INVENTORY (%d/%d item | Berat %.1f kg | Nilai total %.0f emas) ===%n",
                inventory.size(), inventory.getCapacity(),
                inventory.getTotalWeight(), LootBag.totalValue(inventory.sortedNatural()));
        if (inventory.isEmpty()) {
            out.println("  (kosong)");
            return;
        }
        out.println("Urutkan tampilan: 1. Bawaan (Comparable)  2. Multi-kriteria (Rarity -> Berat -> Nama)  0. Kembali");
        int pick = input.readChoice(0, 2);
        if (pick == 0) {
            return;
        }
        List<LootItem> sorted = (pick == 1)
                ? inventory.sortedNatural()
                : inventory.sorted(ItemComparators.chain(
                        ItemComparators.BY_RARITY_DESC,
                        ItemComparators.BY_WEIGHT_ASC,
                        ItemComparators.BY_NAME));
        for (int i = 0; i < sorted.size(); i++) {
            out.printf("  %d. %s%n", i + 1, sorted.get(i));
        }
    }

    private void browseHistory(BattleLog battleLog) {
        if (battleLog.isEmpty()) {
            out.println("[!] Riwayat pertempuran masih kosong.");
            return;
        }
        BattleHistoryBrowser browser = battleLog.historyBrowser();
        out.println("=== RIWAYAT PERTEMPURAN ([n] berikutnya, [p] sebelumnya, [q] keluar) ===");
        while (true) {
            String cmd = input.readCommand();
            switch (cmd) {
                case "n" -> {
                    if (browser.hasNext()) {
                        out.println("  " + browser.next().format());
                    } else {
                        out.println("  Sudah di akhir riwayat.");
                    }
                }
                case "p" -> {
                    if (browser.hasPrevious()) {
                        out.println("  " + browser.previous().format());
                    } else {
                        out.println("  Sudah di awal riwayat.");
                    }
                }
                case "q" -> {
                    return;
                }
                default -> out.println("[!] Perintah tidak dikenal. Gunakan n, p, atau q.");
            }
        }
    }

    private void printTurnHeader(int roomNumber, Room room, int round, Combatant actor) {
        out.printf("%n=== ROOM %d: %s ===   Ronde %d%n", roomNumber, room.getName(), round);
        out.print("Musuh: ");
        for (Enemy e : room.getEnemies()) {
            String status = e.isAlive() ? ("HP " + e.getCurrentHp() + "/" + e.getMaxHp()) : "TUMBANG";
            out.printf("%s [%s]  ", e.getName(), status);
        }
        out.println();
        if (actor instanceof Hero hero) {
            out.printf("Giliran %s [HP %d/%d | MP %d/%d]%n",
                    hero.getName(), hero.getCurrentHp(), hero.getMaxHp(),
                    hero.getMana(), hero.getMaxMana());
        } else if (actor instanceof SiegeMech mech) {
            out.printf("Giliran %s [HP %d/%d | Fuel %d/%d]%n",
                    mech.getName(), mech.getCurrentHp(), mech.getMaxHp(),
                    mech.getFuel(), mech.getMaxFuel());
        } else {
            out.printf("Giliran %s [HP %d/%d]%n", actor.getName(), actor.getCurrentHp(), actor.getMaxHp());
        }
    }

    /** Adapter kecil agar skill Hero dieksekusi lewat {@code Hero.castSkill} saat fase PLAYER_ACTION. */
    private record BoundHeroSkill(Hero hero, int skillIndex, AttackAction delegate) implements AttackAction {
        @Override public String getName() { return delegate.getName(); }
        @Override public DamageType getDamageType() { return delegate.getDamageType(); }
        @Override public int getBasePower() { return delegate.getBasePower(); }
        @Override public TargetScope getTargetScope() { return delegate.getTargetScope(); }
        @Override public int getResourceCost() { return delegate.getResourceCost(); }
        @Override public int getCooldownTurns() { return delegate.getCooldownTurns(); }
        @Override public ResourceType getResourceType() { return delegate.getResourceType(); }

        @Override
        public ActionResult execute(BattleContext context) {
            Combatant target = context.getPrimaryTarget().orElse(null);
            try {
                return hero.castSkill(skillIndex, target, context);
            } catch (GameException ex) {
                throw new IllegalStateException("Gagal mengeksekusi skill terencana: " + ex.getMessage(), ex);
            }
        }
    }

    /** Adapter kecil agar skill SiegeMech dieksekusi lewat {@code SiegeMech.castSkill} saat fase PLAYER_ACTION. */
    private record BoundMechSkill(SiegeMech mech, int skillIndex, AttackAction delegate) implements AttackAction {
        @Override public String getName() { return delegate.getName(); }
        @Override public DamageType getDamageType() { return delegate.getDamageType(); }
        @Override public int getBasePower() { return delegate.getBasePower(); }
        @Override public TargetScope getTargetScope() { return delegate.getTargetScope(); }
        @Override public int getResourceCost() { return delegate.getResourceCost(); }
        @Override public int getCooldownTurns() { return delegate.getCooldownTurns(); }
        @Override public ResourceType getResourceType() { return delegate.getResourceType(); }

        @Override
        public ActionResult execute(BattleContext context) {
            try {
                return mech.castSkill(skillIndex, context);
            } catch (GameException ex) {
                throw new IllegalStateException("Gagal mengeksekusi skill mech terencana: " + ex.getMessage(), ex);
            }
        }
    }
}
