package com.aof.buddies.leafy;

import com.aof.buddies.mind.mc.Items;
import com.aof.buddies.mind.mc.SortRulesData;
import com.aof.buddies.mind.sort.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.*;

/**
 * Bridges Leafy's chest survey to the new sorting engine. OrganizeChestsGoal.place() asks this first when
 * {@link #ENABLED} is on; it returns the chest to carry the stack to, or null for "nowhere better, keep it".
 *
 * Wiring (two small edits once this compiles on the PC toolchain):
 *   OrganizeChestsGoal.place(s, from):  if (LeafyPlacer.ENABLED) return LeafyPlacer.place(boxes, s, from, (ServerLevel) leafy.level(), leafy.getOwnerUUID());
 *   LeafyLearning where it calls LeafyMemory.learn(k, pos): also call LeafyPlacer.learn(level, ownerOf(player), stack, pos, how)
 */
public final class LeafyPlacer {
    private LeafyPlacer() {}

    public static volatile boolean ENABLED = true;
    /** Habits that come with being a Leafy (none yet: the player's own layout decides). */
    private static final DestinationResolver RESOLVER = new DestinationResolver(new SemanticClassifier(), Map.of());

    public static OrganizeChestsGoal.Box place(Map<Long, OrganizeChestsGoal.Box> boxes, ItemStack s, long from, ServerLevel level, UUID owner) {
        return place(boxes, s, from, level, owner, null);
    }

    /** {@code me}: the Leafy asking, so slots promised to other Leafies' deliveries don't count as room. */
    public static OrganizeChestsGoal.Box place(Map<Long, OrganizeChestsGoal.Box> boxes, ItemStack s, long from, ServerLevel level, UUID owner, UUID me) {
        List<Storage> storage = new ArrayList<>(boxes.size());
        for (OrganizeChestsGoal.Box b : boxes.values()) {
            if (b.crate != null) continue;                          // a Sorting Crate is an inbox, never a destination
            var p = net.minecraft.core.BlockPos.of(b.pos);
            Set<String> holds = new HashSet<>();
            for (String k : b.items.keySet()) holds.add(k.contains("{") ? k.substring(0, k.indexOf('{')) : k);
            boolean room = OrganizeChestsGoal.roomFor(level, b, s, me);
            storage.add(new Storage(Long.toString(b.pos), p.getX(), p.getY(), p.getZ(), b.label, b.theme, holds, room));
        }
        SortRules rules = owner == null ? new SortRules() : SortRulesData.get(level).rules(level, owner);
        var d = RESOLVER.resolve(Items.facts(s), from == Long.MIN_VALUE ? null : Long.toString(from), rules, storage);
        if (!d.move()) return null;
        // "no chest for this kind, so with something related": only when there's no empty chest to start for it
        if (!d.overflow() && (d.step() == com.aof.buddies.mind.sort.DestinationResolver.Step.RELATED
                || d.step() == com.aof.buddies.mind.sort.DestinationResolver.Step.FAMILY)) {
            for (OrganizeChestsGoal.Box b : boxes.values())
                if (b.crate == null && b.empty() && b.label == null && b.theme == null && b.pos != from) return null;
        }
        OrganizeChestsGoal.Box to = boxes.get(Long.parseLong(d.dest()));
        return to == null || to.pos == from ? null : to;
    }

    /** The engine's category for a stack (same names the chest themes use while the engine is on). */
    public static String category(ItemStack s) { return RESOLVER.classifier().classify(Items.facts(s)).category(); }

    /**
     * Where a player has taught this owner's Leafies an item lives: an item rule they set or a lesson with real weight
     * (a passing observation doesn't count). One store for every lesson: the sorting engine's rules.
     */
    public static Long taughtHome(ServerLevel level, UUID owner, ItemStack s) {
        if (owner == null || s.isEmpty()) return null;
        var rule = SortRulesData.get(level).rules(level, owner).item(Items.facts(s).id());
        if (rule == null || rule.confidence() < 0.5) return null;
        try { return Long.parseLong(rule.dest()); } catch (NumberFormatException e) { return null; }
    }

    /** What the player did with an item, as Leafy saw it. */
    public static void learn(ServerLevel level, UUID owner, ItemStack s, long pos, SortRules.Seen how) {
        if (owner == null || s.isEmpty()) return;
        var facts = Items.facts(s);
        String cat = RESOLVER.classifier().classify(facts).category();
        var data = SortRulesData.get(level);
        if (data.rules(level, owner).learn(facts.id(), cat, Long.toString(pos), how, level.getGameTime()) != null) data.changed();
    }

    /** "Why did it go there?" for the debug command and the staff's tooltip. */
    public static String explain(Map<Long, OrganizeChestsGoal.Box> boxes, ItemStack s, ServerLevel level, UUID owner) {
        List<Storage> storage = new ArrayList<>();
        for (OrganizeChestsGoal.Box b : boxes.values()) {
            if (b.crate != null) continue;
            var p = net.minecraft.core.BlockPos.of(b.pos);
            storage.add(new Storage(Long.toString(b.pos), p.getX(), p.getY(), p.getZ(), b.label, b.theme, b.items.keySet(),
                    ItemHandlerHelper.insertItemStacked(b.h, s.copyWithCount(1), true).isEmpty()));
        }
        SortRules rules = owner == null ? new SortRules() : SortRulesData.get(level).rules(level, owner);
        var f = Items.facts(s);
        var c = RESOLVER.classifier().classify(f);
        var d = RESOLVER.resolve(f, null, rules, storage);
        String where = d.dest() == null ? "nowhere" : net.minecraft.core.BlockPos.of(Long.parseLong(d.dest())).toShortString();
        return f.id() + " is " + c.category() + " (" + c.reason() + "); goes to " + where + ": " + d.why();
    }
}
