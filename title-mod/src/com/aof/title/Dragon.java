package com.aof.title;

import com.aof.title.V3.M3;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipInputStream;

/**
 * The pack's Astral dragon circling the castle: Ice and Fire's lightning dragon body and wing beats, read from that mod,
 * with the textures from Buddies and Bosses. Without either mod there is simply no dragon.
 */
final class Dragon {
    static final double F = 1995, HORIZON = 560;
    private static final String BODY = "models/tabula/lightningdragon/lightningdragon_", SKIN = "textures/dragon/astraldragon/constellation_1";
    // screen place and distance along the round: from behind the castle, past the moon, over the towers and away
    private static final double[][] PATH = {{0, 1420, 318, 1700}, {3, 1600, 345, 1650}, {5.6, 1745, 250, 1500}, {7.6, 1800, 172, 1150}, {9.4, 1712, 152, 790}, {11.2, 1560, 190, 580}, {12.9, 1365, 290, 590}, {14.6, 1180, 392, 720}, {16.6, 1062, 436, 980}, {18.6, 1090, 425, 1300}, {21.2, 1240, 360, 1550}};
    private static final double[][] GLIDE = {{0, .7}, {2.2, .15}, {5, .1}, {8.6, 0}, {10.2, .55}, {11.2, .95}, {13, .95}, {14.2, .1}, {18, .05}, {20.4, .6}, {24, .7}};
    private static final double[][] TILT = {{0, .35}, {5.6, .35}, {8, .55}, {10.5, .72}, {12.2, .80}, {14.2, .78}, {16.5, .45}, {19, .35}, {24, .35}};
    private static final double[][] LEAN = {{0, 0}, {10.2, 0}, {11.5, 1}, {12.3, 1}, {13.6, 0}, {24, 0}}, LEVEL = {{0, 0}, {10.6, 0}, {12, 1}, {15, 1}, {17, 0}, {24, 0}};
    private static final double[] MAX = {5, 4.6, 10};                       // brightest light the lit texture is made for

    private static final class Part { int parent; double[] rot, pos; }
    private record Face(int part, V3[] c, float u0, float v0, float u1, float v1) {}
    private final List<Part> parts = new ArrayList<>(); private final Map<String, Integer> byName = new HashMap<>(); private final List<Face> faces = new ArrayList<>();
    private final double[][][] beatRot = new double[7][][], beatPos = new double[7][][];
    private final double[] beats = new double[24 * 60 + 1];                 // wing beats so far, a whole number per round
    ResourceLocation lit; final ResourceLocation[] glow = new ResourceLocation[16]; ResourceLocation eyes;

    /** x, y, z, u, v, r, g, b per vertex, four per face, in the painting's coordinates */
    float[] out; int outN; double distance, sx, sy, radius;

    static Dragon load() {
        try { return new Dragon(); } catch (Exception e) { TitleMod.LOG.info("No dragon on the title screen: {}", e.toString()); return null; }
    }
    private static InputStream open(String ns, String path) throws java.io.IOException { return Minecraft.getInstance().getResourceManager().open(new ResourceLocation(ns, path)); }
    private static JsonObject tabula(String pose) throws java.io.IOException {
        try (ZipInputStream z = new ZipInputStream(open("iceandfire", BODY + pose + ".tbl"))) {
            while (true) { var e = z.getNextEntry(); if (e == null) throw new java.io.IOException("no model in " + pose); if (e.getName().equals("model.json")) return JsonParser.parseReader(new InputStreamReader(z, StandardCharsets.UTF_8)).getAsJsonObject(); }
        }
    }
    private static double[] nums(JsonObject o, String k) { JsonArray a = o.getAsJsonArray(k); double[] d = new double[a.size()]; for (int i = 0; i < d.length; i++) d[i] = a.get(i).getAsDouble(); return d; }

