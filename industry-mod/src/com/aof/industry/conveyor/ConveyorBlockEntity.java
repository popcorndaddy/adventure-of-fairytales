package com.aof.industry.conveyor;

import static com.aof.industry.conveyor.BeltPath.*;

import com.aof.industry.Registry;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.pipe.PipeAccess;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * What rides on one piece of belt. Items move a step (a pixel) a tick and hand themselves on to the next piece. Both sides run the same
 * rules, so the server only speaks up when something a client can't know happens (an item put on, taken off or swallowed by a machine)
 * and now and then to put any difference right.
 * Walkthrough, 23 Dec: Item Filters go on chests, not belts. A belt passing a chest (or other storage) with a filter on it drops in
 * every item the filter names, through a short side chute; when that chest is full the item rides on to the next chest labelled for
 * it. It never puts anything in a chest labelled for something else. Owner, 26 Dec: chests with no filter beside it take what no
 * labelled chest wants, the two sides in turn. What nothing took goes into whatever stands at the belt's end. At a split, an item takes
 * the way that leads to a chest labelled for it.
 */
public final class ConveyorBlockEntity extends BlockEntity {
    /** The least room between two items, and the most a piece holds. */
    public static final int GAP = 8, MOST = 6;
    /** One stack on the belt. {@code to} is -1 until a split has sent it one way. */
    public static final class Ride {
        public final int id; public ItemStack stack; public int pos, from, to; public boolean moved; private long last, since;
        Ride(int id, ItemStack stack, int pos, int from, int to) { this.id = id; this.stack = stack; this.pos = pos; this.from = from; this.to = to; }
    }
    private final List<Ride> rides = new ArrayList<>();                    // the one furthest along first
    private int turn, lastIn = -1;
    private List<ConveyorRules.Exit> exits; private BlockState exitsFor; private long exitsAt;
    private LazyOptional<IItemHandler> handler = LazyOptional.of(Slots::new);
    /** An Item Filter clipped on before the walkthrough (belts no longer take them): it drops off as an item. */
    private boolean oldFilter;
    /** The labels found down each way out of a split, looked up now and then (by exit side). */
    private final java.util.Map<Integer, Ahead> ahead = new java.util.HashMap<>(); private long aheadAt = -1;
    /** What lies down one way: the labels on chests beside it, and what stands at its ends (a null label: storage with no filter). */
    record Ahead(List<com.aof.industry.filter.ItemFilter> labels, List<com.aof.industry.filter.ItemFilter> ends) {
        boolean names(ItemStack s) { for (var f : labels) if (f.names(s)) return true; return false; }
        /** Every end is a chest labelled for other things: an item sent this way would only wait at the end. */
        boolean refuses(ItemStack s) {
            if (ends.isEmpty()) return false;
            for (var f : ends) if (f == null || f.allows(s)) return false;
            return true;
        }
    }

