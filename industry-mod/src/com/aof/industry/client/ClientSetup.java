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
            MenuScreens.register(Registry.METAL_CUTTER_MENU.get(), MetalCutterScreen::new);
            MenuScreens.register(Registry.POUCH_MENU.get(), PouchScreen::new);
            MenuScreens.register(Registry.TOOL_BELT_MENU.get(), ToolBeltScreen::new); GearClient.looks();
            MenuScreens.register(Registry.ASSEMBLER_MENU.get(), AssemblerScreen::new);
            MenuScreens.register(Registry.CORE_MENU.get(), CoreScreen::new);
            MenuScreens.register(Registry.QUARRY_MENU.get(), QuarryScreen::new);
            MenuScreens.register(Registry.MACHINE_MENU.get(), MachineScreen::new);
            MenuScreens.register(Registry.BLUEPRINT_TABLE_MENU.get(), BlueprintTableScreen::new);
            ResonanceClient.setup();
            net.minecraft.client.renderer.item.ItemProperties.register(Registry.SCRYING_ORB.get(), new net.minecraft.resources.ResourceLocation("aof_industry", "attuned"),
                    (s, l, who, seed) -> com.aof.industry.runecore.ScryingOrbItem.attuned(s) ? 1f : 0f);
        }));
        modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
            e.registerBlockEntityRenderer(Registry.MECHANICAL_PRESS_BE.get(), PressRenderer::new);
            e.registerBlockEntityRenderer(Registry.ARTIFICERS_ANVIL_BE.get(), AnvilRenderer::new);
            e.registerBlockEntityRenderer(Registry.HAND_CRANK_BE.get(), HandCrankRenderer::new);
            e.registerBlockEntityRenderer(Registry.WATER_WHEEL_BE.get(), WaterWheelRenderer::new);
            e.registerBlockEntityRenderer(Registry.SHAFT_BE.get(), ShaftRenderer::new);
            e.registerBlockEntityRenderer(Registry.ITEM_PIPE_BE.get(), ItemPipeRenderer::new);
            e.registerBlockEntityRenderer(Registry.BELT_POST_BE.get(), BeltRenderer.Post::new);
            e.registerBlockEntityRenderer(Registry.CONVEYOR_BE.get(), ConveyorRenderer::new);
            e.registerBlockEntityRenderer(Registry.ASSEMBLER_BE.get(), AssemblerRenderer::new);
            e.registerBlockEntityRenderer(Registry.BIN_BE.get(), BinRenderers.Bin::new);
            e.registerBlockEntityRenderer(Registry.BIN_CONTROLLER_BE.get(), BinRenderers.Controller::new);
            e.registerBlockEntityRenderer(Registry.RECLAIMER_BE.get(), ReclaimerRenderer::new);
            e.registerBlockEntityRenderer(Registry.MIXING_VAT_BE.get(), MixingVatRenderer::new);
            e.registerEntityRenderer(Registry.CHEST_FILTER.get(), ChestFilterRenderer::new);
            e.registerEntityRenderer(Registry.GRAPPLE_HOOK.get(), GrappleRenderer::new);
            e.registerEntityRenderer(Registry.SIGIL_MARK.get(), SigilMarkRenderer::new);
            e.registerBlockEntityRenderer(Registry.ALLOY_CRUCIBLE_BE.get(), CrucibleRenderer::new);
            e.registerBlockEntityRenderer(Registry.CRUSHER_BE.get(), OreRenderers.Crusher::new);
            e.registerBlockEntityRenderer(Registry.HARVESTER_BE.get(), c -> new FarmRenderers.Reel<>(FarmRenderers.REEL, 7, 4));
            e.registerBlockEntityRenderer(Registry.TREE_FELLER_BE.get(), c -> new FarmRenderers.Reel<>(FarmRenderers.BLADE, 12, 8));
            e.registerBlockEntityRenderer(Registry.RANCHER_BE.get(), FarmRenderers.Shears::new); e.registerBlockEntityRenderer(Registry.SPRINKLER_BE.get(), FarmRenderers.Sprinkler::new);
            e.registerBlockEntityRenderer(Registry.PIN_BOARD_BE.get(), PinBoardRenderer::new);
            e.registerBlockEntityRenderer(Registry.RAIN_BARREL_BE.get(), PieceRenderers.Barrel::new); e.registerBlockEntityRenderer(Registry.WALL_CLOCK_BE.get(), PieceRenderers.Clock::new); e.registerBlockEntityRenderer(Registry.TOOL_RACK_BE.get(), PieceRenderers.Rack::new);
            e.registerBlockEntityRenderer(Registry.SIFTER_BE.get(), OreRenderers.Sifter::new);
            e.registerBlockEntityRenderer(Registry.SIFTING_TABLE_BE.get(), OreRenderers.Table::new);
            e.registerBlockEntityRenderer(Registry.RESONANCE_ATTUNER_BE.get(), AttunerRenderer::new);
            e.registerBlockEntityRenderer(Registry.RESONANCE_EXTRACTOR_BE.get(), ExtractorRenderer::new);
            e.registerBlockEntityRenderer(Registry.RUNE_TABLE_BE.get(), RuneRenderers.Table::new);
            e.registerBlockEntityRenderer(Registry.RUNE_PEDESTAL_BE.get(), RuneRenderers.Pedestal::new);
            e.registerBlockEntityRenderer(Registry.RUNE_CORE_BE.get(), CoreRenderers.Core::new);
            e.registerBlockEntityRenderer(Registry.CORE_PYLON_BE.get(), CoreRenderers.Pylon::new);
            e.registerBlockEntityRenderer(Registry.QUARRY_CONTROLLER_BE.get(), QuarryRenderer::new);
            e.registerBlockEntityRenderer(Registry.TANK_BE.get(), TankRenderer::new);
            e.registerBlockEntityRenderer(Registry.BUILDERS_STAKE_BE.get(), BlueprintRenderers.Stake::new);
            e.registerBlockEntityRenderer(Registry.BLUEPRINT_TABLE_BE.get(), BlueprintRenderers.Table::new);
        });
        modBus.addListener((ModelEvent.ModifyBakingResult e) -> {                        // the conveyor's mesh is worked out, not drawn in a file
            var id = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(Registry.CONVEYOR.get());
            var slot = new net.minecraft.client.resources.model.ModelResourceLocation(id, "inventory"); var model = new ConveyorModel(e.getModels().get(slot));
            e.getModels().put(slot, model);
            for (var s : Registry.CONVEYOR.get().getStateDefinition().getPossibleStates()) e.getModels().put(net.minecraft.client.renderer.block.BlockModelShaper.stateToModelLocation(s), model);
        });
        modBus.addListener((ModelEvent.RegisterAdditional e) -> {
            for (var m : PressRenderer.MODELS) e.register(m);
            for (var m : ShaftRenderer.MODELS) e.register(m);
            e.register(HandCrankRenderer.ARM);
            e.register(WaterWheelRenderer.WHEEL);
            e.register(BeltRenderer.PULLEY);
            for (var m : new net.minecraft.resources.ResourceLocation[]{CrucibleRenderer.POT, CrucibleRenderer.MELT, CrucibleRenderer.FLOW, CrucibleRenderer.STREAM, CrucibleRenderer.CAST}) e.register(m);
            for (var m : new net.minecraft.resources.ResourceLocation[]{BeltRenderer.BRACKET, BeltRenderer.FORK_BAR, BeltRenderer.FORK_ARM, BeltRenderer.FORK_ARM_TALL}) e.register(m);
            for (var m : OreRenderers.MODELS) e.register(m);
            for (var m : FarmRenderers.MODELS) e.register(m);
            for (var m : PieceRenderers.MODELS) e.register(m);
            e.register(PinBoardRenderer.PIN); e.register(PictureStickerRenderer.BACK);
            for (var m : BinRenderers.models()) e.register(m);
            e.register(FilterRenderer.GRATE);
            e.register(AttunerRenderer.RING); e.register(AttunerRenderer.CRYSTAL);
            for (var r : CoreRenderers.RINGS) for (var m : r) e.register(m);
            for (var r : CoreRenderers.RINGS_DIM) for (var m : r) e.register(m);
            for (var m : CoreRenderers.GEMS) e.register(m);
            e.register(CoreRenderers.CRYSTAL); e.register(CoreRenderers.SHARD);
            e.register(QuarryRenderer.GEM); e.register(GrappleRenderer.CLAW); e.register(GrappleRenderer.VOID_CLAW);
        });
        modBus.addListener((net.minecraftforge.client.event.RegisterParticleProvidersEvent e) ->
                { e.registerSpriteSet(Registry.ANVIL_SPARK.get(), AnvilSparkParticle.Provider::new); e.registerSpriteSet(Registry.RUNE_SMOKE.get(), RuneSmokeParticle.Provider::new);
                  e.registerSpriteSet(Registry.VAT_SMOKE.get(), VatSmokeParticle.Provider::new); });
        modBus.addListener((net.minecraftforge.client.event.RegisterColorHandlersEvent.Item e) ->
                e.register((s, i) -> i == 1 ? com.aof.industry.voidlink.VoidLinkItem.colour(s).getFireworkColor() : -1, Registry.VOID_LINK.get()));   // the pair's ring
        modBus.addListener(OrbKeys::register); modBus.addListener(GearClient::keys);
        MinecraftForge.EVENT_BUS.addListener(MusicBoxPlayer::tick); MinecraftForge.EVENT_BUS.addListener(PinBoardRenderer::read);
        modBus.addListener((net.minecraftforge.client.event.RegisterColorHandlersEvent.Item e) -> {                                            // the dye on a sticker, and on a note's paper
            e.register((s, i) -> i == 1 ? com.aof.industry.board.Stickers.colour(s, net.minecraft.world.item.DyeColor.RED).getFireworkColor() | 0xFF000000 : -1, Registry.STICKER.get());
            e.register((s, i) -> s.getTag() != null && s.getTag().contains("Color") ? com.aof.industry.board.Stickers.colour(s, net.minecraft.world.item.DyeColor.WHITE).getFireworkColor() | 0xFF000000 : -1, Registry.STICKY_NOTE.get()); });
        MinecraftForge.EVENT_BUS.addListener(GearClient::tick); MinecraftForge.EVENT_BUS.addListener(GearClient::scroll); MinecraftForge.EVENT_BUS.addListener(GearClient::outline);
        MinecraftForge.EVENT_BUS.addListener(OrbKeys::tick);
        MinecraftForge.EVENT_BUS.addListener(BeltPreview::render);
        MinecraftForge.EVENT_BUS.addListener(WrenchOverlay::tick);
        MinecraftForge.EVENT_BUS.addListener(WrenchOverlay::render);
        MinecraftForge.EVENT_BUS.addListener(ResonanceClient::tick);
        MinecraftForge.EVENT_BUS.addListener(SpectaclesOverlay::tick);
        MinecraftForge.EVENT_BUS.addListener(SpectaclesOverlay::render);
        MinecraftForge.EVENT_BUS.addListener(SpectaclesOverlay::hud);
        MinecraftForge.EVENT_BUS.addListener(SigilMarks::render);
        MinecraftForge.EVENT_BUS.addListener(MultiblockGhost::render);
        MinecraftForge.EVENT_BUS.addListener(BlueprintClient::render);
        MinecraftForge.EVENT_BUS.addListener(BeltPick::attack);
        MinecraftForge.EVENT_BUS.addListener(FrameRecorder::register);
        MinecraftForge.EVENT_BUS.addListener(FrameRecorder::onRenderTick);
    }
}
