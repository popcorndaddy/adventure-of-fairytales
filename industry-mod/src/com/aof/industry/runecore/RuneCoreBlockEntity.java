package com.aof.industry.runecore;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.assembler.StorageNet;
import com.aof.industry.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The Rune Core's state and storage. Built (floor, pylons) and struck, it wakes (CoreRules' beats, about 6 seconds). Awake, it is
 * your storage: the gems on its pylons, plus every container in its range, which empty into it a little at a time as floating
 * items (owner: "the core itself should eventually or just naturally BECOME your storage, so all things flow to and from it").
 * Our machines in range hand it their finished results the same way. A container marked "keep to itself" with the Artificer's
 * Wrench (sneak-use) is left out entirely: the Core can't see it (walkthrough, 23 Dec). A chest with an Item Filter keeps what its
 * filter names: the Core sorts those items into it, and only takes out what the filter doesn't name; its contents still show in the
 * Core's screen. While awake, the Core keeps the chunks across its range loaded, so it works when you're away.
 */
public class RuneCoreBlockEntity extends BlockEntity implements MenuProvider {
    public enum State { ASLEEP, AWAKENING, AWAKE }
    public static final BlockPos[] PYLONS = {new BlockPos(-2, 0, -2), new BlockPos(2, 0, -2), new BlockPos(-2, 0, 2), new BlockPos(2, 0, 2)};

    private State state = State.ASLEEP;
    private long start = -1;                                   // the game tick of the strike
    private final Set<BlockPos> keep = new HashSet<>();        // containers marked "keep to itself"
    private final List<CoreFlight> flights = new ArrayList<>();
    private final List<BlockPos> joined = new ArrayList<>();   // containers and machines in range (refreshed every few seconds)
    // Ch 13: machines the Assemblers in range may use, and those Assemblers (owner, 23 Dec: "Assembler does it")
    private final List<com.aof.industry.assembler.MachineBook.Machine> machines = new ArrayList<>();
    private final List<BlockPos> assemblers = new ArrayList<>();
    private CoreStore cached; private long cachedAt = Long.MIN_VALUE;
    private final List<com.aof.industry.bin.BinControllerBlockEntity> binControllers = new ArrayList<>();
    private int scanIn, drainIn, checkIn, next, buildIn;

    // client only: how far it has turned to you
    public double noticeSince = -1, noticeGone = -1, noticeHeld;

    public RuneCoreBlockEntity(BlockPos p, BlockState s) { super(Registry.RUNE_CORE_BE.get(), p, s); }

    public State state() { return state; }
    public long start() { return start; }
    public boolean awake() { return state != State.ASLEEP; }
    public List<CoreFlight> flights() { return flights; }
    public Set<BlockPos> keep() { return keep; }
    private int reach; private long reachAt = Long.MIN_VALUE;
    /** How far it reaches, in blocks: its best gem decides (16, 24, 32, 48). With no gem yet it reaches as far as a Rough one. */
    public int reach() {
        long now = level == null ? 0 : level.getGameTime();
        if (reachAt == now) return reach;
        int best = 0;
        for (CorePylonBlockEntity p : pylons()) if (p.gem().getItem() instanceof GemItem g) best = Math.max(best, g.grade.ordinal());
        reachAt = now; return reach = ServerConfig.GEM_REACH[best].get();
    }
    static int farthest() { int m = 0; for (var v : ServerConfig.GEM_REACH) m = Math.max(m, v.get()); return m; }
    public List<BlockPos> joined() { return joined; }
    public List<com.aof.industry.assembler.MachineBook.Machine> machines() { return machines; }
    public List<BlockPos> assemblers() { return assemblers; }
    /** The Core's storage as it is this tick (built once a tick, so the Assembler can ask it often). */
    public CoreStore storeNow() {
        long now = level == null ? 0 : level.getGameTime();
        if (cached == null || cachedAt != now) { cached = store(); cachedAt = now; }
        return cached;
    }
    /** The awake Core whose range reaches this block, nearest first (null if none). */
    private record Covered(RuneCoreBlockEntity core, long until) {}
    private static final java.util.Map<net.minecraft.core.GlobalPos, Covered> COVERED = new java.util.concurrent.ConcurrentHashMap<>();
    /** The answer is kept for 5 seconds, since machines and Assemblers ask often. */
    @Nullable public static RuneCoreBlockEntity covering(Level level, BlockPos at) {
        var key = net.minecraft.core.GlobalPos.of(level.dimension(), at.immutable()); long now = level.getGameTime();
        Covered c = COVERED.get(key);
        if (c != null && c.until() > now && (c.core() == null || (!c.core().isRemoved() && c.core().state == State.AWAKE))) return c.core();
        if (COVERED.size() > 8192) COVERED.values().removeIf(x -> x.until() <= now);
        RuneCoreBlockEntity found = look(level, at);
        COVERED.put(key, new Covered(found, now + (found == null ? 20 : 100)));
        return found;
    }
    @Nullable private static RuneCoreBlockEntity look(Level level, BlockPos at) {
        int reach = farthest();
        RuneCoreBlockEntity best = null; double bd = Double.MAX_VALUE; int cr = (reach >> 4) + 1;
        for (int cx = (at.getX() >> 4) - cr; cx <= (at.getX() >> 4) + cr; cx++)
            for (int cz = (at.getZ() >> 4) - cr; cz <= (at.getZ() >> 4) + cr; cz++) {
                var chunk = level.getChunkSource().getChunkNow(cx, cz); if (chunk == null) continue;
                for (var be : chunk.getBlockEntities().values())
                    if (be instanceof RuneCoreBlockEntity c && c.state == State.AWAKE && c.inRange(at)) {
                        double d = be.getBlockPos().distSqr(at); if (d < bd) { bd = d; best = c; }
                    }
            }
        return best;
    }
    /** Where the great crystal floats (the beams and floating items aim there). */
    public Vec3 crystal() { return Vec3.atBottomCenterOf(worldPosition).add(0, 1 + 30 / 16.0, 0); }

