package com.aof.mysticalbees.dragon;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Where wild stage 5 dragons have been seen, per dimension and kind, for the Seeker Bees: a dragon is noted whenever it
 * is loaded (as the world loads around players) and forgotten when it dies or is tamed. At most a few dozen a kind.
 */
public final class DragonSightings extends SavedData {
    static final String ID = "mysticalbees_dragon_sightings";
    static final int MAX_PER_KIND = 48;
    /** Two sightings closer than this are one den. */
    static final int SAME_DEN = 48;

    private final Map<String, List<BlockPos>> seen = new HashMap<>();

    public static DragonSightings of(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(DragonSightings::load, DragonSightings::new, ID);
    }

    public void note(String kind, BlockPos at) {
        List<BlockPos> list = seen.computeIfAbsent(kind, k -> new ArrayList<>());
        for (BlockPos p : list) if (p.distSqr(at) < SAME_DEN * SAME_DEN) return;
        list.add(at.immutable());
        if (list.size() > MAX_PER_KIND) list.remove(0);
        setDirty();
    }

    public void forget(String kind, BlockPos at) {
        List<BlockPos> list = seen.get(kind);
        if (list != null && list.removeIf(p -> p.distSqr(at) < SAME_DEN * SAME_DEN)) setDirty();
    }

    /** The nearest sighting of this kind within reach blocks, or null. */
    public BlockPos nearest(String kind, BlockPos from, int reach) {
        BlockPos best = null;
        double bestD = (double) reach * reach;
        for (BlockPos p : seen.getOrDefault(kind, List.of())) {
            double d = p.distSqr(from);
            if (d < bestD) { bestD = d; best = p; }
        }
        return best;
    }

    static DragonSightings load(CompoundTag tag) {
        DragonSightings s = new DragonSightings();
        for (String k : tag.getAllKeys()) {
            List<BlockPos> list = new ArrayList<>();
            for (Tag t : tag.getList(k, Tag.TAG_COMPOUND)) list.add(NbtUtils.readBlockPos((CompoundTag) t));
            s.seen.put(k, list);
        }
        return s;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        seen.forEach((k, list) -> {
            ListTag l = new ListTag();
            for (BlockPos p : list) l.add(NbtUtils.writeBlockPos(p));
            tag.put(k, l);
        });
        return tag;
    }
}
