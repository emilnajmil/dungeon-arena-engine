package com.dungeonarena.rule;

import com.dungeonarena.core.BattleContext;
import com.dungeonarena.exception.GameException;
import com.dungeonarena.skill.ActionResult;
import com.dungeonarena.skill.AttackAction;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Registri skill berbasis Reflection API yang membaca {@link SkillRule} satu kali saat startup
 * lalu menyimpannya di cache.
 * [KONSEP] Bagian 3 – Reflection API: memakai {@code Class.forName}, {@code isAssignableFrom},
 * {@code getAnnotation}, {@code Constructor.newInstance}, {@code Method.invoke}, serta
 * demonstrasi pembacaan {@code Field} private ({@code setAccessible}) dan risikonya.
 * [KONSEP] Bagian 3 – Kapan panggilan langsung lebih tepat: hasil refleksi di-cache di map ini;
 * selama pertempuran berlangsung, skill dipanggil langsung melalui interface {@link AttackAction}.
 * [KONSEP] Bagian 4 – Multi-catch dan exception chaining ke {@link GameException}.
 */
public class SkillRegistry {

    private final Map<String, SkillMetadata> byClassName = new LinkedHashMap<>();
    private final Map<String, SkillMetadata> byDisplayName = new LinkedHashMap<>();

    /**
     * Memuat dan mendaftarkan satu kelas skill berdasarkan nama kelas lengkap (FQCN).
     *
     * @param className nama kelas lengkap, misalnya {@code com.dungeonarena.skill.FireballSkill}
     * @return metadata skill yang berhasil didaftarkan
     * @throws GameException jika kelas tidak ditemukan atau gagal diinstansiasi lewat refleksi
     */
    public SkillMetadata register(String className) throws GameException {
        Objects.requireNonNull(className, "className");
        try {
            Class<?> loaded = Class.forName(className);
            return register(loaded);
        } catch (ClassNotFoundException ex) {
            throw new GameException("Kelas skill tidak ditemukan: " + className, ex);
        }
    }

    /**
     * Memuat dan mendaftarkan daftar kelas skill sekaligus (misalnya dari baris {@code SKILLS;} file level).
     *
     * @param classNames daftar nama kelas lengkap
     * @throws GameException jika salah satu kelas gagal dimuat atau diinstansiasi
     */
    public void registerAll(List<String> classNames) throws GameException {
        Objects.requireNonNull(classNames, "classNames");
        for (String name : classNames) {
            register(name.trim());
        }
    }

    /**
     * Memvalidasi anotasi {@link SkillRule}, menginstansiasi skill via {@link Constructor},
     * mengambil {@link Method} {@code execute(BattleContext)}, dan menyimpannya ke cache.
     *
     * @param skillClass objek {@link Class} dari skill konkret
     * @return metadata skill yang tersimpan di cache
     * @throws IllegalArgumentException jika kelas bukan implementasi {@link AttackAction}
     * @throws IllegalStateException    jika kelas tidak memiliki anotasi {@link SkillRule}
     * @throws GameException            jika konstruktor/method tidak tersedia atau gagal dipanggil
     */
    public SkillMetadata register(Class<?> skillClass) throws GameException {
        Objects.requireNonNull(skillClass, "skillClass");
        if (!AttackAction.class.isAssignableFrom(skillClass)) {
            throw new IllegalArgumentException(
                    "Kelas " + skillClass.getName() + " tidak mengimplementasikan AttackAction");
        }

        SkillRule rule = skillClass.getAnnotation(SkillRule.class);
        if (rule == null) {
            throw new IllegalStateException(
                    "Skill " + skillClass.getSimpleName() + " tidak memiliki anotasi @SkillRule");
        }

        try {
            Constructor<?> ctor = skillClass.getDeclaredConstructor();
            AttackAction instance = (AttackAction) ctor.newInstance();
            Method executeMethod = skillClass.getMethod("execute", BattleContext.class);

            SkillMetadata metadata = new SkillMetadata(
                    skillClass.getName(),
                    rule.displayName(),
                    rule.manaCost(),
                    rule.cooldownTurns(),
                    rule.damageType(),
                    rule.resource(),
                    instance,
                    executeMethod
            );
            byClassName.put(metadata.className(), metadata);
            byDisplayName.put(metadata.displayName(), metadata);
            return metadata;
        } catch (NoSuchMethodException | InstantiationException
                 | IllegalAccessException | InvocationTargetException ex) {
            throw new GameException(
                    "Gagal mendaftarkan skill '" + skillClass.getName() + "': " + ex.getMessage(), ex);
        }
    }