    // ---- the build ----
    /** What's missing from the build, as a lang key suffix ("no_floor", "no_pylons"), or null when it's whole. */
    /** Every block the Core needs around it, as offsets from the Core: the 5x5 flagstone floor under it and the four pylons. */
    public static List<java.util.Map.Entry<BlockPos, net.minecraft.world.level.block.Block>> parts() {
        List<java.util.Map.Entry<BlockPos, net.minecraft.world.level.block.Block>> out = new ArrayList<>();
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) out.add(java.util.Map.entry(new BlockPos(x, -1, z), Registry.CORE_FLAGSTONE.get()));
        for (BlockPos o : PYLONS) out.add(java.util.Map.entry(o, Registry.CORE_PYLON.get()));
        return out;
    }
    @Nullable public String missingPart() {
        if (level == null) return "no_floor";
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++)
            if (!level.getBlockState(worldPosition.offset(x, -1, z)).is(Registry.CORE_FLAGSTONE.get())) return "no_floor";
        for (BlockPos o : PYLONS) if (!level.getBlockState(worldPosition.offset(o)).is(Registry.CORE_PYLON.get())) return "no_pylons";
        return null;
    }
    public List<CorePylonBlockEntity> pylons() {
        List<CorePylonBlockEntity> out = new ArrayList<>();
        if (level == null) return out;
        for (BlockPos o : PYLONS) if (level.getBlockEntity(worldPosition.offset(o)) instanceof CorePylonBlockEntity p) out.add(p);
        for (BlockPos b : extra) if (level.getBlockEntity(b) instanceof CorePylonBlockEntity p) out.add(p);
        return out;
    }
    /** Owner, 25 Dec ("More pylons"): once the four big gems are full, more Core Pylons placed anywhere in the Core's range join it
     *  (up to the config's extraPylons, 8 by default), each adding its gem's room. Found by the scan; not saved. */
    private final List<BlockPos> extra = new ArrayList<>();
    public List<BlockPos> extraPylons() { return List.copyOf(extra); }
    private void joinExtra(List<BlockPos> found) {
        if (found.equals(extra)) return;
        for (BlockPos b : extra) if (!found.contains(b)) light(b, false);
        extra.clear(); extra.addAll(found);
        for (BlockPos b : extra) light(b, true);
        heldChanged();
    }
    private void light(BlockPos p, boolean on) {
        BlockState ps = level.getBlockState(p);
        if (ps.hasProperty(CorePylonBlock.LIT) && ps.getValue(CorePylonBlock.LIT) != on) level.setBlock(p, ps.setValue(CorePylonBlock.LIT, on), 3);
        if (level.getBlockEntity(p) instanceof CorePylonBlockEntity pe) pe.setCore(on ? worldPosition : null);
    }
    // ---- what the Core holds (owner, 25 Dec: the Core holds the items; each gem on a pylon adds its room) ----
    private CoreRules.Ledger<ItemStack> held = new CoreRules.Ledger<>(Long.MAX_VALUE, Integer.MAX_VALUE, ItemStack::isSameItemSameTags);
    /** The room the gems on its pylons give, and the kinds they allow (63 each). */
    public long capacity() { long c = 0; for (CorePylonBlockEntity p : pylons()) if (p.gem().getItem() instanceof GemItem g) c += g.capacity(); return c; }
    private int kindSlots() { int k = 0; for (CorePylonBlockEntity p : pylons()) if (p.gem().getItem() instanceof GemItem) k += CoreRules.KINDS; return k; }
    /** Everything the Core holds, with the room it has now. Taking a gem off keeps every item: the Core just can't take more until
     *  there's room again. */
    public CoreRules.Ledger<ItemStack> ledger() {
        long cap = capacity(); int kinds = kindSlots();
        if (held.capacity() != cap || held.maxKinds() != kinds) {
            CoreRules.Ledger<ItemStack> l = new CoreRules.Ledger<>(cap, kinds, ItemStack::isSameItemSameTags);
            for (var e : held.entries()) l.load(e.key(), e.count());
            held = l;
        }
        return held;
    }
    /** How full it is, 0 to 1: the gems' light turns red as it fills. */
    public float fill() { long cap = held.capacity(); return cap <= 0 || cap == Long.MAX_VALUE ? 0 : (float) Math.min(1, held.total() / (double) cap); }
    /** Something went in or came out: save, and tell each pylon how full its own gem is. The gems fill one after another (the
     *  four corners first, then the extra pylons), so each gem's beam shows its own share (owner, 26 Dec: "the lines from gems
     *  going into the core are the thing that needs to change color with how full each gem is"). */
    public void heldChanged() {
        setChanged();
        long left = held.total();
        for (CorePylonBlockEntity p : pylons()) {
            long cap = p.gem().getItem() instanceof GemItem g ? g.capacity() : 0;
            if (cap <= 0) { p.setFill(0); continue; }
            long in = Math.min(left, cap); left -= in;
            p.setFill((float) (in / (double) cap));
        }
    }

    public void awaken() {
        if (level == null || awake()) return;
        state = State.AWAKENING; start = level.getGameTime();
        level.playSound(null, worldPosition, SoundEvents.ANVIL_PLACE, SoundSource.BLOCKS, 0.4f, 1.5f);          // the strike
        level.playSound(null, worldPosition, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 1f, 0.8f);
        setLit(true); scanIn = 0; sync();
    }
    private void sleep() {
        state = State.ASLEEP; start = -1; release();
        if (level != null) level.playSound(null, worldPosition, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 1f, 0.8f);
        landAll(); setLit(false); sync();
    }
    private void setLit(boolean on) {
        if (level == null) return;
        BlockState s = getBlockState();
        if (s.hasProperty(RuneCoreBlock.AWAKE) && s.getValue(RuneCoreBlock.AWAKE) != on) level.setBlock(worldPosition, s.setValue(RuneCoreBlock.AWAKE, on), 3);
        for (BlockPos o : PYLONS) light(worldPosition.offset(o), on);
        if (!on) { for (BlockPos b : extra) light(b, false); extra.clear(); }
        if (on) heldChanged();
    }
    /** The Core block itself was broken: what's in the air lands, the pylons go dark. Everything it holds goes with the Core's item
     *  (its loot table copies it), and comes back when it's set down again. */
    public void broken() { landAll(); setLitPylonsOff(); release(); }

    // ---- keeping its range loaded (walkthrough, 23 Dec) ----
    private final Set<Long> forced = new HashSet<>();
    /** Loads the Core's own chunk and those holding its storage and machines, nearest first, up to the config's limit. */
    private void keepLoaded() {
        if (!(level instanceof net.minecraft.server.level.ServerLevel sl)) return;
        int most = ServerConfig.CORE_MOST_CHUNKS.get();
        List<Long> want = new ArrayList<>(); want.add(net.minecraft.world.level.ChunkPos.asLong(worldPosition.getX() >> 4, worldPosition.getZ() >> 4));
        List<BlockPos> spots = new ArrayList<>(joined); for (var m : machines) spots.add(m.pos());
        spots.sort(java.util.Comparator.comparingDouble(p -> p.distSqr(worldPosition)));
        for (BlockPos p : spots) { long c = net.minecraft.world.level.ChunkPos.asLong(p.getX() >> 4, p.getZ() >> 4); if (!want.contains(c)) want.add(c); }
        Set<Long> now = new HashSet<>(want.subList(0, Math.min(want.size(), most)));
        for (long c : new ArrayList<>(forced)) if (!now.contains(c)) force(sl, c, false);
        for (long c : now) if (!forced.contains(c)) force(sl, c, true);
    }
    private void force(net.minecraft.server.level.ServerLevel sl, long c, boolean on) {
        net.minecraftforge.common.world.ForgeChunkManager.forceChunk(sl, com.aof.industry.Industry.MODID, worldPosition, net.minecraft.world.level.ChunkPos.getX(c), net.minecraft.world.level.ChunkPos.getZ(c), on, true);
        if (on) forced.add(c); else forced.remove(c);
        setChanged();
    }
    /** Lets every chunk it loaded go (asleep or broken). */
    private void release() {
        if (level instanceof net.minecraft.server.level.ServerLevel sl) for (long c : new ArrayList<>(forced)) force(sl, c, false);
        forced.clear();
    }
    private void setLitPylonsOff() {
        if (level == null) return;
        for (BlockPos o : PYLONS) light(worldPosition.offset(o), false);
        for (BlockPos b : extra) light(b, false);
        extra.clear();
    }

    // ---- storage ----
    public CoreStore store() {
        List<IItemHandler> hs = new ArrayList<>(); List<com.aof.industry.filter.ItemFilter> ls = new ArrayList<>();
        if (level != null) for (BlockPos p : joined) {
            IItemHandler h = handlerAt(level, p, true);
            if (h != null) { hs.add(h); ls.add(com.aof.industry.filter.ChestFilter.of(level, p)); }
        }
        return new CoreStore(this, hs, ls);
    }
    /** A container's items, or one of our machines' finished results only; null for anything else. */
    @Nullable public static IItemHandler handlerAt(Level level, BlockPos p, boolean resultsOnly) {
        BlockEntity be = level.getBlockEntity(p); if (be == null) return null;
        if (be instanceof RuneCoreBlockEntity) return null;                    // a Core never stores into a Core (it would ask itself forever)
        if (be instanceof MachineBlockEntity m) return resultsOnly ? m.resultsOnly() : null;
        BlockState s = be.getBlockState();
        if (!s.is(StorageNet.STORAGE)) return null;
        if (be instanceof ChestBlockEntity chest && s.hasProperty(ChestBlock.TYPE) && s.getValue(ChestBlock.TYPE) != ChestType.SINGLE) return new InvWrapper(chest);
        return be.getCapability(ForgeCapabilities.ITEM_HANDLER, null).orElse(null);
    }
    /** Marks a container in range "keep to itself", or takes the mark off; returns the new mark. */
    public boolean toggleKeep(BlockPos p) {
        boolean now = !keep.remove(p); if (now) keep.add(p.immutable());
        scanIn = 0; setChanged(); return now;
    }
    public boolean inRange(BlockPos p) {
        return CoreRules.inRange(new int[]{p.getX(), p.getY(), p.getZ()}, new int[]{worldPosition.getX(), worldPosition.getY(), worldPosition.getZ()}, reach());
    }

    /** Finds the containers and machines in range. */
    private void scan() {
        List<BlockEntity> all = new ArrayList<>();
        int reach = reach(), cr = (reach >> 4) + 1;
        for (int cx = (worldPosition.getX() >> 4) - cr; cx <= (worldPosition.getX() >> 4) + cr; cx++)
            for (int cz = (worldPosition.getZ() >> 4) - cr; cz <= (worldPosition.getZ() >> 4) + cr; cz++) {
                var chunk = level.getChunkSource().getChunkNow(cx, cz); if (chunk == null) continue;
                all.addAll(chunk.getBlockEntities().values());
            }
        int[] c = {worldPosition.getX(), worldPosition.getY(), worldPosition.getZ()};
        joined.clear(); java.util.Set<String> colours = new java.util.HashSet<>();
        for (BlockEntity be : all) {
            BlockPos p = be.getBlockPos();
            if (be == this || be instanceof CorePylonBlockEntity || keep.contains(be.getBlockPos())) continue;   // kept ones: the Core can't see them
            if (handlerAt(level, p, true) == null) continue;
            if (!CoreRules.inRange(new int[]{p.getX(), p.getY(), p.getZ()}, c, reach)) continue;
            if (ServerConfig.CORE_MOST_CONTAINERS.get() > 0 && joined.size() >= ServerConfig.CORE_MOST_CONTAINERS.get()) continue;
            if (!com.aof.industry.compat.EnderChests.usable(be, this, colours)) continue;
            joined.add(p.immutable());
        }
        List<BlockPos> more = new ArrayList<>(); int most = ServerConfig.CORE_EXTRA_PYLONS.get();
        java.util.Set<BlockPos> own = new java.util.HashSet<>(); for (BlockPos o : PYLONS) own.add(worldPosition.offset(o));
        for (BlockEntity be : all) {
            BlockPos p = be.getBlockPos();
            if (!(be instanceof CorePylonBlockEntity pe) || own.contains(p)) continue;
            if (pe.core() != null && !pe.core().equals(worldPosition) && level.getBlockEntity(pe.core()) instanceof RuneCoreBlockEntity other && other.awake()) continue;
            if (CoreRules.inRange(new int[]{p.getX(), p.getY(), p.getZ()}, c, reach)) more.add(p.immutable());
        }
        more.sort(java.util.Comparator.comparingDouble(p -> p.distSqr(worldPosition)));   // nearest first, so the same ones keep joining
        joinExtra(more.size() > most ? new ArrayList<>(more.subList(0, most)) : more);
        machines.clear(); assemblers.clear(); binControllers.clear();
        for (BlockEntity be : all) {
            BlockPos p = be.getBlockPos();
            if (!CoreRules.inRange(new int[]{p.getX(), p.getY(), p.getZ()}, c, reach)) continue;
            if (be instanceof com.aof.industry.bin.BinControllerBlockEntity b) { binControllers.add(b); continue; }
            if (be instanceof com.aof.industry.assembler.AssemblerBlockEntity) { assemblers.add(p.immutable()); continue; }
            var k = com.aof.industry.assembler.MachineKinds.of(level, p, be.getBlockState());
            if (k != null && machines.size() < 128) machines.add(new com.aof.industry.assembler.MachineBook.Machine(p.immutable(), k));
        }
    }

    /** Lifts one handful out of the next container in range and sends it floating to the Core, if the gems have room for it. */
    private void drain() {
        if (joined.isEmpty() || !ServerConfig.CORE_EMPTIES_CONTAINERS.get()) return;
        CoreStore gems = new CoreStore(this, List.of());
        for (int tries = 0; tries < joined.size(); tries++) {
            BlockPos p = joined.get(next++ % joined.size());
            if (keep.contains(p) || com.aof.industry.assembler.AssemblerBlockEntity.claimed(level, p)) continue;
            if (level.getBlockEntity(p) instanceof com.aof.industry.bin.BinBlockEntity) continue;   // a Bin is where its items live
            IItemHandler h = handlerAt(level, p, true); if (h == null) continue;
            var label = level.getBlockEntity(p) instanceof MachineBlockEntity ? null : com.aof.industry.filter.ChestFilter.of(level, p);
            for (int i = 0; i < h.getSlots(); i++) {
                ItemStack s = h.getStackInSlot(i); if (s.isEmpty() || label != null && label.names(s) || home(p, s)) continue;   // what its label names stays, and so does what a Bin Controller keeps there
                int want = (int) Math.min(gems.gemRoom(s.copyWithCount(Math.min(s.getCount(), ServerConfig.CORE_HANDFUL.get()))), Integer.MAX_VALUE);
                want -= inAir(s); if (want <= 0) continue;
                ItemStack got = h.extractItem(i, want, false); if (got.isEmpty()) continue;
                flights.add(new CoreFlight(got, Vec3.atCenterOf(p).add(0, .5, 0), crystal(), level.getGameTime()));
                syncLater(); return;
            }
        }
    }
    /** Whether a Bin Controller in range keeps this item in that container. */
    private boolean home(BlockPos p, ItemStack s) { for (var b : binControllers) if (!b.isRemoved() && p.equals(b.homes().get(s.getItem()))) return true; return false; }
    /** What belongs in this container: what its Item Filter names, a Bin's own items, or what a Bin Controller keeps there. */
    private boolean belongs(BlockPos p, @Nullable com.aof.industry.filter.ItemFilter label, ItemStack s) {
        if (label != null) return label.names(s);
        if (level.getBlockEntity(p) instanceof com.aof.industry.bin.BinBlockEntity b) return b.holds(s);
        return home(p, s);
    }
    /** Sends a handful of what the gems hold out to a labelled chest in range whose filter names it (one chest a turn). */
    private void sortOut() {
        if (joined.isEmpty()) return;
        CoreStore gems = new CoreStore(this, List.of());
        for (int tries = 0; tries < joined.size(); tries++) {
            BlockPos p = joined.get(nextOut++ % joined.size());
            if (level.getBlockEntity(p) instanceof MachineBlockEntity) continue;
            var label = com.aof.industry.filter.ChestFilter.of(level, p);
            if (label != null && label.isEmpty()) label = null;
            if (label == null && binControllers.isEmpty() && !(level.getBlockEntity(p) instanceof com.aof.industry.bin.BinBlockEntity)) continue;
            IItemHandler h = handlerAt(level, p, true); if (h == null) continue;
            for (var k : gems.kinds()) {
                if (!belongs(p, label, k.key())) continue;
                int n = (int) Math.min(Math.min(k.count(), ServerConfig.CORE_HANDFUL.get()), k.key().getMaxStackSize());
                ItemStack fits = net.minecraftforge.items.ItemHandlerHelper.insertItemStacked(h, k.key().copyWithCount(n), true);
                n -= fits.getCount(); if (n <= 0) continue;
                ItemStack got = gems.extract(k.key(), n, false); if (got.isEmpty()) continue;
                flights.add(new CoreFlight(got, crystal(), Vec3.atCenterOf(p).add(0, .5, 0), level.getGameTime(), p.immutable()));
                syncLater(); return;
            }
        }
    }
    /** Something sent to the Core from elsewhere (the Arcane Quarry): it floats from {@code from} to the crystal and is stored. */
    public void receive(ItemStack s, Vec3 from) {
        if (level == null || level.isClientSide || s.isEmpty()) return;
        flights.add(new CoreFlight(s.copy(), from, crystal(), level.getGameTime())); syncLater();
    }
    private int inAir(ItemStack s) { int n = 0; for (CoreFlight f : flights) if (ItemStack.isSameItemSameTags(f.stack(), s)) n += f.stack().getCount(); return n; }
    private void land() {
        long now = level.getGameTime(); boolean any = false;
        for (var it = flights.iterator(); it.hasNext(); ) {
            CoreFlight f = it.next(); if (now < f.lands()) continue;
            it.remove(); any = true;
            if (f.build() != null && f.into() != null) {                       // out to a Blueprint's building
                ItemStack rest = com.aof.industry.blueprint.BlueprintBuilder.land(level, f);
                if (!rest.isEmpty()) store(rest);
            } else if (f.into() != null) {                                            // out to a labelled chest; what no longer fits comes back
                IItemHandler h = handlerAt(level, f.into(), true);
                ItemStack rest = h == null ? f.stack() : net.minecraftforge.items.ItemHandlerHelper.insertItemStacked(h, f.stack(), false);
                if (!rest.isEmpty()) store(rest);
            } else store(f.stack());
        }
        if (any) { setChanged(); sync(); }
    }
    private void landAll() { for (CoreFlight f : flights) store(f.stack()); flights.clear(); }
    /** Sends a block out to its place in a Blueprint's building (BlueprintBuilder picks it and takes it from storage). */
    public void sendOut(ItemStack s, BlockPos to, CoreFlight.Build build) {
        flights.add(new CoreFlight(s, crystal(), Vec3.atCenterOf(to), level.getGameTime(), to.immutable(), build)); syncLater();
    }
    private int nextOut;
    /** Puts a stack in the Core's storage; whatever can't go anywhere drops beside the Core. */
    private void store(ItemStack s) {
        if (level == null || level.isClientSide) return;
        ItemStack rest = store().insert(s, false);
        if (!rest.isEmpty()) net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + 1.2, worldPosition.getZ() + .5, rest);
    }

    /** Anyone standing by an awake Core has woken one, as far as the questbook cares. */
    private void seen() {
        var a = level.getServer() == null ? null : level.getServer().getAdvancements().getAdvancement(new net.minecraft.resources.ResourceLocation("aof_industry", "quests/core_awake")); if (a == null) return;
        for (var p : level.players()) if (p instanceof net.minecraft.server.level.ServerPlayer sp && p.distanceToSqr(worldPosition.getCenter()) < 256) sp.getAdvancements().award(a, "awake");
    }

    // ---- ticking ----
    public static void serverTick(Level level, BlockPos pos, BlockState s, RuneCoreBlockEntity e) {
        if (e.syncSoon) { e.syncSoon = false; e.sync(); }                      // last tick's new flights, sent together
        if (--e.checkIn <= 0) {
            e.checkIn = 20;
            if (e.awake() && e.missingPart() != null) e.sleep();
        }
        if (!e.awake()) return;
        if (e.state == State.AWAKENING && level.getGameTime() - e.start >= CoreRules.AWAKEN) { e.state = State.AWAKE; e.setChanged(); e.sync(); }
        if (e.state != State.AWAKE) return;
        if (--e.scanIn <= 0) { e.scanIn = 100; e.scan(); e.keepLoaded(); e.seen(); }
        if (!e.flights.isEmpty()) e.land();
        if (--e.drainIn <= 0) { e.drainIn = ServerConfig.CORE_DRAIN_EVERY.get(); e.drain(); e.sortOut(); }
        if (ServerConfig.BLUEPRINT_CORE_BUILDS.get() && --e.buildIn <= 0) {   // Ch 13: Builder's Stakes in range are built from storage
            e.buildIn = Math.max(1, 20 / ServerConfig.BLUEPRINT_BUILDS_PER_SECOND.get());
            com.aof.industry.blueprint.BlueprintBuilder.tick(e);
        }
    }
    public static void clientTick(Level level, BlockPos pos, BlockState s, RuneCoreBlockEntity e) { com.aof.industry.client.CoreClient.tick(e); }

    // ---- the screen ----
    /** The Assembler the Craft tab uses (Ch 13, owner: "Assembler does it"): your own first, then one with nothing to do, then the
     *  shortest queue. Null when there's none in range. */
    @Nullable public com.aof.industry.assembler.AssemblerBlockEntity assemblerFor(Player p) {
        com.aof.industry.assembler.AssemblerBlockEntity best = null; int bestScore = Integer.MAX_VALUE;
        for (BlockPos at : assemblers) {
            if (!(level.getBlockEntity(at) instanceof com.aof.industry.assembler.AssemblerBlockEntity a) || a.isRemoved()) continue;
            int score = a.queue().size() * 2 + (a.job() != null ? 1 : 0) + (p.getUUID().equals(a.owner()) ? 0 : 1000);
            if (score < bestScore) { bestScore = score; best = a; }
        }
        return best;
    }
    /** The Craft tab: opens an Assembler in range, as the Core's own screen. */
    public void openCraft(ServerPlayer p, @Nullable net.minecraft.resources.ResourceLocation recipe) {
        var a = assemblerFor(p);
        if (a == null) { p.displayClientMessage(Component.translatable("block.aof_industry.rune_core.no_assembler"), true); return; }
        a.openFromCore(p, worldPosition, recipe);
    }
    public void open(ServerPlayer p) {
        int size = p.getPersistentData().getInt(CoreMenu.SIZE_KEY);
        net.minecraftforge.network.NetworkHooks.openScreen(p, this, b -> { b.writeBlockPos(worldPosition); b.writeByte(size); });
    }
    @Override public Component getDisplayName() { return Component.translatable("block.aof_industry.rune_core"); }
    @Nullable @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) {
        return new CoreMenu(id, inv, this, p.getPersistentData().getInt(CoreMenu.SIZE_KEY));
    }

    // ---- pipes and hoppers reach the store ----
    private LazyOptional<IItemHandler> cap = LazyOptional.of(this::capHandler);
    private IItemHandler capHandler() {
        return new IItemHandler() {                                           // re-reads the store on every call, so it's never stale
            @Override public int getSlots() { return awake() ? store().handler().getSlots() : 0; }
            @Override public ItemStack getStackInSlot(int i) { return awake() ? store().handler().getStackInSlot(i) : ItemStack.EMPTY; }
            @Override public ItemStack insertItem(int i, ItemStack s, boolean sim) { return awake() ? store().insert(s, sim) : s; }
            @Override public ItemStack extractItem(int i, int n, boolean sim) { return awake() ? store().handler().extractItem(i, n, sim) : ItemStack.EMPTY; }
            @Override public int getSlotLimit(int i) { return 64; }
            @Override public boolean isItemValid(int i, ItemStack s) { return true; }
        };
    }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> c, @Nullable Direction side) {
        return c == ForgeCapabilities.ITEM_HANDLER ? cap.cast() : super.getCapability(c, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); cap.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); cap = LazyOptional.of(this::capHandler); }

    // ---- saving and syncing ----
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        t.putByte("State", (byte) state.ordinal()); t.putLong("Start", start);
        ListTag k = new ListTag(); for (BlockPos p : keep) k.add(LongTag.valueOf(p.asLong())); t.put("Keep", k);
        ListTag fc = new ListTag(); for (long c : forced) fc.add(LongTag.valueOf(c)); t.put("Forced", fc);
        if (!forClient) {                                                      // what it holds (the client never needs it)
            ListTag h = new ListTag();
            for (var e : held.entries()) { CompoundTag c = new CompoundTag(); c.put("Item", e.key().save(new CompoundTag())); c.putLong("Count", e.count()); h.add(c); }
            t.put("Held", h);
        }
        ListTag f = new ListTag();
        for (CoreFlight x : flights) {
            CompoundTag c = x.stack().save(new CompoundTag()); c.putDouble("FX", x.from().x); c.putDouble("FY", x.from().y); c.putDouble("FZ", x.from().z); c.putLong("Start", x.start());
            if (x.into() != null) c.putLong("Into", x.into().asLong());
            if (x.build() != null) {
                CompoundTag b = new CompoundTag(); b.putFloat("Yaw", x.build().yaw());
                if (x.build().state() != null) b.put("State", net.minecraft.nbt.NbtUtils.writeBlockState(x.build().state()));
                c.put("Build", b);
            }
            f.add(c);
        }
        t.put("Flights", f);
    }
    @Override public void load(CompoundTag t) {
        super.load(t);
        state = State.values()[Math.min(2, t.getByte("State"))]; start = t.getLong("Start");
        keep.clear(); for (Tag x : t.getList("Keep", Tag.TAG_LONG)) keep.add(BlockPos.of(((LongTag) x).getAsLong()));
        forced.clear(); for (Tag x : t.getList("Forced", Tag.TAG_LONG)) forced.add(((LongTag) x).getAsLong());
        held = new CoreRules.Ledger<>(Long.MAX_VALUE, Integer.MAX_VALUE, ItemStack::isSameItemSameTags);
        for (Tag x : t.getList("Held", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x; ItemStack key = ItemStack.of(c.getCompound("Item"));
            if (!key.isEmpty()) held.load(key.copyWithCount(1), c.getLong("Count"));
        }
        flights.clear();
        for (Tag x : t.getList("Flights", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x;
            Vec3 from = new Vec3(c.getDouble("FX"), c.getDouble("FY"), c.getDouble("FZ"));
            if (c.contains("Into") && c.contains("Build")) {
                BlockPos into = BlockPos.of(c.getLong("Into")); CompoundTag b = c.getCompound("Build");
                var st = b.contains("State") ? net.minecraft.nbt.NbtUtils.readBlockState(net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup(), b.getCompound("State")) : null;
                flights.add(new CoreFlight(ItemStack.of(c), from, Vec3.atCenterOf(into), started(c.getLong("Start")), into, new CoreFlight.Build(st, b.getFloat("Yaw"))));
            }
            else if (c.contains("Into")) { BlockPos into = BlockPos.of(c.getLong("Into")); flights.add(new CoreFlight(ItemStack.of(c), from, Vec3.atCenterOf(into).add(0, .5, 0), started(c.getLong("Start")), into)); }
            else flights.add(new CoreFlight(ItemStack.of(c), from, crystal(), started(c.getLong("Start"))));
        }
    }
    private boolean forClient;
    @Override public CompoundTag getUpdateTag() {
        CompoundTag t = new CompoundTag(); forClient = true;
        try { saveAdditional(t); } finally { forClient = false; }
        t.remove("Keep"); t.remove("Forced"); return t;
    }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    private void sync() { setChanged(); if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }
    /** Owner, 26 Dec: with many items coming in, a full update for each one flooded the connection and the floating items stalled
     *  and jumped. New flights are now sent together, once a tick at most. */
    /** On the client, a flight that by the server's clock hasn't started yet starts now: a client a moment behind the server
     *  would otherwise hold it still before it moved. */
    private long started(long start) { return level != null && level.isClientSide ? Math.min(start, level.getGameTime()) : start; }
    private boolean syncSoon;
    private void syncLater() { setChanged(); syncSoon = true; }
    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox() { return new net.minecraft.world.phys.AABB(worldPosition).inflate(4, 5, 4); }
}
