package com.aof.industry.runecore;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiPredicate;

/**
 * Chapter 12's numbers and motion, kept apart from Minecraft so the bench can check them (owner's picks, 22 Dec: the Armillary look,
 * pylon gems that work like AE2 storage cells, the Core becomes your storage).
 *
 * The awakening, beat by beat (planned under docs/animation-directive.md; frames in tools/industry_art/core/awaken.py). Ticks from
 * the hammer strike, about 6 seconds:
 *    0-4    the strike: the crown flashes, a spark jumps up
 *    2-24   the floor circle lights from the centre outward, fast then slowing
 *   18-32   each pylon in turn (3 ticks apart): its glyphs light, its gem lifts out of the prongs with a small overshoot
 *   28-46   beams reach from the gems toward the centre, accelerating
 *   40-74   the rings lift off the floor, inner first, and tilt into their angles as they rise (eased in and out)
 *   48-70   the great crystal rises out of the crown, spinning up, a little past its height and back
 *   72-84   the meeting: a flash round the crystal, a wave of light runs out across the floor
 *   80-120  settling: the rings ease into their idle speeds, the shards begin to circle
 *
 * Noticing you (owner: "when you get close it points towards you like an enchantment table does"): within NOTICE blocks the rings
 * swing round to face you, nested like an eye, and the crystal points at you; it eases in with a small overshoot over 20 ticks and
 * back out over 28 when you leave.
 */
public final class CoreRules {
    private CoreRules() {}
    public static final int AWAKEN = 120, SETTLE = 80, NOTICE = 8;

    // ---- gems: the Core's storage (AE2 cells: a number of kinds, a total count) ----
    public enum Grade {
        ROUGH(8_000, 0x9A72E0), CUT(32_000, 0x6FB8F0), POLISHED(128_000, 0xE8C860), RADIANT(512_000, 0xE9F4FF);
        public final long defaultCapacity; public final int colour;
        Grade(long cap, int colour) { this.defaultCapacity = cap; this.colour = colour; }
        public String id() { return name().toLowerCase(java.util.Locale.ROOT) + "_gem"; }
    }
    public static final int KINDS = 63;

    /** What one gem holds: kinds (any key the caller compares with {@code same}) and their counts, within a total and a number of kinds. */
    public static final class Ledger<K> {
        public record Entry<K>(K key, long count) {}
        private final List<K> keys = new ArrayList<>(); private final List<Long> counts = new ArrayList<>();
        private final long capacity; private final int kinds; private final BiPredicate<K, K> same;
        public Ledger(long capacity, int kinds, BiPredicate<K, K> same) { this.capacity = capacity; this.kinds = kinds; this.same = same; }
        public long capacity() { return capacity; }
        public int maxKinds() { return kinds; }
        public long total() { long n = 0; for (long c : counts) n += c; return n; }
        public int kinds() { return keys.size(); }
        public List<Entry<K>> entries() { List<Entry<K>> out = new ArrayList<>(); for (int i = 0; i < keys.size(); i++) out.add(new Entry<>(keys.get(i), counts.get(i))); return out; }
        public void load(K key, long count) { if (count > 0) { keys.add(key); counts.add(count); } }
        private int find(K key) { for (int i = 0; i < keys.size(); i++) if (same.test(keys.get(i), key)) return i; return -1; }
        public long count(K key) { int i = find(key); return i < 0 ? 0 : counts.get(i); }
        /** How many of {@code amount} would fit (a new kind needs a free kind slot). */
        public long room(K key, long amount) {
            if (amount <= 0) return 0;
            if (find(key) < 0 && keys.size() >= kinds) return 0;
            return Math.max(0, Math.min(amount, capacity - total()));
        }
        /** Puts up to {@code amount} in; returns how many went in. */
        public long insert(K key, long amount, boolean simulate) {
            long n = room(key, amount);
            if (n > 0 && !simulate) { int i = find(key); if (i < 0) { keys.add(key); counts.add(n); } else counts.set(i, counts.get(i) + n); }
            return n;
        }
        /** Takes up to {@code amount} out; returns how many came out. A kind at 0 frees its slot. */
        public long extract(K key, long amount, boolean simulate) {
            int i = find(key); if (i < 0 || amount <= 0) return 0;
            long n = Math.min(amount, counts.get(i));
            if (!simulate) { if (n == counts.get(i)) { keys.remove(i); counts.remove(i); } else counts.set(i, counts.get(i) - n); }
            return n;
        }
    }

