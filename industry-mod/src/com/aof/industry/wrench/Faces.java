package com.aof.industry.wrench;

/** The six faces of one block (indexed like Minecraft's Direction: down, up, north, south, west, east), saved as one int. */
public final class Faces {
    private final FaceMode[] modes = new FaceMode[6];

    public Faces() { java.util.Arrays.fill(modes, FaceMode.BOTH); }

    public FaceMode get(int face) { return modes[face]; }
    public void set(int face, FaceMode m) { modes[face] = m; }
    /** Moves one face to its next mode and returns the new one. */
    public FaceMode cycle(int face) { return modes[face] = modes[face].next(); }
    /** True when every face is Both, the way every block starts. */
    public boolean plain() { for (FaceMode m : modes) if (m != FaceMode.BOTH) return false; return true; }

    /** Two bits a face; all Both is 0, so blocks from before the wrench load as Both. */
    public int pack() { int p = 0; for (int i = 0; i < 6; i++) p |= modes[i].ordinal() << (2 * i); return p; }
    public static Faces unpack(int p) {
        Faces f = new Faces();
        for (int i = 0; i < 6; i++) f.modes[i] = FaceMode.values()[(p >> (2 * i)) & 3];
        return f;
    }
}
