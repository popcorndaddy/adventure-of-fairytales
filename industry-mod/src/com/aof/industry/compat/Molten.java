package com.aof.industry.compat;

import com.aof.industry.Industry;
import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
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
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.function.Consumer;

/**
 * Molten Moonsilver and Molten Emberbrass for Tinkers' Construct's smeltery (owner, 20 Dec: no dead ends; our metals
 * become Tinkers materials). Registered only when Tinkers is installed, so a pack without it gets no buckets it can't use.
 */
public final class Molten {
    private Molten() {}
    public static final DeferredRegister<FluidType> TYPES = DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, Industry.MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(ForgeRegistries.FLUIDS, Industry.MODID);

    /** One molten metal: its type, still and flowing fluid, block and bucket. */
    public static final class Metal {
        public final String name;
        public RegistryObject<FluidType> type;
        public RegistryObject<FlowingFluid> still, flowing;
        public RegistryObject<LiquidBlock> block;
        public RegistryObject<Item> bucket;
        Metal(String name) { this.name = name; }
    }
    public static final Metal MOONSILVER = new Metal("moonsilver"), EMBERBRASS = new Metal("emberbrass"), STEEL = new Metal("steel"), RUNESTEEL = new Metal("runesteel");
    public static final Metal[] ALL = {MOONSILVER, EMBERBRASS, STEEL, RUNESTEEL};

    public static boolean active() { return ModList.get().isLoaded("tconstruct"); }

    public static void register(IEventBus bus) {
        if (!active()) return;
        for (Metal m : ALL) add(m, m == MOONSILVER ? 1000 : m == EMBERBRASS ? 1100 : 1250);
        TYPES.register(bus); FLUIDS.register(bus);
    }

    private static void add(Metal m, int temperature) {
        String id = "molten_" + m.name;
        ResourceLocation still = new ResourceLocation(Industry.MODID, "fluid/molten/" + m.name + "/still"),
                flow = new ResourceLocation(Industry.MODID, "fluid/molten/" + m.name + "/flowing"),
                camera = new ResourceLocation(Industry.MODID, "textures/fluid/molten/" + m.name + "/camera.png");
        m.type = TYPES.register(id, () -> new FluidType(FluidType.Properties.create().descriptionId("fluid." + Industry.MODID + "." + id)
                .density(2000).viscosity(10000).temperature(temperature).lightLevel(12).motionScale(0.0023333333D)
                .canSwim(false).canDrown(false).canExtinguish(false).supportsBoating(false)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA).sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)) {
            @Override public void initializeClient(Consumer<IClientFluidTypeExtensions> c) {
                c.accept(new IClientFluidTypeExtensions() {
                    @Override public ResourceLocation getStillTexture() { return still; }
                    @Override public ResourceLocation getFlowingTexture() { return flow; }
                    @Override public ResourceLocation getRenderOverlayTexture(net.minecraft.client.Minecraft mc) { return camera; }
                });
            }
        });
        ForgeFlowingFluid.Properties[] props = new ForgeFlowingFluid.Properties[1];
        m.still = FLUIDS.register(id, () -> new ForgeFlowingFluid.Source(props[0]));
        m.flowing = FLUIDS.register("flowing_" + id, () -> new ForgeFlowingFluid.Flowing(props[0]));
        m.block = Registry.BLOCKS.register(id, () -> new Hot(m.still, BlockBehaviour.Properties.of().mapColor(MapColor.FIRE).replaceable()
                .noCollission().strength(100f).noLootTable().liquid().pushReaction(PushReaction.DESTROY).lightLevel(s -> 12)));
        m.bucket = Registry.ITEMS.register(id + "_bucket", () -> new BucketItem(m.still, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
        props[0] = new ForgeFlowingFluid.Properties(m.type, m.still, m.flowing).bucket(m.bucket).block(m.block)
                .slopeFindDistance(2).levelDecreasePerBlock(2).tickRate(30);
    }

    /** Molten metal burns what wades into it, like Tinkers' own. */
    static final class Hot extends LiquidBlock {
        Hot(java.util.function.Supplier<? extends FlowingFluid> f, BlockBehaviour.Properties p) { super(f, p); }
        @Override public void entityInside(BlockState state, Level level, BlockPos pos, Entity e) {
            if (!e.fireImmune()) { e.setSecondsOnFire(8); e.hurt(level.damageSources().lava(), 4f); }
        }
    }
}
