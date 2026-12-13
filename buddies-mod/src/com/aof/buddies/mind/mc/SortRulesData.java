package com.aof.buddies.mind.mc;

import com.aof.buddies.mind.Provenance;
import com.aof.buddies.mind.sort.SortRules;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.*;

/**
 * The sorting lessons of one dimension, shared by every player and every Leafy (owner, 13 Dec). A lesson names a
 * chest, so it only ever counts for a Leafy who can reach that chest: lessons in the mine never send bread across the
 * base. (Rooms and scopes were tried on 13 Dec and dropped as too confusing; older saves' lessons are merged.)
 */
public final class SortRulesData extends SavedData {
    private static final String NAME = "aof_buddies_sort_rules";
    private SortRules rules = new SortRules();

    public static SortRulesData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(SortRulesData::load, SortRulesData::new, NAME);
    }

    /** Every lesson in this world. */
    public SortRules rules() { return rules; }

    /** The ledger's list: newest first. */
    public List<SortRules.Rule> lessons() {
        List<SortRules.Rule> out = new ArrayList<>(rules.all());
        out.sort(Comparator.comparingLong(SortRules.Rule::time).reversed());
        return out;
    }

    public boolean forgetLesson(String key) { boolean b = rules.forget(key); setDirty(); return b; }

    /** A chest set (in the ledger) for one item: a firm rule. */
    public void teachChest(ServerLevel level, String itemId, long chest) {
        rules.set("item:" + itemId, Long.toString(chest), Provenance.PLAYER_RULE, 1, level.getGameTime());
        setDirty();
    }

    /** /leafy forget: clears every lesson (all of it, or one item's). */
    public int forget(String itemId) {
        int n = itemId == null ? rules.clear() : rules.forgetItem(itemId);
        setDirty();
        return n;
    }

    /** /leafy teach (testing): a firm rule. */
    public void teach(ServerLevel level, String itemId, String dest, long now) {
        rules.set("item:" + itemId, dest, Provenance.PLAYER_RULE, 1, now);
        setDirty();
    }

    public void changed() { setDirty(); }

    private static SortRulesData load(CompoundTag tag) {
        SortRulesData d = new SortRulesData();
        if (tag.contains("Rules")) d.rules = SortRules.load(MindNbt.read(tag.getCompound("Rules")));
        // older saves: lessons kept per room (1.29-1.30) or per player (before): all merged into one shared store
        for (String group : List.of("Scopes", "Owners")) {
            CompoundTag g = tag.getCompound(group);
            for (String k : g.getAllKeys()) {
                for (SortRules.Rule r : SortRules.load(MindNbt.read(g.getCompound(k))).all())
                    d.rules.set(r.key(), r.dest(), r.source(), r.confidence(), r.time());
            }
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.put("Rules", MindNbt.write(rules.save()));
        return tag;
    }
}
