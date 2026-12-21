import com.aof.industry.anim.AssemblerMotion;
import com.aof.industry.anim.AssemblerMotion.Mode;
import com.aof.industry.anim.AssemblerMotion.Pose;

/** The Assembler's motion: no jumps a player would see, the item never in two places, beats where the sheet says. */
public class AssemblerMotionTest {
    static int pass, fail;
    static void check(String what, boolean ok) { if (ok) pass++; else { fail++; System.out.println("FAIL " + what); } }
    static Pose p(Mode m, double t) { return AssemblerMotion.at(m, t); }
    public static void main(String[] a) {
        // the Python sheet's numbers at sampled ticks (motion.py)
        check("first: flash peaks at 33", Math.abs(p(Mode.FIRST, 33).flash() - Math.sin(Math.PI * 0.5)) < 1e-9);
        check("first: crystal swells most at 32", Math.abs(p(Mode.FIRST, 32).flare() - 1.35) < 1e-9);
        check("first: item gone at 46, back in the dome from 50", p(Mode.FIRST, 46).here() == 0 && p(Mode.FIRST, 49.9).there() == 0 && p(Mode.FIRST, 51).there() > 0);
        check("first: overshoots then settles", p(Mode.FIRST, 55).there() > 1.0 && Math.abs(p(Mode.FIRST, 60).there() - 1) < 1e-9);
        for (Mode m : new Mode[]{Mode.FIRST, Mode.REPEAT}) {
            int len = m == Mode.FIRST ? 80 : 20; boolean both = false;
            for (double t = 0; t <= len; t += 0.25) if (p(m, t).here() > 0.01 && p(m, t).there() > 0.01) both = true;
            check(m + ": the item is never in two places", !both);
            check(m + ": the flash is where the block entity combines the items", p(m, AssemblerMotion.flash(m) + 1.5).flash() > 0.7);
            check(m + ": ingredients gone before the item appears", p(m, AssemblerMotion.flash(m) + 0.01).pull() == 0);
            check(m + ": ends with the dome item at full size", Math.abs(p(m, len).there() - 1) < 1e-9);
        }
        // smoothness: no value jumps more than a small step between quarter ticks, except the intended pops
        String[] names = {"glow", "flare", "swirlHere", "swirlThere", "stack"};
        for (Mode m : Mode.values()) {
            int len = m == Mode.FIRST ? 80 : m == Mode.SEND ? 30 : 20; double worst = 0; String where = "";
            for (double t = 0; t < len; t += 0.25) {
                Pose x = p(m, t), y = p(m, t + 0.25);
                double[] dx = {x.glow(), x.flare(), x.swirlHere(), x.swirlThere(), x.stack()}, dy = {y.glow(), y.flare(), y.swirlHere(), y.swirlThere(), y.stack()};
                for (int i = 0; i < dx.length; i++) if (Math.abs(dx[i] - dy[i]) > worst) { worst = Math.abs(dx[i] - dy[i]); where = names[i] + " at " + t; }
            }
            check(m + ": smooth (worst step " + String.format("%.3f", worst) + " " + where + ")", worst < 0.2);
        }
        check("repeat: the rings never slow between items", p(Mode.REPEAT, 0).rings() == p(Mode.REPEAT, 19.9).rings());
        check("send: the rings end near idle", Math.abs(p(Mode.SEND, 30).rings() - 1) < 0.01);
        check("send: the stack is gone before the swirl fades", p(Mode.SEND, 22).stack() == 0 && p(Mode.SEND, 22).swirlThere() > 0.5);
        System.out.println(pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }
}
