package com.aof.buddies.mind.storage.mc;

import com.aof.buddies.mind.mc.MindNbt;
import com.aof.buddies.mind.storage.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

/**
 * The Storage Index for one dimension, saved with the world (Storage Index design, phase 1). Holds the registry of every
 * container creatures know; observations come from block events, surveys and transfers. Never loads a chunk: storage in
 * an unloaded chunk keeps what was known and is marked unverified.
 */
@Mod.EventBusSubscriber(modid = com.aof.buddies.BuddiesMod.MODID)
public final class StorageIndexData extends SavedData {
    private static final String NAME = "aof_storage_index";
    public static final int CAP = 3500;            // the owner's figure, per dimension
    private StorageRegistry registry = new StorageRegistry(CAP);
    /** Containers known to have changed since they were last read (transient: a reload re-reads anyway). */
    private final Set<Long> dirty = new HashSet<>();
    /** When each survey area last looked for new storage (transient). */
    private final Map<Long, Long> discovered = new HashMap<>();
    public static long discoveryScans, discoverySkipped, reads, readsSkipped;

    public static StorageIndexData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(StorageIndexData::load, StorageIndexData::new, NAME);
    }
    public StorageRegistry registry() { return registry; }
    /** Recent transfers and failures in this dimension (not saved: it's for watching what happens now). */
    public final TransferLog transfers = new TransferLog(64);
    private Reservations reservations = new Reservations();
    public Reservations reservations() { return reservations; }

    /** Housekeeping, from any survey: expired reservations go, transfers open too long are logged as interrupted. */
    public void tidy(long now) { reservations.expire(now); transfers.expireOpen(now); }
    static String dim(ServerLevel l) { return l.dimension().location().toString(); }

    /** The position the index files a container under: a double chest is one container, keyed on its lower half. */
    public static BlockPos canonical(ServerLevel level, BlockPos p) {
        BlockState st = level.getBlockState(p);
        if (st.getBlock() instanceof ChestBlock && st.hasProperty(ChestBlock.TYPE) && st.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            BlockPos other = p.relative(ChestBlock.getConnectedDirection(st));
            return other.asLong() < p.asLong() ? other : p;
        }
        return p;
    }

    public static String blockId(ServerLevel level, BlockPos p) { return String.valueOf(ForgeRegistries.BLOCKS.getKey(level.getBlockState(p).getBlock())); }

    /** Storage seen at a spot (canonical position). */
    public StorageRecord observe(ServerLevel level, BlockPos p) {
        BlockPos c = canonical(level, p);
        StorageRecord r = registry.observe(dim(level), c.asLong(), blockId(level, c), level.getGameTime());
        setDirty();
        return r;
    }

    /** Whether a survey area is due to look for new storage (once a minute, or at once after blocks changed). */
    public boolean discoveryDue(ServerLevel level, long areaKey) {
        Long at = discovered.get(areaKey);
        long now = level.getGameTime();
        if (at != null && now - at < Freshness.AGING_FOR) { discoverySkipped++; return false; }
        discovered.put(areaKey, now); discoveryScans++;
        return true;
    }

    /** Whether this container's contents must be read again (not fresh, or something changed it). */
    public boolean needsRead(StorageRecord r, long now) {
        if (dirty.contains(r.id().pos()) || r.freshness(now) != Freshness.FRESH) { reads++; return true; }
        readsSkipped++; return false;
    }

    public void read(StorageRecord r, Map<String, Integer> contents, int free, int total, long now) {
        registry.read(r.id(), contents, free, total, now);
        dirty.remove(r.id().pos());
        setDirty();
    }

    /**
     * Containers holding an item, with their accessibility checked now: storage whose chunk isn't in memory is marked
     * unverified (never loaded to find out), and storage that is back is marked accessible.
     */
    public java.util.List<StorageRecord> find(ServerLevel level, String item) {
        var found = registry.find(item);
        for (StorageRecord r : found) {
            BlockPos p = BlockPos.of(r.id().pos());
            boolean here = level.getChunkSource().hasChunk(p.getX() >> 4, p.getZ() >> 4);
            if (!here) registry.unloaded(dim(level), r.id().pos(), level.getGameTime());
            else if (r.access() == Access.UNLOADED) registry.observe(dim(level), r.id().pos(), r.id().block(), level.getGameTime());
        }
        return found;
    }

    public void unloaded(ServerLevel level, long pos) { registry.unloaded(dim(level), pos, level.getGameTime()); setDirty(); }

    /** Something changed what a container holds (a player closed it, a Leafy moved items). */
    public static void changed(ServerLevel level, BlockPos p) { get(level).dirty.add(canonical(level, p).asLong()); }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent e) {
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        BlockEntity be = l.getBlockEntity(e.getPos());
        StorageIndexData d = get(l);
        if (be != null && com.aof.buddies.leafy.OrganizeChestsGoal.isStorage(be)) d.observe(l, e.getPos());
        d.discovered.clear();                                       // look around again on the next survey
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent e) {
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        StorageIndexData d = get(l);
        BlockPos c = canonical(l, e.getPos());
        if (c.equals(e.getPos())) d.registry.removed(dim(l), c.asLong(), l.getGameTime());
        else d.dirty.add(c.asLong());                               // half a double chest went: the rest is a single chest
        d.discovered.clear();
        d.setDirty();
    }

    private static StorageIndexData load(CompoundTag tag) {
        StorageIndexData d = new StorageIndexData();
        d.registry = StorageRegistry.load(MindNbt.read(tag.getCompound("Index")), CAP);
        d.reservations = Reservations.load(MindNbt.read(tag.getCompound("Reservations")));
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.put("Index", MindNbt.write(registry.save()));
        tag.put("Reservations", MindNbt.write(reservations.save()));
        return tag;
    }
}
