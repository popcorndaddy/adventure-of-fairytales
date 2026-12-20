import com.aof.industry.pipe.Link;
import com.aof.industry.pipe.Routes;
import java.util.*;

public class PipeTest {
    static int passes, fails;
    static void ok(String n, boolean c, Object d) { if (c) passes++; else fails++; System.out.println((c ? "PASS " : "FAIL ") + n + (c ? "" : "  " + d)); }
    static final int[][] DIR = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};
    static long at(int x, int y, int z) { return (x + 500L) * 1000000 + (y + 500L) * 1000 + z + 500; }
    static class W implements Routes.World {
        final Map<Long, Link[]> m = new HashMap<>();
        W pipe(int x, int y, int z) { Link[] l = new Link[6]; Arrays.fill(l, Link.NONE); m.put(at(x, y, z), l); return this; }
        W set(int x, int y, int z, int d, Link l) { m.get(at(x, y, z))[d] = l; return this; }
        W join() { for (long p : m.keySet()) for (int d = 0; d < 6; d++) if (m.containsKey(step(p, d)) && m.get(p)[d] == Link.NONE) m.get(p)[d] = Link.PIPE; return this; }
        public Link[] links(long p) { return m.get(p); }
        public long step(long p, int d) { return p + DIR[d][0] * 1000000L + DIR[d][1] * 1000L + DIR[d][2]; }
    }
    public static void main(String[] a) {
        W w = new W(); for (int x = 0; x < 6; x++) w.pipe(x, 0, 0);
        w.set(0, 0, 0, 4, Link.OUTPUT).set(5, 0, 0, 5, Link.IMPORT).set(2, 0, 0, 1, Link.IMPORT).join();
        var r = Routes.find(at(0, 0, 0), w, 256);
        ok("finds both ends", r.size() == 2, r.size());
        ok("nearest first", r.get(0).side() == 1 && r.get(0).pipe() == at(2, 0, 0), r.get(0));
        ok("turns lead there and out of the end", Arrays.equals(r.get(0).turns(), new byte[]{5, 5, 1}), Arrays.toString(r.get(0).turns()));
        ok("the far end is 6 turns away", r.get(1).turns().length == 6, r.get(1).turns().length);
        ok("an Output end is never somewhere to put things", r.stream().noneMatch(x -> x.side() == 4), "");
        w.set(3, 0, 0, 5, Link.NONE);
        ok("a closed join stops it", Routes.find(at(0, 0, 0), w, 256).size() == 1, "");
        W ring = new W().pipe(0, 0, 0).pipe(1, 0, 0).pipe(1, 0, 1).pipe(0, 0, 1).set(1, 0, 1, 5, Link.IMPORT).join();
        var rr = Routes.find(at(0, 0, 0), ring, 256);
        ok("a loop ends and lists the end once", rr.size() == 1 && rr.get(0).turns().length == 3, rr.size());
        W big = new W(); for (int x = 0; x < 400; x++) big.pipe(x, 0, 0); big.set(399, 0, 0, 5, Link.IMPORT).join();
        ok("stops at the limit", Routes.find(at(0, 0, 0), big, 256).isEmpty() && Routes.find(at(0, 0, 0), big, 4096).size() == 1, "");
        W one = new W().pipe(0, 0, 0).set(0, 0, 0, 4, Link.OUTPUT).set(0, 0, 0, 5, Link.IMPORT);
        ok("a single pipe joins two chests", Routes.find(at(0, 0, 0), one, 256).get(0).turns().length == 1, "");
        System.out.println(passes + " passed, " + fails + " failed"); if (fails > 0) System.exit(1);
    }
}
