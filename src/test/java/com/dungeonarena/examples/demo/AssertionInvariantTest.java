package com.dungeonarena.examples.demo;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pengujian invarian assertion (T35): memastikan {@code assert} aktif pada
 * konfigurasi Maven Surefire ({@code -ea}) dan menangkap kerusakan invarian internal.
 */
class AssertionInvariantTest {

    @Test
    @DisplayName("T35: Pelanggaran invarian HP internal melempar AssertionError saat assertion aktif (-ea)")
    void simulateBrokenHpInvariant_whenAssertionsEnabled_throwsAssertionError() {
        // Arrange
        // Surefire mengaktifkan -ea secara bawaan sehingga pernyataan assert dievaluasi.

        // Act & Assert
        AssertionError error = assertThrows(
                AssertionError.class,
                AssertionDemo::simulateBrokenHpInvariant
        );
        assertTrue(error.getMessage().contains("HP tidak boleh negatif"));
    }
}
