package com.aof.industry.client;

import com.aof.industry.Registry;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Client-only wiring; never loaded on a dedicated server. */
public final class ClientSetup {
    private ClientSetup() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            MenuScreens.register(Registry.SORTING_CRATE_MENU.get(), CrateScreen::new);
            MenuScreens.register(Registry.POUCH_MENU.get(), PouchScreen::new);
            MenuScreens.register(Registry.ASSEMBLER_MENU.get(), AssemblerScreen::new);
        }));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerBlockEntityRenderer(Registry.MECHANICAL_PRESS_BE.get(), PressRenderer::new);
            e.registerBlockEntityRenderer(Registry.HEARTH_SMELTER_BE.get(), MachineRenderers.Smelter::new);
            e.registerBlockEntityRenderer(Registry.SORTING_CRATE_BE.get(), CrateGemRenderer::new);
            e.registerBlockEntityRenderer(Registry.ARTIFICERS_ANVIL_BE.get(), AnvilRenderer::new);
            e.registerBlockEntityRenderer(Registry.HAND_CRANK_BE.get(), HandCrankRenderer::new);
            e.registerBlockEntityRenderer(Registry.WATER_WHEEL_BE.get(), WaterWheelRenderer::new);
            e.registerBlockEntityRenderer(Registry.EMBER_ENGINE_BE.get(), EngineRenderer::new);
            e.registerBlockEntityRenderer(Registry.ITEM_PIPE_BE.get(), ItemPipeRenderer::new);
            e.registerBlockEntityRenderer(Registry.BELT_POST_BE.get(), BeltRenderer.Post::new);
            e.registerBlockEntityRenderer(Registry.CONVEYOR_BE.get(), ConveyorRenderer::new);
            e.registerBlockEntityRenderer(Registry.TRANSFER_ARM_BE.get(), TransferArmRenderer::new);
            e.registerBlockEntityRenderer(Registry.ASSEMBLER_BE.get(), AssemblerRenderer::new);
            e.registerBlockEntityRenderer(Registry.ALLOY_CRUCIBLE_BE.get(), CrucibleRenderer::new);
            e.registerBlockEntityRenderer(Registry.CRUSHER_BE.get(), OreRenderers.Crusher::new);
            e.registerBlockEntityRenderer(Registry.SIFTER_BE.get(), OreRenderers.Sifter::new);
            e.registerBlockEntityRenderer(Registry.SIFTING_TABLE_BE.get(), OreRenderers.Table::new);
        });
        modBus.addListener((ModelEvent.ModifyBakingResult e) -> {                        // the conveyor's mesh is worked out, not drawn in a file
            var id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(Registry.CONVEYOR.get());
            var slot = new net.minecraft.client.resources.model.ModelResourceLocation(id, "inventory"); var model = new ConveyorModel(e.getModels().get(slot));
            e.getModels().put(slot, model);
            for (var s : Registry.CONVEYOR.get().getStateDefinition().getPossibleStates()) e.getModels().put(net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(s), model);
        });
        modBus.addListener((ModelEvent.RegisterAdditional e) -> {
            for (var m : PressRenderer.MODELS) e.register(m);
            for (var m : EngineRenderer.MODELS) e.register(m);
            e.register(HandCrankRenderer.ARM);
            e.register(WaterWheelRenderer.WHEEL);
            e.register(BeltRenderer.PULLEY);
            for (var m : new net.minecraft.resources.ResourceLocation[]{CrucibleRenderer.POT, CrucibleRenderer.MELT, CrucibleRenderer.FLOW, CrucibleRenderer.STREAM, CrucibleRenderer.CAST}) e.register(m);
            for (var m : new net.minecraft.resources.ResourceLocation[]{BeltRenderer.BRACKET, BeltRenderer.FORK_BAR, BeltRenderer.FORK_ARM, BeltRenderer.FORK_ARM_TALL}) e.register(m);
            for (var m : OreRenderers.MODELS) e.register(m);
            e.register(MachineRenderers.SMELTER_GEAR);
            e.register(FilterRenderer.GATE); e.register(FilterRenderer.GRATE);
            for (var m : TransferArmRenderer.MODELS) e.register(m);
            for (String c : new String[]{"sorting_crate", "iron_sorting_crate", "emberbrass_sorting_crate", "moonsilver_sorting_crate"})
            {
                e.register(CrateGemRenderer.lidModel(new net.minecraft.resources.ResourceLocation("aof_industry", c)));
                e.register(CrateGemRenderer.latchModel(new net.minecraft.resources.ResourceLocation("aof_industry", c)));
            }
        });
        modBus.addListener((net.minecraftforge.client.event.RegisterColorHandlersEvent.Item e) -> e.register((stack, layer) -> {
            if (layer == 0) return -1;
            var d = com.aof.industry.crate.TuningForkItem.prong(stack, layer == 1 ? "ProngA" : "ProngB");
            if (d == null) return -1;
            float[] c = d.getTextureDiffuseColors();
            return 0xFF000000 | (int) (c[0] * 255) << 16 | (int) (c[1] * 255) << 8 | (int) (c[2] * 255);
        }, Registry.TUNING_FORK.get()));
        modBus.addListener((net.minecraftforge.client.event.RegisterParticleProvidersEvent e) ->
                { e.registerSpriteSet(Registry.ANVIL_SPARK.get(), AnvilSparkParticle.Provider::new); e.registerSpriteSet(Registry.RUNE_SMOKE.get(), RuneSmokeParticle.Provider::new); });
        MinecraftForge.EVENT_BUS.addListener(OutlineRenderer::tick);
        MinecraftForge.EVENT_BUS.addListener(OutlineRenderer::render);
        MinecraftForge.EVENT_BUS.addListener(BeltPreview::render);
        MinecraftForge.EVENT_BUS.addListener(WrenchOverlay::tick);
        MinecraftForge.EVENT_BUS.addListener(WrenchOverlay::render);
        MinecraftForge.EVENT_BUS.addListener(FrameRecorder::register);
        MinecraftForge.EVENT_BUS.addListener(FrameRecorder::onRenderTick);
    }
}
