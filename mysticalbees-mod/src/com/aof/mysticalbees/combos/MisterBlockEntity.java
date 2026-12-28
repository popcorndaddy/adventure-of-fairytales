package com.aof.mysticalbees.combos;

import com.aof.mysticalbees.Pollination;
import com.aof.mysticalbees.garden.GardenData;
import com.aof.mysticalbees.species.SpeciesItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;

/**
 * The Mister's pollen: how many it holds and how long the one in use has left. It works like a fertiliser (owner,
 * 27 Dec): crops in its patch still need bee visits to become Thriving, but while it mists, a crop that becomes
 * Thriving stays so twice as long and grows a little faster (GardenRules.MISTER_*). Every 5 seconds it marks its patch
 * for 15 seconds more, so the help fades within seconds after the pollen runs out. Hoppers can put Mist Pollen in,
 * never take it out.
 */
public class MisterBlockEntity extends BlockEntity {
    /** How often the patch is renewed, and how long each renewal lasts. */
    static final int RENEW_EVERY = 100, RENEW_FOR = 300;

    private int pollen;
    private int left;
    /** Client only: the arms' angle and speed, eased between still and spinning (MisterRenderer). */
    public float armAngle, armSpeed;

    public MisterBlockEntity(BlockPos pos, BlockState state) {
        super(SpeciesItems.MISTER_BE.get(), pos, state);
    }

    public int stored() { return pollen; }

    /** Ticks of misting left, counting the pollen in use and the pollen stored. */
    public long ticksLeft() { return left + (long) pollen * ComboRules.MISTER_TICKS_PER_POLLEN; }

    /** Takes up to {@code count} Mist Pollen; returns how many fit. {@code simulate} changes nothing. */
    public int add(int count, boolean simulate) {
        int took = Math.max(0, Math.min(count, ComboRules.MISTER_CAP - pollen));
        if (!simulate && took > 0) { pollen += took; setChanged(); }
        return took;
    }

    /** Empties the stored pollen (the one in use keeps going until it runs out). */
    public int takeAll() {
        int n = pollen;
        pollen = 0;
        setChanged();
        return n;
    }

    public static void tick(Level lvl, BlockPos pos, BlockState state, MisterBlockEntity m) {
        if (!(lvl instanceof ServerLevel level)) return;
        if (m.left <= 0 && m.pollen > 0) { m.pollen--; m.left = ComboRules.MISTER_TICKS_PER_POLLEN; m.setChanged(); }
        boolean misting = m.left > 0;
        if (misting) {
            m.left--;
            if (level.getGameTime() % RENEW_EVERY == 0) m.renew(level, pos);
            if (m.left % 200 == 0) m.setChanged();
        }
        if (state.getValue(MisterBlock.MISTING) != misting) level.setBlock(pos, state.setValue(MisterBlock.MISTING, misting), 3);
    }

    /** Marks every tended crop in the patch as misted for a little longer. */
    public void renew(ServerLevel level, BlockPos pos) {
        GardenData garden = GardenData.get(level);
        long now = level.getGameTime();
        int r = ComboRules.MISTER_REACH;
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-r, -1, -r), pos.offset(r, 1, r))) {
            if (p.equals(pos) || !ComboRules.misterCovers(p.getX() - pos.getX(), p.getY() - pos.getY(), p.getZ() - pos.getZ())) continue;
            if (Pollination.tendable(level.getBlockState(p))) garden.mist(p.immutable(), now + RENEW_FOR);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Pollen", pollen);
        tag.putInt("Left", left);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        pollen = tag.getInt("Pollen");
        left = tag.getInt("Left");
    }

    // ---------------------------------------------------------------- hoppers: Mist Pollen in only
    private final IItemHandler hopperSide = new IItemHandler() {
        @Override public int getSlots() { return 1; }
        @Override public ItemStack getStackInSlot(int slot) {
            return pollen > 0 ? new ItemStack(SpeciesItems.MIST_POLLEN.get(), pollen) : ItemStack.EMPTY;
        }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!isItemValid(slot, stack)) return stack;
            int took = add(stack.getCount(), simulate);
            if (took == 0) return stack;
            ItemStack rest = stack.copy();
            rest.shrink(took);
            return rest;
        }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return ItemStack.EMPTY; }
        @Override public int getSlotLimit(int slot) { return ComboRules.MISTER_CAP; }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return stack.is(SpeciesItems.MIST_POLLEN.get()); }
    };
    private final LazyOptional<IItemHandler> hopperCap = LazyOptional.of(() -> hopperSide);

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return cap == ForgeCapabilities.ITEM_HANDLER ? hopperCap.cast() : super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        hopperCap.invalidate();
    }
}
