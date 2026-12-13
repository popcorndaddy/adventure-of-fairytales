package com.aof.buddies.leafy.ledger;

import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;

/** What the Storage Ledger shows (owner approved 13 Dec, dev/storage_ledger): a snapshot sent by the server. */
public final class LedgerView {
    /** tone: 0 set by a player (ledger or item frame), 1 what it mostly holds, 3 empty. */
    public record Chest(long pos, String name, String what, int tone) {}
    /** key is the lesson's key ("item:minecraft:bread"); dest the chest it points at. */
    public record Lesson(String key, String what, long dest, String to) {}

    public final List<Chest> chests = new ArrayList<>();
    public final List<Lesson> lessons = new ArrayList<>();
    /** The item in the player's other hand, for "the item in your hand" (empty id if none). */
    public String heldId = "", heldName = "";

    public void write(FriendlyByteBuf b) {
        b.writeVarInt(chests.size());
        for (Chest c : chests) { b.writeLong(c.pos); b.writeUtf(c.name, 64); b.writeUtf(c.what, 64); b.writeByte(c.tone); }
        b.writeVarInt(lessons.size());
        for (Lesson l : lessons) { b.writeUtf(l.key, 256); b.writeUtf(l.what, 64); b.writeLong(l.dest); b.writeUtf(l.to, 64); }
        b.writeUtf(heldId, 256); b.writeUtf(heldName, 64);
    }

    public static LedgerView read(FriendlyByteBuf b) {
        LedgerView v = new LedgerView();
        for (int n = b.readVarInt(); n > 0; n--) v.chests.add(new Chest(b.readLong(), b.readUtf(64), b.readUtf(64), b.readByte()));
        for (int n = b.readVarInt(); n > 0; n--) v.lessons.add(new Lesson(b.readUtf(256), b.readUtf(64), b.readLong(), b.readUtf(64)));
        v.heldId = b.readUtf(256); v.heldName = b.readUtf(64);
        return v;
    }

    public Chest chest(long pos) { for (Chest c : chests) if (c.pos == pos) return c; return null; }
    public List<Lesson> lessonsFor(long pos) { List<Lesson> o = new ArrayList<>(); for (Lesson l : lessons) if (l.dest == pos) o.add(l); return o; }
}
