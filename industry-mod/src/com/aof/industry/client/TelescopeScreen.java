package com.aof.industry.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The view through the Telescope: drag or use the arrow keys to look about, scroll to look closer. The stars turn with the night. Eight
 * constellations stand among them; each draws itself, star to star, once you hold it in the middle of the view. Now and then a star falls.
 */
public class TelescopeScreen extends Screen {
    private record Star(float az, float alt, float size, int rgb, float phase) {}
    /** Points are (right, up) in degrees from its middle; lines join them by number. */
    private record Figure(String name, float az, float alt, float[][] at, int[][] lines) {}
    private static final List<Figure> FIGURES = List.of(
            new Figure("hammer", 15, 34, new float[][]{{-6, 4}, {-6, 8}, {6, 8}, {6, 4}, {0, 4}, {0, -8}}, new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 4}, {4, 0}, {4, 5}}),
            new Figure("crown", 60, 52, new float[][]{{-8, -4}, {-8, 4}, {-4, 0}, {0, 7}, {4, 0}, {8, 4}, {8, -4}}, new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 4}, {4, 5}, {5, 6}, {6, 0}}),
            new Figure("bee", 105, 30, new float[][]{{-7, 0}, {-2, 2}, {4, 1}, {8, -1}, {-3, 8}, {3, 8}, {-9, 3}}, new int[][]{{0, 1}, {1, 2}, {2, 3}, {1, 4}, {2, 5}, {0, 6}}),
            new Figure("lantern", 150, 46, new float[][]{{0, 9}, {-4, 5}, {4, 5}, {-5, -4}, {5, -4}, {0, -7}, {0, 0}}, new int[][]{{0, 1}, {0, 2}, {1, 3}, {2, 4}, {3, 5}, {4, 5}}),
            new Figure("key", 195, 32, new float[][]{{-9, 0}, {-6, 3}, {-3, 0}, {-6, -3}, {9, 0}, {6, -4}, {9, -4}, {6, 0}}, new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 0}, {2, 7}, {7, 4}, {7, 5}, {4, 6}}),
            new Figure("hare", 240, 50, new float[][]{{-8, -5}, {-7, 1}, {0, 3}, {5, 5}, {8, 3}, {4, 11}, {7, 11}, {5, -5}}, new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 4}, {3, 5}, {3, 6}, {2, 7}, {0, 7}}),
            new Figure("dragon", 285, 36, new float[][]{{-12, -3}, {-8, 1}, {-4, -2}, {1, 1}, {5, 5}, {10, 5}, {12, 2}, {-1, 9}, {4, 11}}, new int[][]{{0, 1}, {1, 2}, {2, 3}, {3, 4}, {4, 5}, {5, 6}, {3, 7}, {7, 8}, {8, 4}}),
            new Figure("sword", 330, 48, new float[][]{{0, -10}, {0, -6}, {-4, -5}, {4, -5}, {0, 3}, {0, 10}}, new int[][]{{0, 1}, {2, 1}, {1, 3}, {1, 4}, {4, 5}}));
    private static final List<Star> STARS = new ArrayList<>();
    static {
        Random r = new Random(10842L);                                          // vanilla's own number for its stars
        int[] tint = {0xFFFFFF, 0xFFFFFF, 0xE8F0FF, 0xCFE0FF, 0xFFF3DC, 0xFFE2C0};
        for (int i = 0; i < 1900; i++) { double up = r.nextDouble(); STARS.add(new Star(r.nextFloat() * 360, (float) Math.toDegrees(Math.asin(up)), .1f + (float) Math.pow(r.nextDouble(), 4) * .5f, tint[r.nextInt(tint.length)], r.nextFloat() * 6.28f)); }
    }
    private float yaw, pitch = 38, zoom = 1, toZoom = 1; private final float[] known = new float[FIGURES.size()]; private long last = System.nanoTime();
    private final Random chance = new Random(); private float fallAz, fallAlt, fallDir, fall = -1, wait = 4;

    private TelescopeScreen(float yaw) { super(Component.translatable("block.aof_industry.telescope")); this.yaw = yaw; }
    public static void open(float yaw) { Minecraft.getInstance().setScreen(new TelescopeScreen(yaw)); Minecraft.getInstance().player.playSound(net.minecraft.sounds.SoundEvents.SPYGLASS_USE, 1, 1); }
    @Override public boolean isPauseScreen() { return false; }
    @Override public void removed() { if (minecraft.player != null) minecraft.player.playSound(net.minecraft.sounds.SoundEvents.SPYGLASS_STOP_USING, 1, 1); }
    private float perDegree() { return Math.min(width, height) / 46f * zoom; }
    /** Where a spot of the sky is on the screen (a plain projection onto the view), or null when it's behind. */
    private float[] spot(float az, float alt) {
        double a = Math.toRadians(az - yaw), b = Math.toRadians(alt), c = Math.toRadians(pitch), cos = Math.sin(c) * Math.sin(b) + Math.cos(c) * Math.cos(b) * Math.cos(a); if (cos < .2) return null;
        double k = 57.2958 / cos; return new float[]{width / 2f + (float) (Math.cos(b) * Math.sin(a) * k) * perDegree(), height / 2f - (float) ((Math.cos(c) * Math.sin(b) - Math.sin(c) * Math.cos(b) * Math.cos(a)) * k) * perDegree()};
    }
    private void look(double dx, double dy) { yaw = Mth.wrapDegrees(yaw - (float) (dx / perDegree() / Math.max(.3, Math.cos(Math.toRadians(pitch))))); pitch = Mth.clamp(pitch + (float) (dy / perDegree()), 8, 84); }
    @Override public boolean mouseDragged(double x, double y, int b, double dx, double dy) { look(dx, dy); return true; }
    @Override public boolean mouseScrolled(double x, double y, double d) { toZoom = Mth.clamp(toZoom * (d > 0 ? 1.25f : .8f), .8f, 3.2f); return true; }
    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key >= 262 && key <= 265) { look(key == 263 ? 24 : key == 262 ? -24 : 0, key == 265 ? 24 : key == 264 ? -24 : 0); return true; }
        if (minecraft.options.keyInventory.matches(key, scan)) { onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }
    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        long now = System.nanoTime(); float dt = Math.min(.1f, (now - last) / 1e9f); last = now; zoom += (toZoom - zoom) * (1 - (float) Math.exp(-dt * 9));
        Level l = minecraft.level; float turn = l == null ? 0 : l.getTimeOfDay(pt) * 360; float time = now / 1e9f % 10000;
        g.fillGradient(0, 0, width, height, 0xFF04060F, 0xFF0B1230); g.flush();
        float r = Math.min(width, height) * .47f, cx = width / 2f, cy = height / 2f;
        for (Star s : STARS) {
            float[] p = spot(s.az + turn, s.alt); if (p == null || Mth.square(p[0] - cx) + Mth.square(p[1] - cy) > r * r) continue;
            float blink = .78f + .22f * Mth.sin(time * (1.3f + s.phase * .4f) + s.phase); dot(g, p[0], p[1], Math.max(.6f, s.size * perDegree() * .32f), s.rgb, blink);
        }
        for (int i = 0; i < FIGURES.size(); i++) {
            Figure f = FIGURES.get(i); float[] mid = spot(f.az + turn, f.alt); if (mid == null) { known[i] = Math.max(0, known[i] - dt); continue; }
            boolean held = Mth.square(mid[0] - cx) + Mth.square(mid[1] - cy) < Mth.square(r * .3f); known[i] = Mth.clamp(known[i] + (held ? dt : -dt * .5f), 0, 3);
            float[][] p = new float[f.at.length][]; for (int k = 0; k < p.length; k++) p[k] = new float[]{mid[0] + f.at[k][0] * perDegree(), mid[1] - f.at[k][1] * perDegree()};
            for (int k = 0; k < f.lines.length; k++) {
                float t = Mth.clamp((known[i] - .5f) / 1.6f * f.lines.length - k, 0, 1); if (t <= 0) continue; t = t * t * (3 - 2 * t);
                float[] a = p[f.lines[k][0]], b = p[f.lines[k][1]]; line(g, a[0], a[1], a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, .6f, 0x9FC4FF, .55f, .55f, cx, cy, r);
            }
            for (float[] q : p) if (Mth.square(q[0] - cx) + Mth.square(q[1] - cy) < r * r) { dot(g, q[0], q[1], Math.max(1.6f, .28f * perDegree()), 0xBFD6FF, .25f); dot(g, q[0], q[1], Math.max(.9f, .14f * perDegree()), 0xFFFFFF, .9f + .1f * Mth.sin(time * 2 + q[0])); }
            int alpha = (int) (Mth.clamp((known[i] - 1.9f) / .6f, 0, 1) * 255);
            if (alpha > 8) { Component n = Component.translatable("constellation.aof_industry." + f.name); g.drawString(font, n, (int) (mid[0] - font.width(n) / 2f), (int) (mid[1] + 13 * perDegree()), alpha << 24 | 0xDCE8FF, false); }
        }
        if (fall < 0) { wait -= dt; if (wait <= 0) { fall = 0; fallAz = yaw + (chance.nextFloat() - .5f) * 34 / zoom; fallAlt = pitch + (chance.nextFloat() - .2f) * 20 / zoom; fallDir = chance.nextFloat() * 1.2f - 2.2f; wait = 5 + chance.nextFloat() * 14; } }
        else {
            fall += dt; float t = fall / .9f, head = 1 - (float) Math.pow(1 - Math.min(1, t), 2), tail = Math.max(0, head - .45f), fade = t < .7f ? 1 : Math.max(0, 1 - (t - .7f) / .3f);      // quick at first, then burning out behind itself
            float[] a = spot(fallAz + Mth.cos(fallDir) * 22 * tail, fallAlt + Mth.sin(fallDir) * 22 * tail), b = spot(fallAz + Mth.cos(fallDir) * 22 * head, fallAlt + Mth.sin(fallDir) * 22 * head);
            if (a != null && b != null) { line(g, a[0], a[1], b[0], b[1], 1.1f, 0xFFFFFF, 0, fade, cx, cy, r); if (Mth.square(b[0] - cx) + Mth.square(b[1] - cy) < r * r) dot(g, b[0], b[1], 1.8f, 0xFFF6DC, fade); }
            if (t >= 1) fall = -1;
        }
        tube(g, cx, cy, r);
        Component help = Component.translatable("block.aof_industry.telescope.help"); g.drawCenteredString(font, help, width / 2, height - 11, 0x6F7C98);
    }
    private static void dot(GuiGraphics g, float x, float y, float h, int rgb, float a) { quad(g, new float[]{x - h, y - h, x - h, y + h, x + h, y + h, x + h, y - h}, rgb, a, a); }
    private static void line(GuiGraphics g, float x0, float y0, float x1, float y1, float w, int rgb, float a0, float a1, float cx, float cy, float r) {
        float dx = x1 - x0, dy = y1 - y0, n = Mth.sqrt(dx * dx + dy * dy); if (n < .01f || Mth.square(x0 - cx) + Mth.square(y0 - cy) > r * r || Mth.square(x1 - cx) + Mth.square(y1 - cy) > r * r) return;
        float nx = -dy / n * w, ny = dx / n * w; quad(g, new float[]{x0 - nx, y0 - ny, x0 + nx, y0 + ny, x1 + nx, y1 + ny, x1 - nx, y1 - ny}, rgb, a0, a1);
    }
    /** Two corners at the start's strength, two at the end's. Drawn either way round, as a turned line can face away. */
    private static void quad(GuiGraphics g, float[] p, int rgb, float a0, float a1) {
        Matrix4f m = g.pose().last().pose(); begin(); var b = Tesselator.getInstance().getBuilder(); b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i < 4; i++) b.vertex(m, p[i * 2], p[i * 2 + 1], 0).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, (int) ((i < 2 ? a0 : a1) * 255)).endVertex();
        Tesselator.getInstance().end(); RenderSystem.enableCull();
    }
    private static void begin() { RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); RenderSystem.disableCull(); RenderSystem.setShader(GameRenderer::getPositionColorShader); }
    /** The dark of the tube round the view, with a brass rim. */
    private void tube(GuiGraphics g, float cx, float cy, float r) {
        float far = width + height; ring(g, cx, cy, r + 5, far, 0xFF050507, 0xFF050507); ring(g, cx, cy, r + 2, r + 5, 0xFF6A3A1C, 0xFF2A160B); ring(g, cx, cy, r, r + 2, 0xFFE8B45A, 0xFF9A5A26); ring(g, cx, cy, r * .86f, r, 0x00000000, 0xB0000000);
    }
    private static void ring(GuiGraphics g, float cx, float cy, float in, float out, int c0, int c1) {
        Matrix4f m = g.pose().last().pose(); begin(); var b = Tesselator.getInstance().getBuilder(); b.begin(VertexFormat.Mode.TRIANGLE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i <= 96; i++) { float a = i * Mth.TWO_PI / 96, c = Mth.cos(a), s = Mth.sin(a); b.vertex(m, cx + c * in, cy + s * in, 0).color(c0 >> 16 & 255, c0 >> 8 & 255, c0 & 255, c0 >>> 24).endVertex(); b.vertex(m, cx + c * out, cy + s * out, 0).color(c1 >> 16 & 255, c1 >> 8 & 255, c1 & 255, c1 >>> 24).endVertex(); }
        Tesselator.getInstance().end(); RenderSystem.enableCull();
    }
}
