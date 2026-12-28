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
    /** What breaking it gives back: the blocks and Cores it was made from (empty on older saves: the old refund applies). */
    public final java.util.List<ItemStack> refund = new java.util.ArrayList<>();
    /** While the upgrade plays: the block it is drawn as until it reshapes (an id), and its own block after. */
    public String formingFrom = "";

    protected StackHolder(BlockEntityType<?> t, BlockPos p, BlockState s) { super(t, p, s); }

    public ItemStack stack() { return stack; }
    public void setStack(ItemStack s) { stack = s; changed(); }

    protected void changed() {
        setChanged();
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override public void load(CompoundTag t) {
        super.load(t); stack = ItemStack.of(t.getCompound("Stack")); upgraded = t.getBoolean("Upgraded"); formingFrom = t.getString("FormingFrom");
        refund.clear();
        var l = t.getList("Refund", net.minecraft.nbt.Tag.TAG_COMPOUND);
        for (int i = 0; i < l.size(); i++) refund.add(ItemStack.of(l.getCompound(i)));
    }
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t); t.put("Stack", stack.save(new CompoundTag())); t.putBoolean("Upgraded", upgraded); t.putString("FormingFrom", formingFrom);
        var l = new net.minecraft.nbt.ListTag();
        for (ItemStack s : refund) l.add(s.save(new CompoundTag()));
        t.put("Refund", l);
    }

    /** Drops what it was made from, when it was made by an upgrade. */
    protected void dropRefund(net.minecraft.world.level.Level level, String legacyMaBlock, boolean legacyCore) {
        if (!upgraded) return;
        double x = worldPosition.getX() + 0.5, y = worldPosition.getY() + 0.5, z = worldPosition.getZ() + 0.5;
        if (!refund.isEmpty()) { for (ItemStack s : refund) net.minecraft.world.Containers.dropItemStack(level, x, y, z, s.copy()); return; }
        if (legacyCore) net.minecraft.world.Containers.dropItemStack(level, x, y, z, new ItemStack(HiveAltar.CORE.get()));
        var ma = HiveAltar.maBlock(legacyMaBlock);
        if (ma != null) net.minecraft.world.Containers.dropItemStack(level, x, y, z, new ItemStack(ma));
    }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
