package com.aof.industry.runecore;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** An item floating from a container to the Core, or out from the Core to a labelled chest ({@code into}), with the Assembler's
 *  approved motion (anim/TransitMotion). */
public record CoreFlight(ItemStack stack, Vec3 from, Vec3 to, long start, @javax.annotation.Nullable net.minecraft.core.BlockPos into) {
    public CoreFlight(ItemStack stack, Vec3 from, Vec3 to, long start) { this(stack, from, to, start, null); }
    public long lands() { return start + (long) com.aof.industry.anim.TransitMotion.duration(from.distanceTo(to)); }
}
