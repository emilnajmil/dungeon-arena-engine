package com.dungeonarena.core;

import com.dungeonarena.entity.Combatant;
import com.dungeonarena.entity.Hero;
import com.dungeonarena.entity.SiegeMech;
import com.dungeonarena.exception.InventoryFullException;
import com.dungeonarena.item.LootBag;
import com.dungeonarena.item.LootItem;
import com.dungeonarena.log.BattleLog;
import com.dungeonarena.rule.TurnPhase;
import com.dungeonarena.ui.ConsoleMenu;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Mengelola satu sesi permainan penuh melewati seluruh ruangan dungeon.
 * [KONSEP] Bagian 1 – Composition:
 * <ul>
 *   <li>{@code GameSession ◆── Room} (1..*): ruangan dimiliki sesi dan dihancurkan saat sesi berakhir.</li>
 *   <li>{@code GameSession ◆── BattleLog} (1): log pertempuran dimiliki sesi dan ditutup di akhir sesi.</li>
 * </ul>
 * [KONSEP] Bagian 1 – Aggregation:
 * <ul>
 *   <li>{@code GameSession ◇── Hero} (1..3): tim hero dibuat di luar sesi dan tetap ada setelah sesi selesai.</li>
 *   <li>{@code GameSession ◇── SiegeMech} (0..1): wahana taktis opsional yang juga bersifat agregasi.</li>
 * </ul>
 */
public class GameSession {

    private final List<Room> rooms;
    private final BattleLog battleLog;
    private final List<Hero> party;
    private final SiegeMech mech;
    private final LootBag<LootItem> inventory;
    private final BattleEngine engine;
    private final ConsoleMenu menu;
    private final PrintStream out;

    /**
     * @param rooms     daftar ruangan dungeon (minimal satu)
     * @param battleLog log pertempuran milik sesi ini
     * @param party     daftar hero (1..3)
     * @param mech      unit SiegeMech opsional (boleh {@code null})
     * @param inventory kantong loot tim
     * @param engine    mesin pertempuran
     * @param menu      antarmuka menu pemain
     * @param out       aliran keluaran teks
     */
    public GameSession(List<Room> rooms, BattleLog battleLog, List<Hero> party, SiegeMech mech,
                       LootBag<LootItem> inventory, BattleEngine engine, ConsoleMenu menu,
                       PrintStream out) {
        this.rooms = new ArrayList<>(Objects.requireNonNull(rooms, "rooms"));
        if (this.rooms.isEmpty()) {
            throw new IllegalArgumentException("Sesi permainan memerlukan minimal satu ruangan");
        }
        this.battleLog = Objects.requireNonNull(battleLog, "battleLog");
        this.party = new ArrayList<>(Objects.requireNonNull(party, "party"));
        if (this.party.isEmpty() || this.party.size() > 3) {
            throw new IllegalArgumentException("Tim hero harus berisi 1 sampai 3 hero");
        }
        this.mech = mech;
        this.inventory = Objects.requireNonNull(inventory, "inventory");
        this.engine = Objects.requireNonNull(engine, "engine");
        this.menu = Objects.requireNonNull(menu, "menu");
        this.out = Objects.requireNonNull(out, "out");
    }

    /**
     * Memulai sesi dungeon dari ruangan pertama hingga ruangan boss, lalu menampilkan ringkasan akhir.
     *
     * @return {@code true} jika tim berhasil menyelesaikan semua ruangan
     */
    public boolean start() {
        List<Combatant> allies = buildAllies();
        int totalRounds = 0;
        boolean victory = true;

        out.println("====================================================");
        out.println("     DUNGEON & ARENA TACTICAL ENGINE (DEMO)         ");
        out.println("====================================================");

        try {
            for (int i = 0; i < rooms.size(); i++) {
                Room room = rooms.get(i);
                int roomNumber = i + 1;
                out.printf("%n>>> Memasuki Ruangan %d: %s (%d petak) <<<%n",
                        roomNumber, room.getName(), room.getTileCount());
                triggerRoomTraps(room, allies, totalRounds + 1);

                int roomRound = 0;
                while (!room.isCompleted(roomRound) && engine.hasAliveAlly(allies)) {
                    roomRound++;
                    totalRounds++;
                    runSingleRound(roomNumber, room, roomRound, allies);
                }

                if (!engine.hasAliveAlly(allies)) {
                    victory = false;
                    break;
                }
                collectRoomLoot(room);
                out.printf(">>> Ruangan %s berhasil diselesaikan! <<<%n", room.getName());
            }

            printSummary(victory, totalRounds);
            return victory;
        } finally {
            cleanupSession();
        }
    }