    /** Puts items into several gems: first the gems that already hold that kind, then the others in order; returns how many went in. */
    public static <K> long insertAll(List<Ledger<K>> gems, K key, long amount, boolean simulate) {
        long left = amount;
        for (Ledger<K> g : gems) if (left > 0 && g.count(key) > 0) left -= g.insert(key, left, simulate);
        for (Ledger<K> g : gems) if (left > 0) left -= g.insert(key, left, simulate);
        return amount - left;
    }
    /** Takes items out of several gems, the fullest of that kind last (so small leftovers go first and free their slots). */
    public static <K> long extractAll(List<Ledger<K>> gems, K key, long amount, boolean simulate) {
        List<Ledger<K>> order = new ArrayList<>(gems); order.sort(java.util.Comparator.comparingLong(g -> g.count(key)));
        long left = amount;
        for (Ledger<K> g : order) if (left > 0) left -= g.extract(key, left, simulate);
        return amount - left;
    }

    // ---- range: the Core's own reach, stretched by Wisp Lanterns ----
    /** Whether a point is in range: within {@code core} blocks of the Core, or within {@code lantern} of a lantern that is itself in
     *  range (lanterns chain: one placed inside the range pushes it out around itself). Points are {x, y, z}. */
    public static boolean inRange(int[] p, int[] corePos, int core, List<int[]> lanterns, int lantern) {
        List<int[]> reach = reachingLanterns(corePos, core, lanterns, lantern);
        if (dist2(p, corePos) <= (long) core * core) return true;
        for (int[] l : reach) if (dist2(p, l) <= (long) lantern * lantern) return true;
        return false;
    }
    /** The lanterns that stretch the range: those in the Core's reach, then those in theirs, and so on. */
    public static List<int[]> reachingLanterns(int[] corePos, int core, List<int[]> lanterns, int lantern) {
        List<int[]> in = new ArrayList<>(); boolean[] used = new boolean[lanterns.size()]; boolean grew = true;
        while (grew) {
            grew = false;
            for (int i = 0; i < lanterns.size(); i++) {
                if (used[i]) continue;
                int[] l = lanterns.get(i);
                boolean reached = dist2(l, corePos) <= (long) core * core;
                for (int[] o : in) if (dist2(l, o) <= (long) lantern * lantern) { reached = true; break; }
                if (reached) { used[i] = true; in.add(l); grew = true; }
            }
        }
        return in;
    }
    static long dist2(int[] a, int[] b) { long x = a[0] - b[0], y = a[1] - b[1], z = a[2] - b[2]; return x * x + y * y + z * z; }

    // ---- motion ----
    static double clamp(double k) { return Math.max(0, Math.min(1, k)); }
    public static double smoother(double k) { k = clamp(k); return k * k * k * (k * (k * 6 - 15) + 10); }
    public static double backOut(double k, double s) { k = clamp(k) - 1; return 1 + k * k * ((s + 1) * k + s); }
    static double easeOut(double k) { k = clamp(k); return 1 - (1 - k) * (1 - k) * (1 - k); }
    static double seg(double t, double a, double b) { return clamp((t - a) / (b - a)); }

    /** How far the Core has turned to you: rising to 1 (a little past) over 20 ticks from when you came close, falling over 28 when
     *  you leave. {@code since} is ticks since you came close (or -1), {@code gone} ticks since you left (or -1). */
    public static double attention(double since, double gone, double heldAtLeave) {
        if (since >= 0) return backOut(since / 20, 1.2);
        if (gone >= 0) return heldAtLeave * (1 - smoother(gone / 28));
        return 0;
    }

    /** The awakening, as the renderer needs it, at tick t from the strike (t >= AWAKEN: fully awake). */
    public static double floorReach(double t) { return 58 * easeOut(seg(t, 2, 24)); }
    public static double pylonLift(int i, double t) { return backOut(seg(t, 18 + 3 * i, 30 + 3 * i), 1.6); }
    public static double beamReach(int i, double t) { double k = seg(t, 28 + 3 * i, 42 + 3 * i); return k * k; }
    public static double ringLift(int n, double t) { return smoother(seg(t, 40 + 6 * n, 62 + 6 * n)); }
    public static double ringTilt(int n, double t) { return smoother(seg(t, 46 + 6 * n, 68 + 6 * n)); }
    public static double crystalLift(double t) { return backOut(seg(t, 48, 70), 1.3); }
    public static double flash(double t) { return Math.sin(Math.PI * seg(t, 72, 82)); }
    public static double wave(double t) { return seg(t, 72, 84); }
    public static double settle(double t) { return smoother(seg(t, 72, 110)); }

    /** A ring's turn at time t: idle speed once settled; during the awakening it winds up gently. Degrees. */
    public static double ringTurn(int n, double t, double speed, double phase) {
        if (t >= AWAKEN) return phase + speed * t;
        double s = settle(t);
        return phase + speed * (t - AWAKEN) * s + speed * AWAKEN * s;   // continuous with the idle turn at t = AWAKEN
    }
}
