import com.aof.industry.blueprint.BlueprintRules;

/** The Blueprint arithmetic: run-length cells, quarter turns, where a Stake puts the building, and the Quill's box. */
public class BlueprintTest {
    static int fails;
    static void check(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }

    public static void main(String[] a) {
        int[] cells = {0, 0, 3, 3, 3, 1, 0, 2, 2};
        int[] runs = BlueprintRules.encode(cells);
        check(java.util.Arrays.equals(runs, new int[]{0, 2, 3, 3, 1, 1, 0, 1, 2, 2}), "encode");
        check(java.util.Arrays.equals(BlueprintRules.decode(runs, cells.length), cells), "decode back");
        check(BlueprintRules.filled(cells) == 6, "filled");

        // four quarter turns bring every cell home, each turn stays inside the turned box and no two cells meet
        int sx = 5, sz = 3;
        for (int q = 0; q < 4; q++) {
            int[] s = BlueprintRules.turnedSize(sx, 1, sz, q);
            java.util.Set<Integer> seen = new java.util.HashSet<>();
            for (int x = 0; x < sx; x++) for (int z = 0; z < sz; z++) {
                int[] t = BlueprintRules.turn(x, z, sx, sz, q);
                check(t[0] >= 0 && t[0] < s[0] && t[1] >= 0 && t[1] < s[2], "turn " + q + " inside");
                check(seen.add(t[0] * 100 + t[1]), "turn " + q + " one to one");
                int[] u = {x, z}; int w = sx, d = sz;
                for (int n = 0; n < 4; n++) { u = BlueprintRules.turn(u[0], u[1], w, d, 1); int tmp = w; w = d; d = tmp; }
                check(u[0] == x && u[1] == z, "four turns home");
            }
        }
        // a quarter turn matches Minecraft's CLOCKWISE_90 ((x, z) to (-z, x)) up to a shift
        int[] t1 = BlueprintRules.turn(1, 0, sx, sz, 1), t2 = BlueprintRules.turn(0, 1, sx, sz, 1);
        check(t1[0] - t2[0] == 1 && t1[1] - t2[1] == 1, "clockwise like Minecraft");

        // the building starts one block in front of the Stake, centred across, whichever way you look
        int[] c = BlueprintRules.corner(10, 64, 10, 2, 5, 7, 0);   // looking north
        check(c[0] == 8 && c[2] == 3 && c[1] == 64, "north corner");
        check(c[2] + 7 - 1 == 9, "north ends next to the stake");
        c = BlueprintRules.corner(10, 64, 10, 0, 5, 7, 2);          // south, two layers below the ground
        check(c[2] == 11 && c[1] == 62, "south corner");
        c = BlueprintRules.corner(10, 64, 10, 3, 5, 7, 0);          // east
        check(c[0] == 11 && c[2] == 7, "east corner");
        c = BlueprintRules.corner(10, 64, 10, 1, 5, 7, 0);          // west
        check(c[0] + 5 - 1 == 9, "west ends next to the stake");

        int[] box = BlueprintRules.box(new int[]{5, 70, -3}, new int[]{1, 64, 2}, 32);
        check(box != null && box[0] == 1 && box[1] == 64 && box[2] == -3 && box[3] == 5 && box[4] == 7 && box[5] == 6, "box");
        check(BlueprintRules.box(new int[]{0, 0, 0}, new int[]{32, 0, 0}, 32) == null, "box too long");
        check(BlueprintRules.box(new int[]{0, 0, 0}, new int[]{31, 31, 31}, 32) != null, "box 32 fits");

        System.out.println(fails == 0 ? "Blueprint tests: all passed" : "Blueprint tests: " + fails + " failed");
        if (fails > 0) System.exit(1);
    }
}
