package com.dungeonarena.log;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Logger yang menambahkan log pertempuran ke sebuah file (di game: {@code logs/battle.log}).
 * [KONSEP] Bagian 4 – Checked {@link IOException} saat membuka file dideklarasikan dengan {@code throws};
 * kegagalan saat menulis dibungkus menjadi unchecked {@link UncheckedIOException}.
 * [KONSEP] Bagian 5 – Path diinjeksi lewat konstruktor sehingga test dapat memakai {@code @TempDir}.
 */
public class FileCombatLogger implements CombatLogger {

    private final BufferedWriter writer;
    private boolean closed;

    /**
     * Membuka (atau membuat) file log dalam mode tambah.
     *
     * @param file lokasi file log; folder induk dibuat bila belum ada
     * @throws IOException jika file tidak dapat dibuka
     */
    public FileCombatLogger(Path file) throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        this.writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    @Override
    public void log(String message) {
        if (closed) {
            throw new IllegalStateException("Logger sudah ditutup");
        }
        try {
            writer.write(message);
            writer.newLine();
            writer.flush();
        } catch (IOException ex) {
            throw new UncheckedIOException("Gagal menulis log", ex);
        }
    }

    /** Menutup file; aman dipanggil lebih dari sekali. */
    @Override
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        try {
            writer.close();
        } catch (IOException ex) {
            throw new UncheckedIOException("Gagal menutup log", ex);
        }
    }
}
