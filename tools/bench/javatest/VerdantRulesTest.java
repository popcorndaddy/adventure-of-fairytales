import com.aof.mysticalbees.verdant.VerdantRules;
import com.aof.mysticalbees.verdant.VerdantRules.BloomSource;

public class VerdantRulesTest {
    static int failed = 0, passed = 0;
    static void check(boolean ok, String what) { if (ok) passed++; else { failed++; System.out.println("FAIL " + what); } }
    public static void main(String[] a) {
        check(VerdantRules.BLOOM_MAX == 100, "Bloom runs 0 to 100");
        check(VerdantRules.bloomGain(BloomSource.HIT, false) == 3 && VerdantRules.bloomGain(BloomSource.HIT, true) == 5, "a hit gives 3, 5 outdoors or near flowers");
        check(VerdantRules.bloomGain(BloomSource.KILL, false) == 8 && VerdantRules.bloomGain(BloomSource.BLOCK, true) == 5, "kills and blocks");
        check(VerdantRules.add(98, 5) == 100 && VerdantRules.add(1, -3) == 0, "stays between 0 and 100");
        check(VerdantRules.secondTick(50, false, false) == 49 && VerdantRules.secondTick(50, true, false) == 50, "fades out of a fight, holds in one");
        check(VerdantRules.secondTick(50, false, true) == 51 && VerdantRules.secondTick(100, true, true) == 100, "grows among flowers, capped");
        check(VerdantRules.ROOT_TICKS >= 40, "roots last at least 2 seconds (owner)");
        check(VerdantRules.canRoot(100, -1) && !VerdantRules.canRoot(100, 90) && VerdantRules.canRoot(150, 90), "3 second grace after roots let go");
        // the daggers: 20 hits a... at 2.6 attacks a second a mob is rooted for 2 s of every cycle at most
        check(!VerdantRules.daggerRoots(0) && !VerdantRules.daggerRoots(3) && VerdantRules.daggerRoots(4) && VerdantRules.daggerRoots(8), "every fourth dagger hit roots");
        double cycle = Math.max(4 * 20 / 2.6, VerdantRules.ROOT_TICKS + VerdantRules.REROOT_GRACE_TICKS);
        check(VerdantRules.ROOT_TICKS / cycle <= 0.4, "daggers alone root a mob 40% of the time at most");
        check(VerdantRules.lungeAllowed(30) && !VerdantRules.lungeAllowed(29), "Vine Lunge costs 30");
        check(VerdantRules.groveAllowed(40) && !VerdantRules.groveAllowed(39), "the Grove costs 40");
        check(VerdantRules.wardHeals(100) && !VerdantRules.wardHeals(99), "the Ward heals only at full Bloom");
        check(VerdantRules.gracePulse(0) && VerdantRules.gracePulse(8) && !VerdantRules.gracePulse(5), "Verdant Grace every 4 seconds");
        check(Math.abs(VerdantRules.entangleChance(1) - 0.15) < 1e-9 && Math.abs(VerdantRules.entangleChance(5) - 0.30) < 1e-9, "Entangling 15% a level, 2 levels");
        check(VerdantRules.DAGGER_REACH == -1.0, "daggers reach 1 block less");
        System.out.println("VerdantRules: " + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
