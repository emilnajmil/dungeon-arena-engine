package com.dungeonarena.exception;

/**
 * Dilempar ketika kode internal mencoba langkah yang mustahil, misalnya menyerang target yang sudah mati.
 * [KONSEP] Bagian 4 – Unchecked exception (turunan {@link RuntimeException}): menandai
 * <b>bug pemrograman</b>, bukan kesalahan pemain, sehingga tidak wajib dideklarasikan dengan {@code throws}.
 */
public class InvalidMoveException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message penjelasan langkah yang tidak valid
     */
    public InvalidMoveException(String message) {
        super(message);
    }
}
