import com.aof.buddies.rift.RiftMotion;

/** The rift's motion sampled every half tick: it opens and closes smoothly (no pops), overshoots a little, settles,
 *  never goes inside out, and ends at nothing. Writes the samples for the preview when given a file. */
public class RiftMotionTest {
    static int fails;
    static void is(boolean ok, String w) { if (!ok) { fails++; System.out.println("FAIL " + w); } }
    public static void main(String[] a) throws Exception {
        float maxW = 0, prevW = RiftMotion.width(0, -1), prevH = RiftMotion.height(0, -1), jumpW = 0, jumpH = 0;
        for (float t = .5f; t <= 80; t += .5f) {
            float w = RiftMotion.width(t, -1), h = RiftMotion.height(t, -1);
            maxW = Math.max(maxW, w); jumpW = Math.max(jumpW, Math.abs(w - prevW)); jumpH = Math.max(jumpH, Math.abs(h - prevH));
            prevW = w; prevH = h;
            is(w > 0 && h > 0, "never inside out at " + t);
        }
        is(maxW > RiftMotion.WIDTH * 1.03f && maxW < RiftMotion.WIDTH * 1.2f, "it overshoots a little as it tears: " + maxW);
        is(jumpW < .2f && jumpH < .2f, "no pops between half-tick samples: width " + jumpW + ", height " + jumpH);
        float cont = 0;
        for (float t = 0; t < 80; t += .01f) cont = Math.max(cont, Math.abs(RiftMotion.width(t + .01f, -1) - RiftMotion.width(t, -1)) + Math.abs(RiftMotion.height(t + .01f, -1) - RiftMotion.height(t, -1)));
        is(cont < .02f, "continuous everywhere (no jumps at the beat boundaries): " + cont);
        is(Math.abs(RiftMotion.width(60, -1) - RiftMotion.WIDTH) < .05f, "settled at its width when held");
        float c0 = RiftMotion.width(60, 0), c2 = RiftMotion.width(60, 2), c8 = RiftMotion.width(60, 8);
        is(c2 > c0 && c8 < c0 * .1f, "closing bulges first, then shuts: " + c0 + " " + c2 + " " + c8);
        prevW = RiftMotion.width(60, 0); jumpW = 0;
        for (float c = .5f; c <= RiftMotion.CLOSE; c += .5f) { float w = RiftMotion.width(60, c); jumpW = Math.max(jumpW, Math.abs(w - prevW)); prevW = w; }
        is(jumpW < .3f, "closing without a pop: " + jumpW);
        is(RiftMotion.height(60, RiftMotion.CLOSE) < .01f, "and it ends at nothing");
        float[] o = RiftMotion.outline(40, -1, 24);
        boolean right = true, left = true;
        for (int r = 1; r < 23; r++) { if (o[r * 2] <= 0) right = false; if (o[(24 + r) * 2] >= 0) left = false; }
        is(right && left, "the right edge stays right and the left stays left");
        if (a.length > 0) try (var out = new java.io.PrintWriter(a[0])) {
            for (float t = 0; t <= 40; t += 1) out.println("open " + t + " " + RiftMotion.glow(t, -1) + " " + join(RiftMotion.outline(t, -1, 24)));
            for (float c = 0; c <= RiftMotion.CLOSE; c += 1) out.println("close " + c + " " + RiftMotion.glow(60, c) + " " + join(RiftMotion.outline(60 + c, c, 24)));
        }
        System.out.println(fails == 0 ? "RiftMotionTest: all passed" : "RiftMotionTest: " + fails + " failed");
        if (fails > 0) System.exit(1);
    }
    static String join(float[] f) { StringBuilder b = new StringBuilder(); for (float v : f) b.append(v).append(','); return b.toString(); }
}
