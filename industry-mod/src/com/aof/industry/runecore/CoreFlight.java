package com.aof.industry.runecore;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** An item floating from a container to the Core (or out to one), with the Assembler's approved motion (anim/TransitMotion). */
public record CoreFlight(ItemStack stack, Vec3 from, Vec3 to, long start) {
    public long lands() { return start + (long) com.aof.industry.anim.TransitMotion.duration(from.distanceTo(to)); }
}