    public ConveyorBlockEntity(BlockPos p, BlockState s) { super(Registry.CONVEYOR_BE.get(), p, s); }
    public List<Ride> rides() { return rides; }
    public int shape() { return getBlockState().getValue(ConveyorBlock.SHAPE); }
    public Direction facing() { return getBlockState().getValue(ConveyorBlock.FACING); }
    private List<ConveyorRules.Exit> exits() {
        long now = level.getGameTime();
        if (exits == null || exitsFor != getBlockState() || now - exitsAt > 20) { exits = ConveyorRules.exits(level, worldPosition); exitsFor = getBlockState(); exitsAt = now; }
        return exits;
    }
    private ConveyorBlockEntity at(BlockPos p) { return level.isLoaded(p) && level.getBlockEntity(p) instanceof ConveyorBlockEntity c ? c : null; }
    private void sync() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2); }

    // ---- moving ----
    static void tick(Level level, BlockPos pos, BlockState state, ConveyorBlockEntity be) {
        if (be.oldFilter && !level.isClientSide) { be.oldFilter = false; Block.popResource(level, pos, new ItemStack(Registry.ITEM_FILTER.get())); be.setChanged(); }
        be.run(level.getGameTime());
    }
    private void run(long now) {
        if (rides.isEmpty()) return;
        int s = shape(), end = length(s); boolean split = splits(s), changed = false;
        for (int i = 0; i < rides.size(); i++) {
            Ride r = rides.get(i);
            if (r.last == now) continue;
            r.last = now; r.pos = Math.min(r.pos, end);
            int cap = end;
            if (split && r.to < 0) { if (r.pos >= 2 && !choose(r)) cap = 2; }
            for (int k = i - 1; k >= 0; k--) { Ride a = rides.get(k); if (!split || a.to == r.to || a.to < 0 || r.to < 0 || a.pos < GAP) { cap = Math.min(cap, a.pos - GAP); break; } }
            r.moved = r.pos < cap;
            if (r.moved) r.pos++;
            if (!level.isClientSide && r.moved && r.pos == end / 2 && flat(s) && offer(r)) { changed = true; if (r.stack.isEmpty()) { rides.remove(i--); continue; } }
            if (r.pos >= end) {
                int left = leave(r, now);
                if (left != 0) changed |= left == 2;
                if (left == 1 || r.stack.isEmpty()) { rides.remove(i--); setChanged(); }
            }
        }
        if (changed || !level.isClientSide && (now + worldPosition.hashCode()) % 100 == 0) sync();
    }
    /** A split takes turns; a way that's full, or has one waiting on it already, is passed over. An item first takes a way that leads
     *  to a chest labelled for it (waiting for it if it's only busy); with none, any way. */
    private boolean choose(Ride r) {
        var out = exits();
        boolean labelled = false, open = false;
        for (var e : out) { if (ahead(e).names(r.stack)) labelled = true; if (!ahead(e).refuses(r.stack)) open = true; }
        for (int k = 0; k < out.size(); k++) {
            var e = out.get((turn + k) % out.size()); var next = at(e.pos());
            if (labelled ? !ahead(e).names(r.stack) : open && ahead(e).refuses(r.stack)) continue;
            if (next == null || next.full() || rides.stream().anyMatch(o -> o != r && o.to == e.side())) continue;
            r.to = e.side(); turn = (turn + k + 1) % out.size();
            return true;
        }
        return false;
    }
    /** What lies down the way out {@code e} (up to 64 pieces of belt along), looked up again every two seconds. */
    private Ahead ahead(ConveyorRules.Exit e) {
        long now = level.getGameTime();
        if (now - aheadAt > 40) { ahead.clear(); aheadAt = now; }
        return ahead.computeIfAbsent(e.side(), k -> along(level, e.pos(), 64));
    }
    /** The chest labels beside the belts from {@code start} on, and what stands at their ends. */
    static Ahead along(Level l, BlockPos start, int most) {
        List<com.aof.industry.filter.ItemFilter> out = new ArrayList<>(), ends = new ArrayList<>(); java.util.Set<BlockPos> seen = new java.util.HashSet<>();
        java.util.ArrayDeque<BlockPos> q = new java.util.ArrayDeque<>(); q.add(start);
        while (!q.isEmpty() && seen.size() < most) {
            BlockPos p = q.poll();
            if (!l.isLoaded(p) || !ConveyorRules.belt(l, p) || !seen.add(p)) continue;
            BlockState st = l.getBlockState(p);
            if (flat(st.getValue(ConveyorBlock.SHAPE))) for (int k = LEFT; k <= RIGHT; k += RIGHT - LEFT) {
                var f = com.aof.industry.filter.ChestFilter.of(l, p.relative(ConveyorRules.side(st.getValue(ConveyorBlock.FACING), k)));
                if (f != null) out.add(f);
            }
            var ex = ConveyorRules.exits(l, p);
            if (ex.isEmpty()) {
                BlockPos end = ConveyorRules.endPos(l, p);
                if (end != null) { var f = com.aof.industry.filter.ChestFilter.of(l, end); ends.add(f); if (f != null) out.add(f); }
            }
            for (var x : ex) q.add(x.pos());
        }
        return new Ahead(out, ends);
    }
    /** 0 still here, 1 rode on to the next belt, 2 (some of it) went into what stands at the end. */
    private int leave(Ride r, long now) {
        var out = exits(); int to = r.to < 0 ? out.isEmpty() ? AHEAD : out.get(0).side() : r.to;
        for (var e : out) if (e.side() == to) {
            var next = at(e.pos());
            if (next == null || !next.enter(r, e.move(), now)) return 0;
            return 1;
        }
        if (!out.isEmpty()) { r.to = -1; return 0; }                        // the way it was sent has gone
        if (level.isClientSide || (now + worldPosition.asLong()) % 4 != 0) return 0;
        int was = r.stack.getCount(); BlockPos on = climb(shape()) < 0 ? worldPosition.below() : worldPosition.relative(facing());
        BlockPos endAt = ConveyorRules.endPos(level, worldPosition);
        if (endAt != null) { var lf = com.aof.industry.filter.ChestFilter.of(level, endAt); if (lf != null && !lf.allows(r.stack)) return 0; }   // a chest labelled for other things: it waits
        if (level.isLoaded(on) && level.getBlockEntity(on) instanceof com.aof.industry.pipe.ItemPipeBlockEntity pipe) r.stack = pipe.accept(r.stack, climb(shape()) < 0 ? Direction.UP : facing().getOpposite());
        else {
            IItemHandler h = ConveyorRules.end(level, worldPosition);
            if (h == null) return 0;
            r.stack = ItemHandlerHelper.insertItemStacked(h, r.stack, false);
        }
        return r.stack.getCount() < was ? 2 : 0;
    }
    /** Machines beside the belt help themselves to what they can use as it goes by; chests beside it whose label names the item take
     *  it through the side chute. Owner, 26 Dec: chests with no filter beside it take items too, single, double or modded (Ender
     *  Chests are passed by: whose inventory would it be?); the two sides take turns, so a belt between two chests splits into both.
     *  A chest with no filter leaves an item alone when a chest further on is labelled for it, and a chest labelled for other things
     *  never takes it. */
    private int nextSide;
    private boolean offer(Ride r) {
        boolean any = false; Direction f = facing();
        int[] sides = {LEFT, RIGHT};
        for (int k : sides) {                                                   // machines, and chests labelled for it
            if (r.stack.isEmpty()) break;
            Direction d = ConveyorRules.side(f, k); BlockPos q = worldPosition.relative(d); BlockEntity be = level.getBlockEntity(q);
            if (be == null || be instanceof ConveyorBlockEntity) continue;
            IItemHandler h;
            if (be instanceof MachineBlockEntity m) h = PipeAccess.of(m, d.getOpposite());
            else { var lf = com.aof.industry.filter.ChestFilter.of(level, q); if (lf == null || !lf.names(r.stack)) continue; h = PipeAccess.of(be, d.getOpposite()); }
            if (put(r, h, q, be)) any = true;
        }
        if (r.stack.isEmpty() || labelledAhead(r.stack)) return any;
        for (int n = 0; n < 2 && !r.stack.isEmpty(); n++) {                    // then chests with no filter, the sides taking turns
            int k = sides[(nextSide + n) % 2];
            Direction d = ConveyorRules.side(f, k); BlockPos q = worldPosition.relative(d); BlockEntity be = level.getBlockEntity(q);
            if (be == null || be instanceof ConveyorBlockEntity || be instanceof MachineBlockEntity || com.aof.industry.filter.ChestFilter.of(level, q) != null) continue;
            if (put(r, PipeAccess.of(be, d.getOpposite()), q, be)) { any = true; nextSide = (nextSide + n + 1) % 2; }
        }
        return any;
    }
    private boolean put(Ride r, IItemHandler h, BlockPos q, BlockEntity be) {
        if (h == null) return false;
        int was = r.stack.getCount(); r.stack = ItemHandlerHelper.insertItemStacked(h, r.stack, false);
        if (r.stack.getCount() >= was) return false;
        if (!(be instanceof MachineBlockEntity)) level.playSound(null, q, net.minecraft.sounds.SoundEvents.ITEM_FRAME_ADD_ITEM, net.minecraft.sounds.SoundSource.BLOCKS, 0.25f, 1.4f);
        return true;
    }
    /** Whether a chest further along any way out of this belt is labelled for it. */
    private boolean labelledAhead(ItemStack s) { for (var e : exits()) if (ahead(e).names(s)) return true; return false; }
    /** Whether storage that takes items stands beside this belt on side {@code k} (LEFT or RIGHT): clients draw a chute into it. */
    public boolean feeds(int k) {
        if (level == null || !flat(shape())) return false;
        Direction d = ConveyorRules.side(facing(), k); BlockEntity be = level.getBlockEntity(worldPosition.relative(d));
        if (be == null || be instanceof ConveyorBlockEntity) return false;
        if (be instanceof MachineBlockEntity) return false;                     // machines take their own share, with no chute
        return PipeAccess.of(be, d.getOpposite()) != null;
    }
    private boolean full() { return rides.size() >= MOST || !rides.isEmpty() && rides.get(rides.size() - 1).pos < GAP; }
    private boolean enter(Ride r, Direction move, long now) {
        int s = shape(), from = move.getAxis().isVertical() || !flat(s) ? BACK : ConveyorRules.side(facing(), move.getOpposite());
        if (full() || Integer.bitCount(in(s)) > 1 && !turnOf(from)) return false;
        r.pos = 0; r.from = from; r.to = splits(s) ? -1 : firstOut(s); r.last = r.since = now; r.moved = true; lastIn = from;
        rides.add(r); setChanged();
        return true;
    }
    /** Where belts join, they take turns: going round from the last one let in, the first with something waiting is next. */
    private boolean turnOf(int from) {
        for (int i = 1; i <= 3; i++) {
            int k = (lastIn + i + 3) % 3;
            if (k == from) return true;
            BlockPos p = ConveyorRules.feeder(level, worldPosition, k); var b = p == null ? null : at(p);
            if (b == null) continue;
            for (Ride r : b.rides) if (r.pos >= length(b.shape())) for (var e : b.exits()) if (e.pos().equals(worldPosition) && (r.to < 0 || r.to == e.side())) return false;
        }
        return true;
    }

    // ---- putting on and taking off ----
    /** Lay a whole stack on the belt, if there's room. */
    public boolean put(ItemStack s, boolean simulate) {
        int k = shape(), pos = splits(k) ? 0 : length(k) / 2, i = 0;
        if (s.isEmpty() || rides.size() >= MOST) return false;
        for (Ride r : rides) { if (Math.abs(r.pos - pos) < GAP) return false; if (r.pos > pos) i++; }
        if (simulate) return true;
        rides.add(i, new Ride(level.random.nextInt(), s.copy(), pos, firstIn(k), splits(k) ? -1 : firstOut(k))); sync();
        return true;
    }
    /** The line was turned round: what rides on it keeps its place on the belt. */
    void turnedRound() { for (Ride r : rides) { r.pos = Math.max(0, length(shape()) - r.pos); r.from = firstIn(shape()); r.to = splits(shape()) ? -1 : firstOut(shape()); } rides.sort((x, y) -> y.pos - x.pos); sync(); }
    public ItemStack take(int i) { if (i < 0 || i >= rides.size()) return ItemStack.EMPTY; ItemStack s = rides.remove(i).stack; sync(); return s; }
    public int nearest(Vec3 at) {
        double best = 99; int n = 0; double[] q = ConveyorBlock.local(facing(), (at.x - worldPosition.getX()) * 16, (at.z - worldPosition.getZ()) * 16);
        for (int i = 0; i < rides.size(); i++) { Ride r = rides.get(i); double u = path(r).nearest(q[0], (at.y - worldPosition.getY()) * 16, q[1]), d = Math.abs(u - r.pos); if (d < best) { best = d; n = i; } }
        return n;
    }
    void spill() {
        if (level != null && !level.isClientSide) { for (Ride r : rides) Block.popResource(level, worldPosition, r.stack); if (oldFilter) Block.popResource(level, worldPosition, new ItemStack(com.aof.industry.Registry.ITEM_FILTER.get())); }
        rides.clear(); oldFilter = false;
    }
    public BeltPath path(Ride r) {
        int s = shape();
        return of(s, hasIn(s, r.from) ? r.from : firstIn(s), hasOut(s, r.to) ? r.to : firstOut(s));
    }
    /** For hoppers, pipes and other mods' machines: anything may be laid on while there's room, and anything on it may be taken. */
    private final class Slots implements IItemHandler {
        @Override public int getSlots() { return MOST; }
        @Override public ItemStack getStackInSlot(int i) { return i < rides.size() ? rides.get(i).stack : ItemStack.EMPTY; }
        @Override public int getSlotLimit(int i) { return 64; }
        @Override public boolean isItemValid(int i, ItemStack s) { return true; }
        @Override public ItemStack insertItem(int i, ItemStack s, boolean simulate) { return i >= rides.size() && put(s, simulate) ? ItemStack.EMPTY : s; }
        @Override public ItemStack extractItem(int i, int n, boolean simulate) {
            if (i >= rides.size() || n <= 0) return ItemStack.EMPTY;
            ItemStack s = rides.get(i).stack;
            if (simulate) return s.copyWithCount(Math.min(n, s.getCount()));
            ItemStack out = s.split(n);
            if (s.isEmpty()) rides.remove(i);
            sync();
            return out;
        }
    }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> c, Direction side) { return c == ForgeCapabilities.ITEM_HANDLER && !remove ? handler.cast() : super.getCapability(c, side); }
    @Override public void invalidateCaps() { super.invalidateCaps(); handler.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); handler = LazyOptional.of(Slots::new); }

    // ---- saving and sending ----
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        ListTag l = new ListTag();
        for (Ride r : rides) { CompoundTag c = r.stack.save(new CompoundTag()); c.putInt("Ride", r.id); c.putByte("Pos", (byte) r.pos); c.putByte("From", (byte) r.from); c.putByte("To", (byte) r.to); l.add(c); }
        t.put("Rides", l); t.putByte("Turn", (byte) turn); t.putByte("LastIn", (byte) lastIn);
        if (oldFilter) t.putBoolean("OldFilter", true);
    }
    @Override public void load(CompoundTag t) {
        super.load(t);
        List<Ride> told = new ArrayList<>();
        for (Tag x : t.getList("Rides", Tag.TAG_COMPOUND)) { CompoundTag c = (CompoundTag) x; ItemStack s = ItemStack.of(c); if (!s.isEmpty()) told.add(new Ride(c.getInt("Ride"), s, c.getByte("Pos"), c.getByte("From"), c.getByte("To"))); }
        turn = t.getByte("Turn"); lastIn = t.contains("LastIn") ? t.getByte("LastIn") : -1;
        oldFilter = t.contains("Filter") || t.getBoolean("OldFilter");
        if (level != null && level.isClientSide) told = agree(told);
        rides.clear(); rides.addAll(told);
    }
    /** The server's word against what this client worked out: small differences are only the time the message took, so nothing jumps. */
    private List<Ride> agree(List<Ride> told) {
        long now = level.getGameTime(); List<Ride> out = new ArrayList<>();
        for (Ride r : told) {
            Ride mine = null; for (Ride m : rides) if (m.id == r.id) mine = m;
            if (mine != null) { mine.stack = r.stack; mine.from = r.from; if (r.to >= 0) mine.to = r.to; if (Math.abs(mine.pos - r.pos) > 5) mine.pos = r.pos; out.add(mine); continue; }
            boolean gone = false;
            for (var e : exits()) { var n = at(e.pos()); if (n != null) for (Ride m : n.rides) gone |= m.id == r.id; }              // it has already ridden on here
            if (!gone) out.add(r);
        }
        for (Ride m : rides) if (now - m.since < 8 && m.pos < GAP && told.stream().noneMatch(r -> r.id == m.id)) out.add(m);       // just arrived here, not there yet
        out.sort((x, y) -> y.pos - x.pos);
        return out;
    }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public AABB getRenderBoundingBox() { return new AABB(worldPosition).inflate(0.1).expandTowards(0, 1, 0); }
}
