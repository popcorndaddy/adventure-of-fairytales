package com.aof.industry.wrench;

import com.aof.industry.Registry;
import com.aof.industry.belt.BeltNode;
import com.aof.industry.belt.Belts;
import com.aof.industry.heat.HeatPipeBlock;
import com.aof.industry.pipe.ItemPipeBlock;
import com.aof.industry.pipe.ItemPipeBlockEntity;
import com.aof.industry.pipe.Link;
import com.aof.industry.pipe.SideMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** What the Artificer's Wrench does to pipes and belts. */
public final class PipesAndBelts {
    private PipesAndBelts() {}

    /** True when the click was for a pipe or a belt (and has been dealt with). */
    static boolean use(UseOnContext ctx, BlockState state) {
        Level level = ctx.getLevel(); BlockPos pos = ctx.getClickedPos(); Player p = ctx.getPlayer();
        boolean sneak = p != null && p.isShiftKeyDown(), pipe = state.getBlock() instanceof ItemPipeBlock;
        boolean conveyor = state.getBlock() instanceof com.aof.industry.conveyor.ConveyorBlock;
        if (conveyor && !sneak) {
            if (!level.isClientSide) { com.aof.industry.conveyor.ConveyorBlock.wrench(level, pos); level.playSound(null, pos, SoundEvents.LANTERN_HIT, SoundSource.BLOCKS, 0.7f, 1.3f); }
            return true;
        }
        if (sneak && (pipe || conveyor || state.getBlock() instanceof com.aof.industry.pipe.FluidPipeBlock || state.getBlock() instanceof com.aof.industry.turning.ShaftBlock || state.getBlock() instanceof HeatPipeBlock)) {              // pick it up
            if (!level.isClientSide) {
                ItemStack s = new ItemStack(state.getBlock());
                level.playSound(null, pos, SoundEvents.COPPER_BREAK, SoundSource.BLOCKS, 0.7f, 1.2f);
                level.removeBlock(pos, false);
                give(level, pos, p, s);
            }
            return true;
        }
        if (pipe && level.getBlockEntity(pos) instanceof ItemPipeBlockEntity be) {
            if (!level.isClientSide) turn(level, pos, be, end(level, pos, ItemPipeBlock.side(ctx.getClickLocation(), pos, ctx.getClickedFace()), ctx.getClickLocation()), p);
            return true;
        }
        if (level.getBlockEntity(pos) instanceof com.aof.industry.pipe.FluidPipeBlockEntity be) {
            if (!level.isClientSide) {
                Direction side = ItemPipeBlock.side(ctx.getClickLocation(), pos, ctx.getClickedFace()); BlockPos at = pos.relative(side);
                SideMode to;
                if (level.getBlockEntity(at) instanceof com.aof.industry.pipe.FluidPipeBlockEntity other) {
                    boolean joined = ItemPipeBlock.link(state, side) == Link.PIPE; to = joined ? SideMode.OFF : SideMode.IMPORT;
                    if (!joined) other.setMode(side.getOpposite(), SideMode.IMPORT);
                    if (p != null) p.displayClientMessage(Component.translatable(joined ? "message.aof_industry.pipe.apart" : "message.aof_industry.pipe.joined"), true);
                } else {
                    to = be.mode(side).next(); int rgb = to == SideMode.OUTPUT ? FaceMode.OUT.rgb : to == SideMode.IMPORT ? FaceMode.IN.rgb : FaceMode.CLOSED.rgb;
                    if (p != null && !level.getBlockState(at).isAir()) p.displayClientMessage(Component.translatable("message.aof_industry.fluid_pipe." + to.key(), level.getBlockState(at).getBlock().getName()).withStyle(s -> s.withColor(rgb)), true);
                }
                be.setMode(side, to);
                level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5f, 1.4f + to.ordinal() * 0.15f);
            }
            return true;
        }
        if (sneak) return false;
        BeltNode node = level.getBlockEntity(pos) instanceof BeltNode n ? n : Belts.machine(level, pos) ? Belts.tiedTo(level, pos, ctx.getClickedFace()) : null;
        if (node == null || node.links().isEmpty()) return false;
        BeltNode.Link belt = node.links().get(node.links().size() - 1);                  // on a wheel or post: the last one tied
        if (!node.getBlockPos().equals(pos)) for (var l : node.links()) if (l.face() != null && l.pos().equals(pos)) belt = l;
        if (!belt.mine() && level.getBlockEntity(belt.pos()) instanceof BeltNode other) {  // the other end looks after it
            node = other; for (var l : other.links()) if (l.pos().equals(pos)) belt = l;
        }
        if (!level.isClientSide) {
            int n = node.untie(belt);
            level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.BLOCKS, 0.8f, 0.8f);
            if (n > 0) give(level, pos, p, new ItemStack(Registry.DRIVE_BELT.get(), n));
        }
        return true;
    }

    /** The side to change (owner, 20 Dec: ends are hard to hit when they're out of reach): the one clicked if it's an end or a join
     *  between pipes, otherwise the end on a container nearest the click. */
    private static Direction end(Level level, BlockPos pos, Direction side, net.minecraft.world.phys.Vec3 hit) {
        if (container(level, pos, side) || level.getBlockState(pos.relative(side)).getBlock() instanceof ItemPipeBlock) return side;
        Direction best = side; double near = Double.MAX_VALUE;
        for (Direction d : Direction.values()) {
            if (!container(level, pos, d)) continue;
            double k = hit.distanceToSqr(net.minecraft.world.phys.Vec3.atCenterOf(pos).add(d.getStepX() * 0.5, d.getStepY() * 0.5, d.getStepZ() * 0.5));
            if (k < near) { near = k; best = d; }
        }
        return best;
    }
    private static boolean container(Level level, BlockPos pos, Direction d) {
        BlockPos at = pos.relative(d); var be = level.getBlockEntity(at);
        return !(level.getBlockState(at).getBlock() instanceof ItemPipeBlock) && be != null && com.aof.industry.pipe.PipeAccess.of(be, d.getOpposite()) != null;
    }

    private static void give(Level level, BlockPos pos, Player p, ItemStack s) {
        if (p != null && p.getAbilities().instabuild) return;
        if (p == null || !p.getInventory().add(s)) Block.popResource(level, pos, s);
    }

    /** An end goes Import, Output, off. A join between two pipes is just on or off, whichever of them was clicked. */
    private static void turn(Level level, BlockPos pos, ItemPipeBlockEntity be, Direction side, Player p) {
        BlockPos next = pos.relative(side);
        SideMode now = be.mode(side), to;
        if (level.getBlockEntity(next) instanceof ItemPipeBlockEntity other) {
            boolean joined = ItemPipeBlock.link(level.getBlockState(pos), side) == Link.PIPE;
            to = joined ? SideMode.OFF : SideMode.IMPORT;
            if (!joined) other.setMode(side.getOpposite(), SideMode.IMPORT);
        } else to = now.next();
        be.setMode(side, to);
        level.playSound(null, pos, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5f, 1.4f + to.ordinal() * 0.15f);
        Component text = label(level, pos, side, to);
        if (p != null && text != null) p.displayClientMessage(text, true);
    }

    /** "Output: takes items out of the Chest", in the band's colour; null where there's nothing to say. */
    public static Component label(Level level, BlockPos pos, Direction side, SideMode m) {
        BlockPos at = pos.relative(side);
        if (level.getBlockState(at).getBlock() instanceof ItemPipeBlock)
            return Component.translatable(m == SideMode.OFF ? "message.aof_industry.pipe.apart" : "message.aof_industry.pipe.joined");
        if (level.getBlockEntity(at) == null || com.aof.industry.pipe.PipeAccess.of(level.getBlockEntity(at), side.getOpposite()) == null) return null;
        int rgb = m == SideMode.OUTPUT ? FaceMode.OUT.rgb : m == SideMode.IMPORT ? FaceMode.IN.rgb : FaceMode.CLOSED.rgb;
        return Component.translatable("message.aof_industry.pipe." + m.key(), level.getBlockState(at).getBlock().getName()).withStyle(s -> s.withColor(rgb));
    }
}
