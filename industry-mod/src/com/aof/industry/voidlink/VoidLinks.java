package com.aof.industry.voidlink;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Which two Void Links belong together and where each stands, in every dimension (saved with the Overworld). */
public final class VoidLinks extends SavedData {
    public static final class Pair { GlobalPos a, b; DyeColor colour = DyeColor.LIME;
        public GlobalPos other(GlobalPos me) { return me.equals(a) ? b : me.equals(b) ? a : null; }
        public boolean full() { return a != null && b != null; }
        public DyeColor colour() { return colour; }
    }
    private final Map<UUID, Pair> pairs = new HashMap<>();
    public static VoidLinks of(MinecraftServer s) { return s.overworld().getDataStorage().computeIfAbsent(VoidLinks::read, VoidLinks::new, "aof_industry_void_links"); }

    public Pair get(UUID id) { return pairs.get(id); }
    public boolean place(UUID id, GlobalPos at, DyeColor c) {
        Pair p = pairs.computeIfAbsent(id, k -> new Pair());
        if (at.equals(p.a) || at.equals(p.b)) return true;
        if (p.full()) return false;
        if (p.a == null && p.b == null) p.colour = c;
        if (p.a == null) p.a = at; else p.b = at;
        setDirty(); return true;
    }
    public void remove(UUID id, GlobalPos at) {
        Pair p = pairs.get(id); if (p == null) return;
        if (at.equals(p.a)) p.a = null; else if (at.equals(p.b)) p.b = null; else return;
        if (p.a == null && p.b == null) pairs.remove(id);
        setDirty();
    }
    public void dye(UUID id, DyeColor c) { Pair p = pairs.get(id); if (p != null && p.colour != c) { p.colour = c; setDirty(); } }

    private static void put(CompoundTag t, String k, GlobalPos g) { if (g != null) GlobalPos.CODEC.encodeStart(NbtOps.INSTANCE, g).result().ifPresent(n -> t.put(k, n)); }
    private static GlobalPos take(CompoundTag t, String k) { return t.contains(k) ? GlobalPos.CODEC.parse(NbtOps.INSTANCE, t.get(k)).result().orElse(null) : null; }
    private static VoidLinks read(CompoundTag t) {
        VoidLinks v = new VoidLinks();
        for (var e : t.getList("Pairs", 10)) { CompoundTag c = (CompoundTag) e; Pair p = new Pair(); p.a = take(c, "A"); p.b = take(c, "B"); p.colour = DyeColor.byId(c.getInt("Colour")); v.pairs.put(c.getUUID("Id"), p); }
        return v;
    }
    @Override public CompoundTag save(CompoundTag t) {
        ListTag l = new ListTag();
        pairs.forEach((id, p) -> { CompoundTag c = new CompoundTag(); c.putUUID("Id", id); put(c, "A", p.a); put(c, "B", p.b); c.putInt("Colour", p.colour.getId()); l.add(c); });
        t.put("Pairs", l); return t;
    }
}
