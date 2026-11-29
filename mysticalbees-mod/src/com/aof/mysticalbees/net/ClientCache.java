package com.aof.mysticalbees.net;

import net.minecraft.core.BlockPos;

import java.util.HashMap;
import java.util.Map;

/** Last pollination answers from the server, keyed by crop position. */
public final class ClientCache {
    private static final Map<Long, MBNetwork.Info> INFO = new HashMap<>();
    private static final Map<Long, Long> ASKED = new HashMap<>();

    static void put(MBNetwork.Info i) { INFO.put(i.pos().asLong(), i); }

    public static MBNetwork.Info get(BlockPos pos) { return INFO.get(pos.asLong()); }

    /** Ask the server about this crop at most twice a second. */
    public static void request(BlockPos pos) {
        long now = System.currentTimeMillis();
        Long last = ASKED.get(pos.asLong());
        if (last != null && now - last < 500) return;
        if (ASKED.size() > 256) { ASKED.clear(); INFO.clear(); }
        ASKED.put(pos.asLong(), now);
        if (MBNetwork.CHANNEL != null) MBNetwork.CHANNEL.sendToServer(new MBNetwork.Query(pos.immutable()));
    }

    private ClientCache() {}
}
