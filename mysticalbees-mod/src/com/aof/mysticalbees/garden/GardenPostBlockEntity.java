package com.aof.mysticalbees.garden;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** The Garden Post's bottom piece: holds the one charm on the hook, saves it, and sends it to clients for drawing. */
public class GardenPostBlockEntity extends BlockEntity {
    private ItemStack charm = ItemStack.EMPTY;
    /** Client only: game time the charm last changed, so the renderer can swing it as it settles. */
    public long hungAt = Long.MIN_VALUE;
    /** False until the client's first copy of this post has loaded (client side only). */
    private boolean synced;

    public GardenPostBlockEntity(BlockPos pos, BlockState state) {
        super(MysticalBees.GARDEN_POST_BE.get(), pos, state);
    }

    public ItemStack charm() { return charm; }

    public boolean hasCharm() { return !charm.isEmpty(); }

    public void setCharm(ItemStack stack) {
        charm = stack.copyWithCount(1);
        changed();
    }

    /** Takes the charm off the hook and returns it (empty when there was none). */
    public ItemStack takeCharm() {
        ItemStack out = charm;
        charm = ItemStack.EMPTY;
        if (!out.isEmpty()) changed();
        return out;
    }

    private void changed() {
        setChanged();
        if (level instanceof ServerLevel sl) {
            PostIndex.add(sl, worldPosition);
            sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel sl) PostIndex.add(sl, worldPosition);
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel sl) PostIndex.remove(sl, worldPosition);
        super.setRemoved();
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        ItemStack before = charm;
        charm = tag.contains("charm") ? ItemStack.of(tag.getCompound("charm")) : ItemStack.EMPTY;
        // the swing plays when a charm is hung while the post is in view, not when the chunk first arrives
        if (level != null && level.isClientSide && synced && !charm.isEmpty() && !ItemStack.isSameItem(before, charm))
            hungAt = level.getGameTime();
        synced = true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        // always write a key: an empty update tag reaches the client as null and would leave a removed charm showing
        tag.putBoolean("hasCharm", !charm.isEmpty());
        if (!charm.isEmpty()) tag.put("charm", charm.save(new CompoundTag()));
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** The charm hangs two blocks up, so the renderer needs the whole post in view. */
    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition, worldPosition.offset(1, 3, 1));
    }
}
