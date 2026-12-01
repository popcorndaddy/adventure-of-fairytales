package com.aof.buddies.classes.client;

import com.aof.buddies.BuddiesMod;
import com.aof.buddies.classes.ClassData;
import com.aof.buddies.classes.ClassEvents;
import com.aof.buddies.classes.ClassNetwork;
import com.aof.buddies.classes.PlayerClass;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Quaternionf;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/**
 * "Choose Your Path": the class picker. Class list on the left, the player turning on a pedestal in the middle with
 * the path's emblem behind them, and what the path suits, its strengths and weaknesses on the right. Everything is laid out from the
 * screen size, so it works from GUI scale 2 up to a 1080p screen at auto scale.
 */
public class ClassSelectScreen extends Screen {
    private static final ResourceLocation GLOW = new ResourceLocation(BuddiesMod.MODID, "textures/gui/class_glow.png");
    private static final ResourceLocation PEDESTAL = new ResourceLocation(BuddiesMod.MODID, "textures/gui/class_pedestal.png");
    private static final int GOLD = 0xFFD8B56A, GOLD_DIM = 0xFF6B5A3C, INK = 0xFFF1E3BF, TEXT = 0xFFCFC6B4, MUTED = 0xFFA39C8C, FAINT = 0xFF7F7969;
    private static final PlayerClass[] ALL = PlayerClass.values();

    private final boolean firstTime, rebirth;
    private final PlayerClass current;
    private int sel;
    private float spin = 200f, spinVel;   // degrees; 180 faces you, a little past that shows a three-quarter view
    private boolean dragging;
    private long opened;

    // layout, worked out in init()
    private int top, bottom, listX, listW, tileH, gap, panelX, panelW, centerX;

    public ClassSelectScreen(boolean firstTime, boolean rebirth) {
        super(Component.literal("Choose Your Path"));
        this.firstTime = firstTime;
        this.rebirth = rebirth;
        LocalPlayer p = Minecraft.getInstance().player;
        this.current = p == null ? null : ClassData.KNOWN.get(p.getUUID());
        this.sel = current == null ? 1 : current.ordinal();
    }

    private boolean canChoose() { return current == null || rebirth; }

    @Override
    protected void init() {
        opened = System.currentTimeMillis();
        int m = Math.max(8, width / 32);
        top = 46;
        bottom = height - 10;
        listX = m;
        listW = Mth.clamp(width * 24 / 100, 112, 160);
        gap = 3;
        tileH = Math.min(30, (bottom - top - gap * (ALL.length - 1)) / ALL.length);
        panelW = Mth.clamp(width * 36 / 100, 176, 240);
        panelX = width - m - panelW;
        centerX = (listX + listW + panelX) / 2;
    }

    @Override public boolean isPauseScreen() { return false; }

    // ================================================================ drawing

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        PlayerClass c = ALL[sel];
        renderBackground(g);
        // a darker vignette over the world, warmed by the chosen class's colour in the middle
        g.fillGradient(0, 0, width, height / 3, 0xC0050608, 0x00050608);
        g.fillGradient(0, height * 2 / 3, width, height, 0x00050608, 0xD0050608);

