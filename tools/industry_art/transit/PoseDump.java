import com.aof.industry.anim.TransitMotion;

/** For preview.py: reads "t fx fy fz tx ty tz" lines and prints the floating item's pose, so the preview moves as the game does. */
public class PoseDump {
    public static void main(String[] a) throws Exception {
        var in = new java.io.BufferedReader(new java.io.InputStreamReader(System.in));
        for (String l; (l = in.readLine()) != null; ) {
            String[] v = l.trim().split(" "); double t = Double.parseDouble(v[0]);
            double[] f = {Double.parseDouble(v[1]), Double.parseDouble(v[2]), Double.parseDouble(v[3])}, to = {Double.parseDouble(v[4]), Double.parseDouble(v[5]), Double.parseDouble(v[6])};
            var p = TransitMotion.at(t, f, to);
            System.out.println(p.x() + " " + p.y() + " " + p.z() + " " + p.yaw() + " " + p.pitch() + " " + p.roll() + " " + p.scale() + " " + p.glow() + " " + p.gone()
                    + " " + TransitMotion.duration(Math.sqrt((to[0] - f[0]) * (to[0] - f[0]) + (to[1] - f[1]) * (to[1] - f[1]) + (to[2] - f[2]) * (to[2] - f[2]))));
        }
    }
}
