package com.aof.industry.resonance;

import com.aof.industry.Industry;
import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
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
 * Raw Resonance, the glowing liquid an Extractor draws from a pocket (or shards melt into). It looks and moves like lava in our
 * colours (owner approved the recolour, 22 Dec), gives light, and only makes whatever wades in glow for a moment: it's not hot.
 */
public final class RawResonance {
    private RawResonance() {}
    public static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, Industry.MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, Industry.MODID);
    private static final ResourceLocation STILL = new ResourceLocation(Industry.MODID, "block/raw_resonance_still"),
            FLOW = new ResourceLocation(Industry.MODID, "block/raw_resonance_flow");

    public static final RegistryObject<FluidType> TYPE = TYPES.register("raw_resonance", () -> new FluidType(FluidType.Properties.create()
            .descriptionId("fluid.aof_industry.raw_resonance").density(1200).viscosity(3000).temperature(300).lightLevel(10)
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
    public static final RegistryObject<FlowingFluid> STILL_FLUID = FLUIDS.register("raw_resonance", () -> new ForgeFlowingFluid.Source(PROPS[0]));
    public static final RegistryObject<FlowingFluid> FLOWING_FLUID = FLUIDS.register("flowing_raw_resonance", () -> new ForgeFlowingFluid.Flowing(PROPS[0]));
    public static final RegistryObject<LiquidBlock> BLOCK = Registry.BLOCKS.register("raw_resonance", () -> new Glowing(STILL_FLUID,
            BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).replaceable().noCollission().strength(100f).noLootTable()
                    .liquid().pushReaction(PushReaction.DESTROY).lightLevel(s -> 10)));
    public static final RegistryObject<Item> BUCKET = Registry.ITEMS.register("raw_resonance_bucket",
            () -> new BucketItem(STILL_FLUID, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    static { PROPS[0] = new ForgeFlowingFluid.Properties(TYPE, STILL_FLUID, FLOWING_FLUID).bucket(BUCKET).block(BLOCK).slopeFindDistance(3).levelDecreasePerBlock(2).tickRate(15); }

    public static void register(IEventBus bus) { TYPES.register(bus); FLUIDS.register(bus); }

    /** Whatever wades in glows for a few seconds. */
    public static final class Glowing extends LiquidBlock {
        public Glowing(java.util.function.Supplier<? extends FlowingFluid> f, BlockBehaviour.Properties p) { super(f, p); }
        @Override public void entityInside(BlockState state, Level level, BlockPos pos, Entity e) {
            if (!level.isClientSide && e instanceof LivingEntity l && level.getGameTime() % 20 == 0)
                l.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, true, false));
        }
    }
}
