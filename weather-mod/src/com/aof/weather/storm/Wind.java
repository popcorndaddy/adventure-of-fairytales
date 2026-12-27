package com.aof.weather.storm;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;

/**
 * The living wind: a direction that wanders slowly and a strength (0 calm .. 1 gale) that drifts toward a target the
 * season sets, with gusts on top. Ticked once a second on the server; clients ease toward what they're sent.
 */
public final class Wind {
    /** Radians, the direction the wind blows TOWARD (0 = +x, east; pi/2 = +z, south). */
    public float angle;
    public float strength = .25f;
    /** 0..1, a gust on top of the strength; rises fast, falls slowly. */
    public float gust;
    private float target = .25f, turn;

    /** One second of change. {@code base} is the season's calm strength; {@code rnd} gives values in [0, 1). */
    public void step(float base, java.util.function.DoubleSupplier rnd) {
        turn = Mth.clamp(turn + (float) (rnd.getAsDouble() - .5) * .004f, -.006f, .006f);      // a slow, smooth wander
        angle = Mth.wrapDegrees((angle + turn) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD;
        if (rnd.getAsDouble() < 1 / 90.0) target = Mth.clamp(base + (float) (rnd.getAsDouble() - .5) * .25f, .05f, .7f);
        strength += (target - strength) * .02f;
        if (gust < .05f && rnd.getAsDouble() < strength * .05) gust = .4f + (float) rnd.getAsDouble() * .5f;
        else gust = Math.max(0, gust - .08f);
    }
    /** Strength felt now, gust included, 0..1. */
    public float felt() { return Mth.clamp(strength + gust * strength * .8f, 0, 1); }
    public float dx() { return Mth.cos(angle); }
    public float dz() { return Mth.sin(angle); }

    public CompoundTag save() { CompoundTag t = new CompoundTag(); t.putFloat("Angle", angle); t.putFloat("Strength", strength); t.putFloat("Target", target); return t; }
    public void load(CompoundTag t) { angle = t.getFloat("Angle"); strength = t.getFloat("Strength"); target = t.contains("Target") ? t.getFloat("Target") : strength; }

    /** The calm strength each sub-season brings (early spring .. late winter): autumn windiest, summer stillest. */
    public static float seasonBase(int sub) {
        float[] b = {.32f, .3f, .27f, .22f, .2f, .22f, .32f, .38f, .4f, .34f, .3f, .3f};
        return b[Math.floorMod(sub, 12)];
    }
}
