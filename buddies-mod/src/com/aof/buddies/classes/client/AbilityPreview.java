package com.aof.buddies.classes.client;

import com.aof.buddies.classes.PlayerClass;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Quaternionf;

/**
 * A short looping "clip" of each path's signature ability, drawn live inside the class screen with the game's own
 * models and textures: the player (in their own skin), a zombie to act on, crops, ore. Four seconds a loop, with a
 * play bar along the bottom.
 */
final class AbilityPreview {
    private static final float LOOP = 4.2f;
    private static Zombie dummy;

    static void draw(GuiGraphics g, Minecraft mc, Font font, PlayerClass c, int x, int y, int w, int h, float time) {
        float t = (time % LOOP) / LOOP;                         // 0..1 through the clip
        int col = 0xFF000000 | c.color;
        // the "screen"
        g.fill(x, y, x + w, y + h, 0xFF07080C);
        g.fillGradient(x + 1, y + 1, x + w - 1, y + h - 1, mix(c.color, 0x10121A, 0.86f), 0xFF0A0B10);
        int floor = y + h - 12;
        g.fill(x + 1, floor, x + w - 1, floor + 1, 0x40FFFFFF);
        var at = g.pose().last().pose();                      // the class screen may be drawn scaled; a scissor takes real screen positions
        g.enableScissor(Math.round(at.m30() + (x + 1) * at.m00()), Math.round(at.m31() + (y + 1) * at.m11()),
                Math.round(at.m30() + (x + w - 1) * at.m00()), Math.round(at.m31() + (y + h - 1) * at.m11()));
        float clip = ClipPlayer.draw(g, mc, c, x + 1, y + 1, w - 2, h - 2, time);   // a recorded clip, if there is one
        if (clip >= 0) t = clip;
        int s = Math.max(14, (h - 16) * 10 / 22);               // model scale: a player fits the height
        if (clip < 0) switch (c) {
            case HUMAN -> human(g, mc, font, x, w, floor, s, t);
            case KNIGHT -> knight(g, mc, font, x, w, floor, s, t);
            case RANGER -> ranger(g, mc, font, x, w, floor, s, t);
            case MAGE -> mage(g, mc, font, x, w, floor, s, t);
            case FARMER -> farmer(g, mc, x, w, floor, s, t);
            case MINER -> miner(g, x, y, w, floor, t);
            case ROGUE -> rogue(g, mc, font, x, w, floor, s, t);
        }
        g.disableScissor();
        // play bar
        int bx = x + 14, bw = w - 20, bar = y + h - 6;
        g.fill(x + 1, bar - 5, x + w - 1, y + h - 1, 0x80000000);          // keeps the bar readable over footage
        g.drawString(font, "▶", x + 4, bar - 3, 0xC0FFFFFF, false);
        g.fill(bx, bar, bx + bw, bar + 2, 0x40FFFFFF);
        g.fill(bx, bar, bx + (int) (bw * t), bar + 2, col);
        frame(g, x, y, w, h, 0xFF3A3122);
        small(g, font, "PREVIEW", x + w - 4 - (int) (font.width("PREVIEW") * 0.55f), y + 3, 0.55f, 0x90FFFFFF);
    }

    // ---------------------------------------------------------------- the seven clips

    private static void human(GuiGraphics g, Minecraft mc, Font f, int x, int w, int floor, int s, float t) {
        int cx = x + w / 2;
        player(g, mc, cx, floor, s, -25);
        boolean used = t > 0.3f;
        if (used) for (int i = 0; i < 6; i++) {                 // hearts float up
            float k = (t - 0.3f) * 2.2f - i * 0.12f;
            if (k < 0 || k > 1) continue;
            int hx = cx + (int) (Mth.sin(i * 2.1f) * s * 0.8f), hy = floor - s * 2 - (int) (k * s * 1.2f);
            small(g, f, "❤", hx, hy, 0.9f, alpha(0xFF5A6A, 1 - k));
        }
        int hearts = used ? Math.min(6, 3 + (int) ((t - 0.3f) * 12)) : 3;   // health row, 3 -> 6 hearts
        for (int i = 0; i < 10; i++)
            small(g, f, "❤", x + 6 + i * 7, floor + 2, 0.75f, i < hearts ? 0xFFFF4040 : 0xFF3A2A2A);
        if (used && t < 0.6f) label(g, f, "+3 ❤  Regeneration", cx, floor - s * 2 - 8, 0xFFFF9BA8);
    }

