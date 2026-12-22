import com.aof.mysticalbees.species.EggGlow;
import com.aof.mysticalbees.species.EggRules;

/** EggGlow: the batch 2 look-alikes' glow frames (owner, 22 Dec). */
public class EggGlowTest {
    static int failures;

    static void check(boolean ok, String what) {
        System.out.println((ok ? "ok   " : "FAIL ") + what);
        if (!ok) failures++;
    }

    public static void main(String[] args) {
        for (String egg : new String[]{"prometheus", "phoenix", "headless_horseman", "little_warden"}) {
            boolean dim = false, bright = false, onlyFrames = true;
            for (int t = 0; t < 200; t++) {
                int f = EggGlow.frame(egg, t, 42);
                dim |= f == 0; bright |= f == 1; onlyFrames &= f == 0 || f == 1;
            }
            check(onlyFrames && dim && bright, egg + " always glows, and shows both its frames within ten seconds");
        }
        for (String egg : new String[]{"", "thor", "jack_frost", "may_queen", "unknown"})
            check(EggGlow.frame(egg, 5, 1) == -1, "'" + egg + "' has no batch 2 glow");
        int beats = 0;
        for (int t = 0; t < EggGlow.HEARTBEAT; t++)
            if (EggGlow.frame("little_warden", t, 0) == 1 && EggGlow.frame("little_warden", t - 1, 0) == 0) beats++;
        check(beats == 2, "Little Warden's heart beats twice per heartbeat (was " + beats + ")");
        check(EggGlow.frame("little_warden", 0, 0) != EggGlow.frame("little_warden", 0, 1)
                        || EggGlow.frame("little_warden", 4, 0) != EggGlow.frame("little_warden", 4, 1),
                "Two Little Wardens don't beat in step");
        check(EggGlow.frame("prometheus", -7, 3) >= 0, "A negative tick is still a frame");
        // carried over when a bee changes kind (owner, 22 Dec: "Yes, becomes Jack Frost")
        check(EggRules.afterChange("ember_bee", "prometheus").equals("phoenix"), "Prometheus becomes the Phoenix");
        check(EggRules.afterChange("frost_bee", "snow_queen").equals("jack_frost"), "A Snow Queen becomes Jack Frost");
        check(EggRules.afterChange("frost_bee", "").isEmpty() && EggRules.afterChange("thunder_bee", "").isEmpty(),
                "An ordinary bee stays ordinary");
        // test worlds from 1.4.0: the old wild frost_bee is now the Rime Bee (owner, 22 Dec: Jack Frost "should be for
        // the frost bee, you can make the rime bee like the snow queen")
        check(EggRules.oldWildFrost("jack_frost").equals("snow_queen") && EggRules.oldWildFrost("").isEmpty(),
                "An old wild Jack Frost loads as a Snow Queen Rime Bee");
        check(EggRules.STRONGER.contains("sleepyhead") && EggRules.STRONGER.contains("snow_queen")
                && !EggRules.STRONGER.contains("jack_frost") && !EggRules.STRONGER.contains("may_queen"),
                "The new batch 3 look-alikes are a little stronger, like batch 2's; batch 1's stay as they were");
        System.out.println(failures == 0 ? "all passed" : failures + " failed");
        if (failures > 0) System.exit(1);
    }
}
