package com.aof.buddies.leafy.ledger;

import com.aof.buddies.leafy.LeafyPlacer;
import com.aof.buddies.leafy.OrganizeChestsGoal;
import com.aof.buddies.leafy.TravelerStaffItem;
import com.aof.buddies.mind.mc.SortRulesData;
import com.aof.buddies.mind.sort.SortRules;
import com.aof.buddies.mind.storage.StorageMarks;
import com.aof.buddies.mind.storage.mc.LedgerActions;
import com.aof.buddies.mind.storage.mc.StorageIndexData;
import com.aof.buddies.mind.storage.mc.StorageMarksData;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

/** Builds what the Storage Ledger shows and carries out what it asks, checked on the server. */
public final class LedgerServer {
    private LedgerServer() {}

    public static final int PURPOSE = 1, RENAME = 2, UNMARK = 3, FORGET = 4;

    /**
     * The "What is it for?" list, in the order the ledger shows it: {label, purpose}. One list, plain words. The kinds
     * are the sorting engine's families and categories; "of one shape" ones are item tags.
     */
    public static final String[][] CHOICES = {
            {"Building blocks", "category building"}, {"Logs", "shape minecraft:logs"}, {"Planks", "shape minecraft:planks"},
            {"Stone", "shape forge:stone"}, {"Ores", "shape forge:ores"}, {"Food", "category food"},
            {"Plants and farming", "category farming"}, {"Tools and weapons", "category gear"},
            {"Armor", "category armor"}, {"Potions", "category potions"}, {"Ingots", "shape forge:ingots"}, {"Gems", "category gems"},
            {"Books", "category books"}, {"Redstone", "category redstone"}, {"Lights", "category lighting"},
            {"Decoration", "category decor"}, {"Mob drops", "category mob_drops"}, {"Seeds", "shape forge:seeds"},
            {"Wool", "shape minecraft:wool"}, {"Odds and ends", "category misc"}};

    public static void open(ServerPlayer p) { LedgerNet.show(p, view(p.serverLevel(), p.blockPosition(), held(p)), true, null); }

    private static ItemStack held(ServerPlayer p) {
        return p.getMainHandItem().getItem() instanceof TravelerStaffItem ? p.getOffhandItem() : p.getMainHandItem();
    }

    static void act(ServerPlayer p, LedgerNet.Act a) {
        if (!(p.getMainHandItem().getItem() instanceof TravelerStaffItem) && !(p.getOffhandItem().getItem() instanceof TravelerStaffItem)) return;
        ServerLevel level = p.serverLevel();
        BlockPos chest = BlockPos.of(a.pos());
        boolean near = chest.distSqr(p.blockPosition()) < 128 * 128;
        String msg = switch (a.kind()) {
            case PURPOSE -> near ? LedgerActions.chestPurpose(level, chest, purpose(a.text())) : null;
            case RENAME -> near ? LedgerActions.nameChest(level, chest, a.text()) : null;
            case UNMARK -> near ? LedgerActions.unmark(level, chest) : null;
            case FORGET -> LedgerActions.forgetLesson(level, a.text());
            default -> null;
        };
        LedgerNet.show(p, view(level, p.blockPosition(), held(p)), false, msg == null ? "That can't be done" : msg);
    }

    static StorageMarks.Purpose purpose(String t) {
        if (t == null || t.isEmpty() || t.equals("none")) return null;
        int i = t.indexOf(' ');
        if (i < 0) return null;
        String kind = t.substring(0, i), v = t.substring(i + 1);
        return switch (kind) {
            case "category" -> StorageMarks.Purpose.category(v);
            case "shape" -> StorageMarks.Purpose.shape(v);
            case "item" -> ForgeRegistries.ITEMS.containsKey(new ResourceLocation(v)) ? StorageMarks.Purpose.item(v) : null;
            default -> null;
        };
    }

    /** The words the ledger uses for a purpose: the picker's own label, or the item's name. */
    public static String label(StorageMarks.Purpose p) {
        if (p == null) return null;
        for (String[] c : CHOICES) if (c[1].equals(p.kind() + " " + p.value())) return c[0];
        if (p.isItem()) {
            var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(p.value()));
            return item == null ? p.describe() : new ItemStack(item).getHoverName().getString();
        }
        return p.describe();
    }

    /** The snapshot: the marked chests (nearest first) and every lesson, for a player at {@code at}. */
    public static LedgerView view(ServerLevel level, BlockPos at, ItemStack held) {
        StorageMarks marks = StorageMarksData.get(level).marks();
        var index = StorageIndexData.get(level);
        String dim = level.dimension().location().toString();
        LedgerView v = new LedgerView();
        List<Long> chests = new ArrayList<>(marks.marked());
        chests.sort(Comparator.comparingDouble(c -> BlockPos.of(c).distSqr(at)));
        for (long c : chests) {
            BlockPos bp = BlockPos.of(c);
            String what; int tone;
            String set = label(marks.purpose(c));
            String frame = set == null && level.getChunkSource().getChunkNow(bp.getX() >> 4, bp.getZ() >> 4) != null ? OrganizeChestsGoal.frameLabel(level, bp) : null;
            var rec = index.registry().at(dim, c);
            if (set != null) { what = set; tone = 0; }
            else if (frame != null) { what = words(frame); tone = 0; }
            else if (rec == null || rec.contents().isEmpty()) { what = "Empty"; tone = 3; }
            else { what = "Mostly " + mostly(rec.contents()); tone = 1; }
            v.chests.add(new LedgerView.Chest(c, marks.chestName(c), what, tone));
        }
        for (SortRules.Rule r : SortRulesData.get(level).lessons()) {
            long dest;
            try { dest = Long.parseLong(r.dest()); } catch (NumberFormatException e) { continue; }
            v.lessons.add(new LedgerView.Lesson(r.key(), lessonWhat(r.key()), dest, marks.chestName(dest)));
        }
        if (!held.isEmpty()) { v.heldId = String.valueOf(ForgeRegistries.ITEMS.getKey(held.getItem())); v.heldName = held.getHoverName().getString(); }
        return v;
    }

    private static String mostly(Map<String, Integer> contents) {
        Map<String, Integer> cats = new HashMap<>();
        for (var e : contents.entrySet()) {
            var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(e.getKey()));
            if (item != null) cats.merge(LeafyPlacer.category(new ItemStack(item)), e.getValue(), Integer::sum);
        }
        String top = cats.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("misc");
        for (String[] c : CHOICES) if (c[1].equals("category " + top)) return c[0].toLowerCase(Locale.ROOT);
        return words(top).toLowerCase(Locale.ROOT);
    }

    private static String lessonWhat(String key) {
        if (key.startsWith("item:")) {
            var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(key.substring(5)));
            return item == null ? key.substring(5) : new ItemStack(item).getHoverName().getString();
        }
        if (key.startsWith("cat:")) return "All " + words(key.substring(4)).toLowerCase(Locale.ROOT);
        return key;
    }

    static String words(String category) {
        String s = category.replace('_', ' ');
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
