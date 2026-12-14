package com.dungeonarena.rule;

import com.dungeonarena.combat.DamageCalculator;
import com.dungeonarena.combat.RandomGenerator;
import com.dungeonarena.core.BattleContext;
import com.dungeonarena.entity.Goblin;
import com.dungeonarena.entity.Hero;
import com.dungeonarena.entity.HeroClass;
import com.dungeonarena.exception.GameException;
import com.dungeonarena.skill.ActionResult;
import com.dungeonarena.skill.AttackAction;
import com.dungeonarena.skill.FireballSkill;
import com.dungeonarena.skill.TargetScope;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

/**
 * Pengujian unit untuk {@link SkillRegistry} dan pembacaan anotasi {@link SkillRule} berbasis refleksi.
 * Mencakup T23–T26 dari rencana pengujian serta demonstrasi {@code Method.invoke} dan akses {@code Field} private.
 */
@ExtendWith(MockitoExtension.class)
class SkillRegistryTest {

    @Mock
    private RandomGenerator rng;

    @Test
    @DisplayName("T23: Registrasi FireballSkill membaca metadata @SkillRule dan menyimpannya ke cache")
    void register_whenFireballSkill_readsMetadataAndCachesInstance() throws GameException {
        // Arrange
        SkillRegistry registry = new SkillRegistry();

        // Act
        SkillMetadata metadata = registry.register(FireballSkill.class.getName());

        // Assert
        assertEquals("Fireball", metadata.displayName());
        assertEquals(15, metadata.manaCost());
        assertEquals(2, metadata.cooldownTurns());
        assertEquals(DamageType.FIRE, metadata.damageType());
        assertEquals(ResourceType.MANA, metadata.resource());
        assertInstanceOf(FireballSkill.class, metadata.instance());
        assertNotNull(metadata.executeMethod());
        assertTrue(registry.findByDisplayName("Fireball").isPresent());
        assertTrue(registry.findByClassName(FireballSkill.class.getName()).isPresent());
    }

    @Test
    @DisplayName("T24: Kelas skill tanpa @SkillRule ditolak dengan IllegalStateException berpesan jelas")
    void register_whenSkillMissingAnnotation_throwsIllegalStateException() {
        // Arrange
        SkillRegistry registry = new SkillRegistry();

        // Act
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> registry.register(UnannotatedDummySkill.class)
        );

        // Assert
        assertTrue(ex.getMessage().contains("UnannotatedDummySkill"));
        assertTrue(ex.getMessage().contains("@SkillRule"));
    }

    @Test
    @DisplayName("T25: Nama kelas tidak ditemukan melempar GameException dengan cause ClassNotFoundException")
    void register_whenClassNameDoesNotExist_throwsGameExceptionWithClassNotFoundCause() {
        // Arrange
        SkillRegistry registry = new SkillRegistry();
        String missingClass = "com.dungeonarena.skill.NonExistentSkill";

        // Act
        GameException ex = assertThrows(
                GameException.class,
                () -> registry.register(missingClass)
        );

        // Assert
        assertInstanceOf(ClassNotFoundException.class, ex.getCause());
        assertTrue(ex.getMessage().contains(missingClass));
    }

    @Test
    @DisplayName("T26: Semua skill aktif pada daftar konfigurasi memiliki @SkillRule dan berhasil dimuat")
    void registerAll_whenAllConfiguredSkillsHaveSkillRule_registersAllSuccessfully() throws GameException {
        // Arrange
        SkillRegistry registry = new SkillRegistry();
        List<String> configuredSkills = List.of(
                "com.dungeonarena.skill.SlashSkill",
                "com.dungeonarena.skill.FireballSkill",
                "com.dungeonarena.skill.FrostBoltSkill",
                "com.dungeonarena.skill.CannonBarrageSkill"
        );

        // Act
        registry.registerAll(configuredSkills);

        // Assert
        assertEquals(4, registry.size());
        assertEquals(4, registry.getAllSkills().size());
        for (SkillMetadata metadata : registry.getAllMetadata()) {
            assertNotNull(metadata.instance().getClass().getAnnotation(SkillRule.class));
        }
    }

    @Test
    @DisplayName("invokeDynamically mengeksekusi execute(BattleContext) lewat Method.invoke")
    void invokeDynamically_whenSkillRegistered_executesViaReflection() throws GameException {
        // Arrange
        when(rng.nextDouble()).thenReturn(0.90);
        SkillRegistry registry = new SkillRegistry();
        registry.register(FireballSkill.class);
        Hero aria = new Hero("Aria", HeroClass.MAGE, 70, 10, 5, 10, 60);
        Goblin goblin = new Goblin(40);
        BattleContext context = new BattleContext(aria, goblin, new DamageCalculator(rng));

        // Act
        ActionResult result = registry.invokeDynamically("Fireball", context);

        // Assert
        assertEquals("Aria", result.actorName());
        assertEquals("Fireball", result.skillName());
        assertTrue(result.totalHpReduced() > 0);
        assertEquals(40 - result.totalHpReduced(), goblin.getCurrentHp());
    }

    @Test
    @DisplayName("inspectPrivateBasePower membaca field private basePower dengan setAccessible(true)")
    void inspectPrivateBasePower_whenFireballSkill_returnsPrivateFieldValue() throws GameException {
        // Arrange
        SkillRegistry registry = new SkillRegistry();
        AttackAction fireball = new FireballSkill();

        // Act
        int basePower = registry.inspectPrivateBasePower(fireball);

        // Assert
        assertEquals(20, basePower);
    }

    @Test
    @DisplayName("Membaca field private tanpa setAccessible(true) memicu IllegalAccessException")
    void readPrivateBasePowerWithoutOverride_whenFieldIsPrivate_throwsIllegalAccessException() {
        // Arrange
        SkillRegistry registry = new SkillRegistry();
        AttackAction fireball = new FireballSkill();

        // Act & Assert
        assertThrows(
                IllegalAccessException.class,
                () -> registry.readPrivateBasePowerWithoutOverride(fireball)
        );
    }

    @Test
    @DisplayName("Kelas yang bukan implementasi AttackAction ditolak dengan IllegalArgumentException")
    void register_whenClassIsNotAttackAction_throwsIllegalArgumentException() {
        // Arrange
        SkillRegistry registry = new SkillRegistry();

        // Act & Assert
        assertThrows(
                IllegalArgumentException.class,
                () -> registry.register(String.class)
        );
    }

    /** Kelas dummy tanpa anotasi @SkillRule khusus untuk pengujian T24. */
    public static class UnannotatedDummySkill implements AttackAction {
        @Override
        public String getName() {
            return "Dummy";
        }

        @Override
        public DamageType getDamageType() {
            return DamageType.PHYSICAL;
        }

        @Override
        public int getBasePower() {
            return 1;
        }

        @Override
        public TargetScope getTargetScope() {
            return TargetScope.SINGLE;
        }

        @Override
        public ActionResult execute(BattleContext context) {
            return new ActionResult("Dummy", "Dummy", List.of(), 0, "Dummy");
        }
    }
}
