import com.aof.industry.quarry.QuarryRules;
import com.aof.industry.quarry.QuarryRules.Area;
import com.aof.industry.tank.TankRules;

import java.util.HashSet;
import java.util.Set;

/** Chapter 14: swings per block (stone 3, deepslate 4, obsidian about 17 with diamond; bedrock stops it), the break landing on the
 *  last impact, pickaxes from Speed Upgrades, cost with Efficiency, the pillars' places, the plough order covering every block once, and the tanks' experience. */
public class QuarryRulesTest {
    static int pass, fail;
    static void check(String what, boolean ok) { if (ok) pass++; else { fail++; System.out.println("FAIL " + what); } }
    public static void main(String[] x) {
        double dia = QuarryRules.speed(8, 0);
        check("stone takes 3 with diamond", QuarryRules.strikes(1.5, dia) == 3);
        check("deepslate takes 4", QuarryRules.strikes(3.0, dia) == 4);
        int obs = QuarryRules.strikes(50, dia);
        check("obsidian takes about 17 (" + obs + ")", obs >= 16 && obs <= 18);
        check("bedrock can't be broken", QuarryRules.strikes(-1, dia) == -1);
        check("dirt is quicker than stone", QuarryRules.strikes(0.5, dia) < 3);
        check("an iron pickaxe is slower than diamond", QuarryRules.strikes(1.5, QuarryRules.speed(6, 0)) > 3);
        check("Efficiency V speeds it", QuarryRules.strikes(50, QuarryRules.speed(8, 5)) < obs);
        check("breaks on the last impact", QuarryRules.ticksToBreak(3) == 40 && QuarryRules.ticksToBreak(1) == 8);
        check("cracks grow", QuarryRules.crack(1, 3) == 3 && QuarryRules.crack(2, 3) == 6 && QuarryRules.crack(0, 3) == 0);
        check("three picks, plus two per Pickaxe Upgrade, at most 11", QuarryRules.picks(0) == 3 && QuarryRules.picks(2) == 7 && QuarryRules.picks(9) == 11);
        check("Speed: half again per upgrade, four at most", QuarryRules.speedFactor(0) == 1 && QuarryRules.speedFactor(4) == 3 && QuarryRules.speedFactor(7) == 3
                && QuarryRules.strikes(50, 8 * QuarryRules.speedFactor(4)) < QuarryRules.strikes(50, 8));
        check("Efficiency lowers the cost", QuarryRules.cost(16, 0) == 16 && QuarryRules.cost(16, 4) == 6 && QuarryRules.cost(16, 9) == 6);
        // a 7 x 6 area dug down from a floor: A at the origin, width along +x, length along +z
        Area a = new Area(new int[]{0, 64, 0}, new int[]{1, 0, 0}, new int[]{0, 0, 1}, new int[]{0, -1, 0}, 7, 6);
        int[][] p = a.pillars();
        check("far pillar", p[3][0] == 8 && p[3][2] == 7 && p[3][1] == 64);
        check("first block under the ground", a.block(1, 1, 0)[1] == 63 && a.block(1, 1, 0)[0] == 1 && a.block(7, 6, 2)[1] == 61);
        check("centre", Math.abs(a.centre()[0] - 4.5) < 1e-9 && Math.abs(a.centre()[2] - 4) < 1e-9);
        // into a wall: digging north, width along +x, length up
        Area w = new Area(new int[]{0, 64, 0}, new int[]{1, 0, 0}, new int[]{0, 1, 0}, new int[]{0, 0, -1}, 3, 3);
        check("a wall's first layer is in the wall", w.block(1, 1, 0)[2] == -1 && w.block(2, 3, 0)[1] == 67);
        // the order visits every block of three layers exactly once
        Set<String> seen = new HashSet<>(); int[] c = QuarryRules.first(0, 7); boolean once = true; int n = 0;
        while (c[2] < 3) { if (!seen.add(c[0] + "," + c[1] + "," + c[2])) once = false; if (c[0] < 1 || c[0] > 7 || c[1] < 1 || c[1] > 6) once = false; c = QuarryRules.next(c[0], c[1], c[2], 7, 6); n++; }
        check("plough order covers each block once (" + n + ")", once && n == 7 * 6 * 3);
        // tanks: vanilla's experience curve, a level at a time, 20 mB a point
        check("points per level match vanilla", TankRules.pointsForLevel(0) == 7 && TankRules.pointsForLevel(15) == 37 && TankRules.pointsForLevel(30) == 112);
        check("the next level from scratch is 7 points", TankRules.toNextLevel(0, 0) == 7 && TankRules.toNextLevel(0, 0.5f) == 4);
        check("1,395 points are 30 levels", TankRules.levelsIn(1395) == 30 && TankRules.levelsIn(1394) == 29);
        check("a bucket is 50 points", 1000 / TankRules.MB_PER_POINT == 50);
        // the digging order counts up by one along next(), through every layer, so a stopped Quarry can go back to its earliest
        // unfinished block (owner, 25 Dec: it skipped blocks in rows)
        for (int[] wl : new int[][]{{5, 4}, {4, 5}, {1, 3}, {3, 1}}) {
            int ww = wl[0], ll = wl[1]; int[] cc = QuarryRules.first(0, ww); boolean ok = QuarryRules.order(cc[0], cc[1], cc[2], ww, ll) == 0;
            for (long m = 1; m < (long) ww * ll * 3; m++) { cc = QuarryRules.next(cc[0], cc[1], cc[2], ww, ll); ok &= QuarryRules.order(cc[0], cc[1], cc[2], ww, ll) == m; }
            check("digging order " + ww + "x" + ll + " counts up along next()", ok);
        }
        System.out.println(pass + " passed, " + fail + " failed");
        if (fail > 0) System.exit(1);
    }
}
