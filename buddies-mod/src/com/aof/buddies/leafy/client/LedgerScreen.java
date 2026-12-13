package com.aof.buddies.leafy.client;

import com.aof.buddies.leafy.ledger.LedgerNet;
import com.aof.buddies.leafy.ledger.LedgerServer;
import com.aof.buddies.leafy.ledger.LedgerView;
import com.aof.buddies.mind.storage.Storerooms;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/**
 * The Storage Ledger (owner approved the mock-ups on 13 Dec, dev/storage_ledger): your storerooms on the left page,
 * the chosen room on the right, with three side tabs (Chests, Lessons, Shape) and the Purpose, Network and Rename
 * pages. Everything it changes is asked of the server, which checks it and sends the ledger back.
 */
public final class LedgerScreen extends Screen {
    private static final ResourceLocation SHEET = new ResourceLocation("aof_buddies", "textures/gui/storage_ledger.png");
    private static final int SW = 512, SH = 256;
    private static final int[] BOOK = {0, 0, 256, 184}, TAB = {256, 0, 24, 18}, UNDERLINE = {256, 20, 96, 4},
            ARROW_PREV = {322, 0, 11, 7}, ARROW_NEXT = {334, 0, 11, 7},
            ICON_CHESTS = {282, 0, 10, 10}, ICON_LESSONS = {294, 0, 9, 10}, ICON_SHAPE = {305, 0, 10, 10}, ICON_LOOSE = {348, 0, 10, 10};
    private static final int INK = 0xFF3A2818, SOFT = 0xFF785E46, FAINT = 0xFFAA9274, RED = 0xFF96281E, GREEN = 0xFF3C6E32,
            BTN = 0xFFECDCBA, BTN_ON = 0xFFD6BE92, BTN_EDGE = 0xFF967450, SEL = 0xFFECDAB2, SEL_EDGE = 0xFFC4A678;
    private static final int L = 16, R = 136, PW = 104;                 // page text columns and width, from the book's corner

    private static final String[][] KINDS = {
            {"building", "Building"}, {"minerals", "Minerals"}, {"provisions", "Food and farming"}, {"gear", "Tools and weapons"},
            {"books", "Books"}, {"misc", "Odds and ends"}, {"blocks", "Blocks"}, {"lighting", "Lights"}, {"decor", "Decoration"},
            {"redstone", "Redstone"}, {"gems", "Gems"}, {"food", "Food"}, {"farming", "Farming"}, {"potions", "Potions"},
            {"weapons", "Weapons"}, {"armor", "Armor"}, {"tools", "Tools"}, {"trinkets", "Trinkets"}, {"enchanted_books", "Enchanted books"},
            {"mob_drops", "Mob drops"}, {"workstations", "Workstations"}};
    private static final String[][] SHAPES = {
            {"minecraft:logs", "Logs"}, {"forge:ingots", "Ingots"}, {"minecraft:planks", "Planks"}, {"forge:ores", "Ores"},
            {"forge:gems", "Gems"}, {"forge:dusts", "Dusts"}, {"forge:nuggets", "Nuggets"}, {"forge:seeds", "Seeds"},
            {"forge:stone", "Stone"}, {"forge:cobblestone", "Cobblestone"}, {"minecraft:wool", "Wool"}, {"forge:crops", "Crops"}};

    private enum Tab { ROOM, CHESTS, LESSONS, SHAPE }
    private enum Page { TAB, PURPOSE, NETWORK, PICK_OVERFLOW, PICK_MERGE }

    private static LedgerView view = new LedgerView();
    private static String message = ""; private static long messageAt;

    private int bx, by;
    private int selected = Integer.MIN_VALUE;          // room id, or -1 for "Not in a room"
    private Tab tab = Tab.ROOM;
    private Page page = Page.TAB;
    private long chestSel = Long.MIN_VALUE, purposeChest = Long.MIN_VALUE;   // purpose page: for this chest, or the room
    private int listPage, chestPage, lessonPage, boxPage, kindPage, shapePage;
    private EditBox edit;
    private Runnable onEnter;
    private final List<Hit> hits = new ArrayList<>();

    private record Hit(int x, int y, int w, int h, Runnable run) {}

    private LedgerScreen() { super(Component.literal("Storage Ledger")); }

