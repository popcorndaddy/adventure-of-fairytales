import com.aof.mysticalbees.species.HiveCropList;

import java.util.HashSet;
import java.util.Set;

/** Plain-Java tests for a hive's list of crops in reach (mysticalbees-mod/src/com/aof/mysticalbees/species). Run: run_hivecrops.sh */
public class HiveCropListTest {
    static int fails, passes;
    static void ok(String name, boolean cond, Object detail) {
        if (cond) passes++; else fails++;
        System.out.println((cond ? "PASS " : "FAIL ") + name + (cond ? "" : "  " + detail));
    }

    public static void main(String[] args) {
        HiveCropList empty = new HiveCropList(0, 70, 0, 6);
        ok("an empty list gives nothing to visit", empty.next(0) == HiveCropList.NONE && empty.size() == 0, empty.next(0));

        HiveCropList l = new HiveCropList(-100, 70, 250, 6);
        long a = HiveCropList.pack(-98, 68, 252);
        ok("a crop in reach is added and then visited", l.add(-98, 68, 252) && l.next(0) == a, l.next(0));

        l.remove(-98, 68, 252);
        ok("a removed crop is never visited again", l.next(1) == HiveCropList.NONE && l.size() == 0, l.size());

        l.add(-97, 69, 250); l.add(-103, 70, 248); l.add(-100, 66, 255);
        Set<Long> seen = new HashSet<>();
        for (int t = 0; t < 3; t++) seen.add(l.next(t));
        ok("visits go round the crops: three visits, three different crops", seen.size() == 3 && !seen.contains(HiveCropList.NONE), seen);

        boolean far = l.add(-93, 70, 250), high = l.add(-100, 73, 250), low = l.add(-100, 65, 250);
        ok("crops out of reach are ignored (7 blocks away, 3 above, 5 below)", !far && !high && !low && l.size() == 3, l.size());

        ok("contains answers for listed and unlisted crops", l.contains(-97, 69, 250) && !l.contains(-98, 68, 252), "");
        ok("adding the same crop twice keeps one entry", !l.add(-97, 69, 250) && l.size() == 3, l.size());

        long p = HiveCropList.pack(-30000000 + 5, -64, 29999999);
        ok("positions pack and unpack like Minecraft's BlockPos, negatives included",
                HiveCropList.x(p) == -29999995 && HiveCropList.y(p) == -64 && HiveCropList.z(p) == 29999999, p);
        ok("the packing matches BlockPos.asLong for (1, 2, 3)", HiveCropList.pack(1, 2, 3) == 274877919234L, HiveCropList.pack(1, 2, 3));

        System.out.println(passes + "/" + (passes + fails) + " passed");
        if (fails > 0) System.exit(1);
    }
}
