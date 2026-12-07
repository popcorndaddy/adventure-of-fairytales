import com.aof.buddies.leafy.CarryTracker;
import com.aof.buddies.leafy.CarryTracker.Source;
import java.util.UUID;

/** Plain-Java tests for Leafy's learning rules. Run: tools/bench/javatest/run.sh */
public class CarryTrackerTest {
    static int fails;
    static void check(String name, Object got, Object want) {
        boolean ok = java.util.Objects.equals(got, want);
        if (!ok) fails++;
        System.out.println((ok ? "PASS " : "FAIL ") + name + (ok ? "" : "  got=" + got + " want=" + want));
    }
    public static void main(String[] a) {
        UUID p = UUID.randomUUID(), q = UUID.randomUUID();
        long crate = 1, chestA = 10, chestB = 20, chestMess = 30;

        CarryTracker t = new CarryTracker();
        t.tookFromUnsure(p, "torch", crate, 100);
        check("unsure item put in a chest teaches", t.putIntoChest(p, "torch", chestA, 200), Source.UNSURE);
        check("a carry is used once", t.putIntoChest(p, "torch", chestB, 210), null);

        t = new CarryTracker();
        check("taking from a chest Leafy didn't fill doesn't count", t.tookFromChest(p, "bone", chestMess, 100), false);
        check("so moving mess teaches nothing", t.putIntoChest(p, "bone", chestA, 150), null);

        t = new CarryTracker();
        t.leafyPut("diamond", chestA, 100);
        check("taking what Leafy placed counts", t.tookFromChest(p, "diamond", chestA, 500), true);
        check("moving it to another chest is a correction", t.putIntoChest(p, "diamond", chestB, 600), Source.LEAFY_PLACED);

        t = new CarryTracker();
        t.leafyPut("diamond", chestA, 100);
        t.tookFromChest(p, "diamond", chestA, 500);
        check("putting it back where it was teaches nothing", t.putIntoChest(p, "diamond", chestA, 600), null);

        t = new CarryTracker();
        t.tookFromUnsure(p, "torch", crate, 100);
        check("carry expires after two minutes", t.putIntoChest(p, "torch", chestA, 100 + CarryTracker.CARRY_TICKS + 1), null);

        t = new CarryTracker();
        t.leafyPut("diamond", chestA, 100);
        check("Leafy's log expires after 30 minutes", t.tookFromChest(p, "diamond", chestA, 100 + CarryTracker.LEAFY_LOG_TICKS + 1), false);

        t = new CarryTracker();
        t.tookFromUnsure(p, "torch", crate, 100);
        check("another player's put-away doesn't complete my carry", t.putIntoChest(q, "torch", chestA, 200), null);
        check("other items don't complete it", t.putIntoChest(p, "stick", chestA, 200), null);
        check("but mine still does", t.putIntoChest(p, "torch", chestA, 220), Source.UNSURE);

        System.out.println(fails == 0 ? "ALL PASS" : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }
}