    private Dragon() throws java.io.IOException {
        JsonObject base = tabula("flight1"); double tw = base.get("textureWidth").getAsDouble(), th = base.get("textureHeight").getAsDouble();
        walk(base.getAsJsonArray("cubes"), -1, tw, th);
        for (int i = 0; i < 7; i++) {
            double[][] r = new double[parts.size()][], p = new double[parts.size()][];
            for (int k = 0; k < r.length; k++) { r[k] = parts.get(k).rot; p[k] = parts.get(k).pos; }
            pose(tabula(i < 6 ? "flight" + (i + 1) : "flying").getAsJsonArray("cubes"), r, p); beatRot[i] = r; beatPos[i] = p;
        }
        double sum = 0; for (int i = 1; i < beats.length; i++) { sum += .62 * (1 - .8 * Time.value(GLIDE, (i - 1) / 60.0)) / 60; beats[i] = sum; }
        double fit = Math.round(sum) / sum; for (int i = 0; i < beats.length; i++) beats[i] *= fit;
        out = new float[faces.size() * 4 * 8];
        try (NativeImage im = NativeImage.read(open("aof_buddies", SKIN + ".png"))) {
            NativeImage o = new NativeImage(im.getWidth(), im.getHeight(), false); double[] floor = {.0045, .003, .011};
            for (int y = 0; y < im.getHeight(); y++) for (int x = 0; x < im.getWidth(); x++) {
                int p = im.getPixelRGBA(x, y), q = p & 0xFF000000;          // stored as ABGR
                for (int c = 0; c < 3; c++) { double a = Math.min(Figure.lin((p >> (8 * c) & 255) / 255.0) * 2.1 + floor[c], 1) * MAX[c]; q |= (int) (Math.pow(Math.min(a / (1 + .3 * a), 1), 1 / 2.2) * 255) << (8 * c); }
                o.setPixelRGBA(x, y, q);
            }
            lit = new ResourceLocation("aof_title", "dynamic/dragon"); Minecraft.getInstance().getTextureManager().register(lit, new DynamicTexture(o));
        }
        for (int i = 0; i < 16; i++) glow[i] = new ResourceLocation("aof_buddies", SKIN + "_glow_" + i + ".png");
        eyes = new ResourceLocation("aof_buddies", SKIN + "_eyes.png");
    }
    private void pose(JsonArray cubes, double[][] r, double[][] p) {
        for (JsonElement e : cubes) { JsonObject c = e.getAsJsonObject(); Integer i = byName.get(c.get("name").getAsString()); if (i != null) { r[i] = nums(c, "rotation"); p[i] = nums(c, "position"); } if (c.has("children")) pose(c.getAsJsonArray("children"), r, p); }
    }
    private void walk(JsonArray cubes, int parent, double tw, double th) {
        for (JsonElement e : cubes) {
            JsonObject c = e.getAsJsonObject(); Part p = new Part(); int id = parts.size(); p.parent = parent; p.rot = nums(c, "rotation"); p.pos = nums(c, "position"); parts.add(p); byName.put(c.get("name").getAsString(), id);
            double[] s = nums(c, "dimensions"), o = nums(c, "offset"), t = nums(c, "txOffset"); double w = s[0], h = s[1], d = s[2], u = t[0], v = t[1], x0 = o[0], y0 = o[1], z0 = o[2], x1 = x0 + w, y1 = y0 + h, z1 = z0 + d;
            boolean mir = c.has("txMirror") && c.get("txMirror").getAsBoolean(), hid = c.has("hidden") && c.get("hidden").getAsBoolean();
            if (!hid && w + h + d > 0) {
                face(id, mir, tw, th, u + d, v, w, d, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1); face(id, mir, tw, th, u + d + w, v, w, d, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0);
                face(id, mir, tw, th, u, v + d, d, h, x0, y0, z1, x0, y0, z0, x0, y1, z0, x0, y1, z1); face(id, mir, tw, th, u + d, v + d, w, h, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0);
                face(id, mir, tw, th, u + d + w, v + d, d, h, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0); face(id, mir, tw, th, u + 2 * d + w, v + d, w, h, x1, y0, z1, x0, y0, z1, x0, y1, z1, x1, y1, z1);
            }
            if (c.has("children")) walk(c.getAsJsonArray("children"), id, tw, th);
        }
    }
    private void face(int id, boolean mir, double tw, double th, double u, double v, double w, double h, double... p) {
        if (w <= 0 || h <= 0) return; double a = mir ? u + w : u, b = mir ? u : u + w;
        faces.add(new Face(id, new V3[]{new V3(p[0], p[1], p[2]), new V3(p[3], p[4], p[5]), new V3(p[6], p[7], p[8]), new V3(p[9], p[10], p[11])}, (float) (a / tw), (float) (v / th), (float) (b / tw), (float) ((v + h) / th)));
    }

