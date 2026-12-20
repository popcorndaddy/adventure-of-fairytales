package com.aof.industry.crate;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.InvWrapper;
import net.minecraftforge.items.wrapper.RangedWrapper;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The Sorting Crate, in four tiers (see {@link CrateTier}): the first slots are the inbox that players, hoppers and backpacks fill; the bottom row
 * of 9 is the "unsure" row where a sorter (Leafy) leaves what it couldn't place. Players can take from that row but
 * not put into it. Faces for automation and sorters: top and sides = the inbox, bottom = the unsure row.
 */
public class SortingCrateBlockEntity extends BlockEntity implements MenuProvider, com.aof.industry.wrench.Wrenchable {
    // ---- faces set with the Artificer's Wrench (Both, In, Out, Closed), in world directions ----
    private com.aof.industry.wrench.Faces faces = new com.aof.industry.wrench.Faces();
    @Override public com.aof.industry.wrench.Faces faces() { return faces; }
    @Override public void facesChanged() {
        setChanged();
        invalidateCaps(); reviveCaps();
        if (level != null) { level.updateNeighborsAt(worldPosition, getBlockState().getBlock()); level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2); }
    }

    /** Wooden sizes, kept for code that predates tiers. */
    public static final int SIZE = 54, INBOX = 45;
    private final CrateTier tier;
    private boolean sorterWriting;
    /** This crate's own storage; {@link #items} is what everything uses: own storage, or the Moonsilver channel's. */
    private final SimpleContainer own;
    private final net.minecraft.world.Container items;
    /** Moonsilver only: the channel this crate is tuned to, or null. */
    private ChannelStore.Key channel;
    /** One upgrade per slot (Speed or Reach); only the tier's first {@code upgradeSlots} are usable. */
    private final SimpleContainer upgrades = new SimpleContainer(4) {
        @Override public void setChanged() { super.setChanged(); SortingCrateBlockEntity.this.setChanged(); }
        @Override public int getMaxStackSize() { return 1; }
        @Override public boolean canPlaceItem(int slot, ItemStack s) { return slot < tier.upgradeSlots() && isCrateUpgrade(s); }
    };
    private final InvWrapper all;
    private final IItemHandler ownInbox, inbox, unsure;
    private LazyOptional<IItemHandler>[] faceCaps;
    private LazyOptional<IItemHandler> anyCap;

    public static boolean isCrateUpgrade(ItemStack s) { return s.is(Registry.SPEED_UPGRADE.get()) || s.is(Registry.REACH_UPGRADE.get()); }

    public SortingCrateBlockEntity(BlockPos pos, BlockState state) {
        super(Registry.SORTING_CRATE_BE.get(), pos, state);
        tier = state.getBlock() instanceof SortingCrateBlock b ? b.tier() : CrateTier.WOODEN;
        int size = tier.size(), in = tier.inbox();
        own = new SimpleContainer(size) {
            @Override public void setChanged() { super.setChanged(); SortingCrateBlockEntity.this.setChanged(); }
        };
        items = new net.minecraft.world.Container() {
            private net.minecraft.world.Container at() { return active(); }
            @Override public int getContainerSize() { return size; }
            @Override public boolean isEmpty() { return at().isEmpty(); }
            @Override public ItemStack getItem(int i) { return at().getItem(i); }
            @Override public ItemStack removeItem(int i, int n) { ItemStack r = at().removeItem(i, n); setChanged(); return r; }
            @Override public ItemStack removeItemNoUpdate(int i) { return at().removeItemNoUpdate(i); }
            @Override public void setItem(int i, ItemStack st) { at().setItem(i, st); setChanged(); }
            @Override public void setChanged() { at().setChanged(); SortingCrateBlockEntity.this.setChanged(); }
            @Override public boolean canPlaceItem(int slot, ItemStack st) { return slot < in || sorterWriting; }
            @Override public boolean stillValid(Player p) {
                return level != null && level.getBlockEntity(worldPosition) == SortingCrateBlockEntity.this
                        && p.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64;
            }
            @Override public void clearContent() { at().clearContent(); }
        };
        all = new InvWrapper(items);
        ownInbox = new RangedWrapper(all, 0, in);
        inbox = new SpillingInbox();
        unsure = new RangedWrapper(all, in, size) {
            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
                sorterWriting = true;
                try { return super.insertItem(slot, stack, simulate); } finally { sorterWriting = false; }
            }
        };
        faceCaps = makeFaceCaps(); anyCap = LazyOptional.of(() -> inbox);
    }

    public CrateTier tier() { return tier; }

    // ---- crates feed the factory (redesign §9.3, mechanic 1) ----
    /** Whether this crate feeds the machine at {@code machine}: the first {@link com.aof.industry.ServerConfig#feedLimit}
     *  machines touching it, in a fixed face order (down, up, north, south, west, east). The Wrench shows which. */
    public boolean feeds(BlockPos machine) {
        if (level == null || !com.aof.industry.ServerConfig.CRATE_FEEDING.get()) return false;
        int limit = com.aof.industry.ServerConfig.feedLimit(tier), n = 0;
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            if (n >= limit) return false;
            BlockPos p = worldPosition.relative(d);
            if (level.getBlockEntity(p) instanceof com.aof.industry.machine.MachineBlockEntity) {
                if (p.equals(machine)) return true;
                n++;
            }
        }
        return false;
    }
    /** What a fed machine may take from: everything in the crate (the inbox and the unsure row). */
    public IItemHandler feedSource() { return all; }
    /** Where a fed machine's results go: the inbox, so they're sorted like anything else delivered. */
    public IItemHandler feedResults() { return inbox; }
    /** This crate's inbox alone, without spilling on to its depot. */
    public IItemHandler ownInbox() { return ownInbox; }

    /**
     * The inbox as hoppers, automation and backpacks see it: this crate's slots plus, on Iron-bound and up, one extra
     * always-empty "overflow" slot at the end. Inserters fill real slots first (they go in slot order, and stacking
     * inserters try matching and empty slots before it), so a stack only reaches the overflow slot when this crate is
     * full; from there it goes on to the depot.
     */
    private final class SpillingInbox implements IItemHandler {
        private boolean overflow() { return level != null && tier.atLeast(CrateTier.IRON); }
        @Override public int getSlots() { return ownInbox.getSlots() + (overflow() ? 1 : 0); }
        private boolean real(int slot) { return slot < ownInbox.getSlots(); }
        @Override public ItemStack getStackInSlot(int slot) { return real(slot) ? ownInbox.getStackInSlot(slot) : ItemStack.EMPTY; }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return real(slot) ? ownInbox.extractItem(slot, amount, simulate) : ItemStack.EMPTY; }
        @Override public int getSlotLimit(int slot) { return real(slot) ? ownInbox.getSlotLimit(slot) : 64; }
        @Override public boolean isItemValid(int slot, ItemStack s) { return !real(slot) || ownInbox.isItemValid(slot, s); }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (real(slot)) return ownInbox.insertItem(slot, stack, simulate);
            if (stack.isEmpty() || !overflow()) return stack;
            if (ItemHandlerHelper.insertItemStacked(ownInbox, stack.copy(), true).getCount() < stack.getCount()) return stack;   // room here still
            return Depot.insert(level, worldPosition, stack, simulate, true);
        }
    }

    /** Emberbrass and up: pull loose items nearby into the depot, faster with Speed, wider with Reach. */
    private void gather() {
        int every = Math.max(2, (int) Math.round(20 / speedFactor()));
        if (level.getGameTime() % every != 0) return;
        int r = gatherRadius();
        var box = new net.minecraft.world.phys.AABB(worldPosition).inflate(r);
        boolean took = false;
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box, it -> it.isAlive() && !it.hasPickUpDelay())) {
            ItemStack before = e.getItem();
            ItemStack left = Depot.insert(level, worldPosition, before.copy(), false, false);
            if (left.getCount() == before.getCount()) continue;
            took = true;
            if (left.isEmpty()) e.discard(); else e.setItem(left);
        }
        if (took && level instanceof net.minecraft.server.level.ServerLevel sl) {
            sl.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.ITEM_PICKUP, net.minecraft.sounds.SoundSource.BLOCKS, 0.3f, 1.4f);
            sl.sendParticles(net.minecraft.core.particles.ParticleTypes.SMALL_FLAME, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05, worldPosition.getZ() + 0.5, 3, 0.15, 0.02, 0.15, 0.005);
        }
    }
    public SimpleContainer upgradeContainer() { return upgrades; }
    /** The Sort button's mode (CrateSort.Mode ordinal), shared by everyone who opens this crate. */
    private int sortMode;
    public int sortMode() { return sortMode; }
    public void setSortMode(int m) { sortMode = Math.floorMod(m, CrateSort.Mode.values().length); setChanged(); }
    /** How many of an upgrade item are installed. */
    public int upgrades(net.minecraft.world.item.Item it) {
        int n = 0;
        for (int i = 0; i < tier.upgradeSlots(); i++) if (upgrades.getItem(i).is(it)) n++;
        return n;
    }
    public double speedFactor() { return Math.pow(1.5, Math.min(4, upgrades(Registry.SPEED_UPGRADE.get()))); }
    public int gatherRadius() { return 4 + 4 * Math.min(4, upgrades(Registry.REACH_UPGRADE.get())); }

    /** What players, hoppers and Leafy see: own storage, or the channel's shared one. */
    public net.minecraft.world.Container container() { return items; }
    /** Only this crate's own storage (what drops when it breaks; always empty while tuned). */
    public SimpleContainer ownContainer() { return own; }

    private net.minecraft.world.Container active() {
        if (channel != null && level instanceof net.minecraft.server.level.ServerLevel sl)       // always this crate's own dimension
            return ChannelStore.get(sl.getServer()).container(channel.in(sl.dimension().location().toString()));
        return own;
    }
    public ChannelStore.Key channel() { return channel; }
    /** Moonsilver only. Returns false (and changes nothing) if the crate's own storage isn't empty. */
    public boolean tune(ChannelStore.Key key) {
        if (tier != CrateTier.MOONSILVER || !own.isEmpty()) return false;
        channel = key;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        return true;
    }
    /** A crate carried to another dimension keeps its colours but joins that dimension's channel. */
    @Override public void onLoad() {
        super.onLoad();
        if (channel != null && level != null && !level.isClientSide) {
            String d = level.dimension().location().toString();
            if (!d.equals(channel.dim())) channel = channel.in(d);
        }
    }
    @Override public CompoundTag getUpdateTag() {
        CompoundTag t = super.getUpdateTag();
        if (channel != null) t.put("Channel", channel.save());
        t.putLong("LastDelivery", lastDelivery);
        return t;
    }
    @Override public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }
    public IItemHandler inbox() { return inbox; }

    // ---- lid animation: clients pop the lid when items arrive (bible §10). Every 4 ticks the inbox's total is
    // compared with last time; a rise records the tick and tells clients. Removals never open the lid. ----
    private int lastInboxCount = -1;
    private long lastDelivery = Long.MIN_VALUE / 2;
    private void watchDeliveries(long now) {
        int n = 0;
        for (int i = 0; i < ownInbox.getSlots(); i++) n += ownInbox.getStackInSlot(i).getCount();
        if (lastInboxCount >= 0 && n > lastInboxCount) {
            lastDelivery = now;
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        }
        lastInboxCount = n;
    }
    /** Game tick of the last time items arrived (for the lid). */
    public long lastDelivery() { return lastDelivery; }

    /** Client only: the tick the lid's current open-and-close started from. */
    private long lidOrigin = Long.MIN_VALUE / 2;
    /** Client: whether something sat on top when the lid last moved; it only rattles then, so it never cuts into it. */
    private boolean lidBlocked;
    /** Client: the lid opens from wherever it is (a delivery, or someone opening the crate). */
    private void popLid() {
        long now = level.getGameTime();
        double was = now - lidOrigin;
        boolean covered = coveredAbove();
        if (covered) {
            // under a backpack: the latch flips and the lid rattles; a rattle already going just carries on
            if (!lidBlocked || was >= com.aof.industry.anim.LidMotion.RATTLE_END) {
                if (!lidBlocked && was < com.aof.industry.anim.LidMotion.BOUNCE_END) {
                    // the lid is up from before the block was placed: let it finish its own way down
                } else {
                    lidBlocked = true;
                    lidOrigin = now;
                    sound(com.aof.industry.Registry.CRATE_LID_OPEN.get());
                    closeSoundAt = now + (long) com.aof.industry.anim.LatchMotion.shutTick(true);
                }
            }
        } else {
            // right after a rattle the lid waits for it to settle (-1), then pops open from shut (0)
            double s = lidBlocked ? (was < com.aof.industry.anim.LidMotion.RATTLE_END ? -1 : 0)
                    : com.aof.industry.anim.LidMotion.retrigger(was);
            if (s >= 0) {
                boolean fresh = lidBlocked || was >= com.aof.industry.anim.LidMotion.HOLD_END;
                lidBlocked = false;
                lidOrigin = now - (long) Math.floor(s);
                // the opening sound only when the lid was shut or shutting; a lid already up just stays up
                if (fresh) sound(com.aof.industry.Registry.CRATE_LID_OPEN.get());
                closeSoundAt = lidOrigin + (long) com.aof.industry.anim.LidMotion.CLOSE_END;
            }
        }
    }

    /** Client: how many players have the crate open (sent by the server); the lid stays up while anyone does, like a chest. */
    private int viewers;
    private double lidTime(float partial) {
        double t = level.getGameTime() - lidOrigin + partial;
        return viewers > 0 && !lidBlocked ? Math.min(t, com.aof.industry.anim.LidMotion.HOLD_END - 0.001) : t;
    }
    @Override public boolean triggerEvent(int id, int param) {
        if (id != 1) return super.triggerEvent(id, param);
        if (level != null && level.isClientSide) {
            int was = viewers; viewers = param;
            long now = level.getGameTime();
            if (was == 0 && viewers > 0) popLid();
            else if (was > 0 && viewers == 0 && !lidBlocked) {
                if (now - lidOrigin >= com.aof.industry.anim.LidMotion.OPEN_END) lidOrigin = now - (long) com.aof.industry.anim.LidMotion.HOLD_END;
                closeSoundAt = lidOrigin + (long) com.aof.industry.anim.LidMotion.CLOSE_END;
            }
        }
        return true;
    }
    /** Server: count the players looking inside and tell the clients. */
    private int openers;
    public void startOpen() { openers++; sendOpeners(); }
    public void stopOpen() { openers = Math.max(0, openers - 1); sendOpeners(); }
    private void sendOpeners() { if (level != null && !level.isClientSide) level.blockEvent(worldPosition, getBlockState().getBlock(), 1, openers); }

    public double lidAngle(float partial) {
        if (level == null) return 0;
        double t = lidTime(partial);
        return lidBlocked ? com.aof.industry.anim.LidMotion.rattle(t) : com.aof.industry.anim.LidMotion.angle(t);
    }
    public double latchAngle(float partial) {
        if (level == null) return 0;
        return com.aof.industry.anim.LatchMotion.angle(lidTime(partial), lidBlocked);
    }
    /** Anything with a shape in the block above (a backpack, a chest, a slab). */
    private boolean coveredAbove() {
        BlockPos up = worldPosition.above();
        return !level.getBlockState(up).getShape(level, up).isEmpty();
    }
    public IItemHandler unsure() { return unsure; }

    /** True while anything sits in the inbox or the unsure row: the crate shows it with its amber lamp. */
    public boolean waiting() {
        for (int i = 0; i < ownInbox.getSlots(); i++) if (!ownInbox.getStackInSlot(i).isEmpty()) return true;
        for (int i = 0; i < unsure.getSlots(); i++) if (!unsure.getStackInSlot(i).isEmpty()) return true;
        return false;
    }

    private void updateWaiting(BlockState state) {
        boolean w = waiting();
        if (level != null && state.hasProperty(SortingCrateBlock.WAITING) && state.getValue(SortingCrateBlock.WAITING) != w)
            level.setBlock(worldPosition, state.setValue(SortingCrateBlock.WAITING, w), net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
    }

    /** Once a second: empties a Sophisticated Backpack placed on top of the crate into the inbox. */
    /** Client: the tick the lid lands shut, for its sound. */
    private long closeSoundAt = Long.MIN_VALUE;
    public static void clientTick(Level level, BlockPos pos, BlockState state, SortingCrateBlockEntity crate) {
        if (crate.viewers > 0 && !crate.lidBlocked) return;                 // held open: no closing click yet
        if (crate.closeSoundAt != Long.MIN_VALUE && level.getGameTime() >= crate.closeSoundAt) {
            crate.closeSoundAt = Long.MIN_VALUE;
            crate.sound(com.aof.industry.Registry.CRATE_LID_CLOSE.get());
        }
    }
    private void sound(net.minecraft.sounds.SoundEvent e) {
        if (level == null) return;
        level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() + 0.8, worldPosition.getZ() + 0.5, e,
                net.minecraft.sounds.SoundSource.BLOCKS, 0.6f, 0.95f + level.random.nextFloat() * 0.1f, false);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, SortingCrateBlockEntity crate) {
        if (level.getGameTime() % 4 == (pos.asLong() & 3)) crate.watchDeliveries(level.getGameTime());
        if (crate.tier.atLeast(CrateTier.EMBERBRASS)) crate.gather();
        if (level.getGameTime() % 10 == (pos.asLong() & 7)) crate.updateWaiting(state);
        if (level.getGameTime() % 20 != (pos.asLong() & 15)) return;
        BlockPos up = pos.above();
        var key = ForgeRegistries.BLOCKS.getKey(level.getBlockState(up).getBlock());
        if (key == null || !key.getNamespace().equals("sophisticatedbackpacks")) return;
        BlockEntity be = level.getBlockEntity(up);
        if (be == null) return;
        be.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.DOWN).ifPresent(h -> pour(h, crate.inbox));
    }

    /** Moves everything that fits from {@code from} into {@code to}; returns how many stacks moved. */
    public static int pour(IItemHandler from, IItemHandler to) {
        int n = 0;
        for (int i = 0; i < from.getSlots(); i++) {
            ItemStack s = from.extractItem(i, 64, true);
            if (s.isEmpty()) continue;
            int fits = s.getCount() - ItemHandlerHelper.insertItemStacked(to, s, true).getCount();
            if (fits <= 0) continue;
            ItemHandlerHelper.insertItemStacked(to, from.extractItem(i, fits, false), false);
            n++;
        }
        return n;
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return new CrateMenu(id, inv, tier, items, upgrades, this); }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        NonNullList<ItemStack> list = NonNullList.withSize(tier.size(), ItemStack.EMPTY);
        for (int i = 0; i < tier.size(); i++) list.set(i, own.getItem(i));
        ContainerHelper.saveAllItems(tag, list);
        if (channel != null) tag.put("Channel", channel.save());
        tag.put("Upgrades", saveList(upgrades));
        if (sortMode != 0) tag.putInt("SortMode", sortMode);
        if (!faces.plain()) tag.putInt("Faces", faces.pack());
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        sortMode = Math.floorMod(tag.getInt("SortMode"), CrateSort.Mode.values().length);
        faces = com.aof.industry.wrench.Faces.unpack(tag.getInt("Faces"));
        if (tag.contains("LastDelivery")) {
            long d = tag.getLong("LastDelivery");
            if (d != lastDelivery && level != null && level.isClientSide) {
                // a new delivery: reopen the lid from wherever it is now, without a jump (anim/LidMotion.retrigger)
                popLid();
            }
            lastDelivery = d;
        }
        NonNullList<ItemStack> list = NonNullList.withSize(tier.size(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, list);
        for (int i = 0; i < tier.size(); i++) own.setItem(i, list.get(i));
        channel = tier == CrateTier.MOONSILVER && tag.contains("Channel") ? ChannelStore.Key.load(tag.getCompound("Channel")) : null;
        for (int i = 0; i < 4; i++) upgrades.setItem(i, ItemStack.EMPTY);
        net.minecraft.nbt.ListTag ups = tag.getList("Upgrades", 10);
        for (int i = 0; i < ups.size(); i++) {
            CompoundTag t = ups.getCompound(i);
            int slot = t.getByte("Slot") & 255;
            ItemStack s = ItemStack.of(t);
            if (slot < tier.upgradeSlots() && isCrateUpgrade(s)) { s.setCount(1); upgrades.setItem(slot, s); }
        }
    }

    static net.minecraft.nbt.ListTag saveList(SimpleContainer c) {
        net.minecraft.nbt.ListTag l = new net.minecraft.nbt.ListTag();
        for (int i = 0; i < c.getContainerSize(); i++) {
            if (c.getItem(i).isEmpty()) continue;
            CompoundTag t = new CompoundTag(); t.putByte("Slot", (byte) i); c.getItem(i).save(t); l.add(t);
        }
        return l;
    }

    @Override public <T> LazyOptional<T> getCapability(Capability<T> c, Direction side) {
        if (c == ForgeCapabilities.ITEM_HANDLER) return (side == null ? anyCap : faceCaps[side.get3DDataValue()]).cast();
        return super.getCapability(c, side);
    }
    /** Bottom = the unsure row, every other face = the inbox; each through that face's wrench setting. No side: the inbox, ungated. */
    @SuppressWarnings("unchecked")
    private LazyOptional<IItemHandler>[] makeFaceCaps() {
        LazyOptional<IItemHandler>[] out = new LazyOptional[6];
        for (Direction d : Direction.values()) {
            IItemHandler h = d == Direction.DOWN ? unsure : inbox;
            out[d.get3DDataValue()] = LazyOptional.of(() -> new com.aof.industry.wrench.FaceGate(h, () -> face(d)));
        }
        return out;
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); for (var h : faceCaps) h.invalidate(); anyCap.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); faceCaps = makeFaceCaps(); anyCap = LazyOptional.of(() -> inbox); }
}
