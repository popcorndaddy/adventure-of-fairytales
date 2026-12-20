import com.aof.industry.anim.WheelMotion;
import com.aof.industry.anim.WheelMotion.Water;
import java.util.List;

public class WheelTest {
    static int passes, fails;
    static void ok(String n, boolean c, Object d) { if (c) passes++; else fails++; System.out.println((c ? "PASS " : "FAIL ") + n + (c ? "" : "  " + d)); }
    static int t(Water... w) { return WheelMotion.turn(List.of(w)); }
    public static void main(String[] a) {
        ok("no water: still", t() == 0, t());
        ok("still water all round: still", t(new Water(0, 1, 0, 0), new Water(0, -1, 0, 0), new Water(1, 0, 0, 0)) == 0, "");
        ok("a stream over the top running right turns it clockwise", t(new Water(0, 1, 1, 0)) == 1, "");
        ok("a stream under it running right turns it the other way", t(new Water(0, -1, 1, 0)) == -1, "");
        ok("a stream under it running left turns it clockwise", t(new Water(0, -1, -1, 0)) == 1, "");
        ok("water falling past the right side turns it clockwise", t(new Water(1, 0, 0, -1)) == 1, "");
        ok("water falling past the left side turns it the other way", t(new Water(-1, 0, 0, -1)) == -1, "");
        ok("water falling on the very top still turns it", t(new Water(0, 1, 0, -1)) == 1, "");
        ok("water falling past both sides and onto the top turns it", t(new Water(0, 1, 0, -1), new Water(1, 0, 0, -1), new Water(-1, 0, 0, -1)) == 1, "");
        ok("two equal streams against each other cancel out", t(new Water(0, 1, 1, 0), new Water(0, -1, 1, 0)) == 0, "");
        for (int dir : new int[]{1, -1}) {
            double v = 0, ang = 0, min = 99, max = 0, jerk = 0, pv = 0; int up = -1;
            for (int i = 0; i < 400; i++) {
                double n = WheelMotion.next(v, ang, dir); if (i > 0) jerk = Math.max(jerk, Math.abs(n - v)); v = n; ang += v;
                if (up < 0 && v * dir > WheelMotion.FULL * 0.9) up = i;
                if (i > 120) { min = Math.min(min, v * dir); max = Math.max(max, v * dir); }
            }
            ok("dir " + dir + ": reaches speed in 1 to 3 seconds", up >= 20 && up <= 60, up);
            ok("dir " + dir + ": steady turn is near one turn in 4 seconds", Math.abs((min + max) / 2 - WheelMotion.FULL) < 0.3, min + ".." + max);
            ok("dir " + dir + ": the paddles make it surge a little (3% to 20%)", (max - min) / WheelMotion.FULL > 0.03 && (max - min) / WheelMotion.FULL < 0.2, min + ".." + max);
            ok("dir " + dir + ": speed never jumps", jerk < 0.6, jerk);
            int stop = 0, turns = 0; boolean back = false;
            while (v != 0 && stop < 2000) { v = WheelMotion.next(v, ang, 0); ang += v; stop++; if (v * dir < -0.02) back = true; }
            ok("dir " + dir + ": water gone, it comes to rest in 2 to 10 seconds", stop >= 40 && stop <= 200, stop);
            ok("dir " + dir + ": it rocks back before settling", back, "");
            double off = Math.abs(ang / 45 - Math.round(ang / 45)) * 45;
            ok("dir " + dir + ": a paddle hangs straight down at rest", off < 1.5, off);
            ok("dir " + dir + ": and it stays still", WheelMotion.next(0, ang, 0) == 0, "");
        }
        System.out.println(passes + " passed, " + fails + " failed");
        if (fails > 0) System.exit(1);
    }
}
