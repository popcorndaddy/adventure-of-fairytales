import com.aof.industry.anim.*;

/** The Hand Crank: each turn's motion (a quarter turn with a small overshoot) and what a turn gives the machine. */
public class CrankTest {
    static int fails, passes;
    static void ok(String name, boolean cond, Object detail) {
        if (cond) passes++; else fails++;
        System.out.println((cond ? "PASS " : "FAIL ") + name + (cond ? "" : "  " + detail));
    }
    public static void main(String[] a) {
        ok("a turn is a quarter turn", CrankMotion.STEP == 90, CrankMotion.STEP);
        ok("a turn lasts 4 ticks, the same as Minecraft repeats a held right-click", CrankMotion.TICKS == 4, CrankMotion.TICKS);
        ok("starts at 0 and ends at the full step", CrankMotion.turn(0) == 0 && Math.abs(CrankMotion.turn(CrankMotion.TICKS) - 1) < 1e-9, CrankMotion.turn(4));
        double peak = 0, prev = -1; boolean rising = true; int peakAt = 0;
        for (int i = 0; i <= 40; i++) {
            double t = CrankMotion.TICKS * i / 40.0, v = CrankMotion.turn(t);
            if (v > peak) { peak = v; peakAt = i; }
            if (i <= peakAt && v < prev - 1e-9) rising = false;
            prev = v;
        }
        ok("a small overshoot (weight): peak between 2% and 8% past the step", peak > 1.02 && peak < 1.08, peak);
        ok("rises smoothly up to the peak", rising, "");
        ok("the first tick moves less than half the step (anticipation of effort)", CrankMotion.turn(1) < 0.5, CrankMotion.turn(1));
        ok("after the turn it rests exactly on the step", CrankMotion.turn(9) == 1.0, CrankMotion.turn(9));
        ok("each turn powers the machine for 10 ticks (held, it never stops)", CrankMotion.POWER_TICKS == 10 && CrankMotion.POWER_TICKS > CrankMotion.TICKS, "");
        ok("cranked machines run at 75% of fuelled speed", Math.abs(CrankMotion.SPEED - 0.75) < 1e-9, CrankMotion.SPEED);
        System.out.println(passes + " passed, " + fails + " failed");
        if (fails > 0) System.exit(1);
    }
}
