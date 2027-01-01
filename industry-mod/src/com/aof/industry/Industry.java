package com.aof.industry;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/** AOF: Storage and Industry. Fuel-powered machines, new ores and an upgrade system. No other mod is required. */
@Mod(Industry.MODID)
public final class Industry {
    public static final String MODID = "aof_industry";

    public Industry() {
        var bus = FMLJavaModLoadingContext.get().getModEventBus();
        Registry.init(bus);
        Net.init();
        // balance settings for each world (redesign §9.3)
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.SERVER, ServerConfig.SPEC);
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT)
            com.aof.industry.client.ClientSetup.init(bus);
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT)
            bus.addListener(com.aof.industry.client.JournalClient::setup);
        // the Artificer's Journal opens in the shared AOF book screen (Patchouli's own stays as the classic option)
        com.aof.industry.books.BookOpener.intercept(new net.minecraft.resources.ResourceLocation(MODID, "artificers_journal"));
        // the player's own settings; Forge only loads client settings on a client
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.CLIENT,
                com.aof.industry.client.ClientConfig.SPEC);
        MinecraftForge.EVENT_BUS.addListener(com.aof.industry.ore.SiftingTableBlock::brushing);
        MinecraftForge.EVENT_BUS.addListener(com.aof.industry.bin.BinBlock::leftClick);
        MinecraftForge.EVENT_BUS.addListener(DebugCommand::register);
        MinecraftForge.EVENT_BUS.addListener(com.aof.industry.compat.EnderChests::placed);
        MinecraftForge.EVENT_BUS.addListener(com.aof.industry.mail.PostOffice::tick);
        MinecraftForge.EVENT_BUS.addListener(com.aof.industry.discovery.Workshops::takeNotes);
        MinecraftForge.EVENT_BUS.addListener(com.aof.industry.discovery.Artificers::trades);
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.village.WandererTradesEvent e) -> e.getRareTrades().add((v, r) -> {           // a cylinder, never the Old one
            String song = Registry.SONGS.get(r.nextInt(Registry.SONGS.size() - 1));
            return new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EMERALD, 8), new net.minecraft.world.item.ItemStack(Registry.CYLINDERS.get(song).get()), 1, 1, .05f); }));
        bus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent e) -> com.aof.industry.ward.Wards.hook());
        bus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent e) -> e.enqueueWork(() -> net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.put(Registry.SAWDUST.get(), 0.3f)));
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.server.ServerStoppedEvent e) -> com.aof.industry.ward.Wards.forget());
        MinecraftForge.EVENT_BUS.addListener(com.aof.industry.pouch.PartsPouchItem::pickUp);
        MinecraftForge.EVENT_BUS.addListener(com.aof.industry.filter.ChestFilter::clip);
        MinecraftForge.EVENT_BUS.addListener(com.aof.industry.resonance.Spectacles::tick);
        MinecraftForge.EVENT_BUS.addListener(com.aof.industry.runecore.CoreEvents::onUse);
        // Rune Cores keep their range loaded while awake (walkthrough, 23 Dec); each Core checks its own chunks when it next runs
        net.minecraftforge.common.world.ForgeChunkManager.setForcedChunkLoadingCallback(MODID, (level, helper) -> {});
        if (net.minecraftforge.fml.ModList.get().isLoaded("curios")) {               // the spectacles in Curios's head slot
            bus.addListener((net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent e) -> com.aof.industry.compat.CuriosCompat.init());
            if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT)
                bus.addListener((net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent e) -> com.aof.industry.compat.CuriosClient.init());
        }
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.AddReloadListenerEvent e) -> { e.addListener(new com.aof.industry.assembler.MachineKinds()); e.addListener(new com.aof.industry.filter.Families()); });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof net.minecraft.server.level.ServerPlayer p) com.aof.industry.assembler.AssemblerSync.send(p); });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.OnDatapackSyncEvent e) -> {
            if (e.getPlayer() != null) com.aof.industry.assembler.AssemblerSync.send(e.getPlayer());
            else e.getPlayerList().getPlayers().forEach(com.aof.industry.assembler.AssemblerSync::send); });
        MinecraftForge.EVENT_BUS.addListener(Industry::oldDies);
    }

    /** Worlds from 1.4.0 still hold the press's old dies: the gear and wire ones become the shape plates that took their place, the others go. */
    private static void oldDies(net.minecraftforge.registries.MissingMappingsEvent e) {
        for (var m : e.getMappings(net.minecraft.core.registries.Registries.ITEM, MODID)) switch (m.getKey().getPath()) {
            case "gear_die" -> m.remap(Registry.GEAR_SHAPE.get());
            case "wire_die" -> m.remap(Registry.WIRE_SHAPE.get());
            case "plate_die", "crushing_die" -> m.ignore();
            default -> { }
        }
    }
}
