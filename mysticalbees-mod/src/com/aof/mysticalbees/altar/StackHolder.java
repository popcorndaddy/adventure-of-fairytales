package com.aof.mysticalbees.altar;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** A block entity that holds one whole stack (a pedestal, the altar's centre) and keeps the client's copy current. */
public abstract class StackHolder extends BlockEntity {
    protected ItemStack stack = ItemStack.EMPTY;
    /** Made by the Core from Mystical Agriculture's block, so breaking it gives that block back (a creative-placed one doesn't). */
    public boolean upgraded;

    protected StackHolder(BlockEntityType<?> t, BlockPos p, BlockState s) { super(t, p, s); }

    public ItemStack stack() { return stack; }
    public void setStack(ItemStack s) { stack = s; changed(); }

    protected void changed() {
        setChanged();
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override public void load(CompoundTag t) { super.load(t); stack = ItemStack.of(t.getCompound("Stack")); upgraded = t.getBoolean("Upgraded"); }
    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); t.put("Stack", stack.save(new CompoundTag())); t.putBoolean("Upgraded", upgraded); }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
