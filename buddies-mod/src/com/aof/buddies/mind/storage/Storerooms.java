package com.aof.buddies.mind.storage;

import com.aof.buddies.mind.Tree;

import java.util.*;

/**
 * The storerooms and marked chests of one dimension, shared by every player in the world (owner, 13 Dec: nothing is
 * "my storage room"). A storeroom is drawn by hand as one or more boxes joined together, so it can take any shape: an
 * L-shaped room, or a room plus the stairwell down to it. Rooms never overlap, so one can't spill into another.
 * Chests are marked one by one; a marked chest is storage everyone's Leafies may use.
 */
public final class Storerooms {
    /** The longest side a single box may have (a room can be bigger by joining boxes). */
    public static final int MAX_SIDE = 64;

    /** An axis-aligned box of blocks, corners included. */
    public record Box(int x1, int y1, int z1, int x2, int y2, int z2) {
        public static Box of(int ax, int ay, int az, int bx, int by, int bz) {
            return new Box(Math.min(ax, bx), Math.min(ay, by), Math.min(az, bz), Math.max(ax, bx), Math.max(ay, by), Math.max(az, bz));
        }
        public boolean contains(int x, int y, int z) { return x >= x1 && x <= x2 && y >= y1 && y <= y2 && z >= z1 && z <= z2; }
        public boolean overlaps(Box o) { return x1 <= o.x2 && o.x1 <= x2 && y1 <= o.y2 && o.y1 <= y2 && z1 <= o.z2 && o.z1 <= z2; }
        /** Overlapping, or sharing a face (directly next to each other with nothing between). */
        public boolean touches(Box o) {
            return x1 <= o.x2 + 1 && o.x1 <= x2 + 1 && y1 <= o.y2 + 1 && o.y1 <= y2 + 1 && z1 <= o.z2 + 1 && o.z1 <= z2 + 1
                    && (overlaps(o) || faceAdjacent(o));
        }
        private boolean faceAdjacent(Box o) {
            boolean ox = x1 <= o.x2 && o.x1 <= x2, oy = y1 <= o.y2 && o.y1 <= y2, oz = z1 <= o.z2 && o.z1 <= z2;
            boolean tx = x2 + 1 == o.x1 || o.x2 + 1 == x1, ty = y2 + 1 == o.y1 || o.y2 + 1 == y1, tz = z2 + 1 == o.z1 || o.z2 + 1 == z1;
            return (tx && oy && oz) || (ty && ox && oz) || (tz && ox && oy);
        }
        Tree save() { return new Tree().put("x1", x1).put("y1", y1).put("z1", z1).put("x2", x2).put("y2", y2).put("z2", z2); }
        static Box load(Tree t) { return new Box(t.i("x1", 0), t.i("y1", 0), t.i("z1", 0), t.i("x2", 0), t.i("y2", 0), t.i("z2", 0)); }
    }

    /**
     * What a room or chest is for (the ledger's Purpose page): a kind of thing (a sorting category), things of one
     * shape (an item tag: all logs, all ingots), or one item.
     */
    public record Purpose(String kind, String value) {
        public static Purpose category(String c) { return new Purpose("category", c); }
        public static Purpose shape(String tag) { return new Purpose("shape", tag); }
        public static Purpose item(String id) { return new Purpose("item", id); }
        public boolean isCategory() { return kind.equals("category"); }
        public boolean isShape() { return kind.equals("shape"); }
        public boolean isItem() { return kind.equals("item"); }
        /** In plain words for the ledger: "Building", "Logs", "Iron bars". */
        public String describe() {
            String v = value.substring(value.indexOf(':') + 1);
            v = v.substring(v.lastIndexOf('/') + 1).replace('_', ' ');
            return v.isEmpty() ? v : Character.toUpperCase(v.charAt(0)) + v.substring(1);
        }
        Tree save() { return new Tree().put("kind", kind).put("value", value); }
        static Purpose load(Tree t) { return t.has("kind") ? new Purpose(t.s("kind", "category"), t.s("value", "misc")) : null; }
    }

    /** Rooms closer than this (gap between their boxes, in blocks) join one network on their own. */
    public static final int NETWORK_GAP = 32;

