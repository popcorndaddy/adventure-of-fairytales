package com.aof.industry.belt;

import com.aof.industry.ServerConfig;
import com.aof.industry.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import com.aof.industry.wheel.WaterWheelBlockEntity;
import com.aof.industry.turning.ShaftBlock;
import com.aof.industry.turning.ShaftBlockEntity;
import com.aof.industry.turning.TurnNode;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** The rules for Drive Belts: what they can join, how far they reach, where they run and what a wheel is turning. */
public final class Belts {
    private Belts() {}
    /** From the middle of a block to a pulley standing off it: half a block and 4 pixels. Pulleys side by side are 5 pixels apart (they're 4 wide). */
    private static final double REACH = 0.75;
    public static final double STEP = 5 / 16.0, RADIUS = 3 / 16.0;
    /** A post's first pulley is this high; belts going a different way get their own fork above it. */
    public static final double FORK = 14 / 16.0, TIER = 1;
    public static final int POST_LINKS = 4, MAX_NODES = 256;

    /** One end of a belt: the block, and the face of it that was clicked. */
    public record End(BlockPos pos, Direction face) {}
    /** Where a belt runs. Both pulleys swivel to line up with it; {@code axle} is level and square to the belt. {@code out} is
     *  the way each pulley's arm points, or null on a post (it has its own). */
    public record Path(Vec3 from, Vec3 to, Direction fromOut, Direction toOut, Vec3 axle) { public double length() { return from.distanceTo(to); } }

    public static boolean machine(BlockGetter l, BlockPos p) { return l.getBlockEntity(p) instanceof MachineBlockEntity m && m.acceptsRotation(); }
    /** Whether there's something on this face for a pulley to bolt on (wheels and posts have their own). */
    public static boolean grips(BlockGetter l, End e) { return !(l.getBlockEntity(e.pos) instanceof MachineBlockEntity m) || m.takesBelt(e.face); }
    public static boolean node(BlockGetter l, BlockPos p) { return l.getBlockEntity(p) instanceof BeltNode && (!(l.getBlockState(p).getBlock() instanceof BeltPostBlock) || l.getBlockState(p).getValue(BeltPostBlock.HEAD)); }
    public static boolean canTie(BlockGetter l, BlockPos p) { return node(l, p) || machine(l, p); }

    private static Vec3 middle(BlockGetter l, End e) {
        if (l.getBlockEntity(e.pos) instanceof WaterWheelBlockEntity || l.getBlockEntity(e.pos) instanceof TurnNode) return Vec3.atCenterOf(e.pos);
        if (node(l, e.pos)) return new Vec3(e.pos.getX() + 0.5, e.pos.getY() + FORK, e.pos.getZ() + 0.5);
        return Vec3.atCenterOf(e.pos).relative(e.face, REACH);
    }

