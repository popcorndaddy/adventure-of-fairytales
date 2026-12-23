package com.aof.industry.rune;

import com.aof.industry.Registry;
import com.aof.industry.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Helpers for the sigils: their items, and where a Reach sigil looks for things to bring. */
public final class Sigils {
    private Sigils() {}

    public static Item item(SigilType t) {
        return switch (t) { case KINDLING -> Registry.KINDLING_SIGIL.get(); case REACH -> Registry.REACH_SIGIL.get(); case WISDOM -> Registry.WISDOM_SIGIL.get(); };
    }

    /** Block entities with storage within reach of pos, nearest first. */
    public static List<BlockEntity> storageNear(Level level, BlockPos pos, int reach) {
        List<BlockEntity> out = new ArrayList<>();
        int cr = (reach >> 4) + 1;
        for (int cx = (pos.getX() >> 4) - cr; cx <= (pos.getX() >> 4) + cr; cx++)
            for (int cz = (pos.getZ() >> 4) - cr; cz <= (pos.getZ() >> 4) + cr; cz++) {
                var chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null) continue;
                for (BlockEntity be : chunk.getBlockEntities().values())
                    if (be.getBlockPos().distSqr(pos) <= (double) reach * reach) out.add(be);
            }
        out.sort(Comparator.comparingDouble(b -> b.getBlockPos().distSqr(pos)));
        return out;
    }

    /** What a Reach sigil may take from: another machine's finished results only, or any other storage (any slot). */
    @Nullable public static IItemHandler source(BlockEntity be) {
        if (be instanceof MachineBlockEntity m) return m.resultsOnly();
        if (be instanceof RunePedestalBlockEntity || be instanceof RuneTableBlockEntity) return null;   // never raid a ritual
        return be.getCapability(ForgeCapabilities.ITEM_HANDLER, null).orElse(null);
    }

    public static boolean isSigil(ItemStack s) { return s.getItem() instanceof SigilItem; }
}
