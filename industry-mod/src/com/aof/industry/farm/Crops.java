package com.aof.industry.farm;

import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/** What counts as a grown crop, from any mod: by class, by the crops tag and an "age" that's at its end, or by what grows upward. */
public final class Crops {
    private Crops() {}
    private static IntegerProperty age(BlockState s) { for (Property<?> p : s.getProperties()) if (p instanceof IntegerProperty i && p.getName().equals("age")) return i; return null; }
    private static int most(IntegerProperty p) { int m = 0; for (int v : p.getPossibleValues()) m = Math.max(m, v); return m; }

    public static boolean grown(Level l, BlockPos p, BlockState s) {
        if (s.isAir()) return false;
        Block b = s.getBlock();
        if (b instanceof SugarCaneBlock || b instanceof CactusBlock) return l.getBlockState(p.below()).is(b) && !l.getBlockState(p.below(2)).is(b);      // the second block up; the root stays
        if (s.is(Blocks.PUMPKIN) || s.is(Blocks.MELON)) return true;
        if (b instanceof CropBlock c) return c.isMaxAge(s) && !isUpper(s);
        if (!(s.is(BlockTags.CROPS) || b instanceof NetherWartBlock || b instanceof CocoaBlock || b instanceof SweetBerryBushBlock)) return false;
        IntegerProperty a = age(s); return a != null && !(b instanceof net.minecraft.world.level.block.StemBlock) && s.getValue(a) >= most(a) && !isUpper(s);
    }
    private static boolean isUpper(BlockState s) { var h = net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF; return s.hasProperty(h) && s.getValue(h) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER; }
    /** Picks it and plants it again, one of its seeds going back in the ground; gives the rest. */
    public static List<ItemStack> pick(ServerLevel l, BlockPos p) {
        BlockState s = l.getBlockState(p); Block b = s.getBlock(); List<ItemStack> got = new ArrayList<>();
        l.levelEvent(2001, p, Block.getId(s));
        if (b instanceof SugarCaneBlock || b instanceof CactusBlock) { for (int y = 3; y >= 0; y--) { BlockPos q = p.above(y); if (l.getBlockState(q).is(b)) { got.addAll(Block.getDrops(l.getBlockState(q), l, q, null)); l.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); } } l.blockUpdated(p, b); return got; }
        got.addAll(Block.getDrops(s, l, p, l.getBlockEntity(p)));
        IntegerProperty a = age(s);
        if (a == null) { l.setBlock(p, Blocks.AIR.defaultBlockState(), 3); return got; }
        ItemStack seed = b.getCloneItemStack(l, p, s);
        if (!(b instanceof SweetBerryBushBlock)) for (ItemStack g : got) if (g.is(seed.getItem())) { g.shrink(1); break; }
        l.setBlock(p, s.setValue(a, b instanceof SweetBerryBushBlock ? 1 : 0), 2);
        got.removeIf(ItemStack::isEmpty); return got;
    }

    /** Something the Sprinkler helps along: it grows by random ticks and a bone meal would help it, and it's in season. */
    public static boolean grows(Level l, BlockPos p, BlockState s) {
        Block b = s.getBlock(); if (!s.isRandomlyTicking()) return false;
        if (b instanceof SugarCaneBlock || b instanceof CactusBlock) return true;
        if (!(b instanceof BonemealableBlock m) || b instanceof net.minecraft.world.level.block.SpreadingSnowyDirtBlock || !(s.is(BlockTags.CROPS) || s.is(BlockTags.SAPLINGS) || b instanceof CropBlock || b instanceof net.minecraft.world.level.block.BushBlock)) return b instanceof NetherWartBlock;
        return m.isValidBonemealTarget(l, p, s, false) && inSeason(l, p, s);
    }
    private static Method fertile; private static boolean looked;
    private static boolean inSeason(Level l, BlockPos p, BlockState s) {
        if (!ServerConfig.FARM_SEASONS.get()) return true;
        if (!looked) { looked = true; try { fertile = Class.forName("sereneseasons.init.ModFertility").getMethod("isCropFertile", String.class, Level.class, BlockPos.class); } catch (Throwable e) { fertile = null; } }
        if (fertile == null) return true;
        try { return (boolean) fertile.invoke(null, BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString(), l, p); } catch (Throwable e) { return true; }
    }
}
