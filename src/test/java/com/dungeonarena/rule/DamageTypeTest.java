package com.dungeonarena.rule;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DamageTypeTest {

    @ParameterizedTest(name = "{0} → magis={1}, label=\"{2}\"")
    @CsvSource({
            "PHYSICAL, false, Fisik",
            "FIRE, true, Api (magis)",
            "ICE, true, Es (magis)",
            "LIGHTNING, true, Petir (magis)",
            "POISON, false, Racun"
    })
    @DisplayName("Setiap DamageType membawa sifat magis dan label yang benar")
    void label_forEachType_matchesMagicalFlag(DamageType type, boolean magical, String expectedLabel) {
        // Arrange (data dari @CsvSource)

        // Act
        String label = type.label();

        // Assert
        assertEquals(magical, type.isMagical());
        assertEquals(expectedLabel, label);
    }

    @Test
    @DisplayName("DamageType memiliki tepat lima jenis sesuai desain")
    void values_always_containsFiveTypesInOrder() {
        // Arrange
        DamageType[] expected = {DamageType.PHYSICAL, DamageType.FIRE, DamageType.ICE,
                DamageType.LIGHTNING, DamageType.POISON};

        // Act
        DamageType[] actual = DamageType.values();

        // Assert
        assertEquals(expected.length, actual.length);
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], actual[i]);
        }
    }
}
