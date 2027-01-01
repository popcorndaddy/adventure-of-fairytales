package com.aof.industry.pipe;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * One Item Pipe. A pipe with an Output end takes items from that container and sends each lot to the nearest Import end
 * with room. The pipe that took the items looks after them until they arrive, so there's one place that saves them, draws
 * them and drops them. Nothing is ever lost: if the far end has filled up on the way they go to another end, then back
 * home, and if that's full too they wait in the pipe.
 */
public class ItemPipeBlockEntity extends BlockEntity {
    private static final int WAIT = 20, MAX_TRIPS = 128, KINDS = 9;

    /** Items on their way: from {@code at} (a pipe), entering by side {@code from}, along {@code turns}; the last turn is the
     *  side they leave by. {@code start} is the game time they set off. */
    public static final class Trip {
        public final ItemStack stack; public final BlockPos at; public final int from; public final byte[] turns; public long start;
        Trip(ItemStack stack, BlockPos at, int from, byte[] turns, long start) { this.stack = stack; this.at = at; this.from = from; this.turns = turns; this.start = start; }
        BlockPos last() { BlockPos p = at; for (int i = 0; i < turns.length - 1; i++) p = p.relative(Direction.from3DDataValue(turns[i])); return p; }
        Direction out() { return Direction.from3DDataValue(turns[turns.length - 1]); }
    }

