package com.dungeonarena.exception;

/**
 * Dilempar ketika file level gagal dimuat atau diparsing.
 * [KONSEP] Bagian 4 – Exception chaining: selalu membungkus penyebab asli
 * ({@code IOException} atau {@code NumberFormatException}) sebagai <i>cause</i>.
 */
public class LevelLoadException extends GameException {

    private static final long serialVersionUID = 1L;

    /**
     * @param message pesan yang menjelaskan level mana yang gagal
     * @param cause   exception asli penyebab kegagalan
     */
    public LevelLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
