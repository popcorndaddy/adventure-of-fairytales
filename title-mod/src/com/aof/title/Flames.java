package com.aof.title;

import com.aof.title.Time.Flicker;
import com.mojang.blaze3d.platform.NativeImage;

/** The campfire: tongues of flame drawn on a coarse grid the size of the painting's own blocks. */
final class Flames {
    static final int W = 26, H = 40, CELL = 9;
    private static final double[][] TONGUES = {{-6, .60, 4.6, 2, .1}, {-1.2, 1, 6.4, 3, .55}, {4.6, .78, 5.2, 2, .8}, {8.6, .42, 3.4, 3, .3}};   // place, height, width, sway, phase
    private static final int[][] RAMP = {{150, 30, 8, 158}, {214, 62, 12, 219}, {250, 112, 20, 255}, {255, 160, 38, 255}, {255, 206, 82, 255}, {255, 240, 160, 255}};
    private static final double[] STEPS = {.12, .24, .38, .56, .76, .98};
    /** When something stirs the fire, and how much: two pokes and the pebble. */
    static final double[][] STIRS = {{3.55, 1}, {4.35, .8}, {14.42, .75}};
    private final double[][] big = noise(60, 13), small = noise(61, 17); private final Flicker[] tall = new Flicker[4], sway = new Flicker[4];

    Flames() { for (int i = 0; i < 4; i++) { tall[i] = new Flicker(20 + i, 1.5); sway[i] = new Flicker(30 + i, .9); } }
    private static double[][] noise(long seed, int w) { java.util.Random r = new java.util.Random(seed); double[][] n = new double[48][w]; for (double[] a : n) for (int i = 0; i < w; i++) a[i] = r.nextDouble(); return n; }
    static double flare(double t) { double s = 0; for (double[] k : STIRS) if (t > k[0]) s += k[1] * Time.ease((t - k[0]) / .12) * Math.exp(-(t - k[0]) / .55); return s; }
    private static double at(double[][] n, double x, double y) {
        int w = n[0].length, x0 = (int) Math.floor(x), y0 = (int) Math.floor(y); double a = x - x0, b = y - y0; a = a * a * (3 - 2 * a); b = b * b * (3 - 2 * b);
        double[] p = n[Math.floorMod(y0, 48)], q = n[Math.floorMod(y0 + 1, 48)]; int i = Math.floorMod(x0, w), j = Math.floorMod(x0 + 1, w);
        return (p[i] * (1 - a) + p[j] * a) * (1 - b) + (q[i] * (1 - a) + q[j] * a) * b;
    }
    void draw(double t, NativeImage im) {
        double L = Time.LOOP, T = Time.TAU, fl = flare(t);
        for (int y = 0; y < H; y++) for (int x = 0; x < W; x++) {
            double up = H - 1 - y, u = x - (W - 1) / 2.0, n = .6 * at(big, x / 3.2, up / 5.2 - 48 * t * 7 / L) + .4 * at(small, x / 2.0, up / 3.4 - 48 * t * 11 / L + 9) - .5, h = -9;
            for (int k = 0; k < 4; k++) {
                double[] g = TONGUES[k]; double b = up / ((22 + 7 * fl) * g[1] * (1 + .20 * tall[k].at(t)));
                double c = u - g[0] * (1 - .35 * b) - (1.5 * Math.sin(T * (g[3] * 3 * t / L + g[4])) + .9 * sway[k].at(t)) * Math.pow(Time.clamp(b, 0, 1.3), 1.4) - .9 * Math.sin(b * 6 - T * t * (15 + 3 * k) / L + k) * b;
                h = Math.max(h, (1 - Math.abs(c) / (g[2] * (1 + .12 * fl) * Math.pow(Time.clamp(1.05 - b, 0, 1), .62) + .01)) * .95 - b * .5 + .34);
            }
            h += n * (.9 + 1.3 * Time.clamp(up / 22, 0, 1.4)); h = Math.max(h, Math.sqrt(Time.clamp(1 - Math.abs(u) / 11.5, 0, 1)) * Time.clamp(1 - up / 6, 0, 1) * .75 + n * .8) - Time.clamp((up - 15 - 8 * fl) / 8, 0, 9) * .55;
            int s = -1; while (s < 5 && h >= STEPS[s + 1]) s++;
            im.setPixelRGBA(x, y, s < 0 ? 0 : RAMP[s][3] << 24 | RAMP[s][2] << 16 | RAMP[s][1] << 8 | RAMP[s][0]);
        }
    }
}