    public static final class Room {
        final int id;
        String name;
        final List<Box> boxes = new ArrayList<>();
        Purpose purpose;
        Long overflow;
        String network;
        Room(int id, String name) { this.id = id; this.name = name; }
        public int id() { return id; }
        public String name() { return name; }
        public Purpose purpose() { return purpose; }
        public Long overflow() { return overflow; }
        public String network() { return network; }
        public List<Box> boxes() { return Collections.unmodifiableList(boxes); }
        public boolean contains(int x, int y, int z) { for (Box b : boxes) if (b.contains(x, y, z)) return true; return false; }
        @Override public String toString() { return id + ":" + name + boxes; }
    }

    private final Map<Integer, Room> rooms = new LinkedHashMap<>();
    private final Set<Long> marked = new HashSet<>();
    private int next = 1;

    public Room room(int id) { return rooms.get(id); }
    public Collection<Room> rooms() { return Collections.unmodifiableCollection(rooms.values()); }

    /** The room a block is in, or null. */
    public Integer roomAt(int x, int y, int z) {
        for (Room r : rooms.values()) if (r.contains(x, y, z)) return r.id;
        return null;
    }

    /**
     * Adds a box. With {@code into} it joins that room; otherwise it joins the room it touches, or starts a new one.
     * Returns the room's id, or -1 if refused: a side longer than MAX_SIDE, overlapping another room, touching two
     * different rooms with none chosen, or {@code into} unknown.
     */
    public int addBox(int ax, int ay, int az, int bx, int by, int bz, Integer into) {
        Box b = Box.of(ax, ay, az, bx, by, bz);
        if (b.x2 - b.x1 >= MAX_SIDE || b.y2 - b.y1 >= MAX_SIDE || b.z2 - b.z1 >= MAX_SIDE) return -1;
        if (into != null && !rooms.containsKey(into)) return -1;
        Integer touched = null;
        for (Room r : rooms.values())
            for (Box o : r.boxes) {
                if (into != null) { if (r.id != into && o.overlaps(b)) return -1; continue; }
                if (o.touches(b)) {
                    if (touched != null && touched != r.id) return -1;     // between two rooms: choose one in the ledger
                    touched = r.id;
                }
            }
        Room target = into != null ? rooms.get(into) : touched != null ? rooms.get(touched) : null;
        boolean fresh = target == null;
        if (fresh) { target = new Room(next, "Storeroom " + next); next++; rooms.put(target.id, target); }
        target.boxes.add(b);
        if (fresh) autoNetwork(target);
        return target.id;
    }

    /** Removes one box (by its place in the room's list); a room left with no boxes is removed. */
    public boolean removeBox(int room, int index) {
        Room r = rooms.get(room);
        if (r == null || index < 0 || index >= r.boxes.size()) return false;
        r.boxes.remove(index);
        if (r.boxes.isEmpty()) rooms.remove(room);
        return true;
    }

    public boolean removeRoom(int room) { return rooms.remove(room) != null; }

    public boolean rename(int room, String name) {
        Room r = rooms.get(room);
        if (r == null || name == null || name.isBlank()) return false;
        r.name = name.strip();
        return true;
    }

    /** Moves every box of {@code from} into {@code into}; {@code from} is gone afterwards. */
    public boolean merge(int from, int into) {
        Room a = rooms.get(from), b = rooms.get(into);
        if (a == null || b == null || a == b) return false;
        b.boxes.addAll(a.boxes);
        if (b.purpose == null) b.purpose = a.purpose;
        if (b.overflow == null) b.overflow = a.overflow;
        if (b.network == null) b.network = a.network;
        rooms.remove(from);
        return true;
    }

    /**
     * The outer edges of a room's joined boxes, as one shape: {x1,y1,z1,x2,y2,z2} segments on block corners (a box
     * x1..x2 covers corners x1..x2+1). Seams where boxes meet aren't edges, and straight runs come as one segment.
     */
    public static List<int[]> outline(List<Box> boxes) {
        List<int[]> out = new ArrayList<>();
        if (boxes.isEmpty()) return out;
        int[] xs = cuts(boxes, 0), ys = cuts(boxes, 1), zs = cuts(boxes, 2);
        int nx = xs.length - 1, ny = ys.length - 1, nz = zs.length - 1;
        boolean[][][] in = new boolean[nx][ny][nz];
        for (int i = 0; i < nx; i++) for (int j = 0; j < ny; j++) for (int k = 0; k < nz; k++)
            for (Box b : boxes) if (b.contains(xs[i], ys[j], zs[k])) { in[i][j][k] = true; break; }
        // edges along x, then y, then z: the four cells around a grid line decide whether it is a corner
        for (int axis = 0; axis < 3; axis++) {
            int n0 = axis == 0 ? nx : axis == 1 ? ny : nz;
            int na = axis == 0 ? ny : nx, nb = axis == 2 ? ny : nz;
            for (int a = 0; a <= na; a++) for (int b = 0; b <= nb; b++) {
                int start = -1;
                for (int t = 0; t <= n0; t++) {
                    boolean edge = t < n0 && corner(in, axis, t, a, b, nx, ny, nz);
                    if (edge && start < 0) start = t;
                    if (!edge && start >= 0) { out.add(segment(axis, start, t, a, b, xs, ys, zs)); start = -1; }
                }
            }
        }
        return out;
    }

