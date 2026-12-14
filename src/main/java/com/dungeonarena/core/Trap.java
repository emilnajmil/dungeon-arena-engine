package com.dungeonarena.core;

import com.dungeonarena.entity.Combatant;
import com.dungeonarena.rule.DamageType;

import java.util.Objects;

/**
 * Jebakan internal di dalam {@link Room}.
 * [KONSEP] Bagian 1 – Sisi "bagian" pada Composition {@code Room ◆── Trap}:
 * dibuat oleh {@link Room} dan ikut musnah ketika ruangan dihancurkan.
 */
public class Trap {

    private final int position;
    private final String name;
    private final int damage;
    private final DamageType damageType;
    private boolean triggered;

    Trap(int position, String name, int damage, DamageType damageType) {
        if (position < 0 || damage < 0) {
            throw new IllegalArgumentException("Posisi dan damage jebakan tidak boleh negatif");
        }
        this.position = position;
        this.name = Objects.requireNonNull(name, "name");
        this.damage = damage;
        this.damageType = Objects.requireNonNull(damageType, "damageType");
        this.triggered = false;
    }

    /**
     * Memicu jebakan terhadap seorang Combatant. Jebakan hanya aktif satu kali
     * dan memberikan damage murni sesuai konfigurasi.
     *
     * @param victim target yang menginjak jebakan
     * @return damage efektif yang diterima korban (0 jika sudah pernah terpicu)
     */
    public int trigger(Combatant victim) {
        Objects.requireNonNull(victim, "victim");
        if (triggered) {
            return 0;
        }
        triggered = true;
        return victim.takeDamage(damage, damageType);
    }

    public int getPosition() {
        return position;
    }

    public String getName() {
        return name;
    }

    public int getDamage() {
        return damage;
    }

    public DamageType getDamageType() {
        return damageType;
    }

    public boolean isTriggered() {
        return triggered;
    }

    @Override
    public String toString() {
        return name + " (posisi " + position + ", damage " + damage + " " + damageType.getDisplayName() + ")";
    }
}
