import com.aof.mysticalbees.altar.HiveAltarForming;
import com.aof.mysticalbees.altar.HiveAltarForming.*;
import java.util.Locale;

/** Prints the Hive Altar's upgrade tick by tick as JSON lines, for tools/quality/rework_b4/upgrade_preview.py. */
public class FormingDump {
    static String n(double v) { return String.format(Locale.ROOT, "%.4f", v); }
    public static void main(String[] a) {
        double step = a.length > 0 ? Double.parseDouble(a[0]) : 1;
        for (double t = 0; t <= HiveAltarForming.LENGTH + 1e-9; t += step) {
            Frame f = HiveAltarForming.frame(t);
            StringBuilder b = new StringBuilder("{\"t\":" + n(t));
            b.append(",\"core\":[").append(n(f.core().y())).append(',').append(n(f.core().yaw())).append(',').append(n(f.core().scale())).append(',').append(n(f.core().glow())).append(']');
            b.append(",\"items\":["); for (int i = 0; i < f.items().size(); i++) b.append(i > 0 ? "," : "").append('[').append(n(f.items().get(i).lift())).append(',').append(n(f.items().get(i).scale())).append(']');
            b.append("],\"motes\":["); for (int i = 0; i < f.motes().size(); i++) { var m = f.motes().get(i); b.append(i > 0 ? "," : "").append('[').append(n(m.x())).append(',').append(n(m.y())).append(',').append(n(m.z())).append(',').append(n(m.size())).append(']'); }
            b.append("],\"bees\":["); for (int i = 0; i < f.bees().size(); i++) { var m = f.bees().get(i); b.append(i > 0 ? "," : "").append('[').append(n(m.x())).append(',').append(n(m.y())).append(',').append(n(m.z())).append(',').append(n(m.yaw())).append(',').append(n(m.scale())).append(']'); }
            b.append("],\"hexes\":["); for (int i = 0; i < f.hexes().size(); i++) { var m = f.hexes().get(i); b.append(i > 0 ? "," : "").append('[').append(n(m.x())).append(',').append(n(m.z())).append(',').append(n(m.size())).append(',').append(n(m.alpha())).append(']'); }
            b.append("],\"peds\":["); for (int i = 0; i < 8; i++) { var s = f.pedestals().get(i); b.append(i > 0 ? "," : "").append('[').append(s.hive()).append(',').append(n(s.height())).append(']'); }
            b.append("],\"altar\":[").append(f.altar().hive()).append(',').append(n(f.altar().height())).append("],\"pulse\":[").append(n(f.pulseRadius())).append(',').append(n(f.pulseAlpha())).append("]}");
            System.out.println(b);
        }
    }
}