    private static int[] cuts(List<Box> boxes, int axis) {
        TreeSet<Integer> c = new TreeSet<>();
        for (Box b : boxes) {
            c.add(axis == 0 ? b.x1 : axis == 1 ? b.y1 : b.z1);
            c.add((axis == 0 ? b.x2 : axis == 1 ? b.y2 : b.z2) + 1);
        }
        return c.stream().mapToInt(Integer::intValue).toArray();
    }

    /** Is the grid line at (a, b) across cell t of this axis a visible edge? */
    private static boolean corner(boolean[][][] in, int axis, int t, int a, int b, int nx, int ny, int nz) {
        boolean[] c = new boolean[4];
        int[][] off = {{-1, -1}, {0, -1}, {-1, 0}, {0, 0}};
        for (int q = 0; q < 4; q++) {
            int u = a + off[q][0], v = b + off[q][1];
            int x, y, z;
            if (axis == 0) { x = t; y = u; z = v; } else if (axis == 1) { x = u; y = t; z = v; } else { x = u; y = v; z = t; }
            c[q] = x >= 0 && y >= 0 && z >= 0 && x < nx && y < ny && z < nz && in[x][y][z];
        }
        int n = (c[0] ? 1 : 0) + (c[1] ? 1 : 0) + (c[2] ? 1 : 0) + (c[3] ? 1 : 0);
        return n == 1 || n == 3 || (n == 2 && c[0] == c[3]);           // two filled cells diagonally is a corner too
    }

    private static int[] segment(int axis, int t0, int t1, int a, int b, int[] xs, int[] ys, int[] zs) {
        return switch (axis) {
            case 0 -> new int[]{xs[t0], ys[a], zs[b], xs[t1], ys[a], zs[b]};
            case 1 -> new int[]{xs[a], ys[t0], zs[b], xs[a], ys[t1], zs[b]};
            default -> new int[]{xs[a], ys[b], zs[t0], xs[a], ys[b], zs[t1]};
        };
    }

    // ------------------------------------------------------------------ purposes, overflow, chest names
    public boolean setPurpose(int room, Purpose p) { Room r = rooms.get(room); if (r == null) return false; r.purpose = p; return true; }
    public boolean setOverflow(int room, Long chest) { Room r = rooms.get(room); if (r == null) return false; r.overflow = chest; return true; }

    private final Map<Long, String> chestNames = new HashMap<>();
    private final Map<Long, Purpose> chestPurposes = new HashMap<>();
    private int nextChest = 1;

    /** A chest's name in the ledger; one it hasn't listed before gets the next number ("Chest 4"), and keeps it. */
    public String chestName(long pos) { return chestNames.computeIfAbsent(pos, k -> "Chest " + nextChest++); }
    public void nameChest(long pos, String name) { if (name != null && !name.isBlank()) chestNames.put(pos, name.strip()); }
    public Purpose chestPurpose(long pos) { return chestPurposes.get(pos); }
    public void setChestPurpose(long pos, Purpose p) { if (p == null) chestPurposes.remove(pos); else chestPurposes.put(pos, p); }
    /** A chest that's gone: forget its name and purpose (and it stops being any room's overflow). */
    public void forgetChest(long pos) {
        chestNames.remove(pos); chestPurposes.remove(pos); marked.remove(pos);
        for (Room r : rooms.values()) if (Long.valueOf(pos).equals(r.overflow)) r.overflow = null;
    }

    // ------------------------------------------------------------------ networks
    public List<Room> networkRooms(String network) {
        List<Room> out = new ArrayList<>();
        if (network != null) for (Room r : rooms.values()) if (network.equals(r.network)) out.add(r);
        return out;
    }
    public SortedSet<String> networks() {
        TreeSet<String> out = new TreeSet<>();
        for (Room r : rooms.values()) if (r.network != null) out.add(r.network);
        return out;
    }
    public boolean setNetwork(int room, String network) {
        Room r = rooms.get(room); if (r == null) return false;
        r.network = network == null || network.isBlank() ? null : network.strip();
        return true;
    }
    public void renameNetwork(String from, String to) {
        if (from == null || to == null || to.isBlank()) return;
        for (Room r : rooms.values()) if (from.equals(r.network)) r.network = to.strip();
    }

