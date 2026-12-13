package com.aof.buddies.mind.storage.mc;

import com.aof.buddies.mind.mc.MindNbt;
import com.aof.buddies.mind.mc.SortRulesData;
import com.aof.buddies.mind.storage.Storerooms;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The storerooms and marked chests of one dimension, saved with the world and shared by every player (owner, 13 Dec).
 * Changing a room re-files the lessons whose chest it now holds or no longer holds, so a lesson always belongs to the
 * room its chest is in.
 */
public final class StoreroomData extends SavedData {
    private static final String NAME = "aof_storerooms";
    private Storerooms rooms = new Storerooms();

    public static StoreroomData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(StoreroomData::load, StoreroomData::new, NAME);
    }

    public Storerooms rooms() { return rooms; }

    /** The scope a lesson about a chest at this spot belongs to: "room:<id>", or "loose" outside every room. */
    public String scopeAt(long pos) {
        Integer r = rooms.roomAt(BlockPos.getX(pos), BlockPos.getY(pos), BlockPos.getZ(pos));
        return r == null ? SortRulesData.LOOSE : "room:" + r;
    }

    public boolean isMarked(BlockPos p) { return rooms.isMarked(p.asLong()); }

    /** Call after any change to rooms or marks. */
    public void changed(ServerLevel level) {
        setDirty();
        SortRulesData.get(level).refile(level);
    }

    private static StoreroomData load(CompoundTag tag) {
        StoreroomData d = new StoreroomData();
        d.rooms = Storerooms.load(MindNbt.read(tag.getCompound("Rooms")));
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) { tag.put("Rooms", MindNbt.write(rooms.save())); return tag; }
}
