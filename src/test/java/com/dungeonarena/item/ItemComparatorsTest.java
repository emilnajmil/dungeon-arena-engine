package com.dungeonarena.item;

import com.dungeonarena.exception.InventoryFullException;
import com.dungeonarena.rule.DamageType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ItemComparatorsTest {

    @Test
    @DisplayName("T16: Urutan bawaan (Comparable) mengurutkan rarity menurun lalu power menurun")
    void sortedNatural_whenMixedRarityAndPower_ordersByRarityDescThenPowerDesc() throws InventoryFullException {
        // Arrange
        LootBag<LootItem> bag = new LootBag<>(5);
        Weapon rustySword = new Weapon("Rusty Sword", Rarity.COMMON, 3.5, 10, 2, DamageType.PHYSICAL);
        Potion minorPotion = new Potion("Minor Potion", Rarity.COMMON, 0.3, 15, 25);
        Weapon frostDagger = new Weapon("Frost Dagger", Rarity.RARE, 1.2, 120, 6, DamageType.ICE);
        Potion elixir = new Potion("Elixir", Rarity.RARE, 0.4, 150, 60);
        Weapon dragonBlade = new Weapon("Dragon Blade", Rarity.LEGENDARY, 4.0, 500, 18, DamageType.FIRE);

        bag.add(rustySword);
        bag.add(frostDagger);
        bag.add(minorPotion);
        bag.add(dragonBlade);
        bag.add(elixir);

        // Act
        List<LootItem> sorted = bag.sortedNatural();

        // Assert
        assertEquals(
                List.of(dragonBlade, elixir, frostDagger, minorPotion, rustySword),
                sorted
        );
    }

    @Test
    @DisplayName("T17: ItemComparators.chain(rarity, weight, name) mengurutkan 3 kriteria dengan varargs")
    void chain_whenItemsShareRarityAndWeight_ordersByRarityWeightThenName() throws InventoryFullException {
        // Arrange
        LootBag<LootItem> bag = new LootBag<>(5);
        Weapon heavyRare = new Weapon("Steel Halberd", Rarity.RARE, 4.2, 110, 9, DamageType.PHYSICAL);
        Weapon lightRareZ = new Weapon("Zephyr Dagger", Rarity.RARE, 1.2, 120, 6, DamageType.LIGHTNING);
        Weapon lightRareA = new Weapon("Arcane Dagger", Rarity.RARE, 1.2, 120, 6, DamageType.ICE);
        Potion epicPotion = new Potion("Phoenix Tonic", Rarity.EPIC, 0.6, 200, 80);
        Potion commonPotion = new Potion("Minor Potion", Rarity.COMMON, 0.3, 15, 25);

        bag.add(commonPotion);
        bag.add(heavyRare);
        bag.add(lightRareZ);
        bag.add(lightRareA);
        bag.add(epicPotion);

        // Act
        List<LootItem> sorted = bag.sorted(ItemComparators.chain(
                ItemComparators.BY_RARITY_DESC,
                ItemComparators.BY_WEIGHT_ASC,
                ItemComparators.BY_NAME
        ));

        // Assert
        assertEquals(
                List.of(epicPotion, lightRareA, lightRareZ, heavyRare, commonPotion),
                sorted
        );
    }
}
