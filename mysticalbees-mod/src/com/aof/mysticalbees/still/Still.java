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

/** Phase 7a: the Nectar Still, its tonics and the two effects only tonics give. */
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
    public static final RegistryObject<MobEffect> HUSH = EFFECTS.register("hush", TonicEffects.Hush::new);

    /** Lists the entries in the shared registers (call before they go on the bus) and puts the effects on it. */
    public static void register(IEventBus bus) {
        Foods.init();
        EFFECTS.register(bus);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(TonicEffects.class);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(TonicMarks.class);
    }

    private Still() {}
}
