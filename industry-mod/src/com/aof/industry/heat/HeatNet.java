package com.aof.industry.heat;

import java.util.*;

/**
 * Which machines an Ember Boiler heats (redesign v2 §3, Ch 4): every machine touching the boiler, and every machine
 * touching a Brass Heat Pipe joined to it, up to {@code maxPipes} pipes away and {@code maxMachines} machines, nearest
 * first. Heat travels through pipes only, never through a machine. Positions are longs (BlockPos.asLong in game).
 * No Minecraft classes: unit-tested by HeatTest.
 */
public final class HeatNet {
    private HeatNet() {}

    public interface World {
        boolean pipe(long p);
        boolean machine(long p);
        long[] around(long p);
    }

    public record Found(List<Long> machines, List<Long> pipes) {}

    /** Shared heat burns this much of what the machines would burn on their own. */
    public static final double SHARED = 0.8;

    public static Found find(long boiler, World w, int maxPipes, int maxMachines) {
        List<Long> machines = new ArrayList<>(), pipes = new ArrayList<>();
        Set<Long> seen = new HashSet<>(); seen.add(boiler);
        ArrayDeque<long[]> q = new ArrayDeque<>();                   // {position, pipes walked to get here}
        q.add(new long[]{boiler, 0});
        while (!q.isEmpty() && machines.size() < maxMachines) {
            long[] cur = q.poll();
            for (long n : w.around(cur[0])) {
                if (!seen.add(n)) continue;
                if (w.machine(n)) { if (machines.size() < maxMachines) machines.add(n); }
                else if (w.pipe(n) && cur[1] < maxPipes) { pipes.add(n); q.add(new long[]{n, cur[1] + 1}); }
            }
        }
        return new Found(machines, pipes);
    }

    /** Fuel the boiler burns this tick for machines that would each burn {@code demands} on their own. */
    public static double cost(List<Double> demands) {
        double s = 0;
        for (double d : demands) s += d;
        return s * SHARED;
    }
}