    /**
     * Mendemonstrasikan pemanggilan {@code execute(BattleContext)} secara dinamis via {@link Method#invoke}.
     * Pada loop pertempuran nyata, gunakan {@link SkillMetadata#instance()} secara langsung tanpa refleksi.
     *
     * @param displayName nama tampilan skill di cache
     * @param context     konteks pertempuran
     * @return hasil eksekusi aksi
     * @throws GameException jika skill tidak terdaftar atau pemanggilan refleksi gagal
     */
    public ActionResult invokeDynamically(String displayName, BattleContext context) throws GameException {
        Objects.requireNonNull(displayName, "displayName");
        Objects.requireNonNull(context, "context");

        SkillMetadata metadata = byDisplayName.get(displayName);
        if (metadata == null) {
            throw new GameException("Skill tidak terdaftar di SkillRegistry: " + displayName);
        }
        try {
            return (ActionResult) metadata.executeMethod().invoke(metadata.instance(), context);
        } catch (IllegalAccessException | InvocationTargetException ex) {
            throw new GameException(
                    "Gagal memanggil execute() secara refleksi untuk " + displayName, ex);
        }
    }

    /**
     * Demo pembacaan field {@code private} {@code basePower} menggunakan {@code setAccessible(true)}.
     * Hanya untuk demonstrasi risiko eksposur detail internal pada esai Bagian 3:
     * kode ini rapuh bila nama field internal berubah dan menembus enkapsulasi.
     *
     * @param skill objek skill yang akan diinspeksi
     * @return nilai field private {@code basePower}
     * @throws GameException jika field tidak ada atau akses ditolak
     */
    public int inspectPrivateBasePower(AttackAction skill) throws GameException {
        Objects.requireNonNull(skill, "skill");
        try {
            Field field = skill.getClass().getDeclaredField("basePower");
            field.setAccessible(true);
            return field.getInt(skill);
        } catch (NoSuchFieldException | IllegalAccessException ex) {
            throw new GameException(
                    "Gagal membaca field private 'basePower' pada " + skill.getClass().getSimpleName(), ex);
        }
    }

    /**
     * Demo percobaan membaca field {@code private} {@code basePower} <b>tanpa</b> {@code setAccessible(true)}.
     * Sengaja dibiarkan melempar {@link IllegalAccessException} untuk memperlihatkan pembatasan
     * access modifier oleh JVM pada Reflection API.
     *
     * @param skill objek skill yang diinspeksi
     * @return nilai field (tidak akan tercapai jika field bertipe private)
     * @throws NoSuchFieldException   jika field {@code basePower} tidak ditemukan
     * @throws IllegalAccessException karena field bersifat {@code private}
     */
    public int readPrivateBasePowerWithoutOverride(AttackAction skill)
            throws NoSuchFieldException, IllegalAccessException {
        Objects.requireNonNull(skill, "skill");
        Field field = skill.getClass().getDeclaredField("basePower");
        return field.getInt(skill);
    }

    /** @return metadata berdasarkan nama kelas lengkap (FQCN) */
    public Optional<SkillMetadata> findByClassName(String className) {
        return Optional.ofNullable(byClassName.get(className));
    }

    /** @return metadata berdasarkan nama tampilan ({@link SkillRule#displayName()}) */
    public Optional<SkillMetadata> findByDisplayName(String displayName) {
        return Optional.ofNullable(byDisplayName.get(displayName));
    }

    /** @return seluruh metadata yang tersimpan di cache */
    public Collection<SkillMetadata> getAllMetadata() {
        return Collections.unmodifiableCollection(byClassName.values());
    }

    /** @return seluruh instance {@link AttackAction} dari cache untuk dipakai langsung tanpa refleksi */
    public List<AttackAction> getAllSkills() {
        return byClassName.values().stream()
                .map(SkillMetadata::instance)
                .toList();
    }

    /** @return jumlah skill terdaftar di cache */
    public int size() {
        return byClassName.size();
    }
}
