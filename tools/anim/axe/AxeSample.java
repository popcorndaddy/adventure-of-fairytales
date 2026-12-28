import com.aof.mysticalbees.ember.AxeMotion;
import com.aof.mysticalbees.ember.AxeMotion.Pose;

/** Prints the Ember Greataxe poses as JSON lines for the preview renderer: "w t" for the wind-up, "s t" for the spin. */
public class AxeSample {
    public static void main(String[] a) {
        StringBuilder out = new StringBuilder("[");
        for (int i = 0; i + 1 < a.length; i += 2) {
            float t = Float.parseFloat(a[i + 1]);
            Pose p = a[i].equals("w") ? AxeMotion.windup(t) : AxeMotion.spin(t);
            if (i > 0) out.append(',');
            out.append(String.format(java.util.Locale.ROOT,
                "{\"phase\":\"%s\",\"t\":%.3f,\"bodyYaw\":%.5f,\"bodyY\":%.5f,\"lean\":%.5f,\"torso\":%.5f,\"head\":%.5f,"
                + "\"rArm\":[%.5f,%.5f,%.5f],\"lArm\":[%.5f,%.5f,%.5f],\"rLeg\":[%.5f,0,%.5f],\"lLeg\":[%.5f,0,%.5f],\"w\":%.5f}",
                a[i], t, p.bodyYaw, p.bodyY, p.bodyLean, p.torsoYaw, p.headYaw, p.rArmX, p.rArmY, p.rArmZ, p.lArmX, p.lArmY, p.lArmZ,
                p.rLegX, p.rLegZ, p.lLegX, p.lLegZ, p.weight));
        }
        System.out.println(out.append(']'));
    }
}
