package com.aof.title;

import com.aof.title.Time.Flicker;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Random;

/**
 * The campfire title screen, drawn live. All places are in the painting's own 1920x1080 coordinates; the picture always
 * fills the window. Order: painting, sky, stars, water, windows, lanterns, dragon, castle and tree in front of it, logo,
 * firelight, smoke, flames, the player, sparks and fireflies.
 */
final class Scene {
    static final double W = 1920, H = 1080, FIRE_X = 940, FIRE_Y = 868, LOW = .80;
    static ShaderInstance soft;
    private static ShaderInstance shader() { return soft != null ? soft : GameRenderer.getPositionTexColorShader(); }
    private static Scene now; private static boolean broken;
    private static final long START = Util.getMillis();
    private static final String FREEZE = System.getProperty("aof.title.time");      // for testing: hold one moment
    private static double lastSound = -1;

    /** @return false if Minecraft's own background should be drawn instead */
    static boolean draw(float alpha) {
        if (broken || !Config.ENABLED.get()) return false;
        try { if (now == null) now = new Scene(); now.render(FREEZE != null ? Double.parseDouble(FREEZE) : (Util.getMillis() - START) / 1000.0 % Time.LOOP, alpha); return true; }
        catch (Exception e) { broken = true; TitleMod.LOG.error("The campfire title screen stopped; using Minecraft's own background", e); restore(); return false; }
    }
    static void unload() {
        if (now == null) return; Scene s = now; now = null;
        RenderSystem.recordRenderCall(() -> { var tm = Minecraft.getInstance().getTextureManager(); for (ResourceLocation r : s.loaded) tm.release(r); if (s.figureTarget != null) s.figureTarget.destroyBuffers(); if (s.dragonTarget != null) s.dragonTarget.destroyBuffers(); });
    }

    private final Minecraft mc = Minecraft.getInstance(); private final java.util.List<ResourceLocation> loaded = new java.util.ArrayList<>();
    private final ResourceLocation plate = tex("plate"), sky = tex("sky"), land = tex("land"), lake = tex("lake"), falls = tex("falls"), windows = tex("windows"), halo = tex("halo"), firelight = tex("firelight"), logs = tex("logs"), crate = tex("crate"), glow = tex("glow"),
        logo = tex("logo"), logoFire = tex("logo_fire"), white = new ResourceLocation("textures/misc/white.png"), flame = new ResourceLocation("aof_title", "dynamic/flame");
    private final ResourceLocation[] logoLantern = {tex("logo_lantern1"), tex("logo_lantern2"), tex("logo_lantern3")};
    private final DynamicTexture flameTex = new DynamicTexture(Flames.W, Flames.H, true);
    private final Flames flames = new Flames(); private final Figure figure = new Figure(); private final Dragon dragon;
    private final double[][] sway, phase, stars, lanterns = {{298, 300, 230}, {275, 770, 210}, {1682, 706, 190}}, logoLamps; private final double[] logoBox;
    private final Flicker[] lan = new Flicker[6], lamp = new Flicker[6], win = new Flicker[48]; private final Flicker fireSlow = new Flicker(7, 1.7), fireFast = new Flicker(8, 4.1);
    private final double[][] smoke = new double[17][], ember = new double[34][], fly = new double[12][], spark = new double[70][];
    private RenderTarget figureTarget, dragonTarget; private long flameTick = -1; private double figureTime = -1;
    private double s, ox, oy;                                    // painting -> window

