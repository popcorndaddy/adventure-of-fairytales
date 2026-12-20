package com.aof.industry.wrench;

/** What one face of our block lets through, set with the Artificer's Wrench. No Minecraft classes, so it's unit-tested. */
public enum FaceMode {
    BOTH(true, true, 0x5FD068), IN(true, false, 0x4C9BE8), OUT(false, true, 0xF0922E), CLOSED(false, false, 0x8C8C8C);

    private final boolean in, out;
    /** The frame colour shown while the wrench is held: green, blue, orange, grey. */
    public final int rgb;

    FaceMode(boolean in, boolean out, int rgb) { this.in = in; this.out = out; this.rgb = rgb; }

    public boolean in() { return in; }
    public boolean out() { return out; }
    /** The next mode on a right-click: Both, In, Out, Closed, then Both again. */
    public FaceMode next() { return values()[(ordinal() + 1) % 4]; }
    public String key() { return name().toLowerCase(java.util.Locale.ROOT); }

    /** Whether items can go from a block through its face {@code from} into a touching block through its face {@code to}. */
    public static boolean flows(FaceMode from, FaceMode to) { return from.out && to.in; }
}
