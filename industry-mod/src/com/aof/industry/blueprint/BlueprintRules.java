package com.aof.industry.blueprint;

/**
 * The Blueprint arithmetic, with no Minecraft in it so the bench tests can run it (tools/bench/javatest/BlueprintTest.java):
 * the run-length cells, quarter turns, where a Stake puts the building, and the Quill's box.
 *
 * <p>Cells are numbered x fastest, then z, then y. A cell holds the palette index + 1, or 0 for "leave it as it is".
 * Turns are quarter turns clockwise seen from above, the same as Minecraft's Rotation (CLOCKWISE_90 takes (x, z) to (-z, x)).
 */
public final class BlueprintRules {
    private BlueprintRules() {}

    /** Runs of [value, count] into one value per cell. */
    public static int[] decode(int[] runs, int cells) {
        int[] out = new int[cells]; int at = 0;
        for (int i = 0; i + 1 < runs.length && at < cells; i += 2)
            for (int n = 0; n < runs[i + 1] && at < cells; n++) out[at++] = runs[i];
        return out;
    }
    /** One value per cell into runs of [value, count]. */
    public static int[] encode(int[] cells) {
        int[] tmp = new int[cells.length * 2]; int n = 0;
        for (int v : cells) {
            if (n > 0 && tmp[n - 2] == v) tmp[n - 1]++;
            else { tmp[n++] = v; tmp[n++] = 1; }
        }
        return java.util.Arrays.copyOf(tmp, n);
    }
    /** The runs as varints, deflated (owner, 26 Dec: boxes up to 100 blocks each way; a plain int list could grow past what an
     *  item may carry). */
    public static byte[] pack(int[] runs) {
        var raw = new java.io.ByteArrayOutputStream();
        for (int v : runs) { int x = v; while ((x & ~0x7F) != 0) { raw.write((x & 0x7F) | 0x80); x >>>= 7; } raw.write(x); }
        var out = new java.io.ByteArrayOutputStream();
        try (var z = new java.util.zip.DeflaterOutputStream(out, new java.util.zip.Deflater(java.util.zip.Deflater.BEST_COMPRESSION))) { raw.writeTo(z); }
        catch (java.io.IOException e) { throw new IllegalStateException(e); }
        return out.toByteArray();
    }
    public static int[] unpack(byte[] packed) {
        byte[] raw;
        try (var z = new java.util.zip.InflaterInputStream(new java.io.ByteArrayInputStream(packed))) { raw = z.readNBytes(64 << 20); }
        catch (java.io.IOException e) { return new int[0]; }
        int[] tmp = new int[raw.length]; int n = 0;
        for (int i = 0; i < raw.length; ) {
            int v = 0, shift = 0, b;
            do { b = raw[i++] & 0xFF; v |= (b & 0x7F) << shift; shift += 7; } while ((b & 0x80) != 0 && i < raw.length && shift < 35);
            tmp[n++] = v;
        }
        return java.util.Arrays.copyOf(tmp, n);
    }
    public static int index(int x, int y, int z, int sx, int sz) { return x + sx * (z + sz * y); }

    /** The size after {@code q} quarter turns: x and z swap on odd turns. */
    public static int[] turnedSize(int sx, int sy, int sz, int q) { return (q & 1) == 0 ? new int[]{sx, sy, sz} : new int[]{sz, sy, sx}; }
    /** Where cell (x, z) of a box sx by sz lands after {@code q} quarter turns, inside the turned box. */
    public static int[] turn(int x, int z, int sx, int sz, int q) {
        return switch (q & 3) {
            case 1 -> new int[]{sz - 1 - z, x};
            case 2 -> new int[]{sx - 1 - x, sz - 1 - z};
            case 3 -> new int[]{z, sx - 1 - x};
            default -> new int[]{x, z};
        };
    }

    /**
     * The low corner of the building for a Stake at (x, y, z), looked at from {@code facing} (0 south, 1 west, 2 north, 3 east, as
     * Minecraft's horizontal directions): the building starts one block in front of the Stake, centred across, and
     * {@code ground} layers of it (cellars, the Dock's basin) sit below the Stake.
     */
    public static int[] corner(int x, int y, int z, int facing, int w, int d, int ground) {
        int cy = y - ground;
        return switch (facing & 3) {
            case 0 -> new int[]{x - w / 2, cy, z + 1};          // south
            case 1 -> new int[]{x - w, cy, z - d / 2};          // west
            case 2 -> new int[]{x - w / 2, cy, z - d};          // north
            default -> new int[]{x + 1, cy, z - d / 2};         // east
        };
    }

    /** The Quill's box from two corners, or null when a side is longer than {@code most}. Returns {x0, y0, z0, sx, sy, sz}. */
    public static int[] box(int[] a, int[] b, int most) {
        int x0 = Math.min(a[0], b[0]), y0 = Math.min(a[1], b[1]), z0 = Math.min(a[2], b[2]);
        int sx = Math.abs(a[0] - b[0]) + 1, sy = Math.abs(a[1] - b[1]) + 1, sz = Math.abs(a[2] - b[2]) + 1;
        if (sx > most || sy > most || sz > most) return null;
        return new int[]{x0, y0, z0, sx, sy, sz};
    }

    /** How many cells hold something (not 0). */
    public static int filled(int[] cells) { int n = 0; for (int v : cells) if (v != 0) n++; return n; }
}
