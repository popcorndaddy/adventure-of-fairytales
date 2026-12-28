package com.aof.mysticalbees.compat.ars;

import com.aof.mysticalbees.garden.GardenData;
import com.hollingsworth.arsnouveau.api.registry.GlyphRegistry;
import com.hollingsworth.arsnouveau.api.source.SourcelinkEventQueue;
import com.hollingsworth.arsnouveau.common.block.tile.AgronomicSourcelinkTile;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;

/**
 * Our ties into Ars Nouveau (rework batch 8, walkthrough stop 10), loaded only when Ars Nouveau is installed: the Summon
 * Swarm glyph, and Thriving crops counting double for the Agronomic Sourcelink (a bee farm also feeds your Ars magic).
 */
public final class ArsCompat {
    private ArsCompat() {}

    /** Call from the mod's constructor, as Ars addons register their glyphs. */
    public static void register() {
        GlyphRegistry.registerSpell(SummonSwarmGlyph.INSTANCE);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOW, ArsCompat::cropGrew);
    }

    /** Ars gives a nearby Agronomic Sourcelink source when a crop grows; a Thriving crop gives it the same again. */
    static void cropGrew(BlockEvent.CropGrowEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel sl)) return;
        if (!GardenData.get(sl).thriving(e.getPos(), sl.getGameTime())) return;
        int mana = 20;   // what Ars gives a plain crop (AgronomicSourcelinkTile.cropGrow); magic plants already get more there
        SourcelinkEventQueue.addManaEvent(sl, AgronomicSourcelinkTile.class, mana, e, e.getPos());
    }
}
