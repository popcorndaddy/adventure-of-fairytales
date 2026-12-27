package com.aof.mysticalbees.garden;

import com.aof.mysticalbees.MBConfig;
import com.aof.mysticalbees.garden.GardenRules.Plot;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Predicate;

/** Per-dimension record of which crops are Thriving (see GardenRules). MA's crop blocks are not changed. */
public class GardenData extends SavedData {
    private final Map<Long, Plot> plots = new HashMap<>();
    /** Crops that already gave a hybrid seed: no second one until the crop is harvested or broken (see Hybrids). */
    private final java.util.Set<Long> crossed = new java.util.HashSet<>();
    /** Crops planted from an Heirloom Seed (phase 6): their Thriving lasts twice as long, until the crop is broken. */
    private final java.util.Set<Long> heirlooms = new java.util.HashSet<>();

    public static GardenData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(GardenData::load, GardenData::new, "mysticalbees_garden");
    }

    /** The longest a record can matter: the base time with the variety bonus. */
    static long longest() {
        return Math.round(MBConfig.THRIVE_TICKS.get() * Math.max(1.0, MBConfig.VARIETY_MULTIPLIER.get()));
    }

    private static boolean stale(Plot p, long now) {
        return !p.thriving(now) && now - p.lastVisit() > longest();
    }

    /** The crop's record, or null when it has none or the record has run out and gone stale. */
    public Plot plot(BlockPos pos, long now) {
        Plot p = plots.get(pos.asLong());
        if (p != null && stale(p, now)) { plots.remove(pos.asLong()); setDirty(); return null; }
        return p;
    }

    public Plot visit(BlockPos pos, int add, long now, long duration) {
        Plot p = GardenRules.visit(plot(pos, now), add, now, duration, MBConfig.THRIVE_POINTS.get());
        plots.put(pos.asLong(), p);
        setDirty();
        return p;
    }

    /**
     * Keeps a crop Thriving until at least {@code until} with no bee visits (the Mister). A crop already Thriving for
     * longer keeps its time; a crop that wasn't becomes Thriving now.
     */
    public void keepThriving(BlockPos pos, long now, long until) {
        Plot p = plot(pos, now);
        if (p != null && p.until() >= until) return;
        plots.put(pos.asLong(), new Plot(MBConfig.THRIVE_POINTS.get(), until, now));
        setDirty();
    }

    /** Crops in a working Mister's patch, until when (kept in memory only: a Mister renews its patch every few seconds). */
    private final Map<Long, Long> misted = new java.util.HashMap<>();

    /** The Mister (owner, 27 Dec: a fertiliser that still needs bees) marks a crop in its patch until {@code until}. */
    public void mist(BlockPos pos, long until) { misted.merge(pos.asLong(), until, Math::max); }

    /** Whether a working Mister covers this crop now. */
    public boolean misted(BlockPos pos, long now) {
        Long until = misted.get(pos.asLong());
        if (until == null) return false;
        if (until > now) return true;
        misted.remove(pos.asLong());
        return false;
    }

    public boolean thriving(BlockPos pos, long now) {
        Plot p = plots.get(pos.asLong());
        return p != null && p.thriving(now);
    }

    /** Ticks of Thriving left, 0 when the crop is Healthy. */
    public long ticksLeft(BlockPos pos, long now) {
        Plot p = plots.get(pos.asLong());
        return p == null ? 0 : Math.max(0, p.until() - now);
    }

    public void remove(BlockPos pos) {
        if (plots.remove(pos.asLong()) != null | crossed.remove(pos.asLong())) setDirty();
    }

    public boolean heirloom(BlockPos pos) { return heirlooms.contains(pos.asLong()); }

    /** Marks a new Heirloom crop and starts it Thriving for twice the base time (GardenRules.plantedHeirloom). */
    public void plantHeirloom(BlockPos pos, long now) {
        heirlooms.add(pos.asLong());
        plots.put(pos.asLong(), GardenRules.plantedHeirloom(now, MBConfig.THRIVE_TICKS.get(), MBConfig.THRIVE_POINTS.get()));
        setDirty();
    }

    public void clearHeirloom(BlockPos pos) { if (heirlooms.remove(pos.asLong())) setDirty(); }

    public boolean crossed(BlockPos pos) { return crossed.contains(pos.asLong()); }

    public void markCrossed(BlockPos pos) { if (crossed.add(pos.asLong())) setDirty(); }

    public void clearCrossed(BlockPos pos) { if (crossed.remove(pos.asLong())) setDirty(); }

    public void forEachThriving(long now, BiConsumer<BlockPos, Plot> action) {
        for (Map.Entry<Long, Plot> e : plots.entrySet())
            if (e.getValue().thriving(now)) action.accept(BlockPos.of(e.getKey()), e.getValue());
    }

    /** Drops stale records and records whose block is no longer a crop. Returns how many went. */
    public int prune(long now, Predicate<BlockPos> stillACrop) {
        int n = 0;
        for (Iterator<Map.Entry<Long, Plot>> it = plots.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Long, Plot> e = it.next();
            if (stale(e.getValue(), now) || !stillACrop.test(BlockPos.of(e.getKey()))) { it.remove(); n++; }
        }
        if (crossed.removeIf(p -> !stillACrop.test(BlockPos.of(p)))) n++;
        if (heirlooms.removeIf(p -> !stillACrop.test(BlockPos.of(p)))) n++;
        if (n > 0) setDirty();
        return n;
    }

    public int size() { return plots.size(); }

    public static GardenData load(CompoundTag tag) {
        GardenData d = new GardenData();
        ListTag list = tag.getList("plots", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag c = list.getCompound(i);
            d.plots.put(c.getLong("p"), new Plot(c.getInt("n"), c.getLong("u"), c.getLong("l")));
        }
        for (long p : tag.getLongArray("crossed")) d.crossed.add(p);
        for (long p : tag.getLongArray("heirlooms")) d.heirlooms.add(p);
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<Long, Plot> e : plots.entrySet()) {
            CompoundTag c = new CompoundTag();
            c.putLong("p", e.getKey());
            c.putInt("n", e.getValue().points());
            c.putLong("u", e.getValue().until());
            c.putLong("l", e.getValue().lastVisit());
            list.add(c);
        }
        tag.put("plots", list);
        tag.putLongArray("crossed", crossed.stream().mapToLong(Long::longValue).toArray());
        tag.putLongArray("heirlooms", heirlooms.stream().mapToLong(Long::longValue).toArray());
        return tag;
    }
}
