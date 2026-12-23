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

/** The Sifter (redesign v2, Ch 6; walkthrough, 23 Dec): the Sifting Table's work without the brushing, and faster than brushing.
 *  It runs on an Ember Generator's heat or on rotation. 3 nuggets an ore (4 by hand), finds half as often as brushing, and never
 *  the very rare ones. */
public final class SifterBlockEntity extends OreMachineBlockEntity {
    /** Ticks for each ore: 0.4 seconds, a little quicker than brushing a table of 8 by hand. */
    public static final int TIME = 8;
    /** Ticks for a block of gravel, sand or soul sand: quicker than ore, since most of it is just washed away. */
    public static final int LOOSE_TIME = 100;
    public SifterBlockEntity(BlockPos pos, BlockState state) { super(Registry.SIFTER_BE.get(), pos, state, 2); }
    @Override protected Job find(ItemStack ore) {
        SiftingRecipe r = SiftingRecipe.find(level, ore);
        if (r == null) return SiftingFinds.find(level, ore) == null ? null : new Job(ItemStack.EMPTY, ItemStack.EMPTY, LOOSE_TIME);
        ItemStack n = r.nugget(); int each = ServerConfig.SIFTER_NUGGETS.get();
        return n.isEmpty() ? new Job(r.result().copyWithCount(r.result().getCount() + (each > 0 ? 1 : 0)), n, TIME)
                : new Job(r.result(), each <= 0 ? ItemStack.EMPTY : n.copyWithCount(each), TIME);
    }
    @Override protected ItemStack[] finish(ItemStack ore) {
        SiftingRecipe r = SiftingRecipe.find(level, ore);
        if (r != null) {
            ItemStack[] out = r.sift(1, ServerConfig.SIFTER_NUGGETS.get(), level.random);
            ItemStack find = OreFinds.roll(level.random, false, r.nugget());
            if (!find.isEmpty()) {                                          // a find goes in with the nuggets if it can, else it pops out
                if (!out[1].isEmpty() && ItemStack.isSameItemSameTags(out[1], find)) out[1].grow(find.getCount());
                else net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + 1, worldPosition.getZ() + .5, find);
            }
            return out;
        }
        return new ItemStack[]{SiftingFinds.find(level, ore).roll(level.random), ItemStack.EMPTY};
    }
    /** Loose ground can turn up anything, so it waits for an empty tray rather than mixing finds into one stack. */
    @Override protected boolean room(Job j) { return j.time() == LOOSE_TIME ? getItem(OUT).isEmpty() : super.room(j); }
    @Override protected SoundEvent workSound() { return SoundEvents.BRUSH_GRAVEL; }
    @Override protected double[] crumbs() { return new double[]{8, 6}; }
}
