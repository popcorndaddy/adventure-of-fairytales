package com.aof.industry.crank;

import com.aof.industry.Registry;
import com.aof.industry.anim.CrankMotion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Only for the client's animation: the arm's angle and speed, and when it was last used. Nothing is saved. */
public class HandCrankBlockEntity extends BlockEntity {
    public double angle, prevAngle, speed;
    public long lastUse = Long.MIN_VALUE / 2;

    public HandCrankBlockEntity(BlockPos pos, BlockState state) { super(Registry.HAND_CRANK_BE.get(), pos, state); }

    @Override public boolean triggerEvent(int id, int param) {
        if (id != 1) return super.triggerEvent(id, param);
        if (level != null && level.isClientSide) lastUse = level.getGameTime();
        return true;
    }

    /** Client tick: speed up while held, coast down after, and turn. */
    public static void clientTick(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, HandCrankBlockEntity be) {
        be.prevAngle = be.angle;
        be.speed = CrankMotion.next(be.speed, CrankMotion.held(level.getGameTime() - be.lastUse));
        be.angle = (be.angle + be.speed) % 360;
        if (be.angle < be.prevAngle) be.prevAngle -= 360;          // keep the in-between frames on the short way round
    }
}
