package com.aof.industry.pipe;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Finds the way through a run of Item Pipes: every Import end that can be reached from a pipe, nearest first, with the
 * turns to get there. Directions are Minecraft's (0 down, 1 up, 2 north, 3 south, 4 west, 5 east); positions are longs.
 * No Minecraft classes: unit-tested by PipeTest.
 */
public final class Routes {
    private Routes() {}

    public interface World {
        /** The links of the pipe at {@code p} by direction, or null when there's no loaded pipe. */
        Link[] links(long p);
        long step(long p, int dir);
    }

    /** An Import end: the pipe it's on, the side, and the directions walked from the start (the last one is {@code side}). */
    public record Route(long pipe, int side, byte[] turns) {}

    public static List<Route> find(long start, World w, int maxPipes) {
        List<Route> out = new ArrayList<>();
        Map<Long, byte[]> walked = new HashMap<>();
        ArrayDeque<Long> q = new ArrayDeque<>();
        walked.put(start, new byte[0]); q.add(start);
        while (!q.isEmpty()) {
            long p = q.poll();
            Link[] links = w.links(p);
            if (links == null) continue;
            byte[] way = walked.get(p);
            for (int d = 0; d < 6; d++) {
                if (links[d] == Link.IMPORT) out.add(new Route(p, d, plus(way, d)));
                else if (links[d] == Link.PIPE && walked.size() < maxPipes) {
                    long n = w.step(p, d);
                    if (walked.putIfAbsent(n, plus(way, d)) == null) q.add(n);
                }
            }
        }
        return out;
    }

    private static byte[] plus(byte[] a, int d) {
        byte[] b = java.util.Arrays.copyOf(a, a.length + 1); b[a.length] = (byte) d; return b;
    }
}
