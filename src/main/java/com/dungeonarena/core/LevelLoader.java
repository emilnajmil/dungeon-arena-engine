package com.dungeonarena.core;

import com.dungeonarena.entity.EmberDragon;
import com.dungeonarena.entity.Enemy;
import com.dungeonarena.entity.Goblin;
import com.dungeonarena.entity.SkeletonArcher;
import com.dungeonarena.entity.TrainingDummy;
import com.dungeonarena.exception.LevelLoadException;
import com.dungeonarena.item.LootItem;
import com.dungeonarena.item.Potion;
import com.dungeonarena.item.Rarity;
import com.dungeonarena.item.Weapon;
import com.dungeonarena.log.BattleLog;
import com.dungeonarena.log.CombatLogger;
import com.dungeonarena.rule.DamageType;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Memuat konfigurasi level (daftar skill, ruangan, musuh, jebakan, dan loot) dari berkas teks.
 * [KONSEP] Bagian 4 – Penanganan Exception:
 * <ul>
 *   <li>{@link #loadRaw(Path)} memperlihatkan {@code try}, multi-catch ({@code IOException | NumberFormatException}),
 *       <b>rethrow</b> ({@code throw ex}), serta blok {@code finally} yang selalu menutup {@link BufferedReader}
 *       dan menutup sesi log baik saat sukses maupun gagal.</li>
 *   <li>{@link #load(Path)} membungkus exception penyebab menjadi checked custom exception
 *       {@link LevelLoadException} (<b>exception chaining</b>).</li>
 * </ul>
 */
public class LevelLoader {

    private static final String LOAD_SESSION = "load-level";

    private final BattleLog battleLog;
    private final CombatLogger logger;

    /**
     * @param battleLog log pertempuran untuk membuka/menutup sesi pemuatan level
     * @param logger    logger untuk mencatat pesan kesalahan saat pemuatan gagal
     */
    public LevelLoader(BattleLog battleLog, CombatLogger logger) {
        this.battleLog = Objects.requireNonNull(battleLog, "battleLog");
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    /**
     * Memuat konfigurasi level dan melempar ulang ({@code throw ex}) exception mentah bila gagal.
     * Blok {@code finally} menjamin reader dan sesi log selalu ditutup.
     *
     * @param path jalur berkas level
     * @return data level hasil parsing
     * @throws IOException           jika berkas tidak dapat dibaca atau format tidak valid
     * @throws NumberFormatException jika angka pada berkas level rusak
     */
    public LevelData loadRaw(Path path) throws IOException {
        Objects.requireNonNull(path, "path");
        BufferedReader reader = null;
        battleLog.openSession(LOAD_SESSION);
        try {
            reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
            return parseAll(reader);
        } catch (IOException | NumberFormatException ex) {
            logger.log("Gagal memuat level '" + path + "': " + ex.getMessage());
            throw ex;
        } finally {
            closeReaderQuietly(reader);
            battleLog.closeSession(LOAD_SESSION);
        }
    }

    /**
     * Memuat konfigurasi level dan membungkus kegagalan menjadi {@link LevelLoadException}
     * dengan mempertahankan {@code cause} asli (exception chaining).
     *
     * @param path jalur berkas level
     * @return data level hasil parsing
     * @throws LevelLoadException jika berkas tidak ditemukan, gagal dibaca, atau format/angka rusak
     */
    public LevelData load(Path path) throws LevelLoadException {
        try {
            return loadRaw(path);
        } catch (IOException | NumberFormatException ex) {
            throw new LevelLoadException("Gagal memuat konfigurasi level dari " + path, ex);
        }
    }

    private LevelData parseAll(BufferedReader reader) throws IOException {
        List<String> skills = new ArrayList<>();
        List<Room> rooms = new ArrayList<>();
        Room currentRoom = null;

        String line;
        int lineNumber = 0;
        while ((line = reader.readLine()) != null) {
            lineNumber++;
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            currentRoom = parseLine(trimmed, lineNumber, skills, rooms, currentRoom);
        }
        return new LevelData(skills, rooms);
    }

    private Room parseLine(String line, int lineNumber, List<String> skills,
                           List<Room> rooms, Room currentRoom) throws IOException {
        String[] parts = line.split(";");
        String directive = parts[0].trim().toUpperCase();
        return switch (directive) {
            case "SKILLS" -> {
                parseSkills(parts, skills, lineNumber);
                yield currentRoom;
            }
            case "ROOM" -> {
                Room room = parseRoom(parts, lineNumber);
                rooms.add(room);
                yield room;
            }
            case "ENEMY" -> {
                requireRoom(currentRoom, directive, lineNumber).addEnemy(parseEnemy(parts, lineNumber));
                yield currentRoom;
            }
            case "TRAP" -> {
                parseTrap(parts, requireRoom(currentRoom, directive, lineNumber), lineNumber);
                yield currentRoom;
            }
            case "LOOT" -> {
                requireRoom(currentRoom, directive, lineNumber).addLoot(parseLoot(parts, lineNumber));
                yield currentRoom;
            }
            default -> throw new IOException("Baris " + lineNumber + ": instruksi tidak dikenal '" + directive + "'");
        };
    }

    private void parseSkills(String[] parts, List<String> skills, int lineNumber) throws IOException {
        if (parts.length < 2) {
            throw new IOException("Baris " + lineNumber + ": format SKILLS tidak lengkap");
        }
        for (String name : parts[1].split(",")) {
            String trimmed = name.trim();
            if (!trimmed.isEmpty()) {
                skills.add(trimmed);
            }
        }
    }

    private Room parseRoom(String[] parts, int lineNumber) throws IOException {
        if (parts.length < 3) {
            throw new IOException("Baris " + lineNumber + ": format ROOM tidak lengkap");
        }
        String name = parts[1].trim();
        int tileLength = Integer.parseInt(parts[2].trim());
        int roundLimit = 0;
        if (parts.length >= 4 && parts[3].trim().startsWith("ROUND_LIMIT=")) {
            roundLimit = Integer.parseInt(parts[3].trim().substring("ROUND_LIMIT=".length()));
        }
        return new Room(name, tileLength, roundLimit);
    }

    private Enemy parseEnemy(String[] parts, int lineNumber) throws IOException {
        if (parts.length < 3 || !parts[2].trim().startsWith("HP=")) {
            throw new IOException("Baris " + lineNumber + ": format ENEMY harus ENEMY;Tipe;HP=angka");
        }
        String type = parts[1].trim();
        int hp = Integer.parseInt(parts[2].trim().substring("HP=".length()));
        return switch (type) {
            case "TrainingDummy" -> new TrainingDummy(hp);
            case "Goblin" -> new Goblin(hp);
            case "SkeletonArcher" -> new SkeletonArcher(hp);
            case "EmberDragon" -> new EmberDragon(hp);
            default -> throw new IOException("Baris " + lineNumber + ": tipe musuh tidak dikenal '" + type + "'");
        };
    }

    private void parseTrap(String[] parts, Room room, int lineNumber) throws IOException {
        if (parts.length < 5) {
            throw new IOException("Baris " + lineNumber + ": format TRAP tidak lengkap");
        }
        int position = Integer.parseInt(parts[1].trim());
        String name = parts[2].trim();
        int damage = Integer.parseInt(parts[3].trim());
        DamageType damageType = DamageType.valueOf(parts[4].trim().toUpperCase());
        room.addTrap(position, name, damage, damageType);
    }

    private LootItem parseLoot(String[] parts, int lineNumber) throws IOException {
        if (parts.length < 7) {
            throw new IOException("Baris " + lineNumber + ": format LOOT tidak lengkap");
        }
        String kind = parts[1].trim();
        String name = parts[2].trim();
        Rarity rarity = Rarity.valueOf(parts[3].trim().toUpperCase());
        double weight = Double.parseDouble(parts[4].trim());
        int value = Integer.parseInt(parts[5].trim());

        if ("Weapon".equalsIgnoreCase(kind)) {
            if (parts.length < 8) {
                throw new IOException("Baris " + lineNumber + ": format LOOT Weapon tidak lengkap");
            }
            int attackBonus = Integer.parseInt(parts[6].trim());
            DamageType damageType = DamageType.valueOf(parts[7].trim().toUpperCase());
            return new Weapon(name, rarity, weight, value, attackBonus, damageType);
        }
        if ("Potion".equalsIgnoreCase(kind)) {
            int healAmount = Integer.parseInt(parts[6].trim());
            return new Potion(name, rarity, weight, value, healAmount);
        }
        throw new IOException("Baris " + lineNumber + ": jenis loot tidak dikenal '" + kind + "'");
    }

    private Room requireRoom(Room currentRoom, String directive, int lineNumber) throws IOException {
        if (currentRoom == null) {
            throw new IOException("Baris " + lineNumber + ": " + directive + " harus berada setelah ROOM");
        }
        return currentRoom;
    }

    private void closeReaderQuietly(BufferedReader reader) {
        if (reader == null) {
            return;
        }
        try {
            reader.close();
        } catch (IOException ex) {
            logger.log("Peringatan: gagal menutup reader level: " + ex.getMessage());
        }
    }
}
