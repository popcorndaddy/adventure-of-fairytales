package com.aof.buddies.leafy.ledger;

import com.aof.buddies.leafy.OrganizeChestsGoal;
import com.aof.buddies.leafy.PlacedStorage;
import com.aof.buddies.leafy.TravelerStaffItem;
import com.aof.buddies.mind.mc.SortRulesData;
import com.aof.buddies.mind.sort.SortRules;
import com.aof.buddies.mind.storage.Access;
import com.aof.buddies.mind.storage.Storerooms;
import com.aof.buddies.mind.storage.mc.LedgerActions;
import com.aof.buddies.mind.storage.mc.StorageIndexData;
import com.aof.buddies.mind.storage.mc.StoreroomData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

/** Builds what the Storage Ledger shows and carries out what it asks, checked on the server. */
public final class LedgerServer {
    private LedgerServer() {}

    // Act kinds
    public static final int RENAME_ROOM = 1, ROOM_PURPOSE = 2, CHEST_PURPOSE = 3, OVERFLOW = 4, NAME_CHEST = 5, UNMARK = 6,
            MERGE = 7, REMOVE_BOX = 8, NETWORK = 9, RENAME_NETWORK = 10, FORGET = 11, WIDEN = 12, DRAW_INTO = 13, REMOVE_ROOM = 14;

    public static void open(ServerPlayer p) { LedgerNet.show(p, view(p), true, null); }

    static ItemStack staff(ServerPlayer p) {
        if (p.getMainHandItem().getItem() instanceof TravelerStaffItem) return p.getMainHandItem();
        if (p.getOffhandItem().getItem() instanceof TravelerStaffItem) return p.getOffhandItem();
        return ItemStack.EMPTY;
    }

    static void act(ServerPlayer p, LedgerNet.Act a) {
        ItemStack staff = staff(p);
        if (staff.isEmpty()) return;                                  // the ledger works with the staff in hand
        ServerLevel level = p.serverLevel();
        String t = a.text();
        String msg = switch (a.kind()) {
            case RENAME_ROOM -> LedgerActions.renameRoom(level, a.a(), t);
            case ROOM_PURPOSE -> LedgerActions.roomPurpose(level, a.a(), purpose(t));
            case CHEST_PURPOSE -> near(p, a.pos()) ? LedgerActions.chestPurpose(level, BlockPos.of(a.pos()), purpose(t)) : null;
            case OVERFLOW -> LedgerActions.overflow(level, a.a(), a.pos() == Long.MIN_VALUE ? null : BlockPos.of(a.pos()));
            case NAME_CHEST -> LedgerActions.nameChest(level, BlockPos.of(a.pos()), t);
            case UNMARK -> LedgerActions.unmark(level, BlockPos.of(a.pos()));
            case MERGE -> LedgerActions.merge(level, a.a(), a.b());
            case REMOVE_BOX -> LedgerActions.removeBox(level, a.a(), a.b());
            case REMOVE_ROOM -> { var d = StoreroomData.get(level); yield d.rooms().removeRoom(a.a()) ? done(level, d, "Room removed") : null; }
            case NETWORK -> LedgerActions.network(level, a.a(), t.isEmpty() ? null : t);
            case RENAME_NETWORK -> { int i = t.indexOf('\n'); yield i < 0 ? null : LedgerActions.renameNetwork(level, t.substring(0, i), t.substring(i + 1)); }
            case FORGET -> { int i = t.indexOf('\n'); yield i < 0 ? null : LedgerActions.forgetLesson(level, t.substring(0, i), t.substring(i + 1)); }
            case WIDEN -> { int i = t.indexOf('\n'); yield i < 0 ? null : LedgerActions.widenLesson(level, t.substring(0, i), t.substring(i + 1)); }
            case DRAW_INTO -> {
                var tag = staff.getOrCreateTag();
                if (a.a() < 0 || StoreroomData.get(level).rooms().room(a.a()) == null) { tag.remove("AofRoom"); yield "New boxes join the room they touch"; }
                tag.putInt("AofRoom", a.a());
                yield "New boxes join " + StoreroomData.get(level).rooms().room(a.a()).name();
            }
            default -> null;
        };
        LedgerNet.show(p, view(p), false, msg == null ? "That can't be done" : msg);
    }

    private static String done(ServerLevel level, StoreroomData d, String m) { d.changed(level); return m; }

    /** A chest purpose that names one item must be near the player (a cheap check against a forged packet). */
    private static boolean near(ServerPlayer p, long pos) { return BlockPos.of(pos).distSqr(p.blockPosition()) < 96 * 96; }

    static Storerooms.Purpose purpose(String t) {
        if (t == null || t.isEmpty() || t.equals("none")) return null;
        int i = t.indexOf(' ');
        if (i < 0) return null;
        String kind = t.substring(0, i), v = t.substring(i + 1);
        return switch (kind) {
            case "category" -> Storerooms.Purpose.category(v);
            case "shape" -> Storerooms.Purpose.shape(v);
            case "item" -> ForgeRegistries.ITEMS.containsKey(new ResourceLocation(v)) ? Storerooms.Purpose.item(v) : null;
            default -> null;
        };
    }

    // ------------------------------------------------------------------ the snapshot
    static LedgerView view(ServerPlayer p) {
        ItemStack held = p.getMainHandItem().getItem() instanceof TravelerStaffItem ? p.getOffhandItem() : p.getMainHandItem();
        return view(p.serverLevel(), staff(p), held);
    }

