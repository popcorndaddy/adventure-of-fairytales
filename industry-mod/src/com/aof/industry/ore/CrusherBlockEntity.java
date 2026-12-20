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

/** The Crusher (redesign v2, Ch 6): two toothed drums turn raw ore into crushed ore. Burns fuel, shares a boiler's heat, or
 *  can be turned by a crank, a Water Wheel or a shaft. */
public final class CrusherBlockEntity extends OreMachineBlockEntity {
    public CrusherBlockEntity(BlockPos pos, BlockState state) { super(Registry.CRUSHER_BE.get(), pos, state, 1); }
    @Override public boolean acceptsRotation() { return true; }
    /** Its iron side and back plates; the front is open and the top is the hopper. */
    @Override public boolean takesCrank(Direction face) { return face.getAxis().isHorizontal() && face != getBlockState().getValue(com.aof.industry.machine.MachineBlock.FACING); }
    @Override public boolean takesBelt(Direction face) { return takesCrank(face); }
    @Override protected Job find(ItemStack ore) {
        if (level != null) for (PressingRecipe r : level.getRecipeManager().getAllRecipesFor(Registry.CRUSHING.get()))
            if (r.matches(List.of(ore), ItemStack.EMPTY)) return new Job(r.result(), ItemStack.EMPTY, r.time());
        return null;
    }
    @Override protected AbstractContainerMenu createMenu(int id, Inventory inv) { return new OreMenu(Registry.CRUSHER_MENU.get(), id, inv, this, data, 1); }
    @Override protected SoundEvent workSound() { return SoundEvents.GRAVEL_BREAK; }
    @Override protected double[] crumbs() { return new double[]{9, 3}; }
}
