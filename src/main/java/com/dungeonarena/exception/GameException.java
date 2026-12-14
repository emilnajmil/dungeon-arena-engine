package com.dungeonarena.exception;

/**
 * Basis semua exception game yang <b>checked</b>.
 * [KONSEP] Bagian 4 – Checked exception: turunan {@link Exception} (bukan RuntimeException),
 * sehingga pemanggil wajib menangkapnya atau mendeklarasikan {@code throws}.
 * Dipakai untuk kondisi yang wajar terjadi saat bermain (mana kurang, inventory penuh, file level rusak).
 */
public class GameException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * @param message pesan yang ramah dibaca pemain
     */
    public GameException(String message) {
        super(message);
    }

    /**
     * @param message pesan yang ramah dibaca pemain
     * @param cause   exception asli yang dibungkus (exception chaining)
     */
    public GameException(String message, Throwable cause) {
        super(message, cause);
    }
}
