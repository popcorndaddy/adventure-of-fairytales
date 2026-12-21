package com.aof.industry.conveyor;

import static com.aof.industry.conveyor.BeltPath.*;

import com.aof.industry.pipe.PipeAccess;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.items.IItemHandler;

/**
 * How a belt shapes itself to the belts around it. Only where belts stand, which way each runs and which stand upright are the
 * player's choice; everything else follows from that, so both sides of the game always agree.
 * A belt with the next one a block higher slopes up to it, one a block lower slopes down; a side belt leading away makes a split; a
 * side belt leading in joins. Only a level belt turns, splits or joins.
 */
public final class ConveyorRules {
    private ConveyorRules() {}
    /** Where a way out leads. {@code side}: as seen riding this belt; {@code move}: the way an item is going as it arrives. */
    public record Exit(BlockPos pos, int side, Direction move) {}
    private enum Form { FLAT, UP, DOWN, FOOT, LAND, STANDING }

    public static boolean belt(BlockGetter l, BlockPos p) { return l.getBlockState(p).getBlock() instanceof ConveyorBlock; }
    private static Direction facing(BlockGetter l, BlockPos p) { return l.getBlockState(p).getValue(ConveyorBlock.FACING); }
    private static int climb(BlockGetter l, BlockPos p) { return BeltPath.climb(l.getBlockState(p).getValue(ConveyorBlock.SHAPE)); }
    public static Direction side(Direction facing, int side) { return side == AHEAD ? facing : side == LEFT ? facing.getCounterClockWise() : side == RIGHT ? facing.getClockWise() : facing.getOpposite(); }
    public static int side(Direction facing, Direction d) { return d == facing ? AHEAD : d == facing.getOpposite() ? BACK : d == facing.getCounterClockWise() ? LEFT : RIGHT; }

    private static Form form(BlockGetter l, BlockPos p) {
        if (climb(l, p) != 0) return Form.STANDING;
        Direction f = facing(l, p); BlockPos up = p.above();
        if (belt(l, up) && climb(l, up) != 0 && facing(l, up) == f) return climb(l, up) > 0 ? Form.FOOT : Form.LAND;
        return slopesUp(l, p) ? Form.UP : slopesDown(l, p) ? Form.DOWN : Form.FLAT;
    }
    private static boolean slopesUp(BlockGetter l, BlockPos p) {
        if (!belt(l, p) || climb(l, p) != 0) return false;
        Direction f = facing(l, p); BlockPos next = p.relative(f).above(), up = p.above();
        return belt(l, next) && climb(l, next) == 0 && !belt(l, up) && !belt(l, p.relative(f)) && !l.getBlockState(up).isCollisionShapeFullBlock(l, up) && accepts(l, next, f);
    }
    private static boolean slopesDown(BlockGetter l, BlockPos p) {
        if (!belt(l, p) || climb(l, p) != 0) return false;
        Direction f = facing(l, p); BlockPos up = p.above(), from = up.relative(f, -1), back = p.relative(f, -1);
        if (!belt(l, from) || climb(l, from) < 0 || facing(l, from) != f || belt(l, up) || l.getBlockState(up).isCollisionShapeFullBlock(l, up)) return false;
        if (climb(l, from) > 0 && belt(l, from.above()) && climb(l, from.above()) > 0) return false;                                       // it's still on its way up
        return !belt(l, back) && !belt(l, up.relative(f)) ;
    }
    /** Whether an item going {@code d} can ride onto the belt at {@code t}, on the level. */
    private static boolean accepts(BlockGetter l, BlockPos t, Direction d) {
        if (!belt(l, t)) return false;
        Direction f = facing(l, t);
        if (f == d.getOpposite()) return false;
        Form form = form(l, t);
        return switch (form) {
            case FLAT -> true;
            case UP, FOOT -> d == f;
            case STANDING -> d == f && climb(l, t) < 0 && !(belt(l, t.above()) && climb(l, t.above()) < 0);
            default -> false;
        };
    }
    private static BlockPos forward(BlockGetter l, BlockPos p, Direction f) {
        BlockPos a = p.relative(f);
        if (accepts(l, a, f)) return a;
        return !belt(l, a) && slopesDown(l, a.below()) && facing(l, a.below()) == f ? a.below() : null;
    }

