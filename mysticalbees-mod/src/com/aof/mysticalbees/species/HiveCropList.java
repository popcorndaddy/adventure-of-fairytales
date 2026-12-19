package com.aof.mysticalbees.species;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The crops a hive's bees can tend: every tendable crop within the species' radius across, from 4 blocks below the
 * hive to 2 above. Kept up to date by block events, so a bee looking for work reads this list instead of scanning
 * about 1,000 blocks. Positions are packed like Minecraft's BlockPos.asLong. No Minecraft classes, so it is tested in
 * plain Java (tools/bench/javatest/run_hivecrops.sh).
 */
public final class HiveCropList {
    public static final long NONE = Long.MIN_VALUE;
    public static final int BELOW = 4, ABOVE = 2;

    private final int hx, hy, hz, radius;
    private final List<Long> order = new ArrayList<>();
    private final Set<Long> members = new HashSet<>();

    public HiveCropList(int hx, int hy, int hz, int radius) {
        this.hx = hx; this.hy = hy; this.hz = hz; this.radius = radius;
    }

    public boolean inReach(int x, int y, int z) {
        return Math.abs(x - hx) <= radius && Math.abs(z - hz) <= radius && y - hy >= -BELOW && y - hy <= ABOVE;
    }

    /** Adds a crop if it is in reach and not already listed; true when the list changed. */
    public boolean add(int x, int y, int z) {
        if (!inReach(x, y, z)) return false;
        long p = pack(x, y, z);
        if (!members.add(p)) return false;
        order.add(p);
        return true;
    }

    public boolean remove(int x, int y, int z) {
        long p = pack(x, y, z);
        if (!members.remove(p)) return false;
        order.remove(Long.valueOf(p));
        return true;
    }

    /** The crop to visit on the given turn: each turn moves one step round the list, so every crop gets visits. */
    public long next(int turn) {
        if (order.isEmpty()) return NONE;
        return order.get(Math.floorMod(turn, order.size()));
    }

    public boolean contains(int x, int y, int z) { return members.contains(pack(x, y, z)); }

    public int size() { return order.size(); }

    public void clear() { order.clear(); members.clear(); }

    // ------------------------------------------------ BlockPos.asLong's packing: x 26 bits, z 26 bits, y 12 bits
    private static final int XZ_BITS = 26, Y_BITS = 12, X_SHIFT = Y_BITS + XZ_BITS, Z_SHIFT = Y_BITS;
    private static final long XZ_MASK = (1L << XZ_BITS) - 1, Y_MASK = (1L << Y_BITS) - 1;

    public static long pack(int x, int y, int z) {
        return ((x & XZ_MASK) << X_SHIFT) | ((z & XZ_MASK) << Z_SHIFT) | (y & Y_MASK);
    }

    public static int x(long p) { return (int) (p << (64 - X_SHIFT - XZ_BITS) >> (64 - XZ_BITS)); }
    public static int y(long p) { return (int) (p << (64 - Y_BITS) >> (64 - Y_BITS)); }
    public static int z(long p) { return (int) (p << (64 - Z_SHIFT - XZ_BITS) >> (64 - XZ_BITS)); }
}