    private void runSingleRound(int roomNumber, Room room, int round, List<Combatant> allies) {
        ActionPlan emptyPlan = new ActionPlan();
        engine.executePhase(TurnPhase.START, allies, room, emptyPlan, round);

        ActionPlan plan = menu.planRound(roomNumber, room, round, allies, inventory, battleLog);
        engine.executePhase(TurnPhase.PLANNING, allies, room, plan, round);
        engine.executePhase(TurnPhase.PLAYER_ACTION, allies, room, plan, round);

        if (!room.isCompleted(round)) {
            engine.executePhase(TurnPhase.ENEMY_ACTION, allies, room, plan, round);
        }
        engine.executePhase(TurnPhase.END, allies, room, plan, round);
    }

    private void triggerRoomTraps(Room room, List<Combatant> allies, int round) {
        if (room.getTraps().isEmpty()) {
            return;
        }
        Optional<Combatant> vanguard = allies.stream().filter(Combatant::isAlive).findFirst();
        if (vanguard.isEmpty()) {
            return;
        }
        Combatant victim = vanguard.get();
        for (Trap trap : room.getTraps()) {
            int dmg = trap.trigger(victim);
            if (dmg > 0) {
                String msg = String.format("%s menginjak %s di petak %d (-%d HP)",
                        victim.getName(), trap.getName(), trap.getPosition(), dmg);
                battleLog.record(round, TurnPhase.START, trap.getName(), msg, dmg);
            }
        }
    }

    private void collectRoomLoot(Room room) {
        if (room.getLoot().isEmpty()) {
            return;
        }
        out.println("[LOOT] Peti harta dibuka:");
        for (LootItem item : room.getLoot()) {
            try {
                inventory.add(item);
                out.println("  + Diperoleh: " + item);
            } catch (InventoryFullException ex) {
                out.println("  [!] " + ex.getMessage() + " (" + item.getName() + " ditinggalkan)");
            }
        }
    }

    private void printSummary(boolean victory, int totalRounds) {
        out.println("\n====================================================");
        out.println(victory ? "  KEMENANGAN! Seluruh ruangan dungeon ditaklukkan!"
                : "  KEKALAHAN! Tim tumbang di dalam dungeon.");
        out.printf("  Total ronde      : %d%n", totalRounds);
        out.printf("  Catatan riwayat  : %d entri%n", battleLog.size());
        out.printf("  Item di LootBag  : %d/%d (nilai total %.0f emas)%n",
                inventory.size(), inventory.getCapacity(), LootBag.totalValue(inventory.sortedNatural()));
        out.println("====================================================");
    }

    private void cleanupSession() {
        for (Room room : rooms) {
            room.destroy();
        }
        battleLog.close();
    }

    private List<Combatant> buildAllies() {
        List<Combatant> allies = new ArrayList<>(party);
        if (mech != null) {
            allies.add(mech);
        }
        return allies;
    }

    public List<Room> getRooms() {
        return Collections.unmodifiableList(rooms);
    }

    public List<Hero> getParty() {
        return Collections.unmodifiableList(party);
    }

    public Optional<SiegeMech> getMech() {
        return Optional.ofNullable(mech);
    }

    public LootBag<LootItem> getInventory() {
        return inventory;
    }

    public BattleLog getBattleLog() {
        return battleLog;
    }
}
