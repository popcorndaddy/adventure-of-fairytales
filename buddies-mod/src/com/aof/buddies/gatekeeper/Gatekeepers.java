package com.aof.buddies.gatekeeper;

import com.aof.buddies.BuddiesMod;
import com.aof.buddies.gatekeeper.entity.GatekeeperEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;
import net.minecraftforge.registries.RegistryObject;

/**
 * The Ancient Gatekeeper, by popcorndaddy: the four-armed rune guardian who seals the End portal.
 * He used to be his own mod (aof_gatekeeper, "AOF: The Gatekeeper"); he now lives in Buddies and Bosses.
 * Worlds that met him under the old name keep him: his old ids are remapped to the new ones.
 */
public final class Gatekeepers {
    public static final String MODID = BuddiesMod.MODID;
    public static final String OLD_MODID = "aof_gatekeeper";

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MODID);

    // The model is ~8.4 blocks tall in Blender; it is rendered at 0.72 scale, so the hitbox is ~6 blocks tall.
    public static final RegistryObject<EntityType<GatekeeperEntity>> GATEKEEPER = ENTITIES.register("gatekeeper",
            () -> EntityType.Builder.of(GatekeeperEntity::new, MobCategory.MONSTER)
                    .sized(3.2f, 6.0f).fireImmune().clientTrackingRange(16).updateInterval(2)
                    .build(new ResourceLocation(MODID, "gatekeeper").toString()));

    public static final RegistryObject<Item> GATEKEEPER_SPAWN_EGG = ITEMS.register("gatekeeper_spawn_egg",
            () -> new ForgeSpawnEggItem(GATEKEEPER, 0x140b1f, 0xb04cff, new Item.Properties()));

    public static final RegistryObject<SoundEvent> SND_AMBIENT = sound("gatekeeper.ambient");
    public static final RegistryObject<SoundEvent> SND_PULSE = sound("gatekeeper.pulse");
    public static final RegistryObject<SoundEvent> SND_SHRIEK = sound("gatekeeper.shriek");
    public static final RegistryObject<SoundEvent> SND_STEP = sound("gatekeeper.step");
    public static final RegistryObject<SoundEvent> SND_IMPACT = sound("gatekeeper.impact");
    public static final RegistryObject<SoundEvent> SND_WHOOSH = sound("gatekeeper.whoosh");
    public static final RegistryObject<SoundEvent> SND_DRAG = sound("gatekeeper.drag");
    public static final RegistryObject<SoundEvent> SND_EYES = sound("gatekeeper.eyes_open");
    public static final RegistryObject<SoundEvent> SND_PORTAL = sound("gatekeeper.portal_flicker");

    private static RegistryObject<SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, name)));
    }

    private Gatekeepers() {}

    public static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
        ITEMS.register(modBus);
        SOUNDS.register(modBus);
        modBus.addListener(Gatekeepers::attributes);
        modBus.addListener(Gatekeepers::creativeTabs);
        MinecraftForge.EVENT_BUS.addListener(Gatekeepers::remapOldIds);
    }

    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(GATEKEEPER.get(), GatekeeperEntity.createAttributes().build());
    }

    private static void creativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) event.accept(GATEKEEPER_SPAWN_EGG);
    }

    /** A world saved with the old mod: aof_gatekeeper:gatekeeper (and his egg) become aof_buddies:gatekeeper. */
    private static void remapOldIds(MissingMappingsEvent event) {
        for (MissingMappingsEvent.Mapping<EntityType<?>> m : event.getMappings(ForgeRegistries.Keys.ENTITY_TYPES, OLD_MODID)) {
            if (m.getKey().getPath().equals("gatekeeper")) m.remap(GATEKEEPER.get());
        }
        for (MissingMappingsEvent.Mapping<Item> m : event.getMappings(ForgeRegistries.Keys.ITEMS, OLD_MODID)) {
            if (m.getKey().getPath().equals("gatekeeper_spawn_egg")) m.remap(GATEKEEPER_SPAWN_EGG.get());
        }
        for (MissingMappingsEvent.Mapping<SoundEvent> m : event.getMappings(ForgeRegistries.Keys.SOUND_EVENTS, OLD_MODID)) {
            m.ignore();
        }
    }
}
