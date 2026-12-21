package com.aof.industry.anim;

/**
 * The Assembler's motion, ported from the approved beat sheet (tools/industry_art/assembler/motion.py, owner 20 Dec). Times are
 * in ticks within one craft. No Minecraft classes, so it is unit tested.
 *
 * FIRST (80 ticks, the approved 4 seconds):
 *    0- 8 wind-up: the boiler swells a touch, the rings twitch back, a first puff
 *    8-30 draw-in: the ingredients spiral in to the crystal, slow at first; the rings spin up; the runes brighten
 *   30-34 done: the crystal flashes purple and swells; the item hangs over the plate
 *   32-46 a purple swirl gathers round it; it spins faster and shrinks, gone at 46
 *   34-48 the rings coast down (a little past and back); the runes fade
 *   44-52 a matching swirl opens in the dome; 50-58 the item grows in it (overshoots, settles); 56-70 the swirl fades
 * REPEAT (20 ticks, owner: "faster after the first", about 1 second each; the rings never stop between repeats):
 *    0- 8 the ingredients whip in; the rings hold their speed
 *    8-11 a quick flash; 9-13 a short swirl takes the item (gone at 13)
 *   12-16 the dome swirl; 14-18 it pops onto the stack; 16-20 the swirl fades
 * SEND (30 ticks, "show, then send to storage"):
 *    0-20 the rings coast down; 0-6 a swirl opens round the dome's stack; 4-22 the stack shrinks into it (gone at 22);
 *   22-30 the swirl fades, the last sparks rising
 */
public final class AssemblerMotion {
    private AssemblerMotion() {}
    public enum Mode { IDLE, FIRST, REPEAT, SEND }
    public static final int FIRST = 80, REPEAT = 20, SEND = 30;
    /** When the items actually combine, matching the block entity: tick 30 of FIRST, tick 8 of REPEAT. */
    public static int flash(Mode m) { return m == Mode.REPEAT ? 8 : 30; }

    /**
     * @param rings  how fast the rings turn (1 = idle; they turn 4 times this many degrees a tick, as in motion.py)
     * @param glow   rune brightness 0..1         @param flare  crystal size (1 = rest)
     * @param flash  purple flash 0..1            @param bob    crystal bob, pixels
     * @param pull   how far the ingredients have spiralled in, 0..1 (0 = not shown)
     * @param swell  boiler size                  @param puff   a smoke puff starts now
     * @param here   the item's size over the plate (0 = gone)        @param hereSpin its turn, degrees
     * @param there  the new item's size in the dome (0 = not yet)   @param thereSpin its turn, degrees
     * @param swirlHere / swirlThere   swirl strength 0..1; windHere / windThere how wound in (1 = tight)
     * @param stack  the dome's stack size (1 = full, used while sending it home)
     */
    public record Pose(double rings, double glow, double flare, double flash, double bob, double pull, double swell, boolean puff,
                       double here, double hereSpin, double there, double thereSpin,
                       double swirlHere, double windHere, double swirlThere, double windThere, double stack) {}

    public static Pose at(Mode m, double t) {
        return switch (m) {
            case FIRST -> first(t);
            case REPEAT -> repeat(t);
            case SEND -> send(t);
            default -> idle(t);
        };
    }

    public static Pose idle(double t) {
        return new Pose(1, 0.25, 1, 0, 0.4 * Math.sin(t * 0.15), 0, 1, false, 0, 0, 0, 0, 0, 0, 0, 0, 1);
    }

    static double firstSpeed(double u) {
        if (u < 8) return 1 - 0.8 * Math.sin(Math.PI * seg(u, 0, 8));
        if (u < 30) return lerp(1, 14, Math.pow(ease(seg(u, 8, 30)), 1.5));
        if (u < 34) return 14;
        if (u < 48) return lerp(14, 0.6, easeOutBack(seg(u, 34, 48), 0.8));
        return lerp(0.6, 1, seg(u, 48, 64));
    }

