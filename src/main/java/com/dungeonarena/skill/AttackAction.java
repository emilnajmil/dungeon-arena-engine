package com.dungeonarena.skill;

import com.dungeonarena.core.BattleContext;
import com.dungeonarena.rule.DamageType;
import com.dungeonarena.rule.ResourceType;

/**
 * Kontrak semua aksi serangan dan skill dalam game.
 * [KONSEP] Bagian 1 – Abstraksi & OCP: {@code BattleEngine} dan entitas hanya bergantung pada
 * interface ini, sehingga skill baru dapat ditambahkan tanpa mengubah loop pertempuran.
 */
public interface AttackAction {

    /** @return nama tampilan skill */
    String getName();

    /** @return jenis damage yang dihasilkan */
    DamageType getDamageType();

    /** @return kekuatan dasar skill sebelum ditambah attack power pelaku */
    int getBasePower();

    /** @return cakupan target (tunggal atau semua musuh) */
    TargetScope getTargetScope();

    /** @return biaya sumber daya (mana atau fuel); bawaan 0 */
    default int getResourceCost() {
        return 0;
    }

    /** @return jumlah ronde cooldown; bawaan 0 */
    default int getCooldownTurns() {
        return 0;
    }

    /** @return jenis sumber daya yang dipakai; bawaan MANA */
    default ResourceType getResourceType() {
        return ResourceType.MANA;
    }

    /**
     * Menjalankan aksi pada konteks pertempuran yang diberikan.
     *
     * @param context konteks pertempuran berisi pelaku, target, dan kalkulator damage
     * @return ringkasan hasil eksekusi aksi
     */
    ActionResult execute(BattleContext context);
}
