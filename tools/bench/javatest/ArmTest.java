import com.aof.industry.anim.ArmMotion;

/** The Transfer Arm's motion: the approved beat sheet, and the animation directive's checks (no pops, no frozen parts, jaws never cross). */
public class ArmTest {
    static int fails, passes;
    static void ok(String name, boolean cond, Object detail) { if (cond) passes++; else fails++; System.out.println((cond ? "PASS " : "FAIL ") + name + (cond ? "" : "  " + detail)); }
    static double dyaw(double a, double b) { double d = Math.abs(a - b) % 360; return Math.min(d, 360 - d); }
    public static void main(String[] a) {
        var p0 = ArmMotion.at(0); var pEnd = ArmMotion.at(ArmMotion.CYCLE);
        ok("the cycle ends where it starts", dyaw(p0.yaw(), pEnd.yaw()) < .01 && Math.abs(p0.shoulder() - pEnd.shoulder()) < .01 && Math.abs(p0.elbow() - pEnd.elbow()) < .01, pEnd);
        ok("it faces behind when it grips", dyaw(ArmMotion.at(ArmMotion.GRIP).yaw(), 180) < .5, ArmMotion.at(ArmMotion.GRIP));
        ok("it faces front when it lets go", dyaw(ArmMotion.at(ArmMotion.RELEASE).yaw(), 0) < .5, ArmMotion.at(ArmMotion.RELEASE));
        ok("the jaws are shut while carrying", ArmMotion.at(30).jaws() <= 0.5, ArmMotion.at(30));
        ok("the jaws open wide reaching in", ArmMotion.at(19).jaws() > 30, ArmMotion.at(19));
        ok("the jaws are open when it lets go", ArmMotion.at(ArmMotion.RELEASE + 0.5).jaws() > 10, ArmMotion.at(ArmMotion.RELEASE + .5));
        double worstJ = 0, worstA = 0, worstY = 0, minJaw = 99; String at = "";
        for (int i = 1; i <= ArmMotion.CYCLE * 4; i++) {
            var p = ArmMotion.at(i / 4.0); var q = ArmMotion.at((i - 1) / 4.0);
            double jA = Math.max(Math.abs(p.shoulder() - q.shoulder()), Math.abs(p.elbow() - q.elbow())), jY = dyaw(p.yaw(), q.yaw());
            if (jA > worstA) { worstA = jA; at = "t=" + i / 4.0; }
            worstY = Math.max(worstY, jY); worstJ = Math.max(worstJ, Math.abs(p.jaws() - q.jaws())); minJaw = Math.min(minJaw, p.jaws());
        }
        ok("no joint pops (under 6 degrees a quarter tick)", worstA < 6, worstA + " at " + at);
        ok("the turret turns smoothly (under 12 degrees a quarter tick)", worstY < 12, worstY);
        ok("the jaws snap shut but don't teleport (under 18 degrees a quarter tick)", worstJ < 18, worstJ);
        ok("the jaws never cross (never more than 3 degrees past closed)", minJaw >= -3, minJaw);
        boolean moves = true; for (int t = 0; t < ArmMotion.CYCLE; t += 3) { var p = ArmMotion.at(t); var q = ArmMotion.at(t + 3); if (dyaw(p.yaw(), q.yaw()) + Math.abs(p.shoulder() - q.shoulder()) + Math.abs(p.elbow() - q.elbow()) + Math.abs(p.jaws() - q.jaws()) < .2) moves = false; }
        ok("nothing is frozen: some part moves in every 3 ticks", moves, "");
        ok("idle breathes but stays near rest", Math.abs(ArmMotion.idle(37, 0).jaws() - p0.jaws()) <= 1.3 && ArmMotion.idle(0, 0).yaw() == p0.yaw(), ArmMotion.idle(37, 0));
        // follow-through (22 Dec): the wrist lags the turn, settles, and never jumps
        ok("the wrist hangs still at rest", Math.abs(p0.sway()) < .01 && Math.abs(p0.tilt()) < .01 && Math.abs(pEnd.sway()) < .01 && Math.abs(pEnd.tilt()) < .01, p0 + " / " + pEnd);
        ok("the wrist swings against the turn mid-swing", ArmMotion.at(9).sway() < -2 && ArmMotion.at(30).sway() < -2, ArmMotion.at(9).sway() + " " + ArmMotion.at(30).sway());
        ok("it swings back a little after the turn stops", ArmMotion.at(17).sway() > 0.3, ArmMotion.at(17).sway());
        ok("it has all but settled (under 2 degrees) when it grips and lets go", Math.abs(ArmMotion.at(ArmMotion.GRIP).sway()) < 2 && Math.abs(ArmMotion.at(ArmMotion.RELEASE).sway()) < 2,
                ArmMotion.at(ArmMotion.GRIP).sway() + " " + ArmMotion.at(ArmMotion.RELEASE).sway());
        double worstS = 0, maxS = 0;
        for (int i = 1; i <= ArmMotion.CYCLE * 4; i++) { var p = ArmMotion.at(i / 4.0); var q = ArmMotion.at((i - 1) / 4.0);
            worstS = Math.max(worstS, Math.max(Math.abs(p.sway() - q.sway()), Math.abs(p.tilt() - q.tilt()))); maxS = Math.max(maxS, Math.max(Math.abs(p.sway()), Math.abs(p.tilt()))); }
        ok("the wrist's swing is smooth (under 2 degrees a quarter tick) and modest (under 12)", worstS < 2 && maxS <= 12, worstS + " / " + maxS);
        System.out.println(passes + " passed, " + fails + " failed");
        if (fails > 0) System.exit(1);
    }
}
