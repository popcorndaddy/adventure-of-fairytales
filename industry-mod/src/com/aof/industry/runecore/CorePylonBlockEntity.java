package com.aof.industry.runecore;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/** The gem on a pylon, and the Core it serves (for the beam). The client gets the gem without its contents list (only the total,
 *  for the glow), so a full gem doesn't flood the network. */
public class CorePylonBlockEntity extends BlockEntity {
    private ItemStack gem = ItemStack.EMPTY;
    @Nullable private BlockPos core;
    public CorePylonBlockEntity(BlockPos p, BlockState s) { super(Registry.CORE_PYLON_BE.get(), p, s); }

    public ItemStack gem() { return gem; }
    public void setGem(ItemStack s) { gem = s; changed(); }
    /** The gem's contents changed (the Core stored or took something). */
    public void gemChanged() {
        setChanged();
        int bin = (int) (GemItem.fill(gem) * 20);                               // the glow follows how full it is, in steps of 5%
        if (bin != sentBin) { sentBin = bin; changed(); }
    }
    private int sentBin = -1;
    @Nullable public BlockPos core() { return core; }
    public void setCore(@Nullable BlockPos c) { if (!java.util.Objects.equals(c, core)) { core = c; changed(); } }
    private void changed() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }

    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        if (!gem.isEmpty()) t.put("Gem", gem.save(new CompoundTag()));
        if (core != null) t.putLong("Core", core.asLong());
    }
    @Override public void load(CompoundTag t) {
        super.load(t);
        gem = t.contains("Gem") ? ItemStack.of(t.getCompound("Gem")) : ItemStack.EMPTY;
        core = t.contains("Core") ? BlockPos.of(t.getLong("Core")) : null;
    }
    @Override public CompoundTag getUpdateTag() {
        CompoundTag t = new CompoundTag();
        if (!gem.isEmpty()) { ItemStack shown = gem.copy(); shown.removeTagKey("Held"); t.put("Gem", shown.save(new CompoundTag())); }
        if (core != null) t.putLong("Core", core.asLong());
        return t;
    }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox() { return new net.minecraft.world.phys.AABB(worldPosition).inflate(3, 4, 3); }
}
