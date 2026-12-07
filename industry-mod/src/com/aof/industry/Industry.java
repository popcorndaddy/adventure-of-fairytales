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
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT)
            com.aof.industry.client.ClientSetup.init(bus);
        MinecraftForge.EVENT_BUS.addListener(DebugCommand::register);
    }
}
