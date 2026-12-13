package com.aof.buddies.leafy;

import com.aof.buddies.BuddiesMod;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Remembers every chest or barrel a player has placed, per dimension, so a following traveler only ever unpacks
 * into storage that belongs to someone, never into loot chests out in the world.
 */
@Mod.EventBusSubscriber(modid = BuddiesMod.MODID)
public class PlacedStorage extends SavedData {
    private static final String NAME = "aof_buddies_placed_storage";
    private final LongOpenHashSet placed = new LongOpenHashSet();

    public static PlacedStorage get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(PlacedStorage::load, PlacedStorage::new, NAME);
    }

    public boolean contains(BlockPos p) { return placed.contains(p.asLong()); }
    /** Counts this storage as a player's (the one-time claim for Leafies from before the "placed or marked" rule). */
    public void add(BlockPos p) { if (placed.add(p.asLong())) setDirty(); }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent e) {
        if (!(e.getEntity() instanceof Player) || !(e.getLevel() instanceof ServerLevel sl)) return;
        BlockEntity be = sl.getBlockEntity(e.getPos());
        if (be != null && OrganizeChestsGoal.isStorage(be)) { get(sl).placed.add(e.getPos().asLong()); get(sl).setDirty(); }
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent e) {
        if (e.getLevel() instanceof ServerLevel sl && get(sl).placed.remove(e.getPos().asLong())) get(sl).setDirty();
    }

    private static PlacedStorage load(CompoundTag tag) {
        PlacedStorage s = new PlacedStorage();
        for (long l : tag.getLongArray("Placed")) s.placed.add(l);
        return s;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putLongArray("Placed", placed.toLongArray());
        return tag;
    }
}
