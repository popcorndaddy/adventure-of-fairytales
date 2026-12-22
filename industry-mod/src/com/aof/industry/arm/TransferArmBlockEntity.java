package com.aof.industry.arm;

import com.aof.industry.Registry;
import com.aof.industry.anim.ArmMotion;
import com.aof.industry.filter.ItemFilter;
import com.aof.industry.pipe.PipeAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * One swing moves up to {@code transfer_arm.carry} of one item (16; owner, 22 Dec: one at a time was slower than a hopper): it
 * starts only when the block behind has something the filter allows and the block in front can take it, grips at
 * {@link ArmMotion#GRIP} as many as the front has room for, and lets go at {@link ArmMotion#RELEASE}. If the front fills up
 * meanwhile it waits, holding them over it until they all fit. With nothing in front but open air it sets the item down there. Both sides run the same clock; the server
 * only speaks when something changes (a swing starts, an item is taken or let go, it waits).
 */
public class TransferArmBlockEntity extends BlockEntity {
    private int tick = -1;                       // -1 at rest, else where it is in the swing
    private boolean waiting;
    private ItemStack held = ItemStack.EMPTY;
    private ItemFilter filter;
    private float prev, now;                     // client: the swing position last tick and this tick, for smooth frames

    public TransferArmBlockEntity(BlockPos p, BlockState s) { super(Registry.TRANSFER_ARM_BE.get(), p, s); }
    public Direction front() { return getBlockState().getValue(TransferArmBlock.FACING); }
    public ItemStack held() { return held; }
    public boolean busy() { return tick >= 0; }
    public ItemFilter filter() { return filter; }
    public void setFilter(ItemFilter f) { filter = f; sync(); }
    public void filterChanged() { sync(); }
    /** Where in the swing to draw it, or -1 at rest. */
    public float swing(float pt) { return tick < 0 ? -1 : prev + (now - prev) * pt; }

    // ---- working ----
    static void serverTick(Level l, BlockPos p, BlockState s, TransferArmBlockEntity be) { be.work(); }
    static void clientTick(Level l, BlockPos p, BlockState s, TransferArmBlockEntity be) {
        be.prev = be.now;
        if (be.tick < 0) { be.prev = be.now = 0; return; }
        if (!(be.waiting && be.tick >= ArmMotion.WAIT)) be.tick++;
        if (be.tick >= ArmMotion.CYCLE) { be.tick = -1; be.prev = be.now = 0; return; }
        be.now = be.tick; if (be.now < be.prev) be.prev = be.now;
    }
    private void work() {
        if (tick < 0) {
            if ((level.getGameTime() + worldPosition.hashCode()) % 5 != 0 || level.hasNeighborSignal(worldPosition)) return;
            if (find(true).isEmpty()) return;
            tick = 0; sync(); return;
        }
        if (tick == ArmMotion.WAIT && !held.isEmpty()) {
            boolean room = put(held, true).isEmpty();
            if (!room) { if (!waiting) { waiting = true; sync(); } return; }
            if (waiting) { waiting = false; sync(); }
        }
        tick++;
        if (tick == ArmMotion.GRIP) { held = find(false); sync(); }
        else if (tick == ArmMotion.RELEASE && !held.isEmpty()) { held = put(held, false); if (!held.isEmpty()) drop(held); held = ItemStack.EMPTY; sync(); }
        else if (tick >= ArmMotion.CYCLE) { tick = -1; setChanged(); }
    }
    private IItemHandler behind() { return handler(front().getOpposite()); }
    private IItemHandler handler(Direction d) {
        BlockEntity be = level.getBlockEntity(worldPosition.relative(d));
        return be == null ? null : PipeAccess.of(be, d.getOpposite());
    }
    /** A handful of one item from behind that the filter allows, as many as the front can take (simulate: just look). */
    private ItemStack find(boolean simulate) {
        IItemHandler from = behind(); if (from == null) return ItemStack.EMPTY;
        int carry = com.aof.industry.ServerConfig.ARM_CARRY.get();
        for (int i = 0; i < from.getSlots(); i++) {
            ItemStack s = from.extractItem(i, carry, true);
            if (s.isEmpty() || filter != null && !filter.allows(s)) continue;
            int fits = s.getCount() - put(s, true).getCount();
            if (fits <= 0) continue;
            return simulate ? s.copyWithCount(fits) : from.extractItem(i, fits, false);
        }
        return ItemStack.EMPTY;
    }
    /** Hand {@code s} to the front; returns what didn't fit. Open air in front takes anything (it's set down there). */
    private ItemStack put(ItemStack s, boolean simulate) {
        IItemHandler to = handler(front());
        if (to != null) return ItemHandlerHelper.insertItemStacked(to, s, simulate);
        BlockPos f = worldPosition.relative(front());
        if (level.getBlockEntity(f) == null && level.getBlockState(f).getCollisionShape(level, f).isEmpty()) { if (!simulate) drop(s); return ItemStack.EMPTY; }
        return s;
    }
    private void drop(ItemStack s) {
        BlockPos f = worldPosition.relative(front());
        ItemEntity e = new ItemEntity(level, f.getX() + 0.5, f.getY() + 0.3, f.getZ() + 0.5, s.copy(), 0, 0, 0);
        e.setDefaultPickUpDelay(); level.addFreshEntity(e);
    }
    void spill() {
        if (level == null || level.isClientSide) return;
        if (!held.isEmpty()) Block.popResource(level, worldPosition, held);
        if (filter != null) Block.popResource(level, worldPosition, new ItemStack(Registry.ITEM_FILTER.get()));
        held = ItemStack.EMPTY; filter = null;
    }

    // ---- saving and sending ----
    private void sync() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2); }
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        t.putInt("Swing", tick); t.putBoolean("Waiting", waiting);
        if (!held.isEmpty()) t.put("Held", held.save(new CompoundTag()));
        if (filter != null) t.put("Filter", filter.save());
    }
    @Override public void load(CompoundTag t) {
        super.load(t);
        int was = tick; tick = t.contains("Swing") ? t.getInt("Swing") : -1; waiting = t.getBoolean("Waiting");
        held = t.contains("Held") ? ItemStack.of(t.getCompound("Held")) : ItemStack.EMPTY;
        filter = t.contains("Filter") ? ItemFilter.load(t.getList("Filter", Tag.TAG_STRING)) : null;
        if (level != null && level.isClientSide) {                       // a client already on its way through the swing keeps its own place unless it's far off
            if (was >= 0 && tick >= 0 && Math.abs(was - tick) <= 2) tick = was;
            if (tick >= 0 && was < 0) prev = now = tick;
        }
    }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public AABB getRenderBoundingBox() { return new AABB(worldPosition).inflate(1.2, 0, 1.2).expandTowards(0, 1.5, 0); }
}
