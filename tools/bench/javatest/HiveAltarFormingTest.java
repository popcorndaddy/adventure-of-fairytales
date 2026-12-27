import com.aof.mysticalbees.altar.HiveAltarForming;

/** The Hive Altar upgrade's script: in order, continuous, and finished cleanly. */
public class HiveAltarFormingTest {
    static int pass, fail;
    static void check(String what, boolean ok) { if (ok) pass++; else { fail++; System.out.println("FAIL " + what); } }

    public static void main(String[] a) {
        var start = HiveAltarForming.frame(0);
        check("it starts as Mystical Agriculture's blocks, offering whole", !start.altar().hive() && start.pedestals().stream().noneMatch(s -> s.hive())
                && start.items().stream().allMatch(i -> i.scale() == 1));
        var end = HiveAltarForming.frame(HiveAltarForming.LENGTH);
        check("it ends as the Hive Altar, every block at its own height", end.altar().hive() && Math.abs(end.altar().height() - 1) < 1e-6
                && end.pedestals().stream().allMatch(s -> s.hive() && Math.abs(s.height() - 1) < 1e-6));
        check("nothing left over at the end: offering, Core, motes, bees, hexes, pulse", end.items().stream().allMatch(i -> i.scale() == 0)
                && end.core().scale() == 0 && end.motes().isEmpty() && end.bees().isEmpty() && end.hexes().isEmpty() && end.pulseAlpha() == 0);
        boolean order = true;
        for (int i = 1; i < 8; i++) order &= HiveAltarForming.reshapeAt(i) > HiveAltarForming.reshapeAt(i - 1);
        check("the pedestals reshape one after another, after the lines etch out, before the altar",
                order && HiveAltarForming.reshapeAt(0) >= HiveAltarForming.ETCH_END && HiveAltarForming.reshapeAt(7) < HiveAltarForming.ALTAR_RESHAPE);
        double worstY = 0, worstH = 0;
        for (double t = 0; t < HiveAltarForming.LENGTH; t += 0.25) {
            worstY = Math.max(worstY, Math.abs(HiveAltarForming.coreY(t + 0.25) - HiveAltarForming.coreY(t)));
            for (int i = 0; i < 8; i++) {
                var p = HiveAltarForming.frame(t).pedestals().get(i); var q = HiveAltarForming.frame(t + 0.25).pedestals().get(i);
                if (p.hive() == q.hive()) worstH = Math.max(worstH, Math.abs(p.height() - q.height()));
            }
        }
        check("the Core moves without jumps", worstY < 0.06);
        check("each block squashes and rises without jumps", worstH < 0.08);
        var swap = HiveAltarForming.reshape(HiveAltarForming.reshapeAt(0) - 0.01, HiveAltarForming.reshapeAt(0));
        var after = HiveAltarForming.reshape(HiveAltarForming.reshapeAt(0) + 0.01, HiveAltarForming.reshapeAt(0));
        check("the swap happens at the bottom of the squash, so the old and new blocks meet at the same height", Math.abs(swap.height() - after.height()) < 0.01);
        double peak = 0;
        for (double t = HiveAltarForming.reshapeAt(0); t < HiveAltarForming.reshapeAt(0) + 12; t += 0.5) peak = Math.max(peak, HiveAltarForming.reshape(t, HiveAltarForming.reshapeAt(0)).height());
        check("the new block overshoots a little, then settles", peak > 1.02 && peak < 1.12);
        int most = 0;
        for (double t = 0; t <= HiveAltarForming.LENGTH; t += 1) most = Math.max(most, HiveAltarForming.frame(t).bees().size());
        check("all eight bees gather", most == HiveAltarForming.BEES);
        var high = HiveAltarForming.frame(80);
        check("the Core is high and turning by the time the lines etch", high.core().y() > 1.9 && HiveAltarForming.coreYaw(80) > HiveAltarForming.coreYaw(60) + 100);
        // the Awakened tier (approved 27 Dec): twice as many at once, in half the time
        check("the Awakened Hive Altar runs 16 at once in half the time",
                com.aof.mysticalbees.altar.HiveAltarRules.maxBatch(true) == 16 && com.aof.mysticalbees.altar.HiveAltarRules.craftTicks(true) * 2 == com.aof.mysticalbees.altar.HiveAltarRules.craftTicks(false));
        int[] lots = {64, 64, 64, 64, 64, 64, 64, 64}, one = {1, 1, 1, 1, 1, 1, 1, 1};
        check("a batch stops at 8 on the Hive Altar and 16 on the Awakened one",
                com.aof.mysticalbees.altar.HiveAltarRules.batch(64, lots, one) == 8 && com.aof.mysticalbees.altar.HiveAltarRules.batch(64, lots, one, 16) == 16);
        System.out.println(pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }
}
