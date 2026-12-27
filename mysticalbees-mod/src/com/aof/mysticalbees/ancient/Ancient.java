package com.aof.mysticalbees.ancient;

import com.aof.mysticalbees.MysticalBees;
import com.mojang.serialization.Codec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Phase 6 (owner, 23 Dec): Ancient Amber from brushing ruins, revived into the Ancient Bee on the Infusion Altar; its
 * comb gives Ancient Wax, which builds the ritual shrine (rework batch 3, owner 27 Dec); Field Notes from structure chests.
 */
public final class Ancient {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MysticalBees.MODID);

    public static final RegistryObject<Item> AMBER = MysticalBees.ITEMS.register("ancient_amber",
            () -> new MysticalBees.TipItem(new Item.Properties().rarity(Rarity.UNCOMMON), "tooltip.mysticalbees.ancient_amber"));
    public static final RegistryObject<Item> WAX = MysticalBees.ITEMS.register("ancient_wax",
            () -> new MysticalBees.TipItem(new Item.Properties().rarity(Rarity.UNCOMMON), "tooltip.mysticalbees.ancient_wax"));

    public static final RegistryObject<Item> NOTES = MysticalBees.ITEMS.register("field_notes",
            () -> new FieldNotes(new Item.Properties().stacksTo(16)));

    public static final RegistryObject<Codec<AmberLoot>> AMBER_LOOT = LOOT.register("ancient_amber", () -> AmberLoot.CODEC);
    public static final RegistryObject<Codec<NotesLoot>> NOTES_LOOT = LOOT.register("field_notes", () -> NotesLoot.CODEC);
    /** Rework batch 1: the Rich Soil and Herbalist's Charms' extra harvest (it lives here with the mod's other loot modifiers). */
    public static final RegistryObject<Codec<com.aof.mysticalbees.garden.CharmLoot>> CHARM_LOOT =
            LOOT.register("garden_charms", () -> com.aof.mysticalbees.garden.CharmLoot.CODEC);

    /** Amber replaces a brushing find about 1 time in 12. */
    public static final float AMBER_CHANCE = 0.08F;

    public static void register(IEventBus bus) {
        LOOT.register(bus);
    }

    private Ancient() {}
}