    // ---------------------------------------------------------------- flight
    private static V3 stop(int i) { double[] c = PATH[Math.floorMod(i, PATH.length)]; double k = c[3] / F; return new V3((c[1] - 960) * k, (HORIZON - c[2]) * k, -c[3]); }
    private static double when(int i) { int n = PATH.length; return PATH[Math.floorMod(i, n)][0] + Math.floorDiv(i, n) * Time.LOOP; }
    private static V3 place(double t) {
        t -= Math.floor(t / Time.LOOP) * Time.LOOP; int i = PATH.length - 1; while (i > 0 && PATH[i][0] > t) i--;
        double t0 = when(i - 1), t1 = when(i), t2 = when(i + 1), t3 = when(i + 2), u = (t - t1) / (t2 - t1); V3 p0 = stop(i - 1), p1 = stop(i), p2 = stop(i + 1), p3 = stop(i + 2);
        V3 m1 = p2.sub(p0).mul((t2 - t1) / (t2 - t0)), m2 = p3.sub(p1).mul((t2 - t1) / (t3 - t1)); double a = u * u, b = a * u;
        return p1.mul(2 * b - 3 * a + 1).add(m1.mul(b - 2 * a + u)).add(p2.mul(-2 * b + 3 * a)).add(m2.mul(b - a));
    }
    private static final double[] SOFT = {.4, .8, 1.1, 1.2, 1.1, .8, .4};
    private static V3 smooth(double t) { V3 s = V3.ZERO; for (int i = 0; i < 7; i++) s = s.add(place(t + (i - 3) * .15).mul(SOFT[i] / 5.8)); return s; }
    private static double spline(double p, double q, double r, double z, double t) { return .5 * (2 * q + (r - p) * t + (2 * p - 5 * q + 4 * r - z) * t * t + (3 * q - p - 3 * r + z) * t * t * t); }
    private void nudge(double[][] r, String part, double x, double y, double z) { Integer i = byName.get(part); if (i != null) { r[i][0] += x; r[i][1] += y; r[i][2] += z; } }