    /** Every belt this one leads to. Empty: the line ends here. */
    public static List<Exit> exits(BlockGetter l, BlockPos p) {
        List<Exit> out = new ArrayList<>(3);
        if (!belt(l, p)) return out;
        Direction f = facing(l, p); Form form = form(l, p); int c = climb(l, p);
        if (form == Form.UP) { out.add(new Exit(p.relative(f).above(), AHEAD, f)); return out; }
        if (form == Form.FOOT || c > 0 && belt(l, p.above()) && climb(l, p.above()) > 0) { out.add(new Exit(p.above(), AHEAD, Direction.UP)); return out; }
        if (c < 0) { BlockPos b = p.below(); if (belt(l, b) && (climb(l, b) < 0 || climb(l, b) == 0 && facing(l, b) == f)) out.add(new Exit(b, AHEAD, Direction.DOWN)); return out; }
        BlockPos a = forward(l, p, f);
        if (a != null) out.add(new Exit(a, AHEAD, f));
        if (form == Form.FLAT) for (int s = LEFT; s <= RIGHT; s++) {
            Direction d = side(f, s); BlockPos t = p.relative(d);
            if (belt(l, t) && climb(l, t) == 0 && facing(l, t) == d && accepts(l, t, d)) out.add(new Exit(t, s, d));
        }
        return out;
    }
    private static boolean leads(BlockGetter l, BlockPos from, BlockPos to) { for (Exit e : exits(l, from)) if (e.pos.equals(to)) return true; return false; }
    /** The belt that feeds in from this side, or null. */
    public static BlockPos feeder(BlockGetter l, BlockPos p, int side) {
        BlockPos m = p.relative(side(facing(l, p), side));
        if (belt(l, m) && leads(l, m, p)) return m;
        BlockPos b = m.below();
        return belt(l, b) && slopesUp(l, b) && leads(l, b, p) ? b : null;
    }

    public static int shape(BlockGetter l, BlockPos p) {
        int c = climb(l, p); Direction f = facing(l, p);
        if (c != 0) { boolean more = belt(l, p.above()) && climb(l, p.above()) == c; return c > 0 ? more ? RISE : HEAD : more ? FALL : DROP; }
        switch (form(l, p)) {
            case FOOT: return FOOT;
            case LAND: return LAND;
            case UP: { BlockPos prev = p.relative(f, -1).below(); return SLOPE_UP + (belt(l, prev) && facing(l, prev) == f && slopesUp(l, prev) ? 0 : 1) + (slopesUp(l, p.relative(f).above()) && facing(l, p.relative(f).above()) == f ? 0 : 2); }
            case DOWN: { BlockPos prev = p.relative(f, -1).above(), next = p.relative(f).below(); return SLOPE_DOWN + (slopesDown(l, prev) ? 0 : 1) + (!belt(l, p.relative(f)) && slopesDown(l, next) && facing(l, next) == f ? 0 : 2); }
            default:
        }
        int in = 0, out = 0;
        for (Exit e : exits(l, p)) out |= e.side == AHEAD ? 1 : 1 << e.side;
        for (int s = BACK; s <= RIGHT; s++) if (feeder(l, p, s) != null) in |= 1 << s;
        return flatShape(in, out);
    }
    /** The state this belt should have where it stands. */
    public static BlockState fit(BlockGetter l, BlockPos p) {
        BlockState s = l.getBlockState(p); int k = shape(l, p);
        return s.setValue(ConveyorBlock.SHAPE, k).setValue(ConveyorBlock.FEET, flat(k) && l.getBlockState(p.below()).isFaceSturdy(l, p.below(), Direction.UP));
    }
    /** A belt here came, went or turned: every belt close enough to care takes its new shape. */
    public static void refresh(Level l, BlockPos at) {
        for (int pass = 0; pass < 2; pass++)
            for (BlockPos q : BlockPos.betweenClosed(at.offset(-2, -2, -2), at.offset(2, 2, 2))) {
                if (!l.isLoaded(q) || !belt(l, q)) continue;
                BlockState was = l.getBlockState(q), now = fit(l, q);
                if (was != now) l.setBlock(q.immutable(), now, 2 | 16);
            }
    }

