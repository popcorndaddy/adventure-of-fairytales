package com.aof.buddies.leafy.client;

import com.aof.buddies.leafy.ledger.LedgerNet;
import com.aof.buddies.leafy.ledger.LedgerServer;
import com.aof.buddies.leafy.ledger.LedgerView;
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
 * The Storage Ledger, the simple one-page version the owner approved on 13 Dec (dev/storage_ledger): your marked
 * chests on the left page with what each is for; on the right, what Leafy learned (with Forget), or the chosen chest
 * (what it's for, rename, unmark, and what Leafy learned about it), or the "What is it for?" list.
 */
public final class LedgerScreen extends Screen {
    private static final ResourceLocation SHEET = new ResourceLocation("aof_buddies", "textures/gui/storage_ledger.png");
    private static final int SW = 512, SH = 256;
    private static final int[] BOOK = {0, 0, 256, 184}, UNDERLINE = {256, 20, 96, 4}, ICON_CHEST = {282, 0, 10, 10};
    private static final int INK = 0xFF3A2818, SOFT = 0xFF785E46, FAINT = 0xFFAA9274, RED = 0xFF96281E, GREEN = 0xFF3C6E32,
            BTN = 0xFFECDCBA, BTN_EDGE = 0xFF967450, SEL = 0xFFECDAB2, SEL_EDGE = 0xFFC4A678;
    private static final int L = 14, R = 134, PW = 106;

    private enum Page { LEARNED, CHEST, PURPOSE }

    private static LedgerView view = new LedgerView();
    private static String message = ""; private static long messageAt;

    private int bx, by;
    private Page page = Page.LEARNED;
    private long selected = Long.MIN_VALUE;
    private int chestPage, lessonPage, choicePage;
    private EditBox edit;
    private Runnable onEnter;
    private final List<Hit> hits = new ArrayList<>();
    private record Hit(int x, int y, int w, int h, Runnable run) {}

    private LedgerScreen() { super(Component.literal("Storage Ledger")); }

    /** From the server: open the ledger, or refresh it if it's open. */
    public static void show(LedgerView v, boolean open, String msg) {
        view = v;
        if (msg != null && !msg.isEmpty()) { message = msg; messageAt = System.currentTimeMillis(); }
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof LedgerScreen s) s.refreshed();
        else if (open) mc.setScreen(new LedgerScreen());
    }

    private void refreshed() {
        if (selected != Long.MIN_VALUE && view.chest(selected) == null) { selected = Long.MIN_VALUE; page = Page.LEARNED; }
    }

    @Override protected void init() { bx = (width - BOOK[2]) / 2; by = (height - BOOK[3]) / 2; }
    @Override public boolean isPauseScreen() { return false; }

    // ------------------------------------------------------------------ drawing helpers
    private void text(GuiGraphics g, String s, int x, int y, int col) { g.drawString(font, s, bx + x, by + y, col, false); }
    /** Wraps a note to the page and returns the y under it. */
    private int note(GuiGraphics g, String s, int x, int y, int col) {
        for (var line : font.split(Component.literal(s), PW)) { g.drawString(font, line, bx + x, by + y, col, false); y += 10; }
        return y;
    }
    private String fit(String s, int w) {
        if (font.width(s) <= w) return s;
        while (s.length() > 1 && font.width(s + "..") > w) s = s.substring(0, s.length() - 1);
        return s + "..";
    }
    private void title(GuiGraphics g, int x, String s) {
        s = fit(s, PW);
        text(g, s, x + (PW - font.width(s)) / 2, 10, INK);
        g.blit(SHEET, bx + x + (PW - UNDERLINE[2]) / 2, by + 21, UNDERLINE[0], UNDERLINE[1], UNDERLINE[2], UNDERLINE[3], SW, SH);
    }
    private void box(GuiGraphics g, int x, int y, int w, int h, int fill, int edge) {
        g.fill(bx + x, by + y, bx + x + w, by + y + h, edge);
        g.fill(bx + x + 1, by + y + 1, bx + x + w - 1, by + y + h - 1, fill);
    }
    private int button(GuiGraphics g, int x, int y, String s, Runnable run) {
        int w = font.width(s) + 8;
        box(g, x, y, w, 12, BTN, BTN_EDGE);
        text(g, s, x + 4, y + 2, INK);
        hits.add(new Hit(bx + x, by + y, w, 12, run));
        return w;
    }
    private void hit(int x, int y, int w, int h, Runnable run) { hits.add(new Hit(bx + x, by + y, w, h, run)); }
    private static int pages(int n, int per) { return Math.max(1, (n + per - 1) / per); }
    private void pager(GuiGraphics g, int x, int page, int pages, java.util.function.IntConsumer set) {
        if (pages <= 1) return;
        text(g, "Page " + (page + 1) + " of " + pages, x, 142, FAINT);
        if (page > 0) { text(g, "<", x + 74, 142, RED); hit(x + 72, 140, 10, 11, () -> set.accept(page - 1)); }
        if (page < pages - 1) { text(g, ">", x + 88, 142, RED); hit(x + 86, 140, 10, 11, () -> set.accept(page + 1)); }
    }
    private static void ask(int kind, long pos, String text) { LedgerNet.ask(new LedgerNet.Act(kind, pos, text == null ? "" : text)); }

    // ------------------------------------------------------------------ render
    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g);
        hits.clear();
        RenderSystem.enableBlend();
        g.blit(SHEET, bx, by, BOOK[0], BOOK[1], BOOK[2], BOOK[3], SW, SH);
        drawChests(g);
        switch (page) {
            case CHEST -> drawChest(g);
            case PURPOSE -> drawPurpose(g);
            default -> drawLearned(g);
        }
        if (edit != null) edit.render(g, mx, my, pt);
        if (!message.isEmpty() && System.currentTimeMillis() - messageAt < 3000)
            g.drawString(font, message, (width - font.width(message)) / 2, by + BOOK[3] + 6, 0xFFDCD2BE, false);
        super.render(g, mx, my, pt);
    }

    private void drawChests(GuiGraphics g) {
        title(g, L, "Your chests");
        List<LedgerView.Chest> cs = view.chests;
        if (cs.isEmpty()) {
            note(g, "Sneak-right-click a chest with the staff to mark it.", L, note(g, "No chests marked yet.", L, 30, SOFT) + 5, FAINT);
            return;
        }
        int per = 5, pages = pages(cs.size(), per);
        chestPage = Math.min(chestPage, pages - 1);
        int y = 29;
        for (int i = chestPage * per; i < Math.min(cs.size(), (chestPage + 1) * per); i++) {
            var c = cs.get(i);
            boolean sel = c.pos() == selected && page != Page.LEARNED;
            if (sel) box(g, L - 4, y - 3, PW + 4, 21, SEL, SEL_EDGE);
            g.blit(SHEET, bx + L, by + y + 1, ICON_CHEST[0], ICON_CHEST[1], ICON_CHEST[2], ICON_CHEST[3], SW, SH);
            text(g, fit(c.name(), PW - 16), L + 14, y, sel ? RED : INK);
            text(g, fit(c.what(), PW - 16), L + 14, y + 9, c.tone() == 0 ? GREEN : c.tone() == 3 ? FAINT : SOFT);
            hit(L - 4, y - 3, PW + 4, 21, () -> { selected = c.pos(); page = Page.CHEST; closeEdit(); });
            y += 22;
        }
        pager(g, L, chestPage, pages, p -> chestPage = p);
    }

    private void drawLearned(GuiGraphics g) {
        title(g, R, "What Leafy learned");
        List<LedgerView.Lesson> ls = view.lessons;
        if (ls.isEmpty()) {
            note(g, "Nothing yet. Put things where you want them and Leafy remembers.", R, 30, SOFT);
        }
        int per = 4, pages = pages(ls.size(), per);
        lessonPage = Math.min(lessonPage, pages - 1);
        int y = 29;
        for (int i = lessonPage * per; i < Math.min(ls.size(), (lessonPage + 1) * per); i++) {
            var l = ls.get(i);
            text(g, fit(l.what(), 70), R, y, INK);
            button(g, R + 74, y - 2, "Forget", () -> ask(LedgerServer.FORGET, 0, l.key()));
            text(g, fit("in " + l.to(), PW), R, y + 11, SOFT);
            y += 25;
        }
        if (pages > 1) pager(g, R, lessonPage, pages, p -> lessonPage = p);
        else if (!view.chests.isEmpty()) { text(g, "Pick a chest on the", R, 132, FAINT); text(g, "left to change it", R, 141, FAINT); }
    }

    private void drawChest(GuiGraphics g) {
        var c = view.chest(selected);
        if (c == null) { page = Page.LEARNED; return; }
        title(g, R, c.name());
        text(g, "For", R, 30, SOFT);
        text(g, fit(c.tone() == 0 ? c.what() : c.tone() == 3 ? "anything" : "anything (" + c.what().toLowerCase() + ")", PW - 26), R + 26, 30, c.tone() == 0 ? GREEN : SOFT);
        button(g, R, 44, "What it's for", () -> { choicePage = 0; page = Page.PURPOSE; });
        int x = R + button(g, R, 60, "Rename", () -> startEdit(c.name(), s -> ask(LedgerServer.RENAME, c.pos(), s))) + 3;
        button(g, x, 60, "Unmark", () -> ask(LedgerServer.UNMARK, c.pos(), null));
        List<LedgerView.Lesson> ls = view.lessonsFor(c.pos());
        if (!ls.isEmpty()) {
            text(g, "Leafy learned", R, 82, SOFT);
            int y = 93;
            for (int i = 0; i < Math.min(3, ls.size()); i++) {
                var l = ls.get(i);
                text(g, fit(l.what(), 70), R, y, INK);
                button(g, R + 74, y - 2, "Forget", () -> ask(LedgerServer.FORGET, 0, l.key()));
                y += 15;
            }
            if (ls.size() > 3) text(g, "and " + (ls.size() - 3) + " more", R, y, FAINT);
        }
        text(g, "Back", R + 80, 142, FAINT);
        hit(R + 78, 140, 26, 11, () -> page = Page.LEARNED);
    }

    private void drawPurpose(GuiGraphics g) {
        var c = view.chest(selected);
        if (c == null) { page = Page.LEARNED; return; }
        title(g, R, "What is it for?");
        String[][] cs = LedgerServer.CHOICES;
        int per = 8, pages = pages(cs.length, per);
        int y = 29;
        for (int i = choicePage * per; i < Math.min(cs.length, (choicePage + 1) * per); i++) {
            String[] o = cs[i];
            boolean on = c.tone() == 0 && o[0].equals(c.what());
            box(g, R, y + 1, 6, 6, on ? RED : 0xFFF0E2C4, 0xFF967450);
            text(g, fit(o[0], PW - 10), R + 9, y, on ? RED : INK);
            hit(R, y, PW, 9, () -> ask(LedgerServer.PURPOSE, c.pos(), o[1]));
            y += 10;
        }
        text(g, "more...", R + 9, y, FAINT);
        hit(R + 9, y - 1, 40, 10, () -> choicePage = (choicePage + 1) % pages);
        box(g, R, 122, 18, 18, 0xFFD6C4A0, 0xFF8C6E4C);
        if (!view.heldId.isEmpty()) {
            var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(view.heldId));
            if (item != null) g.renderItem(new ItemStack(item), bx + R + 1, by + 123);
            text(g, "The item in", R + 22, 124, INK); text(g, "your hand", R + 22, 133, INK);
            hit(R, 122, 90, 18, () -> ask(LedgerServer.PURPOSE, c.pos(), "item " + view.heldId));
        } else { text(g, "Hold an item in", R + 22, 124, FAINT); text(g, "your other hand", R + 22, 133, FAINT); }
        button(g, R, 145, "Nothing", () -> ask(LedgerServer.PURPOSE, c.pos(), "none"));
        button(g, R + 74, 145, "Done", () -> page = Page.CHEST);
    }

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
                closeEdit();
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0f));
                h.run.run();
                return true;
            }
        }
        closeEdit();
        return super.mouseClicked(mx, my, button);
    }
}