        drawHeader(g);
        drawList(g, mx, my);
        drawStage(g, c, mx, my, pt);
        drawPanel(g, c, mx, my);
        super.render(g, mx, my, pt);
    }

    private void drawHeader(GuiGraphics g) {
        spaced(g, "ADVENTURES OF FAIRYTALE", width / 2, 7, 0.6f, 2.2f, 0xFFA8916A, true);
        spaced(g, "CHOOSE YOUR PATH", width / 2, 15, 1.6f, 1.2f, INK, true);
        int y = 36, cx = width / 2;
        g.fill(cx - 70, y, cx - 6, y + 1, GOLD_DIM);
        g.fill(cx + 6, y, cx + 70, y + 1, GOLD_DIM);
        diamond(g, cx, y, 3, GOLD);
    }

    private void drawList(GuiGraphics g, int mx, int my) {
        for (int i = 0; i < ALL.length; i++) {
            PlayerClass c = ALL[i];
            int x = listX, y = top + i * (tileH + gap), w = listW, h = tileH;
            boolean on = i == sel, hover = inside(mx, my, x, y, w, h);
            int col = 0xFF000000 | c.color;
            if (on) {
                g.fillGradient(x, y, x + w, y + h, alpha(c.color, 0x40), alpha(c.color, 0x18));
                g.fill(x, y, x + w, y + h, 0x800E1018);
                g.fillGradient(x, y, x + w, y + h, alpha(c.color, 0x30), 0x00000000);
                frame(g, x, y, w, h, col);
                g.fill(x, y + 2, x + 2, y + h - 2, col);
            } else {
                g.fill(x, y, x + w, y + h, hover ? 0xD01A1C26 : 0xC00E1018);
                frame(g, x, y, w, h, hover ? 0xFF4A4232 : 0xFF2A2A2E);
            }
            // icon tile
            int s = Math.min(20, h - 6), ix = x + 5, iy = y + (h - s) / 2;
            g.fill(ix, iy, ix + s, iy + s, alpha(c.color, on ? 0x48 : 0x1E));
            frame(g, ix, iy, s, s, alpha(c.color, on ? 0xFF : 0x70));
            g.renderItem(item(c.icon), ix + (s - 16) / 2, iy + (s - 16) / 2);
            // name, role
            int tx = ix + s + 6;
            g.drawString(font, c.title, tx, y + h / 2 - (h >= 24 ? 8 : 4), on ? INK : 0xFFE0D6BE, true);
            if (h >= 24) scaled(g, c.role, tx, y + h / 2 + 2, 0.75f, MUTED, false);
            if (current == c) scaled(g, "CURRENT", x + w - 6 - (int) (font.width("CURRENT") * 0.6f), y + 4, 0.6f, GOLD, false);
        }
    }

    private void drawStage(GuiGraphics g, PlayerClass c, int mx, int my, float pt) {
        int floor = bottom - 26;
        int size = Math.max(40, (int) ((floor - top) * 0.36f));     // pixels per block: a player is 1.8 blocks tall
        float t = (System.currentTimeMillis() - opened) / 1000f;
        // halo behind the figure, breathing slowly
        float pulse = 0.55f + 0.2f * Mth.sin(t * 1.6f);
        int hw = (int) (size * 2.6f), hh = (int) (size * 2.8f);
        tinted(g, GLOW, centerX - hw / 2, floor - hh + size / 4, hw, hh, c.color, pulse);
        tinted(g, PEDESTAL, centerX - size, floor - size / 5, size * 2, size * 2 / 5, 0xD8B56A, 0.9f);

        // the path's emblem, large and still behind the player, like a banner
        int es = (int) (size * 1.7f);
        RenderSystem.enableBlend();
        g.setColor(1f, 1f, 1f, 0.5f);
        g.blit(emblemTexture(c), centerX - es / 2, (int) (floor - size * 1.15f) - es / 2, es, es, 0, 0, 16, 16, 16, 16);
        g.setColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
        motes(g, c, floor, size, t);

        // the player only turns when you drag them, and eases to a stop
        if (!dragging) { spin += spinVel; spinVel *= 0.88f; }
        LocalPlayer p = minecraft.player;
        if (p != null) bare(p, () -> {
            float yb = p.yBodyRot, ybo = p.yBodyRotO, yr = p.getYRot(), yro = p.yRotO, xr = p.getXRot(), xro = p.xRotO, yh0 = p.yHeadRotO, yh = p.yHeadRot;
            p.yBodyRot = p.yBodyRotO = 180f; p.setYRot(180f); p.yRotO = 180f; p.setXRot(0f); p.xRotO = 0f; p.yHeadRot = p.yHeadRotO = 180f;
            // upright: spin about the vertical axis only, the camera level with the figure
            Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI).rotateY((float) Math.toRadians(spin));
            InventoryScreen.renderEntityInInventory(g, centerX, floor, size, pose, new Quaternionf(), p);
            p.yBodyRot = yb; p.yBodyRotO = ybo; p.setYRot(yr); p.yRotO = yro; p.setXRot(xr); p.xRotO = xro; p.yHeadRotO = yh0; p.yHeadRot = yh;
        });
        String hint = "Drag to turn  \u00b7  Every path starts empty-handed";
        scaled(g, hint, centerX - (int) (font.width(hint) * 0.65f / 2), bottom - 8, 0.65f, FAINT, false);
    }

    private static ResourceLocation emblemTexture(PlayerClass c) {
        return new ResourceLocation(BuddiesMod.MODID, "textures/item/emblem_" + c.id + ".png");
    }

    /** Small motes of the path's colour drifting up around the pedestal. */
    private void motes(GuiGraphics g, PlayerClass c, int floor, int size, float t) {
        for (int i = 0; i < 18; i++) {
            float seed = i * 12.9898f, life = 4f + (i % 5);
            float k = ((t + i * 0.73f) % life) / life;                 // 0..1 through its rise
            float sx = Mth.sin(seed) * size * 0.9f + Mth.sin(t * 0.8f + i) * size * 0.08f;
            int x = (int) (centerX + sx), y = (int) (floor - k * size * 2.4f);
            int a = (int) (200 * Mth.sin(k * (float) Math.PI));
            int r = i % 3 == 0 ? 2 : 1;
            g.fill(x - r, y - r, x + r, y + r, alpha(brighten(c.color), Math.max(0, a)));
        }
    }

    private void drawPanel(GuiGraphics g, PlayerClass c, int mx, int my) {
        int x = panelX, y = top, w = panelW, h = bottom - top;
        int col = 0xFF000000 | c.color;
        g.fill(x, y, x + w, y + h, 0xE60E1018);
        frame(g, x, y, w, h, 0xFF3A3122);
        frame(g, x + 1, y + 1, w - 2, h - 2, 0x14D8B56A);
        corners(g, x, y, w, h, GOLD);

        int px = x + 10, pw = w - 20, cy = y + 10;
        // header: icon, name, motto
        g.fill(px, cy, px + 24, cy + 24, alpha(c.color, 0x30));
        frame(g, px, cy, 24, 24, col);
        g.renderItem(item(c.icon), px + 4, cy + 4);
        scaled(g, c.title.toUpperCase(), px + 30, cy + 1, 1.4f, INK, true);
        scaled(g, c.motto, px + 30, cy + 15, 0.72f, 0xFFB7AB92, false, true);
        cy += 32;

        cy = paragraph(g, c.blurb, px, cy, pw, 0.75f, TEXT) + 6;

        // what the path suits, as tags
        cy = heading(g, "BEST FOR", px, cy, pw);
        int tx = px;
        for (String tag : c.plays) {
            int tw = (int) (font.width(tag) * 0.75f) + 10;
            if (tx + tw > px + pw) { tx = px; cy += 14; }
            g.fill(tx, cy, tx + tw, cy + 11, alpha(c.color, 0x26));
            frame(g, tx, cy, tw, 11, alpha(c.color, 0xA0));
            scaled(g, tag, tx + 5, cy + 3, 0.75f, INK, false);
            tx += tw + 4;
        }
        cy += 16;

        // what it actually does
        if (c.ups.isEmpty() && c.downs.isEmpty()) {
            cy = heading(g, "EFFECTS", px, cy, pw);
            cy = paragraph(g, "None. No bonuses, no drawbacks: the game exactly as it is.", px, cy, pw, 0.75f, MUTED) + 4;
        }
        if (!c.ups.isEmpty()) {
            cy = heading(g, "STRENGTHS", px, cy, pw);
            for (String u : c.ups) cy = perk(g, true, u, px, cy, pw);
            cy += 2;
        }
        if (!c.downs.isEmpty()) {
            cy = heading(g, "WEAKNESSES", px, cy, pw);
            for (String d : c.downs) cy = perk(g, false, d, px, cy, pw);
            cy += 2;
        }

        // the button, pinned to the bottom of the panel
        int by = y + h - 32, bh2 = 18;

        // signature ability: name, key and cooldown, what it does, and a looping preview
        cy = heading(g, "SIGNATURE ABILITY", px, cy, pw);
        g.drawString(font, c.ability, px, cy, col, true);
        String meta = PlayerClass.time(c.cooldown) + " cooldown  \u00b7  [" + ClassClient.ABILITY.getTranslatedKeyMessage().getString() + "]";
        scaled(g, meta, px + pw - (int) (font.width(meta) * 0.6f), cy + 2, 0.6f, MUTED, false);
        cy = paragraph(g, c.abilityText, px, cy + 11, pw, 0.72f, TEXT) + 5;
        int ph = Math.min(pw * 9 / 16, by - 6 - cy);
        if (ph >= 44) AbilityPreview.draw(g, minecraft, font, c, px, cy, pw, ph, (System.currentTimeMillis() - opened) / 1000f);

        boolean enabled = canChoose() && !(rebirth && current == c);
        boolean hover = enabled && inside(mx, my, px, by, pw, bh2);
        if (enabled) {
            g.fillGradient(px, by, px + pw, by + bh2, hover ? brighten(c.color) : col, alpha(darken(c.color), 0xFF));
            frame(g, px, by, pw, bh2, 0xFF000000 | brighten(c.color));
        } else {
            g.fill(px, by, px + pw, by + bh2, 0xFF22232B);
            frame(g, px, by, pw, bh2, 0xFF3A3A40);
        }
        String label = enabled ? "Walk the " + c.title + "'s Path" : current == c ? "Your Path" : "Read a Tome of Rebirth to change";
        int lw = font.width(label);
        g.drawString(font, label, px + pw / 2 - lw / 2, by + 5, enabled ? 0xFF15110A : MUTED, false);
        String note = rebirth ? "Choosing a new path uses your Tome of Rebirth." : current == null ? "You can change paths later with a Tome of Rebirth." : "Your current path is " + current.title + ".";
        scaled(g, note, px + pw / 2 - (int) (font.width(note) * 0.6f / 2), by + bh2 + 4, 0.6f, FAINT, false);
    }

    private int heading(GuiGraphics g, String text, int x, int y, int w) {
        scaled(g, text, x, y, 0.6f, GOLD, false);
        int tw = (int) (font.width(text) * 0.6f) + 4;
        g.fill(x + tw, y + 3, x + w, y + 4, 0x40D8B56A);
        return y + 10;
    }

    private int perk(GuiGraphics g, boolean up, String text, int x, int y, int w) {
        int box = up ? 0xFF22412A : 0xFF4A2522, sign = up ? 0xFF8FE09F : 0xFFFF9B8E;
        g.fill(x, y, x + 8, y + 8, box);
        g.drawString(font, up ? "+" : "-", x + (up ? 2 : 3), y, sign, false);
        return paragraph(g, text, x + 12, y + 1, w - 12, 0.75f, up ? 0xFFD9E6CF : 0xFFEBD2CC) + 3;
    }

    // ================================================================ input

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button == 0) {
            for (int i = 0; i < ALL.length; i++) {
                if (inside(mx, my, listX, top + i * (tileH + gap), listW, tileH)) { select(i); return true; }
            }
            int px = panelX + 10, pw = panelW - 20, by = bottom - 32;
            if (inside(mx, my, px, by, pw, 18)) { confirm(); return true; }
            if (mx > listX + listW && mx < panelX) { dragging = true; return true; }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging) { spin += (float) dx * 2.2f; spinVel = (float) dx * 0.25f; return true; }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) { dragging = false; return super.mouseReleased(mx, my, button); }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_W) { select((sel + ALL.length - 1) % ALL.length); return true; }
        if (key == GLFW.GLFW_KEY_DOWN || key == GLFW.GLFW_KEY_S) { select((sel + 1) % ALL.length); return true; }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) { confirm(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    private void select(int i) {
        if (i == sel) return;
        sel = i;
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.2f, 0.7f));
    }

    private void confirm() {
        PlayerClass c = ALL[sel];
        if (!canChoose() || (rebirth && current == c)) return;
        ClassNetwork.CH.sendToServer(new ClassNetwork.Choose(c.id));
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1f));
        minecraft.setScreen(null);
    }

    @Override
    public void removed() {
        ClipPlayer.release();
        super.removed();
    }

    @Override
    public void onClose() {
        super.onClose();
        if (firstTime && minecraft.player != null && ClassData.KNOWN.get(minecraft.player.getUUID()) == null)
            minecraft.player.displayClientMessage(ClassEvents.reminder(), false);
    }

    // ================================================================ preview gear

    /** Draw the player as they are: no armour and nothing in their hands, whatever they're carrying. */
    static void bare(LocalPlayer p, Runnable draw) {
        var inv = p.getInventory();
        ItemStack[] armor = new ItemStack[4];
        for (int i = 0; i < 4; i++) armor[i] = inv.armor.get(i);
        ItemStack main = inv.items.get(inv.selected), off = inv.offhand.get(0);
        try {
            for (int i = 0; i < 4; i++) inv.armor.set(i, ItemStack.EMPTY);
            inv.items.set(inv.selected, ItemStack.EMPTY);
            inv.offhand.set(0, ItemStack.EMPTY);
            draw.run();
        } finally {
            for (int i = 0; i < 4; i++) inv.armor.set(i, armor[i]);
            inv.items.set(inv.selected, main);
            inv.offhand.set(0, off);
        }
    }

    private static ItemStack item(String id) {
        var it = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return it == null || it == Items.AIR ? new ItemStack(Items.BARRIER) : new ItemStack(it);
    }

    // ================================================================ small drawing helpers

    private static boolean inside(double mx, double my, int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= y && my < y + h; }

    private static int alpha(int rgb, int a) { return (a << 24) | (rgb & 0xFFFFFF); }

    private static int brighten(int rgb) {
        int r = Math.min(255, ((rgb >> 16) & 255) * 115 / 100), gg = Math.min(255, ((rgb >> 8) & 255) * 115 / 100), b = Math.min(255, (rgb & 255) * 115 / 100);
        return 0xFF000000 | (r << 16) | (gg << 8) | b;
    }

    private static int darken(int rgb) {
        int r = ((rgb >> 16) & 255) * 70 / 100, gg = ((rgb >> 8) & 255) * 70 / 100, b = (rgb & 255) * 70 / 100;
        return (r << 16) | (gg << 8) | b;
    }

    private static void frame(GuiGraphics g, int x, int y, int w, int h, int col) {
        g.fill(x, y, x + w, y + 1, col);
        g.fill(x, y + h - 1, x + w, y + h, col);
        g.fill(x, y, x + 1, y + h, col);
        g.fill(x + w - 1, y, x + w, y + h, col);
    }

    private static void corners(GuiGraphics g, int x, int y, int w, int h, int col) {
        int s = 5;
        g.fill(x - 1, y - 1, x + s, y + 1, col); g.fill(x - 1, y - 1, x + 1, y + s, col);
        g.fill(x + w - s, y - 1, x + w + 1, y + 1, col); g.fill(x + w - 1, y - 1, x + w + 1, y + s, col);
        g.fill(x - 1, y + h - 1, x + s, y + h + 1, col); g.fill(x - 1, y + h - s, x + 1, y + h + 1, col);
        g.fill(x + w - s, y + h - 1, x + w + 1, y + h + 1, col); g.fill(x + w - 1, y + h - s, x + w + 1, y + h + 1, col);
    }

    private static void diamond(GuiGraphics g, int cx, int cy, int r, int col) {
        for (int i = -r; i <= r; i++) { int k = r - Math.abs(i); g.fill(cx - k, cy + i, cx + k + 1, cy + i + 1, col); }
    }

    private void scaled(GuiGraphics g, String s, int x, int y, float scale, int col, boolean shadow) { scaled(g, s, x, y, scale, col, shadow, false); }

    private void scaled(GuiGraphics g, String s, int x, int y, float scale, int col, boolean shadow, boolean italic) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1);
        Component t = italic ? Component.literal(s).withStyle(Style.EMPTY.withItalic(true)) : Component.literal(s);
        g.drawString(font, t, 0, 0, col, shadow);
        g.pose().popPose();
    }

    /** Letter-spaced text, centred on cx when centred is set. */
    private void spaced(GuiGraphics g, String s, int cx, int y, float scale, float spacing, int col, boolean centred) {
        float w = 0;
        for (char ch : s.toCharArray()) w += font.width(String.valueOf(ch)) + spacing;
        w = (w - spacing) * scale;
        g.pose().pushPose();
        g.pose().translate(centred ? cx - w / 2f : cx, y, 0);
        g.pose().scale(scale, scale, 1);
        float x = 0;
        for (char ch : s.toCharArray()) {
            String c = String.valueOf(ch);
            g.drawString(font, c, (int) x, 0, col, true);
            x += font.width(c) + spacing;
        }
        g.pose().popPose();
    }

    /** Wrapped text at a scale; returns the y below the last line. */
    private int paragraph(GuiGraphics g, String s, int x, int y, int w, float scale, int col) {
        List<FormattedCharSequence> lines = font.split(Component.literal(s), (int) (w / scale));
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1);
        int ly = 0;
        for (FormattedCharSequence l : lines) { g.drawString(font, l, 0, ly, col, false); ly += 10; }
        g.pose().popPose();
        return y + (int) Math.ceil(ly * scale);
    }

    private static void tinted(GuiGraphics g, ResourceLocation tex, int x, int y, int w, int h, int rgb, float a) {
        RenderSystem.enableBlend();
        g.setColor(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f, a);
        g.blit(tex, x, y, w, h, 0, 0, 64, 64, 64, 64);
        g.setColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
    }
}
