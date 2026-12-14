package com.dungeonarena.log;

import java.io.PrintStream;
import java.util.Objects;

/**
 * Logger yang mencetak ke konsol.
 * [KONSEP] Bagian 5 – {@link PrintStream} diinjeksi lewat konstruktor agar outputnya bisa diuji.
 */
public class ConsoleCombatLogger implements CombatLogger {

    private static final String PREFIX = "[LOG] ";

    private final PrintStream out;

    /** Membuat logger yang menulis ke {@code System.out}. */
    public ConsoleCombatLogger() {
        this(System.out);
    }

    /**
     * @param out stream tujuan, tidak boleh {@code null}
     */
    public ConsoleCombatLogger(PrintStream out) {
        this.out = Objects.requireNonNull(out, "out tidak boleh null");
    }

    @Override
    public void log(String message) {
        out.println(PREFIX + message);
    }

    /** Hanya mem-flush; {@code System.out} sengaja tidak ditutup. */
    @Override
    public void close() {
        out.flush();
    }
}
