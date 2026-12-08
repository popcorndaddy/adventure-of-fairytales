package com.aof.buddies.cavedweller;

import com.aof.buddies.BuddiesMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;

/**
 * The Cave Dweller: a skinless, many-eyed crawler that lives deep in the caves. 70 HP. It only ever spawns
 * underground (no sky, dark, below y 40) and very rarely (a low spawn weight, then only 1 in 4 of those pass).
 * Model by popcorndaddy (Meshy), turned into blocks and animated in dev/cave_dweller.
 */
public final class CaveDwellers {
    private CaveDwellers() {}

    /** ~2 blocks tall, ~3.5 long on all fours. */
    public static final RegistryObject<EntityType<CaveDwellerEntity>> CAVE_DWELLER = BuddiesMod.ENTITIES.register("cave_dweller",
            () -> EntityType.Builder.of(CaveDwellerEntity::new, MobCategory.MONSTER)
                    .sized(1.5f, 1.9f).clientTrackingRange(10)
                    .build(new ResourceLocation(BuddiesMod.MODID, "cave_dweller").toString()));

    public static final RegistryObject<Item> CAVE_DWELLER_SPAWN_EGG = BuddiesMod.ITEMS.register("cave_dweller_spawn_egg",
            () -> new ForgeSpawnEggItem(CAVE_DWELLER, 0x5a0f14, 0xd8c8b8, new Item.Properties()));

    /**
     * Switched off for now (owner, 2026-12-08: "until we can fix him he doesn't need to be spawning"). While false the
     * Cave Dweller never spawns by itself: not naturally, not with new chunks, not from spawners or structures. Nothing
     * of him is removed: the entity, model, textures, sounds, spawn egg and /summon all still work for testing.
     * Set back to true once his model and textures are fixed.
     */
    public static final boolean SPAWNING = false;

    /** Called from the mod constructor, before the registers are attached, so the entries above exist in time. */
    public static void init(IEventBus modBus) {
        modBus.addListener(CaveDwellers::attributes);
        modBus.addListener(CaveDwellers::spawns);
    }

    private static void attributes(EntityAttributeCreationEvent e) {
        e.put(CAVE_DWELLER.get(), CaveDwellerEntity.createAttributes().build());
    }

    private static void spawns(SpawnPlacementRegisterEvent e) {
        e.register(CAVE_DWELLER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                (type, level, reason, pos, rand) -> SPAWNING && CaveDwellerEntity.canSpawn(type, level, reason, pos, rand),
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}
