import com.aof.mysticalbees.frost.ChakramMotion;
import com.aof.mysticalbees.frost.FrostRules;
import com.aof.mysticalbees.frost.FrostRules.FrostSource;

public class FrostRulesTest {
    static int failed = 0, passed = 0;
    static void check(boolean ok, String what) { if (ok) passed++; else { failed++; System.out.println("FAIL " + what); } }
    public static void main(String[] a) {
        check(FrostRules.FROST_MAX == 100, "Frost runs 0 to 100");
        check(FrostRules.frostGain(FrostSource.CHILL_HIT) == 5 && FrostRules.frostGain(FrostSource.FREEZE) == 10
                && FrostRules.frostGain(FrostSource.BLOCK) == 8 && FrostRules.frostGain(FrostSource.HIT_TAKEN) == 6, "fight gains");
        check(FrostRules.add(97, 5) == 100 && FrostRules.add(2, -3) == 0, "Frost stays between 0 and 100");
        check(FrostRules.secondTick(50, false, false) == 49 && FrostRules.secondTick(50, true, false) == 50, "melts by 1 out of a fight, holds in one");
        check(FrostRules.secondTick(50, true, true) == 47, "beside fire it melts by 3, even in a fight");
        check(FrostRules.secondTick(1, false, true) == 0, "never below 0");
        // Chill
        FrostRules.Chill c = FrostRules.chill(0, -1, 100, -1, 1);
        check(c.stacks() == 1 && !c.freezes(), "first hit: 1 stack");
        c = FrostRules.chill(1, 100, 110, -1, 1);
        check(c.stacks() == 2 && !c.freezes(), "second hit: 2 stacks");
        c = FrostRules.chill(2, 110, 120, -1, 1);
        check(c.stacks() == 0 && c.freezes(), "third stack freezes and resets");
        c = FrostRules.chill(2, 100, 100 + FrostRules.CHILL_FADE_TICKS + 1, -1, 1);
        check(c.stacks() == 1 && !c.freezes(), "stacks fade after 4 seconds without a new one");
        c = FrostRules.chill(0, -1, 100, -1, 2);
        check(c.stacks() == 2, "a crossbow bolt adds 2");
        c = FrostRules.chill(1, 100, 101, -1, 2);
        check(c.freezes(), "a bolt on a chilled mob freezes it");
        c = FrostRules.chill(0, -1, 100, 90, 3);
        check(c.stacks() == 0 && !c.freezes(), "no Chill builds in the 2 seconds after a thaw");
        c = FrostRules.chill(0, -1, 90 + FrostRules.THAW_GRACE_TICKS, 90, 1);
        check(c.stacks() == 1, "after the grace it builds again");
        // a chakram alone (1.6 attacks a second, 1 Chill a hit) can't keep a mob frozen for good
        double hitEvery = 20 / 1.6;
        double cycle = 3 * hitEvery + FrostRules.FREEZE_TICKS + FrostRules.THAW_GRACE_TICKS;
        check(FrostRules.FREEZE_TICKS / cycle < 0.35, "one chakram keeps a mob frozen less than a third of the time");
        // Frost Shell
        check(FrostRules.shell(9f, 1000, -1), "a hit over 4 hearts sets off Frost Shell");
        check(!FrostRules.shell(8f, 1000, -1), "exactly 4 hearts does not");
        check(!FrostRules.shell(20f, 1000, 1000 - FrostRules.SHELL_COOLDOWN_TICKS + 1), "20 second cooldown");
        check(FrostRules.shell(20f, 1000, 1000 - FrostRules.SHELL_COOLDOWN_TICKS), "ready again after 20 seconds");
        check(FrostRules.shellCut(12f) == 6f, "it halves the hit");
        // costs
        check(FrostRules.ricochetAllowed(40) && !FrostRules.ricochetAllowed(39), "ricochet costs 40");
        check(FrostRules.wallAllowed(30) && !FrostRules.wallAllowed(29), "the wall costs 30");
        check(FrostRules.wardBurst(100) && !FrostRules.wardBurst(99), "the Ward bursts only at full Frost");
        // cone
        check(FrostRules.inCone(0, 0, 1, 0.5, 0, 8), "a mob nearly ahead is in the cone");
        check(!FrostRules.inCone(0, 0, 1, 5, 0, 5), "45 degrees off is not");
        check(!FrostRules.inCone(0, 0, 1, 0, 0, 13), "past 12 blocks is not");
        // the wall's look
        check(FrostRules.wallCracks(0) == 0 && FrostRules.wallCracks(80) == 0, "uncracked for its first 4 seconds");
        check(FrostRules.wallCracks(81) == 1 && FrostRules.wallCracks(119) == 3, "cracks 1 to 3 over the last 2 seconds");
        int prev = 0; boolean mono = true;
        for (int t = 0; t < FrostRules.WALL_TICKS; t++) { int k = FrostRules.wallCracks(t); if (k < prev) mono = false; prev = k; }
        check(mono, "cracks only grow");
        check(FrostRules.wallRise(0) == 0 && FrostRules.wallRise(FrostRules.WALL_RISE_TICKS) == 1 && FrostRules.wallRise(2.5) > 0.8, "rises fast and eases in");
        // chakram flight
        double R = FrostRules.THROW_RANGE;
        check(ChakramMotion.outDistance(0, R) == 0 && Math.abs(ChakramMotion.outDistance(ChakramMotion.OUT_TICKS, R) - R) < 1e-9, "out 12 blocks in 12 ticks");
        boolean slows = true, ahead = true; double last = -1, lastD = -1;
        for (int t = 0; t <= ChakramMotion.OUT_TICKS; t++) {
            double v = ChakramMotion.outSpeed(t, R), d = ChakramMotion.outDistance(t, R);
            if (last >= 0 && v > last + 1e-9) slows = false;
            if (lastD >= 0 && d < lastD) ahead = false;
            last = v; lastD = d;
        }
        check(slows && ahead, "it slows all the way out and never comes back early");
        check(Math.abs(ChakramMotion.outSpeed(0, R) - 2.0) < 1e-9 && ChakramMotion.outSpeed(ChakramMotion.OUT_TICKS, R) == 0, "leaves at 2 blocks a tick, stops at the far point");
        // the steps between samples match the speed (no pops): distance per tick never more than the starting speed
        boolean smooth = true;
        for (int t = 1; t <= ChakramMotion.OUT_TICKS; t++) if (ChakramMotion.outDistance(t, R) - ChakramMotion.outDistance(t - 1, R) > 2.0 + 1e-9) smooth = false;
        check(smooth, "no jump bigger than its speed");
        boolean ramps = true; last = 0;
        for (int k = 0; k <= ChakramMotion.RETURN_RAMP + 4; k++) { double v = ChakramMotion.returnSpeed(k); if (v + 1e-9 < last) ramps = false; last = v; }
        check(ramps && ChakramMotion.returnSpeed(0) > 0 && Math.abs(ChakramMotion.returnSpeed(ChakramMotion.RETURN_RAMP) - ChakramMotion.RETURN_MAX) < 1e-9, "on the way back it only speeds up, to 1.5");
        check(ChakramMotion.spinRate(0) == ChakramMotion.SPIN_MIN && ChakramMotion.spinRate(2) == ChakramMotion.SPIN_MAX && ChakramMotion.spinRate(1) > ChakramMotion.SPIN_MIN, "spins faster at speed, never stops");
        // the whole round trip at 12 blocks takes about a second and a half
        double pos = R; int k = 0; while (pos > ChakramMotion.CATCH) { k++; pos -= ChakramMotion.returnSpeed(k); }
        int total = ChakramMotion.OUT_TICKS + ChakramMotion.HANG_TICKS + k;
        check(total >= 24 && total <= 34, "round trip 24 to 34 ticks (was " + total + ")");
        System.out.println("FrostRules: " + passed + " passed, " + failed + " failed (round trip " + total + " ticks)");
        if (failed > 0) System.exit(1);
    }
}
