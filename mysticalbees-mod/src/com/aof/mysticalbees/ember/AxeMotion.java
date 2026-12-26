package com.aof.mysticalbees.ember;

/**
 * The Ember Greataxe's body animation as pure maths (no Minecraft), so it can be tested and sampled for previews.
 * Times are in ticks (20 a second, fractions allowed for smooth frames). Angles in radians, offsets in blocks.
 *
 * Beat sheet (owner's animation directive):
 *  Wind-up, while right-click is held. Ticks 0-6: the body twists right and both arms carry the axe out level behind
 *  the right side, cocked like a bat, while the knees bend and the stance widens. Then it holds that coiled pose, breathing, with a tremble in the arms that
 *  grows the longer it is held (tension building).
 *  Spin, on release (20 ticks; the beats below are on a 16-beat timeline stretched to fit). 0-2: the last of the anticipation, a small dip as the feet plant and the body starts
 *  to unwind slowly while the arms and axe drag behind. 2-8: the action, the body whips round through most of a full
 *  turn, torso leading and the head lagging; the arms catch up just as the hit lands (beat 5, tick 6), so the axe is moving
 *  fastest there, out level so it sweeps a flat circle. 8-12: follow-through, the turn carries past a full circle,
 *  the arms dip with the axe's weight and the body leans out against the spin. 12-16: recovery, the turn settles back,
 *  the body rises and the arms return to the normal pose.
 */
public final class AxeMotion {
    public static final int WINDUP_IN = 6, SPIN_TICKS = 20, HIT_TICK = 6;
    /** The spin's keys below are written on a 16-beat timeline and played 1.25 times slower, so the heavy axe takes a full second. */
    static final float SPIN_STRETCH = SPIN_TICKS / 16f;
    /** Right-click must be held this long before a release swings (shorter is cancelled). */
    public static final int MIN_HOLD = 10;

    /** One sampled pose. Arm, leg, torso and head angles are absolute (vanilla's own pose is blended in by weight). */
    public static final class Pose {
        public float bodyYaw, bodyY, bodyLean;                 // whole body: turn, height, sideways lean
        public float torsoYaw, headYaw;
        public float rArmX, rArmY, rArmZ, lArmX, lArmY, lArmZ;
        public float rLegX, rLegZ, lLegX, lLegZ;
        /** How much of this pose replaces vanilla's for the limbs, torso and head: 0 to 1. */
        public float weight;
    }

    // the coiled wind-up pose, held
    static final float H_YAW = rad(-50), H_Y = -0.06f, H_TORSO = -0.35f, H_HEAD = 0.30f;
    static final float H_RAX = -1.5f, H_RAY = 1.9f, H_RAZ = 0f, H_LAX = -1.4f, H_LAY = 1.0f, H_LAZ = 0f;
    static final float H_RLX = -0.18f, H_RLZ = 0.12f, H_LLX = 0.14f, H_LLZ = -0.12f;

    static float rad(float deg) { return (float) Math.toRadians(deg); }

    /** Catmull-Rom through keys (t, v): smooth speed through every key, so nothing snaps. Clamped at the ends. */
    static float curve(float[][] k, float t) {
        if (t <= k[0][0]) return k[0][1];
        int n = k.length;
        if (t >= k[n - 1][0]) return k[n - 1][1];
        int i = 0;
        while (t > k[i + 1][0]) i++;
        float t0 = k[i][0], t1 = k[i + 1][0];
        float p0 = k[Math.max(0, i - 1)][1], p1 = k[i][1], p2 = k[i + 1][1], p3 = k[Math.min(n - 1, i + 2)][1];
        float u = (t - t0) / (t1 - t0), u2 = u * u, u3 = u2 * u;
        return 0.5f * ((2 * p1) + (-p0 + p2) * u + (2 * p0 - 5 * p1 + 4 * p2 - p3) * u2 + (-p0 + 3 * p1 - 3 * p2 + p3) * u3);
    }

    static float easeOutCubic(float x) { x = Math.max(0, Math.min(1, x)); return 1 - (1 - x) * (1 - x) * (1 - x); }
    static float easeInOutSine(float x) { x = Math.max(0, Math.min(1, x)); return (float) (-(Math.cos(Math.PI * x) - 1) / 2); }