    private static final Trip HOME = new Trip(ItemStack.EMPTY, BlockPos.ZERO, 0, new byte[]{0}, 0);   // "they're back where they came from"
    private final SideMode[] modes = new SideMode[6];
    /** Item Filters clipped onto ends, by side (null for none). An end lets in, or takes out, only what its filter allows. */
    private final com.aof.industry.filter.ItemFilter[] filters = new com.aof.industry.filter.ItemFilter[6];
    public com.aof.industry.filter.ItemFilter filter(Direction d) { return filters[d.get3DDataValue()]; }
    public void setFilter(Direction d, com.aof.industry.filter.ItemFilter f) { filters[d.get3DDataValue()] = f; filterChanged(); }
    public void filterChanged() { setChanged(); if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2); }
    private boolean lets(Direction d, ItemStack s) { var f = filters[d.get3DDataValue()]; return f == null || f.allows(s); }
    private final List<Trip> trips = new ArrayList<>();
    private int pace = 5;                       // ticks to cross one pipe (sent to clients, who don't have the server's settings file)
    private int wait;

    public ItemPipeBlockEntity(BlockPos pos, BlockState state) {
        super(Registry.ITEM_PIPE_BE.get(), pos, state);
        java.util.Arrays.fill(modes, SideMode.IMPORT);
    }

    public PipeTier tier() { return getBlockState().getBlock() instanceof ItemPipeBlock b ? b.tier : PipeTier.COPPER; }
    /** Items a pipe of this metal moves at a time. */
    private static int lot(PipeTier t) { return Math.max(1, t.items() * ServerConfig.PIPE_DELAY.get() / 20); }
    /** A run is as fast as its slowest pipe. */
    private PipeTier slowest(Routes.Route r) {
        PipeTier t = tier(); BlockPos p = worldPosition;
        for (byte d : r.turns()) { if (level.getBlockState(p).getBlock() instanceof ItemPipeBlock b) t = PipeTier.slower(t, b.tier); p = p.relative(Direction.from3DDataValue(d)); }
        return t;
    }
    public SideMode mode(Direction d) { return modes[d.get3DDataValue()]; }
    public List<Trip> trips() { return trips; }
    public int pace() { return pace; }

    /** Set one side and redraw both blocks. */
    public void setMode(Direction d, SideMode m) {
        modes[d.get3DDataValue()] = m;
        setChanged();
        if (level == null) return;
        level.setBlock(worldPosition, ItemPipeBlock.connect(getBlockState(), level, worldPosition), 3);
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
        wait = 0;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ItemPipeBlockEntity be) {
        boolean changed = false;
        if (!be.trips.isEmpty()) changed = be.deliver(level);
        if (--be.wait <= 0) {
            be.wait = ServerConfig.PIPE_DELAY.get();
            boolean output = false, moved = false;
            for (Direction d : Direction.values())
                if (ItemPipeBlock.link(state, d) == Link.OUTPUT) { output = true; moved |= be.takeLot(level, d); }
            if (output && !moved) be.wait = Math.max(be.wait, WAIT);             // nothing to do: look less often
            changed |= moved;
        }
        if (changed) { be.setChanged(); level.sendBlockUpdated(pos, state, state, 2); }
    }

    private static Routes.World world(Level level) {
        return new Routes.World() {
            @Override public Link[] links(long p) {
                BlockPos b = BlockPos.of(p);
                if (!level.isLoaded(b)) return null;
                BlockState s = level.getBlockState(b);
                if (!(s.getBlock() instanceof ItemPipeBlock)) return null;
                Link[] out = new Link[6];
                for (int i = 0; i < 6; i++) out[i] = s.getValue(ItemPipeBlock.SIDES[i]);
                return out;
            }
            @Override public long step(long p, int d) { return BlockPos.offset(p, Direction.from3DDataValue(d)); }
        };
    }

    private static IItemHandler container(Level level, BlockPos pipe, Direction side) {
        BlockPos at = pipe.relative(side);
        BlockEntity be = level.isLoaded(at) ? level.getBlockEntity(at) : null;
        return be == null ? null : PipeAccess.of(be, side.getOpposite());
    }

    private long nextLot;
    /** A conveyor runs into side {@code side}: send off one lot of what it brings, at the pipe's own pace. Returns what's left of it. */
    public ItemStack accept(ItemStack s, Direction side) { return accept(s, side, false); }
    /** Whether this pipe has an end on side {@code side} (turned on). */
    public boolean joined(Direction side) { return ItemPipeBlock.link(getBlockState(), side).end(); }
    /** {@code anyEnd}: a machine hands over what it made through any end that's turned on, not just an Output end. */
    public ItemStack accept(ItemStack s, Direction side, boolean anyEnd) {
        long now = level.getGameTime(); Link l = ItemPipeBlock.link(getBlockState(), side);
        if (now < nextLot || trips.size() >= MAX_TRIPS || (anyEnd ? !l.end() : l != Link.OUTPUT) || !lets(side, s)) return s;
        ItemStack lot = s.copyWithCount(Math.min(s.getCount(), lot(tier())));
        for (Routes.Route r : Routes.find(worldPosition.asLong(), world(level), ServerConfig.PIPE_LENGTH.get())) {
            int n = Math.min(lot(slowest(r)), room(level, r, lot, worldPosition.relative(side)));
            if (n <= 0) continue;
            trips.add(new Trip(lot.copyWithCount(n), worldPosition, side.get3DDataValue(), r.turns(), now));
            nextLot = now + ServerConfig.PIPE_DELAY.get(); setChanged(); level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
            return s.copyWithCount(s.getCount() - n);
        }
        return s;
    }

    /** How many of {@code s} {@link #accept(ItemStack, Direction, boolean)} would take right now, through any end on that side. */
    public int takes(ItemStack s, Direction side) {
        if (level.getGameTime() < nextLot || trips.size() >= MAX_TRIPS || !ItemPipeBlock.link(getBlockState(), side).end() || !lets(side, s)) return 0;
        ItemStack lot = s.copyWithCount(Math.min(s.getCount(), lot(tier())));
        for (Routes.Route r : Routes.find(worldPosition.asLong(), world(level), ServerConfig.PIPE_LENGTH.get())) { int n = Math.min(lot(slowest(r)), room(level, r, lot, worldPosition.relative(side))); if (n > 0) return n; }
        return 0;
    }
    /** An Import end this pipe's run reaches: the container's position, the container, and that end's filter (null for none). */
    public record End(BlockPos at, IItemHandler items, com.aof.industry.filter.ItemFilter filter) {}
    /** Every Import end reachable from this pipe, nearest first (the Sorting Station picks one). */
    public List<End> ends() {
        List<End> out = new ArrayList<>();
        for (Routes.Route r : Routes.find(worldPosition.asLong(), world(level), ServerConfig.PIPE_LENGTH.get())) {
            BlockPos pipe = BlockPos.of(r.pipe()); Direction side = Direction.from3DDataValue(r.side());
            IItemHandler h = container(level, pipe, side);
            if (h == null) continue;
            var f = level.getBlockEntity(pipe) instanceof ItemPipeBlockEntity e ? e.filters[side.get3DDataValue()] : null;
            out.add(new End(pipe.relative(side), h, f));
        }
        return out;
    }
    /** Like {@link #accept(ItemStack, Direction, boolean)} with any end, but only along a route that ends at {@code target}. */
    public ItemStack acceptToward(ItemStack s, Direction side, BlockPos target) {
        Link l = ItemPipeBlock.link(getBlockState(), side);
        if (trips.size() >= MAX_TRIPS || !l.end() || !lets(side, s)) return s;
        for (Routes.Route r : Routes.find(worldPosition.asLong(), world(level), ServerConfig.PIPE_LENGTH.get())) {
            if (!BlockPos.of(r.pipe()).relative(Direction.from3DDataValue(r.side())).equals(target)) continue;
            int n = room(level, r, s, worldPosition.relative(side));
            if (n <= 0) continue;
            trips.add(new Trip(s.copyWithCount(n), worldPosition, side.get3DDataValue(), r.turns(), level.getGameTime()));
            setChanged(); level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2);
            return s.copyWithCount(s.getCount() - n);
        }
        return s;
    }

    private int nextSlot;
    private int budget;
    /** One lot from the container on side {@code d}: as many stacks as the pipe's metal moves. */
    private boolean takeLot(Level level, Direction d) {
        budget = lot(tier()); boolean any = false;
        while (budget > 0 && take(level, d)) any = true;
        return any;
    }
    private boolean take(Level level, Direction d) {
        if (com.aof.industry.conveyor.ConveyorRules.runsInto(level, worldPosition.relative(d), worldPosition)) return false;       // it brings things here itself
        IItemHandler from = container(level, worldPosition, d);
        if (from == null || trips.size() >= MAX_TRIPS) return false;
        List<Routes.Route> routes = null;
        List<ItemStack> tried = new ArrayList<>();
        // it looks at up to KINDS kinds a lot, carrying on from where it stopped last time, so a chest full of things with nowhere to
        // go never hides the ones that have somewhere (owner, 24 Dec: "It took none of it")
        int slots = from.getSlots(), last = nextSlot - 1;
        for (int k = 0; k < slots && tried.size() < KINDS; k++) {
            int i = (nextSlot + k) % slots; last = i;
            ItemStack can = from.extractItem(i, Math.min(64, budget), true);
            if (can.isEmpty() || !lets(d, can) || tried.stream().anyMatch(t -> ItemStack.isSameItemSameTags(t, can))) continue;
            tried.add(can);
            if (routes == null) routes = Routes.find(worldPosition.asLong(), world(level), ServerConfig.PIPE_LENGTH.get());
            for (Routes.Route r : routes) {
                int cap = lot(slowest(r)), n = Math.min(cap, room(level, r, can, worldPosition.relative(d)));
                if (n <= 0) continue;
                ItemStack got = from.extractItem(i, n, false);
                if (got.isEmpty()) break;
                trips.add(new Trip(got, worldPosition, d.get3DDataValue(), r.turns(), level.getGameTime()));
                nextSlot = i; budget = cap < lot(tier()) ? 0 : budget - got.getCount();
                return true;
            }
        }
        if (slots > 0) nextSlot = (last + 1) % slots;
        return false;
    }

    /** How many of {@code s} fit at the end of {@code r}, counting what this pipe already has on the way there. */
    private int room(Level level, Routes.Route r, ItemStack s, BlockPos source) {
        BlockPos pipe = BlockPos.of(r.pipe()); Direction side = Direction.from3DDataValue(r.side());
        if (PipeAccess.sameStore(level, pipe.relative(side), source)) return 0;  // never back into the same container (either half)
        IItemHandler to = container(level, pipe, side);
        if (to == null) return 0;
        if (level.getBlockEntity(pipe) instanceof ItemPipeBlockEntity end && !end.lets(side, s)) return 0;   // that end's filter turns it away
        var onChest = com.aof.industry.filter.ChestFilter.of(level, pipe.relative(side));
        if (onChest != null && !onChest.allows(s)) return 0;                     // so does a filter clipped on the chest
        int coming = 0;
        for (Trip t : trips) if (ItemStack.isSameItemSameTags(t.stack, s) && t.last().relative(t.out()).equals(pipe.relative(side))) coming += t.stack.getCount();
        ItemStack all = s.copyWithCount(s.getCount() + coming);
        return Math.min(s.getCount(), all.getCount() - ItemHandlerHelper.insertItemStacked(to, all, true).getCount() - coming);
    }

    /** Hand over everything that has arrived. */
    private boolean deliver(Level level) {
        pace = ServerConfig.PIPE_PACE.get();
        long now = level.getGameTime();
        boolean changed = false;
        List<Trip> again = new ArrayList<>();
        for (Iterator<Trip> it = trips.iterator(); it.hasNext(); ) {
            Trip t = it.next();
            if (now < t.start + (long) t.turns.length * pace) continue;
            BlockPos p = t.at, broken = null; boolean loaded = level.isLoaded(p);
            BlockPos whole = p;
            for (int i = 0; i < t.turns.length && loaded && broken == null; i++) {
                if (!(level.getBlockState(p).getBlock() instanceof ItemPipeBlock)) broken = whole;
                whole = p;
                if (i < t.turns.length - 1) { p = p.relative(Direction.from3DDataValue(t.turns[i])); loaded = level.isLoaded(p); }
            }
            if (!loaded || !level.isLoaded(p.relative(t.out()))) continue;                       // wait for the chunk
            changed = true; it.remove();
            if (broken != null) { drop(level, broken, t.stack); continue; }                     // the pipe was broken on the way
            ItemStack left = t.stack;
            if (ItemPipeBlock.link(level.getBlockState(p), t.out()) == Link.IMPORT) {
                IItemHandler to = container(level, p, t.out());
                if (to != null) left = ItemHandlerHelper.insertItemStacked(to, left, false);
            }
            if (left.isEmpty()) continue;
            Trip next = reroute(level, p, t.out(), left, now);
            if (next == HOME) continue;
            if (next != null) { again.add(next); continue; }
            Trip waiting = new Trip(left, t.at, t.from, t.turns, now - (long) (t.turns.length) * pace + WAIT);   // full everywhere: try again in a second
            again.add(waiting);
        }
        trips.addAll(again);
        return changed;
    }

    /** Another end with room, or back into the container they came from. */
    private Trip reroute(Level level, BlockPos pipe, Direction out, ItemStack s, long now) {
        for (Routes.Route r : Routes.find(pipe.asLong(), world(level), ServerConfig.PIPE_LENGTH.get())) {
            if (r.pipe() == pipe.asLong() && r.side() == out.get3DDataValue()) continue;
            if (room(level, r, s, BlockPos.ZERO.below(100000)) >= s.getCount()) return new Trip(s, pipe, out.get3DDataValue(), r.turns(), now);
        }
        for (Direction d : Direction.values()) {
            if (ItemPipeBlock.link(getBlockState(), d) != Link.OUTPUT) continue;
            IItemHandler home = container(level, worldPosition, d);
            if (home == null || !ItemHandlerHelper.insertItemStacked(home, s, true).isEmpty()) continue;
            ItemHandlerHelper.insertItemStacked(home, s, false);
            return HOME;
        }
        return null;
    }

    private static void drop(Level level, BlockPos p, ItemStack s) { Containers.dropItemStack(level, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, s); }
    /** The pipe is gone: everything it was looking after falls out here. */
    void spill() {
        if (level != null && !level.isClientSide) {
            for (Trip t : trips) drop(level, worldPosition, t.stack);
            for (var f : filters) if (f != null) drop(level, worldPosition, new ItemStack(com.aof.industry.Registry.ITEM_FILTER.get()));
        }
        trips.clear(); java.util.Arrays.fill(filters, null);
    }

    // ---- saving and sending ----
    private void write(CompoundTag tag) {
        int m = 0; for (int i = 0; i < 6; i++) m |= modes[i].ordinal() << (2 * i);
        tag.putInt("Sides", m); tag.putInt("Pace", pace);
        ListTag l = new ListTag();
        for (Trip t : trips) {
            CompoundTag c = new CompoundTag();
            c.put("Item", t.stack.save(new CompoundTag())); c.putLong("At", t.at.asLong()); c.putByte("From", (byte) t.from);
            c.putByteArray("Turns", t.turns); c.putLong("Start", t.start);
            l.add(c);
        }
        tag.put("Trips", l);
        CompoundTag f = new CompoundTag();
        for (int i = 0; i < 6; i++) if (filters[i] != null) f.put(Direction.from3DDataValue(i).getName(), filters[i].save());
        if (!f.isEmpty()) tag.put("Filters", f);
    }
    @Override protected void saveAdditional(CompoundTag tag) { super.saveAdditional(tag); write(tag); }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        int m = tag.getInt("Sides"); for (int i = 0; i < 6; i++) modes[i] = SideMode.values()[Math.min(2, (m >> (2 * i)) & 3)];
        if (tag.contains("Pace")) pace = Math.max(1, tag.getInt("Pace"));
        CompoundTag f = tag.getCompound("Filters");
        for (int i = 0; i < 6; i++) { String k = Direction.from3DDataValue(i).getName(); filters[i] = f.contains(k) ? com.aof.industry.filter.ItemFilter.load(f.getList(k, Tag.TAG_STRING)) : null; }
        trips.clear();
        for (Tag x : tag.getList("Trips", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x; byte[] turns = c.getByteArray("Turns"); ItemStack s = ItemStack.of(c.getCompound("Item"));
            if (turns.length > 0 && !s.isEmpty()) trips.add(new Trip(s, BlockPos.of(c.getLong("At")), c.getByte("From"), turns, c.getLong("Start")));
        }
    }
    @Override public CompoundTag getUpdateTag() { CompoundTag t = new CompoundTag(); write(t); return t; }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    /** Items are drawn all along the run, not just here. */
    @Override public AABB getRenderBoundingBox() { return trips.isEmpty() ? new AABB(worldPosition).inflate(0.25) : INFINITE_EXTENT_AABB; }
}
