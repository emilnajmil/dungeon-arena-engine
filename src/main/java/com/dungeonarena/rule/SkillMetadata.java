package com.dungeonarena.rule;

import com.dungeonarena.skill.AttackAction;

import java.lang.reflect.Method;
import java.util.Objects;

/**
 * Metadata hasil pembacaan anotasi {@link SkillRule} dan refleksi kelas skill saat startup.
 * [KONSEP] Bagian 3 – Cache metadata refleksi: menyimpan hasil pembacaan {@code Class},
 * {@code Constructor}, {@code Method}, dan {@link SkillRule} sekali saat aplikasi dimulai
 * agar loop pertempuran tidak memanggil Reflection API di setiap ronde.
 *
 * @param className     nama kelas lengkap (FQCN)
 * @param displayName   nama tampilan skill dari {@link SkillRule#displayName()}
 * @param manaCost      biaya sumber daya (mana atau fuel)
 * @param cooldownTurns lama jeda ronde sebelum dapat dipakai lagi
 * @param damageType    jenis elemen damage
 * @param resource      jenis sumber daya (MANA/FUEL)
 * @param instance      objek skill hasil instansiasi lewat {@code Constructor.newInstance()}
 * @param executeMethod referensi {@code Method} untuk {@code execute(BattleContext)} (demo {@code invoke})
 */
public record SkillMetadata(
        String className,
        String displayName,
        int manaCost,
        int cooldownTurns,
        DamageType damageType,
        ResourceType resource,
        AttackAction instance,
        Method executeMethod
) {
    public SkillMetadata {
        Objects.requireNonNull(className, "className");
        Objects.requireNonNull(displayName, "displayName");
        Objects.requireNonNull(damageType, "damageType");
        Objects.requireNonNull(resource, "resource");
        Objects.requireNonNull(instance, "instance");
        Objects.requireNonNull(executeMethod, "executeMethod");
        if (manaCost < 0) {
            throw new IllegalArgumentException("manaCost tidak boleh negatif: " + manaCost);
        }
        if (cooldownTurns < 0) {
            throw new IllegalArgumentException("cooldownTurns tidak boleh negatif: " + cooldownTurns);
        }
    }
}
