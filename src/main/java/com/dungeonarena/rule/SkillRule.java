package com.dungeonarena.rule;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Anotasi aturan skill yang dibaca saat runtime untuk menggantikan magic number dan magic string.
 * [KONSEP] Bagian 3 – Custom annotation dengan {@code @Retention(RetentionPolicy.RUNTIME)}
 * dan {@code @Target(ElementType.TYPE)} yang ditempel pada kelas skill konkret.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface SkillRule {

    /** Nama tampilan skill yang muncul di menu dan log pertempuran. */
    String displayName();

    /** Biaya sumber daya (mana atau fuel) untuk mengeksekusi skill. */
    int manaCost();

    /** Lama jeda ronde sebelum skill bisa dipakai kembali; 0 berarti tanpa cooldown. */
    int cooldownTurns() default 0;

    /** Jenis elemen damage yang dihasilkan skill. */
    DamageType damageType() default DamageType.PHYSICAL;

    /** Jenis sumber daya yang dikonsumsi (mana untuk Hero, fuel untuk SiegeMech). */
    ResourceType resource() default ResourceType.MANA;
}
