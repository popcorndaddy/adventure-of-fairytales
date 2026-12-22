import com.aof.industry.conveyor.BeltMesh;
import com.aof.industry.conveyor.BeltPath;
import static com.aof.industry.conveyor.BeltPath.*;

/** The conveyor's curves and mesh. With an argument, prints the meshes the preview asks for instead: "shape:phase ..." as lines of numbers. */
public class ConveyorTest {
    static int ok, bad;
    static void ok(String what, boolean b, Object got) { if (b) ok++; else { bad++; System.out.println("FAILED " + what + ": " + got); } }
    static boolean same(double[] a, double[] b, double e) { return Math.abs(a[0] - b[0]) < e && Math.abs(a[1] - b[1]) < e && Math.abs(a[2] - b[2]) < e; }
    static double[] move(double[] p, double y, double z) { return new double[]{p[0], p[1] + y, p[2] + z}; }
    /** The second piece stands {@code y} up and {@code z} on from the first. */
    static void joint(String what, int a, int b, double y, double z) {
        Spot p = of(a, firstIn(a), firstOut(a)).at(length(a)), q = of(b, firstIn(b), firstOut(b)).at(0);
        ok(what + " meets", same(p.p(), move(q.p(), y, z), 1e-6), java.util.Arrays.toString(p.p()) + java.util.Arrays.toString(q.p()));
        ok(what + " has no kink", same(p.t(), q.t(), 1e-6), java.util.Arrays.toString(p.t()) + java.util.Arrays.toString(q.t())); ok(what + " faces the same way", same(p.n(), q.n(), 1e-6) && same(p.w(), q.w(), 1e-6), java.util.Arrays.toString(p.n()) + java.util.Arrays.toString(q.n()));
    }
    public static void main(String[] args) {
        int flat = flatShape(1, 1);
        if (args.length > 0) { var sb = new StringBuilder(); for (String s : args) { String[] k = s.split(":"); int sh = Integer.parseInt(k[0]); sb.append("shape ").append(s).append('\n');
            for (int pass = 0; pass < 2; pass++) for (var q : sh < 0 ? (pass == 0 ? BeltMesh.feet() : java.util.List.<BeltMesh.Quad>of()) : pass == 0 ? BeltMesh.still(sh) : BeltMesh.slats(sh, Double.parseDouble(k[1]))) { /* shape -1: the feet */ sb.append(q.belt() ? 1 : 0); for (double v : q.n()) sb.append(' ').append((float) v); for (int i = 0; i < 4; i++) { for (double v : q.p()[i]) sb.append(' ').append((float) v); for (double v : q.uv()[i]) sb.append(' ').append((float) v); } sb.append('\n'); } }
            System.out.print(sb); return; }
        joint("flat to flat", flat, flat, 0, 16); joint("flat to slope", flat, SLOPE_UP + 1, 0, 16); joint("slope to slope", SLOPE_UP + 1, SLOPE_UP + 2, 16, 16); joint("slope to flat", SLOPE_UP + 3, flat, 16, 16);
        joint("flat to slope down", flat, SLOPE_DOWN + 1, -16, 16); joint("down to down", SLOPE_DOWN + 1, SLOPE_DOWN + 2, -16, 16); joint("slope down to flat", SLOPE_DOWN + 3, flat, 0, 16);
        joint("flat to foot", flat, FOOT, 0, 16); joint("foot to rise", FOOT, RISE, 16, 0); joint("rise to rise", RISE, RISE, 16, 0); joint("foot to head", FOOT, HEAD, 16, 0); joint("rise to head", RISE, HEAD, 16, 0); joint("head to flat", HEAD, flat, 0, 16);
        joint("flat to drop", flat, DROP, 0, 16); joint("drop to fall", DROP, FALL, -16, 0); joint("drop to land", DROP, LAND, -16, 0); joint("land to flat", LAND, flat, 0, 16);
        for (int f = 0; f < 3; f++) for (int t = 1; t <= 3; t++) if (f != t) { BeltPath p = of(0, f, t); double worst = 0;
            for (double u = 0; u < 16; u += 0.25) worst = Math.max(worst, 1 - dot(p.at(u).t(), p.at(u + 0.25).t())); ok("turn " + f + t + " is smooth", worst < 0.02, worst); ok("turn " + f + t + " stays level", Math.abs(p.at(8).p()[1] - TOP) < 1e-9 && p.at(8).n()[1] > 0.999, p.at(8).p()[1]); }
        ok("slats keep step across joints", java.util.stream.IntStream.range(0, SHAPES).allMatch(s -> length(s) % 8 == 0), "");
        for (int s = 0; s < SHAPES; s++) { if (flat(s) && (in(s) << 3 & s & 0x30) != 0) continue;                  // a side is never both a way in and a way out
            for (var q : BeltMesh.still(s)) { double l = Math.sqrt(dot(q.n(), q.n())); boolean in = true; for (double[] uv : q.uv()) in &= uv[0] >= -1e-9 && uv[0] <= 16 + 1e-9 && uv[1] >= 0 && uv[1] <= 16; if (l < 0.7 || !in) { ok("mesh " + s, false, l + " " + java.util.Arrays.deepToString(q.uv())); break; } } ok++; }
        double[] c = {8, 6, 3}; ok("nearest", Math.abs(of(flat, BACK, AHEAD).nearest(c[0], c[1], c[2]) - 3) < 0.6, of(flat, BACK, AHEAD).nearest(8, 6, 3));
        System.out.println(ok + " passed, " + bad + " failed"); if (bad > 0) System.exit(1);
    }
    static double dot(double[] a, double[] b) { return a[0] * b[0] + a[1] * b[1] + a[2] * b[2]; }
}
