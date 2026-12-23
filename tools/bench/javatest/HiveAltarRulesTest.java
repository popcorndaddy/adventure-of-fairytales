import com.aof.mysticalbees.altar.HiveAltarRules;

public class HiveAltarRulesTest {
    static int failed = 0, passed = 0;
    static void check(boolean ok, String what) { if (ok) passed++; else { failed++; System.out.println("FAIL " + what); } }
    public static void main(String[] a) {
        int[] all = {1, 1, 1, 1, 1, 1, 1, 1};
        check(HiveAltarRules.MAX_BATCH == 8, "max batch");
        check(HiveAltarRules.batch(8, new int[]{8, 8, 8, 8, 8, 8, 8, 8}, all) == 8, "8 of everything gives 8");
        check(HiveAltarRules.batch(64, new int[]{64, 64, 64, 64, 64, 64, 64, 64}, all) == 8, "64 gives 8");
        check(HiveAltarRules.batch(64, new int[]{64, 3, 64, 64, 64, 64, 64, 64}, all) == 3, "one pedestal with 3 gives 3");
        check(HiveAltarRules.batch(2, new int[]{64, 64, 64, 64, 64, 64, 64, 64}, all) == 2, "the centre stack limits too");
        check(HiveAltarRules.batch(8, new int[]{8, 0, 8, 8, 8, 8, 8, 8}, all) == 0, "an empty pedestal the recipe needs gives 0");
        check(HiveAltarRules.batch(8, new int[]{8, 0, 8, 8, 0, 0, 0, 0}, new int[]{1, 0, 1, 1, 0, 0, 0, 0}) == 8, "pedestals the recipe doesn't use are ignored");
        check(HiveAltarRules.batch(0, new int[]{8, 8, 8, 8, 8, 8, 8, 8}, all) == 0, "nothing in the centre gives 0");
        check(HiveAltarRules.batch(5, new int[]{9, 9, 9, 9, 9, 9, 9, 9}, new int[]{2, 1, 1, 1, 1, 1, 1, 1}) == 4, "a pedestal needing 2 a craft halves its count");
        check(HiveAltarRules.fit(8, 64, 1, 64) == 0, "a full output slot stops the craft");
        check(HiveAltarRules.fit(8, 60, 1, 64) == 4, "only as many as fit in the output");
        check(HiveAltarRules.fit(8, 0, 1, 64) == 8, "an empty output takes the whole batch");
        check(HiveAltarRules.fit(8, 60, 2, 64) == 2, "a result of 2 fits twice in 4 spaces");
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
