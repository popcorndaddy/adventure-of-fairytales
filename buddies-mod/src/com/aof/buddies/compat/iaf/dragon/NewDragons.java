package com.aof.buddies.compat.iaf.dragon;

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

    /** Registered under Ice and Fire's name (owner, 27 Dec: Jade and JEI should say Ice and Fire, like its own dragons).
     *  Forge logs one "alternative prefix" warning for this; that's expected. */
    static final String NS = "iceandfire";
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, NS);
    private static final DeferredRegister<net.minecraft.world.item.Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, NS);
    private static final DeferredRegister<net.minecraft.world.effect.MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, NS);
    /** The Dune dragon's breath: sand in the eyes, a sandy haze that shortens your view (owner, 27 Dec: Blindness was far
     *  too strong, about a quarter of it). The haze itself is drawn by NewDragonsClient. */
    public static final RegistryObject<net.minecraft.world.effect.MobEffect> SAND_BLIND = EFFECTS.register("sand_blind",
            () -> new net.minecraft.world.effect.MobEffect(net.minecraft.world.effect.MobEffectCategory.HARMFUL, 0xD8C08A) {});
    // the same size, tracking and update rate Ice and Fire gives its own dragons
    public static final RegistryObject<EntityType<EntityDuneDragon>> DUNE_DRAGON = ENTITIES.register("dune_dragon",
            () -> EntityType.Builder.<EntityDuneDragon>of(EntityDuneDragon::new, MobCategory.CREATURE).sized(.78f, 1.2f).setTrackingRange(256).updateInterval(10).build(NS + ":dune_dragon"));

    /** For testing and creative play, in Ice and Fire's Items tab (Ice and Fire's own dragons have no spawn eggs). */
    public static final RegistryObject<net.minecraft.world.item.Item> DUNE_DRAGON_EGG = ITEMS.register("spawn_egg_dune_dragon",
            () -> new net.minecraftforge.common.ForgeSpawnEggItem(DUNE_DRAGON, 0xD8C08A, 0x8E6A3A, new net.minecraft.world.item.Item.Properties()));

    public static void init(IEventBus mod) {
        ENTITIES.register(mod);
        ITEMS.register(mod);
        EFFECTS.register(mod);
        mod.addListener((net.minecraftforge.event.BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey().location().equals(new net.minecraft.resources.ResourceLocation(NS, "items"))) e.accept(DUNE_DRAGON_EGG);
        });
        mod.addListener((EntityAttributeCreationEvent e) -> e.put(DUNE_DRAGON.get(), EntityDragonBase.bakeAttributes().build()));
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(DragonTestCommand::register);
    }
    private NewDragons() {}
}
