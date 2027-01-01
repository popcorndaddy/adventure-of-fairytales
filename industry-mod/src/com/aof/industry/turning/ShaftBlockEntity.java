package com.aof.industry.turning;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.belt.Belts;
import com.aof.industry.heat.EmberBoilerBlockEntity;
import com.aof.industry.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Every turning part's block entity. A Flywheel on the back of an Emberforge powers its line while the fire has fuel, and only
 *  while a machine on the line has something to do, so nothing is wasted. */
public final class ShaftBlockEntity extends TurnNode {
    public ShaftBlockEntity(BlockPos p, BlockState s) { super(Registry.SHAFT_BE.get(), p, s); }
    public ShaftBlock.Kind kind() { return ((ShaftBlock) getBlockState().getBlock()).kind; }
    @Override public Direction.Axis axis() { return kind() == ShaftBlock.Kind.GEARBOX ? null : getBlockState().getValue(ShaftBlock.AXIS); }
    @Override public boolean connects(Direction d) { Direction.Axis a = axis(); return a == null || d.getAxis() == a; }

    /** The Emberforge this Flywheel is bolted to, or null. */
    public EmberBoilerBlockEntity forge() {
        if (kind() != ShaftBlock.Kind.FLYWHEEL || level == null) return null;
        for (Direction d : Direction.values())
            if (connects(d) && level.isLoaded(worldPosition.relative(d)) && level.getBlockEntity(worldPosition.relative(d)) instanceof EmberBoilerBlockEntity f && f.takesFlywheel(d.getOpposite())) return f;
        return null;
    }
    @Override protected void power(Level level) {
        EmberBoilerBlockEntity f = forge();
        if (f == null || !ServerConfig.ROTATION.get()) return;
        Belts.Net net = Belts.net(level, worldPosition); boolean wanted = wants(level, net);
        for (Belts.Far x : net.far) wanted |= wants(x.level(), x.net());
        if (wanted && f.spin(12)) drive(level, net, worldPosition, 12, ServerConfig.ENGINE_SPEED.get(), false, ServerConfig.MACHINES_PER_FLYWHEEL.get());
    }
    private static boolean wants(Level level, Belts.Net net) {
        for (Belts.End e : net.machines)
            if (level.isLoaded(e.pos()) && level.getBlockEntity(e.pos()) instanceof MachineBlockEntity m && m.canTurnFrom(e.face()) && m.wantsTurning()) return true;
        return false;
    }
}
