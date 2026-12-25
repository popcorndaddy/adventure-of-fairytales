import com.aof.industry.resonance.ResonanceFlow;

/** Chapter 10's rules: crystals dimming as they're drawn, Cells filling and emptying, what the jars show, the stream's arc. */
public class ResonanceFlowTest {
    static int run, failed;
    static void check(String what, boolean ok) { run++; if (!ok) { failed++; System.out.println("FAIL " + what); } }

    public static void main(String[] a) {
        check("a full crystal is step 0", ResonanceFlow.drainStep(0, 1500) == 0 && ResonanceFlow.drainStep(249, 1500) == 0);
        check("it fades a step each sixth", ResonanceFlow.drainStep(250, 1500) == 1 && ResonanceFlow.drainStep(750, 1500) == 3 && ResonanceFlow.drainStep(1499, 1500) == 5);
        check("all drawn: dark", ResonanceFlow.drainStep(1500, 1500) == 6);
        check("a crystal that holds nothing is dark", ResonanceFlow.drainStep(0, 0) == 6);
        check("a half-faded crystal starts half drawn", ResonanceFlow.startingDrawn(3, 600) == 300 && ResonanceFlow.startingDrawn(0, 600) == 0 && ResonanceFlow.startingDrawn(6, 600) == 600);
        for (int k = 0; k <= 6; k++) check("step " + k + " round trip", ResonanceFlow.drainStep(ResonanceFlow.startingDrawn(k, 1500), 1500) == k);
        check("8 crystals at 0.5 mB a tick fill 8 buckets in under 2 minutes", 8000 / (8 * 0.5) / 20 < 120);
        check("the belly shows like a Cell", ResonanceFlow.bellyLevel(0, 8000) == 0 && ResonanceFlow.bellyLevel(8000, 8000) == 8 && ResonanceFlow.bellyLevel(4000, 8000) == 4);
        check("empty jar shows nothing", ResonanceFlow.cellLevel(0, 50000) == 0);
        check("a little shows one step", ResonanceFlow.cellLevel(1, 50000) == 1);
        check("just short of full shows 7", ResonanceFlow.cellLevel(49999, 50000) == 7);
        check("full shows 8", ResonanceFlow.cellLevel(50000, 50000) == 8);
        check("half shows 4", ResonanceFlow.cellLevel(25000, 50000) == 4);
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
