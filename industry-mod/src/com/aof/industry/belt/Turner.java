package com.aof.industry.belt;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/** Something that drives belts: a Water Wheel or an Ember Engine. Its axle runs front to back. */
public abstract class Turner extends BeltNode {
    /** Client only: the wheel's angle and speed, in degrees. The angle keeps counting, so belts geared to it never jump. */
    public double angle, prevAngle, speed;
    protected Turner(BlockEntityType<?> t, BlockPos p, BlockState s) { super(t, p, s); }
    public Direction front() { return getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING); }
    /** Where the axle is. */
    public Vec3 axle() { return Vec3.atCenterOf(worldPosition); }
    public double angle(float partial) { return prevAngle + (angle - prevAngle) * partial; }
}
