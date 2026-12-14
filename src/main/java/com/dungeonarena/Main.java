package com.dungeonarena;

import com.dungeonarena.core.GameFactory;
import com.dungeonarena.core.GameSession;
import com.dungeonarena.exception.GameException;
import com.dungeonarena.exception.LevelLoadException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * Titik masuk program Dungeon &amp; Arena Tactical Engine.
 * Jalankan dengan: {@code java -ea -cp target/classes com.dungeonarena.Main}
 * atau sertakan jalur file level kustom sebagai argumen pertama (misalnya {@code broken-level.txt}).
 */
public final class Main {

    private static final Path DEFAULT_LEVEL = Path.of("src/main/resources/levels/demo-level.txt");
    private static final Path TARGET_LEVEL = Path.of("target/classes/levels/demo-level.txt");

    private Main() {
        // Kelas utilitas titik masuk; tidak untuk diinstansiasi.
    }

    /**
     * Memuat konfigurasi level dan menjalankan sesi demo interaktif di terminal.
     *
     * @param args opsional: {@code args[0]} sebagai jalur file level
     */
    public static void main(String[] args) {
        Path levelPath = resolveLevelPath(args);
        try (Scanner scanner = new Scanner(System.in)) {
            GameSession session = GameFactory.createSession(levelPath, scanner, System.out);
            session.start();
        } catch (LevelLoadException ex) {
            System.err.println("[GAGAL MEMUAT LEVEL] " + ex.getMessage());
            if (ex.getCause() != null) {
                System.err.println("  Penyebab: " + ex.getCause().getClass().getSimpleName()
                        + " - " + ex.getCause().getMessage());
            }
        } catch (GameException ex) {
            System.err.println("[KESALAHAN GAME] " + ex.getMessage());
        }
    }

    private static Path resolveLevelPath(String[] args) {
        if (args.length > 0 && !args[0].isBlank()) {
            return Path.of(args[0]);
        }
        if (Files.exists(DEFAULT_LEVEL)) {
            return DEFAULT_LEVEL;
        }
        return TARGET_LEVEL;
    }
}
