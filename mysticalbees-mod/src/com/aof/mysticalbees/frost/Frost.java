package com.aof.mysticalbees.frost;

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

/** Phase 7c: the Frostforged set, Chill and Frost. */
public final class Frost {
    public static final RegistryObject<Item> INGOT = MysticalBees.ITEMS.register("frostforged_ingot",
            () -> new MysticalBees.TipItem(new Item.Properties().rarity(Rarity.EPIC), "tooltip.mysticalbees.frostforged_ingot"));
    public static final RegistryObject<Item> HELMET = MysticalBees.ITEMS.register("frostforged_helmet", FrostArmor.Helmet::new);
    public static final RegistryObject<Item> CHESTPLATE = MysticalBees.ITEMS.register("frostforged_chestplate", FrostArmor.Chestplate::new);
    public static final RegistryObject<Item> LEGGINGS = MysticalBees.ITEMS.register("frostforged_leggings", FrostArmor.Leggings::new);
    public static final RegistryObject<Item> BOOTS = MysticalBees.ITEMS.register("frostforged_boots", FrostArmor.Boots::new);
    public static final RegistryObject<Item> CHAKRAM = MysticalBees.ITEMS.register("frost_chakram", FrostChakram::new);
    public static final RegistryObject<Item> STAFF = MysticalBees.ITEMS.register("glacier_staff", GlacierStaff::new);
    public static final RegistryObject<Item> CROSSBOW = MysticalBees.ITEMS.register("rimeshot_crossbow", RimeshotCrossbow::new);
    public static final RegistryObject<Item> SHIELD = MysticalBees.ITEMS.register("glacier_ward", () -> new SetShield(SetRules.SetId.FROST, "tooltip.mysticalbees.glacier_ward"));

    public static final RegistryObject<EntityType<ThrownChakram>> THROWN_CHAKRAM = MBEntities.ENTITIES.register("frost_chakram",
            () -> EntityType.Builder.<ThrownChakram>of(ThrownChakram::new, MobCategory.MISC).sized(0.6f, 0.2f).clientTrackingRange(6).updateInterval(1)
                    .fireImmune().build(MysticalBees.MODID + ":frost_chakram"));
    public static final RegistryObject<EntityType<IceWall>> ICE_WALL = MBEntities.ENTITIES.register("ice_wall",
            () -> EntityType.Builder.<IceWall>of(IceWall::new, MobCategory.MISC).sized(1f, 2f).clientTrackingRange(8).updateInterval(20)
                    .fireImmune().build(MysticalBees.MODID + ":ice_wall"));

    /** Lists the entries in the shared registers (call before they go on the bus) and puts the set's events on the game bus. */
    public static void register(IEventBus bus) {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new FrostAbilities());
    }

    private Frost() {}
}