    /** A new room joins the network of the nearest room within NETWORK_GAP; two lone rooms that close start one. */
    private void autoNetwork(Room fresh) {
        Room near = null; int best = Integer.MAX_VALUE;
        for (Room r : rooms.values()) {
            if (r == fresh) continue;
            int g = gap(r, fresh);
            if (g <= NETWORK_GAP && g < best) { best = g; near = r; }
        }
        if (near == null) return;
        if (near.network == null) {
            int n = 1;
            while (networks().contains("Network " + n)) n++;
            near.network = "Network " + n;
        }
        fresh.network = near.network;
    }

    private static int gap(Room a, Room b) {
        int best = Integer.MAX_VALUE;
        for (Box x : a.boxes) for (Box y : b.boxes) {
            int dx = Math.max(0, Math.max(x.x1 - y.x2, y.x1 - x.x2) - 1), dy = Math.max(0, Math.max(x.y1 - y.y2, y.y1 - x.y2) - 1),
                dz = Math.max(0, Math.max(x.z1 - y.z2, y.z1 - x.z2) - 1);
            best = Math.min(best, Math.max(dx, Math.max(dy, dz)));
        }
        return best;
    }

    // ------------------------------------------------------------------ marks
    /** Marks a chest, or unmarks it if it was marked. Returns whether it is marked now. */
    public boolean toggleMark(long pos) {
        if (marked.remove(pos)) return false;
        marked.add(pos);
        return true;
    }
    public boolean isMarked(long pos) { return marked.contains(pos); }
    public boolean unmark(long pos) { return marked.remove(pos); }
    public Set<Long> marked() { return Collections.unmodifiableSet(marked); }

    // ------------------------------------------------------------------ save
    public Tree save() {
        List<Tree> rs = new ArrayList<>();
        for (Room r : rooms.values()) {
            List<Tree> bs = new ArrayList<>();
            for (Box b : r.boxes) bs.add(b.save());
            Tree rt = new Tree().put("id", r.id).put("name", r.name).putList("boxes", bs).put("network", r.network);
            if (r.purpose != null) rt.put("purpose", r.purpose.save());
            if (r.overflow != null) rt.put("overflow", (long) r.overflow);
            rs.add(rt);
        }
        List<Tree> ms = new ArrayList<>();
        for (long m : marked) ms.add(new Tree().put("p", m));
        List<Tree> cs = new ArrayList<>();
        Set<Long> chests = new HashSet<>(chestNames.keySet()); chests.addAll(chestPurposes.keySet());
        for (long c : chests) {
            Tree ct = new Tree().put("p", c).put("name", chestNames.get(c));
            if (chestPurposes.get(c) != null) ct.put("purpose", chestPurposes.get(c).save());
            cs.add(ct);
        }
        return new Tree().put("next", next).put("nextChest", nextChest).putList("rooms", rs).putList("marked", ms).putList("chests", cs);
    }

    public static Storerooms load(Tree t) {
        Storerooms s = new Storerooms();
        s.next = Math.max(1, t.i("next", 1));
        for (Tree rt : t.list("rooms")) {
            Room r = new Room(rt.i("id", s.next), rt.s("name", "Storeroom"));
            for (Tree bt : rt.list("boxes")) r.boxes.add(Box.load(bt));
            r.purpose = Purpose.load(rt.t("purpose"));
            r.overflow = rt.has("overflow") ? rt.l("overflow", 0) : null;
            r.network = rt.s("network", null);
            if (!r.boxes.isEmpty()) { s.rooms.put(r.id, r); s.next = Math.max(s.next, r.id + 1); }
        }
        for (Tree mt : t.list("marked")) s.marked.add(mt.l("p", 0));
        s.nextChest = Math.max(1, t.i("nextChest", 1));
        for (Tree ct : t.list("chests")) {
            long c = ct.l("p", 0);
            if (ct.has("name")) s.chestNames.put(c, ct.s("name", "Chest"));
            Purpose p = Purpose.load(ct.t("purpose"));
            if (p != null) s.chestPurposes.put(c, p);
        }
        return s;
    }
}