    static Pose first(double t) {
        double glow = t < 34 ? lerp(0.25, 1, ease(seg(t, 8, 30))) : lerp(1, 0.25, ease(seg(t, 34, 48)));
        double flare = t >= 30 && t < 34 ? 1 + 0.35 * Math.sin(Math.PI * seg(t, 30, 34)) : 1;
        double flash = t >= 30 && t < 36 ? Math.sin(Math.PI * seg(t, 30, 36)) : 0;
        double pull = t < 30 ? Math.pow(ease(seg(t, 8, 30)), 1.3) : 0;
        double here = t >= 31 && t < 46 ? 1 - ease(seg(t, 38, 46)) : 0;
        double hereSpin = 40 * (t - 31) + 400 * Math.pow(ease(seg(t, 36, 46)), 2);
        double there = t >= 50 ? easeOutBack(seg(t, 50, 58), 1.2) : 0;
        double sh = t >= 32 && t < 52 ? ease(seg(t, 32, 38)) * (1 - ease(seg(t, 46, 52))) : 0;
        double st = t >= 44 && t < 70 ? ease(seg(t, 44, 50)) * (1 - ease(seg(t, 56, 70))) : 0;
        return new Pose(firstSpeed(t), glow, flare, flash, 0.4 * Math.sin(t * 0.15), pull, 1 + 0.03 * Math.sin(Math.PI * seg(t, 0, 8)),
                (t >= 30 && t < 31) || t < 1, here, hereSpin, there, t >= 50 ? 25 * (t - 50) : 0,
                sh, ease(seg(t, 32, 46)), st, 1 - ease(seg(t, 44, 58)), 1);
    }

    static Pose repeat(double t) {
        double flash = t >= 8 && t < 11 ? Math.sin(Math.PI * seg(t, 8, 11)) : 0;
        double flare = t >= 8 && t < 11 ? 1 + 0.25 * Math.sin(Math.PI * seg(t, 8, 11)) : 1;
        double pull = t < 8 ? ease(seg(t, 0, 8)) : 0;
        double here = t >= 8 && t < 13 ? 1 - ease(seg(t, 10, 13)) : 0;
        double there = t >= 14 ? easeOutBack(seg(t, 14, 18), 1.2) : 0;
        double sh = t >= 9 && t < 15 ? ease(seg(t, 9, 11)) * (1 - ease(seg(t, 13, 15))) : 0;
        double st = t >= 12 && t < 20 ? ease(seg(t, 12, 14)) * (1 - ease(seg(t, 16, 20))) : 0;
        return new Pose(10, 0.9, flare, flash, 0.4 * Math.sin(t * 0.15), pull, 1, t >= 8 && t < 9,
                here, 60 * (t - 8), there, t >= 14 ? 25 * (t - 14) : 0, sh, ease(seg(t, 9, 13)), st, 1 - ease(seg(t, 12, 18)), 1);
    }

    static Pose send(double t) {
        double rings = lerp(10, 1, easeOutBack(seg(t, 0, 20), 0.8));
        double glow = lerp(0.9, 0.25, ease(seg(t, 0, 20)));
        double st = ease(seg(t, 0, 6)) * (1 - ease(seg(t, 22, 30)));
        double stack = 1 - ease(seg(t, 4, 22));
        return new Pose(rings, glow, 1, 0, 0.4 * Math.sin(t * 0.15), 0, 1, false, 0, 0, 0, 0, 0, 0, st, ease(seg(t, 4, 22)), stack);
    }

    static double ease(double t) { t = clamp(t); return t * t * (3 - 2 * t); }
    static double easeOutBack(double t, double k) { t = clamp(t) - 1; return 1 + t * t * ((k + 1) * t + k); }
    static double seg(double t, double a, double b) { return clamp((t - a) / (b - a)); }
    static double lerp(double a, double b, double k) { return a + (b - a) * k; }
    static double clamp(double t) { return Math.min(1, Math.max(0, t)); }
}
