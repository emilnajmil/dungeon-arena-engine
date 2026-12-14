package com.dungeonarena.ui;

import java.io.PrintStream;
import java.util.InputMismatchException;
import java.util.Objects;
import java.util.Scanner;

/**
 * Pembaca masukan pemain dari konsol dengan validasi angka dan rentang pilihan.
 * [KONSEP] Bagian 4 – Penanganan {@link InputMismatchException} saat pemain memasukkan teks
 * non-angka pada menu pilihan.
 * [KONSEP] Bagian 5 – Dependency injection: {@link Scanner} dan {@link PrintStream} disuntik
 * lewat konstruktor agar kelas ini dapat diuji tanpa bergantung pada {@code System.in}.
 */
public class ConsoleInput {

    private final Scanner scanner;
    private final PrintStream out;

    /**
     * @param scanner sumber masukan (misalnya {@code new Scanner(System.in)} atau {@code new Scanner(String)})
     * @param out     aliran keluaran untuk prompt dan pesan kesalahan
     */
    public ConsoleInput(Scanner scanner, PrintStream out) {
        this.scanner = Objects.requireNonNull(scanner, "scanner");
        this.out = Objects.requireNonNull(out, "out");
    }

    /** Konstruktor ringkas yang mencetak prompt ke {@code System.out}. */
    public ConsoleInput(Scanner scanner) {
        this(scanner, System.out);
    }

    /**
     * Membaca pilihan bilangan bulat dalam rentang inklusif {@code [min, max]}.
     * Jika pemain memasukkan teks bukan angka, {@link InputMismatchException} ditangkap,
     * token rusak dibuang, dan pemain diminta mencoba lagi.
     *
     * @param min batas bawah pilihan (inklusif)
     * @param max batas atas pilihan (inklusif)
     * @return angka pilihan yang valid
     */
    public int readChoice(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("Rentang pilihan tidak valid: " + min + ".." + max);
        }
        while (true) {
            out.print("> ");
            try {
                int choice = scanner.nextInt();
                if (choice >= min && choice <= max) {
                    return choice;
                }
                out.printf("[!] Pilihan harus antara %d dan %d. Coba lagi.%n", min, max);
            } catch (InputMismatchException ex) {
                scanner.next();
                out.println("[!] Input harus berupa angka. Coba lagi.");
            }
        }
    }

    /**
     * Membaca satu kata perintah teks (misalnya {@code n}, {@code p}, {@code q} pada browser riwayat).
     *
     * @return token teks dalam huruf kecil tanpa spasi di tepi
     */
    public String readCommand() {
        out.print("> ");
        return scanner.next().trim().toLowerCase();
    }
}