    /** From the server: open the ledger, or refresh it if it's already open. */
    public static void show(LedgerView v, boolean open, String msg) {
        view = v;
        if (msg != null && !msg.isEmpty()) { message = msg; messageAt = System.currentTimeMillis(); }
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof LedgerScreen s) s.refreshed();
        else if (open) mc.setScreen(new LedgerScreen());
    }

    private void refreshed() {
        if (selected != -1 && view.room(selected) == null) selected = Integer.MIN_VALUE;
        if (selected == Integer.MIN_VALUE) selected = view.rooms.isEmpty() ? -1 : view.rooms.get(0).id();
    }

    @Override
    protected void init() {
        bx = (width - BOOK[2]) / 2; by = (height - BOOK[3]) / 2;
        refreshed();
    }

    @Override public boolean isPauseScreen() { return false; }

    // ------------------------------------------------------------------ drawing helpers
    private void sprite(GuiGraphics g, int[] s, int x, int y) { g.blit(SHEET, x, y, (float) s[0], (float) s[1], s[2], s[3], SW, SH); }
    private void text(GuiGraphics g, String s, int x, int y, int col) { g.drawString(font, s, bx + x, by + y, col, false); }
    private String fit(String s, int w) {
        if (font.width(s) <= w) return s;
        while (s.length() > 1 && font.width(s + "..") > w) s = s.substring(0, s.length() - 1);
        return s + "..";
    }
    private void title(GuiGraphics g, int x, String s) {
        s = fit(s, PW);
        text(g, s, x + (PW - font.width(s)) / 2, 10, INK);
        sprite(g, UNDERLINE, bx + x + (PW - UNDERLINE[2]) / 2, by + 21);
    }
    private void box(GuiGraphics g, int x, int y, int w, int h, int fill, int edge) {
        g.fill(bx + x, by + y, bx + x + w, by + y + h, edge);
        g.fill(bx + x + 1, by + y + 1, bx + x + w - 1, by + y + h - 1, fill);
    }
    private int button(GuiGraphics g, int x, int y, String s, boolean on, Runnable run) {
        int w = font.width(s) + 8;
        box(g, x, y, w, 12, on ? BTN_ON : BTN, BTN_EDGE);
        text(g, s, x + 4, y + 2, on ? RED : INK);
        hit(x, y, w, 12, run);
        return w;
    }
    private void hit(int x, int y, int w, int h, Runnable run) { hits.add(new Hit(bx + x, by + y, w, h, run)); }
    private void arrows(GuiGraphics g, int x, int page, int pages, java.util.function.IntConsumer set) {
        if (pages <= 1) return;
        if (page > 0) { sprite(g, ARROW_PREV, bx + x, by + 145); hit(x, 143, 11, 11, () -> set.accept(page - 1)); }
        if (page < pages - 1) { sprite(g, ARROW_NEXT, bx + x + PW - 11, by + 145); hit(x + PW - 11, 143, 11, 11, () -> set.accept(page + 1)); }
    }
    private static int pages(int n, int per) { return Math.max(1, (n + per - 1) / per); }

    private static void ask(int kind, int a, int b, long pos, String text) { LedgerNet.ask(new LedgerNet.Act(kind, a, b, pos, text == null ? "" : text)); }

    // ------------------------------------------------------------------ render
    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        hits.clear();
        RenderSystem.enableBlend();
        boolean loose = selected == -1;
        Tab[] tabs = loose ? new Tab[]{Tab.ROOM, Tab.CHESTS, Tab.LESSONS} : Tab.values();
        for (int i = 1; i < tabs.length; i++) {            // the tabs tuck behind the page block
            Tab t = tabs[i];
            boolean on = tab == t && page == Page.TAB;
            int x = bx + 248 + (on ? 2 : 0), y = by + 16 + (i - 1) * 20;
            sprite(g, TAB, x, y);
            sprite(g, t == Tab.CHESTS ? ICON_CHESTS : t == Tab.LESSONS ? ICON_LESSONS : ICON_SHAPE, x + 9, y + 4);
            hits.add(new Hit(x, y, TAB[2], TAB[3], () -> { tab = on ? Tab.ROOM : t; page = Page.TAB; chestSel = Long.MIN_VALUE; }));
        }
        sprite(g, BOOK, bx, by);
        drawLeft(g);
        switch (page) {
            case PURPOSE -> drawPurpose(g);
            case NETWORK -> drawNetwork(g);
            case PICK_OVERFLOW -> drawChests(g, true);
            case PICK_MERGE -> { title(g, R, "Merge into..."); text(g, "Pick a room on the", R, 30, SOFT); text(g, "left page.", R, 39, SOFT);
                button(g, R, 136, "Cancel", false, () -> page = Page.TAB); }
            default -> {
                switch (tab) {
                    case CHESTS -> drawChests(g, false);
                    case LESSONS -> drawLessons(g);
                    case SHAPE -> { if (!loose) drawShape(g); else drawRoom(g); }
                    default -> drawRoom(g);
                }
            }
        }
        if (edit != null) edit.render(g, mx, my, pt);
        if (!message.isEmpty() && System.currentTimeMillis() - messageAt < 3000)
            g.drawString(font, message, (width - font.width(message)) / 2, by + BOOK[3] + 6, 0xFFDCD2BE, false);
        super.render(g, mx, my, pt);
    }

    private void drawLeft(GuiGraphics g) {
        title(g, L, "Storerooms");
        List<Integer> ids = new ArrayList<>();
        for (var r : view.rooms) ids.add(r.id());
        if (!view.chestsIn(-1).isEmpty() || view.rooms.isEmpty()) ids.add(-1);
        int per = 4, pages = pages(ids.size(), per);
        listPage = Math.min(listPage, pages - 1);
        int y = 30;
        for (int i = listPage * per; i < Math.min(ids.size(), (listPage + 1) * per); i++) {
            int id = ids.get(i);
            var r = view.room(id);
            String name = id == -1 ? "Not in a room" : r.name();
            int n = id == -1 ? view.chestsIn(-1).size() : r.chests();
            boolean sel = id == selected;
            if (sel) box(g, L - 4, y - 3, PW + 6, 21, SEL, SEL_EDGE);
            sprite(g, id == -1 ? ICON_LOOSE : ICON_CHESTS, bx + L, by + y + 1);
            text(g, fit(name, PW - 14), L + 14, y, sel ? RED : INK);
            text(g, n + (n == 1 ? " chest" : " chests"), L + 14, y + 9, SOFT);
            final int pick = id;
            hit(L - 4, y - 3, PW + 6, 21, () -> {
                if (page == Page.PICK_MERGE) {
                    if (pick >= 0 && pick != selected) { ask(LedgerServer.MERGE, selected, pick, 0, null); selected = pick; }
                    page = Page.TAB; return;
                }
                selected = pick; page = Page.TAB; tab = Tab.ROOM; chestSel = Long.MIN_VALUE; chestPage = lessonPage = boxPage = 0; closeEdit();
            });
            y += 22;
        }
        y = Math.max(y, 30 + per * 22);
        if (!view.networks.isEmpty()) {
            text(g, "Networks", L, y + 2, INK);
            int ny = y + 12;
            for (String net : view.networks) {
                if (ny > 140) break;
                text(g, fit(net, PW - 4), L + 4, ny, SOFT);
                hit(L + 4, ny - 1, PW - 4, 9, () -> startEdit(net, s -> ask(LedgerServer.RENAME_NETWORK, 0, 0, 0, net + "\n" + s)));
                ny += 9;
            }
        }
        arrows(g, L, listPage, pages, p -> listPage = p);
    }

    private void drawRoom(GuiGraphics g) {
        if (selected == -1) {
            title(g, R, "Not in a room");
            text(g, "Marked chests outside", R, 30, SOFT);
            text(g, "every room. Leafy uses", R, 39, SOFT);
            text(g, "them; room lessons", R, 48, SOFT);
            text(g, "don't reach them.", R, 57, SOFT);
            text(g, "Draw a room around", R, 74, FAINT);
            text(g, "them with the staff.", R, 83, FAINT);
            return;
        }
        var r = view.room(selected);
        if (r == null) return;
        title(g, R, r.name());
        text(g, "For", R, 30, SOFT);      text(g, fit(r.purpose() == null ? "anything" : r.purpose(), PW - 50), R + 50, 30, INK);
        text(g, "Overflow", R, 41, SOFT); text(g, fit(r.overflow() == null ? "none" : r.overflow(), PW - 50), R + 50, 41, INK);
        text(g, "Network", R, 52, SOFT);  text(g, fit(r.network() == null ? "none" : r.network(), PW - 50), R + 50, 52, INK);
        hit(R, 51, PW, 10, () -> page = Page.NETWORK);
        text(g, r.chests() + (r.chests() == 1 ? " chest, " : " chests, ") + r.boxes().size() + (r.boxes().size() == 1 ? " box" : " boxes"), R, 66, FAINT);
        int x = R + button(g, R, 82, "Rename", false, () -> startEdit(r.name(), s -> ask(LedgerServer.RENAME_ROOM, r.id(), 0, 0, s))) + 3;
        button(g, x, 82, "Purpose", false, () -> { purposeChest = Long.MIN_VALUE; kindPage = shapePage = 0; page = Page.PURPOSE; });
        x = R + button(g, R, 97, "Overflow", false, () -> { page = Page.PICK_OVERFLOW; chestPage = 0; }) + 3;
        button(g, x, 97, "Merge", false, () -> page = Page.PICK_MERGE);
        boolean into = view.drawInto == r.id();
        button(g, R, 112, "Draw boxes here", into, () -> ask(LedgerServer.DRAW_INTO, into ? -1 : r.id(), 0, 0, null));
        if (into) { text(g, "New staff boxes", R, 132, FAINT); text(g, "join this room", R, 141, FAINT); }
        else { text(g, "New staff boxes join", R, 132, FAINT); text(g, "the room they touch", R, 141, FAINT); }
    }

    private void drawChests(GuiGraphics g, boolean pickOverflow) {
        List<LedgerView.Chest> cs = view.chestsIn(selected);
        title(g, R, pickOverflow ? "Pick overflow" : "Chests");
        int per = 5, pages = pages(cs.size(), per);
        chestPage = Math.min(chestPage, pages - 1);
        if (cs.isEmpty()) { text(g, "No chests here yet.", R, 30, SOFT); text(g, "Sneak-use the staff on", R, 44, FAINT); text(g, "a chest to mark it.", R, 53, FAINT); }
        int y = 29;
        for (int i = chestPage * per; i < Math.min(cs.size(), (chestPage + 1) * per); i++) {
            var c = cs.get(i);
            boolean sel = c.pos() == chestSel;
            if (sel) box(g, R - 3, y - 2, PW + 4, 20, SEL, SEL_EDGE);
            sprite(g, c.marked() ? ICON_CHESTS : ICON_LOOSE, bx + R, by + y + 1);
            text(g, fit(c.name(), PW - 14), R + 14, y, INK);
            int col = switch (c.tone()) { case 0 -> GREEN; case 2 -> RED; case 3 -> FAINT; default -> SOFT; };
            text(g, fit(c.what(), PW - 14), R + 14, y + 9, col);
            hit(R - 3, y - 2, PW + 4, 20, () -> {
                if (pickOverflow) { ask(LedgerServer.OVERFLOW, selected, 0, c.pos(), null); page = Page.TAB; tab = Tab.ROOM; return; }
                if (sel) startEdit(c.name(), s -> ask(LedgerServer.NAME_CHEST, 0, 0, c.pos(), s));   // click it again to rename it
                else chestSel = c.pos();
            });
            y += 21;
        }
        if (pickOverflow) {
            int x = R + button(g, R, 136, "None", false, () -> { ask(LedgerServer.OVERFLOW, selected, 0, Long.MIN_VALUE, null); page = Page.TAB; }) + 3;
            button(g, x, 136, "Cancel", false, () -> page = Page.TAB);
        } else if (chestSel != Long.MIN_VALUE) {
            long pos = chestSel;
            LedgerView.Chest c = cs.stream().filter(k -> k.pos() == pos).findFirst().orElse(null);
            if (c != null) {
                int x = R + button(g, R, 136, "Purpose", false, () -> { purposeChest = pos; kindPage = shapePage = 0; page = Page.PURPOSE; }) + 3;
                if (c.marked()) button(g, x, 136, "Unmark", false, () -> { ask(LedgerServer.UNMARK, 0, 0, pos, null); chestSel = Long.MIN_VALUE; });
            }
        }
        if (!pickOverflow && chestSel == Long.MIN_VALUE && !cs.isEmpty()) text(g, "Click a chest to choose", R, 140, FAINT);
        arrows(g, R, chestPage, pages, p -> chestPage = p);
    }

    private void drawLessons(GuiGraphics g) {
        String scope = selected == -1 ? "loose" : "room:" + selected;
        List<LedgerView.Lesson> ls = new ArrayList<>(view.lessonsIn(scope));
        ls.addAll(view.lessonsIn("world"));
        title(g, R, "Lessons");
        int per = 3, pages = pages(ls.size(), per);
        lessonPage = Math.min(lessonPage, pages - 1);
        if (ls.isEmpty()) { text(g, "Nothing learned here", R, 30, SOFT); text(g, "yet. Put things where", R, 44, FAINT); text(g, "you want them and", R, 53, FAINT); text(g, "Leafy remembers.", R, 62, FAINT); }
        int y = 29;
        for (int i = lessonPage * per; i < Math.min(ls.size(), (lessonPage + 1) * per); i++) {
            var l = ls.get(i);
            boolean everywhere = l.scope().equals("world");
            text(g, fit(l.what(), PW), R, y, INK);
            text(g, fit(everywhere ? l.to() + ", everywhere" : l.to(), PW), R, y + 9, SOFT);
            int x = R;
            if (!everywhere) x += button(g, R, y + 19, "Everywhere", false, () -> ask(LedgerServer.WIDEN, 0, 0, 0, l.scope() + "\n" + l.key())) + 3;
            button(g, x, y + 19, "Forget", false, () -> ask(LedgerServer.FORGET, 0, 0, 0, l.scope() + "\n" + l.key()));
            y += 36;
        }
        text(g, selected == -1 ? "Learned outside rooms" : "Learned in this room", R, 138, FAINT);
        arrows(g, R, lessonPage, pages, p -> lessonPage = p);
    }

    private void drawShape(GuiGraphics g) {
        var r = view.room(selected);
        if (r == null) return;
        title(g, R, "Room shape");
        // the boxes seen from above, drawn as one outline (Storerooms.outline of the boxes flattened to one layer)
        List<Storerooms.Box> flat = new ArrayList<>();
        int minX = Integer.MAX_VALUE, minZ = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE, maxZ = Integer.MIN_VALUE;
        for (int[] b : r.boxes()) {
            flat.add(new Storerooms.Box(b[0], 0, b[2], b[3], 0, b[5]));
            minX = Math.min(minX, b[0]); minZ = Math.min(minZ, b[2]); maxX = Math.max(maxX, b[3] + 1); maxZ = Math.max(maxZ, b[5] + 1);
        }
        int mapW = 88, mapH = 30;
        double s = Math.min(mapW / (double) Math.max(1, maxX - minX), mapH / (double) Math.max(1, maxZ - minZ));
        int ox = bx + R + 8, oy = by + 30;
        for (int[] e : Storerooms.outline(flat)) {
            if (e[1] != 0 || e[4] != 0) continue;                     // the floor's outline only
            int x1 = ox + (int) Math.round((e[0] - minX) * s), z1 = oy + (int) Math.round((e[2] - minZ) * s);
            int x2 = ox + (int) Math.round((e[3] - minX) * s), z2 = oy + (int) Math.round((e[5] - minZ) * s);
            if (x1 == x2) g.fill(x1, Math.min(z1, z2), x1 + 1, Math.max(z1, z2) + 1, 0xFF3C96DC);
            else g.fill(Math.min(x1, x2), z1, Math.max(x1, x2) + 1, z1 + 1, 0xFF3C96DC);
        }
        int per = 2, pages = pages(r.boxes().size(), per);
        boxPage = Math.min(boxPage, pages - 1);
        int y = 68;
        for (int i = boxPage * per; i < Math.min(r.boxes().size(), (boxPage + 1) * per); i++) {
            int[] b = r.boxes().get(i);
            text(g, "Box " + (i + 1) + "  " + (b[3] - b[0] + 1) + " x " + (b[4] - b[1] + 1) + " x " + (b[5] - b[2] + 1), R, y, INK);
            final int idx = i;
            button(g, R, y + 10, "Remove", false, () -> ask(LedgerServer.REMOVE_BOX, r.id(), idx, 0, null));
            y += 28;
        }
        boolean into = view.drawInto == r.id();
        button(g, R, 126, "Draw boxes here", into, () -> ask(LedgerServer.DRAW_INTO, into ? -1 : r.id(), 0, 0, null));
        text(g, "Seen from above", R, 141, FAINT);
        arrows(g, R, boxPage, pages, p -> boxPage = p);
    }

    private void drawPurpose(GuiGraphics g) {
        boolean forChest = purposeChest != Long.MIN_VALUE;
        String current;
        if (forChest) {
            LedgerView.Chest c = view.chests.stream().filter(k -> k.pos() == purposeChest).findFirst().orElse(null);
            current = c != null && c.tone() == 0 ? c.what() : null;
        } else { var r = view.room(selected); current = r == null ? null : r.purpose(); }
        title(g, R, "What is it for?");
        text(g, "A kind of thing", R, 28, SOFT);
        int y = 38;
        for (int i = kindPage * 3; i < Math.min(KINDS.length, kindPage * 3 + 3); i++) {
            String[] k = KINDS[i];
            boolean on = k[1].equals(current) || words(k[0]).equals(current);
            radio(g, R, y, k[1], on, () -> setPurpose("category " + k[0]));
            y += 10;
        }
        text(g, "more...", R + 9, 68, FAINT);
        hit(R + 9, 67, 40, 9, () -> kindPage = (kindPage + 1) % pages(KINDS.length, 3));
        text(g, "Things of one shape", R, 82, SOFT);
        y = 92;
        for (int i = shapePage * 2; i < Math.min(SHAPES.length, shapePage * 2 + 2); i++) {
            String[] s = SHAPES[i];
            radio(g, R, y, s[1], s[1].equals(current), () -> setPurpose("shape " + s[0]));
            y += 10;
        }
        text(g, "more...", R + 60, 102, FAINT);
        hit(R + 60, 101, 40, 9, () -> shapePage = (shapePage + 1) % pages(SHAPES.length, 2));
        if (forChest) {
            text(g, "One item", R, 116, SOFT);
            box(g, R, 125, 18, 18, 0xFFD6C4A0, 0xFF8C6E4C);
            if (!view.heldId.isEmpty()) {
                var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(view.heldId));
                if (item != null) g.renderItem(new ItemStack(item), bx + R + 1, by + 126);
                text(g, "Use held item", R + 22, 130, INK);
                hit(R, 125, 90, 18, () -> setPurpose("item " + view.heldId));
            } else text(g, "Hold an item", R + 22, 130, FAINT);
        }
        int x = R + button(g, R, forChest ? 146 : 120, "None", current == null, () -> setPurpose("none")) + 3;
        button(g, R + 74, 146, "Done", false, () -> page = Page.TAB);
    }

    private void radio(GuiGraphics g, int x, int y, String label, boolean on, Runnable run) {
        box(g, x, y + 1, 6, 6, on ? RED : 0xFFF0E2C4, 0xFF967450);
        text(g, fit(label, PW - 10), x + 9, y, on ? RED : INK);
        hit(x, y, PW, 9, run);
    }

    private void setPurpose(String what) {
        if (purposeChest != Long.MIN_VALUE) ask(LedgerServer.CHEST_PURPOSE, 0, 0, purposeChest, what);
        else ask(LedgerServer.ROOM_PURPOSE, selected, 0, 0, what);
    }

    private void drawNetwork(GuiGraphics g) {
        var r = view.room(selected);
        if (r == null) { page = Page.TAB; return; }
        title(g, R, "Network");
        int y = 30;
        radio(g, R, y, "None", r.network() == null, () -> { ask(LedgerServer.NETWORK, r.id(), 0, 0, ""); page = Page.TAB; });
        y += 11;
        for (String n : view.networks) {
            if (y > 118) break;
            radio(g, R, y, n, n.equals(r.network()), () -> { ask(LedgerServer.NETWORK, r.id(), 0, 0, n); page = Page.TAB; });
            y += 11;
        }
        button(g, R, 126, "New network", false, () -> startEdit("Network " + (view.networks.size() + 1), s -> { ask(LedgerServer.NETWORK, r.id(), 0, 0, s); page = Page.TAB; }));
        text(g, "A name for rooms", R, 141, FAINT);
        text(g, "that belong together", R, 150, FAINT);
    }

    private static String words(String c) { String s = c.replace('_', ' '); return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1); }

    // ------------------------------------------------------------------ input
    private void startEdit(String start, java.util.function.Consumer<String> done) {
        closeEdit();
        edit = new EditBox(font, bx + R - 2, by + 8, PW + 4, 13, Component.literal("Name"));
        edit.setMaxLength(24);
        edit.setValue(start);
        edit.setFocused(true);
        addRenderableWidget(edit);
        setFocused(edit);
        onEnter = () -> { String v = edit.getValue().strip(); if (!v.isEmpty()) done.accept(v); closeEdit(); };
    }

    private void closeEdit() { if (edit != null) { removeWidget(edit); edit = null; onEnter = null; } }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (edit != null) {
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) { onEnter.run(); return true; }
            if (key == GLFW.GLFW_KEY_ESCAPE) { closeEdit(); return true; }
            return edit.keyPressed(key, scan, mods) || edit.canConsumeInput() || super.keyPressed(key, scan, mods);
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (edit != null && edit.mouseClicked(mx, my, button)) return true;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (mx >= h.x && mx < h.x + h.w && my >= h.y && my < h.y + h.h) {
                if (edit != null && h.run != onEnter) closeEdit();
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0f));
                h.run.run();
                return true;
            }
        }
        if (edit != null) closeEdit();
        return super.mouseClicked(mx, my, button);
    }
}
