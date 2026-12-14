package com.dungeonarena.skill;

import com.dungeonarena.combat.DamageResult;

import java.util.List;
import java.util.Objects;

/**
 * Ringkasan hasil eksekusi satu {@link AttackAction}.
 *
 * @param actorName       nama pelaku aksi
 * @param skillName       nama skill yang dijalankan
 * @param damageResults   daftar hasil kalkulasi damage per target yang dikenai
 * @param totalHpReduced  total HP target yang benar-benar berkurang
 * @param summary         ringkasan teks dalam bahasa Indonesia untuk tampilan/log
 */
public record ActionResult(
        String actorName,
        String skillName,
        List<DamageResult> damageResults,
        int totalHpReduced,
        String summary
) {
    public ActionResult {
        Objects.requireNonNull(actorName, "actorName");
        Objects.requireNonNull(skillName, "skillName");
        damageResults = List.copyOf(Objects.requireNonNull(damageResults, "damageResults"));
        if (totalHpReduced < 0) {
            throw new IllegalArgumentException("Total pengurangan HP tidak boleh negatif");
        }
        Objects.requireNonNull(summary, "summary");
    }
}
