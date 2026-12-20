package com.aof.industry.belt;

import com.aof.industry.ServerConfig;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.wheel.WaterWheelBlock;
import com.aof.industry.wheel.WaterWheelBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Set;

/** The rules for Drive Belts: what they can join, how far they reach, where they run and what a wheel is turning. */
public final class Belts {
    private Belts() {}
    /** From the middle of a block to a pulley standing off it: half a block and 4 pixels. Pulleys side by side: 3.5 pixels. */
    private static final double REACH = 0.75, STEP = 3.5 / 16;
    public static final int POST_LINKS = 4, MAX_NODES = 32;

    /** One end of a belt: the block, and the face of it that was clicked. */
    public record End(BlockPos pos, Direction face) {}
    /** Where a belt runs. Both pulleys swivel to line up with it; {@code axle} is level and square to the belt. {@code out} is
     *  the way each pulley's arm points, or null on a post (it has its own). */
    public record Path(Vec3 from, Vec3 to, Direction fromOut, Direction toOut, Vec3 axle) { public double length() { return from.distanceTo(to); } }

    public static boolean machine(BlockGetter l, BlockPos p) { return l.getBlockEntity(p) instanceof MachineBlockEntity m && m.acceptsRotation(); }
    public static boolean node(BlockGetter l, BlockPos p) { return l.getBlockEntity(p) instanceof BeltNode && (!(l.getBlockState(p).getBlock() instanceof BeltPostBlock) || l.getBlockState(p).getValue(BeltPostBlock.HEAD)); }
    public static boolean canTie(BlockGetter l, BlockPos p) { return node(l, p) || machine(l, p); }

    private static Vec3 middle(BlockGetter l, End e) {
        if (l.getBlockEntity(e.pos) instanceof WaterWheelBlockEntity) return Vec3.atCenterOf(e.pos);
        if (node(l, e.pos)) return new Vec3(e.pos.getX() + 0.5, e.pos.getY() + 12.5 / 16, e.pos.getZ() + 0.5);
        return Vec3.atCenterOf(e.pos).relative(e.face, REACH);
    }

    public static Path path(BlockGetter l, End a, End b) { return path(l, a, middle(l, b), b); }
    /** @param b null while the belt is still being pulled out, when it just runs to {@code to} */
    public static Path path(BlockGetter l, End a, Vec3 to, End b) {
        Vec3 from = middle(l, a), run = to.subtract(from), axle = new Vec3(-run.z, 0, run.x);
        axle = axle.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : axle.normalize();
        Direction ao = arm(l, a, run), bo = b == null ? null : arm(l, b, run.scale(-1));
        return new Path(from.add(shift(l, a, ao, axle, b)), b == null ? to : to.add(shift(l, b, bo, axle, a)), ao, bo, axle);
    }
    private static Direction arm(BlockGetter l, End e, Vec3 towards) {
        if (l.getBlockEntity(e.pos) instanceof WaterWheelBlockEntity) {
            Direction f = l.getBlockState(e.pos).getValue(WaterWheelBlock.FACING);
            return towards.dot(Vec3.atLowerCornerOf(f.getNormal())) >= 0 ? f : f.getOpposite();
        }
        return node(l, e.pos) ? null : e.face;
    }
    /** Several belts on one wheel or post sit side by side instead of inside each other. */
    private static Vec3 shift(BlockGetter l, End e, Direction arm, Vec3 axle, End other) {
        if (!(l.getBlockEntity(e.pos) instanceof BeltNode n)) return Vec3.ZERO;
        int i = other == null ? -1 : n.indexOf(other.pos); if (i < 0) i = n.links().size();
        if (arm != null) return Vec3.atLowerCornerOf(arm.getNormal()).scale(REACH + i * STEP);
        int[] slot = {0, 1, -1, 2};
        return axle.scale(slot[Math.min(i, 3)] * STEP);
    }

    /** Belts needed for a run of this length: one a block. */
    public static int cost(double length) { return Math.max(1, (int) Math.ceil(length - 0.5)); }
    public static double reach() { return ServerConfig.BELT_LENGTH.get() + 0.5; }

