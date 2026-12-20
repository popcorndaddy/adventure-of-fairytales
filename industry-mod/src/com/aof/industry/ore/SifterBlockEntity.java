package com.aof.industry.ore;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** The Sifter (redesign v2, Ch 6): the Sifting Table's work without the brushing. Runs on fuel or shared heat, slower than by
 *  hand, and never turns up the old things brushing does. */
public final class SifterBlockEntity extends OreMachineBlockEntity {
    /** Ticks for each ore: ten seconds, against about half a second by hand. */
    public static final int TIME = 200;
    /** Ticks for a block of gravel, sand or soul sand: quicker than ore, since most of it is just washed away. */
    public static final int LOOSE_TIME = 100;
    public SifterBlockEntity(BlockPos pos, BlockState state) { super(Registry.SIFTER_BE.get(), pos, state, 2); }
    @Override protected Job find(ItemStack ore) {
        SiftingRecipe r = SiftingRecipe.find(level, ore);
        if (r == null) return SiftingFinds.find(level, ore) == null ? null : new Job(ItemStack.EMPTY, ItemStack.EMPTY, LOOSE_TIME);
        ItemStack n = r.nugget(); int each = ServerConfig.SIFT_NUGGETS.get();
        return n.isEmpty() ? new Job(r.result().copyWithCount(r.result().getCount() + (each > 0 ? 1 : 0)), n, TIME)
                : new Job(r.result(), each <= 0 ? ItemStack.EMPTY : n.copyWithCount(each), TIME);
    }
    @Override protected ItemStack[] finish(ItemStack ore) {
        SiftingRecipe r = SiftingRecipe.find(level, ore);
        if (r != null) return r.sift(1, ServerConfig.SIFT_NUGGETS.get(), level.random);
        return new ItemStack[]{SiftingFinds.find(level, ore).roll(level.random), ItemStack.EMPTY};
    }
    /** Loose ground can turn up anything, so it waits for an empty tray rather than mixing finds into one stack. */
    @Override protected boolean room(Job j) { return j.time() == LOOSE_TIME ? getItem(OUT).isEmpty() : super.room(j); }
    @Override protected SoundEvent workSound() { return SoundEvents.BRUSH_GRAVEL; }
    @Override protected double[] crumbs() { return new double[]{8, 6}; }
}
