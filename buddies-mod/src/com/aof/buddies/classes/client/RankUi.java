package com.aof.buddies.classes.client;

import com.aof.buddies.BuddiesMod;
import com.aof.buddies.classes.ClassData;
import com.aof.buddies.classes.PathRanks;
import com.aof.buddies.classes.PlayerClass;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

/**
 * Seeing your rank: Alt+V and a tab on the side of the inventory open the path screen; on a rank-up a tab slides in at
 * the right edge of the screen for a few seconds, and the inventory tab wears a small gold badge until you've looked.
 */
public final class RankUi {
    private RankUi() {}

    /** Opens the path screen to look at your rank (Alt+V; rebind under Controls). */
    public static final KeyMapping VIEW = new KeyMapping("key.aof_buddies.path_screen", KeyConflictContext.IN_GAME, KeyModifier.ALT,
            InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, "key.categories.aof_buddies");

    static boolean unseen;                 // a rank-up you haven't opened the screen for yet
    private static long noticeAt = -1;
    private static PlayerClass noticeClass;
    private static int noticeRank;
    private static final Map<String, Integer> last = new HashMap<>();
    private static boolean primed;
    static final float NOTICE = 7f;        // seconds on screen

    public static void init(IEventBus mod) {
        mod.addListener((RegisterGuiOverlaysEvent e) -> e.registerAboveAll("rank_notice", (gui, g, pt, w, h) -> notice(g, w, h)));
        MinecraftForge.EVENT_BUS.addListener(RankUi::tick);
        MinecraftForge.EVENT_BUS.addListener(RankUi::tabDraw);
        MinecraftForge.EVENT_BUS.addListener(RankUi::tabClick);
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.client.event.ClientPlayerNetworkEvent.LoggingOut e) -> forget());
    }

    /** New progress from the server: a higher rank on your current path than before shows the notice. */
    public static void received(Map<String, Integer> xp) {
        var p = Minecraft.getInstance().player;
        PlayerClass c = p == null ? null : ClassData.KNOWN.get(p.getUUID());
        if (primed && c != null) {
            int before = PathRanks.rankFor(last.getOrDefault(c.id, 0)), now = PathRanks.rankFor(xp.getOrDefault(c.id, 0));
            if (now > before) { noticeAt = System.nanoTime(); noticeClass = c; noticeRank = now; unseen = true; }
        }
        last.clear(); last.putAll(xp); primed = true;
    }

    public static void forget() { last.clear(); primed = false; unseen = false; noticeAt = -1; }

    static void openView() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        unseen = false;
        mc.setScreen(new ClassSelectScreen(false, false));
    }

    private static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        while (VIEW.consumeClick()) if (Minecraft.getInstance().screen == null) openView();
    }

    // ---------------------------------------------------------------- the notice at the right edge

    static String unlockText(PlayerClass c, int r) {
        return switch (r) {
            case 2 -> "New: " + c.ability2;
            case 3 -> "Stronger: " + c.ability;
            case 4 -> "Mastery: " + c.mastery;
            default -> "Both abilities at their best";
        };
    }

    private static void notice(GuiGraphics g, int w, int h) {
        if (noticeAt < 0 || noticeClass == null) return;
        float t = (System.nanoTime() - noticeAt) / 1e9f;
        if (t > NOTICE) { noticeAt = -1; return; }
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;
        Font font = mc.font;
        PlayerClass c = noticeClass;
        String title = c.title + " Rank " + PathRanks.NUMERAL[noticeRank - 1], sub = unlockText(c, noticeRank), hint = "Alt+V to see your path";
        int tw = Math.max(font.width(title), Math.max((int) (font.width(sub) * .75f), (int) (font.width(hint) * .65f))) + 40;
        // slides in, waits, slides back out
        float in = smooth(t / 0.35f), out = smooth((t - (NOTICE - 0.4f)) / 0.4f);
        int x = w - Math.round(tw * (in - out)), y = h / 3;
        int col = 0xFF000000 | c.color;
        RenderSystem.enableBlend();
        g.fill(x, y, x + tw + 4, y + 34, 0xE60E1018);
        g.fill(x, y, x + 2, y + 34, col);
        g.fill(x, y, x + tw + 4, y + 1, 0xFF3A3122); g.fill(x, y + 33, x + tw + 4, y + 34, 0xFF3A3122);
        g.renderItem(new ItemStack(BuddiesMod.EMBLEMS.get(c.id).get()), x + 8, y + 9);
        g.drawString(font, title, x + 30, y + 5, col, true);
        small(g, font, sub, x + 30, y + 16, .75f, 0xFFE9DDF7);
        small(g, font, hint, x + 30, y + 25, .65f, 0xFF7F7969);
        RenderSystem.disableBlend();
    }

    // ---------------------------------------------------------------- the tab on the inventory

    static final int TAB = 24;
    private static int[] tabPos(AbstractContainerScreen<?> s) { return new int[]{s.getGuiLeft() - TAB + 2, s.getGuiTop() + 4}; }

    private static void tabDraw(ScreenEvent.Render.Post e) {
        if (!(e.getScreen() instanceof InventoryScreen s)) return;
        var p = Minecraft.getInstance().player;
        PlayerClass c = p == null ? null : ClassData.KNOWN.get(p.getUUID());
        if (c == null) return;
        GuiGraphics g = e.getGuiGraphics();
        int[] q = tabPos(s);
        boolean hover = inside(e.getMouseX(), e.getMouseY(), q[0], q[1], TAB, TAB);
        // a vanilla-grey tab, raised like the creative inventory's
        g.fill(q[0], q[1], q[0] + TAB, q[1] + TAB, 0xFF000000);
        g.fill(q[0] + 1, q[1] + 1, q[0] + TAB - 1, q[1] + TAB - 1, hover ? 0xFFDADADA : 0xFFC6C6C6);
        g.fill(q[0] + 1, q[1] + 1, q[0] + TAB - 2, q[1] + 2, 0xFFFFFFFF); g.fill(q[0] + 1, q[1] + 1, q[0] + 2, q[1] + TAB - 2, 0xFFFFFFFF);
        g.fill(q[0] + 2, q[1] + TAB - 2, q[0] + TAB - 1, q[1] + TAB - 1, 0xFF555555); g.fill(q[0] + TAB - 2, q[1] + 2, q[0] + TAB - 1, q[1] + TAB - 1, 0xFF555555);
        g.renderItem(new ItemStack(BuddiesMod.EMBLEMS.get(c.id).get()), q[0] + 4, q[1] + 4);
        if (unseen) {   // the badge: a small gold gem in the corner, gently pulsing
            float k = 0.6f + 0.4f * (float) Math.sin(System.nanoTime() / 2.5e8);
            g.pose().pushPose(); g.pose().translate(0, 0, 300);
            g.fill(q[0] - 1, q[1] - 1, q[0] + 6, q[1] + 6, 0xFF6A4413);
            g.fill(q[0], q[1], q[0] + 5, q[1] + 5, (Math.round(255 * k) << 24) | 0xF2C453);
            g.fill(q[0] + 1, q[1] + 1, q[0] + 3, q[1] + 2, 0xFFFFF1B8);
            g.pose().popPose();
        }
        if (hover) g.renderTooltip(Minecraft.getInstance().font, Component.literal(c.title + ", Rank " + PathRanks.NUMERAL[Math.max(0, PathRanks.rank(p) - 1)]
                + (unseen ? " (new!)" : "")), e.getMouseX(), e.getMouseY());
    }

    private static void tabClick(ScreenEvent.MouseButtonPressed.Pre e) {
        if (e.getButton() != 0 || !(e.getScreen() instanceof InventoryScreen s)) return;
        var p = Minecraft.getInstance().player;
        if (p == null || ClassData.KNOWN.get(p.getUUID()) == null) return;
        int[] q = tabPos(s);
        if (!inside(e.getMouseX(), e.getMouseY(), q[0], q[1], TAB, TAB)) return;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1f));
        openView();
        e.setCanceled(true);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    private static float smooth(float v) { v = Math.max(0, Math.min(1, v)); return v * v * (3 - 2 * v); }
    private static void small(GuiGraphics g, Font f, String s, int x, int y, float scale, int col) {
        g.pose().pushPose(); g.pose().translate(x, y, 0); g.pose().scale(scale, scale, 1);
        g.drawString(f, s, 0, 0, col, false); g.pose().popPose();
    }
}