    private static void knight(GuiGraphics g, Minecraft mc, Font f, int x, int w, int floor, int s, float t) {
        int cx = x + w / 2;
        player(g, mc, cx - s, floor, s, -20);
        player(g, mc, cx + s + 4, floor, (int) (s * 0.9f), 30);            // an ally
        if (t > 0.25f) {
            float k = Math.min(1, (t - 0.25f) * 3);
            int r = (int) (k * w * 0.42f);
            for (int i = 0; i < 48; i++) {                       // the rallying ring on the ground
                double a = i * Math.PI * 2 / 48;
                int px = cx + (int) (Math.cos(a) * r), py = floor - 2 + (int) (Math.sin(a) * r * 0.22f);
                g.fill(px, py, px + 2, py + 1, alpha(0xFFD86A, 1 - k * 0.6f));
            }
            if (t > 0.45f) for (int who = 0; who < 2; who++) {   // golden hearts over both heads
                int hx = who == 0 ? cx - s : cx + s + 4;
                for (int i = 0; i < 2; i++) small(g, f, "❤", hx - 6 + i * 7, floor - s * 2 - 10, 0.85f, 0xFFFFD040);
            }
            if (t > 0.45f && t < 0.8f) label(g, f, "Resistance + 4 ❤", cx, floor - s * 2 - 20, 0xFFFFE08A);
        }
    }

