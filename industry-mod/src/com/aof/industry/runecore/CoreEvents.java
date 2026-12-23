package com.aof.industry.runecore;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/** Sneak-use the Artificer's Wrench on a container in a Rune Core's range to mark it "keep to itself" (the Core leaves it alone),
 *  or to take the mark off. */
public final class CoreEvents {
    private CoreEvents() {}
    public static void onUse(PlayerInteractEvent.RightClickBlock e) {
        var p = e.getEntity(); Level level = e.getLevel();
        if (!p.isShiftKeyDown() || !(e.getItemStack().getItem() instanceof com.aof.industry.wrench.WrenchItem)) return;
        BlockPos at = e.getPos();
        if (RuneCoreBlockEntity.handlerAt(level, at, false) == null) return;        // containers only (not our machines)
        if (level.isClientSide) { e.setCanceled(true); e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS); return; }
        RuneCoreBlockEntity core = nearest(level, at);
        if (core == null) return;
        boolean kept = core.toggleKeep(at);
        p.displayClientMessage(Component.translatable(kept ? "block.aof_industry.rune_core.kept" : "block.aof_industry.rune_core.joined"), true);
        e.setCanceled(true); e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
    }
    static RuneCoreBlockEntity nearest(Level level, BlockPos at) { return RuneCoreBlockEntity.covering(level, at); }
}
