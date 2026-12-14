import com.aof.industry.anim.*;

/** Plain-Java tests for the shared animation core (industry-mod/src/com/aof/industry/anim). Run: run_anim.sh */
public class AnimTest {
    static int fails, passes;
    static void ok(String name, boolean cond, Object detail) {
        if (cond) passes++; else fails++;
        System.out.println((cond ? "PASS " : "FAIL ") + name + (cond ? "" : "  " + detail));
    }
    static boolean near(double a, double b, double eps) { return Math.abs(a - b) <= eps; }

    public static void main(String[] args) {
        // ---- Ease ----
        java.util.function.DoubleUnaryOperator[] curves = {Ease::linear, Ease::inQuad, Ease::outQuad, Ease::inOutQuad,
                Ease::inCubic, Ease::outCubic, Ease::inOutCubic, Ease::inOutSine, Ease::smoothstep};
        boolean ends = true, mono = true;
        for (var f : curves) {
            ends &= near(f.applyAsDouble(0), 0, 1e-12) && near(f.applyAsDouble(1), 1, 1e-12)
                    && near(f.applyAsDouble(-3), 0, 1e-12) && near(f.applyAsDouble(7), 1, 1e-12);
            for (double t = 0; t < 1; t += 0.01) mono &= f.applyAsDouble(t + 0.01) >= f.applyAsDouble(t) - 1e-12;
        }
        ok("every ease curve starts at 0, ends at 1 and clamps", ends, "");
        ok("every ease curve only rises", mono, "");
        double backPeak = 0; for (double t = 0; t <= 1; t += 0.001) backPeak = Math.max(backPeak, Ease.outBack(t, 1.70158));
        ok("outBack overshoots about 10% and lands on 1", backPeak > 1.09 && backPeak < 1.11 && near(Ease.outBack(1, 1.70158), 1, 1e-12), backPeak);

        // ---- Spring ----
        ok("spring settle starts at 0", Spring.settle(0, 0.55, 0.8) == 0, "");
        ok("spring settle ends at 1", near(Spring.settle(200, 0.55, 0.8), 1, 1e-9), Spring.settle(200, 0.55, 0.8));
        double peak = 0; for (double t = 0; t < 40; t += 0.01) peak = Math.max(peak, Spring.settle(t, 0.55, 0.8));
        ok("spring peak matches the overshoot formula (~12%)", near(peak - 1, Spring.overshoot(0.55), 0.002)
                && Spring.overshoot(0.55) > 0.10 && Spring.overshoot(0.55) < 0.14, peak);
        double crit = 0; for (double t = 0; t < 60; t += 0.01) crit = Math.max(crit, Spring.settle(t, 1, 0.8));
        ok("critically damped spring never overshoots", crit <= 1 + 1e-12, crit);
        Spring.Follower fol = new Spring.Follower(0.7, 0.5, 0);
        for (int i = 0; i < 100; i++) fol.step(10, 1);
        ok("spring follower reaches its target", near(fol.value(), 10, 0.01), fol.value());
        Spring.Follower big = new Spring.Follower(0.7, 0.5, 0); big.step(10, 50);
        ok("spring follower stays stable on a long frame", near(big.value(), 10, 0.5), big.value());

        // ---- AnimState ----
        boolean round = true; for (AnimState s : AnimState.values()) round &= AnimState.byId(s.id()) == s;
        ok("state ids round-trip", round, "");
        ok("unknown state id falls back to IDLE", AnimState.byId(99) == AnimState.IDLE && AnimState.byId(-1) == AnimState.IDLE, "");
        ok("network ids are fixed (IDLE 0, OPERATE 2, AWAKENING 7)",
                AnimState.IDLE.id() == 0 && AnimState.OPERATE.id() == 2 && AnimState.AWAKENING.id() == 7, "");

        // ---- StateClock ----
        StateClock c = new StateClock();
        c.snap(AnimState.IDLE, 100);
        ok("snapped clock has full weight", c.weight(100, 0) == 1, c.weight(100, 0));
        c.set(AnimState.OPERATE, 200);
        ok("cross-fade starts at 0 weight", near(c.weight(200, 0), 0, 1e-12), c.weight(200, 0));
        ok("cross-fade is half way at 4 of 8 ticks", near(c.weight(204, 0), 0.5, 1e-9), c.weight(204, 0));
        ok("cross-fade is done after 8 ticks", c.weight(208, 0) == 1 && c.weight(300, 0.5f) == 1, "");
        ok("previous state is remembered for the blend", c.previous() == AnimState.IDLE && c.state() == AnimState.OPERATE, "");
        c.set(AnimState.OPERATE, 200);
        ok("a repeated packet is ignored", c.previous() == AnimState.IDLE, c.previous());
        ok("elapsed is never negative under lag", c.elapsed(195, 0.5f) == 0 && near(c.elapsed(210, 0.25f), 10.25, 1e-9), "");
        ok("blend mixes previous and current values", near(c.blend(0, 10, 204, 0), 5, 1e-9), c.blend(0, 10, 204, 0));

        // ---- PressStroke ----
        double T = 5;
        ok("ram rests at the top", PressStroke.ram(0, T) == 0 && PressStroke.ram(24, T) == 0 && PressStroke.ram(30, T) == 0, "");
        ok("ram lifts 1.5 px before striking", near(PressStroke.ram(6.999, T), -1.5, 0.01), PressStroke.ram(6.999, T));
        ok("ram is on the bed at impact and through the hold", near(PressStroke.ram(10, T), T, 1e-9) && near(PressStroke.ram(12.99, T), T, 1e-9), "");
        double minRec = 0; for (double s = 13; s < 24; s += 0.01) minRec = Math.min(minRec, PressStroke.ram(s, T));
        ok("recovery overshoots slightly above rest (0.3-0.9 px)", minRec < -0.3 && minRec > -0.9, minRec);
        ok("ram is home before the stroke ends", Math.abs(PressStroke.ram(23.99, T)) < 0.1, PressStroke.ram(23.99, T));
        double maxJump = 0;
        for (double s = 0; s < 24; s += 0.01) maxJump = Math.max(maxJump, Math.abs(PressStroke.ram(s + 0.01, T) - PressStroke.ram(s, T)));
        ok("ram motion has no jumps (smooth between frames)", maxJump < 0.1, maxJump);
        ok("shake only during the hold, at most 1 px", PressStroke.shake(9.9) == 0 && PressStroke.shake(13) == 0
                && Math.abs(PressStroke.shake(10.4)) <= 1 && Math.abs(PressStroke.shake(10.4)) > 0.2, PressStroke.shake(10.4));
        ok("impact fires when crossing tick 10", PressStroke.impactBetween(9.9, 10.1) && !PressStroke.impactBetween(10.1, 10.2)
                && !PressStroke.impactBetween(23, 2), "");
        // a 100-tick recipe: the item is pressed (progress 1) at the end of the hold
        ok("press lands at the end of the hold", near(PressStroke.strokeTick(1, 100, false), 13, 1e-9), PressStroke.strokeTick(1, 100, false));
        ok("impact is 3 ticks before the item is pressed", near(PressStroke.strokeTick(0.97, 100, false), 10, 1e-9), PressStroke.strokeTick(0.97, 100, false));
        ok("first cycle starts at rest", PressStroke.strokeTick(0, 100, true) == 24 && PressStroke.strokeTick(0.05, 100, true) == 24, "");
        ok("next cycle starts with the previous recovery", near(PressStroke.strokeTick(0, 100, false), 13, 1e-9)
                && near(PressStroke.strokeTick(0.05, 100, false), 18, 1e-9), PressStroke.strokeTick(0.05, 100, false));
        ok("long cycles rest at the top in the middle", PressStroke.strokeTick(0.5, 100, false) == 24, "");
        ok("a 12-tick cycle squeezes the stroke 2x", PressStroke.squeeze(12) == 2 && near(PressStroke.strokeTick(1, 12, false), 13, 1e-9)
                && near(PressStroke.strokeTick(0.5, 12, false), 1, 1e-9), PressStroke.strokeTick(0.5, 12, false));
        for (double cycle : new double[]{100, 40, 24, 12, 6.6}) {
            int impacts = 0; double prev = PressStroke.strokeTick(0, cycle, true); boolean first = true;
            double step = 0.25;                                   // client ticks of a quarter tick, like frames
            for (int n = 0; n < 3; n++) {
                for (double t = step; t <= cycle + 1e-9; t += step) {
                    double s = PressStroke.strokeTick(t / cycle, cycle, first);
                    if (PressStroke.impactBetween(prev, s)) impacts++;
                    prev = s;
                }
                first = false;
            }
            ok("exactly one impact per cycle (" + cycle + " ticks)", impacts == 3, impacts);
        }

        // ---- Flywheel ----
        Flywheel w = new Flywheel();
        double last = -1; boolean rising = true;
        for (int i = 0; i < Flywheel.SPIN_UP; i++) { w.tick(true, 20); rising &= w.speed() >= last; last = w.speed(); }
        ok("flywheel reaches full speed in 16 ticks, never jerking back", near(w.speed(), 20, 1e-9) && rising, w.speed());
        w.stutter(); w.tick(true, 20);
        ok("impact stutter takes most of its speed", w.speed() < 10, w.speed());
        for (int i = 0; i < Flywheel.STUTTER; i++) w.tick(true, 20);
        ok("stutter recovers within 4 ticks", near(w.speed(), 20, 1e-9), w.speed());
        for (int i = 0; i < 15; i++) w.tick(false, 20);
        ok("coasting is half way down after 15 ticks", w.speed() > 5 && w.speed() < 15, w.speed());
        for (int i = 0; i < 15; i++) w.tick(false, 20);
        ok("flywheel stops after a 30-tick coast", w.stopped() && w.speed() == 0, w.speed());
        double a0 = w.angle(0), a1 = w.angle(1);
        ok("stopped flywheel holds its angle", a0 == a1, a0 + " " + a1);
        Flywheel w2 = new Flywheel(); for (int i = 0; i < 500; i++) w2.tick(true, 20);
        ok("angle stays bounded and interpolates forward", w2.angle(1) - w2.angle(0) > 19.99 && w2.angle(1) < 3620, w2.angle(1));

        // ---- LidMotion ----
        double lidPeak = 0; for (double s = 0; s < 4; s += 0.01) lidPeak = Math.max(lidPeak, LidMotion.angle(s));
        ok("lid pops a little past 20 degrees as it opens", lidPeak > 20.5 && lidPeak < 23, lidPeak);
        ok("lid holds open for 10 ticks", LidMotion.angle(4) == 20 && LidMotion.angle(13.9) == 20, "");
        ok("lid is shut with a small bounce, then still", LidMotion.angle(20) < 0.01 && LidMotion.angle(21) > 0.3
                && LidMotion.angle(21) <= 1.5 && LidMotion.angle(24) == 0 && LidMotion.angle(40) == 0, LidMotion.angle(21));
        double sClose = 17, aClose = LidMotion.angle(sClose), sNew = LidMotion.retrigger(sClose);
        ok("reopening while closing doesn't jump", near(LidMotion.angle(sNew), aClose, 0.05), LidMotion.angle(sNew) + " vs " + aClose);
        ok("then it keeps opening", LidMotion.angle(sNew + 0.5) > aClose, "");
        ok("more items while open keep it open", LidMotion.retrigger(10) == 4, LidMotion.retrigger(10));

        // ---- the lid under a block (a backpack on top): a small rattle instead of the 20-degree pop ----
        double rPeak = 0, rJump = 0, rMin = 1;
        for (double t = 0; t < 12; t += 0.05) {
            double v = LidMotion.rattle(t); rPeak = Math.max(rPeak, v); rMin = Math.min(rMin, v);
            rJump = Math.max(rJump, Math.abs(LidMotion.rattle(t + 0.05) - v));
        }
        ok("rattle: starts shut, rises to about 2.5 degrees", LidMotion.rattle(0) == 0 && rPeak >= 2.0 && rPeak <= 2.6, rPeak);
        ok("rattle: never dips below shut", rMin >= 0, rMin);
        ok("rattle: settles by its end and stays shut", LidMotion.rattle(LidMotion.RATTLE_END) == 0 && LidMotion.rattle(30) == 0, LidMotion.rattle(LidMotion.RATTLE_END));
        ok("rattle: smooth between samples", rJump < 0.5, rJump);

        // ---- the latch: flips out when items arrive, snaps home as the lid shuts ----
        double lPeak = 0, lJump = 0;
        for (boolean blocked : new boolean[] {false, true})
            for (double t = 0; t < 30; t += 0.05) {
                double v = LatchMotion.angle(t, blocked); lPeak = Math.max(lPeak, v);
                lJump = Math.max(lJump, Math.abs(LatchMotion.angle(t + 0.05, blocked) - v));
            }
        ok("latch: shut at the start", LatchMotion.angle(0, false) == 0 && LatchMotion.angle(0, true) == 0, "");
        ok("latch: flipped out by tick 2 (60-75 degrees)", LatchMotion.angle(2, false) >= 60 && LatchMotion.angle(2, false) <= 75
                && LatchMotion.angle(2, true) >= 60, LatchMotion.angle(2, false));
        ok("latch: never swings past 76 degrees", lPeak <= 76, lPeak);
        ok("latch: holds open while the lid is up", near(LatchMotion.angle(10, false), LatchMotion.OPEN, 0.01), LatchMotion.angle(10, false));
        ok("latch: home as the lid shuts, then still", LatchMotion.angle(LidMotion.CLOSE_END + 1.5, false) == 0
                && LatchMotion.angle(40, false) == 0, LatchMotion.angle(LidMotion.CLOSE_END + 1.5, false));
        ok("latch under a block: holds, then home by its shut tick", near(LatchMotion.angle(4, true), LatchMotion.OPEN, 0.01)
                && LatchMotion.angle(LatchMotion.shutTick(true) + 1.5, true) == 0, LatchMotion.angle(LatchMotion.shutTick(true) + 1.5, true));
        ok("latch: smooth between samples (no snaps)", lJump < 8, lJump);
        ok("the closing click is when the latch lands", LatchMotion.shutTick(false) == LidMotion.CLOSE_END
                && LatchMotion.shutTick(true) == LidMotion.RATTLE_END, LatchMotion.shutTick(true));

        // ---- FloatBob ----
        double maxBob = 0; for (double t = 0; t < 2000; t += 0.37) maxBob = Math.max(maxBob, Math.abs(FloatBob.bob(t, 12345)));
        ok("floating bob stays within 1.5 px", maxBob <= 1.5 + 1e-9 && maxBob > 1.2, maxBob);
        ok("same seed, same phase", FloatBob.phase(42) == FloatBob.phase(42), "");
        int close = 0;
        for (long k = 0; k < 200; k++) {
            double d = Math.abs(FloatBob.phase(k) - FloatBob.phase(k + 1)); d = Math.min(d, 2 * Math.PI - d);
            if (d < 0.3) close++;
        }
        ok("neighbouring parts rarely share a phase (random spread, under 15%)", close < 30, close + " of 200");

        // ---- MachineMotion (Task 3): one impact per recipe cycle, at the right moment, smooth stop ----
        {
            MachineMotion mm = new MachineMotion();
            mm.onState(AnimState.OPERATE, 0);
            double cycle = 100; int hits = 0, firstHit = -1;
            for (int t = 0; t < 400; t++) {
                double prog = (t % 100) / 100.0;
                if (mm.tickPress(true, prog, cycle)) { hits++; if (firstHit < 0) firstHit = t; }
            }
            ok("press: one impact per 100-tick cycle", hits == 4, hits);
            ok("press: the ram hits 3 ticks before the item is made (strike end -> hold end)", firstHit == 100 - 3 - 0 || firstHit == 97, firstHit);
            mm.onState(AnimState.STARVED, 400);
            boolean sawRest = false;
            for (int t = 0; t < 30; t++) { mm.tickPress(false, 0, cycle); if (mm.ram(0, 3) == 0 && mm.stroke(0) >= PressStroke.LENGTH) sawRest = true; }
            ok("press: stopping lets the stroke finish and come to rest", sawRest, mm.stroke(0));
            ok("press: flywheel coasts down after stopping", mm.flywheel.speed() < MachineMotion.FLYWHEEL_SPEED, mm.flywheel.speed());

            MachineMotion fast = new MachineMotion(); int fh = 0;
            for (int t = 0; t < 120; t++) if (fast.tickPress(true, (t % 12) / 12.0, 12)) fh++;
            ok("press: fast 12-tick cycles still strike once per cycle", fh == 10, fh);

            MachineMotion a = new MachineMotion(), b = new MachineMotion();
            for (int t = 0; t < 250; t++) { a.tickPress(true, (t % 100) / 100.0, 100); if (t >= 150) b.tickPress(true, (t % 100) / 100.0, 100); }
            ok("press: a player arriving mid-run sees the same ram position", Math.abs(a.ram(0.5f, 3) - b.ram(0.5f, 3)) < 1e-9, a.ram(0.5f,3) + " vs " + b.ram(0.5f,3));
            MachineMotion cm = new MachineMotion(); cm.onState(AnimState.IDLE, 5); cm.onState(AnimState.OPERATE, 50);
            ok("first state snaps, later ones cross-fade", cm.clock.weight(51, 0) < 1 && cm.clock.previous() == AnimState.IDLE, cm.clock.weight(51, 0));
        }

        System.out.println(passes + " passed, " + fails + " failed");
        if (fails > 0) System.exit(1);
    }
}
