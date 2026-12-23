package com.aof.industry.tank;

import com.aof.industry.Industry;
import com.aof.industry.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Consumer;

/**
 * Liquid experience (Ch 14): experience as a liquid, 20 mB a point, the measure Mekanism, EnderIO and Sophisticated Backpacks use,
 * and tagged forge:experience so their pumps and tanks take it. Green and glittering, it gives a little light.
 */
public final class LiquidExperience {
    private LiquidExperience() {}
    public static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, Industry.MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, Industry.MODID);
    private static final ResourceLocation STILL = new ResourceLocation(Industry.MODID, "block/liquid_experience_still"),
            FLOW = new ResourceLocation(Industry.MODID, "block/liquid_experience_flow");

    public static final RegistryObject<FluidType> TYPE = TYPES.register("liquid_experience", () -> new FluidType(FluidType.Properties.create()
            .descriptionId("fluid.aof_industry.liquid_experience").density(800).viscosity(1500).lightLevel(8)
            .canSwim(true).canDrown(true).canExtinguish(true)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)) {
        @Override public void initializeClient(Consumer<IClientFluidTypeExtensions> c) {
            c.accept(new IClientFluidTypeExtensions() {
                @Override public ResourceLocation getStillTexture() { return STILL; }
                @Override public ResourceLocation getFlowingTexture() { return FLOW; }
            });
        }
    });
    private static final ForgeFlowingFluid.Properties[] PROPS = new ForgeFlowingFluid.Properties[1];
    public static final RegistryObject<FlowingFluid> STILL_FLUID = FLUIDS.register("liquid_experience", () -> new ForgeFlowingFluid.Source(PROPS[0]));
    public static final RegistryObject<FlowingFluid> FLOWING_FLUID = FLUIDS.register("flowing_liquid_experience", () -> new ForgeFlowingFluid.Flowing(PROPS[0]));
    public static final RegistryObject<LiquidBlock> BLOCK = Registry.BLOCKS.register("liquid_experience", () -> new LiquidBlock(STILL_FLUID,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_GREEN).replaceable().noCollission().strength(100f).noLootTable()
                    .liquid().pushReaction(PushReaction.DESTROY).lightLevel(s -> 8)));
    public static final RegistryObject<Item> BUCKET = Registry.ITEMS.register("liquid_experience_bucket",
            () -> new BucketItem(STILL_FLUID, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    static { PROPS[0] = new ForgeFlowingFluid.Properties(TYPE, STILL_FLUID, FLOWING_FLUID).bucket(BUCKET).block(BLOCK).slopeFindDistance(3).levelDecreasePerBlock(1).tickRate(8); }

    public static void register(IEventBus bus) { TYPES.register(bus); FLUIDS.register(bus); }
}
