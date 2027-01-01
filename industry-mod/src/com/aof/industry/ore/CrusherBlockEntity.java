package com.aof.industry.ore;

import com.aof.industry.Registry;
import com.aof.industry.press.PressingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** The Crusher (redesign v2, Ch 6): two toothed drums turn raw ore into crushed ore. Runs on an Ember Generator's heat, or is turned
 *  by a crank, a Water Wheel, an engine or a shaft. */
public final class CrusherBlockEntity extends OreMachineBlockEntity {
    public CrusherBlockEntity(BlockPos pos, BlockState state) { super(Registry.CRUSHER_BE.get(), pos, state, 1); }
    /** Its iron side and back plates; the front is open and the top is the hopper. */
    @Override public boolean takesCrank(Direction face) { return face.getAxis().isHorizontal() && face != getBlockState().getValue(com.aof.industry.machine.MachineBlock.FACING); }
    @Override public boolean takesBelt(Direction face) { return takesCrank(face); }
    private boolean byTag;
    @Override protected Job find(ItemStack ore) {
        if (level != null) for (PressingRecipe r : level.getRecipeManager().getAllRecipesFor(Registry.CRUSHING.get()))
            if (r.matches(List.of(ore), ItemStack.EMPTY)) { byTag = false; return new Job(r.result(), ItemStack.EMPTY, r.time()); }
        byTag = true; ItemStack dust = OreTags.crushed(ore);                                          // another mod's raw ore: its own dust
        return dust.isEmpty() ? null : new Job(dust, ItemStack.EMPTY, 200);
    }
    /** Walkthrough, 23 Dec: a raw ore gives one Crushed Ore and a chance of a second (config crusherBonusChance). */
    @Override protected ItemStack[] finish(ItemStack ore) {
        ItemStack[] out = super.finish(ore);
        bonus(out[0]);
        return out;
    }
    private void bonus(ItemStack crushed) {
        if (level != null && (SiftingRecipe.find(level, crushed) != null || byTag) && level.random.nextDouble() < com.aof.industry.ServerConfig.CRUSH_BONUS.get()) crushed.grow(1);
    }
    /** What one of the ore in the hopper would give (tests). */
    public ItemStack crushOnce() {
        Job j = find(getItem(IN)); if (j == null) return ItemStack.EMPTY;
        ItemStack out = j.first().copy(); bonus(out); return out;
    }
    /** Room for the bonus too. */
    @Override protected boolean room(Job j) {
        return super.room(j) && (getItem(OUT).isEmpty() || getItem(OUT).getCount() + j.first().getCount() + 1 <= getItem(OUT).getMaxStackSize());
    }
    @Override protected SoundEvent workSound() { return SoundEvents.GRAVEL_BREAK; }
    @Override protected double[] crumbs() { return new double[]{9, 3}; }
}
