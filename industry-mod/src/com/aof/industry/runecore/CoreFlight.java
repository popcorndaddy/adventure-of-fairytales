package com.aof.industry.runecore;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** An item floating from a container to the Core, out from the Core to a labelled chest ({@code into}), or out to its place in a
 *  Blueprint's building ({@code build}, landing as the block, or as a boat when its state is null), with the Assembler's approved
 *  motion (anim/TransitMotion). */
public record CoreFlight(ItemStack stack, Vec3 from, Vec3 to, long start, @javax.annotation.Nullable net.minecraft.core.BlockPos into,
                         @javax.annotation.Nullable Build build) {
    /** What a flight to a Builder's Stake's building becomes when it lands. */
    public record Build(@javax.annotation.Nullable net.minecraft.world.level.block.state.BlockState state, float yaw) {}
    public CoreFlight(ItemStack stack, Vec3 from, Vec3 to, long start) { this(stack, from, to, start, null, null); }
    public CoreFlight(ItemStack stack, Vec3 from, Vec3 to, long start, net.minecraft.core.BlockPos into) { this(stack, from, to, start, into, null); }
    public long lands() { return start + (long) com.aof.industry.anim.TransitMotion.duration(from.distanceTo(to)); }
}
