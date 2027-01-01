package com.aof.industry.farm;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** The Tree Feller: cuts a whole tree, any mod's, in a 10x10 area in front of it, about every 30 seconds, and plants a sapling where it
 *  stood. Only real trees: logs on soil with leaves of their own that no player placed. */
public final class TreeFellerBlockEntity extends FarmMachineBlockEntity {
    private BlockPos root;
    public TreeFellerBlockEntity(BlockPos p, BlockState s) { super(Registry.TREE_FELLER_BE.get(), p, s, 0, 18); }
    private boolean soil(BlockPos p) { BlockState s = level.getBlockState(p); return s.is(BlockTags.DIRT) || s.is(Blocks.FARMLAND) || s.is(BlockTags.NYLIUM) || s.is(Blocks.SOUL_SOIL); }
    private static boolean leaf(BlockState s) { return (s.is(BlockTags.LEAVES) || s.is(BlockTags.WART_BLOCKS) || s.is(Blocks.SHROOMLIGHT)) && !(s.hasProperty(LeavesBlock.PERSISTENT) && s.getValue(LeavesBlock.PERSISTENT)); }
    private boolean base(BlockPos p) { return level.isLoaded(p) && level.getBlockState(p).is(BlockTags.LOGS) && soil(p.below()); }
    /** The tree's logs from its foot up (null when it isn't a tree), in any shape, up to the config's most. */
    private Set<BlockPos> logs(BlockPos foot) {
        Set<BlockPos> logs = new LinkedHashSet<>(); ArrayDeque<BlockPos> q = new ArrayDeque<>(); q.add(foot); logs.add(foot); int most = ServerConfig.FELLER_LOGS.get(), leaves = 0;
        while (!q.isEmpty()) {
            BlockPos p = q.poll();
            for (BlockPos n : BlockPos.betweenClosed(p.offset(-1, 0, -1), p.offset(1, 1, 1))) {
                if (!level.isLoaded(n)) continue; BlockState s = level.getBlockState(n);
                if (s.is(BlockTags.LOGS)) { if (logs.size() >= most) return null; BlockPos i = n.immutable(); if (logs.add(i)) q.add(i); } else if (leaf(s)) leaves++;
            }
        }
        return leaves >= 4 ? logs : null;
    }
    @Override protected boolean find() {
        if (root != null && base(root) && logs(root) != null) return true;
        root = null;
        for (BlockPos p : ahead(ServerConfig.FELLER_AREA.get(), 1, 1)) if (base(p) && logs(p.immutable()) != null) { root = p.immutable(); return true; }
        return false;
    }
    @Override protected void act() {
        ServerLevel l = (ServerLevel) level; Set<BlockPos> logs = logs(root); if (logs == null) return;
        // its leaves: reached from its own logs, no farther than leaves live, and not held up by another tree's
        Set<BlockPos> leaves = new HashSet<>(); ArrayDeque<BlockPos> q = new ArrayDeque<>(logs); java.util.Map<BlockPos, Integer> far = new java.util.HashMap<>(); for (BlockPos p : logs) far.put(p, 0);
        while (!q.isEmpty() && leaves.size() < 4096) {
            BlockPos p = q.poll(); int n = far.get(p); if (n >= 6) continue;
            for (Direction d : Direction.values()) { BlockPos o = p.relative(d); if (!far.containsKey(o) && l.isLoaded(o) && leaf(l.getBlockState(o))) { far.put(o, n + 1); leaves.add(o); q.add(o); } }
        }
        leaves.removeIf(p -> { int mine = far.get(p); for (Direction d : Direction.values()) { BlockPos o = p.relative(d); if (!logs.contains(o) && l.getBlockState(o).is(BlockTags.LOGS) && mine > 1) return true; } return false; });
        List<BlockPos> feet = new ArrayList<>(); for (BlockPos p : logs) if (p.getY() == root.getY() && soil(p.below())) feet.add(p);
        List<ItemStack> got = new ArrayList<>();
        for (Set<BlockPos> part : List.of(leaves, logs)) for (BlockPos p : part) { add(got, Block.getDrops(l.getBlockState(p), l, p, null)); if (part == logs || l.random.nextInt(4) == 0) l.levelEvent(2001, p, Block.getId(l.getBlockState(p))); }
        for (Set<BlockPos> part : List.of(leaves, logs)) for (BlockPos p : part) l.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
        for (BlockPos p : logs) l.blockUpdated(p, Blocks.AIR);
        l.playSound(null, root, SoundEvents.WOOD_BREAK, SoundSource.BLOCKS, 1f, 0.6f); l.playSound(null, root, SoundEvents.AZALEA_LEAVES_FALL, SoundSource.BLOCKS, 1f, 0.7f);
        replant(l, got, feet);
        add(got, List.of(new ItemStack(Registry.SAWDUST.get(), Math.max(1, logs.size() / 4))));
        gather(got); root = null;
    }
    private static void add(List<ItemStack> to, List<ItemStack> more) {
        for (ItemStack s : more) { if (s.isEmpty()) continue; ItemStack left = s.copy(); for (ItemStack t : to) if (ItemStack.isSameItemSameTags(t, left)) { int n = Math.min(left.getCount(), t.getMaxStackSize() - t.getCount()); t.grow(n); left.shrink(n); } if (!left.isEmpty()) to.add(left); }
    }
    /** One sapling where the trunk stood, or four for a trunk two wide, out of what the tree dropped. */
    private void replant(ServerLevel l, List<ItemStack> got, List<BlockPos> feet) {
        for (ItemStack s : got) {
            if (!s.is(ItemTags.SAPLINGS) && !(s.getItem() instanceof BlockItem f && f.getBlock() instanceof net.minecraft.world.level.block.FungusBlock) || !(s.getItem() instanceof BlockItem b)) continue;
            BlockState sap = b.getBlock().defaultBlockState(); int want = feet.size() >= 4 && s.getCount() >= 4 ? 4 : 1;
            for (BlockPos p : want == 4 ? feet.subList(0, 4) : List.of(root)) if (!s.isEmpty() && l.getBlockState(p).canBeReplaced() && sap.canSurvive(l, p)) { l.setBlock(p, sap, 3); s.shrink(1); }
            return;
        }
    }
    @Override protected double seconds() { return ServerConfig.FELLER_SECONDS.get(); }
    @Override protected double spin() { return 24; }
}
