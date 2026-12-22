import com.aof.industry.anim.ArmMotion;

/** For preview.py: the Transfer Arm's pose at each tick asked for (idle if negative), so the preview moves as the game does. */
public class PoseDump {
    public static void main(String[] a) throws Exception {
        var in = new java.io.BufferedReader(new java.io.InputStreamReader(System.in));
        for (String l; (l = in.readLine()) != null; ) {
            double t = Double.parseDouble(l.trim());
            ArmMotion.Pose p = t < 0 ? ArmMotion.idle((long) -t, 0) : ArmMotion.at(t);
            System.out.println(p.yaw() + " " + p.shoulder() + " " + p.elbow() + " " + p.jaws() + " " + p.sway() + " " + p.tilt());
        }
    }
}
