package com.aof.buddies.leafy;

import com.aof.buddies.mind.mc.Items;
import com.aof.buddies.mind.mc.SortRulesData;
import com.aof.buddies.mind.sort.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemHandlerHelper;

import java.util.*;

/**
 * Leafy's sorting: turns his survey of the chests into the engine's view and asks it where a stack goes (or null:
 * nowhere better, keep it). The engine thinks like a player: your lessons and labels first, then the chest for its
 * kind holding the things most like it, then what it most resembles, then related kinds; never a random chest.
 */
public final class LeafyPlacer {
    private LeafyPlacer() {}

    /** Habits that come with being a Leafy (none yet: the player's own layout decides). */
    private static final DestinationResolver RESOLVER = new DestinationResolver(new SemanticClassifier(), Map.of());

    /** {@code me}: the Leafy asking, so slots promised to other Leafies' deliveries don't count as room. */
    public static OrganizeChestsGoal.Box place(Map<Long, OrganizeChestsGoal.Box> boxes, ItemStack s, long from, ServerLevel level, long work, UUID me) {
        List<Storage> storage = new ArrayList<>(boxes.size());
        for (OrganizeChestsGoal.Box b : boxes.values()) {
            if (b.crate != null) continue;                          // a Sorting Crate is an inbox, never a destination
            var p = net.minecraft.core.BlockPos.of(b.pos);
            Set<String> holds = new HashSet<>();
            for (String k : b.items.keySet()) holds.add(k.contains("{") ? k.substring(0, k.indexOf('{')) : k);
            boolean room = OrganizeChestsGoal.roomFor(level, b, s, me);
            storage.add(new Storage(Long.toString(b.pos), p.getX(), p.getY(), p.getZ(), b.label, b.theme, holds, room));
        }
        SortRules rules = SortRulesData.get(level).rules();
        var d = RESOLVER.resolve(Items.facts(s), from == Long.MIN_VALUE ? null : Long.toString(from), rules, storage);
        if (!d.move()) return null;
        // a related or family chest beats starting an empty one: an empty chest is the last resort (owner, 13 Dec)
        OrganizeChestsGoal.Box to = boxes.get(Long.parseLong(d.dest()));
        return to == null || to.pos == from ? null : to;
    }

    /** The engine's category for a stack (same names the chest themes use while the engine is on). */
    public static String category(ItemStack s) { return RESOLVER.classifier().classify(Items.facts(s)).category(); }

    /**
     * Where a player has taught this owner's Leafies an item lives: an item rule they set or a lesson with real weight
     * (a passing observation doesn't count). One store for every lesson: the sorting engine's rules.
     */
    public static Long taughtHome(ServerLevel level, long work, ItemStack s) { return taughtHome(level, Long.MIN_VALUE, work, s); }

    /** As above, for an item that is now at {@code from}. */
    public static Long taughtHome(ServerLevel level, long from, long work, ItemStack s) {
        if (s.isEmpty()) return null;
        var rule = SortRulesData.get(level).rules().item(Items.facts(s).id());
        if (rule == null || rule.confidence() < 0.5) return null;
        try { return Long.parseLong(rule.dest()); } catch (NumberFormatException e) { return null; }
    }

    /** What the player did with an item, as Leafy saw it. */
    public static void learn(ServerLevel level, ItemStack s, long pos, SortRules.Seen how) {
        if (s.isEmpty()) return;
        var facts = Items.facts(s);
        String cat = RESOLVER.classifier().classify(facts).category();
        var data = SortRulesData.get(level);
        if (data.rules().learn(facts.id(), cat, Long.toString(pos), how, level.getGameTime()) != null) data.changed();
    }

    /** "Why did it go there?" for the debug command and the staff's tooltip. */
    public static String explain(Map<Long, OrganizeChestsGoal.Box> boxes, ItemStack s, ServerLevel level, long work) {
        List<Storage> storage = new ArrayList<>();
        for (OrganizeChestsGoal.Box b : boxes.values()) {
            if (b.crate != null) continue;
            var p = net.minecraft.core.BlockPos.of(b.pos);
            storage.add(new Storage(Long.toString(b.pos), p.getX(), p.getY(), p.getZ(), b.label, b.theme, b.items.keySet(),
                    ItemHandlerHelper.insertItemStacked(b.h, s.copyWithCount(1), true).isEmpty()));
        }
        SortRules rules = SortRulesData.get(level).rules();
        var f = Items.facts(s);
        var c = RESOLVER.classifier().classify(f);
        var d = RESOLVER.resolve(f, null, rules, storage);
        String where = d.dest() == null ? "nowhere" : net.minecraft.core.BlockPos.of(Long.parseLong(d.dest())).toShortString();
        return f.id() + " is " + c.category() + " (" + c.reason() + "); goes to " + where + ": " + d.why();
    }
}
