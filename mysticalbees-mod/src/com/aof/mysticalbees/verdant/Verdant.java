package com.aof.mysticalbees.verdant;

import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetShield;
import com.aof.mysticalbees.species.MBEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;

/** Phase 7d: the Verdantforged set, Bloom and Rooted. */
public final class Verdant {
    public static final RegistryObject<Item> INGOT = MysticalBees.ITEMS.register("verdantforged_ingot",
            () -> new MysticalBees.TipItem(new Item.Properties().rarity(Rarity.EPIC), "tooltip.mysticalbees.verdantforged_ingot"));
    public static final RegistryObject<Item> HELMET = MysticalBees.ITEMS.register("verdantforged_helmet", VerdantArmor.Helmet::new);
    public static final RegistryObject<Item> CHESTPLATE = MysticalBees.ITEMS.register("verdantforged_chestplate", VerdantArmor.Chestplate::new);
    public static final RegistryObject<Item> LEGGINGS = MysticalBees.ITEMS.register("verdantforged_leggings", VerdantArmor.Leggings::new);
    public static final RegistryObject<Item> BOOTS = MysticalBees.ITEMS.register("verdantforged_boots", VerdantArmor.Boots::new);
    public static final RegistryObject<Item> DAGGERS = MysticalBees.ITEMS.register("thornfang_daggers", ThornfangDaggers::new);
    public static final RegistryObject<Item> STAFF = MysticalBees.ITEMS.register("rootwood_staff", RootwoodStaff::new);
    public static final RegistryObject<Item> SICKLE = MysticalBees.ITEMS.register("verdant_sickle", VerdantSickle::new);
    public static final RegistryObject<Item> SHIELD = MysticalBees.ITEMS.register("bramble_ward", () -> new SetShield(SetRules.SetId.VERDANT, "tooltip.mysticalbees.bramble_ward"));

    public static final RegistryObject<EntityType<BloomGrove>> GROVE = MBEntities.ENTITIES.register("bloom_grove",
            () -> EntityType.Builder.<BloomGrove>of(BloomGrove::new, MobCategory.MISC).sized(0.5f, 0.1f).clientTrackingRange(8).updateInterval(20)
                    .build(MysticalBees.MODID + ":bloom_grove"));

    /** Lists the entries in the shared registers (call before they go on the bus) and puts the set's events on the game bus. */
    public static void register(IEventBus bus) {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new VerdantAbilities());
    }

    private Verdant() {}
}
