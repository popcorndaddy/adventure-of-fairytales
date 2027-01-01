package com.aof.industry.gear;

import com.aof.industry.ServerConfig;
import com.aof.industry.bin.BinBlockEntity;
import com.aof.industry.runecore.RuneCoreBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.ArrayList;
import java.util.List;

/**
 * The Builder's Wand (owner, 29 Dec): right-click a block and a square of the same block goes up against the face you clicked, 3x3
 * to 9x9 (sneak and scroll). The blocks come from your inventory first, then Bins near you, then a Rune Core in range. It never
 * replaces a block that's there, and stops when the blocks run out.
 */
public final class BuildersWandItem extends Item {
    public BuildersWandItem(Properties p) { super(p); }
    public static int size(ItemStack s) { int n = s.hasTag() ? s.getTag().getInt("Size") : 0; return n < 3 ? 3 : Math.min(n, most()); }
    private static int most() { return ServerConfig.SPEC.isLoaded() ? ServerConfig.WAND_MOST.get() | 1 : 9; }
    /** Sneak and scroll: 3, 5, 7, 9. */
    public static void step(Player p, int by) {
        ItemStack s = p.getMainHandItem().getItem() instanceof BuildersWandItem ? p.getMainHandItem() : p.getOffhandItem(); if (!(s.getItem() instanceof BuildersWandItem)) return;
        int n = Math.max(3, Math.min(most(), size(s) + 2 * Integer.signum(by))); s.getOrCreateTag().putInt("Size", n);
        p.displayClientMessage(Component.translatable("item.aof_industry.builders_wand.size", n, n), true);
    }
    /** What it would place, as the clicked block is: nothing for doors, beds and other blocks in two halves, or blocks with something inside. */
    private static boolean fits(BlockState s) {
        return !s.hasBlockEntity() && !s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && !s.hasProperty(BlockStateProperties.BED_PART) && !(s.getBlock() instanceof net.minecraft.world.level.block.piston.PistonHeadBlock);
    }
    private static BlockState dry(BlockState s) { return s.hasProperty(BlockStateProperties.WATERLOGGED) ? s.setValue(BlockStateProperties.WATERLOGGED, false) : s; }
    /** The empty places in the square against {@code face} of the block at {@code at}, nearest the middle first. */
    public static List<BlockPos> places(Level l, Player p, BlockPos at, Direction face, int size) {
        BlockState s = dry(l.getBlockState(at)); List<BlockPos> out = new ArrayList<>(); if (!fits(s)) return out;
        Direction.Axis a = face.getAxis(); int r = size / 2; BlockPos mid = at.relative(face);
        for (int u = -r; u <= r; u++) for (int v = -r; v <= r; v++) {
            BlockPos b = a == Direction.Axis.Y ? mid.offset(u, 0, v) : a == Direction.Axis.X ? mid.offset(0, u, v) : mid.offset(u, v, 0);
            if (!l.isInWorldBounds(b) || !l.isLoaded(b) || !l.getBlockState(b).canBeReplaced() || !s.canSurvive(l, b) || !l.isUnobstructed(s, b, CollisionContext.of(p)) || !l.mayInteract(p, b)) continue;
            out.add(b);
        }
        out.sort(java.util.Comparator.comparingDouble(b -> b.distSqr(mid)));
        return out;
    }
    public static ItemStack block(Level l, BlockPos at) { ItemStack s = l.getBlockState(at).getBlock().getCloneItemStack(l, at, l.getBlockState(at)); return s.getItem() instanceof BlockItem ? s.copyWithCount(1) : ItemStack.EMPTY; }

    @Override public InteractionResult useOn(UseOnContext c) {
        Level l = c.getLevel(); Player p = c.getPlayer(); BlockPos at = c.getClickedPos(); if (p == null || !p.mayBuild()) return InteractionResult.PASS;
        ItemStack need = block(l, at); BlockState s = dry(l.getBlockState(at)); if (need.isEmpty() || !fits(s)) return InteractionResult.PASS;
        if (l.isClientSide) return InteractionResult.SUCCESS;
        int each = s.hasProperty(SlabBlock.TYPE) && s.getValue(SlabBlock.TYPE) == SlabType.DOUBLE ? 2 : 1, placed = 0; boolean out = false;
        for (BlockPos b : places(l, p, at, c.getClickedFace(), size(c.getItemInHand()))) {
            if (!p.getAbilities().instabuild && !take(p, need, each, true)) { out = true; break; }
            var was = net.minecraftforge.common.util.BlockSnapshot.create(l.dimension(), l, b);
            BlockState put = Block.updateFromNeighbourShapes(s, l, b); if (put.isAir() || !l.setBlock(b, put, 3)) continue;
            if (net.minecraftforge.event.ForgeEventFactory.onBlockPlace(p, was, c.getClickedFace())) { was.restore(true, false); continue; }
            put.getBlock().setPlacedBy(l, b, put, p, need);
            if (!p.getAbilities().instabuild) take(p, need, each, false);
            placed++;
        }
        if (placed > 0) { var t = s.getSoundType(l, at, p); l.playSound(null, at, t.getPlaceSound(), net.minecraft.sounds.SoundSource.BLOCKS, (t.getVolume() + 1) / 2, t.getPitch() * 0.8f); }
        else if (out) p.displayClientMessage(Component.translatable("item.aof_industry.builders_wand.none", need.getHoverName()), true);
        return InteractionResult.CONSUME;
    }
    /** {@code n} of this block from your inventory, a Bin near you, or the Rune Core whose range you're in. */
    private static boolean take(Player p, ItemStack need, int n, boolean simulate) {
        int left = n;
        for (ItemStack s : p.getInventory().items) if (left > 0 && ItemStack.isSameItemSameTags(s, need)) { int k = Math.min(left, s.getCount()); if (!simulate) s.shrink(k); left -= k; }
        if (left <= 0) return true;
        int r = ServerConfig.WAND_BINS.get(); BlockPos at = p.blockPosition(); Level l = p.level();
        for (int cx = (at.getX() - r) >> 4; cx <= (at.getX() + r) >> 4; cx++) for (int cz = (at.getZ() - r) >> 4; cz <= (at.getZ() + r) >> 4; cz++) {
            var chunk = l.getChunkSource().getChunkNow(cx, cz); if (chunk == null) continue;
            for (var be : chunk.getBlockEntities().values()) if (left > 0 && be instanceof BinBlockEntity b && b.getBlockPos().closerThan(at, r) && b.holds(need))
                for (int i = 0; i < b.getSlots() && left > 0; i++) if (ItemStack.isSameItemSameTags(b.getStackInSlot(i), need)) left -= b.extractItem(i, left, simulate).getCount();
        }
        if (left <= 0) return true;
        var core = RuneCoreBlockEntity.covering(l, at);
        return core != null && core.store().extract(need, left, simulate).getCount() >= left;
    }
    @Override public void appendHoverText(ItemStack s, Level l, List<Component> tip, TooltipFlag f) {
        tip.add(Component.translatable("item.aof_industry.builders_wand.size", size(s), size(s)).withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("item.aof_industry.builders_wand.tip").withStyle(ChatFormatting.DARK_GRAY));
    }
}
