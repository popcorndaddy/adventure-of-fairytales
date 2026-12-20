import com.aof.industry.anim.*;

/** The Artificer's Anvil: its rules (points, the beat, hammer tiers) and its motion (strike.py's beat sheet). */
public class AnvilTest {
    static int fails, passes;
    static void ok(String name, boolean cond, Object detail) {
        if (cond) passes++; else fails++;
        System.out.println((cond ? "PASS " : "FAIL ") + name + (cond ? "" : "  " + detail));
    }
    static boolean near(double a, double b, double e) { return Math.abs(a - b) <= e; }

    public static void main(String[] a) {
        // ---- the rules ----
        ok("six points make a plate", AnvilWork.POINTS == 6, AnvilWork.POINTS);
        ok("the beat: the 4 glowing ticks of every 16, plus one tick of grace before", AnvilWork.onBeat(0) && AnvilWork.onBeat(3)
                && !AnvilWork.onBeat(4) && !AnvilWork.onBeat(8) && AnvilWork.onBeat(15) && AnvilWork.onBeat(16) && !AnvilWork.onBeat(14), "");
        ok("iron hammer: 1 point, 2 on the beat", AnvilWork.points(AnvilWork.Hammer.IRON, false) == 1 && AnvilWork.points(AnvilWork.Hammer.IRON, true) == 2, "");
        ok("emberbrass: the same points, faster", AnvilWork.points(AnvilWork.Hammer.EMBERBRASS, true) == 2
                && AnvilWork.Hammer.EMBERBRASS.cooldown < AnvilWork.Hammer.IRON.cooldown, AnvilWork.Hammer.EMBERBRASS.cooldown);
        ok("moonsilver: twice the points (4 on the beat)", AnvilWork.points(AnvilWork.Hammer.MOONSILVER, false) == 2 && AnvilWork.points(AnvilWork.Hammer.MOONSILVER, true) == 4, "");
        ok("cooldowns 8 / 5 / 5 ticks and uses 256 / 640 / 1500", AnvilWork.Hammer.IRON.cooldown == 8 && AnvilWork.Hammer.EMBERBRASS.cooldown == 5
                && AnvilWork.Hammer.MOONSILVER.cooldown == 5 && AnvilWork.Hammer.IRON.uses == 256 && AnvilWork.Hammer.EMBERBRASS.uses == 640
                && AnvilWork.Hammer.MOONSILVER.uses == 1500, "");
        ok("steps follow points: 0 -> ingot, 6 -> done", AnvilWork.step(0) == 0 && AnvilWork.step(5) == 4 && AnvilWork.step(9) == 4, AnvilWork.step(5));
        boolean rising = true; for (int p = 0; p < 6; p++) rising &= AnvilWork.step(p + 1) >= AnvilWork.step(p);
        ok("the shape only ever flattens", rising, "");
        ok("each early strike changes the shape", AnvilWork.step(1) > AnvilWork.step(0) && AnvilWork.step(2) > AnvilWork.step(1), AnvilWork.step(2));
        ok("an iron hammer off the beat takes 6 strikes; all on the beat, 3", strikes(AnvilWork.Hammer.IRON, false) == 6 && strikes(AnvilWork.Hammer.IRON, true) == 3, "");
        ok("moonsilver on the beat: 2 strikes", strikes(AnvilWork.Hammer.MOONSILVER, true) == 2, strikes(AnvilWork.Hammer.MOONSILVER, true));

        // ---- the ingot's shapes ----
        boolean wider = true, flatter = true;
        for (int i = 0; i + 1 < IngotShape.STEPS.length; i++) {
            wider &= IngotShape.STEPS[i + 1][0] > IngotShape.STEPS[i][0] && IngotShape.STEPS[i + 1][2] > IngotShape.STEPS[i][2];
            flatter &= IngotShape.STEPS[i + 1][4] < IngotShape.STEPS[i][4];
        }
        ok("each step is wider and flatter", wider && flatter, "");
        ok("step 0 is an ingot (top clearly narrower), the last a plate (top almost the base)",
                IngotShape.STEPS[0][2] / IngotShape.STEPS[0][0] < 0.8 && IngotShape.STEPS[4][2] / IngotShape.STEPS[4][0] > 0.9, "");
        ok("the plate still fits on the anvil face (10 x 16)", IngotShape.STEPS[4][0] <= 10 && IngotShape.STEPS[4][1] <= 16, "");

        // ---- the strike (strike.py) ----
        ok("squash: rest, impact 0.72, overshoot above 1, back to rest", near(AnvilMotion.squash(-1), 1, 0) && near(AnvilMotion.squash(0.5), 0.72, 1e-9)
                && AnvilMotion.squash(3) > 1.05 && near(AnvilMotion.squash(8), 1, 1e-9), AnvilMotion.squash(3));
        double jump = 0;
        for (double t = 1; t < 10; t += 0.05) jump = Math.max(jump, Math.abs(AnvilMotion.squash(t + 0.05) - AnvilMotion.squash(t)));
        ok("squash: smooth after the impact (no pops between samples)", jump < 0.03, jump);
        ok("drop: 0.3 px at impact, back by 3 ticks", near(AnvilMotion.drop(0), 0.3, 1e-9) && near(AnvilMotion.drop(3), 0, 1e-9), AnvilMotion.drop(0));
        ok("flash: full at impact, gone by 3 ticks (beat) / 2 (off)", AnvilMotion.flash(0, true) == 1 && near(AnvilMotion.flash(3, true), 0, 1e-9)
                && near(AnvilMotion.flash(2, false), 0, 1e-9) && AnvilMotion.flash(0, false) < 1, "");
        ok("work: the shape eases into the next step over 4 ticks", near(AnvilMotion.work(0), 0, 0) && near(AnvilMotion.work(4), 1, 1e-9)
                && AnvilMotion.work(1) > 0.4, AnvilMotion.work(1));
        ok("the beat glow: bright at the beat, gone by tick 4", near(AnvilMotion.glow(0), 1, 1e-9) && near(AnvilMotion.glow(4), 0, 1e-9)
                && near(AnvilMotion.glow(16), 1, 1e-9), "");
        ok("heat: hot ingot, cooler each step", near(AnvilMotion.heat(0), 1, 1e-9) && AnvilMotion.heat(4) < 0.3 && AnvilMotion.heat(4) > 0, AnvilMotion.heat(4));
        double[] mid = IngotShape.between(0, 1, 0.5);
        ok("between two steps the shape is in between", mid[0] > IngotShape.STEPS[0][0] && mid[0] < IngotShape.STEPS[1][0], mid[0]);
        System.out.println(passes + " passed, " + fails + " failed");
    }
    static int strikes(AnvilWork.Hammer h, boolean beat) { int p = 0, n = 0; while (p < AnvilWork.POINTS) { p += AnvilWork.points(h, beat); n++; } return n; }
}
