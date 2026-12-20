import com.aof.industry.anim.CrucibleMotion;

public class CrucibleTest {
    static int passes, fails;
    static void ok(String n, boolean c, Object d) { if (c) passes++; else fails++; System.out.println((c ? "PASS " : "FAIL ") + n + (c ? "" : "  " + d)); }
    public static void main(String[] a) {
        double jump = 0, max = 0, min = 0;
        for (double t = 0; t < 120; t += 0.1) { double x = CrucibleMotion.angle(t), y = CrucibleMotion.angle(t + 0.1); jump = Math.max(jump, Math.abs(y - x)); max = Math.max(max, x); min = Math.min(min, x); }
        ok("the pot never jumps", jump < 0.6, jump);
        ok("it leans back first", CrucibleMotion.angle(4) < -2, CrucibleMotion.angle(4));
        ok("it tips about 42 degrees", max > 41 && max < 44, max);
        ok("it swings past level on the way home, but not far", min > -5 && CrucibleMotion.angle(62) < -2, CrucibleMotion.angle(62));
        ok("it has settled when the ingots are done", Math.abs(CrucibleMotion.angle(CrucibleMotion.DONE)) < 0.05, CrucibleMotion.angle(90));
        ok("nothing runs before the pot is well over", CrucibleMotion.angle(CrucibleMotion.FLOW) > 25 && CrucibleMotion.run(17.9) == 0, CrucibleMotion.angle(18));
        ok("the metal reaches the end of the spout before it falls", CrucibleMotion.run(CrucibleMotion.FALL) == 1 && CrucibleMotion.fallen(20.9) == 0, "");
        ok("the stream reaches the mould before the mould fills", CrucibleMotion.fallen(24) > 3.8 && CrucibleMotion.mould(24) == 0, CrucibleMotion.fallen(24));
        ok("the pot is empty when the stream ends", CrucibleMotion.left(CrucibleMotion.STOP) == 0 && CrucibleMotion.mould(CrucibleMotion.STOP) == 1, "");
        ok("the pot only swings back once it's empty", CrucibleMotion.angle(47.9) > 40, "");
        ok("the metal is cold when it's done", CrucibleMotion.cooled(CrucibleMotion.DONE) == 1 && CrucibleMotion.cooled(52) == 0, "");
        System.out.println(passes + " passed, " + fails + " failed"); if (fails > 0) System.exit(1);
    }
}
