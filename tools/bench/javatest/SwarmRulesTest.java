import com.aof.mysticalbees.swarm.SwarmMotion;
import com.aof.mysticalbees.swarm.SwarmRules;

import java.util.List;

/** Batch 3's wild swarms (owner, 22 Dec: "Keep, deeper form"), in plain Java. */
public class SwarmRulesTest {
    static int pass, fail;

    static void check(String name, boolean ok) {
        if (ok) { pass++; System.out.println("PASS " + name); } else { fail++; System.out.println("FAIL " + name); }
    }

    public static void main(String[] a) {
        check("no swarm within 64 of another", !SwarmRules.roomFor(0, 0, List.of(new int[]{40, 40}))
                && SwarmRules.roomFor(0, 0, List.of(new int[]{64, 0})) && SwarmRules.roomFor(0, 0, List.of()));
        check("one per area per 1 to 2 days", SwarmRules.areaWait(0) == 24000 && SwarmRules.areaWait(0.999) < 48000
                && SwarmRules.areaWait(0.999) > 47900 && !SwarmRules.areaReady(1000, 24000, 24999)
                && SwarmRules.areaReady(1000, 24000, 25000) && SwarmRules.areaReady(-1, 24000, 0));
        check("blocks 64 apart are in different areas, blocks in the same 64 by 64 share one",
                SwarmRules.area(0, 0) == SwarmRules.area(63, 63) && SwarmRules.area(0, 0) != SwarmRules.area(64, 0)
                        && SwarmRules.area(-1, 0) != SwarmRules.area(0, 0));
        check("flower bonus caps at 8", SwarmRules.pull(0) == 1 && SwarmRules.pull(3) == 4 && SwarmRules.pull(8) == 9 && SwarmRules.pull(50) == 9);
        check("species picked by weight", SwarmRules.pick(new int[]{1, 9}, 0.05) == 0 && SwarmRules.pick(new int[]{1, 9}, 0.15) == 1
                && SwarmRules.pick(new int[]{0, 0}, 0.5) == -1 && SwarmRules.pick(new int[]{0, 3}, 0) == 1);
        check("needs natural leaves with open sky", SwarmRules.goodSpot(true, true, true) && !SwarmRules.goodSpot(false, true, true)
                && !SwarmRules.goodSpot(true, false, true) && !SwarmRules.goodSpot(true, true, false));
        check("only when the species would be out", SwarmRules.out(false, true, false, 0) && !SwarmRules.out(false, false, false, 0)
                && SwarmRules.out(true, false, false, 0) && !SwarmRules.out(true, true, false, 0)
                && !SwarmRules.out(false, true, true, 0) && SwarmRules.out(false, true, true, 1));
        check("cage takes 1 of 3", SwarmRules.SIZE == 3 && SwarmRules.cageTakes(3) == 1 && SwarmRules.cageTakes(0) == 0);
        check("empty hive within 4 takes all", SwarmRules.hiveTakes(2, true, 4) == 2 && SwarmRules.hiveTakes(3, true, 4.5) == 0
                && SwarmRules.hiveTakes(3, false, 1) == 0);
        check("gene step, never past the top", SwarmRules.geneStep(0, 2) == 1 && SwarmRules.geneStep(2, 2) == 2);
        check("look-alike one swarm in 20", SwarmRules.LOOKALIKE_ONE_IN == 20);
        check("moon swarm leaves moonpetal seeds", SwarmRules.moonpetals("moon_bee", 0) == 1 && SwarmRules.moonpetals("moon_bee", 0.99) == 2
                && SwarmRules.moonpetals("meadow_bee", 0.5) == 0);
        check("flies off after ten minutes", SwarmRules.stays(0, 11999) && !SwarmRules.stays(0, 12000));
        boolean onSurface = true;
        for (double f = 0; f < SwarmMotion.T; f += 0.25)
            for (int i = 0; i < 5; i++) {
                var b = SwarmMotion.bees(f)[i];
                double out = Math.hypot(b.x(), b.z()) - SwarmMotion.radius(b.y());
                if (out < 0.5 || out > 1.5) onSurface = false;   // 0.9 off the surface, plus the walking bob and the slope
            }
        check("crawlers stay on the clump's surface, never inside it or floating off", onSurface);
        var first = SwarmMotion.bees(0)[5];
        var last = SwarmMotion.bees(SwarmMotion.T - 0.01)[5];
        check("the flyer lands where it took off, so the loop has no jump",
                Math.abs(first.x() - last.x()) < 0.05 && Math.abs(first.y() - last.y()) < 0.05 && Math.abs(first.z() - last.z()) < 0.05);
        boolean flew = false;
        for (double f = 0; f < SwarmMotion.T; f += 1) flew |= Math.hypot(SwarmMotion.bees(f)[5].x(), SwarmMotion.bees(f)[5].z()) > 9;
        check("the flyer really leaves the clump", flew);
        System.out.println(pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }
}
