package com.aof.buddies.mind.storage.mc;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.items.IItemHandler;

/**
 * How the Storage Index understands one kind of container (spec 3 and 17). Each adapter says whether it handles a
 * block entity, where the container is filed (a double chest is one container), and how to reach its inventory.
 * An adapter only claims what it really understands: a storage mod whose inventory isn't exposed gets no adapter.
 */
public interface StorageAdapter {
    /** A short name for /storage and debugging ("vanilla chest", "Sophisticated Storage"). */
    String name();

    /** Whether this is a container this adapter understands. */
    boolean handles(BlockEntity be);

    /** Where the index files it. Most containers are one block; a double chest is filed under one half. */
    default BlockPos canonical(ServerLevel level, BlockPos p) { return StorageAdapters.canonical(level.getBlockState(p), p); }

    /** Its inventory as items can be moved in and out of it (the whole double chest for a double chest). */
    IItemHandler inventory(ServerLevel level, BlockPos p, BlockEntity be);
}
