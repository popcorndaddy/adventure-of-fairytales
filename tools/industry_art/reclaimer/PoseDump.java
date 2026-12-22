import com.aof.industry.reclaim.ReclaimMotion;

/** For anim.py: the constants on the first line, then the hammer's pose at each tick asked for, so the preview moves as the game does. */
public class PoseDump {
    public static void main(String[] a) throws Exception {
        System.out.println(ReclaimMotion.TOP + " " + ReclaimMotion.IX + " " + ReclaimMotion.IZ + " " + ReclaimMotion.PX + " " + ReclaimMotion.ARM + " "
                + ReclaimMotion.HEAD + " " + ReclaimMotion.W + " " + ReclaimMotion.TAP1 + " " + ReclaimMotion.TAP2 + " " + ReclaimMotion.BREAK + " " + ReclaimMotion.END);
        var in = new java.io.BufferedReader(new java.io.InputStreamReader(System.in));
        for (String l; (l = in.readLine()) != null; ) {
            double t = Double.parseDouble(l.trim());
            ReclaimMotion.Pose p = ReclaimMotion.hammer(t);
            System.out.println(p.x() + " " + p.y() + " " + p.z() + " " + p.swing() + " " + p.roll() + " " + ReclaimMotion.jump(t) + " " + ReclaimMotion.shake(t));
        }
    }
}
