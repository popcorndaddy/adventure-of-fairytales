package com.aof.mysticalbees;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

/** Per-dimension record of which crops bees have pollinated. */
public class PollinationData extends SavedData {
    public static final class Mark {
        public final String species;
        public int visits;
        public long time;
        Mark(String species, int visits, long time) { this.species = species; this.visits = visits; this.time = time; }
    }

    private final Map<Long, Mark> marks = new HashMap<>();

    public static PollinationData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(PollinationData::load, PollinationData::new, "mysticalbees_pollination");
    }

    public Mark get(BlockPos pos, long now) {
        Mark m = marks.get(pos.asLong());
        if (m != null && now - m.time > MBConfig.MARK_EXPIRY.get()) { marks.remove(pos.asLong()); setDirty(); return null; }
        return m;
    }

    public Mark visit(BlockPos pos, String species, long now) {
        Mark m = get(pos, now);
        if (m == null || !m.species.equals(species)) { m = new Mark(species, 0, now); marks.put(pos.asLong(), m); }
        m.visits++;
        m.time = now;
        setDirty();
        return m;
    }

    public Mark remove(BlockPos pos, long now) {
        Mark m = get(pos, now);
        if (marks.remove(pos.asLong()) != null) setDirty();
        return m;
    }

    public static PollinationData load(CompoundTag tag) {
        PollinationData d = new PollinationData();
        ListTag list = tag.getList("marks", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag c = list.getCompound(i);
            d.marks.put(c.getLong("p"), new Mark(c.getString("s"), c.getInt("v"), c.getLong("t")));
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<Long, Mark> e : marks.entrySet()) {
            CompoundTag c = new CompoundTag();
            c.putLong("p", e.getKey());
            c.putString("s", e.getValue().species);
            c.putInt("v", e.getValue().visits);
            c.putLong("t", e.getValue().time);
            list.add(c);
        }
        tag.put("marks", list);
        return tag;
    }
}
