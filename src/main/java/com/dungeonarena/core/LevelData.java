package com.dungeonarena.core;

import java.util.List;
import java.util.Objects;

/**
 * Hasil pemuatan konfigurasi level oleh {@link LevelLoader}.
 *
 * @param skillClassNames daftar nama kelas lengkap (FQCN) skill yang akan didaftarkan ke {@code SkillRegistry}
 * @param rooms           daftar ruangan dungeon sesuai urutan pada file level
 */
public record LevelData(
        List<String> skillClassNames,
        List<Room> rooms
) {
    public LevelData {
        skillClassNames = List.copyOf(Objects.requireNonNull(skillClassNames, "skillClassNames"));
        rooms = List.copyOf(Objects.requireNonNull(rooms, "rooms"));
    }
}
