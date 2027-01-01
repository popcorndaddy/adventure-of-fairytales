package com.aof.industry.wheel;

import com.aof.industry.ServerConfig;

import com.aof.industry.Registry;
import com.aof.industry.anim.WheelMotion;
import com.aof.industry.belt.Belts;
import com.aof.industry.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** The wheel and its Drive Belts. Both sides read the water themselves, so only the
 *  belts are saved and sent. The wheel turns every machine its belts lead to, through any Belt Posts. */
public class WaterWheelBlockEntity extends com.aof.industry.belt.BeltNode {
    private int check, turn;
    /** 1 in running water, less in still water (owner, 20 Dec: a pond should turn it too). */
    private double water = 1;
    /** Client only: the wheel's angle and speed, in degrees. The angle keeps counting, so belts geared to it never jump. */
    public double angle, prevAngle, speed;

    public WaterWheelBlockEntity(BlockPos pos, BlockState state) { super(Registry.WATER_WHEEL_BE.get(), pos, state); }

    /** The end nearest whoever placed it; its axle runs front to back. */
    public Direction front() { return getBlockState().getValue(WaterWheelBlock.FACING); }

    /** 1 clockwise, -1 the other way (seen from in front), 0 when no moving water reaches it. */
    private static int readWater(Level level, BlockPos pos, Direction out) {
        Direction right = out.getCounterClockWise();          // the viewer's right, looking at the front
        List<WheelMotion.Water> round = new ArrayList<>(4);
        for (Direction d : new Direction[]{Direction.UP, Direction.DOWN, right, right.getOpposite()}) {
            BlockPos at = pos.relative(d);
            if (!level.isLoaded(at)) continue;
            FluidState f = level.getFluidState(at);
            if (!f.is(FluidTags.WATER)) continue;
            Vec3 flow = f.getFlow(level, at);
            double r = flow.x * right.getStepX() + flow.z * right.getStepZ();
            double u = f.hasProperty(FlowingFluid.FALLING) && f.getValue(FlowingFluid.FALLING) ? -1 : 0;
            round.add(new WheelMotion.Water(d == right ? 1 : d == right.getOpposite() ? -1 : 0, d.getStepY(), r, u));
        }
        return WheelMotion.turn(round);
    }

    private static boolean wet(Level level, BlockPos pos) {
        for (Direction d : Direction.values()) if (level.isLoaded(pos.relative(d)) && level.getFluidState(pos.relative(d)).is(FluidTags.WATER)) return true;
        return false;
    }
    private void look(Level level, BlockPos pos, BlockState state) {
        if (--check > 0) return;
        check = WheelMotion.CHECK_TICKS;
        turn = readWater(level, pos, state.getValue(WaterWheelBlock.FACING)); water = 1;
        if (turn == 0 && wet(level, pos)) { turn = 1; water = ServerConfig.STILL_WATER.get(); }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WaterWheelBlockEntity be) {
        be.look(level, pos, state);
        if (be.check != WheelMotion.CHECK_TICKS) return;
        be.checkEnds();
        Direction f = be.front();
        if (be.links.isEmpty() && !(level.getBlockEntity(pos.relative(f)) instanceof com.aof.industry.turning.TurnNode) && !(level.getBlockEntity(pos.relative(f.getOpposite())) instanceof com.aof.industry.turning.TurnNode)) return;
        Belts.Net net = Belts.net(level, pos);
        if (be.turn != 0) com.aof.industry.turning.TurnNode.drive(level, net, pos, WheelMotion.POWER_TICKS, ServerConfig.ROTATION_SPEED.get() * be.water, false, ServerConfig.BELTS_PER_WHEEL.get());      // every machine it turns at full speed (walkthrough, 23 Dec)
        else for (BlockPos p : net.nodes) if (level.getBlockEntity(p) instanceof com.aof.industry.belt.BeltPostBlockEntity post) post.turnedBy(pos);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, WaterWheelBlockEntity be) {
        be.look(level, pos, state);
        be.prevAngle = be.angle;
        be.speed = WheelMotion.next(be.speed, be.angle, be.turn, be.water / Math.sqrt(Math.max(1, be.links.size())));
        be.angle += be.speed;
        // a paddle enters the water: a few drops off the rim, and now and then the sound of it
        double step = 360.0 / WheelMotion.PADDLES;
        if (be.turn == 0 || Math.floor(be.angle / step) == Math.floor(be.prevAngle / step)) return;
        Direction out = state.getValue(WaterWheelBlock.FACING), right = out.getCounterClockWise();
        for (int i = 0; i < 3; i++) {
            double side = be.turn * (0.35 + level.random.nextDouble() * 0.15), deep = (level.random.nextDouble() - 0.5) * 0.4;
            level.addParticle(ParticleTypes.SPLASH, pos.getX() + 0.5 - right.getStepX() * side + out.getStepX() * deep,
                    pos.getY() + 0.1, pos.getZ() + 0.5 - right.getStepZ() * side + out.getStepZ() * deep,
                    -right.getStepX() * be.turn * 0.1, 0.1, -right.getStepZ() * be.turn * 0.1);
        }
        if (level.random.nextInt(6) == 0)
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.3, pos.getZ() + 0.5, SoundEvents.WATER_AMBIENT, SoundSource.BLOCKS,
                    0.25f, 0.9f + level.random.nextFloat() * 0.2f, false);
    }
}
