package com.aof.industry.turning;

import com.aof.industry.ServerConfig;
import com.aof.industry.anim.TurnMotion;
import com.aof.industry.belt.BeltNode;
import com.aof.industry.belt.Belts;
import com.aof.industry.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A part of a turning line: a shaft, a Gearbox or a Flywheel. Parts that meet end to end turn together, and Drive Belts hook
 * onto them like they do onto a Water Wheel. Whatever powers the line (a wheel, a crank or an Emberforge's Flywheel) walks it
 * with {@link Belts#net} and tells each part it's being turned.
 */
public abstract class TurnNode extends BeltNode {
    private boolean turning; private long seen; private int check;
    /** Client only: when it last started or stopped. */
    private long since = Long.MIN_VALUE / 4;

    protected TurnNode(BlockEntityType<?> t, BlockPos p, BlockState s) { super(t, p, s); }
    /** Whether another part, or a machine, joins it on this side. */
    public abstract boolean connects(Direction d);
    /** The way its axle runs, or null when it turns every way (a Gearbox). */
    public abstract Direction.Axis axis();
    public boolean turning() { return turning; }

    public void turned() {
        seen = level.getGameTime();
        if (!turning) { turning = true; linksChanged(); }
    }
    public static void serverTick(Level level, BlockPos pos, BlockState state, TurnNode n) {
        if (--n.check > 0) return;
        n.check = 10;
        if (!n.links.isEmpty()) n.checkEnds();
        if (n.turning && level.getGameTime() - n.seen > 15) { n.turning = false; n.linksChanged(); }
        n.power(level);
    }
    /** Overridden by what powers a line. */
    protected void power(Level level) {}

    public double angle(float pt) { return level == null ? 0 : TurnMotion.angle(level.getGameTime() + (double) pt, since, turning); }
    public double speed(float pt) { return level == null ? 0 : TurnMotion.speed(level.getGameTime() + (double) pt, since, turning); }

    /** Turns everything in {@code net}: its parts, and up to {@code most} machines through the faces they're joined by. */
    public static void drive(Level level, Belts.Net net, BlockPos by, int ticks, double speed, boolean hand, int most) {
        int n = line(level, net, by, ticks, speed, hand, most);
        for (Belts.Far f : net.far) n += line(f.level(), f.net(), by, ticks, speed, hand, most - n);
    }
    private static int line(Level level, Belts.Net net, BlockPos by, int ticks, double speed, boolean hand, int most) {
        for (BlockPos p : net.nodes) {
            var be = level.getBlockEntity(p);
            if (be instanceof TurnNode n) n.turned();
            else if (be instanceof com.aof.industry.belt.BeltPostBlockEntity post) post.turnedBy(by);
        }
        int n = 0;
        if (most > 0) for (Belts.End e : net.machines)
            if (level.isLoaded(e.pos()) && level.getBlockEntity(e.pos()) instanceof MachineBlockEntity m && (hand ? m.turnByHand(e.face(), ticks) : m.turn(e.face(), ticks, speed)) && ++n >= most) break;
        return n;
    }
    /** A Hand Crank on a shaft, Gearbox or Flywheel turns the whole line. Returns whether it turned a machine. */
    public boolean crank(int ticks) {
        Belts.Net net = Belts.net(level, worldPosition);
        drive(level, net, worldPosition, ticks, ServerConfig.ROTATION_SPEED.get(), true, 1);
        return !net.idle();
    }

    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); if (turning) t.putBoolean("Turning", true); }
    @Override public void load(CompoundTag t) {
        super.load(t); boolean now = t.getBoolean("Turning");
        if (now != turning && level != null) since = level.getGameTime();
        turning = now;
    }
}