    /** Held for {@code t} ticks: easing into the coiled pose, then holding it with breath and a growing tremble. */
    public static Pose windup(float t) {
        float e = easeOutCubic(t / WINDUP_IN);
        Pose p = new Pose();
        float breath = (float) Math.sin(t * 0.35) * 0.012f;
        float tremble = (float) Math.sin(t * 2.1) * Math.min(0.035f, Math.max(0, t - WINDUP_IN) * 0.0012f);
        p.bodyYaw = H_YAW * e;
        p.bodyY = H_Y * e + breath * e;
        p.bodyLean = 0;
        p.torsoYaw = H_TORSO * e; p.headYaw = H_HEAD * e;
        p.rArmX = H_RAX + tremble; p.rArmY = H_RAY; p.rArmZ = H_RAZ;
        p.lArmX = H_LAX - tremble; p.lArmY = H_LAY; p.lArmZ = H_LAZ;
        p.rLegX = H_RLX; p.rLegZ = H_RLZ; p.lLegX = H_LLX; p.lLegZ = H_LLZ;
        p.weight = e;
        return p;
    }

    private static final float[][] YAW = {{0, rad(-50)}, {1, rad(-46)}, {2, rad(-30)}, {4, rad(60)}, {6, rad(190)}, {8, rad(300)},
            {10, rad(355)}, {12, rad(372)}, {14, rad(366)}, {16, rad(360)}};
    private static final float[][] BODY_Y = {{0, H_Y}, {2, -0.10f}, {6, -0.04f}, {10, -0.08f}, {13, -0.02f}, {16, 0}};
    private static final float[][] LEAN = {{0, 0}, {4, 0.08f}, {8, 0.14f}, {11, 0.05f}, {16, 0}};
    private static final float[][] TORSO = {{0, H_TORSO}, {2, -0.20f}, {4, 0.25f}, {8, 0.20f}, {12, 0.05f}, {16, 0}};
    private static final float[][] HEAD = {{0, H_HEAD}, {2, 0.20f}, {4, -0.25f}, {8, -0.20f}, {12, 0}, {16, 0}};
    private static final float[][] RAX = {{0, H_RAX}, {4, -1.55f}, {9, -1.50f}, {12, -1.2f}, {16, -0.6f}};
    private static final float[][] RAY = {{0, H_RAY}, {2, 1.75f}, {4, 0.8f}, {5, 0.4f}, {9, 0.45f}, {12, 0.2f}, {16, 0}};
    private static final float[][] RAZ = {{0, H_RAZ}, {16, 0}};
    private static final float[][] LAX = {{0, H_LAX}, {4, -1.50f}, {9, -1.45f}, {12, -1.15f}, {16, -0.5f}};
    private static final float[][] LAY = {{0, H_LAY}, {2, 0.95f}, {4, 0.7f}, {5, 0.6f}, {9, 0.7f}, {12, 0.35f}, {16, 0}};
    private static final float[][] LAZ = {{0, H_LAZ}, {4, 0}, {16, 0}};
    private static final float[][] RLX = {{0, H_RLX}, {12, H_RLX}, {16, 0}};
    private static final float[][] RLZ = {{0, H_RLZ}, {12, H_RLZ}, {16, 0}};
    private static final float[][] LLX = {{0, H_LLX}, {12, H_LLX}, {16, 0}};
    private static final float[][] LLZ = {{0, H_LLZ}, {12, H_LLZ}, {16, 0}};

    /** {@code t} ticks after the release. */
    public static Pose spin(float ticks) {
        float t = ticks / SPIN_STRETCH;
        Pose p = new Pose();
        p.bodyYaw = curve(YAW, t); p.bodyY = curve(BODY_Y, t); p.bodyLean = curve(LEAN, t);
        p.torsoYaw = curve(TORSO, t); p.headYaw = curve(HEAD, t);
        p.rArmX = curve(RAX, t); p.rArmY = curve(RAY, t); p.rArmZ = curve(RAZ, t);
        p.lArmX = curve(LAX, t); p.lArmY = curve(LAY, t); p.lArmZ = curve(LAZ, t);
        p.rLegX = curve(RLX, t); p.rLegZ = curve(RLZ, t); p.lLegX = curve(LLX, t); p.lLegZ = curve(LLZ, t);
        p.weight = t < 11 ? 1 : 1 - easeInOutSine((t - 11) / 5f);
        return p;
    }

    public static boolean spinDone(float t) { return t >= SPIN_TICKS; }

    private AxeMotion() {}
}
