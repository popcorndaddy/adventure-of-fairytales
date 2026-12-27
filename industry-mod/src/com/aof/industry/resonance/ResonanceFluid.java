package com.aof.industry.resonance;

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
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Consumer;

/**
 * Resonance, the attuned liquid the Resonance Attuner makes from Raw Resonance (owner, 26 Dec: the Resonance Cell is gone; Resonance
 * is kept in tanks like any liquid, shows in Jade the same way, and comes in a bucket). One mB is one Resonance. It flows like water,
 * gives light and, like Raw Resonance, only makes whatever wades in glow for a moment.
 */
public final class ResonanceFluid {
    private ResonanceFluid() {}
    private static final ResourceLocation STILL = new ResourceLocation(Industry.MODID, "block/resonance_still"),
            FLOW = new ResourceLocation(Industry.MODID, "block/resonance_flow");

    public static final RegistryObject<FluidType> TYPE = RawResonance.TYPES.register("resonance", () -> new FluidType(FluidType.Properties.create()
            .descriptionId("fluid.aof_industry.resonance").density(1000).viscosity(1000).temperature(300).lightLevel(12)
            .canSwim(true).canDrown(true).canExtinguish(true).supportsBoating(true)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)) {
        @Override public void initializeClient(Consumer<IClientFluidTypeExtensions> c) {
            c.accept(new IClientFluidTypeExtensions() {
                @Override public ResourceLocation getStillTexture() { return STILL; }
                @Override public ResourceLocation getFlowingTexture() { return FLOW; }
            });
        }
    });
    private static final ForgeFlowingFluid.Properties[] PROPS = new ForgeFlowingFluid.Properties[1];
    public static final RegistryObject<FlowingFluid> STILL_FLUID = RawResonance.FLUIDS.register("resonance", () -> new ForgeFlowingFluid.Source(PROPS[0]));
    public static final RegistryObject<FlowingFluid> FLOWING_FLUID = RawResonance.FLUIDS.register("flowing_resonance", () -> new ForgeFlowingFluid.Flowing(PROPS[0]));
    public static final RegistryObject<LiquidBlock> BLOCK = Registry.BLOCKS.register("resonance", () -> new RawResonance.Glowing(STILL_FLUID,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_LIGHT_BLUE).replaceable().noCollission().strength(100f).noLootTable()
                    .liquid().pushReaction(PushReaction.DESTROY).lightLevel(s -> 12)));
    public static final RegistryObject<Item> BUCKET = Registry.ITEMS.register("resonance_bucket",
            () -> new BucketItem(STILL_FLUID, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    static { PROPS[0] = new ForgeFlowingFluid.Properties(TYPE, STILL_FLUID, FLOWING_FLUID).bucket(BUCKET).block(BLOCK).slopeFindDistance(4).levelDecreasePerBlock(1).tickRate(5); }

    /** Loads this class so its entries join the registers above before they're registered. */
    public static void init() {}
}
