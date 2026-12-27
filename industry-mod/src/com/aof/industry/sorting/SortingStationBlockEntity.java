package com.aof.industry.sorting;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.conveyor.ConveyorBlockEntity;
import com.aof.industry.conveyor.ConveyorRules;
import com.aof.industry.filter.ItemFilter;
import com.aof.industry.pipe.ItemPipeBlockEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.wrapper.InvWrapper;

/**
 * The Sorting Station's brain. It holds up to 54 stacks waiting to be sorted, fed from a backpack hung on its glass, a backpack placed
 * against its front, or its screen. Every pace it picks one waiting stack and a place for it ({@link SortRules}), lifts it
 * through the glass column ({@link SortMotion}) and hands it to the pipe or belt on the pillar face that reaches that place.
 * It sends each item once and never pulls from chests. What can't go anywhere waits, and the screen says why.
 */
public class SortingStationBlockEntity extends BaseContainerBlockEntity {
    public static final int SIZE = 54, PULL = 16, RESCAN = 40, MOST_FLYING = 6;
    private NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    /** Where each item lives, learned from what the chests hold and kept when a chest runs dry. */
    private final Map<Item, long[]> homes = new HashMap<>();
    private final List<Flight> flights = new ArrayList<>();
    private List<Notice> notices = List.of();
    private int clock, start;
    private long scanned = -RESCAN;
    private List<Dest> dests = List.of();
    private boolean sinceScan;

    /** A pillar face with a pipe or belt on it: side -1 is pillar 0 (model x = 0), +1 the other; face END, FRONT or BACK. */
    public record Way(int side, int face, BlockPos next, Direction out) {}
    /** A container the station can reach, and the ways that lead there. */
    record Dest(BlockPos at, IItemHandler items, ItemFilter filter, List<Way> via) {}
    /** An item on its way through the column. {@code given}: already handed to the pipe or belt (it's only being drawn now). */
    public static final class Flight {
        public final ItemStack stack; public final int side, face; public final long start; final BlockPos to; final Way way; boolean given;
        Flight(ItemStack s, Way w, BlockPos to, long start) { this.stack = s; this.side = w.side(); this.face = w.face(); this.way = w; this.to = to; this.start = start; }
        Flight(ItemStack s, int side, int face, long start) { this.stack = s; this.side = side; this.face = face; this.start = start; this.way = null; this.to = null; }
    }
    /** Something that can't be sorted yet: the item, why (full, waiting, no way out), and the full chest if any. */
    public record Notice(Item item, SortRules.Why why, BlockPos at) {}

    /** Owner, 26 Dec: a backpack hangs on the front glass while it empties (the glass spans both pillars, so a placed backpack
     *  couldn't sit on it). Right-click with a backpack to hang it, right-click the glass again to take it back. */
    private ItemStack pack = ItemStack.EMPTY;
    public ItemStack pack() { return pack; }
    /** Hangs this backpack (the stack is moved in); false if one already hangs there. */
    boolean hang(ItemStack backpack) {
        if (!pack.isEmpty() || !isBackpack(backpack)) return false;
        pack = backpack.split(1); sync(); return true;
    }
    /** Takes the hanging backpack down (empty if none). */
    ItemStack unhang() { ItemStack p = pack; pack = ItemStack.EMPTY; if (!p.isEmpty()) sync(); return p; }

    public SortingStationBlockEntity(BlockPos p, BlockState s) { super(Registry.SORTING_STATION_BE.get(), p, s); }
    public List<Flight> flights() { return flights; }
    public List<Notice> notices() { return notices; }
    public Direction front() { return getBlockState().getValue(SortingStationBlock.FACING); }

    // ---- filling ----
    static boolean isBackpack(ItemStack s) {
        return !s.isEmpty() && "sophisticatedbackpacks".equals(BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace())
                && s.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent();
    }
    private int drain(IItemHandler from, int most) {
        IItemHandler to = new InvWrapper(this); int moved = 0;
        for (int i = 0; i < from.getSlots() && moved < most; i++) {
            ItemStack s = from.extractItem(i, Math.min(64, most - moved), true);
            if (s.isEmpty()) continue;
            int fits = s.getCount() - ItemHandlerHelper.insertItemStacked(to, s, true).getCount();
            if (fits <= 0) continue;
            ItemStack got = from.extractItem(i, fits, false);
            ItemHandlerHelper.insertItemStacked(to, got, false);
            moved += got.getCount();
        }
        if (moved > 0) setChanged();
        return moved;
    }
    /** A backpack placed against the front of either pillar's bottom (owner, 21 Dec 17:05: "on the front glass portion"). */
    private void pullFromBackpacks(Level l) {
        Direction front = front();
        for (int across = 0; across < 2; across++) {
            BlockPos at = SortingStationBlock.partPos(worldPosition, front, across * 2).relative(front);
            if (!"sophisticatedbackpacks".equals(BuiltInRegistries.BLOCK.getKey(l.getBlockState(at).getBlock()).getNamespace())) continue;
            BlockEntity be = l.getBlockEntity(at);
            if (be != null) be.getCapability(ForgeCapabilities.ITEM_HANDLER, front.getOpposite()).ifPresent(h -> drain(h, PULL));
        }
    }

