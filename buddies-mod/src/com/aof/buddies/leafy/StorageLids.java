package com.aof.buddies.leafy;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import net.p3pp3rf1y.sophisticatedstorage.block.ChestBlockEntity;
import net.p3pp3rf1y.sophisticatedstorage.network.StorageOpennessMessage;
import net.p3pp3rf1y.sophisticatedstorage.network.StoragePacketHandler;

/** Sophisticated Storage chests keep their lid state apart from vanilla's; this lifts it for every nearby player. */
final class StorageLids {
    private StorageLids() {}

    static void set(Level level, BlockPos p, BlockEntity be, boolean open) {
        if (!(be instanceof ChestBlockEntity chest)) return;
        chest.setShouldBeOpen(open);
        StoragePacketHandler.INSTANCE.sendToAllNear(level.dimension(), Vec3.atCenterOf(p), 48, new StorageOpennessMessage(p, open));
    }
}
