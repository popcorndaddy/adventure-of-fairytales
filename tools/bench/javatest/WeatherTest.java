import com.aof.weather.storm.Storm;
import com.aof.weather.storm.StormType;
import com.aof.weather.storm.Whirl;
import com.aof.weather.storm.Wind;
import net.minecraft.world.phys.Vec3;

/** AOF Weather's maths: storms grow in and fade out smoothly, edges fade, a stopped storm never jumps, the wind stays sane,
 *  and a tornado spins, lifts and throws but lets go outside its reach. */
public class WeatherTest {
    static int fails;
    static void is(boolean ok, String what) { if (!ok) { fails++; System.out.println("FAIL " + what); } }
    public static void main(String[] a) {
        Storm s = new Storm(1, StormType.BLIZZARD, 0, 0, 0, 0, 200, 3600, 0, 1);
        is(s.strength(0) == 0, "a new storm starts at nothing");
        is(s.ramp() >= 600 && s.ramp() <= 1200, "it fades in over 30 to 60 seconds: " + s.ramp() / 20 + " s");
        s.age = s.ramp() / 2; float half = s.strength(0);
        is(half > .4f && half < .6f, "half way in, about half strength: " + half);
        s.age = 1800; is(s.strength(0) == 1, "full in the middle of its life");
        is(s.at(0, 0, 0) == 1 && s.at(199, 0, 0) < .1f && s.at(250, 0, 0) == 0, "full inside, fading at the edge, nothing outside");
        is(s.at(100, 0, 0) == 1 && s.at(150, 0, 0) == 1 && s.at(175, 0, 0) < 1, "the fade is only the outer 48 blocks");
        for (StormType ty : StormType.values()) is(ty.maxLife <= 3600, ty + " lasts 3 minutes at most");
        for (long seed = 0; seed < 50; seed++) { Storm q = new Storm(9, StormType.RAINSTORM, 0, 0, 0, 0, 150, 2400, 0, seed * 7919);
            is(q.ramp() >= 600 && q.ramp() <= 800, "a 2-minute storm still fades in over 30 s or more: " + q.ramp()); }
        s.age = 300; float before = s.strength(0); s.endSoon();
        float after = s.strength(0); s.age++; float next = s.strength(0);
        is(Math.abs(after - before) < 1e-4 && next <= after, "stopping fades from where it is, never jumping up: " + before + " -> " + after + " -> " + next);
        is(s.ending(), "a stopped storm is ending");
        float last = 2; boolean down = true;
        while (!s.over()) { float k = s.strength(0); if (k > last + 1e-6) down = false; last = k; s.age++; }
        is(down && last < .01f, "and it falls smoothly to nothing");

        Wind w = new Wind(); java.util.Random r = new java.util.Random(5);
        float lo = 1, hi = 0, turn = 0, prev = w.angle;
        for (int i = 0; i < 20000; i++) { w.step(.3f, r::nextDouble); lo = Math.min(lo, w.felt()); hi = Math.max(hi, w.felt());
            turn = Math.max(turn, Math.abs(net.minecraft.util.Mth.wrapDegrees((w.angle - prev) * 57.2958f))); prev = w.angle; }
        is(lo >= 0 && hi <= 1 && hi > .4f, "the wind stays between calm and gale, with gusts: " + lo + ".." + hi);
        is(turn < 1, "it turns slowly, under a degree a second: " + turn);
        is(Wind.seasonBase(7) > Wind.seasonBase(4), "autumn is windier than summer");

        Storm t = new Storm(2, StormType.TORNADO, 0, 0, 0, 0, 8, 3600, 1800, 2);
        Vec3 v = Whirl.push(t, 10, 0, 0, Vec3.ZERO, 1, 1);
        is(v != null && v.z > 0 && v.x < 0, "a tornado carries you round and draws you in: " + v);
        Vec3 up = Whirl.push(t, 4, 2, 0, Vec3.ZERO, 1, 1);
        is(up != null && up.y > 0, "near the core it lifts you: " + up);
        Vec3 out = Whirl.push(t, 4, 15, 0, Vec3.ZERO, 1, 1);
        is(out != null && out.x > 0, "high enough, it flings you out: " + out);
        is(Whirl.push(t, 30, 0, 0, Vec3.ZERO, 1, 1) == null, "outside its reach it lets go");
        Vec3 calm = Whirl.push(t, 4, 2, 0, Vec3.ZERO, 0, 1);
        is(calm != null && calm.y == 0, "with throwing off it only spins you: " + calm);
        Storm dd = new Storm(3, StormType.DUST_DEVIL, 0, 0, 0, 0, 4, 2400, 1200, 3);
        Vec3 small = Whirl.push(dd, 3, 1, 0, Vec3.ZERO, 1, 1), big = Whirl.push(t, 3, 1, 0, Vec3.ZERO, 1, 1);
        is(small != null && small.length() < big.length(), "a dust devil is gentler than a tornado");
        System.out.println(fails == 0 ? "WeatherTest: all passed" : "WeatherTest: " + fails + " failed");
        if (fails > 0) System.exit(1);
    }
}
