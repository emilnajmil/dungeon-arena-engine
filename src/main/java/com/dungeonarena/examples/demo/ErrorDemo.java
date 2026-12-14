package com.dungeonarena.examples.demo;

/**
 * Demonstrasi {@link Error} fatal pada JVM ({@link StackOverflowError}).
 *
 * <p>[KONSEP] Bagian 4 – Hierarki {@link Throwable}: membedakan {@link Error}
 * (masalah fatal lingkungan/JVM yang normalnya tidak boleh ditangani oleh logika bisnis)
 * dari checked exception dan unchecked exception.
 *
 * <p>Cara menjalankan:
 * <pre>
 * java -cp target/classes com.dungeonarena.examples.demo.ErrorDemo
 * </pre>
 */
public final class ErrorDemo {

    private ErrorDemo() {
    }

    /**
     * Rekursi tanpa kondisi berhenti untuk memicu {@link StackOverflowError}.
     *
     * @param depth kedalaman panggilan rekursif saat ini
     * @return tidak pernah kembali secara normal
     */
    private static int triggerInfiniteRecursion(int depth) {
        return triggerInfiniteRecursion(depth + 1);
    }

    public static void main(String[] args) {
        System.out.println("=== Demo Error JVM (StackOverflowError) ===");
        try {
            triggerInfiniteRecursion(1);
        } catch (StackOverflowError err) {
            // CATATAN PENTING: Error normalnya TIDAK boleh ditangkap di kode produksi
            // karena kondisi JVM sudah tidak sehat. Penangkapan di sini HANYA untuk
            // mencetak bukti demonstrasi secara rapi di terminal.
            System.out.println("Tertangkap (khusus demo): " + err.getClass().getName());
            System.out.println("Penjelasan: StackOverflowError adalah turunan java.lang.Error, "
                    + "bukan Exception; pada aplikasi nyata Error dibiarkan menghentikan proses.");
        }
    }
}
