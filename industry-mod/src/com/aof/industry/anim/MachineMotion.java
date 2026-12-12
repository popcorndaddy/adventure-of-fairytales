package com.aof.industry.anim;

/**
 * One machine's motion on the client (Phase 1 Task 3): its state clock, its flywheel and, for the press, where in the
 * stroke the ram is. Pure Java, so it is unit-tested without Minecraft; the block entity feeds it once per client tick
 * and the renderer reads it with the frame's partial tick.
 */
public final class MachineMotion {
    /** Flywheel top speed in degrees per tick (one turn every 3 s). */
    public static final double FLYWHEEL_SPEED = 6;

    public final StateClock clock = new StateClock();
    public final Flywheel flywheel = new Flywheel();
    private double stroke = PressStroke.LENGTH, prevStroke = PressStroke.LENGTH;
    private boolean struck, known;

    /** A state change from the server. The first one snaps (chunk load, join), later ones cross-fade. */
    public void onState(AnimState s, long start) {
        if (!known) { clock.snap(s, start); known = true; } else clock.set(s, start);
    }

    /**
     * Press tick. {@code working}: a recipe is running; {@code progress} 0..1; {@code cycleTicks} the recipe's length in
     * world ticks after upgrades. Returns true on the tick the ram hits the bed (fire the impact once, here).
     */
    public boolean tickPress(boolean working, double progress, double cycleTicks) {
        prevStroke = stroke;
        if (working && cycleTicks > 0) {
            stroke = PressStroke.strokeTick(progress, cycleTicks, !struck);
        } else {
            stroke = Math.min(PressStroke.LENGTH, stroke + 1);     // let a stroke in progress finish, never snap
            if (stroke >= PressStroke.LENGTH) struck = false;
        }
        boolean hit = PressStroke.impactBetween(prevStroke, stroke);
        if (hit) struck = true;
        flywheel.tick(working || clock.state().busy(), FLYWHEEL_SPEED);
        if (hit) flywheel.stutter();
        return hit;
    }

    /** Tick for machines with only a wheel (the smelter's gear). */
    public void tickWheel(boolean driven) { flywheel.tick(driven, FLYWHEEL_SPEED / 2); }

    /** Stroke ticks for this frame, smooth between ticks; a new cycle's jump back is not interpolated across. */
    public double stroke(float partial) {
        if (stroke < prevStroke) return stroke;
        return Ease.lerp(prevStroke, stroke, partial);
    }

    /** Ram travel below rest in pixels for this frame ({@code travel} = distance to the bed). */
    public double ram(float partial, double travel) { return PressStroke.ram(stroke(partial), travel); }

    /** Frame shake in pixels during the impact hold. */
    public double shake(float partial) { return PressStroke.shake(stroke(partial)); }

    /** True while the ram is on the item (the item is drawn flattened). */
    public boolean pressing(float partial) {
        double s = stroke(partial);
        return s >= PressStroke.STRIKE_END && s < PressStroke.HOLD_END;
    }
}