    public static Path path(BlockGetter l, End a, End b) { return path(l, a, middle(l, b), b); }
    /** @param b null while the belt is still being pulled out, when it just runs to {@code to} */
    public static Path path(BlockGetter l, End a, Vec3 to, End b) {
        Vec3 from = middle(l, a), run = to.subtract(from), axle = axle(run);
        Direction ao = arm(l, a, run), bo = b == null ? null : arm(l, b, run.scale(-1));
        return new Path(from.add(shift(l, a, ao, axle, b)), b == null ? to : to.add(shift(l, b, bo, axle, a)), ao, bo, axle);
    }
    private static Direction arm(BlockGetter l, End e, Vec3 towards) {
        if (l.getBlockEntity(e.pos) instanceof WaterWheelBlockEntity t) {
            Direction f = t.front();
            return towards.dot(Vec3.atLowerCornerOf(f.getNormal())) >= 0 ? f : f.getOpposite();
        }
        if (l.getBlockEntity(e.pos) instanceof ShaftBlockEntity s && s.kind() != ShaftBlock.Kind.SHAFT) {      // off the end of a Gearbox or Flywheel that's free
            Vec3 x = axle(towards); Direction.Axis a = s.axis() != null ? s.axis() : Math.abs(x.x) > Math.abs(x.z) ? Direction.Axis.X : Direction.Axis.Z;
            if (a == Direction.Axis.Y) a = Direction.Axis.X;
            Direction d = Direction.fromAxisAndDirection(a, Direction.AxisDirection.POSITIVE);
            return l.getBlockState(e.pos.relative(d)).isAir() ? d : d.getOpposite();
        }
        return node(l, e.pos) ? null : e.face;
    }
    /** Several belts on one wheel or post sit side by side instead of inside each other. */
    private static Vec3 shift(BlockGetter l, End e, Direction arm, Vec3 axle, End other) {
        if (!(l.getBlockEntity(e.pos) instanceof BeltNode n)) return Vec3.ZERO;
        if (arm == null && n instanceof TurnNode) return Vec3.ZERO;                          // round the shaft itself
        if (other == null && arm == null) return Vec3.ZERO;                                  // still being pulled out: on the post's own fork
        int i = other == null ? -1 : n.indexOf(other.pos); if (i < 0) i = n.links().size();
        if (arm != null) return Vec3.atLowerCornerOf(arm.getNormal()).scale(REACH + i * STEP);
        // a post: belts running the same way share a fork, side by side; any others go on the next fork up
        List<Fork> forks = forks(l, e.pos, n, i >= n.links().size() ? (other == null ? axle : axle(l, e, other)) : null);
        for (int t = 0; t < forks.size(); t++) {
            int k = forks.get(t).belts.indexOf(i);
            if (k >= 0) return forks.get(t).axle.scale((k - (forks.get(t).belts.size() - 1) / 2.0) * STEP).add(0, t * TIER, 0);
        }
        return Vec3.ZERO;
    }

    /** One fork on a post: which way its axle points, and the belts on it (by their place in the post's list). */
    public record Fork(Vec3 axle, List<Integer> belts) {}
    public static List<Fork> forks(BlockGetter l, BlockPos post, BeltNode n, Vec3 extra) {
        List<Fork> out = new ArrayList<>(); End here = new End(post, Direction.UP); int count = n.links().size();
        for (int i = 0; i < count + (extra == null ? 0 : 1); i++) {
            Vec3 ax = i == count ? extra : axle(l, here, new End(n.links().get(i).pos(), n.links().get(i).face() == null ? Direction.UP : n.links().get(i).face()));
            Fork f = null;
            for (Fork g : out) if (Math.abs(g.axle.dot(ax)) > 0.978) { f = g; break; }      // within 12 degrees
            if (f == null) out.add(f = new Fork(ax, new ArrayList<>()));
            f.belts.add(i);
        }
        return out;
    }
    private static Vec3 axle(BlockGetter l, End a, End b) { return axle(middle(l, b).subtract(middle(l, a))); }
    private static Vec3 axle(Vec3 run) { Vec3 x = new Vec3(-run.z, 0, run.x); return x.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : x.normalize(); }

    /** How far the strand coming back hangs at its middle, in blocks: about 3 pixels over 5 blocks. */
    public static double hang(double length) { return Math.min(0.45, 0.03 * length + 0.006 * length * length); }
    /** Points along one strand, hanging as it does in game (slightly more, for the swing). */
    public static List<Vec3> strand(Path p, boolean lower, int steps) {
        Vec3 run = p.to.subtract(p.from), u = run.normalize(), n = p.axle.cross(u);
        if (n.y >= 0 == lower) n = n.scale(-1);
        List<Vec3> out = new ArrayList<>(); double h = hang(run.length()) * (lower ? 1.2 : 0.45);
        for (int i = 0; i <= steps; i++) { double t = i / (double) steps; out.add(p.from.add(run.scale(t)).add(n.scale(RADIUS + 0.5 / 16)).add(0, -4 * t * (1 - t) * h, 0)); }
        return out;
    }
    /** Steeper than this and a belt would rub on its post. */
    private static final double STEEPEST = Math.sin(Math.toRadians(35));

