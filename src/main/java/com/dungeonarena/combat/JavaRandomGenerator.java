package com.dungeonarena.combat;

import java.util.Random;

/**
 * Implementasi produksi {@link RandomGenerator} yang membungkus {@link java.util.Random}.
 * [KONSEP] Bagian 5 – Implementasi nyata dari dependensi yang di test digantikan mock.
 */
public class JavaRandomGenerator implements RandomGenerator {

    private final Random random;

    /** Membuat generator dengan seed acak (dipakai saat bermain). */
    public JavaRandomGenerator() {
        this.random = new Random();
    }

    /**
     * Membuat generator dengan seed tetap, berguna untuk demo yang dapat diulang.
     *
     * @param seed seed untuk {@link Random}
     */
    public JavaRandomGenerator(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public double nextDouble() {
        return random.nextDouble();
    }

    @Override
    public int nextInt(int bound) {
        return random.nextInt(bound);
    }
}
