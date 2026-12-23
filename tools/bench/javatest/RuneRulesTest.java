import com.aof.industry.rune.RuneRules;

/** Chapter 11: the ritual moves without pops and comes to rest where it began; sigil slots, the experience curve and Kindling's cost. */
public class RuneRulesTest {
    static int pass, fail;
    static void check(String what, boolean ok) { if (ok) pass++; else { fail++; System.out.println("FAIL " + what); } }
    static boolean near(double a, double b) { return Math.abs(a - b) < 1e-6; }
    public static void main(String[] a) {
        double step = 0.05, worstLift = 0, worstTurn = 0, worstIng = 0, worstScale = 0, worstGlyph = 0, worstResult = 0;
        double[] prev = null; double pl = 0, pt = 0, pr = 0, pg = 0;
        for (double t = 0; t <= RuneRules.END + 30; t += step) {
            double l = RuneRules.ringLift(t), r = RuneRules.ringTurn(t), g = RuneRules.glyph(3, t), res = RuneRules.resultScale(t);
            double[] q = RuneRules.ingredient(t, 2, -0.6, 2);
            if (t > 0) {
                worstLift = Math.max(worstLift, Math.abs(l - pl)); worstTurn = Math.max(worstTurn, Math.abs(r - pt));
                worstGlyph = Math.max(worstGlyph, Math.abs(g - pg)); worstResult = Math.max(worstResult, Math.abs(res - pr));
                worstIng = Math.max(worstIng, Math.abs(q[0] - prev[0]) + Math.abs(q[1] - prev[1]) + Math.abs(q[2] - prev[2]));
                worstScale = Math.max(worstScale, Math.abs(q[3] - prev[3]));
            }
            pl = l; pt = r; pg = g; pr = res; prev = q;
        }
        check("ring lift has no pops (" + worstLift + " px a twentieth of a tick)", worstLift < 0.15);
        check("ring turn has no pops (" + worstTurn + ")", worstTurn < 0.5);
        check("glyphs fade, never blink (" + worstGlyph + ")", worstGlyph < 0.05);
        check("result grows in smoothly (" + worstResult + ")", worstResult < 0.1);
        check("ingredients glide (" + worstIng + " blocks)", worstIng < 0.1);
        check("ingredients shrink away, no pop (" + worstScale + ")", worstScale < 0.05);
        check("ring rests at 0 before and after", near(RuneRules.ringLift(0), 0) && near(RuneRules.ringLift(RuneRules.END), 0));
        check("ring dips first (anticipation)", RuneRules.ringLift(4) < 0);
        check("ring overshoots its hover a little", RuneRules.ringLift(14) > 5);
        check("ring lands a hair below rest", RuneRules.ringLift(RuneRules.THUD) < 0);
        check("ring turns a quarter turn", near(RuneRules.ringTurn(RuneRules.END), 90) && near(RuneRules.ringTurn(0), 0));
        check("ingredients are in by the meeting", RuneRules.ingredient(RuneRules.MEET, 2, -.6, 2)[3] == 0);
        check("the glyph is drawn before the flash", RuneRules.glyphDrawn(RuneRules.FLASH) > 0.99);
        check("flash fades out", RuneRules.flashAlpha(RuneRules.FLASH + 6) <= 0);
        check("result shown full size once settled", Math.abs(RuneRules.resultScale(RuneRules.END) - 1) < 1e-6);
        check("slots: base smelter 1, Moonsilver 4, others 2", RuneRules.slots(true, 0) == 1 && RuneRules.slots(true, 3) == 4 && RuneRules.slots(false, 0) == 2);
        check("experience curve matches vanilla (16: 352, 17: 394, 30: 1395)", RuneRules.pointsToLevel(16) == 352 && RuneRules.pointsToLevel(17) == 394 && RuneRules.pointsToLevel(30) == 1395);
        check("Kindling: 100 ticks at 2 cost 200", RuneRules.kindleCost(100, 2) == 200);
        System.out.println(pass + "/" + (pass + fail) + " passed");
        if (fail > 0) System.exit(1);
    }
}
