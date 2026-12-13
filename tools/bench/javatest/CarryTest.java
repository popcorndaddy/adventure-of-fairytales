import com.aof.buddies.leafy.CarryTracker;
import java.util.*;

/** What counts as the player teaching Leafy by moving things between chests (owner report, 13 Dec). */
public class CarryTest {
    static int pass, fail;
    static void check(String n, boolean ok, Object... d) { if (ok) { pass++; System.out.println("PASS " + n); } else { fail++; System.out.println("FAIL " + n + "  " + Arrays.toString(d)); } }
    public static void main(String[] a) {
        UUID p = UUID.randomUUID();
        CarryTracker t = new CarryTracker();
        long A = 100, B = 200, C = 300;
        // the player moves an item Leafy didn't put there (it was always in A): that is still the player saying where it goes
        t.tookFromChest(p, "minecraft:iron_ingot", A, 0);
        check("moving any item from one chest to another teaches Leafy", t.putIntoChest(p, "minecraft:iron_ingot", B, 40) != null);
        // putting it back where it came from teaches nothing
        t.tookFromChest(p, "minecraft:bread", A, 50);
        check("putting it back where it was teaches nothing", t.putIntoChest(p, "minecraft:bread", A, 60) == null);
        // something Leafy put away and the player moved: still a correction of Leafy
        t.leafyPut("minecraft:torch", C, 70);
        t.tookFromChest(p, "minecraft:torch", C, 80);
        check("moving what Leafy put away is a correction of Leafy", t.putIntoChest(p, "minecraft:torch", B, 90) == CarryTracker.Source.LEAFY_PLACED);
        // taking something out to use it (never put in another chest) teaches nothing, and expires
        t.tookFromChest(p, "minecraft:apple", A, 100);
        check("an item taken out to use, then put somewhere much later, teaches nothing", t.putIntoChest(p, "minecraft:apple", B, 100 + CarryTracker.CARRY_TICKS + 1) == null);
        System.out.println(pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }
}