    private Scene() throws java.io.IOException {
        JsonObject d; try (var r = new InputStreamReader(mc.getResourceManager().open(new ResourceLocation("aof_title", "scene.json")), StandardCharsets.UTF_8)) { d = JsonParser.parseReader(r).getAsJsonObject(); }
        sway = grid(d, "sway"); phase = grid(d, "phase"); stars = grid(d, "stars"); logoLamps = grid(d, "lanterns"); logoBox = row(d.getAsJsonArray("logo"));
        mc.getTextureManager().register(flame, flameTex); loaded.add(flame);
        for (int i = 0; i < 6; i++) { lan[i] = new Flicker(41 + i % 3 + i / 3 * 50, i < 3 ? 1.3 : 3.3); lamp[i] = new Flicker(90 + i, i < 3 ? 1.4 : 3.6); }
        for (int i = 0; i < win.length; i++) win[i] = new Flicker(200 + i, .7);
        Random r = new Random(11);
        for (int i = 0; i < smoke.length; i++) smoke[i] = new double[]{r.nextDouble(), r.nextDouble() * 68 - 34, 18 + r.nextDouble() * 26, 2 + r.nextInt(3), r.nextDouble()};
        for (int i = 0; i < ember.length; i++) ember[i] = new double[]{r.nextDouble(), r.nextDouble() * 140 - 70, 170 + r.nextDouble() * 260, 10 + r.nextDouble() * 36, 2 + r.nextInt(4), r.nextDouble(), 2 + r.nextDouble() * 2.4, 4 + r.nextInt(5)};
        for (int i = 0; i < fly.length; i++) fly[i] = new double[]{200 + r.nextDouble() * 1550, 430 + r.nextDouble() * 580, 1 + r.nextInt(2), 1 + r.nextInt(3), r.nextDouble(), r.nextDouble(), 30 + r.nextDouble() * 50, 3 + r.nextInt(4)};
        for (int i = 0; i < spark.length; i++) { double[] k = Flames.STIRS[i % 3]; spark[i] = new double[]{k[0] + r.nextDouble() * .12, .7 + r.nextDouble() * 1.2, r.nextDouble() * 1.9 - .95, (120 + r.nextDouble() * 210) * Math.pow(k[1], .4), 2.6 + r.nextDouble() * 2.4}; }
        Skin.load(figure); dragon = Dragon.load(); if (dragon != null) loaded.add(dragon.lit);
        for (ResourceLocation t : loaded) if (!t.equals(flame) && (dragon == null || !t.equals(dragon.lit))) {
            mc.getTextureManager().getTexture(t).setFilter(true, false); RenderSystem.bindTexture(mc.getTextureManager().getTexture(t).getId());
            if (!t.equals(falls)) { RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE); RenderSystem.texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE); }
        }
    }
    private ResourceLocation tex(String n) { ResourceLocation r = new ResourceLocation("aof_title", "textures/scene/" + n + ".png"); loaded.add(r); return r; }
    private static double[] row(JsonArray a) { double[] d = new double[a.size()]; for (int i = 0; i < d.length; i++) d[i] = a.get(i).getAsDouble(); return d; }
    private static double[][] grid(JsonObject o, String k) { JsonArray a = o.getAsJsonArray(k); double[][] d = new double[a.size()][]; for (int i = 0; i < d.length; i++) d[i] = row(a.get(i).getAsJsonArray()); return d; }

    // ---------------------------------------------------------------- drawing
    private BufferBuilder b;
    private void begin(ResourceLocation t) { RenderSystem.setShader(Scene::shader); RenderSystem.setShaderTexture(0, t); b = Tesselator.getInstance().getBuilder(); b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR); }
    private void end() { BufferUploader.drawWithShader(b.end()); }
    private static float c(double v) { return (float) Time.clamp(v, 0, 1); }
    private void v(double x, double y, double u, double w, double r, double g, double bl, double a) { b.vertex(ox + x * s, oy + y * s, 0).uv((float) u, (float) w).color(c(r), c(g), c(bl), c(a)).endVertex(); }
    private void quad(double x0, double y0, double x1, double y1, double u0, double v0, double u1, double v1, double r, double g, double bl, double a) { v(x0, y0, u0, v0, r, g, bl, a); v(x0, y1, u0, v1, r, g, bl, a); v(x1, y1, u1, v1, r, g, bl, a); v(x1, y0, u1, v0, r, g, bl, a); }
    private void image(ResourceLocation t, double x0, double y0, double x1, double y1, double r, double g, double bl, double a) { begin(t); quad(x0, y0, x1, y1, 0, 0, 1, 1, r, g, bl, a); end(); }
    private void disc(double x, double y, double rx, double ry, double r, double g, double bl, double a) { quad(x - rx, y - ry, x + rx, y + ry, 0, 0, 1, 1, r, g, bl, a); }
    private static void normal() { RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); }
    private static void adding() { RenderSystem.enableBlend(); RenderSystem.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE); }
    private static void restore() { Minecraft.getInstance().getMainRenderTarget().bindWrite(true); RenderSystem.enableCull(); RenderSystem.depthMask(true); RenderSystem.disableDepthTest(); normal(); RenderSystem.setShaderColor(1, 1, 1, 1); }

    /** the painting, or a cut-out of it, on a mesh whose plants sway */
    private void painting(ResourceLocation t, double t0, int gx0, int gx1, int gy1, double cx, double cy, double cw, double ch, double alpha) {
        double L = Time.LOOP, T = Time.TAU, wind = (.65 + .35 * Math.sin(T * 2 * t0 / L + .6)) * Config.WIND.get(); begin(t);
        for (int j = 0; j < gy1; j++) for (int i = gx0; i < gx1; i++) for (int k = 0; k < 4; k++) {
            int a = i + (k == 2 || k == 3 ? 1 : 0), e = j + (k == 1 || k == 2 ? 1 : 0); double x = a * 20, y = e * 20, m = sway[e][a], p = phase[e][a];
            double dx = m * (Math.sin(T * 5 * t0 / L + p) * wind + .35 * Config.WIND.get() * Math.sin(T * 11 * t0 / L + p * 2.1)), dy = m * .22 * Config.WIND.get() * Math.sin(T * 5 * t0 / L + p + 1.1);
            v(x, y, (x + dx - cx) / cw, (y + dy - cy) / ch, 1, 1, 1, alpha);
        }
        end();
    }

    private void render(double t, float alpha) {
        double gw = mc.getWindow().getGuiScaledWidth(), gh = mc.getWindow().getGuiScaledHeight(), T = Time.TAU, L = Time.LOOP; s = Math.max(gw / W, gh / H); ox = (gw - W * s) / 2; oy = (gh - H * s) * .12;
        double flare = Flames.flare(t), fire = 1 + .10 * fireSlow.at(t) + .06 * fireFast.at(t) + .34 * flare; boolean bits = Config.SPARKS.get(); drawActors(t, fire);
        RenderSystem.disableCull(); RenderSystem.disableDepthTest(); RenderSystem.depthMask(false); RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.disableBlend(); painting(plate, t, 0, 96, 54, 0, 0, W, H, 1); normal();
        // clouds: two copies drifting half a cycle apart, faded so neither ever jumps
        double half = L / 2; for (int i = 0; i < 2; i++) { double ph = ((t + i * half / 2) % half) / half, w = .5 - .5 * Math.cos(T * (t % half) / half), d = (ph - .5) * 20; begin(sky); quad(420, 0, 1920, 620, d / 1500, 0, 1 + d / 1500, 1, 1, 1, 1, i == 0 ? 1 : 1 - w); end(); }
        adding(); begin(glow); for (double[] k : stars) { double g = .62 + .46 * Time.wave(k[3], t, k[4]); disc(k[0] + .5, k[1] + .5, k[2] * .8, k[2] * .8, k[5] / 160, k[6] / 160, k[7] / 160, g); } end();
        // waterfalls and lake
        double run = -t * 14 / L; begin(falls); strip(1406, 1503, 578, 724, run, .16); strip(1281, 1308, 634, 724, run, .13); end();
        normal(); begin(lake); for (int i = 0; i < 52; i++) { double y = 738 + i * 2, d = 2.6 * Math.sin(y * .55 + T * 14 * t / L) + 1.5 * Math.sin(y * 1.3 - T * 9 * t / L); quad(1096 + d, y, 1592 + d, y + 2, 0, i / 52.0, 1, (i + 1) / 52.0, 1, 1, 1, 1); } end();
        // candles in the castle, and the camp's lanterns
        adding(); begin(windows); for (int i = 0; i < 48; i++) { double u = i % 8 / 8.0, w = i / 8 / 6.0, a = .12 + .13 * win[i].at(t); quad(1170 + 480 * u, 300 + 340 * w, 1230 + 480 * u, 300 + 340 * (w + 1 / 6.0), u, w, u + .125, w + 1 / 6.0, 1, 1, 1, a); } end();
        begin(glow); for (int i = 0; i < 3; i++) { double q = lan[i].at(t) * .6 + lan[i + 3].at(t) * .4; double[] k = lanterns[i]; disc(k[0], k[1], k[2], k[2], 1, .52, .16, .10 + .085 * q); disc(k[0], k[1], 52, 60, 1, .62, .25, .12 + .13 * q); } end();
        if (dragon != null && dragonTarget != null && Config.DRAGON.get()) {
            double r = dragon.radius; target(dragonTarget, dragon.sx - r, dragon.sy - r, dragon.sx + r, dragon.sy + r, 1 - .20 * dragon.haze()); normal();
            double behind = Time.clamp((dragon.distance - 940) / 120, 0, 1); if (behind > 0) painting(land, t, 50, 87, 38, 1000, 0, 920, 760, behind); painting(land, t, 87, 96, 38, 1000, 0, 920, 760, 1);
        }
        normal(); image(halo, 0, 0, W, H, 1, 1, 1, 1); double x = logoBox[0], y = logoBox[1], x1 = x + logoBox[2], y1 = y + logoBox[3]; image(logo, x, y, x1, y1, 1, 1, 1, 1);
        adding(); for (int i = 0; i < 3; i++) { double q = .84 + .16 * lamp[i].at(t) + .07 * lamp[i + 3].at(t); image(logoLantern[i], x, y, x1, y1, 1, 1, 1, q); begin(glow); disc(logoLamps[i][0], logoLamps[i][1], 74, 74, 1, .55, .18, .22 * q); end(); }
        image(logoFire, x, y, x1, y1, 1, 1, 1, .75 * fire * fire);
        // firelight over the camp, smoke, flames, logs
        for (double left = fire - LOW; left > 0; left -= 1) image(firelight, 0, 0, W, H, 1, 1, 1, left); begin(glow); disc(FIRE_X, 770, 420, 420, 1, .40, .10, (26 * fire - 14) / 255); end();
        normal(); if (bits) { begin(white); for (double[] k : smoke) {
            double q = (k[3] * t / L + k[0]) % 1, px = Math.round((FIRE_X + k[1] * (.35 + q) + k[2] * Math.sin(T * (q * 1.3 + k[4])) * q + 16 * q) / 11) * 11, py = Math.round((700 - 255 * q) / 11) * 11, z = ((int) (2 + 3 * Math.sin(Math.PI * Math.min(q * 1.25, 1)))) * 5.5;
            quad(px - z, py - z, px + z, py + z, 0, 0, 1, 1, (196 - 84 * q) / 255, (128 - 44 * q) / 255, (104 + 24 * q) / 255, .17 * Math.pow(Math.sin(Math.PI * q), 1.2)); } end(); }
        long tick = (long) (t * 20); if (tick != flameTick) { flameTick = tick; flames.draw(tick / 20.0, flameTex.getPixels()); flameTex.upload(); }
        adding(); begin(glow); disc(FIRE_X, 800, 190, 170, 1, .46, .10, .50 * fire); disc(FIRE_X, 815, 105, 95, 1, .62, .22, .40 * fire); end();
        normal(); double fx = FIRE_X - Flames.W * Flames.CELL / 2.0, fy = FIRE_Y - Flames.H * Flames.CELL + 14; image(flame, fx, fy, fx + Flames.W * Flames.CELL, fy + Flames.H * Flames.CELL, 1, 1, 1, 1); image(logs, 800, 800, 1070, 930, 1, 1, 1, 1);
        if (bits) for (int pass = 0; pass < 2; pass++) { if (pass == 0) { adding(); begin(glow); } else { normal(); begin(white); } for (double[] k : ember) { double q = (k[4] * t / L + k[0]) % 1; dot(pass, FIRE_X + k[1] * (.3 + q * 1.2) + k[3] * Math.sin(T * (q * 1.6 + k[5])) * q, 815 - k[2] * q * 1.25, k[6] * (1 - .5 * q) / 2 + .5, 1, (150 - 60 * q) / 255, (50 - 30 * q) / 255, Math.pow(1 - q, .7) * (.75 + .25 * Time.wave(k[7] * 3, t, k[5])), 11); } end(); }
        if (figureTarget != null && Config.PLAYER.get()) player(t, fire);
        if (bits) for (int pass = 0; pass < 2; pass++) {
            if (pass == 0) { adding(); begin(glow); } else { normal(); begin(white); }
            for (int i = 0; i < spark.length; i++) { double[] k = spark[i]; double d = t - k[0], q = d / k[1]; if (d > 0 && q < 1) { double a = Math.pow(1 - q, .8); dot(pass, FIRE_X - 18 + Math.sin(k[2]) * k[3] * d * (1 - .35 * q) + 8 * Math.sin(d * 9 + i), 832 - Math.cos(k[2]) * k[3] * d * (1 - .42 * q) + 30 * d * d, k[4] * .5 + .4, 1, (190 * a + 50) / 255, 70 * a / 255, Math.min(a * 1.2, 1), 13); } }
            for (double[] k : fly) { double g = Math.pow(Math.max(0, Time.wave(k[7], t, k[4])), 1.5); if (g > .12) dot(pass, k[0] + k[6] * Time.wave(k[2], t, k[4]) + .4 * k[6] * Time.wave(k[3] * 2, t, k[5]), k[1] + .45 * k[6] * Time.wave(k[3], t, k[5]), 2.3, 1, .84, .38, g, 20); }
            end();
        }
        if (alpha < 1) { normal(); begin(white); quad(-W, -H, 2 * W, 2 * H, 0, 0, 1, 1, 0, 0, 0, 1 - alpha); end(); }
        restore(); crackle(t);
    }
    private void strip(double x0, double x1, double y0, double y1, double run, double a) {      // soft on every side
        double e = (x1 - x0) * .18, m = y0 + 14, n = y1 - 12; double[] xs = {x0, x0 + e, x1 - e, x1}, ys = {y0, m, n, y1};
        for (int j = 0; j < 3; j++) for (int i = 0; i < 3; i++) for (int k = 0; k < 4; k++) { int p = i + (k == 2 || k == 3 ? 1 : 0), q = j + (k == 1 || k == 2 ? 1 : 0); v(xs[p], ys[q], xs[p] / 96, ys[q] / 256 + run, .62, .58, 1, p == 0 || p == 3 || q == 0 || q == 3 ? 0 : a); }
    }
    private void dot(int pass, double x, double y, double r, double cr, double cg, double cb, double a, double halo) { if (pass == 0) disc(x, y, halo, halo, cr, cg, cb, a * .55); else quad(x - r, y - r, x + r, y + r, 0, 0, 1, 1, cr, cg, cb, a); }

    private static final double FX0 = 300, FY0 = 380, FX1 = 980, FY1 = 980;
    private void player(double t, double fire) {
        normal(); begin(glow); disc(560, 868, 150, 20, 0, 0, 0, .75); disc(712, 944, 95, 20, 0, 0, 0, .65); end();
        target(figureTarget, FX0, FY0, FX1, FY1, 1); normal(); double k = 1 - .25 * Time.clamp(1 - fire, 0, 1); image(crate, 376, 852, 676, 1010, k, k, k, 1);
        double q = (t - 13.96) / .46, px = 0, py = 0, a = 0;                     // the pebble: waits by his foot, then flies into the flames
        if (q > 0 && q < 1) { px = 790 + 146 * q; py = 912 - 200 * q * (1 - q) - 62 * q; a = 1; } else if (t > 12.5 && q <= 0) { px = 790; py = 912; a = Time.ease((t - 12.5) / .3); }
        if (a > 0) { double l = q > 0 ? .9 + .5 * q : .72; begin(white); quad(px - 7, py - 7, px + 7, py + 7, 0, 0, 1, 1, .59 * l, .44 * l, .38 * l, a); quad(px - 7, py, px + 7, py + 7, 0, 0, 1, 1, 0, 0, 0, .3 * a); end(); }
    }
    private void target(RenderTarget r, double x0, double y0, double x1, double y1, double a) {
        RenderSystem.enableBlend(); RenderSystem.blendFunc(SourceFactor.ONE, DestFactor.ONE_MINUS_SRC_ALPHA); RenderSystem.setShader(Scene::shader); RenderSystem.setShaderTexture(0, r.getColorTextureId());
        b = Tesselator.getInstance().getBuilder(); b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR); quad(x0, y0, x1, y1, 0, 1, 1, 0, a, a, a, a); end();
    }

    // ---------------------------------------------------------------- the player and the dragon, drawn apart so their edges can be smoothed
    private RenderTarget sized(RenderTarget r, double w, double h) {
        int smooth = Config.SMOOTHING.get(); double k = Math.min(s * mc.getWindow().getGuiScale() * smooth, 3000 / Math.max(w, h)); int pw = Math.max((int) Math.round(w * k), 16), ph = Math.max((int) Math.round(h * k), 16);
        if (r != null && r.width == pw && r.height == ph) return r; if (r != null) r.destroyBuffers();
        r = new TextureTarget(pw, ph, true, Minecraft.ON_OSX); r.setFilterMode(GL11.GL_LINEAR); r.setClearColor(0, 0, 0, 0); return r;
    }
    private void into(RenderTarget r, double x0, double y0, double x1, double y1, double depth) {
        r.clear(Minecraft.ON_OSX); r.bindWrite(true); RenderSystem.backupProjectionMatrix(); RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho((float) x0, (float) x1, (float) y1, (float) y0, (float) -depth, (float) depth), VertexSorting.ORTHOGRAPHIC_Z);
        PoseStack p = RenderSystem.getModelViewStack(); p.pushPose(); p.setIdentity(); RenderSystem.applyModelViewMatrix(); RenderSystem.disableCull(); RenderSystem.enableDepthTest(); RenderSystem.depthFunc(GL11.GL_LEQUAL); RenderSystem.depthMask(true); RenderSystem.disableBlend(); RenderSystem.setShaderColor(1, 1, 1, 1);
    }
    private void outOf() { RenderSystem.getModelViewStack().popPose(); RenderSystem.applyModelViewMatrix(); RenderSystem.restoreProjectionMatrix(); RenderSystem.disableDepthTest(); mc.getMainRenderTarget().bindWrite(true); }

    private void drawActors(double t, double fire) {
        if (Config.PLAYER.get()) {
            if (Math.abs(t - figureTime) > .012) { figureTime = t; figure.update(t, fire); }
            figureTarget = sized(figureTarget, FX1 - FX0, FY1 - FY0); into(figureTarget, FX0, FY0, FX1, FY1, 400); RenderSystem.setShader(GameRenderer::getPositionColorShader);
            BufferBuilder q = Tesselator.getInstance().getBuilder(); q.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR); float[] o = figure.out;
            for (int i = 0; i < figure.outN; i += 6) q.vertex(o[i], o[i + 1], o[i + 2]).color(o[i + 3], o[i + 4], o[i + 5], 1f).endVertex(); BufferUploader.drawWithShader(q.end()); outOf();
        }
        if (dragon != null && Config.DRAGON.get()) {
            dragon.update(t); if (dragonTarget == null || dragonTarget.width != dragonSize()) { if (dragonTarget != null) dragonTarget.destroyBuffers(); int n = dragonSize(); dragonTarget = new TextureTarget(n, n, true, Minecraft.ON_OSX); dragonTarget.setFilterMode(GL11.GL_LINEAR); dragonTarget.setClearColor(0, 0, 0, 0); }
            double r = dragon.radius, h = dragon.haze(), g = (t / L4 % 1) * 16; int i = (int) g; double f = g - i, k = Math.min(1, 1.35 * (1 - .85 * h)); into(dragonTarget, dragon.sx - r, dragon.sy - r, dragon.sx + r, dragon.sy + r, 2000);
            dragonPass(dragon.lit, 1, true); RenderSystem.enableBlend(); RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ZERO, DestFactor.ONE); RenderSystem.depthMask(false);
            for (int j = 0; j < 2; j++) { dragonPass(dragon.glow[i % 16], k * (1 - f), false); dragonPass(dragon.glow[(i + 1) % 16], k * f, false); } dragonPass(dragon.eyes, k, false); RenderSystem.depthMask(true); outOf();
        }
    }
    private static final double L4 = Time.LOOP / 4;
    /** big enough for the closest pass; the far dragon simply gets smoother edges */
    private int dragonSize() { return (int) Time.clamp(Math.round(800 * s * mc.getWindow().getGuiScale() * Config.SMOOTHING.get() / 64) * 64, 256, 2560); }
    private void dragonPass(ResourceLocation t, double a, boolean lit) {
        RenderSystem.setShader(lit ? GameRenderer::getPositionTexColorShader : Scene::shader); RenderSystem.setShaderTexture(0, t); BufferBuilder q = Tesselator.getInstance().getBuilder(); q.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR); float[] o = dragon.out;
        for (int i = 0; i < dragon.outN; i += 8) q.vertex(o[i], o[i + 1], o[i + 2]).uv(o[i + 3], o[i + 4]).color(lit ? o[i + 5] : 1, lit ? o[i + 6] : 1, lit ? o[i + 7] : 1, (float) a).endVertex(); BufferUploader.drawWithShader(q.end());
    }

    // ---------------------------------------------------------------- sound
    private long nextCrackle;
    private void crackle(double t) {
        long now = Util.getMillis(); if (FREEZE != null || !Config.SOUND.get()) return; Random r = new Random();
        for (double[] k : Flames.STIRS) if (lastSound >= 0 && lastSound < k[0] && t >= k[0] && t - lastSound < 1) { play(1.0, 1.15 + r.nextDouble() * .2); play(.8, .8); }
        lastSound = t; if (now >= nextCrackle) { if (nextCrackle > 0) play(.45 + r.nextDouble() * .4, .7 + r.nextDouble() * .6); nextCrackle = now + 700 + r.nextInt(1900); }
    }
    private void play(double volume, double pitch) {
        mc.getSoundManager().play(new SimpleSoundInstance(SoundEvents.CAMPFIRE_CRACKLE.getLocation(), SoundSource.AMBIENT, (float) (volume * Config.VOLUME.get()), (float) pitch, RandomSource.create(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
    }
}