    private static void ranger(GuiGraphics g, Minecraft mc, Font f, int x, int w, int floor, int s, float t) {
        int px = x + w / 5, zx = x + w * 4 / 5;
        player(g, mc, px, floor, s, -70);
        entity(g, zombie(mc), zx, floor, s, 70);
        if (t > 0.18f) {                                         // the mark closes in
            float k = Math.min(1, (t - 0.18f) * 4);
            int bw = (int) (s * (2.2f - k)), top = floor - s * 2 - 4, bot = floor + 1;
            int c = alpha(0xFFFFFF, 0.5f + 0.5f * Mth.sin(t * 40));
            brackets(g, zx - bw / 2, top, bw, bot - top, k >= 1 ? 0xFFFFFFFF : c);
            if (k >= 1) label(g, f, "MARKED", zx, top - 9, 0xFFB8F0A0);
        }
        if (t > 0.5f && t < 0.72f) {                             // an arrow flies across
            float k = (t - 0.5f) / 0.22f;
            int ax = px + (int) ((zx - px) * k);
            g.pose().pushPose();
            g.pose().translate(ax, floor - s * 1.4f, 120);
            g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(45));
            g.renderItem(new ItemStack(Items.ARROW), -8, -8);
            g.pose().popPose();
        }
        if (t > 0.72f) {
            float k = (t - 0.72f) / 0.28f;
            label(g, f, "+25% damage", zx, floor - s * 2 - 18 - (int) (k * 8), alpha(0xFF6050, 1 - k * 0.7f));
        }
    }

    private static void mage(GuiGraphics g, Minecraft mc, Font f, int x, int w, int floor, int s, float t) {
        int cx = x + w / 2, lx = x + w / 6, rx = x + w * 5 / 6;
        entity(g, zombie(mc), lx, floor, s, -70);
        entity(g, zombie(mc), rx, floor, s, 70);
        player(g, mc, cx, floor, s, 0);
        if (t > 0.3f) {
            float k = Math.min(1, (t - 0.3f) * 3.2f);
            int r = (int) (k * w * 0.45f);
            for (int i = 0; i < 56; i++) {                       // the frost ring racing outwards
                double a = i * Math.PI * 2 / 56;
                int px = cx + (int) (Math.cos(a) * r), py = floor - 2 + (int) (Math.sin(a) * r * 0.22f);
                g.fill(px, py, px + 2, py + 1, alpha(0xBFEFFF, 1 - k * 0.7f));
            }
            burst(g, cx, floor - s, s, k, 0xDDF6FF, 3);
            if (k >= 1) for (int z : new int[]{lx, rx}) {        // the zombies frost over
                g.fill(z - s / 2, floor - s * 2, z + s / 2, floor, alpha(0x9FD8FF, 0.22f));
                small(g, f, "\u2744", z - 3 + (int) (Mth.sin(t * 9 + z) * 2), floor - s * 2 - 6, 0.9f, 0xFFDDF6FF);
                label(g, f, "-2 \u2764  Slowed", z, floor - s * 2 - 16, 0xFFBFEFFF);
            }
        }
    }

    private static void farmer(GuiGraphics g, Minecraft mc, int x, int w, int floor, int s, float t) {
        player(g, mc, x + w / 6, floor, s, -60);
        int tile = Math.max(10, Math.min(18, (w - w / 3) / 6));
        int stage = t < 0.3f ? 3 : 5;                              // two stages
        for (int i = 0; i < 5; i++) {
            int tx = x + w / 3 + i * (tile + 2), ty = floor - tile;
            g.blit(new ResourceLocation("minecraft", "textures/block/farmland_moist.png"), tx, floor, tile, 3, 0, 0, 16, 3, 16, 16);
            g.blit(new ResourceLocation("minecraft", "textures/block/wheat_stage" + stage + ".png"), tx, ty, tile, tile, 0, 0, 16, 16, 16, 16);
            if (t > 0.3f && t < 0.75f) {                         // green sparkles
                float k = (t - 0.3f) / 0.45f;
                int sx = tx + (int) ((i * 37 % 11) / 11f * tile), sy = ty - (int) (k * tile);
                g.fill(sx, sy, sx + 2, sy + 2, alpha(0x7CFF6A, 1 - k));
            }
        }
    }

    private static void miner(GuiGraphics g, int x, int y, int w, int floor, float t) {
        int tile = Math.max(10, Math.min(16, (floor - y - 6) / 3));
        int cols = (w - 8) / tile, rows = 3, ox = x + (w - cols * tile) / 2, oy = floor - rows * tile;
        boolean lit = t > 0.25f;
        String[] ores = {"iron_ore", "gold_ore", "diamond_ore", "coal_ore", "redstone_ore"};
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) {
            int i = r * cols + c, ore = (i * 7 + 3) % 9 == 0 ? (i / 3) % ores.length : -1;
            String tex = ore >= 0 ? ores[ore] : "stone";
            int tx = ox + c * tile, ty = oy + r * tile;
            g.blit(new ResourceLocation("minecraft", "textures/block/" + tex + ".png"), tx, ty, tile, tile, 0, 0, 16, 16, 16, 16);
            if (lit && ore < 0) g.fill(tx, ty, tx + tile, ty + tile, 0x90000000);      // stone falls into shadow
            if (lit && ore >= 0) frame(g, tx - 1, ty - 1, tile + 2, tile + 2, alpha(0xFFFFFF, 0.6f + 0.4f * Mth.sin(t * 30)));
        }
    }

    private static void rogue(GuiGraphics g, Minecraft mc, Font f, int x, int w, int floor, int s, float t) {
        int zx = x + w / 5, px0 = x + w / 2, px1 = x + w * 5 / 6;
        entity(g, zombie(mc), zx, floor, s, -70);
        label(g, f, t < 0.35f ? "!" : "?", zx, floor - s * 2 - 10, t < 0.35f ? 0xFFFF5050 : 0xFFE0E0E0);
        if (t < 0.35f) player(g, mc, px0, floor, s, 70);
        else if (t > 0.85f) player(g, mc, px1, floor, s, -40);
        if (t > 0.3f && t < 0.7f) burst(g, px0, floor - s, s, (t - 0.3f) / 0.4f, 0x8A8F99, 5);   // smoke
        if (t > 0.38f && t < 0.85f) {                            // footprints only
            int steps = (int) ((t - 0.38f) * 14);
            for (int i = 0; i < steps; i++) {
                int fx = px0 + (px1 - px0) * i / 7;
                g.fill(fx, floor - 2 + (i % 2) * 2, fx + 2, floor - 1 + (i % 2) * 2, 0x60FFFFFF);
            }
        }
    }

    // ---------------------------------------------------------------- drawing helpers

    /** The player as they are, unarmed and unarmoured. yaw: 0 faces you, -90 faces right, +90 faces left. */
    private static void player(GuiGraphics g, Minecraft mc, int x, int floor, int s, float yaw) {
        LocalPlayer p = mc.player;
        if (p == null) return;
        ClassSelectScreen.bare(p, () -> entity(g, p, x, floor, s, yaw));
    }

    private static void entity(GuiGraphics g, LivingEntity e, int x, int floor, int s, float yaw) {
        if (e == null) return;
        float yb = e.yBodyRot, ybo = e.yBodyRotO, yr = e.getYRot(), yro = e.yRotO, xr = e.getXRot(), xro = e.xRotO, yh0 = e.yHeadRotO, yh = e.yHeadRot;
        e.yBodyRot = e.yBodyRotO = 180f; e.setYRot(180f); e.yRotO = 180f; e.setXRot(0f); e.xRotO = 0f; e.yHeadRot = e.yHeadRotO = 180f;
        Quaternionf pose = new Quaternionf().rotateZ((float) Math.PI).rotateY((float) Math.toRadians(yaw));
        InventoryScreen.renderEntityInInventory(g, x, floor, s, pose, new Quaternionf(), e);
        e.yBodyRot = yb; e.yBodyRotO = ybo; e.setYRot(yr); e.yRotO = yro; e.setXRot(xr); e.xRotO = xro; e.yHeadRotO = yh0; e.yHeadRot = yh;
    }

    private static Zombie zombie(Minecraft mc) {
        if (mc.level == null) return null;
        if (dummy == null || dummy.level() != mc.level) dummy = new Zombie(EntityType.ZOMBIE, mc.level);
        return dummy;
    }

    private static void burst(GuiGraphics g, int cx, int cy, int s, float k, int rgb, int seed) {
        for (int i = 0; i < 14; i++) {
            double a = (i * 2.399 + seed) % (Math.PI * 2);
            float r = k * s * (0.6f + (i % 4) * 0.25f);
            int px = cx + (int) (Math.cos(a) * r), py = cy + (int) (Math.sin(a) * r * 0.8f);
            int sz = i % 3 == 0 ? 3 : 2;
            g.fill(px, py, px + sz, py + sz, alpha(rgb, 1 - k));
        }
    }

    private static void brackets(GuiGraphics g, int x, int y, int w, int h, int col) {
        int l = Math.max(3, w / 4);
        g.fill(x, y, x + l, y + 1, col); g.fill(x, y, x + 1, y + l, col);
        g.fill(x + w - l, y, x + w, y + 1, col); g.fill(x + w - 1, y, x + w, y + l, col);
        g.fill(x, y + h - 1, x + l, y + h, col); g.fill(x, y + h - l, x + 1, y + h, col);
        g.fill(x + w - l, y + h - 1, x + w, y + h, col); g.fill(x + w - 1, y + h - l, x + w, y + h, col);
    }

    private static void label(GuiGraphics g, Font f, String text, int cx, int y, int col) {
        small(g, f, text, cx - (int) (f.width(text) * 0.65f / 2), y, 0.65f, col);
    }

    private static void small(GuiGraphics g, Font f, String text, int x, int y, float scale, int col) {
        g.pose().pushPose();
        g.pose().translate(x, y, 150);
        g.pose().scale(scale, scale, 1);
        g.drawString(f, text, 0, 0, col, true);
        g.pose().popPose();
    }

    private static void frame(GuiGraphics g, int x, int y, int w, int h, int col) {
        g.fill(x, y, x + w, y + 1, col); g.fill(x, y + h - 1, x + w, y + h, col);
        g.fill(x, y, x + 1, y + h, col); g.fill(x + w - 1, y, x + w, y + h, col);
    }

    private static int alpha(int rgb, float a) { return ((int) (Mth.clamp(a, 0, 1) * 255) << 24) | (rgb & 0xFFFFFF); }

    private static int mix(int a, int b, float k) {
        int r = (int) (((a >> 16) & 255) * (1 - k) + ((b >> 16) & 255) * k);
        int gg = (int) (((a >> 8) & 255) * (1 - k) + ((b >> 8) & 255) * k);
        int bb = (int) ((a & 255) * (1 - k) + (b & 255) * k);
        return 0xFF000000 | (r << 16) | (gg << 8) | bb;
    }

    private AbilityPreview() {}
}
