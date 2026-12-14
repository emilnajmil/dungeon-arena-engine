package com.dungeonarena.examples.demo;

/**
 * Demonstrasi perbedaan eksekusi JVM dengan assertion aktif ({@code -ea})
 * dan nonaktif ({@code -da}).
 *
 * <p>[KONSEP] Bagian 4 – Assertion ({@code assert}, {@code -ea}, {@code -da}):
 * menjaga invarian internal program. Dengan {@code -ea}, pelanggaran invarian
 * langsung berhenti dengan {@link AssertionError}; dengan {@code -da}, pernyataan
 * {@code assert} dilewati sehingga bug lolos diam-diam.
 *
 * <p>Cara menjalankan:
 * <pre>
 * java -ea -cp target/classes com.dungeonarena.examples.demo.AssertionDemo
 * java -da -cp target/classes com.dungeonarena.examples.demo.AssertionDemo
 * </pre>
 */
public final class AssertionDemo {

    private AssertionDemo() {
    }

    /**
     * Mensimulasikan bug internal yang membuat HP menjadi negatif tanpa clamp,
     * lalu memeriksa invarian {@code hp >= 0} memakai {@code assert}.
     *
     * @return nilai HP yang rusak (hanya tercapai jika assertion nonaktif / {@code -da})
     */
    public static int simulateBrokenHpInvariant() {
        int currentHp = 10;
        int unguardedDamage = 25;

        // Simulasi bug internal: lupa membatasi (clamp) HP agar tidak kurang dari 0.
        currentHp -= unguardedDamage;

        assert currentHp >= 0 : "Invarian HP dilanggar: HP tidak boleh negatif (" + currentHp + ")";
        return currentHp;
    }

    public static void main(String[] args) {
        System.out.println("=== Demo Assertion (-ea vs -da) ===");
        System.out.println("Memanggil simulateBrokenHpInvariant() dengan HP awal 10 dan damage 25...");
        int resultHp = simulateBrokenHpInvariant();
        System.out.println("[PERINGATAN] Assertion nonaktif (-da): program lolos diam-diam dengan HP = " + resultHp);
    }
}
