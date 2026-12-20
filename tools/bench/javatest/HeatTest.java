import com.aof.industry.heat.*;
import java.util.*;

/** The Ember Boiler's heat network (redesign v2 §3): which machines one boiler heats, and what it costs. */
public class HeatTest {
    static int fails, passes;
    static void ok(String name, boolean cond, Object detail) {
        if (cond) passes++; else fails++;
        System.out.println((cond ? "PASS " : "FAIL ") + name + (cond ? "" : "  " + detail));
    }
    // a tiny world on a line of x: 'B' boiler, 'P' pipe, 'M' machine, '.' nothing
    static HeatNet.World line(String s) {
        return new HeatNet.World() {
            char at(long p) { int x = (int) p; return x < 0 || x >= s.length() ? '.' : s.charAt(x); }
            public boolean pipe(long p) { return at(p) == 'P'; }
            public boolean machine(long p) { return at(p) == 'M'; }
            public long[] around(long p) { return new long[]{p - 1, p + 1}; }
        };
    }
    public static void main(String[] a) {
        ok("touching machines are heated", HeatNet.find(1, line("MBM"), 16, 6).machines().size() == 2, "");
        ok("machines along pipes are heated", HeatNet.find(0, line("BPPPM"), 16, 6).machines().contains(4L), HeatNet.find(0, line("BPPPM"), 16, 6));
        ok("a gap stops the heat", HeatNet.find(0, line("BPP.PM"), 16, 6).machines().isEmpty(), "");
        String longLine = "B" + "P".repeat(20) + "M";
        ok("no more than 16 pipes from a boiler", HeatNet.find(0, line(longLine), 16, 6).machines().isEmpty()
                && HeatNet.find(0, line("B" + "P".repeat(16) + "M"), 16, 6).machines().size() == 1, "");
        HeatNet.World star = new HeatNet.World() {          // a boiler at 0 with eight machines 1..8 round it
            public boolean pipe(long p) { return false; }
            public boolean machine(long p) { return p >= 1 && p <= 8; }
            public long[] around(long p) { return p == 0 ? new long[]{1, 2, 3, 4, 5, 6, 7, 8} : new long[0]; }
        };
        ok("at most 6 machines", HeatNet.find(0, star, 16, 6).machines().equals(List.of(1L, 2L, 3L, 4L, 5L, 6L)), HeatNet.find(0, star, 16, 6).machines());
        ok("nearest first: a touching machine before one down a pipe",
                HeatNet.find(3, line("MPPBM"), 16, 1).machines().equals(List.of(4L)), HeatNet.find(3, line("MPPBM"), 16, 1).machines());
        // machines don't pass heat on: heat goes through pipes only
        ok("heat doesn't travel through a machine", !HeatNet.find(0, line("BMPM"), 16, 6).machines().contains(3L), "");
        ok("the pipes it found are listed (for their glow)", HeatNet.find(0, line("BPPM"), 16, 6).pipes().size() == 2, "");
        ok("shared heat burns 20% less fuel than each machine on its own",
                Math.abs(HeatNet.cost(List.of(1.0, 1.0, 1.5)) - 3.5 * 0.8) < 1e-9, HeatNet.cost(List.of(1.0, 1.0, 1.5)));
        ok("nothing to heat costs nothing", HeatNet.cost(List.of()) == 0, "");
        System.out.println(passes + " passed, " + fails + " failed");
        if (fails > 0) System.exit(1);
    }
}
