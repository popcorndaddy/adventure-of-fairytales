package com.aof.buddies.compat.iaf.dragon;

import com.aof.buddies.BuddiesMod;
import com.github.alexthe666.iceandfire.entity.DragonType;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Our dragon types on Ice and Fire's dragon. Only touched when Ice and Fire is installed (IafConfig.present()). */
public final class NewDragons {
    /** Its own type, so none of Ice and Fire's fire, ice or lightning checks apply to it (see docs/dragons/iaf-type-audit.md). */
    public static final DragonType DUNE = new DragonType("dune");

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, BuddiesMod.MODID);
    // the same size, tracking and update rate Ice and Fire gives its own dragons
    public static final RegistryObject<EntityType<EntityDuneDragon>> DUNE_DRAGON = ENTITIES.register("dune_dragon",
            () -> EntityType.Builder.<EntityDuneDragon>of(EntityDuneDragon::new, MobCategory.CREATURE).sized(.78f, 1.2f).setTrackingRange(256).updateInterval(10).build("dune_dragon"));

    public static void init(IEventBus mod) {
        ENTITIES.register(mod);
        mod.addListener((EntityAttributeCreationEvent e) -> e.put(DUNE_DRAGON.get(), EntityDragonBase.bakeAttributes().build()));
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(DragonTestCommand::register);
    }
    private NewDragons() {}
}
