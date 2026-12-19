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

/** Our bee entity types. Each is tagged minecraft:beehive_inhabitors, which is how Productive Bees finds its own special bees. */
public final class MBEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MysticalBees.MODID);

    /** Same size and tracking range as Productive Bees' hive bees. */
    public static final RegistryObject<EntityType<MeadowBee>> MEADOW_BEE = ENTITIES.register("meadow_bee",
            () -> EntityType.Builder.<MeadowBee>of(MeadowBee::new, MobCategory.CREATURE).sized(0.7F, 0.6F).setTrackingRange(8)
                    .build(MysticalBees.MODID + ":meadow_bee"));

    public static void register(IEventBus bus) {
        ENTITIES.register(bus);
        bus.addListener(MBEntities::attributes);
    }

    private static void attributes(EntityAttributeCreationEvent e) {
        e.put(MEADOW_BEE.get(), Bee.createAttributes().build());
    }

    private MBEntities() {}
}
