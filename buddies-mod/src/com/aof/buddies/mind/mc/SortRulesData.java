package com.aof.buddies.mind.mc;

import com.aof.buddies.leafy.LeafyMemory;
import com.aof.buddies.mind.Provenance;
import com.aof.buddies.mind.sort.SortRules;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Each player's sorting rules, per dimension, shared by all their Leafies. Storage ids are block positions as
 * text. The first time a player's rules are asked for, the old shared Leafy memory is copied in as things Leafy
 * noticed (strong enough to keep sorting the way it did, weak enough for any correction to win).
 */
public final class SortRulesData extends SavedData {
    private static final String NAME = "aof_buddies_sort_rules";
    private final Map<UUID, SortRules> byOwner = new HashMap<>();

    public static SortRulesData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(SortRulesData::load, SortRulesData::new, NAME);
    }

    public SortRules rules(ServerLevel level, UUID owner) {
        return byOwner.computeIfAbsent(owner, o -> {
            SortRules r = new SortRules();
            long now = level.getGameTime();
            LeafyMemory.get(level).homes().forEach((key, pos) -> {
                String id = key.contains("{") ? key.substring(0, key.indexOf('{')) : key;
                r.set("item:" + id, Long.toString(pos), Provenance.OBSERVED, 0.7, now);
            });
            setDirty();
            return r;
        });
    }

    /** /leafy forget: clears what every player's Leafies were taught (all of it, or one item's). */
    public int forget(String itemId) {
        int n = 0;
        for (SortRules r : byOwner.values()) n += itemId == null ? r.clear() : r.forgetItem(itemId);
        setDirty();
        return n;
    }

    /** /leafy teach (testing): a firm rule for every player's Leafies. */
    public void teachAll(String itemId, String dest, long now) {
        for (SortRules r : byOwner.values()) r.set("item:" + itemId, dest, com.aof.buddies.mind.Provenance.PLAYER_RULE, 1, now);
        setDirty();
    }

    /** Call after changing a player's rules. */
    public void changed() { setDirty(); }

    private static SortRulesData load(CompoundTag tag) {
        SortRulesData d = new SortRulesData();
        CompoundTag owners = tag.getCompound("Owners");
        for (String k : owners.getAllKeys()) {
            try { d.byOwner.put(UUID.fromString(k), SortRules.load(MindNbt.read(owners.getCompound(k)))); }
            catch (IllegalArgumentException ignored) { }
        }
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag owners = new CompoundTag();
        byOwner.forEach((k, v) -> owners.put(k.toString(), MindNbt.write(v.save())));
        tag.put("Owners", owners);
        return tag;
    }

}
