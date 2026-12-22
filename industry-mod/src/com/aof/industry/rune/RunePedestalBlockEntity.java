package com.aof.industry.rune;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;

/** What stands on a Rune Pedestal: one item. The renderer floats it, turning, above the pedestal. */
public class RunePedestalBlockEntity extends BlockEntity {
    private ItemStack item = ItemStack.EMPTY;

    public RunePedestalBlockEntity(BlockPos p, BlockState s) { super(Registry.RUNE_PEDESTAL_BE.get(), p, s); }

    public ItemStack item() { return item; }
    public void set(ItemStack s) {
        item = s;
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            level.playSound(null, worldPosition, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.6f, s.isEmpty() ? 0.7f : 1.1f);
        }
    }
    /** The ritual takes it (no sound: the table plays the ritual's own). */
    public ItemStack take() {
        ItemStack s = item; item = ItemStack.EMPTY; setChanged();
        if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        return s;
    }

    private final IItemHandler handler = new IItemHandler() {
        @Override public int getSlots() { return 1; }
        @Override public ItemStack getStackInSlot(int s) { return item; }
        @Override public ItemStack insertItem(int slot, ItemStack s, boolean sim) {
            if (!item.isEmpty() || s.isEmpty()) return s;
            if (!sim) set(s.copyWithCount(1));
            return s.copyWithCount(s.getCount() - 1);
        }
        @Override public ItemStack extractItem(int slot, int n, boolean sim) {
            if (item.isEmpty() || n <= 0) return ItemStack.EMPTY;
            ItemStack out = item.copy();
            if (!sim) set(ItemStack.EMPTY);
            return out;
        }
        @Override public int getSlotLimit(int s) { return 1; }
        @Override public boolean isItemValid(int s, ItemStack st) { return true; }
    };
    private LazyOptional<IItemHandler> cap = LazyOptional.of(() -> handler);
    @Override public <T> LazyOptional<T> getCapability(Capability<T> c, @Nullable Direction side) {
        return c == ForgeCapabilities.ITEM_HANDLER ? cap.cast() : super.getCapability(c, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); cap.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); cap = LazyOptional.of(() -> handler); }

    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); if (!item.isEmpty()) t.put("Item", item.save(new CompoundTag())); }
    @Override public void load(CompoundTag t) { super.load(t); item = t.contains("Item") ? ItemStack.of(t.getCompound("Item")) : ItemStack.EMPTY; }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
