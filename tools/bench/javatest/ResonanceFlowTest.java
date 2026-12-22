import com.aof.industry.resonance.ResonanceFlow;

/** Chapter 10's rules: extraction, Cells filling and emptying, what the jars show, the stream's arc. */
public class ResonanceFlowTest {
    static int run, failed;
    static void check(String what, boolean ok) { run++; if (!ok) { failed++; System.out.println("FAIL " + what); } }

    public static void main(String[] a) {
        check("8 stones at 1 mB a second: 0.4 mB a tick", Math.abs(ResonanceFlow.extractPerTick(8, 1, 12) - 0.4) < 1e-9);
        check("a bucket in about 2 minutes with 8 stones", Math.abs(1000 / (ResonanceFlow.extractPerTick(8, 1, 12) * 20) - 125) < 1e-6);
        check("capped at 12 stones", ResonanceFlow.extractPerTick(40, 1, 12) == ResonanceFlow.extractPerTick(12, 1, 12));
        check("no stones, nothing", ResonanceFlow.extractPerTick(0, 1, 12) == 0);
        check("empty jar shows nothing", ResonanceFlow.cellLevel(0, 50000) == 0);
        check("a little shows one step", ResonanceFlow.cellLevel(1, 50000) == 1);
        check("just short of full shows 7", ResonanceFlow.cellLevel(49999, 50000) == 7);
        check("full shows 8", ResonanceFlow.cellLevel(50000, 50000) == 8);
        check("half shows 4", ResonanceFlow.cellLevel(25000, 50000) == 4);
        check("phial: empty, part, full", ResonanceFlow.phialLevel(0, 1000) == 0 && ResonanceFlow.phialLevel(500, 1000) == 2 && ResonanceFlow.phialLevel(1000, 1000) == 3);
        long[] stack = {0, 0, 0};
        check("fills bottom first", ResonanceFlow.fill(stack, 100, 150) == 150 && stack[0] == 100 && stack[1] == 50 && stack[2] == 0);
        check("stops when the stack is full", ResonanceFlow.fill(stack, 100, 500) == 150 && stack[2] == 100);
        check("drains top first", ResonanceFlow.drain(stack, 120) == 120 && stack[2] == 0 && stack[1] == 80 && stack[0] == 100);
        check("drains no more than it holds", ResonanceFlow.drain(stack, 1000) == 180 && stack[0] == 0);
        double[] from = {0, 1, 0}, to = {10, 1, 0};
        double[] s0 = ResonanceFlow.stream(from, to, 0), s1 = ResonanceFlow.stream(from, to, 1), mid = ResonanceFlow.stream(from, to, .5);
        check("the stream starts and ends where it should", s0[0] == 0 && s0[1] == 1 && Math.abs(s1[0] - 10) < 1e-9 && Math.abs(s1[1] - 1) < 1e-9);
        check("and arcs up in the middle", mid[1] > 1.9 && Math.abs(mid[0] - 5) < 1e-9);
        System.out.println((run - failed) + "/" + run + " passed");
        if (failed > 0) System.exit(1);
    }
}
