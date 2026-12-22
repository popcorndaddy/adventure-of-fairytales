import com.aof.industry.vat.VatMotion;

/** Prints the paddle's poses for views.py, so the preview moves exactly as the game will: a0 t ts per line in, a pose per line out. */
public class PoseDump {
    public static void main(String[] a) throws Exception {
        var in = new java.io.BufferedReader(new java.io.InputStreamReader(System.in));
        for (String l; (l = in.readLine()) != null; ) {
            String[] p = l.trim().split(" ");
            VatMotion.Pose q = VatMotion.pose(Double.parseDouble(p[0]), Double.parseDouble(p[1]), Double.parseDouble(p[2]));
            System.out.println(q.bx() + " " + q.by() + " " + q.bz() + " " + q.tx() + " " + q.ty() + " " + q.tz());
        }
    }
}