    // ---- finding where things can go ----
    /** The pillar faces, side by side: each pillar's end, front and back. */
    List<Way> ways(Level l) {
        List<Way> out = new ArrayList<>(); Direction front = front(), right = SortingStationBlock.right(front);
        for (int across = 0; across < 2; across++) {
            BlockPos base = SortingStationBlock.partPos(worldPosition, front, across * 2);
            int side = across == 0 ? -1 : 1;
            Direction[] faces = {across == 0 ? right.getOpposite() : right, front, front.getOpposite()};
            for (int face = 0; face < 3; face++) {
                BlockPos n = base.relative(faces[face]);
                BlockEntity be = l.isLoaded(n) ? l.getBlockEntity(n) : null;
                if (be instanceof ItemPipeBlockEntity || be instanceof ConveyorBlockEntity) out.add(new Way(side, face, n, faces[face]));
            }
        }
        return out;
    }
    private void scan(Level l) {
        Map<BlockPos, Dest> found = new LinkedHashMap<>();
        for (Way w : ways(l)) {
            BlockEntity be = l.getBlockEntity(w.next());
            if (be instanceof ItemPipeBlockEntity pipe) {
                for (ItemPipeBlockEntity.End e : pipe.ends()) {
                    if (isPart(e.at())) continue;
                    found.computeIfAbsent(e.at(), k -> new Dest(k, e.items(), e.filter(), new ArrayList<>())).via().add(w);
                }
            } else if (be instanceof ConveyorBlockEntity) {
                for (BlockPos e : ConveyorRules.lineEnds(l, w.next(), ServerConfig.SORTER_REACH.get())) {
                    IItemHandler h = open(l, e);
                    if (h == null || isPart(e)) continue;
                    found.computeIfAbsent(e, k -> new Dest(k, h, null, new ArrayList<>())).via().add(w);
                }
            }
        }
        dests = List.copyOf(found.values());
    }
    private static IItemHandler open(Level l, BlockPos p) {
        BlockEntity be = l.isLoaded(p) ? l.getBlockEntity(p) : null;
        return be == null ? null : be.getCapability(ForgeCapabilities.ITEM_HANDLER, Direction.UP).orElse(null);
    }
    private boolean isPart(BlockPos p) { return level.getBlockState(p).getBlock() instanceof SortingStationBlock; }

