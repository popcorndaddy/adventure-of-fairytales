package com.aof.buddies.classes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Who walks which path. On the server it lives in the player's persisted data (it survives death); every client
 * keeps a copy of everyone's in {@link #KNOWN} for name badges and the selection screen.
 */
public final class ClassData {
    static final String KEY = "aof_class";
    /** Client side: every player's class, from the server. Server side: unused. */
    public static final Map<UUID, PlayerClass> KNOWN = new ConcurrentHashMap<>();

    static CompoundTag persisted(Player p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return root.getCompound(Player.PERSISTED_NBT_TAG);
    }

    /** The player's class, or null if they haven't chosen yet. Works on both sides. */
    public static PlayerClass get(Player p) {
        if (p.level().isClientSide) return KNOWN.get(p.getUUID());
        return PlayerClass.byId(persisted(p).getString(KEY));
    }

    static void set(Player p, PlayerClass c) {
        persisted(p).putString(KEY, c.id);
    }

    private ClassData() {}
}
