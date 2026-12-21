package com.aof.industry.assembler;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Each player's one Assembler and their saved recipes (owner, 21 Dec: "you only need one... it should be able to access
 * everything you have as one single machine"). Kept for the whole server, so JEI's save button works wherever the player is,
 * even when the Assembler's chunk isn't loaded.
 */
public final class AssemblerRecords extends SavedData {
    public record Where(ResourceKey<Level> dim, BlockPos pos) {}
    private static final class Entry { Where where; final List<ResourceLocation> saved = new ArrayList<>(); }
    private final Map<UUID, Entry> players = new HashMap<>();

    public static AssemblerRecords of(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(AssemblerRecords::load, AssemblerRecords::new, "aof_industry_assemblers");
    }
    private Entry entry(UUID p) { return players.computeIfAbsent(p, k -> new Entry()); }

    /** Where this player's Assembler stands, or null. */
    public Where where(UUID p) { Entry e = players.get(p); return e == null ? null : e.where; }
    public void placed(UUID p, Where w) { entry(p).where = w; setDirty(); }
    /** Forgets the Assembler (its saved recipes stay, for the next one they build). */
    public void removed(UUID p, Where w) { Entry e = players.get(p); if (e != null && w.equals(e.where)) { e.where = null; setDirty(); } }

    public List<ResourceLocation> saved(UUID p) { Entry e = players.get(p); return e == null ? List.of() : List.copyOf(e.saved); }
    /** Saves or un-saves a recipe; false when the list is full. */
    public boolean toggle(UUID p, ResourceLocation id, int most) {
        Entry e = entry(p);
        if (e.saved.remove(id)) { setDirty(); return true; }
        if (e.saved.size() >= most) return false;
        e.saved.add(id); setDirty(); return true;
    }
    public void forget(UUID p, int i) { Entry e = players.get(p); if (e != null && i >= 0 && i < e.saved.size()) { e.saved.remove(i); setDirty(); } }
    /** Recipes saved in an Assembler before they belonged to the player (Industry 1.10 and 1.11). */
    public void adopt(UUID p, List<ResourceLocation> old, int most) {
        Entry e = entry(p);
        for (ResourceLocation id : old) if (!e.saved.contains(id) && e.saved.size() < most) e.saved.add(id);
        setDirty();
    }

    @Override public CompoundTag save(CompoundTag t) {
        ListTag list = new ListTag();
        players.forEach((p, e) -> {
            CompoundTag c = new CompoundTag(); c.putUUID("Player", p);
            if (e.where != null) { c.putString("Dim", e.where.dim().location().toString()); c.putLong("Pos", e.where.pos().asLong()); }
            ListTag s = new ListTag(); for (ResourceLocation id : e.saved) s.add(StringTag.valueOf(id.toString())); c.put("Saved", s);
            list.add(c);
        });
        t.put("Players", list); return t;
    }
    private static AssemblerRecords load(CompoundTag t) {
        AssemblerRecords r = new AssemblerRecords();
        for (Tag x : t.getList("Players", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x; Entry e = r.entry(c.getUUID("Player"));
            if (c.contains("Dim")) e.where = new Where(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(c.getString("Dim"))), BlockPos.of(c.getLong("Pos")));
            for (Tag s : c.getList("Saved", Tag.TAG_STRING)) { ResourceLocation id = ResourceLocation.tryParse(s.getAsString()); if (id != null) e.saved.add(id); }
        }
        return r;
    }
}