    /** Why these two can't be joined (the end of a message's key), or null when they can. */
    public static String problem(Level level, End a, End b) {
        if (a.pos.equals(b.pos)) return "same";
        if (!canTie(level, a.pos) || !canTie(level, b.pos)) return "gone";
        boolean na = node(level, a.pos), nb = node(level, b.pos);
        if (!na && !nb) return "two_machines";
        for (End e : new End[]{a, b}) if (!node(level, e.pos) && tiedTo(level, e.pos, null) != null) return "has_belt";
        for (End e : new End[]{a, b}) if (level.getBlockEntity(e.pos) instanceof BeltPostBlockEntity p && p.links().size() >= POST_LINKS) return "post_full";
        Net x = na ? net(level, a.pos) : null, y = nb ? net(level, b.pos) : null;
        if (x != null && y != null && x.nodes.contains(b.pos)) return "loop";
        int wheels = (x == null ? 0 : x.wheels) + (y == null ? 0 : y.wheels), machines = (x == null ? 1 : x.machines.size()) + (y == null ? 1 : y.machines.size());
        if (wheels > 1) return "two_wheels";
        if (wheels == 1 && machines > ServerConfig.BELTS_PER_WHEEL.get()) return "wheel_full";
        Path path = path(level, a, b);
        if (path.length() > reach()) return "too_far";
        BlockHitResult hit = level.clip(new ClipContext(path.from, path.to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
        if (hit.getType() == HitResult.Type.BLOCK && !hit.getBlockPos().equals(a.pos) && !hit.getBlockPos().equals(b.pos)) return "blocked";
        return null;
    }

    /** Join two ends that {@link #problem} has nothing against. */
    public static void tie(Level level, End a, End b, int cost) {
        if (!(level.getBlockEntity(a.pos) instanceof BeltNode)) { End t = a; a = b; b = t; }
        boolean two = level.getBlockEntity(b.pos) instanceof BeltNode;
        ((BeltNode) level.getBlockEntity(a.pos)).tie(new BeltNode.Link(b.pos.immutable(), two ? null : b.face, cost, true));
        if (two) ((BeltNode) level.getBlockEntity(b.pos)).tie(new BeltNode.Link(a.pos.immutable(), null, 0, false));
    }

    /** The wheel or post whose belt is on {@code face} of this machine (any face when null), or null. */
    public static BeltNode tiedTo(Level level, BlockPos machine, Direction face) {
        int r = ServerConfig.BELT_LENGTH.get() + 2;
        for (int x = machine.getX() - r >> 4; x <= machine.getX() + r >> 4; x++) for (int z = machine.getZ() - r >> 4; z <= machine.getZ() + r >> 4; z++) {
            if (!level.hasChunk(x, z)) continue;
            for (BlockEntity be : level.getChunk(x, z).getBlockEntities().values())
                if (be instanceof BeltNode n && n.links().stream().anyMatch(k -> k.face() != null && k.pos().equals(machine) && (face == null || k.face() == face))) return n;
        }
        return null;
    }

    /** Everything joined by belts to the wheel or post at {@code start}. */
    public static final class Net { public final Set<BlockPos> nodes = new LinkedHashSet<>(); public final Set<End> machines = new LinkedHashSet<>(); public int wheels; }
    public static Net net(Level level, BlockPos start) {
        Net n = new Net(); ArrayDeque<BlockPos> q = new ArrayDeque<>(); Set<BlockPos> seen = new HashSet<>();
        q.add(start); seen.add(start);
        while (!q.isEmpty() && n.nodes.size() < MAX_NODES) {
            BlockPos p = q.poll();
            if (!level.isLoaded(p) || !(level.getBlockEntity(p) instanceof BeltNode b)) continue;
            n.nodes.add(p); if (b instanceof WaterWheelBlockEntity) n.wheels++;
            for (BeltNode.Link l : b.links()) if (l.face() != null) n.machines.add(new End(l.pos(), l.face())); else if (seen.add(l.pos())) q.add(l.pos());
        }
        return n;
    }
}
