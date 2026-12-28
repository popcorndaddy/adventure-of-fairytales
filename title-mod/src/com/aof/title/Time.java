package com.aof.title;

import java.util.Random;

/** The scene's clock: everything repeats exactly every 24 seconds. */
final class Time {
    static final double LOOP = 24, TAU = Math.PI * 2;
    private Time() {}
    static double clamp(double x, double a, double b) { return x < a ? a : Math.min(x, b); }
    static double ease(double x) { x = clamp(x, 0, 1); return x * x * x * (x * (6 * x - 15) + 10); }
    static double wave(double beats, double t, double phase) { return Math.sin(TAU * (beats * t / LOOP + phase)); }

    /** An eased track: each key is {time, values...}; settles into and out of every key. */
    static double[] track(double[][] k, double t) {
        int n = k[0].length - 1; double[] out = new double[n];
        t = clamp(t, 0, LOOP);
        int i = 0; while (i < k.length - 1 && t >= k[i + 1][0]) i++;
        if (i == k.length - 1 || t <= k[0][0]) { System.arraycopy(k[i], 1, out, 0, n); return out; }
        double e = ease((t - k[i][0]) / (k[i + 1][0] - k[i][0]));
        for (int j = 0; j < n; j++) out[j] = k[i][j + 1] + (k[i + 1][j + 1] - k[i][j + 1]) * e;
        return out;
    }
    static double value(double[][] k, double t) { return track(k, t)[0]; }

    /** Flicker around zero that joins up at the end of the loop. */
    static final class Flicker {
        private final double[] f = new double[4], p = new double[4];
        Flicker(long seed, double rate) {
            Random r = new Random(seed * 7919 + 13);
            for (int k = 0; k < 4; k++) { f[k] = Math.max(1, (int) (rate * LOOP * (.45 + .55 * k * (.8 + .4 * r.nextDouble())))); p[k] = r.nextDouble(); }
        }
        double at(double t) { double v = 0; for (int k = 0; k < 4; k++) v += wave(f[k], t, p[k]) / (1 + k); return v / 2.08; }
    }
}