    // ---- the work ----
    public static void serverTick(Level l, BlockPos pos, BlockState st, SortingStationBlockEntity be) { be.tick(l); }
    private void tick(Level l) {
        long now = l.getGameTime();
        boolean changed = false;
        for (var it = flights.iterator(); it.hasNext(); ) {          // hand over items reaching their port; forget finished ones
            Flight f = it.next(); float t = now - f.start;
            if (!f.given && t >= SortMotion.OUT) { give(l, f); f.given = true; changed = true; }
            if (t >= SortMotion.LENGTH) { it.remove(); changed = true; }
        }
        if (++clock % 10 == 0) { pullFromBackpacks(l); if (!pack.isEmpty()) pack.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(h -> drain(h, PULL)); }
        if (now - scanned >= RESCAN) { scan(l); scanned = now; sinceScan = true; }
        if (clock >= ServerConfig.SORTER_PACE.get()) { clock = 0; changed |= sendOne(l, now); }
        if (changed) sync();
    }
    /** Picks the next waiting stack that has somewhere to go and starts it on its way. */
    private boolean sendOne(Level l, long now) {
        int flying = 0; for (Flight f : flights) if (!f.given) flying++;
        List<Notice> found = new ArrayList<>();
        boolean sent = false;
        if (sinceScan || !isEmpty()) {
            for (int k = 0; k < SIZE; k++) {
                int i = (start + k) % SIZE; ItemStack s = items.get(i);
                if (s.isEmpty() || found.stream().anyMatch(n -> n.item() == s.getItem())) continue;
                ItemStack lot = s.copyWithCount(Math.min(s.getCount(), ServerConfig.SORTER_LOT.get()));
                if (dests.isEmpty()) { note(found, new Notice(s.getItem(), SortRules.Why.NO_WAY, null)); continue; }
                List<SortRules.Spot> spots = new ArrayList<>(dests.size());
                for (Dest d : dests) spots.add(spot(d, lot));
                SortRules.Choice c = SortRules.choose(spots, homes.get(s.getItem()));
                if (!c.sends()) { note(found, new Notice(s.getItem(), c.why(), c.full() >= 0 ? dests.get(c.full()).at() : null)); continue; }
                if (sent || flying >= MOST_FLYING) continue;            // one a pace; the rest only get their notices checked
                Dest d = dests.get(c.to());
                if (c.why() == SortRules.Why.HERE || c.why() == SortRules.Why.FAMILY || c.why() == SortRules.Why.FILTER)
                    homes.put(s.getItem(), new long[]{d.at().getX(), d.at().getY(), d.at().getZ()});
                Way w = d.via().get(0);
                flights.add(new Flight(lot, w, d.at(), now));
                s.shrink(lot.getCount()); if (s.isEmpty()) items.set(i, ItemStack.EMPTY);
                l.playSound(null, worldPosition.relative(SortingStationBlock.right(front())), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.5f, 1.3f);
                sent = true; start = (i + 1) % SIZE; setChanged();
            }
        }
        sinceScan = false;
        boolean noticesChanged = !found.equals(notices);
        notices = found;
        return sent || noticesChanged;
    }
    private static void note(List<Notice> l, Notice n) { if (l.stream().noneMatch(o -> o.item() == n.item())) l.add(n); }
    private SortRules.Spot spot(Dest d, ItemStack lot) {
        SortRules.Spot s = new SortRules.Spot(d.at().getX(), d.at().getY(), d.at().getZ());
        ResourceLocation fam = Families.of(lot.getItem());
        boolean empty = true;
        for (int i = 0; i < d.items().getSlots(); i++) {
            ItemStack in = d.items().getStackInSlot(i);
            if (in.isEmpty()) continue;
            empty = false;
            if (in.getItem() == lot.getItem()) s.has += in.getCount();
            if (fam != null && fam.equals(Families.of(in.getItem()))) s.family += in.getCount();
        }
        s.empty = empty;
        s.room = lot.getCount() - ItemHandlerHelper.insertItemStacked(d.items(), lot, true).getCount();
        if (d.filter() != null && !d.filter().isEmpty()) { s.filtered = true; s.takes = d.filter().allows(lot); }
        var onChest = com.aof.industry.filter.ChestFilter.of(level, d.at());           // a filter clipped on the chest itself
        if (onChest != null && !onChest.isEmpty()) { s.takes = (s.filtered ? s.takes : true) && onChest.allows(lot); s.filtered = true; }
        return s;
    }
    /** At the port: into the pipe toward its chest, or onto the belt. What isn't taken comes back to wait. */
    private void give(Level l, Flight f) {
        ItemStack left = f.stack.copy();
        BlockEntity be = l.getBlockEntity(f.way.next());
        if (be instanceof ItemPipeBlockEntity pipe) left = pipe.acceptToward(left, f.way.out().getOpposite(), f.to);
        else if (be instanceof ConveyorBlockEntity) {
            ItemStack s = left; left = be.getCapability(ForgeCapabilities.ITEM_HANDLER, f.way.out().getOpposite()).map(h -> ItemHandlerHelper.insertItem(h, s, false)).orElse(s);
        }
        if (left.getCount() < f.stack.getCount())
            l.playSound(null, f.way.next(), SoundEvents.AMETHYST_CLUSTER_STEP, SoundSource.BLOCKS, 0.6f, 1.6f);
        if (!left.isEmpty()) {
            ItemStack back = ItemHandlerHelper.insertItemStacked(new InvWrapper(this), left, false);
            if (!back.isEmpty()) Containers.dropItemStack(l, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, back);
        }
    }
    /** Broken: everything it holds, and anything still in the column, falls out. */
    void spill() {
        if (level == null || level.isClientSide) return;
        Containers.dropContents(level, worldPosition, this);
        if (!pack.isEmpty()) { Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, pack); pack = ItemStack.EMPTY; }
        for (Flight f : flights) if (!f.given) Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, f.stack);
        flights.clear(); items.clear();
    }

    void open(ServerPlayer p) { net.minecraftforge.network.NetworkHooks.openScreen(p, this, b -> b.writeBlockPos(worldPosition)); }
    private void sync() { setChanged(); if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2); }

    // ---- a plain 54-slot container ----
    @Override public int getContainerSize() { return SIZE; }
    @Override public boolean isEmpty() { for (ItemStack s : items) if (!s.isEmpty()) return false; return true; }
    @Override public ItemStack getItem(int i) { return items.get(i); }
    @Override public ItemStack removeItem(int i, int n) { ItemStack s = ContainerHelper.removeItem(items, i, n); if (!s.isEmpty()) setChanged(); return s; }
    @Override public ItemStack removeItemNoUpdate(int i) { return ContainerHelper.takeItem(items, i); }
    @Override public void setItem(int i, ItemStack s) { items.set(i, s); if (s.getCount() > getMaxStackSize()) s.setCount(getMaxStackSize()); setChanged(); }
    @Override public boolean stillValid(Player p) { return net.minecraft.world.Container.stillValidBlockEntity(this, p); }
    @Override public void clearContent() { items.clear(); }
    @Override protected Component getDefaultName() { return Component.translatable("block.aof_industry.sorting_station"); }
    @Override protected AbstractContainerMenu createMenu(int id, Inventory inv) { return new SortingStationMenu(id, inv, this, worldPosition); }

    // ---- saving and sending ----
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t); ContainerHelper.saveAllItems(t, items);
        CompoundTag h = new CompoundTag();
        homes.forEach((item, p) -> h.putLongArray(BuiltInRegistries.ITEM.getKey(item).toString(), p));
        t.put("Homes", h);
        ListTag fl = new ListTag();
        for (Flight f : flights) if (!f.given) fl.add(f.stack.save(new CompoundTag()));     // still in the column: kept, so nothing is lost
        t.put("Lifting", fl);
        if (!pack.isEmpty()) t.put("Pack", pack.save(new CompoundTag()));
    }
    @Override public void load(CompoundTag t) {
        super.load(t);
        items = NonNullList.withSize(SIZE, ItemStack.EMPTY); ContainerHelper.loadAllItems(t, items);
        pack = t.contains("Pack") ? ItemStack.of(t.getCompound("Pack")) : ItemStack.EMPTY;
        homes.clear();
        CompoundTag h = t.getCompound("Homes");
        for (String k : h.getAllKeys()) BuiltInRegistries.ITEM.getOptional(new ResourceLocation(k)).ifPresent(i -> homes.put(i, h.getLongArray(k)));
        for (Tag e : t.getList("Lifting", Tag.TAG_COMPOUND)) {                   // back to waiting after a reload
            ItemStack s = ItemStack.of((CompoundTag) e);
            ItemStack back = ItemHandlerHelper.insertItemStacked(new InvWrapper(this), s, false);
            if (!back.isEmpty()) items.set(SIZE - 1, back);
        }
    }
    /** To clients: what's in the column and the notices (the screen and the renderer read them). */
    @Override public CompoundTag getUpdateTag() {
        CompoundTag t = new CompoundTag();
        ListTag fl = new ListTag();
        for (Flight f : flights) {
            CompoundTag c = new CompoundTag();
            c.put("Item", f.stack.copyWithCount(1).save(new CompoundTag())); c.putByte("Side", (byte) f.side); c.putByte("Face", (byte) f.face); c.putLong("Start", f.start);
            fl.add(c);
        }
        t.put("Flights", fl);
        ListTag nl = new ListTag();
        for (Notice n : notices) {
            CompoundTag c = new CompoundTag();
            c.putString("Item", BuiltInRegistries.ITEM.getKey(n.item()).toString()); c.putByte("Why", (byte) n.why().ordinal());
            if (n.at() != null) c.putLong("At", n.at().asLong());
            nl.add(c);
        }
        t.put("Notices", nl);
        if (!pack.isEmpty()) t.put("Pack", pack.copyWithCount(1).save(new CompoundTag()));   // drawn on the glass (its contents stay on the server)
        return t;
    }
    @Override public void handleUpdateTag(CompoundTag t) {
        if (!t.contains("Flights")) { load(t); return; }
        flights.clear();
        for (Tag e : t.getList("Flights", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) e;
            flights.add(new Flight(ItemStack.of(c.getCompound("Item")), c.getByte("Side"), c.getByte("Face"), c.getLong("Start")));
        }
        List<Notice> nl = new ArrayList<>();
        for (Tag e : t.getList("Notices", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) e;
            nl.add(new Notice(BuiltInRegistries.ITEM.get(new ResourceLocation(c.getString("Item"))), SortRules.Why.values()[c.getByte("Why")],
                    c.contains("At") ? BlockPos.of(c.getLong("At")) : null));
        }
        notices = nl;
        pack = t.contains("Pack") ? ItemStack.of(t.getCompound("Pack")) : ItemStack.EMPTY;
    }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public void onDataPacket(net.minecraft.network.Connection net, ClientboundBlockEntityDataPacket pkt) { if (pkt.getTag() != null) handleUpdateTag(pkt.getTag()); }
    /** No hoppers or pipes reach into it: things go in from a backpack or by hand, and leave only by being sorted. */
    @Override public <T> net.minecraftforge.common.util.LazyOptional<T> getCapability(net.minecraftforge.common.capabilities.Capability<T> c, Direction side) {
        return c == ForgeCapabilities.ITEM_HANDLER ? net.minecraftforge.common.util.LazyOptional.empty() : super.getCapability(c, side);
    }
    @Override public AABB getRenderBoundingBox() { return new AABB(worldPosition).inflate(2.5); }
}