    /** The snapshot for a player holding {@code staff} (and {@code held} in the other hand). */
    public static LedgerView view(ServerLevel level, ItemStack staff, ItemStack held) {
        String dim = level.dimension().location().toString();
        Storerooms rooms = StoreroomData.get(level).rooms();
        var index = StorageIndexData.get(level);
        PlacedStorage placed = PlacedStorage.get(level);
        LedgerView v = new LedgerView();

        // every chest that's the players' storage: in a room, or marked outside any room
        Map<Integer, Integer> counts = new HashMap<>();
        Set<Long> seen = new HashSet<>();
        for (var rec : index.registry().all()) {
            if (!rec.id().dimension().equals(dim) || rec.access() == Access.MISSING) continue;
            long pos = rec.id().pos();
            if (!seen.add(pos)) continue;
            BlockPos bp = BlockPos.of(pos);
            Integer room = rooms.roomAt(bp.getX(), bp.getY(), bp.getZ());
            boolean loaded = level.getChunkSource().getChunkNow(bp.getX() >> 4, bp.getZ() >> 4) != null;
            boolean marked = rooms.isMarked(pos);
            boolean ours = marked || (loaded && OrganizeChestsGoal.authorised(level, bp, placed));
            if (!ours || (room == null && !marked)) continue;
            int r = room == null ? -1 : room;
            counts.merge(r, 1, Integer::sum);
            String[] what = describe(level, rooms, rec, bp, loaded);
            v.chests.add(new LedgerView.Chest(r, pos, rooms.chestName(pos), what[0], Integer.parseInt(what[1]), marked));
        }
        for (var r : rooms.rooms()) {
            List<int[]> boxes = new ArrayList<>();
            for (var b : r.boxes()) boxes.add(new int[]{b.x1(), b.y1(), b.z1(), b.x2(), b.y2(), b.z2()});
            v.rooms.add(new LedgerView.Room(r.id(), r.name(), r.purpose() == null ? null : r.purpose().describe(),
                    r.overflow() == null ? null : rooms.chestName(r.overflow()), r.network(), counts.getOrDefault(r.id(), 0), boxes));
        }
        v.networks.addAll(rooms.networks());

        SortRulesData rules = SortRulesData.get(level);
        List<String> scopes = new ArrayList<>(List.of(SortRulesData.LOOSE, SortRulesData.WORLD));
        for (var r : rooms.rooms()) scopes.add("room:" + r.id());
        for (String sc : scopes)
            for (SortRules.Rule r : rules.lessons(sc)) {
                long dest;
                try { dest = Long.parseLong(r.dest()); } catch (NumberFormatException e) { continue; }
                v.lessons.add(new LedgerView.Lesson(sc, r.key(), lessonWhat(r.key()), "to " + rooms.chestName(dest), why(r)));
            }
        v.drawInto = staff.hasTag() && staff.getTag().contains("AofRoom") ? staff.getTag().getInt("AofRoom") : -1;
        if (!held.isEmpty()) { v.heldId = String.valueOf(ForgeRegistries.ITEMS.getKey(held.getItem())); v.heldName = held.getHoverName().getString(); }
        return v;
    }

    /** {what, tone}: set by the player (0), what it mostly holds (1), overflow (2), empty (3). */
    private static String[] describe(ServerLevel level, Storerooms rooms, com.aof.buddies.mind.storage.StorageRecord rec, BlockPos bp, boolean loaded) {
        long pos = rec.id().pos();
        for (var r : rooms.rooms()) if (Long.valueOf(pos).equals(r.overflow())) return new String[]{"Overflow", "2"};
        var pu = rooms.chestPurpose(pos);
        if (pu != null) return new String[]{pu.describe(), "0"};
        String frame = loaded ? OrganizeChestsGoal.frameLabel(level, bp) : null;
        if (frame != null) return new String[]{words(frame) + " (frame)", "0"};
        if (rec.contents().isEmpty()) return new String[]{"Empty, free", "3"};
        Map<String, Integer> cats = new HashMap<>();
        for (var e : rec.contents().entrySet()) {
            var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(e.getKey()));
            if (item == null) continue;
            cats.merge(com.aof.buddies.leafy.LeafyPlacer.category(new ItemStack(item)), 1, Integer::sum);
        }
        String top = cats.entrySet().stream().max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse("misc");
        return new String[]{"Mostly " + words(top).toLowerCase(Locale.ROOT), "1"};
    }

    private static String lessonWhat(String key) {
        if (key.startsWith("item:")) {
            var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(key.substring(5)));
            return item == null ? key.substring(5) : new ItemStack(item).getHoverName().getString();
        }
        if (key.startsWith("cat:")) return "All " + words(key.substring(4)).toLowerCase(Locale.ROOT);
        return key;
    }

    private static String why(SortRules.Rule r) {
        return switch (r.source()) {
            case PLAYER_RULE -> "you set it";
            case PLAYER_CORRECTION -> "you moved it there";
            case PLAYER_TRAINING -> "you put it away";
            default -> "Leafy noticed";
        };
    }

    static String words(String category) {
        String s = category.replace('_', ' ');
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    static void tell(ServerPlayer p, String m) { p.displayClientMessage(Component.literal(m).withStyle(ChatFormatting.GREEN), true); }
}
