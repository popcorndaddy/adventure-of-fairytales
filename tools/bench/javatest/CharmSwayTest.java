import com.aof.mysticalbees.client.CharmSway;

/** Samples the Garden Post charm sway at every half tick and checks it moves smoothly. Run: run_sway.sh */
public class CharmSwayTest {
    static int fails, passes;
    static void ok(String name, boolean cond, Object detail) {
        if (cond) passes++; else fails++;
        System.out.println((cond ? "PASS " : "FAIL ") + name + (cond ? "" : "  " + detail));
    }

    public static void main(String[] args) {
        double ph = CharmSway.phase(123456789L);
        ok("A freshly hung charm starts pulled to the side", Math.abs(CharmSway.swing(1000, 0, ph) - CharmSway.HANG_ANGLE) < CharmSway.IDLE + 0.01,
            CharmSway.swing(1000, 0, ph));
        double maxStep = 0, maxIdle = 0, maxLate = 0;
        double prev = CharmSway.swing(0, 0, ph);
        for (double s = 0.5; s <= 400; s += 0.5) {
            double a = CharmSway.swing(s, s, ph);
            maxStep = Math.max(maxStep, Math.abs(a - prev));
            prev = a;
            if (s > 120) maxLate = Math.max(maxLate, Math.abs(a));
        }
        ok("No jump bigger than 3 degrees between half-tick samples (no pops)", maxStep < 3, maxStep);
        ok("The hang swing settles to the gentle idle sway within 6 seconds", maxLate <= CharmSway.IDLE + 0.01, maxLate);
        double prevIdle = CharmSway.swing(0, -1, ph);
        double idleStep = 0;
        for (double t = 0.5; t <= 2000; t += 0.5) {
            double a = CharmSway.swing(t, -1, ph);
            idleStep = Math.max(idleStep, Math.abs(a - prevIdle));
            prevIdle = a;
            maxIdle = Math.max(maxIdle, Math.abs(a));
        }
        ok("The idle sway stays within 2.5 degrees", maxIdle <= CharmSway.IDLE + 1e-9, maxIdle);
        ok("The idle sway moves (not frozen)", maxIdle > 1.0, maxIdle);
        double p1 = CharmSway.swing(40, -1, CharmSway.phase(1)), p2 = CharmSway.swing(40, -1, CharmSway.phase(2));
        ok("Neighbouring posts are out of step", Math.abs(p1 - p2) > 0.05, p1 + " " + p2);
        ok("The twist stays within 5 degrees", Math.abs(CharmSway.twist(24.25, ph)) <= CharmSway.TWIST, "");
        System.out.println(passes + " passed, " + fails + " failed");
        System.exit(fails == 0 ? 0 : 1);
    }
}
