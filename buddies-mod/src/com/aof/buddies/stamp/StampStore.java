package com.aof.buddies.stamp;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

/** Every stamp mark in one dimension, by block position. */
public final class StampStore extends SavedData {
    final Map<Long, Mark> marks = new HashMap<>();

    public static StampStore get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(StampStore::load, StampStore::new, "aof_buddies_stamps");
    }
    /** Leafy's check: is this container stamped? (false on the client) */
    public static boolean isStamped(Level level, BlockPos p) {
        if (!(level instanceof ServerLevel sl)) return false;
        var marks = get(sl).marks;
        if (marks.containsKey(p.asLong())) return true;
        var state = level.getBlockState(p);                    // a double chest is one container: either half's stamp counts
        if (state.getBlock() instanceof net.minecraft.world.level.block.ChestBlock
                && state.getValue(net.minecraft.world.level.block.ChestBlock.TYPE) != net.minecraft.world.level.block.state.properties.ChestType.SINGLE)
            return marks.containsKey(p.relative(net.minecraft.world.level.block.ChestBlock.getConnectedDirection(state)).asLong());
        return false;
    }
    public Mark at(BlockPos p) { return marks.get(p.asLong()); }
    public Map<Long, Mark> all() { return marks; }

    void put(ServerLevel level, BlockPos p, Mark m) {
        if (m == null) marks.remove(p.asLong()); else marks.put(p.asLong(), m);
        setDirty();
        StampNet.sendOne(level, p, m);
    }

    @Override public CompoundTag save(CompoundTag tag) {
        ListTag l = new ListTag();
        marks.forEach((pos, m) -> { CompoundTag t = m.save(); t.putLong("Pos", pos); l.add(t); });
        tag.put("Marks", l);
        return tag;
    }
    private static StampStore load(CompoundTag tag) {
        StampStore s = new StampStore();
        ListTag l = tag.getList("Marks", Tag.TAG_COMPOUND);
        for (int i = 0; i < l.size(); i++) s.marks.put(l.getCompound(i).getLong("Pos"), Mark.load(l.getCompound(i)));
        return s;
    }
}
