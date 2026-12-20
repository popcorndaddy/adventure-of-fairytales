package com.aof.industry.anim;

/**
 * The metal on the anvil as a real ingot shape (a wide base, sloped sides, a narrow top), spreading wider and flatter
 * with every strike until it is a plate. Each step: base width, base depth, top width, top depth, height (pixels).
 * Matches tools/industry_art/ch1/ingot3d.py (the approved preview).
 */
public final class IngotShape {
    private IngotShape() {}

    public static final double[][] STEPS = {
            {7.0, 3.4, 5.0, 1.8, 2.0},
            {7.8, 4.0, 6.0, 2.6, 1.6},
            {8.6, 4.8, 7.2, 3.6, 1.2},
            {9.2, 5.6, 8.4, 4.9, 0.85},
            {9.8, 6.4, 9.4, 6.0, 0.6},
    };

    /** The shape part way from step a to step b (k from 0 to 1). */
    public static double[] between(int a, int b, double k) {
        double[] out = new double[5];
        for (int i = 0; i < 5; i++) out[i] = STEPS[a][i] + (STEPS[b][i] - STEPS[a][i]) * k;
        return out;
    }

    /** Steps 0-2 wear the ingot's colours, 3-4 the plate's. */
    public static boolean isPlate(int step) { return step >= 3; }
}
