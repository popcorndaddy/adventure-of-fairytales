package com.aof.mysticalbees.shrine;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** When this crystal's ritual began (game time), so every client lifts it in step; -1 at rest. */
public class ShrineCrystalBlockEntity extends BlockEntity {
    long started = -1;

    public ShrineCrystalBlockEntity(BlockPos p, BlockState s) { super(Shrine.CRYSTAL_BE.get(), p, s); }

    public long started() { return started; }

    void begin(long when) {
        started = when;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override public void load(CompoundTag t) { super.load(t); started = t.contains("Started") ? t.getLong("Started") : -1; }
    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); t.putLong("Started", started); }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
