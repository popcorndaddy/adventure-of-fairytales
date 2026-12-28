package com.aof.mysticalbees.species;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.Bee;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Our bee entity types, one per species file. Each is tagged minecraft:beehive_inhabitors, which is how Productive Bees
 * finds its own special bees. The species comes from the type's id, so every species shares the MysticalBee class.
 */
public final class MBEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MysticalBees.MODID);
    /** Every species registered here, in order. */
    public static final List<RegistryObject<EntityType<MysticalBee>>> ALL = new ArrayList<>();

    public static final RegistryObject<EntityType<MysticalBee>> MEADOW_BEE = bee("meadow_bee");

    /** The Raise Swarm spell's ghost bee (batch 3; Iron's Spells only casts it, but the type always exists). */
    public static final RegistryObject<EntityType<com.aof.mysticalbees.combos.GhostBee>> GHOST_BEE = ENTITIES.register("ghost_bee",
            () -> EntityType.Builder.<com.aof.mysticalbees.combos.GhostBee>of(com.aof.mysticalbees.combos.GhostBee::new, MobCategory.MISC)
                    .sized(0.5F, 0.45F).setTrackingRange(8).fireImmune().build(MysticalBees.MODID + ":ghost_bee"));

    /** The thrown Tempest Spear (phase 5): a trident's size and tracking. */
    public static final RegistryObject<EntityType<com.aof.mysticalbees.storm.ThrownTempestSpear>> TEMPEST_SPEAR = ENTITIES.register("tempest_spear",
            () -> EntityType.Builder.<com.aof.mysticalbees.storm.ThrownTempestSpear>of(com.aof.mysticalbees.storm.ThrownTempestSpear::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).build(MysticalBees.MODID + ":tempest_spear"));

    /** The Wailing Bow's soul wisp (phase 5): a tiny seeker, drawn as particles only. */
    public static final RegistryObject<EntityType<com.aof.mysticalbees.soul.SoulWisp>> SOUL_WISP = ENTITIES.register("soul_wisp",
            () -> EntityType.Builder.<com.aof.mysticalbees.soul.SoulWisp>of(com.aof.mysticalbees.soul.SoulWisp::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(2).fireImmune().build(MysticalBees.MODID + ":soul_wisp"));

    /** Rework batch 8's nature spells (Iron's Spells casts them, but the types always exist): the Honey Trap's pool,
     *  Pollen Burst's wave and Stinger Volley's stingers. */
    public static final RegistryObject<EntityType<com.aof.mysticalbees.spells.HoneyTrap>> HONEY_TRAP = ENTITIES.register("honey_trap",
            () -> EntityType.Builder.<com.aof.mysticalbees.spells.HoneyTrap>of(com.aof.mysticalbees.spells.HoneyTrap::new, MobCategory.MISC)
                    .sized(0.5F, 0.1F).clientTrackingRange(8).updateInterval(20).fireImmune().build(MysticalBees.MODID + ":honey_trap"));
    public static final RegistryObject<EntityType<com.aof.mysticalbees.spells.PollenWave>> POLLEN_WAVE = ENTITIES.register("pollen_wave",
            () -> EntityType.Builder.<com.aof.mysticalbees.spells.PollenWave>of(com.aof.mysticalbees.spells.PollenWave::new, MobCategory.MISC)
                    .sized(0.5F, 0.1F).clientTrackingRange(8).updateInterval(20).fireImmune().build(MysticalBees.MODID + ":pollen_wave"));
    public static final RegistryObject<EntityType<com.aof.mysticalbees.spells.Stinger>> STINGER = ENTITIES.register("stinger",
            () -> EntityType.Builder.<com.aof.mysticalbees.spells.Stinger>of(com.aof.mysticalbees.spells.Stinger::new, MobCategory.MISC)
                    .sized(0.3F, 0.3F).clientTrackingRange(4).updateInterval(20).build(MysticalBees.MODID + ":stinger"));

    /** Same size and tracking range as Productive Bees' hive bees. */
    public static RegistryObject<EntityType<MysticalBee>> bee(String path) {
        return bee(path, false);
    }

    /** fireImmune: Nether bees, which live by lava and fire and work soul fire as a flower, don't burn. */
    public static RegistryObject<EntityType<MysticalBee>> bee(String path, boolean fireImmune) {
        RegistryObject<EntityType<MysticalBee>> o = ENTITIES.register(path, () -> {
            EntityType.Builder<MysticalBee> b = EntityType.Builder.<MysticalBee>of(MysticalBee::new, MobCategory.CREATURE)
                    .sized(0.7F, 0.6F).setTrackingRange(8);
            if (fireImmune) b = b.fireImmune();
            return b.build(MysticalBees.MODID + ":" + path);
        });
        ALL.add(o);
        return o;
    }

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        bus.addListener(MBEntities::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent e) {
        for (RegistryObject<EntityType<MysticalBee>> o : ALL) e.put(o.get(), Bee.createAttributes().build());
        e.put(GHOST_BEE.get(), Bee.createAttributes().add(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 6).build());
    }

    private MBEntities() {}
}
