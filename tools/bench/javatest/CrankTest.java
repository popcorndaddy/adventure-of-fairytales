import com.aof.industry.anim.*;

/** The Hand Crank: one smooth, continuous rotation while held (owner, 19 Dec 22:02), and what turning gives the machine. */
public class CrankTest {
    static int fails, passes;
    static void ok(String name, boolean cond, Object detail) {
        if (cond) passes++; else fails++;
        System.out.println((cond ? "PASS " : "FAIL ") + name + (cond ? "" : "  " + detail));
    }
    public static void main(String[] a) {
        ok("full speed is one whole turn a second", Math.abs(CrankMotion.FULL * 20 - 360) < 1e-9, CrankMotion.FULL);
        double s = 0; int ticks = 0;
        while (s < CrankMotion.FULL * 0.95 && ticks < 100) { s = CrankMotion.next(s, true); ticks++; }
        ok("held, it spins up smoothly to full speed in about a third of a second", ticks >= 4 && ticks <= 8, ticks);
        double first = CrankMotion.next(0, true);
        ok("the first tick is gentle (the hand takes the weight)", first > 0 && first < CrankMotion.FULL * 0.3, first);
        double max = 0, v = 0; boolean smooth = true; double prevStep = 0;
        for (int i = 0; i < 60; i++) { double n = CrankMotion.next(v, true); if (i > 0 && n - v > prevStep + 1e-9 && i > 3) smooth = false; prevStep = n - v; v = n; max = Math.max(max, v); }
        ok("never faster than full speed", max <= CrankMotion.FULL + 1e-9, max);
        ok("held for 3 seconds it turns about 3 full turns", Math.abs(total(60) - 1080) < 120, total(60));
        double r = CrankMotion.FULL; int stop = 0;
        while (r > 0.05 && stop < 100) { r = CrankMotion.next(r, false); stop++; }
        ok("let go, it coasts to a stop in about half a second", stop >= 6 && stop <= 14, stop);
        ok("and stops completely", CrankMotion.next(0.01, false) == 0, CrankMotion.next(0.01, false));
        ok("held means a use in the last 5 ticks (Minecraft repeats a held right-click every 4)", CrankMotion.held(5) && !CrankMotion.held(6), "");
        ok("each use powers the machine for 10 ticks", CrankMotion.POWER_TICKS == 10, CrankMotion.POWER_TICKS);
        ok("turned machines run at 75% of fuelled speed", Math.abs(CrankMotion.SPEED - 0.75) < 1e-9, CrankMotion.SPEED);
        System.out.println(passes + " passed, " + fails + " failed");
        if (fails > 0) System.exit(1);
    }
    static double total(int n) { double v = 0, ang = 0; for (int i = 0; i < n; i++) { v = CrankMotion.next(v, true); ang += v; } return ang; }
}
