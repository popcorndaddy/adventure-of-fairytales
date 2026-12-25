import com.aof.mysticalbees.flowers.FlowerRules;

/** Phase 4's flower behaviours: the Echo Bloom's sway and the Frost Bloom's mist (no Minecraft needed). */
public class FlowerRulesTest {
    static int pass, fail;

    static void check(String name, boolean ok) {
        if (ok) pass++; else fail++;
        System.out.println((ok ? "PASS " : "FAIL ") + name);
    }

    public static void main(String[] a) {
        check("a sensor firing starts the sway from rest", FlowerRules.swayStart() == 1);
        check("the sway runs left, right, left, right and comes back to rest",
                FlowerRules.nextSway(1) == 2 && FlowerRules.nextSway(2) == 3 && FlowerRules.nextSway(3) == 4 && FlowerRules.nextSway(4) == 0);
        check("a still bloom stays still", FlowerRules.nextSway(0) == 0);
        check("odd phases lean one way, even phases the other, rest is upright",
                FlowerRules.leansLeft(1) && FlowerRules.leansLeft(3) && !FlowerRules.leansLeft(2) && !FlowerRules.leansLeft(0));
        check("blooms within 8 blocks of the sensor sway, farther ones don't",
                FlowerRules.inSwayRange(8, 0, 0) && FlowerRules.inSwayRange(4, 4, 4) && !FlowerRules.inSwayRange(9, 0, 0)
                        && !FlowerRules.inSwayRange(6, 6, 0));
        check("about one display tick in three gives off mist", FlowerRules.mists(0.0) && FlowerRules.mists(0.32) && !FlowerRules.mists(0.34));
        System.out.println(pass + "/" + (pass + fail) + " passed");
        if (fail > 0) System.exit(1);
    }
}
