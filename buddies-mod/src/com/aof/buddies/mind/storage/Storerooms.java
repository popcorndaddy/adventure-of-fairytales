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

    public static final class Room {
        final int id;
        String name;
        final List<Box> boxes = new ArrayList<>();
        Room(int id, String name) { this.id = id; this.name = name; }
        public int id() { return id; }
        public String name() { return name; }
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
        if (target == null) { target = new Room(next, "Storeroom " + next); next++; rooms.put(target.id, target); }
        target.boxes.add(b);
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
            rs.add(new Tree().put("id", r.id).put("name", r.name).putList("boxes", bs));
        }
        List<Tree> ms = new ArrayList<>();
        for (long m : marked) ms.add(new Tree().put("p", m));
        return new Tree().put("next", next).putList("rooms", rs).putList("marked", ms);
    }

    public static Storerooms load(Tree t) {
        Storerooms s = new Storerooms();
        s.next = Math.max(1, t.i("next", 1));
        for (Tree rt : t.list("rooms")) {
            Room r = new Room(rt.i("id", s.next), rt.s("name", "Storeroom"));
            for (Tree bt : rt.list("boxes")) r.boxes.add(Box.load(bt));
            if (!r.boxes.isEmpty()) { s.rooms.put(r.id, r); s.next = Math.max(s.next, r.id + 1); }
        }
        for (Tree mt : t.list("marked")) s.marked.add(mt.l("p", 0));
        return s;
    }
}
