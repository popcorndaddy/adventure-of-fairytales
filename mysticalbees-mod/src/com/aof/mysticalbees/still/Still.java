package com.aof.mysticalbees.still;

import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.species.MBEntities;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Phase 7a: the Nectar Still, its tonics and the effects only tonics give (rework batch 7: every tonic's extra). */
public final class Still {
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, MysticalBees.MODID);

    public static final RegistryObject<Block> STILL = MysticalBees.BLOCKS.register("nectar_still", NectarStillBlock::new);
    public static final RegistryObject<Item> STILL_ITEM = MysticalBees.ITEMS.register("nectar_still", () -> new BlockItem(STILL.get(), new Item.Properties()));
    public static final RegistryObject<BlockEntityType<NectarStillBlockEntity>> STILL_BE = MysticalBees.BLOCK_ENTITIES.register("nectar_still",
            () -> BlockEntityType.Builder.of(NectarStillBlockEntity::new, STILL.get()).build(null));
    public static final RegistryObject<Item> TONIC = MysticalBees.ITEMS.register("tonic", () -> new TonicItem(false));
    public static final RegistryObject<Item> SPLASH_TONIC = MysticalBees.ITEMS.register("splash_tonic", () -> new TonicItem(true));
    public static final RegistryObject<EntityType<ThrownTonic>> THROWN_TONIC = MBEntities.ENTITIES.register("splash_tonic",
            () -> EntityType.Builder.<ThrownTonic>of(ThrownTonic::new, MobCategory.MISC).sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10).build("splash_tonic"));
    public static final RegistryObject<MobEffect> FROST_WARD = EFFECTS.register("frost_ward", TonicEffects.FrostWard::new);
    // rework batch 7: each tonic's extra (owner, 27 Dec: tonics are "a potion with extra buffs")
    public static final RegistryObject<MobEffect> GALE = EFFECTS.register("gale", () -> new TonicEffects.Plain(0x5FCBFF));
    public static final RegistryObject<MobEffect> KINDLING = EFFECTS.register("kindling", () -> new TonicEffects.Plain(0xE8642C));
    public static final RegistryObject<MobEffect> SHARED_BLOOM = EFFECTS.register("shared_bloom", () -> new TonicEffects.Plain(0x5DA132));
    public static final RegistryObject<MobEffect> ECHO_SENSE = EFFECTS.register("echo_sense", () -> new TonicEffects.Plain(0x2A6F78));
    public static final RegistryObject<MobEffect> STEADFAST = EFFECTS.register("steadfast", TonicEffects.Steadfast::new);
    public static final RegistryObject<MobEffect> HAUNTING = EFFECTS.register("haunting", () -> new TonicEffects.Plain(0xA77BFF));
    /** Lucid (Echo Pollen Porridge): Darkness can't take hold of you. */
    public static final RegistryObject<MobEffect> LUCID = EFFECTS.register("lucid", () -> new TonicEffects.Plain(0x2AA7AD));
    /** One Dragonward per dragon: its breath can't hurt you. */
    public static final java.util.Map<String, RegistryObject<MobEffect>> DRAGONWARDS = new java.util.LinkedHashMap<>();
    static {
        for (TonicRules.Tonic t : TonicRules.Tonic.values())
            if (t.dragon() != null) DRAGONWARDS.put(t.dragon(), EFFECTS.register(t.dragon() + "_dragonward", () -> new TonicEffects.Plain(t.colour)));
    }

    /** Lists the entries in the shared registers (call before they go on the bus) and puts the effects on it. */
    public static void register(IEventBus bus) {
        Foods.init();
        EFFECTS.register(bus);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(TonicExtras.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(TonicMarks.class);
    }

    private Still() {}
}
