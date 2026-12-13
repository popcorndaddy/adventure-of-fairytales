package com.aof.buddies.mind.mc;

import com.aof.buddies.leafy.LeafyMemory;
import com.aof.buddies.mind.Provenance;
import com.aof.buddies.mind.sort.SortRules;
import com.aof.buddies.mind.storage.mc.StoreroomData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.*;

/**
 * The sorting lessons of one dimension, shared by every player and every Leafy (owner, 13 Dec). Each lesson belongs to
 * a scope: the storeroom its chest is in ("room:<id>"), "loose" for chests outside every room, or "world" once a player
 * widens it. Where a Leafy works, the rules are that place's own lessons first, then widened ones; so a lesson taught in
 * the kitchen never sends bread across the base from the mine.
 */
public final class SortRulesData extends SavedData {
    private static final String NAME = "aof_buddies_sort_rules";
    public static final String LOOSE = "loose", WORLD = "world";
    private final Map<String, SortRules> byScope = new HashMap<>();
    private boolean imported;

    public static SortRulesData get(ServerLevel level) {
        SortRulesData d = level.getDataStorage().computeIfAbsent(SortRulesData::load, SortRulesData::new, NAME);
        if (!d.imported) {
            // once: the old Leafy memory comes in as things Leafy noticed (weak enough for any correction to win)
            SortRules r = d.scope(LOOSE);
            long now = level.getGameTime();
            LeafyMemory.get(level).homes().forEach((key, pos) -> {
                String id = key.contains("{") ? key.substring(0, key.indexOf('{')) : key;
                r.set("item:" + id, Long.toString(pos), Provenance.OBSERVED, 0.7, now);
            });
            d.imported = true;
            d.refile(level);
        }
        return d;
    }

    private SortRules scope(String s) { return byScope.computeIfAbsent(s, k -> new SortRules()); }

    /** The rules that apply to a Leafy working at {@code work}: that room's (or the loose) lessons, then widened ones. */
    public SortRules rulesAt(ServerLevel level, long work) { return rulesAt(level, Long.MIN_VALUE, work); }

    /**
     * The rules for an item at {@code from} (Long.MIN_VALUE if it's in his pack) sorted by a Leafy working at
     * {@code work}: the lessons of the room the item is in, then of the room he works in, then widened ones. So a lesson
     * taught at a chest always holds for things in that chest's room, wherever his own spot is.
     */
    public SortRules rulesAt(ServerLevel level, long from, long work) {
        StoreroomData rooms = StoreroomData.get(level);
        List<SortRules> layers = new ArrayList<>();
        if (from != Long.MIN_VALUE) layers.add(scope(rooms.scopeAt(from)));
        String here = rooms.scopeAt(work);
        if (from == Long.MIN_VALUE || !rooms.scopeAt(from).equals(here)) layers.add(scope(here));
        // rooms in one network share their lessons (owner approved 13 Dec)
        for (String sc : new ArrayList<>(List.of(from == Long.MIN_VALUE ? here : rooms.scopeAt(from), here)))
            for (String other : rooms.networkScopes(sc)) if (!other.equals(sc)) layers.add(scope(other));
        layers.add(scope(WORLD));
        return SortRules.layered(layers);
    }

    /** The store a lesson about the chest at {@code chest} goes into. */
    public SortRules storeFor(ServerLevel level, long chest) { setDirty(); return scope(StoreroomData.get(level).scopeAt(chest)); }

    /** Make one item's lesson in the scope of {@code chest} apply everywhere in this world. Returns whether one moved. */
    public boolean widen(ServerLevel level, String itemId, long chest) {
        SortRules from = scope(StoreroomData.get(level).scopeAt(chest));
        SortRules.Rule r = from.item(itemId);
        if (r == null) return false;
        from.forget(r.key()); scope(WORLD).put(r); setDirty();
        return true;
    }

    /** The ledger's Lessons tab: what was learned in one scope ("room:<id>", "loose" or "world"). */
    public List<SortRules.Rule> lessons(String scope) {
        List<SortRules.Rule> out = new ArrayList<>(scope(scope).all());
        out.sort(Comparator.comparingLong(SortRules.Rule::time).reversed());
        return out;
    }

    public boolean forgetLesson(String scope, String key) { boolean b = scope(scope).forget(key); setDirty(); return b; }

    /** "Everywhere": one lesson leaves its room and applies in every room of this world. */
    public boolean widenLesson(String scope, String key) {
        SortRules from = scope(scope);
        SortRules.Rule r = from.get(key);
        if (r == null || scope.equals(WORLD)) return false;
        from.forget(key); scope(WORLD).put(r); setDirty();
        return true;
    }

    /** A chest set (in the ledger) for one item: a firm rule, filed with the chest's room. */
    public void teachChest(ServerLevel level, String itemId, long chest) {
        storeFor(level, chest).set("item:" + itemId, Long.toString(chest), Provenance.PLAYER_RULE, 1, level.getGameTime());
    }

    /** After rooms change: every room or loose lesson moves to the scope its chest is in now. Widened lessons stay. */
    public void refile(ServerLevel level) {
        StoreroomData rooms = StoreroomData.get(level);
        List<SortRules.Rule> moving = new ArrayList<>();
        for (var e : byScope.entrySet()) {
            if (e.getKey().equals(WORLD)) continue;
            for (SortRules.Rule r : new ArrayList<>(e.getValue().all())) {
                long pos;
                try { pos = Long.parseLong(r.dest()); } catch (NumberFormatException ex) { continue; }
                if (!rooms.scopeAt(pos).equals(e.getKey())) { e.getValue().forget(r.key()); moving.add(r); }
            }
        }
        for (SortRules.Rule r : moving) scope(rooms.scopeAt(Long.parseLong(r.dest()))).put(r);
        setDirty();
    }

    /** /leafy forget: clears every lesson (all of it, or one item's), in every scope. */
    public int forget(String itemId) {
        int n = 0;
        for (SortRules r : byScope.values()) n += itemId == null ? r.clear() : r.forgetItem(itemId);
        setDirty();
        return n;
    }

    /** /leafy teach (testing): a firm rule, filed with the room its chest is in. */
    public void teach(ServerLevel level, String itemId, String dest, long now) {
        storeFor(level, Long.parseLong(dest)).set("item:" + itemId, dest, Provenance.PLAYER_RULE, 1, now);
    }

    public void changed() { setDirty(); }

    private static SortRulesData load(CompoundTag tag) {
        SortRulesData d = new SortRulesData();
        d.imported = tag.getBoolean("Imported");
        CompoundTag scopes = tag.getCompound("Scopes");
        for (String k : scopes.getAllKeys()) d.byScope.put(k, SortRules.load(MindNbt.read(scopes.getCompound(k))));
        // before 13 Dec lessons were kept per player: they all become shared, filed as loose until rooms re-file them
        CompoundTag owners = tag.getCompound("Owners");
        for (String k : owners.getAllKeys()) {
            SortRules old = SortRules.load(MindNbt.read(owners.getCompound(k)));
            for (SortRules.Rule r : old.all()) d.scope(LOOSE).set(r.key(), r.dest(), r.source(), r.confidence(), r.time());
            d.imported = true;
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag scopes = new CompoundTag();
        byScope.forEach((k, v) -> { if (v.size() > 0) scopes.put(k, MindNbt.write(v.save())); });
        tag.put("Scopes", scopes);
        tag.putBoolean("Imported", imported);
        return tag;
    }
}
