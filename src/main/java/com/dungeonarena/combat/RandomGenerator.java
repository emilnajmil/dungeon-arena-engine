package com.dungeonarena.combat;

/**
 * Sumber angka acak yang dipakai engine (misalnya untuk peluang critical hit).
 * [KONSEP] Bagian 5 – Interface untuk dependency injection: diinjeksi lewat konstruktor
 * sehingga di test dapat diganti dengan mock Mockito agar hasil deterministik.
 */
public interface RandomGenerator {

    /**
     * @return angka acak dalam rentang [0.0, 1.0)
     */
    double nextDouble();

    /**
     * @param bound batas atas eksklusif, harus &gt; 0
     * @return angka acak dalam rentang [0, bound)
     */
    int nextInt(int bound);
}
