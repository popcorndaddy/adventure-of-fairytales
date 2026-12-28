package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

/**
 * Where a Honey Tap can draw honey from: any hive or nest with a full honey level (vanilla's beehives and bee nests,
 * Productive Bees' hives and ours all use the "honey_level" property), or a honey block, which gives four bottles and is
 * then used up, the same four bottles it took to make it.
 */
public final class HoneySource {
    private HoneySource() {}
    public static final int HONEY_BLOCK_BOTTLES = 4;

    static IntegerProperty level(BlockState s) {
        for (Property<?> p : s.getProperties())
            if (p instanceof IntegerProperty ip && p.getName().equals("honey_level")) return ip;
        return null;
    }

    /** Whether a bottle of honey can be drawn from here now. */
    public static boolean ready(BlockState s) {
        IntegerProperty p = level(s);
        if (p != null) return s.getValue(p) >= p.getPossibleValues().stream().mapToInt(Integer::intValue).max().orElse(5);
        return s.is(Blocks.HONEY_BLOCK);
    }

    /** Whether this block can ever give honey (a tap may hang on it). */
    public static boolean any(BlockState s) { return level(s) != null || s.is(Blocks.HONEY_BLOCK); }

    /** Take one bottle's worth. drained is how many bottles this tap has already taken from a honey block. Returns the new drained count, or -1 if nothing came. */
    public static int take(Level level, BlockPos pos, int drained) {
        BlockState s = level.getBlockState(pos);
        if (!ready(s)) return -1;
        IntegerProperty p = level(s);
        if (p != null) {
            level.setBlock(pos, s.setValue(p, 0), 3);
            return drained;
        }
        drained++;
        if (drained >= HONEY_BLOCK_BOTTLES) { level.removeBlock(pos, false); drained = 0; }
        return drained;
    }
}
