package com.aof.buddies.leafy;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

/** Where players have taught Leafy that items live, per dimension; shared by every Leafy Traveler. */
public class LeafyMemory extends SavedData {
    private static final String NAME = "aof_buddies_leafy_memory";
    private static final Map<Level, CarryTracker> TRACKERS = new WeakHashMap<>();
    private final Map<String, Long> homes = new HashMap<>();

    public static LeafyMemory get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(LeafyMemory::load, LeafyMemory::new, NAME);
    }

    public static CarryTracker tracker(Level level) { return TRACKERS.computeIfAbsent(level, l -> new CarryTracker()); }

    public Long home(String key) { return homes.get(key); }
    /** Everything taught so far (read-only); the creature mind copies it into each player's sorting rules. */
    public Map<String, Long> homes() { return java.util.Collections.unmodifiableMap(homes); }
    public void learn(String key, long pos) { homes.put(key, pos); setDirty(); }
    public int forget(String idPrefix) {
        int before = homes.size();
        homes.keySet().removeIf(k -> idPrefix == null || k.equals(idPrefix) || k.startsWith(idPrefix + "{"));
        setDirty();
        return before - homes.size();
    }

    /** True when two positions are the same storage (the two halves of a double chest count as one). */
    public static boolean sameStorage(Level level, long a, long b) {
        if (a == b) return true;
        BlockPos p = BlockPos.of(a);
        var st = level.getBlockState(p);
        if (st.getBlock() instanceof ChestBlock && st.hasProperty(ChestBlock.TYPE) && st.getValue(ChestBlock.TYPE) != ChestType.SINGLE)
            return p.relative(ChestBlock.getConnectedDirection(st)).asLong() == b;
        return false;
    }

    private static LeafyMemory load(CompoundTag tag) {
        LeafyMemory m = new LeafyMemory();
        CompoundTag h = tag.getCompound("Homes");
        for (String k : h.getAllKeys()) m.homes.put(k, h.getLong(k));
        return m;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag h = new CompoundTag();
        homes.forEach(h::putLong);
        tag.put("Homes", h);
        return tag;
    }
}
