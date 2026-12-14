package com.dungeonarena.item;

import com.dungeonarena.exception.InventoryFullException;
import com.dungeonarena.rule.DamageType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LootBagTest {

    @Test
    @DisplayName("T13: Menambah item melebihi kapasitas melempar InventoryFullException dan size tetap")
    void add_whenExceedingCapacity_throwsInventoryFullExceptionAndKeepsSize() throws InventoryFullException {
        // Arrange
        LootBag<Weapon> bag = new LootBag<>(2);
        Weapon sword = new Weapon("Iron Sword", Rarity.COMMON, 3.0, 40, 5, DamageType.PHYSICAL);
        Weapon dagger = new Weapon("Frost Dagger", Rarity.RARE, 1.2, 120, 6, DamageType.ICE);
        Weapon axe = new Weapon("Flame Axe", Rarity.EPIC, 4.5, 250, 12, DamageType.FIRE);
        bag.add(sword);
        bag.add(dagger);

        // Act
        InventoryFullException ex = assertThrows(InventoryFullException.class, () -> bag.add(axe));

        // Assert
        assertEquals(2, ex.getCapacity());
        assertEquals(2, bag.size());
        assertEquals(2, bag.getCapacity());
    }

    @Test
    @DisplayName("T14: totalValue menerima List<Weapon> lewat wildcard ? extends LootItem")
    void totalValue_whenGivenWeaponList_returnsSumOfValues() {
        // Arrange
        List<Weapon> weapons = List.of(
                new Weapon("Rusty Sword", Rarity.COMMON, 3.5, 10, 2, DamageType.PHYSICAL),
                new Weapon("Frost Dagger", Rarity.RARE, 1.2, 120, 6, DamageType.ICE)
        );

        // Act
        double total = LootBag.totalValue(weapons);

        // Assert
        assertEquals(130.0, total, 1e-6);
    }

    @Test
    @DisplayName("T15: transferAllTo memindahkan isi LootBag<Weapon> ke List<LootItem> dan mengosongkan bag")
    void transferAllTo_whenTargetIsLootItemList_movesAllItemsAndEmptiesBag() throws InventoryFullException {
        // Arrange
        LootBag<Weapon> weaponBag = new LootBag<>(3);
        Weapon sword = new Weapon("Iron Sword", Rarity.COMMON, 3.0, 40, 5, DamageType.PHYSICAL);
        Weapon dagger = new Weapon("Frost Dagger", Rarity.RARE, 1.2, 120, 6, DamageType.ICE);
        weaponBag.add(sword);
        weaponBag.add(dagger);
        List<LootItem> stash = new ArrayList<>();
        stash.add(new Potion("Minor Potion", Rarity.COMMON, 0.3, 15, 25));

        // Act
        weaponBag.transferAllTo(stash);

        // Assert
        assertTrue(weaponBag.isEmpty());
        assertEquals(0, weaponBag.size());
        assertEquals(3, stash.size());
        assertTrue(stash.contains(sword));
        assertTrue(stash.contains(dagger));
    }

    @Test
    @DisplayName("Atribut terderivasi /totalWeight dan remove memperbarui total berat secara dinamis")
    void getTotalWeight_afterAddAndRemove_reflectsActiveItems() throws InventoryFullException {
        // Arrange
        LootBag<LootItem> bag = new LootBag<>(5);
        Weapon dagger = new Weapon("Frost Dagger", Rarity.RARE, 1.2, 120, 6, DamageType.ICE);
        Potion potion = new Potion("Minor Potion", Rarity.COMMON, 0.3, 15, 25);
        bag.add(dagger);
        bag.add(potion);

        // Act
        double weightBeforeRemove = bag.getTotalWeight();
        boolean removed = bag.remove(dagger);
        double weightAfterRemove = bag.getTotalWeight();

        // Assert
        assertEquals(1.5, weightBeforeRemove, 1e-6);
        assertTrue(removed);
        assertEquals(0.3, weightAfterRemove, 1e-6);
        assertEquals(1, bag.size());
        assertEquals(5, bag.getCapacity());
    }

    @Test
    @DisplayName("Iterasi for-each pada LootBag menelusuri seluruh item sesuai urutan penambahan")
    void iterator_whenIteratedWithForEach_visitsAllItemsInOrder() throws InventoryFullException {
        // Arrange
        LootBag<Potion> potionBag = new LootBag<>(3);
        Potion minor = new Potion("Minor Potion", Rarity.COMMON, 0.3, 15, 25);
        Potion major = new Potion("Major Potion", Rarity.RARE, 0.5, 60, 75);
        potionBag.add(minor);
        potionBag.add(major);
        List<Potion> visited = new ArrayList<>();

        // Act
        for (Potion p : potionBag) {
            visited.add(p);
        }

        // Assert
        assertEquals(List.of(minor, major), visited);
        assertFalse(potionBag.isEmpty());
    }

    @Test
    @DisplayName("Type erasure: kelas runtime LootBag<Weapon> sama dengan LootBag<Potion>")
    void typeErasure_whenComparingRuntimeClasses_areIdentical() {
        // Arrange
        LootBag<Weapon> weaponBag = new LootBag<>(2);
        LootBag<Potion> potionBag = new LootBag<>(2);

        // Act
        Class<?> weaponBagClass = weaponBag.getClass();
        Class<?> potionBagClass = potionBag.getClass();

        // Assert
        assertSame(weaponBagClass, potionBagClass);
    }
}
