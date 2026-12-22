package com.aof.mysticalbees.swarm;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Where swarms hang now, and when each 64 by 64 area last had one (with its rolled wait). Saved with the world. */
public class SwarmData extends SavedData {
    private final Map<Long, Long> hanging = new HashMap<>();
    private final Map<Long, long[]> areas = new HashMap<>();

    public static SwarmData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(SwarmData::load, SwarmData::new, "mysticalbees_swarms");
    }

    public List<int[]> hangingXZ() {
        List<int[]> out = new ArrayList<>();
        for (long p : hanging.keySet()) out.add(new int[]{BlockPos.getX(p), BlockPos.getZ(p)});
        return out;
    }

    public boolean areaReady(int x, int z, long now) {
        long[] a = areas.get(SwarmRules.area(x, z));
        return a == null || SwarmRules.areaReady(a[0], a[1], now);
    }

    public void added(BlockPos pos, long now, double roll) {
        hanging.put(pos.asLong(), now);
        areas.put(SwarmRules.area(pos.getX(), pos.getZ()), new long[]{now, SwarmRules.areaWait(roll)});
        setDirty();
    }

    public void gone(BlockPos pos) {
        if (hanging.remove(pos.asLong()) != null) setDirty();
    }

    public static SwarmData load(CompoundTag tag) {
        SwarmData d = new SwarmData();
        for (Tag t : tag.getList("Hanging", Tag.TAG_COMPOUND)) d.hanging.put(((CompoundTag) t).getLong("Pos"), ((CompoundTag) t).getLong("Born"));
        for (Tag t : tag.getList("Areas", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            d.areas.put(c.getLong("Area"), new long[]{c.getLong("Last"), c.getLong("Wait")});
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag h = new ListTag(), a = new ListTag();
        hanging.forEach((p, b) -> { CompoundTag c = new CompoundTag(); c.putLong("Pos", p); c.putLong("Born", b); h.add(c); });
        areas.forEach((k, v) -> { CompoundTag c = new CompoundTag(); c.putLong("Area", k); c.putLong("Last", v[0]); c.putLong("Wait", v[1]); a.add(c); });
        tag.put("Hanging", h);
        tag.put("Areas", a);
        return tag;
    }
}