    void update(double t) {
        V3 p = smooth(t), v = smooth(t + .12).sub(smooth(t - .12)).mul(1 / .24), acc = smooth(t + .35).sub(p.mul(2)).add(smooth(t - .35)).mul(1 / .1225);
        V3 f = new V3(v.x(), v.y() * (1 - .95 * Time.value(LEVEL, t)), v.z()).unit(), side = f.cross(V3.UP).unit();
        double lean = Time.value(LEAN, t), bank = Time.clamp(acc.dot(side) / Math.max(v.len(), 60) * .8, -.62, .62) * (1 - lean) - .62 * lean;
        V3 up = side.cross(f).unit(); up = up.mul(Math.cos(bank)).add(side.mul(Math.sin(bank)));
        M3 tip = M3.rx(Time.value(TILT, t)); f = tip.mul(f); up = tip.mul(up); M3 body = new M3(up.cross(f.mul(-1)), up, f.mul(-1));
        double bt = t * 60; int bi = (int) Math.min(bt, beats.length - 2); double ph = beats[bi] + (beats[bi + 1] - beats[bi]) * (bt - bi), g = Time.value(GLIDE, t);
        // wing beat between the mod's own poses, easing into its gliding pose
        double x = (ph - Math.floor(ph)) * 6; int i = (int) x % 6; double k = x - Math.floor(x); int n = parts.size(); double[][] r = new double[n][3], q = new double[n][3];
        for (int j = 0; j < n; j++) for (int c = 0; c < 3; c++) {
            r[j][c] = spline(beatRot[(i + 5) % 6][j][c], beatRot[i][j][c], beatRot[(i + 1) % 6][j][c], beatRot[(i + 2) % 6][j][c], k) * (1 - g) + beatRot[6][j][c] * g;
            q[j][c] = spline(beatPos[(i + 5) % 6][j][c], beatPos[i][j][c], beatPos[(i + 1) % 6][j][c], beatPos[(i + 2) % 6][j][c], k) * (1 - g) + beatPos[6][j][c] * g;
        }
        // neck, head and tail follow the wings a moment later and steer into the turn
        double turn = bank * 30, T = Time.TAU; nudge(r, "Neck1", Math.sin(T * (ph - .1)) * 3 * (1 - g) - 4, -turn * .35, 0); nudge(r, "Neck2", Math.sin(T * (ph - .16)) * 3 * (1 - g), -turn * .35, 0); nudge(r, "Neck3", -Math.sin(T * (ph - .1)) * 3 * (1 - g) + 3, -turn * .3, 0); nudge(r, "Head", 4, -turn * .2, 0);
        nudge(r, "armL1", 0, 0, 24 * g); nudge(r, "armR1", 0, 0, -24 * g);
        for (int j = 1; j < 6; j++) nudge(r, "Tail" + j, Math.sin(T * (ph - .12 * j)) * 3.6 * (1 - g * .6) + 1.5, turn * .42 + Math.sin(T * (6 * t / Time.LOOP - .13 * j)) * 4.5, 0);
        M3[] m = new M3[n]; V3[] o = new V3[n];
        for (int j = 0; j < n; j++) {
            M3 a = M3.rz(Math.toRadians(r[j][2])).mul(M3.ry(Math.toRadians(r[j][1]))).mul(M3.rx(Math.toRadians(r[j][0]))); V3 at = new V3(q[j][0], q[j][1], q[j][2]); int pa = parts.get(j).parent;
            if (pa < 0) { m[j] = a; o[j] = at; } else { m[j] = m[pa].mul(a); o[j] = m[pa].mul(at).add(o[pa]); }
        }
        distance = -p.z(); double s = F / distance, bob = -Math.cos(T * (ph - .08)) * 2.2 * (1 - g), haze = haze(), amb = 1 - .6 * haze; sx = 960 + p.x() * s; sy = HORIZON - p.y() * s; radius = 112 * s + 8; outN = 0;
        for (Face fc : faces) {
            V3[] w = new V3[4]; for (int c = 0; c < 4; c++) { V3 l = m[fc.part].mul(fc.c[c]).add(o[fc.part]); w[c] = body.mul(new V3(-l.x(), -l.y() + 11 + bob, l.z() - 6)).add(p); }
            V3 N = w[1].sub(w[0]).cross(w[3].sub(w[0])).unit(); if (N.dot(w[0]) > 0) N = N.mul(-1); double h = .5 + .5 * N.y();
            double[] L = {(.75 * h + .8 * (1 - h)) * amb, (.7 * h + .42 * (1 - h)) * amb, (1.7 * h + .75 * (1 - h)) * amb};
            add(L, N, .553, .553, -.623, 3.2, 3.0, 6.6); add(L, N, .44, .782, .44, 2.2, 2.0, 4.4); add(L, N, -.123, -.922, -.369, 2.4, .85, .9);
            float cr = shade(L, 0), cg = shade(L, 1), cb = shade(L, 2);
            for (int c = 0; c < 4; c++) { double z = F / -w[c].z(); put((float) (960 + w[c].x() * z), (float) (HORIZON - w[c].y() * z), (float) (w[c].z() + distance), c == 0 || c == 3 ? fc.u0 : fc.u1, c < 2 ? fc.v0 : fc.v1, cr, cg, cb); }
        }
    }
    double haze() { return Time.clamp((distance - 560) / 1500, 0, 1); }
    private static void add(double[] L, V3 n, double x, double y, double z, double r, double g, double b) { double w = (n.x() * x + n.y() * y + n.z() * z + .25) / 1.25; if (w > 0) { w *= w; L[0] += r * w; L[1] += g * w; L[2] += b * w; } }
    private static float shade(double[] L, int c) { return (float) Math.pow(Math.min(L[c] / MAX[c], 1), 1 / 2.2); }
    private void put(float... v) { System.arraycopy(v, 0, out, outN, 8); outN += 8; }
}
