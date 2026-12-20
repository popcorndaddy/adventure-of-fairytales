package com.aof.industry.power;

import net.minecraft.world.inventory.ContainerData;

/**
 * A machine's fuel at a glance (owner, 20 Dec: "how much is in there and how much is being used"). Fuel is counted in ticks of
 * burning, the way a furnace counts it: a piece of coal is 1,600.
 * @param left everything in it, the piece burning now and what's in the slot; @param full the same with a full stack
 * @param perSecond what it burns now; @param each what one finished item takes (0 when there's nothing to make)
 */
public record PowerReading(double left, double full, double perSecond, double each, State state) {
    public enum State {
        /** nothing to do */ IDLE, /** work, but no fuel */ EMPTY, /** on its own fire */ BURNING, /** by an Ember Boiler */ HEATED, /** by a crank, wheel, engine or shaft */ TURNED;
        public String key() { return "gui.aof_industry.power." + name().toLowerCase(java.util.Locale.ROOT); }
    }
    /** Something with a reading. */
    public interface Source { PowerReading power(); }

    /** How many more it can make with the fuel it has; -1 when there's nothing to make. */
    public int makes() { return each <= 0 ? -1 : (int) (left / each + 1e-6); }

    // ---- to the screen: menus send 16 bits at a time
    public static final int SIZE = 7;
    public static ContainerData send(Source s) {
        return new ContainerData() {
            private PowerReading r; private int[] v = new int[SIZE];
            @Override public int get(int i) {
                if (i == 0 || r == null) { r = s.power(); v = r.pack(); }
                return v[i];
            }
            @Override public void set(int i, int n) {}
            @Override public int getCount() { return SIZE; }
        };
    }
    public int[] pack() {
        int l = (int) Math.min(Integer.MAX_VALUE, Math.round(left)), e = (int) Math.min(Integer.MAX_VALUE, Math.round(each * 10));
        return new int[]{l & 0xFFFF, l >>> 16, (int) Math.min(32767, Math.round(perSecond * 10)), e & 0xFFFF, e >>> 16, full <= 0 ? 0 : (int) Math.min(1000, Math.ceil(1000 * left / full)), state.ordinal()};
    }
    public static PowerReading read(ContainerData d) {
        double left = (d.get(0) & 0xFFFF) | (long) (d.get(1) & 0xFFFF) << 16, share = d.get(5) / 1000.0;
        return new PowerReading(left, share <= 0 ? 0 : left / share, d.get(2) / 10.0, ((d.get(3) & 0xFFFF) | (long) (d.get(4) & 0xFFFF) << 16) / 10.0, State.values()[Math.floorMod(d.get(6), State.values().length)]);
    }

    /** 12,800 as it is; 384k and 1.5M when there's no room for more. */
    public static String number(double v) {
        if (v >= 999_950) return trim(v / 1e6) + "M";
        if (v >= 100_000) return Math.round(v / 1e3) + "k";
        if (v > 0 && v < 100 && Math.abs(v - Math.rint(v)) > 0.05) return trim(v);
        return String.format(java.util.Locale.ROOT, "%,d", Math.round(v));
    }
    private static String trim(double v) { String s = String.format(java.util.Locale.ROOT, "%.1f", v); return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s; }
}
