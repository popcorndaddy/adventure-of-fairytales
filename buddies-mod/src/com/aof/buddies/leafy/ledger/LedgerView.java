package com.aof.buddies.leafy.ledger;

import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;

/** What the Storage Ledger shows: a snapshot the server sends each time the ledger opens or something changes. */
public final class LedgerView {
    /** {@code purpose} is plain words ("Building", "Logs"), null if none; boxes are {x1,y1,z1,x2,y2,z2}. */
    public record Room(int id, String name, String purpose, String overflow, String network, int chests, List<int[]> boxes) {}
    /** tone: 0 set by the player (ledger or item frame), 1 what it mostly holds, 2 the overflow chest, 3 empty. */
    public record Chest(int room, long pos, String name, String what, int tone, boolean marked) {}
    /** key is the rule's key ("item:minecraft:bread"); scope is "room:<id>", "loose" or "world". */
    public record Lesson(String scope, String key, String what, String to, String why) {}

    public final List<Room> rooms = new ArrayList<>();
    public final List<Chest> chests = new ArrayList<>();
    public final List<Lesson> lessons = new ArrayList<>();
    public final List<String> networks = new ArrayList<>();
    /** The room new staff boxes join (-1: whichever they touch). */
    public int drawInto = -1;
    /** The item in the player's hand, for "one item" purposes (empty id if none). */
    public String heldId = "", heldName = "";

    public void write(FriendlyByteBuf b) {
        b.writeVarInt(rooms.size());
        for (Room r : rooms) {
            b.writeVarInt(r.id); b.writeUtf(r.name, 64); opt(b, r.purpose); opt(b, r.overflow); opt(b, r.network); b.writeVarInt(r.chests);
            b.writeVarInt(r.boxes.size()); for (int[] x : r.boxes) for (int v : x) b.writeInt(v);
        }
        b.writeVarInt(chests.size());
        for (Chest c : chests) { b.writeVarInt(c.room); b.writeLong(c.pos); b.writeUtf(c.name, 64); b.writeUtf(c.what, 64); b.writeByte(c.tone); b.writeBoolean(c.marked); }
        b.writeVarInt(lessons.size());
        for (Lesson l : lessons) { b.writeUtf(l.scope, 32); b.writeUtf(l.key, 256); b.writeUtf(l.what, 64); b.writeUtf(l.to, 64); b.writeUtf(l.why, 64); }
        b.writeVarInt(networks.size()); for (String n : networks) b.writeUtf(n, 64);
        b.writeVarInt(drawInto + 1); b.writeUtf(heldId, 256); b.writeUtf(heldName, 64);
    }

    public static LedgerView read(FriendlyByteBuf b) {
        LedgerView v = new LedgerView();
        for (int n = b.readVarInt(); n > 0; n--) {
            int id = b.readVarInt(); String name = b.readUtf(64), purpose = optRead(b), overflow = optRead(b), network = optRead(b); int chests = b.readVarInt();
            List<int[]> boxes = new ArrayList<>();
            for (int k = b.readVarInt(); k > 0; k--) boxes.add(new int[]{b.readInt(), b.readInt(), b.readInt(), b.readInt(), b.readInt(), b.readInt()});
            v.rooms.add(new Room(id, name, purpose, overflow, network, chests, boxes));
        }
        for (int n = b.readVarInt(); n > 0; n--) v.chests.add(new Chest(b.readVarInt(), b.readLong(), b.readUtf(64), b.readUtf(64), b.readByte(), b.readBoolean()));
        for (int n = b.readVarInt(); n > 0; n--) v.lessons.add(new Lesson(b.readUtf(32), b.readUtf(256), b.readUtf(64), b.readUtf(64), b.readUtf(64)));
        for (int n = b.readVarInt(); n > 0; n--) v.networks.add(b.readUtf(64));
        v.drawInto = b.readVarInt() - 1; v.heldId = b.readUtf(256); v.heldName = b.readUtf(64);
        return v;
    }

    private static void opt(FriendlyByteBuf b, String s) { b.writeBoolean(s != null); if (s != null) b.writeUtf(s, 64); }
    private static String optRead(FriendlyByteBuf b) { return b.readBoolean() ? b.readUtf(64) : null; }

    public List<Chest> chestsIn(int room) { List<Chest> o = new ArrayList<>(); for (Chest c : chests) if (c.room == room) o.add(c); return o; }
    public List<Lesson> lessonsIn(String scope) { List<Lesson> o = new ArrayList<>(); for (Lesson l : lessons) if (l.scope.equals(scope)) o.add(l); return o; }
    public Room room(int id) { for (Room r : rooms) if (r.id == id) return r; return null; }
}
