package com.aof.buddies.mind.storage.mc;

import com.aof.buddies.mind.mc.MindNbt;
import com.aof.buddies.mind.storage.StorageMarks;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** The players' storage marks for one dimension, saved with the world and shared by every player. */
public final class StorageMarksData extends SavedData {
    private static final String NAME = "aof_storerooms";          // the name from 1.29, so marks made then carry over
    private StorageMarks marks = new StorageMarks();

    public static StorageMarksData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(StorageMarksData::load, StorageMarksData::new, NAME);
    }

    public StorageMarks marks() { return marks; }
    public boolean isMarked(BlockPos p) { return marks.isMarked(p.asLong()); }
    public void changed() { setDirty(); }

    private static StorageMarksData load(CompoundTag tag) {
        StorageMarksData d = new StorageMarksData();
        d.marks = StorageMarks.load(MindNbt.read(tag.getCompound("Rooms")));
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) { tag.put("Rooms", MindNbt.write(marks.save())); return tag; }
}
