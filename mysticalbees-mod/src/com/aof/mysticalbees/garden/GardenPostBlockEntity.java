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

/**
 * The Garden Post's bottom piece: holds the charms on its three hooks (one of each slot: growth, Thriving, harvest),
 * saves them, and sends them to clients for drawing.
 */
public class GardenPostBlockEntity extends BlockEntity {
    private static final int SLOTS = Charms.Slot.values().length;
    private final ItemStack[] charms = { ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY };
    /** The slots in the order their charms were hung, newest last, so an empty hand takes the newest back first. */
    private final java.util.List<Integer> order = new java.util.ArrayList<>();
    /** Client only: game time each hook's charm last changed, so the renderer can swing it as it settles. */
    public final long[] hungAt = { Long.MIN_VALUE, Long.MIN_VALUE, Long.MIN_VALUE };
    /** False until the client's first copy of this post has loaded (client side only). */
    private boolean synced;

    public GardenPostBlockEntity(BlockPos pos, BlockState state) {
        super(MysticalBees.GARDEN_POST_BE.get(), pos, state);
    }

    public ItemStack charm(Charms.Slot slot) { return charms[slot.ordinal()]; }

    /** The newest charm hung, empty when the post has none. */
    public ItemStack charm() { return order.isEmpty() ? ItemStack.EMPTY : charms[order.get(order.size() - 1)]; }

    /** Every charm on the post. */
    public java.util.List<ItemStack> charms() {
        java.util.List<ItemStack> out = new java.util.ArrayList<>();
        for (ItemStack c : charms) if (!c.isEmpty()) out.add(c);
        return out;
    }

    public boolean hasCharm() { return !order.isEmpty(); }

    /** Whether this charm's hook is free. */
    public boolean canHang(ItemStack stack) {
        Charms.Slot slot = Charms.slot(stack);
        return slot != null && charms[slot.ordinal()].isEmpty();
    }

    /** Hangs the charm on its hook, replacing what was there (callers check canHang first). */
    public void setCharm(ItemStack stack) {
        Charms.Slot slot = Charms.slot(stack);
        if (slot == null) return;
        int i = slot.ordinal();
        charms[i] = stack.copyWithCount(1);
        order.remove(Integer.valueOf(i));
        order.add(i);
        changed();
    }

    /** Takes the newest charm off its hook and returns it (empty when there was none). */
    public ItemStack takeCharm() {
        if (order.isEmpty()) return ItemStack.EMPTY;
        int i = order.remove(order.size() - 1);
        ItemStack out = charms[i];
        charms[i] = ItemStack.EMPTY;
        changed();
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
        ItemStack[] before = charms.clone();
        java.util.Arrays.fill(charms, ItemStack.EMPTY);
        order.clear();
        if (tag.contains("charm")) {   // a post saved before it had three hooks
            ItemStack old = ItemStack.of(tag.getCompound("charm"));
            Charms.Slot slot = Charms.slot(old);
            if (slot != null) { charms[slot.ordinal()] = old; order.add(slot.ordinal()); }
        }
        for (Charms.Slot slot : Charms.Slot.values()) {
            String key = "charm_" + slot.name().toLowerCase(java.util.Locale.ROOT);
            if (tag.contains(key)) charms[slot.ordinal()] = ItemStack.of(tag.getCompound(key));
        }
        for (int i : tag.getIntArray("order")) if (i >= 0 && i < SLOTS && !charms[i].isEmpty() && !order.contains(i)) order.add(i);
        for (int i = 0; i < SLOTS; i++) if (!charms[i].isEmpty() && !order.contains(i)) order.add(i);
        // the swing plays when a charm is hung while the post is in view, not when the chunk first arrives
        if (level != null && level.isClientSide && synced)
            for (int i = 0; i < SLOTS; i++)
                if (!charms[i].isEmpty() && !ItemStack.isSameItem(before[i], charms[i])) hungAt[i] = level.getGameTime();
        synced = true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        // always write a key: an empty update tag reaches the client as null and would leave a removed charm showing
        tag.putBoolean("hasCharm", hasCharm());
        for (Charms.Slot slot : Charms.Slot.values()) {
            ItemStack c = charms[slot.ordinal()];
            if (!c.isEmpty()) tag.put("charm_" + slot.name().toLowerCase(java.util.Locale.ROOT), c.save(new CompoundTag()));
        }
        tag.putIntArray("order", order.stream().mapToInt(Integer::intValue).toArray());
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** The charms hang two blocks up, so the renderer needs the whole post in view. */
    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition, worldPosition.offset(1, 3, 1));
    }
}