    /** Belts needed for a run of this length: one a block. */
    public static int cost(double length) { return Math.max(1, (int) Math.ceil(length - 0.5)); }
    public static double reach() { return ServerConfig.BELT_LENGTH.get() + 0.5; }

    private static boolean post(BlockGetter l, End e) { return l.getBlockEntity(e.pos) instanceof BeltPostBlockEntity; }
    /** Why these two can't be joined (the end of a message's key), or null when they can. */
    public static String problem(Level level, End a, End b) {
        if (a.pos.equals(b.pos)) return "same";
        if (!canTie(level, a.pos) || !canTie(level, b.pos)) return "gone";
        boolean na = node(level, a.pos), nb = node(level, b.pos);
        if (!na && !nb) return "two_machines";
        for (End e : new End[]{a, b}) if (!grips(level, e)) return "no_grip";
        for (End e : new End[]{a, b}) if (!node(level, e.pos) && tiedTo(level, e.pos, null) != null) return "has_belt";
        for (End e : new End[]{a, b}) if (level.getBlockEntity(e.pos) instanceof BeltPostBlockEntity p && p.links().size() >= POST_LINKS) return "post_full";
        Net x = na ? net(level, a.pos) : null, y = nb ? net(level, b.pos) : null;
        if (x != null && y != null && x.nodes.contains(b.pos)) return "loop";
        for (End[] e : new End[][]{{a, b}, {b, a}}) if (level.getBlockEntity(e[0].pos) instanceof TurnNode t) {
            if (!t.links().isEmpty() && !(t instanceof ShaftBlockEntity g && g.kind() == ShaftBlock.Kind.GEARBOX)) return "shaft_full";
            Vec3 ax = axle(middle(level, e[1]).subtract(middle(level, e[0])));
            if (t.axis() == Direction.Axis.Y || t.axis() != null && Math.abs(t.axis() == Direction.Axis.X ? ax.x : ax.z) < 0.9) return "shaft_way";
        }
        for (End[] e : new End[][]{{a, b}, {b, a}}) if (endTaken(level, e[0], e[1])) return "wheel_end";
        int wheels = (x == null ? 0 : x.wheels) + (y == null ? 0 : y.wheels), machines = (x == null ? 1 : x.machines.size()) + (y == null ? 1 : y.machines.size());
        if (wheels > 1) return "two_wheels";
        if (wheels == 1 && machines > ServerConfig.BELTS_PER_WHEEL.get()) return "wheel_full";
        Path path = path(level, a, b);
        if (path.length() > reach()) return "too_far";
        if ((post(level, a) || post(level, b)) && Math.abs(path.to.y - path.from.y) > path.length() * STEEPEST) return "too_steep";
        // both strands need a clear way, past the machine it's tied to as well
        for (boolean lower : new boolean[]{true, false}) {
            List<Vec3> line = strand(path, lower, 10);
            for (int i = 1; i < line.size(); i++) {
                BlockHitResult hit = level.clip(new ClipContext(line.get(i - 1), line.get(i), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
                if (hit.getType() != HitResult.Type.BLOCK) continue;
                BlockPos at = hit.getBlockPos();
                if (machine(level, at) && (at.equals(a.pos) || at.equals(b.pos))) return "wrong_side";
                if (!at.equals(a.pos) && !at.equals(b.pos)) return "blocked";
            }
        }
        return null;
    }

    /** Owner, 20 Dec: belts piled up on one wheel. Each end of a wheel's axle takes one belt. */
    private static boolean endTaken(Level l, End wheel, End other) {
        if (!(l.getBlockEntity(wheel.pos) instanceof WaterWheelBlockEntity w)) return false;
        Direction mine = arm(l, wheel, middle(l, other).subtract(middle(l, wheel)));
        for (BeltNode.Link k : w.links()) {
            End o = new End(k.pos(), k.face() == null ? Direction.UP : k.face());
            if (arm(l, wheel, middle(l, o).subtract(middle(l, wheel))) == mine) return true;
        }
        return false;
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

    /** Whether a shaft can run into this side of a turning part. */
    private static boolean joins(BeltNode n, Direction d) {
        return n instanceof TurnNode t ? t.connects(d) : n instanceof WaterWheelBlockEntity w && d.getAxis() == w.front().getAxis();
    }
    /** Everything joined by belts and shafts to the wheel or post at {@code start}. */
    public static final class Net { public final Set<BlockPos> nodes = new LinkedHashSet<>(); public final Set<End> machines = new LinkedHashSet<>(); public int wheels;
        /** What Void Links on this line lead to, in any dimension. */
        public final List<Far> far = new java.util.ArrayList<>();
        public boolean idle() { return machines.isEmpty() && far.stream().allMatch(f -> f.net.machines.isEmpty()); }
    }
    public record Far(Level level, Net net) {}
    public static Net net(Level level, BlockPos start) {
        Net n = walk(level, start);
        for (BlockPos p : n.nodes) for (var link : com.aof.industry.voidlink.VoidLinkBlockEntity.on(level, p)) {
            if (!(level.getBlockEntity(p) instanceof BeltNode b) || b instanceof TurnNode t && !t.connects(link.facing())) continue;
            var o = link.other(); if (o == null) continue;
            BlockPos at = o.host(); Level l = o.getLevel(); if (!l.isLoaded(at) || l == level && n.nodes.contains(at)) continue;
            if (l.getBlockEntity(at) instanceof BeltNode f && (!(f instanceof TurnNode t) || t.connects(o.facing()))) n.far.add(new Far(l, walk(l, at)));
            else if (l.getBlockEntity(at) instanceof MachineBlockEntity m && m.takesBelt(o.facing())) { Net one = new Net(); one.machines.add(new End(at, o.facing())); n.far.add(new Far(l, one)); }
        }
        return n;
    }
    private static Net walk(Level level, BlockPos start) {
        Net n = new Net(); ArrayDeque<BlockPos> q = new ArrayDeque<>(); Set<BlockPos> seen = new HashSet<>();
        java.util.Map<BlockPos, Double> used = new java.util.HashMap<>();             // how much of a line's length is used up (1 = all of it)
        q.add(start); seen.add(start);
        while (!q.isEmpty() && n.nodes.size() < MAX_NODES) {
            BlockPos p = q.poll();
            if (!level.isLoaded(p) || !(level.getBlockEntity(p) instanceof BeltNode b)) continue;
            double run = used.getOrDefault(p, 0.0);
            if (b instanceof ShaftBlockEntity s && s.kind() == ShaftBlock.Kind.SHAFT && !p.equals(start)) run += 1.0 / (level.getBlockState(p).is(com.aof.industry.Registry.IRON_SHAFT.get()) ? ServerConfig.SHAFT_IRON.get() : ServerConfig.SHAFT_WOOD.get());
            if (run > 1.0001) continue;                                                   // too long a line: this shaft stays still
            n.nodes.add(p); if (b instanceof WaterWheelBlockEntity) n.wheels++;
            // shafts, gearboxes and wheels that meet end to end turn together; a machine joins where its bearing is
            for (Direction d : Direction.values()) {
                if (!joins(b, d)) continue;
                BlockPos at = p.relative(d);
                if (!level.isLoaded(at)) continue;
                BlockEntity be = level.getBlockEntity(at);
                if (be instanceof BeltNode o && joins(o, d.getOpposite())) { if (seen.add(at)) { used.put(at, run); q.add(at); } }
                else if (b instanceof TurnNode && be instanceof MachineBlockEntity m && m.takesShaft(d.getOpposite())) n.machines.add(new End(at, d.getOpposite()));
            }
            for (BeltNode.Link l : b.links()) if (l.face() != null) n.machines.add(new End(l.pos(), l.face())); else if (seen.add(l.pos())) q.add(l.pos());
        }
        return n;
    }
}
