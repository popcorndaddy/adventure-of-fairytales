package com.aof.industry.wheel;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Owner, 20 Dec: look at water and the wheel sits itself just above it, however deep it is, so its paddles dip in. */
public class WaterWheelItem extends BlockItem {
    public WaterWheelItem(Block b, Properties p) { super(b, p); }
    /** Aimed at the stream bed or a bank through the water, it still goes on the surface (owner, 24 Dec). */
    @Override public InteractionResult useOn(UseOnContext c) {
        Player p = c.getPlayer();
        if (p != null) {
            BlockHitResult hit = getPlayerPOVHitResult(c.getLevel(), p, ClipContext.Fluid.ANY);
            if (hit.getType() == HitResult.Type.BLOCK && c.getLevel().getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) {
                BlockPos top = hit.getBlockPos();
                while (c.getLevel().getFluidState(top.above()).is(FluidTags.WATER)) top = top.above();
                return super.useOn(new UseOnContext(p, c.getHand(), hit.withPosition(top.above())));
            }
        }
        return super.useOn(c);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        BlockHitResult hit = getPlayerPOVHitResult(level, p, ClipContext.Fluid.ANY);
        if (hit.getType() != HitResult.Type.BLOCK || !level.getFluidState(hit.getBlockPos()).is(FluidTags.WATER)) return super.use(level, p, hand);
        BlockPos top = hit.getBlockPos();
        while (level.getFluidState(top.above()).is(FluidTags.WATER)) top = top.above();
        InteractionResult r = super.useOn(new UseOnContext(p, hand, hit.withPosition(top.above())));
        return new InteractionResultHolder<>(r, p.getItemInHand(hand));
    }
}
