package com.aof.industry.blueprint;

import com.aof.industry.ServerConfig;
import com.aof.industry.runecore.RuneCoreBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.IItemHandler;

import java.util.HashMap;
import java.util.Map;

/**
 * What your storage holds for a Blueprint Table's materials list (spec, piece 3): the containers within storageRange blocks, or
 * the whole of an awake Rune Core's storage when the table is in its range.
 */
public final class BlueprintStock {
    private BlueprintStock() {}
    public record Stock(Map<Item, Long> items, boolean core) {}

    public static Stock near(Level level, BlockPos at) {
        Map<Item, Long> out = new HashMap<>();
        RuneCoreBlockEntity core = RuneCoreBlockEntity.covering(level, at);
        if (core != null) {
            for (var k : core.store().kinds()) out.merge(k.key().getItem(), k.count(), Long::sum);
            return new Stock(out, true);
        }
        int r = ServerConfig.BLUEPRINT_STORAGE_RANGE.get(), cr = (r >> 4) + 1;
        for (int cx = (at.getX() >> 4) - cr; cx <= (at.getX() >> 4) + cr; cx++)
            for (int cz = (at.getZ() >> 4) - cr; cz <= (at.getZ() >> 4) + cr; cz++) {
                var chunk = level.getChunkSource().getChunkNow(cx, cz); if (chunk == null) continue;
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    BlockPos p = be.getBlockPos();
                    if (Math.abs(p.getX() - at.getX()) > r || Math.abs(p.getY() - at.getY()) > r || Math.abs(p.getZ() - at.getZ()) > r) continue;
                    IItemHandler h = RuneCoreBlockEntity.handlerAt(level, p, true); if (h == null) continue;
                    for (int i = 0; i < h.getSlots(); i++) { ItemStack s = h.getStackInSlot(i); if (!s.isEmpty()) out.merge(s.getItem(), (long) s.getCount(), Long::sum); }
                }
            }
        return new Stock(out, false);
    }
}
