import com.aof.industry.resonance.ResonanceRules;
import com.aof.industry.resonance.ResonanceRules.Stage;

/** Chapter 9's rules: the compass's hum, the crystal stages, the average growth time. */
public class ResonanceTest {
    static int run, failed;
    static void check(String what, boolean ok) { run++; if (!ok) { failed++; System.out.println("FAIL " + what); } }

    public static void main(String[] a) {
        double reach = 96;
        check("hums every 2 seconds at the edge", ResonanceRules.humInterval(96, reach) == 40);
        check("5 chimes a second on top of a pocket", ResonanceRules.humInterval(0, reach) == 4);
        check("silent out of reach", ResonanceRules.humInterval(97, reach) == -1);
        int last = 0; boolean faster = true;
        for (int d = 0; d <= 96; d += 4) { int i = ResonanceRules.humInterval(d, reach); if (i < last) faster = false; last = i; }
        check("never slows down as you close in", faster);
        check("halfway still slow-ish (eases in)", ResonanceRules.humInterval(48, reach) == 13);
        check("pitch rises as you close in", ResonanceRules.humPitch(0, reach) > ResonanceRules.humPitch(50, reach) && ResonanceRules.humPitch(96, reach) > 0.79f);
        check("an empty face sprouts a sliver", Stage.NONE.next() == Stage.SLIVER);
        check("sliver, bloom, cluster", Stage.SLIVER.next() == Stage.BLOOM && Stage.BLOOM.next() == Stage.CLUSTER);
        check("a cluster stays a cluster", Stage.CLUSTER.next() == Stage.CLUSTER);
        // vanilla budding amethyst: chance 1 in 5 per random tick
        double s = ResonanceRules.secondsPerStep(0.2, 3);
        check("one step on a face about every 34 minutes at chance 0.2 (" + s + ")", Math.abs(s - 2048) < 1);
        check("growth off never grows", Double.isInfinite(ResonanceRules.secondsPerStep(0, 3)));
        check("2 to 4 shards with a pickaxe", ResonanceRules.shards(true, 0) == 2 && ResonanceRules.shards(true, 2) == 4 && ResonanceRules.shards(true, -1) == 4);
        check("one without", ResonanceRules.shards(false, 7) == 1);
        check("plain waits", ResonanceRules.roughly(42).equals("about 40 seconds") && ResonanceRules.roughly(2048).equals("about 34 minutes")
                && ResonanceRules.roughly(4 * 3600).equals("about 4 hours"));
        System.out.println((run - failed) + "/" + run + " passed");
        if (failed > 0) System.exit(1);
    }
}
