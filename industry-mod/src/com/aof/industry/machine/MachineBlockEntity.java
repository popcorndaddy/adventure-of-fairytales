package com.aof.industry.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * Shared machine core: a vanilla-style container (so hoppers, pipes and commands work), a fire-box that burns any
 * furnace fuel, and the upgrade panel's counts. Subclasses define their slots and their work.
 */
public abstract class MachineBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    protected final NonNullList<ItemStack> items;
    /** Fuel left and the size of the last fuel item, in burn ticks (doubles: upgrades burn fractional amounts). */
    protected double burnLeft, burnTotal;
    private int pushCooldown;

    protected MachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int size) {
        super(type, pos, state);
        items = NonNullList.withSize(size, ItemStack.EMPTY);
    }

    // ---- layout supplied by each machine ----
    protected abstract int fuelSlot();
    protected abstract int upgradeSlot(Upgrade u);          // -1 when the machine doesn't take that upgrade
    protected abstract int[] outputSlots();
    /** True when there is something to work on right now (inputs with a valid recipe and room for the result). */
    protected abstract boolean hasWork();
    /** Advance the work by {@code amount} units (1 = one vanilla tick at base speed). */
    protected abstract void work(double amount);

    public int upgrades(Upgrade u) {
        int s = upgradeSlot(u);
        if (s < 0) return 0;
        ItemStack st = items.get(s);
        return u.is(st) ? Math.min(st.getCount(), u.max) : 0;
    }

    public boolean isBurning() { return burnLeft > 0; }
    public int burnPermille() { return burnTotal <= 0 ? 0 : (int) Math.ceil(1000 * burnLeft / burnTotal); }

    public static int burnTime(ItemStack s) { return s.isEmpty() ? 0 : ForgeHooks.getBurnTime(s, RecipeType.SMELTING); }

    /** Client tick: only animation state (renderers interpolate between ticks). */
    public void clientTick() {}
    /** Client: particles and sounds, called by the block's animateTick. */
    public void animate(BlockState state, net.minecraft.util.RandomSource rand) {}

    /** Server tick. Does nothing at all when there is no fuel burning and no work to do. */
    public void serverTick() {
        boolean wasBurning = isBurning();
        boolean work = hasWork();
        if (!isBurning() && work) {
            ItemStack fuel = items.get(fuelSlot());
            int t = burnTime(fuel);
            if (t > 0) {
                burnLeft = burnTotal = t;
                if (fuel.hasCraftingRemainingItem() && fuel.getCount() == 1) items.set(fuelSlot(), fuel.getCraftingRemainingItem());
                else fuel.shrink(1);
            }
        }
        if (isBurning()) {
            burnLeft = Math.max(0, burnLeft - Upgrade.fuelRate(upgrades(Upgrade.SPEED), upgrades(Upgrade.EFFICIENCY)));
            if (work) work(Upgrade.workRate(upgrades(Upgrade.SPEED)));
        }
        if (upgrades(Upgrade.OUTPUT) > 0 && --pushCooldown <= 0) { pushCooldown = 8; pushOutputs(); }
        if (wasBurning != isBurning()) {
            level.setBlock(worldPosition, getBlockState().setValue(MachineBlock.LIT, isBurning()), 3);
        }
        setChanged();
    }

    /** Auto-output: move results into any neighbouring container that accepts them. */
    private void pushOutputs() {
        for (int slot : outputSlots()) {
            ItemStack st = items.get(slot);
            if (st.isEmpty()) continue;
            for (Direction d : Direction.values()) {
                if (d == Direction.UP) continue;
                BlockEntity be = level.getBlockEntity(worldPosition.relative(d));
                if (be == null || be instanceof MachineBlockEntity) continue;
                IItemHandler h = be.getCapability(ForgeCapabilities.ITEM_HANDLER, d.getOpposite()).orElse(null);
                if (h == null) continue;
                st = ItemHandlerHelper.insertItemStacked(h, st, false);
                items.set(slot, st);
                if (st.isEmpty()) break;
            }
        }
    }

    // ---- container plumbing ----
    @Override public int getContainerSize() { return items.size(); }
    @Override public boolean isEmpty() { for (ItemStack s : items) if (!s.isEmpty()) return false; return true; }
    @Override public ItemStack getItem(int i) { return items.get(i); }
    @Override public ItemStack removeItem(int i, int n) { ItemStack r = ContainerHelper.removeItem(items, i, n); if (!r.isEmpty()) setChanged(); return r; }
    @Override public ItemStack removeItemNoUpdate(int i) { return ContainerHelper.takeItem(items, i); }
    @Override public void setItem(int i, ItemStack s) {
        items.set(i, s);
        if (s.getCount() > getMaxStackSize()) s.setCount(getMaxStackSize());
        setChanged();
    }
    @Override public boolean stillValid(Player p) { return Container_stillValid(p); }
    private boolean Container_stillValid(Player p) {
        return level != null && level.getBlockEntity(worldPosition) == this && p.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64;
    }
    @Override public void clearContent() { items.clear(); }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
        tag.putDouble("BurnLeft", burnLeft);
        tag.putDouble("BurnTotal", burnTotal);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.clear();
        ContainerHelper.loadAllItems(tag, items);
        burnLeft = tag.getDouble("BurnLeft");
        burnTotal = tag.getDouble("BurnTotal");
    }

    // ---- other mods' pipes see the same faces as hoppers: top = inputs, sides = fuel, bottom = outputs ----
    private net.minecraftforge.common.util.LazyOptional<? extends IItemHandler>[] faceHandlers =
            net.minecraftforge.items.wrapper.SidedInvWrapper.create(this, Direction.UP, Direction.DOWN, Direction.NORTH);

    @Override
    public <T> net.minecraftforge.common.util.LazyOptional<T> getCapability(net.minecraftforge.common.capabilities.Capability<T> cap, Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER && side != null && !remove)
            return faceHandlers[side == Direction.UP ? 0 : side == Direction.DOWN ? 1 : 2].cast();
        return super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); for (var h : faceHandlers) h.invalidate(); }
    @Override public void reviveCaps() {
        super.reviveCaps();
        faceHandlers = net.minecraftforge.items.wrapper.SidedInvWrapper.create(this, Direction.UP, Direction.DOWN, Direction.NORTH);
    }

    // ---- client sync for renderers (machines keep it small) ----
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public CompoundTag getUpdateTag() { CompoundTag t = new CompoundTag(); writeClientData(t); return t; }
    @Override public void handleUpdateTag(CompoundTag tag) { readClientData(tag); }
    @Override public void onDataPacket(net.minecraft.network.Connection net, ClientboundBlockEntityDataPacket pkt) { if (pkt.getTag() != null) readClientData(pkt.getTag()); }
    protected void writeClientData(CompoundTag t) { t.putDouble("BurnLeft", burnLeft); t.putDouble("BurnTotal", burnTotal); }
    protected void readClientData(CompoundTag t) { burnLeft = t.getDouble("BurnLeft"); burnTotal = t.getDouble("BurnTotal"); }
    protected void syncToClients() { if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2); }
}
