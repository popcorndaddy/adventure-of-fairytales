package com.aof.industry.resonance;

/**
 * Chapter 10's numbers, kept apart from Minecraft so the bench can check them: how a crystal dims as an Extractor draws it, how a stack of
 * Cells fills and empties, what the jars show, and the arc the stream of light follows.
 */
public final class ResonanceFlow {
    private ResonanceFlow() {}

    /** The steps a crystal fades through as an Extractor draws it (owner, 25 Dec: it fades slowly, not on or off). */
    public static final int STEPS = 6;
    /** How dim a crystal is once drawn mB of its holds mB have been taken: 0 full, a step darker for each sixth taken, 6 dark (empty). */
    public static int drainStep(double drawn, double holds) {
        if (holds <= 0 || drawn >= holds - 1e-9) return STEPS;
        return (int) Math.max(0, Math.min(STEPS - 1, Math.floor(STEPS * drawn / holds + 1e-9)));
    }

    /** Where to start counting on a crystal that is already partly drawn (step k of 6 has had k sixths taken). */
    public static double startingDrawn(int step, double holds) { return step <= 0 ? 0 : step >= STEPS ? holds : holds * step / STEPS; }

    /** The Extractor's belly, 0 (empty) to 8 (full), the same way a Cell shows. */
    public static int bellyLevel(long stored, long cap) { return steps(stored, cap, 8); }

    /** The light in a Cell, 0 (empty) to 8 (full). Any charge shows at least one step; only a full Cell shows all eight. */
    public static int cellLevel(long stored, long cap) { return steps(stored, cap, 8); }
    private static int steps(long stored, long cap, int n) {
        if (stored <= 0 || cap <= 0) return 0;
        if (stored >= cap) return n;
        return (int) Math.max(1, Math.min(n - 1, Math.ceil(n * (double) stored / cap)));
    }

    /** Fills a stack of Cells bottom first (index 0 is the bottom); returns how much went in. */
    public static long fill(long[] stored, long cap, long amount) {
        long in = 0;
        for (int i = 0; i < stored.length && amount > in; i++) {
            long take = Math.min(cap - stored[i], amount - in);
            if (take > 0) { stored[i] += take; in += take; }
        }
        return in;
    }

    /** Takes from a stack of Cells top first; returns how much came out. */
    public static long drain(long[] stored, long amount) {
        long out = 0;
        for (int i = stored.length - 1; i >= 0 && amount > out; i--) {
            long take = Math.min(stored[i], amount - out);
            if (take > 0) { stored[i] -= take; out += take; }
        }
        return out;
    }

    /** A point on the stream of light at t (0 at the sender, 1 at the Cell): a gentle arc that rises higher the further it goes. */
    public static double[] stream(double[] a, double[] b, double t) {
        double dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
        double lift = 0.8 + 0.12 * Math.sqrt(dx * dx + dy * dy + dz * dz);
        double[] c = {(a[0] + b[0]) / 2, Math.max(a[1], b[1]) + lift, (a[2] + b[2]) / 2};
        double u = 1 - t;
        return new double[]{u * u * a[0] + 2 * u * t * c[0] + t * t * b[0], u * u * a[1] + 2 * u * t * c[1] + t * t * b[1], u * u * a[2] + 2 * u * t * c[2] + t * t * b[2]};
    }
}
