package com.aof.industry.crate;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Touching Iron-bound-or-better crates form a depot: what one can't hold goes on to the next. */
public final class Depot {
    private Depot() {}
    public static final int MAX = 16;

    /** The crate first, then its touching depot crates breadth-first (at most {@link #MAX}; rings are safe). */
    public static List<SortingCrateBlockEntity> network(Level level, BlockPos start) {
        List<SortingCrateBlockEntity> out = new ArrayList<>();
        if (!(level.getBlockEntity(start) instanceof SortingCrateBlockEntity first)) return out;
        out.add(first);
        if (!first.tier().atLeast(CrateTier.IRON)) return out;
        Set<BlockPos> seen = new HashSet<>(); seen.add(start);
        ArrayDeque<BlockPos> queue = new ArrayDeque<>(); queue.add(start);
        while (!queue.isEmpty() && out.size() < MAX) {
            BlockPos p = queue.poll();
            for (Direction d : Direction.values()) {
                BlockPos n = p.relative(d);
                if (!seen.add(n) || !level.isLoaded(n)) continue;
                if (level.getBlockEntity(n) instanceof SortingCrateBlockEntity c && c.tier().atLeast(CrateTier.IRON)) {
                    out.add(c); queue.add(n);
                    if (out.size() >= MAX) break;
                }
            }
        }
        return out;
    }

    /** Puts a stack into the depot's inboxes in order, optionally skipping the first crate; returns what didn't fit. */
    public static ItemStack insert(Level level, BlockPos start, ItemStack stack, boolean simulate, boolean skipFirst) {
        List<SortingCrateBlockEntity> net = network(level, start);
        for (int i = skipFirst ? 1 : 0; i < net.size() && !stack.isEmpty(); i++)
            stack = ItemHandlerHelper.insertItemStacked(net.get(i).ownInbox(), stack, simulate);
        return stack;
    }
}
