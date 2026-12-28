import com.aof.mysticalbees.ember.AxeMotion;
import com.aof.mysticalbees.ember.AxeMotion.Pose;

public class AxeMotionTest {
    static int failed = 0, passed = 0;
    static void check(boolean ok, String what) { if (ok) passed++; else { failed++; System.out.println("FAIL " + what); } }
    static float[] v(Pose p) { return new float[]{p.bodyYaw, p.bodyY, p.bodyLean, p.torsoYaw, p.headYaw, p.rArmX, p.rArmY, p.rArmZ, p.lArmX, p.lArmY, p.lArmZ, p.rLegX, p.rLegZ, p.lLegX, p.lLegZ, p.weight}; }
    static String[] N = {"bodyYaw", "bodyY", "lean", "torso", "head", "rArmX", "rArmY", "rArmZ", "lArmX", "lArmY", "lArmZ", "rLegX", "rLegZ", "lLegX", "lLegZ", "weight"};
    public static void main(String[] a) {
        // wind-up starts from the normal pose and settles into the hold
        Pose w0 = AxeMotion.windup(0);
        check(w0.weight == 0 && w0.bodyYaw == 0 && w0.bodyY == 0, "wind-up starts from the normal pose");
        check(Math.abs(AxeMotion.windup(AxeMotion.WINDUP_IN).weight - 1) < 1e-4, "fully coiled after the wind-up time");
        // releasing from the hold: the spin's first frame matches the held pose (only the tremble may differ, a hair)
        float[] hold = v(AxeMotion.windup(AxeMotion.MIN_HOLD)), s0 = v(AxeMotion.spin(0));
        float worst = 0; for (int i = 0; i < hold.length; i++) worst = Math.max(worst, Math.abs(hold[i] - s0[i]));
        check(worst < 0.05f, "no jump from the hold into the spin (worst " + worst + ")");
        // the spin ends where it began: a full turn, standing, limbs handed back to the normal pose
        Pose end = AxeMotion.spin(AxeMotion.SPIN_TICKS);
        check(Math.abs(end.bodyYaw - Math.PI * 2) < 1e-4 && Math.abs(end.bodyY) < 1e-4 && end.weight < 1e-4 && Math.abs(end.bodyLean) < 1e-4,
                "ends after one full turn, upright, back to the normal pose");
        // smooth: sampled every quarter tick, nothing jumps (the turn is fast, so it has its own limit)
        float step = 0.25f;
        for (int c = 0; c < N.length; c++) {
            float max = 0;
            for (float t = 0; t < AxeMotion.SPIN_TICKS; t += step) max = Math.max(max, Math.abs(v(AxeMotion.spin(t + step))[c] - v(AxeMotion.spin(t))[c]));
            float limit = c == 0 ? 0.32f : 0.2f;   // 0.32 rad a quarter tick is about 73 degrees a tick at the fastest
            check(max < limit, N[c] + " moves smoothly (largest quarter-tick step " + max + ")");
        }
        // the turn always goes the same way until the overshoot, then settles back a little: no wobble mid-spin
        boolean forward = true;
        for (float t = 0; t < 12; t += step) if (AxeMotion.spin(t + step).bodyYaw < AxeMotion.spin(t).bodyYaw - 1e-4) forward = false;
        check(forward, "the turn never runs backwards before the overshoot");
        // the hit lands mid-swing, with the axe level and the body well round
        Pose hit = AxeMotion.spin(AxeMotion.HIT_TICK);
        check(hit.bodyYaw > Math.toRadians(90) && hit.bodyYaw < Math.toRadians(200), "the hit lands while the body is mid-turn");
        check(Math.abs(hit.rArmX + 1.55f) < 0.15f, "the arms are out level when the hit lands");
        // a growing tremble while held, but never wild
        float tr = 0; for (float t = 20; t < 200; t += 0.5f) tr = Math.max(tr, Math.abs(AxeMotion.windup(t).rArmX + 1.5f));
        check(tr > 0.01f && tr <= 0.036f, "the held arms tremble a little (" + tr + ")");
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
