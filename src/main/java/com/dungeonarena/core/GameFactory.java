package com.dungeonarena.core;

import com.dungeonarena.combat.DamageCalculator;
import com.dungeonarena.combat.JavaRandomGenerator;
import com.dungeonarena.combat.RandomGenerator;
import com.dungeonarena.entity.Hero;
import com.dungeonarena.entity.HeroClass;
import com.dungeonarena.entity.SiegeMech;
import com.dungeonarena.exception.GameException;
import com.dungeonarena.item.LootBag;
import com.dungeonarena.item.LootItem;
import com.dungeonarena.item.Potion;
import com.dungeonarena.item.Rarity;
import com.dungeonarena.item.Weapon;
import com.dungeonarena.log.BattleLog;
import com.dungeonarena.log.CombatLogger;
import com.dungeonarena.log.ConsoleCombatLogger;
import com.dungeonarena.rule.DamageType;
import com.dungeonarena.rule.SkillMetadata;
import com.dungeonarena.rule.SkillRegistry;
import com.dungeonarena.ui.ConsoleInput;
import com.dungeonarena.ui.ConsoleMenu;

import java.io.PrintStream;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * Composition root untuk merakit seluruh komponen Dungeon &amp; Arena Tactical Engine.
 * [KONSEP] Bagian 5 – Dependency injection: seluruh dependensi ({@link RandomGenerator},
 * {@link CombatLogger}, {@link BattleLog}, {@link DamageCalculator}, {@link ConsoleInput})
 * dirakit di satu tempat dan disuntikkan lewat konstruktor.
 */
public final class GameFactory {

    private static final int DEFAULT_INVENTORY_CAPACITY = 10;

    private GameFactory() {
        // Kelas utilitas factory.
    }

    /**
     * Memuat konfigurasi level, mendaftarkan skill ke {@link SkillRegistry} sekali saat startup,
     * dan merakit objek {@link GameSession} siap main.
     *
     * @param levelPath jalur berkas konfigurasi level
     * @param scanner   sumber masukan terminal
     * @param out       aliran keluaran terminal
     * @return sesi permainan siap dijalankan
     * @throws GameException jika level gagal dimuat atau registrasi skill gagal
     */
    public static GameSession createSession(Path levelPath, Scanner scanner, PrintStream out)
            throws GameException {
        CombatLogger logger = new ConsoleCombatLogger(out);
        BattleLog battleLog = new BattleLog(logger);
        LevelLoader loader = new LevelLoader(battleLog, logger);
        LevelData levelData = loader.load(levelPath);

        SkillRegistry registry = new SkillRegistry();
        registry.registerAll(levelData.skillClassNames());

        RandomGenerator rng = new JavaRandomGenerator();
        DamageCalculator calculator = new DamageCalculator(rng);
        BattleEngine engine = new BattleEngine(calculator, battleLog);

        List<Hero> party = createParty(registry);
        SiegeMech mech = createMech(registry);
        LootBag<LootItem> inventory = createStarterInventory();

        ConsoleInput input = new ConsoleInput(scanner, out);
        ConsoleMenu menu = new ConsoleMenu(input, out);

        return new GameSession(levelData.rooms(), battleLog, party, mech,
                inventory, engine, menu, out);
    }

    private static List<Hero> createParty(SkillRegistry registry) {
        Hero borin = new Hero("Borin", HeroClass.KNIGHT, 120, 14, 6, 8, 30);
        borin.equip(new Weapon("Iron Sword", Rarity.COMMON, 3.0, 40, 6, DamageType.PHYSICAL));
        addRegisteredSkill(borin, registry, "com.dungeonarena.skill.SlashSkill");

        Hero aria = new Hero("Aria", HeroClass.MAGE, 70, 10, 3, 12, 60);
        aria.equip(new Weapon("Apprentice Staff", Rarity.UNCOMMON, 1.5, 50, 4, DamageType.FIRE));
        addRegisteredSkill(aria, registry, "com.dungeonarena.skill.FireballSkill");
        addRegisteredSkill(aria, registry, "com.dungeonarena.skill.FrostBoltSkill");

        Hero lyra = new Hero("Lyra", HeroClass.ARCHER, 85, 13, 4, 15, 45);
        lyra.equip(new Weapon("Hunter Bow", Rarity.UNCOMMON, 2.0, 55, 5, DamageType.PHYSICAL));
        if (registry.findByClassName("com.dungeonarena.skill.PoisonArrowSkill").isPresent()) {
            addRegisteredSkill(lyra, registry, "com.dungeonarena.skill.PoisonArrowSkill");
        } else {
            addRegisteredSkill(lyra, registry, "com.dungeonarena.skill.SlashSkill");
        }

        return List.of(borin, aria, lyra);
    }

    private static SiegeMech createMech(SkillRegistry registry) {
        SiegeMech ironclad = new SiegeMech("Ironclad", 150, 16, 6, 6, 40, 4);
        registry.findByClassName("com.dungeonarena.skill.CannonBarrageSkill")
                .map(SkillMetadata::instance)
                .ifPresent(ironclad::addSkill);
        return ironclad;
    }

    private static void addRegisteredSkill(Hero hero, SkillRegistry registry, String className) {
        registry.findByClassName(className)
                .map(SkillMetadata::instance)
                .ifPresent(hero::addSkill);
    }

    private static LootBag<LootItem> createStarterInventory() throws GameException {
        LootBag<LootItem> bag = new LootBag<>(DEFAULT_INVENTORY_CAPACITY);
        bag.add(new Potion("Healing Potion", Rarity.UNCOMMON, 0.4, 30, 40));
        bag.add(new Potion("Minor Potion", Rarity.COMMON, 0.3, 15, 25));
        return bag;
    }
}
