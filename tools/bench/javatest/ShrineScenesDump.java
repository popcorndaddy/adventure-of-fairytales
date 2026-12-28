import com.aof.mysticalbees.shrine.ShrineScenes;
import com.aof.mysticalbees.shrine.ShrineScenes.*;

import com.aof.mysticalbees.shrine.ShrineRules;
import java.util.Locale;
import java.util.Random;

/** Prints a ritual's shapes, screen effects and particles every tick as JSON lines, for scene_preview.py. */
public class ShrineScenesDump {
    interface R { static double crystalLift(double t) { return ShrineRules.crystalLift(t); } static double glow(double t) { return ShrineRules.glow(t); }
        static double tint(double t) { return ShrineRules.tint(t); } static double drift(double t) { return ShrineRules.drift(t); }
        static double driftHeight(double t) { return ShrineRules.driftHeight(t); } }
    static String n(double v) { return String.format(Locale.ROOT, "%.4f", v); }

    public static void main(String[] a) {
        String key = a[0];
        Random r = new Random(7);
        for (int t = 0; t <= com.aof.mysticalbees.shrine.ShrineRules.LENGTH; t++) {
            StringBuilder b = new StringBuilder("{\"t\":" + t + ",\"shake\":" + n(ShrineScenes.shake(key, t)) + ",\"flash\":" + n(ShrineScenes.flash(key, t))
                    + ",\"dark\":" + n(ShrineScenes.dark(key, t)) + ",\"lift\":" + n(R.crystalLift(t)) + ",\"glow\":" + n(R.glow(t))
                    + ",\"tint\":" + n(R.tint(t)) + ",\"drift\":" + n(R.drift(t)) + ",\"driftH\":" + n(R.driftHeight(t)) + ",\"prims\":[");
            boolean first = true;
            for (Prim p : ShrineScenes.scene(key, t)) {
                if (!first) b.append(','); first = false;
                if (p instanceof Cube c) b.append("[\"cube\",\"").append(c.front()).append("\",\"").append(c.side()).append("\",\"").append(c.top()).append("\",")
                        .append(String.join(",", n(c.x()), n(c.y()), n(c.z()), n(c.sx()), n(c.sy()), n(c.sz()), n(c.yaw()), n(c.alpha())))
                        .append(',').append(c.glow()).append(',').append(c.tint()).append(']');
                else if (p instanceof Plane q) b.append("[\"plane\",\"").append(q.tex()).append("\",")
                        .append(String.join(",", n(q.x()), n(q.y()), n(q.z()), n(q.w()), n(q.h()), n(q.yaw()), n(q.alpha())))
                        .append(',').append(q.glow()).append(',').append(q.tint()).append(']');
                else if (p instanceof Shape q) {
                    b.append("[\"shape\",\"").append(q.side()).append("\",\"").append(q.top()).append("\",[");
                    double[][] v = {q.c(), q.ax(), q.ay(), q.az()};
                    for (int k = 0; k < 12; k++) b.append(k > 0 ? "," : "").append(n(v[k / 3][k % 3]));
                    b.append("],").append(n(q.alpha())).append(',').append(q.glow()).append(',').append(q.tint()).append(']');
                }
                else if (p instanceof Quad q) {
                    b.append("[\"quad\",\"").append(q.tex()).append("\",[");
                    for (int k = 0; k < 12; k++) b.append(k > 0 ? "," : "").append(n(q.pts()[k]));
                    b.append("],").append(n(q.alpha())).append(',').append(q.glow()).append(',').append(q.tint()).append(']');
                }
                else if (p instanceof Bolt o) {
                    b.append("[\"bolt\",[");
                    for (int k = 0; k < o.pts().length; k++) b.append(k > 0 ? "," : "").append(n(o.pts()[k]));
                    b.append("],").append(n(o.width())).append(',').append(o.colour()).append(',').append(n(o.alpha())).append(']');
                }
            }
            b.append("],\"emits\":[");
            first = true;
            for (Emit e : ShrineScenes.emits(key, t, r)) {
                if (!first) b.append(','); first = false;
                b.append("[\"").append(e.kind()).append("\",").append(String.join(",", n(e.x()), n(e.y()), n(e.z()), n(e.vx()), n(e.vy()), n(e.vz()))).append(']');
            }
            System.out.println(b.append("]}"));
        }
    }
}
