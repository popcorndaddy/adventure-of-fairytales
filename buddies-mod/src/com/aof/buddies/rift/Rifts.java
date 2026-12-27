package com.aof.buddies.rift;

import com.aof.buddies.BuddiesMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.RegistryObject;

/** The Rift Blade and the rift it opens (owner, 26 Dec: a medium-damage sword that takes you, and your team, home). */
public final class Rifts {
    public static final RegistryObject<Item> RIFT_BLADE = BuddiesMod.ITEMS.register("rift_blade",
            () -> new RiftBladeItem(new Item.Properties().rarity(Rarity.RARE).fireResistant()));
    public static final RegistryObject<EntityType<RiftEntity>> RIFT = BuddiesMod.ENTITIES.register("rift",
            () -> EntityType.Builder.<RiftEntity>of(RiftEntity::new, MobCategory.MISC).sized(1f, 2.2f).clientTrackingRange(8).updateInterval(20)
                    .fireImmune().noSave().build(new ResourceLocation(BuddiesMod.MODID, "rift").toString()));
    private Rifts() {}
    /** Called from the mod constructor before the registers go on the bus, so these entries are in them. */
    public static void init() {}
}