    /** What stands at the end of the line: the container it runs into, or the one it drops onto. */
    public static IItemHandler end(Level l, BlockPos p) {
        Direction f = facing(l, p); int s = l.getBlockState(p).getValue(ConveyorBlock.SHAPE);
        if (BeltPath.climb(s) < 0) return open(l, p.below(), Direction.UP);
        BlockPos a = p.relative(f); IItemHandler h = open(l, a, f.getOpposite());
        return h != null || l.getBlockState(a).isCollisionShapeFullBlock(l, a) ? h : open(l, a.below(), Direction.UP);
    }
    /** Where the container at the end of this piece stands (the one {@link #end} gives), or null. */
    public static BlockPos endPos(Level l, BlockPos p) {
        Direction f = facing(l, p); int s = l.getBlockState(p).getValue(ConveyorBlock.SHAPE);
        if (BeltPath.climb(s) < 0) return open(l, p.below(), Direction.UP) != null ? p.below() : null;
        BlockPos a = p.relative(f);
        if (open(l, a, f.getOpposite()) != null) return a;
        return !l.getBlockState(a).isCollisionShapeFullBlock(l, a) && open(l, a.below(), Direction.UP) != null ? a.below() : null;
    }
    /** The containers a line of belt ends at, following every way it splits (up to {@code most} pieces). */
    public static java.util.List<BlockPos> lineEnds(Level l, BlockPos start, int most) {
        java.util.List<BlockPos> ends = new ArrayList<>(); java.util.Set<BlockPos> seen = new java.util.HashSet<>();
        java.util.ArrayDeque<BlockPos> q = new java.util.ArrayDeque<>(); q.add(start);
        while (!q.isEmpty() && seen.size() < most) {
            BlockPos p = q.poll();
            if (!l.isLoaded(p) || !belt(l, p) || !seen.add(p)) continue;
            List<Exit> ex = exits(l, p);
            if (ex.isEmpty()) { BlockPos e = endPos(l, p); if (e != null && !ends.contains(e)) ends.add(e); }
            for (Exit x : ex) q.add(x.pos());
        }
        return ends;
    }
    /** A level belt whose line ends here (nothing to ride on to). */
    public static boolean levelEnd(BlockGetter l, BlockPos p) { return exits(l, p).isEmpty(); }
    /** A belt nothing feeds. */
    public static boolean startsHere(BlockGetter l, BlockPos p) { for (int s = BACK; s <= RIGHT; s++) if (feeder(l, p, s) != null) return false; return true; }
    /** A belt that slopes up into the block above-ahead (placing on it must not stand a belt up). */
    public static boolean slopesUpTo(BlockGetter l, BlockPos p) { return slopesUp(l, p); }

    /** The belt at {@code p} runs (or drops) straight into {@code to}. */
    public static boolean runsInto(BlockGetter l, BlockPos p, BlockPos to) {
        if (!belt(l, p)) return false;
        int c = climb(l, p);
        return c < 0 ? to.equals(p.below()) : to.equals(p.relative(facing(l, p))) && !(belt(l, p.above()) && climb(l, p.above()) != 0);
    }
    /** Where a pipe may put things on a belt without being told to: at its start, or from above. Not all along its side. */
    public static boolean feeds(BlockGetter l, BlockPos p, BlockPos from) { return from.equals(p.above()) || from.equals(p.relative(facing(l, p), -1)); }

    private static IItemHandler open(Level l, BlockPos p, Direction side) {
        if (!l.isLoaded(p)) return null;
        BlockEntity be = l.getBlockEntity(p);
        return be == null || be instanceof ConveyorBlockEntity ? null : PipeAccess.of(be, side);
    }
}
