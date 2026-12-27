package com.aof.buddies.compat.iaf.client;

import com.github.alexthe666.citadel.client.model.AdvancedModelBox;
import com.github.alexthe666.citadel.client.model.TabulaModel;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityFireDragon;
import com.github.alexthe666.iceandfire.entity.EntityIceDragon;
import com.github.alexthe666.iceandfire.entity.EntityLightningDragon;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Model extras for Ice and Fire's dragons (owner, 26 Dec), drawn by {@link IafGlowLayer}:
 * parts from assets/aof_buddies/dragon_extras/<type>.json hung on the dragon's own bones (fire: longer swept-back horns;
 * ice: crystals along the spine that grow with age), a glowing throat while fire and lightning dragons breathe, and
 * lightning dragons' sparks between the horns and along the spine. The same JSON drives tools/dragon_art previews.
 */
public final class DragonExtras {
    record Part(String parent, String name, float[] dims, float[] pos, float[] offset, float[] rot, float[] uv, String tex, float[] scale, boolean grows, int minStage) {}
    /** textures: the JSON's paths as written; a path with {colour} in it means one texture per dragon colour. */
    record Spec(List<Part> parts, Map<String, String> textures, Map<String, float[]> sizes) {}
    private static final Map<String, Spec> SPECS = new HashMap<>();
    private static Field parentField;

    static String folder(EntityDragonBase d) {
        if (d instanceof com.aof.buddies.compat.iaf.dragon.NewDragon n) return n.textureFolder();        // our types: dragon_extras/dunedragon.json etc.
        return d instanceof EntityFireDragon ? "firedragon" : d instanceof EntityIceDragon ? "icedragon" : d instanceof EntityLightningDragon ? "lightningdragon" : null;
    }

    static Spec spec(String folder) {
        return SPECS.computeIfAbsent(folder, f -> {
            List<Part> parts = new ArrayList<>(); Map<String, String> tex = new HashMap<>(); Map<String, float[]> size = new HashMap<>();
            var res = Minecraft.getInstance().getResourceManager().getResource(new ResourceLocation("aof_buddies", "dragon_extras/" + f + ".json"));
            if (res.isEmpty()) return new Spec(parts, tex, size);
            try (var in = new InputStreamReader(res.get().open())) {
                JsonObject o = JsonParser.parseReader(in).getAsJsonObject();
                if (o.has("textures")) for (var e : o.getAsJsonObject("textures").entrySet()) {
                    JsonObject t = e.getValue().getAsJsonObject();
                    tex.put(e.getKey(), t.get("path").getAsString());   // kept as text: "{colour}" is not allowed in a ResourceLocation
                    size.put(e.getKey(), arr(t.getAsJsonArray("size")));
                }
                for (var el : o.getAsJsonArray("parts")) {
                    JsonObject p = el.getAsJsonObject();
                    parts.add(new Part(p.get("parent").getAsString(), p.get("name").getAsString(), arr(p.getAsJsonArray("dims")), arr(p.getAsJsonArray("pos")),
                            arr(p.getAsJsonArray("offset")), arr(p.getAsJsonArray("rot")), arr(p.getAsJsonArray("uv")),
                            p.has("tex") ? p.get("tex").getAsString() : "dragon", p.has("scale") ? arr(p.getAsJsonArray("scale")) : new float[]{1, 1, 1},
                            p.has("grows") && p.get("grows").getAsBoolean(), p.has("minStage") ? p.get("minStage").getAsInt() : 1));
                }
            } catch (Exception ex) { com.aof.buddies.BuddiesMod.LOG.warn("AOF dragon extras: couldn't read {}", f, ex); }
            return new Spec(parts, tex, size);
        });
    }
    private static float[] arr(JsonArray a) { float[] f = new float[a.size()]; for (int i = 0; i < f.length; i++) f[i] = a.get(i).getAsFloat(); return f; }

    // ---- bones ----
    private static AdvancedModelBox parentOf(AdvancedModelBox b) {
        try {
            if (parentField == null) { parentField = AdvancedModelBox.class.getDeclaredField("parent"); parentField.setAccessible(true); }
            return (AdvancedModelBox) parentField.get(b);
        } catch (Exception e) { return null; }
    }
    /** Applies a bone's whole chain of transforms, root first, so what's drawn next moves with that bone. */
    static boolean toBone(PoseStack ps, TabulaModel m, String name) { return toBone(ps, m, name, null); }
    /** As above, but starting at the part named root (included) instead of the model's root. */
    static boolean toBone(PoseStack ps, TabulaModel m, String name, String root) {
        AdvancedModelBox b = m.getCube(name);
        if (b == null) return false;
        List<AdvancedModelBox> chain = new ArrayList<>();
        for (AdvancedModelBox x = b; x != null; x = parentOf(x)) {
            chain.add(0, x);
            if (root != null && root.equals(x.boxName)) break;
        }
        if (root != null && !root.equals(chain.get(0).boxName)) return false;
        for (AdvancedModelBox x : chain) x.translateAndRotate(ps);
        return true;
    }

    // ---- extra parts ----
    static void parts(EntityDragonBase d, TabulaModel m, PoseStack ps, MultiBufferSource buf, int light, ResourceLocation dragonTex) {
        String f = folder(d);
        if (f != null) draw(spec(f), m, ps, buf, light, dragonTex, d.getDragonStage(), null);
    }

    /** Called from IafSkullRenderMixin. */
    public static void skullHook(String folder, TabulaModel m, PoseStack ps, MultiBufferSource buf, int light, int stage) { skull(folder, m, ps, buf, light, stage); }

    /** A placed skull (Ice and Fire's RenderDragonSkull draws the model's Head): our head extras, in bone. */
    static void skull(String folder, TabulaModel m, PoseStack ps, MultiBufferSource buf, int light, int stage) {
        draw(spec(folder + "_skull"), m, ps, buf, light, null, stage, "Head");
    }

    private static void draw(Spec s, TabulaModel m, PoseStack ps, MultiBufferSource buf, int light, ResourceLocation dragonTex, int dragonStage, String root) {
        if (s.parts().isEmpty()) return;
        Map<String, Part> ours = new HashMap<>();
        for (Part p : s.parts()) ours.put(p.name(), p);
        int stage = Math.max(1, Math.min(5, dragonStage));
        float growth = switch (stage) { case 1 -> 0; case 2 -> .45f; case 3 -> .7f; case 4 -> .9f; default -> 1; };
        for (Part p : s.parts()) {
            if (p.grows() && growth <= 0) continue;
            boolean below = false;
            for (Part x2 = p; x2 != null; x2 = ours.get(x2.parent())) if (x2.minStage() > stage) below = true;
            if (below) continue;
            List<Part> chain = new ArrayList<>();
            Part x = p;
            while (x != null) { chain.add(0, x); x = ours.get(x.parent()); }
            ps.pushPose();
            if (!toBone(ps, m, chain.get(0).parent(), root)) { ps.popPose(); continue; }
            for (Part c : chain) {
                ps.translate(c.pos()[0] / 16f, c.pos()[1] / 16f, c.pos()[2] / 16f);
                ps.mulPose(Axis.ZP.rotationDegrees(c.rot()[2])); ps.mulPose(Axis.YP.rotationDegrees(c.rot()[1])); ps.mulPose(Axis.XP.rotationDegrees(c.rot()[0]));
                float g = c.grows() ? growth : 1;
                ps.scale(c.scale()[0] * g, c.scale()[1] * g, c.scale()[2] * g);
            }
            boolean own = !"dragon".equals(p.tex());
            ResourceLocation tex = own ? texture(s, p.tex(), dragonTex) : dragonTex;
            float[] size = own ? s.sizes().get(p.tex()) : new float[]{256, 128};
            if (tex != null && size != null && p.dims()[0] * p.dims()[1] * p.dims()[2] > 0) {   // zero-size parts only carry a transform
                boolean clear = "crystal".equals(p.tex());                                // only crystals are see-through; horn, bone and the rest are solid
                VertexConsumer vc = buf.getBuffer(clear ? RenderType.entityTranslucent(tex) : RenderType.entityCutoutNoCull(tex));
                box(ps, vc, p, size[0], size[1], light, clear ? .92f : 1);
            }
            ps.popPose();
        }
    }

    private static final Map<String, ResourceLocation> TEX = new HashMap<>();
    /** One of the spec's own textures. A path with {colour} picks the one painted for this dragon's colour (its texture
     *  file name without the stage, e.g. "red" or "sandstone"; tools/dragon_art); null if that file doesn't exist. */
    static ResourceLocation texture(Spec s, String key, ResourceLocation dragonTex) {
        String path = s.textures().get(key);
        if (path == null) return null;
        String colour = "";
        if (path.contains("{colour}")) {
            if (dragonTex == null) return null;
            String file = dragonTex.getPath().substring(dragonTex.getPath().lastIndexOf('/') + 1).replace(".png", "");
            colour = file.replaceAll("_\\d+(_sleeping)?$", "");
        }
        String full = path.replace("{colour}", colour);
        return TEX.computeIfAbsent(full, f -> {
            ResourceLocation r = ResourceLocation.tryParse(f);
            return r != null && Minecraft.getInstance().getResourceManager().getResource(r).isPresent() ? r : null;
        });
    }

    /** A box with Minecraft's box texture layout (like ModelPart.Cube), in Tabula units. */
    static void box(PoseStack ps, VertexConsumer vc, Part p, float tw, float th, int light, float a) {
        float x0 = p.offset()[0] / 16f, y0 = p.offset()[1] / 16f, z0 = p.offset()[2] / 16f;
        float w = p.dims()[0], h = p.dims()[1], dd = p.dims()[2];
        float x1 = x0 + w / 16f, y1 = y0 + h / 16f, z1 = z0 + dd / 16f, u = p.uv()[0], v = p.uv()[1];
        Matrix4f M = ps.last().pose(); Matrix3f N = ps.last().normal();
        float[][] q = {
                {x1, y0, z0, x0, y0, z0, x0, y0, z1, x1, y0, z1, u + dd, v, u + dd + w, v + dd, 0, -1, 0},             // top
                {x1, y1, z1, x0, y1, z1, x0, y1, z0, x1, y1, z0, u + dd + w, v, u + dd + 2 * w, v + dd, 0, 1, 0},     // bottom
                {x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, u + dd, v + dd, u, v + dd + h, -1, 0, 0},            // -x
                {x1, y0, z0, x0, y0, z0, x0, y1, z0, x1, y1, z0, u + dd + w, v + dd, u + dd, v + dd + h, 0, 0, -1},   // front
                {x1, y0, z1, x1, y0, z0, x1, y1, z0, x1, y1, z1, u + 2 * dd + w, v + dd, u + dd + w, v + dd + h, 1, 0, 0},
                {x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, u + 2 * dd + 2 * w, v + dd, u + 2 * dd + w, v + dd + h, 0, 0, 1}};
        for (float[] f : q) {
            float ua = f[12] / tw, va = f[13] / th, ub = f[14] / tw, vb = f[15] / th;
            float[][] uvs = {{ua, va}, {ub, va}, {ub, vb}, {ua, vb}};
            for (int i = 0; i < 4; i++)
                vc.vertex(M, f[i * 3], f[i * 3 + 1], f[i * 3 + 2]).color(1, 1, 1, a).uv(uvs[i][0], uvs[i][1]).overlayCoords(OverlayTexture.NO_OVERLAY)
                        .uv2(light).normal(N, f[16], f[17], f[18]).endVertex();
        }
    }

    // ---- breath ----
    static float breath(EntityDragonBase d, float partial) { return Mth.clamp(d.fireBreathProgress / 10f, 0, 1); }

    // ---- lightning ----
    private static final RandomSource R = RandomSource.create();
    /** Model-space point at a bone's tip (its pivot pushed along by `along` Tabula units). */
    static Vector3f tip(TabulaModel m, String bone, float along) {
        PoseStack p = new PoseStack();
        if (!toBone(p, m, bone)) return null;
        Vector4f v = new Vector4f(0, 0, along / 16f, 1).mul(p.last().pose());
        return new Vector3f(v.x, v.y, v.z);
    }
    /** Arcs of electricity: between the horn tips now and then, and crackling down the spine (more when it's angry or in rain). */
    static void sparks(EntityDragonBase d, TabulaModel m, PoseStack ps, MultiBufferSource buf, float partial) {
        if (!(d instanceof EntityLightningDragon)) return;
        long t = d.level().getGameTime(); int id = d.getId();
        VertexConsumer vc = buf.getBuffer(RenderType.lightning());
        Matrix4f M = ps.last().pose();
        if ((t + id * 31L) % 46 < 3) {
            Vector3f a = tip(m, "HornL3", 3), b = tip(m, "HornR3", 3);
            if (a != null && b != null) arc(vc, M, a, b, t * 7 + id, .9f);
        }
        boolean angry = d.getTarget() != null || d.level().isRainingAt(d.blockPosition().above(2));
        int every = angry ? 5 : 22;
        if ((t + id * 13L) % every < 2) {
            R.setSeed(t * 31 + id);
            int s = 1 + R.nextInt(14);
            Vector3f a = tip(m, "spike" + s, 2), b = tip(m, "spike" + (s + 1), 2);
            if (a != null && b != null) arc(vc, M, a, b, t * 13 + id, .7f);
        }
    }
    private static void arc(VertexConsumer vc, Matrix4f M, Vector3f a, Vector3f b, long seed, float bright) {
        R.setSeed(seed);
        int n = 7; Vector3f prev = a;
        float len = a.distance(b);
        for (int i = 1; i <= n; i++) {
            Vector3f p = new Vector3f(a).lerp(b, i / (float) n);
            if (i < n) p.add((R.nextFloat() - .5f) * len * .35f, (R.nextFloat() - .5f) * len * .35f, (R.nextFloat() - .5f) * len * .35f);
            seg(vc, M, prev, p, .012f, 255, 255, 255, (int) (230 * bright));         // white-hot core
            seg(vc, M, prev, p, .04f, 110, 190, 255, (int) (110 * bright));          // blue glow
            prev = p;
        }
    }
    /** A segment as two crossed thin quads, so it reads from any angle. */
    private static void seg(VertexConsumer vc, Matrix4f M, Vector3f a, Vector3f b, float w, int r, int g, int bl, int al) {
        Vector3f d = new Vector3f(b).sub(a); if (d.lengthSquared() < 1e-8) return;
        Vector3f n1 = new Vector3f(d).cross(0, 1, 0); if (n1.lengthSquared() < 1e-6) n1.set(1, 0, 0); n1.normalize(w);
        Vector3f n2 = new Vector3f(d).cross(n1).normalize(w);
        for (Vector3f n : new Vector3f[]{n1, n2}) {
            vc.vertex(M, a.x - n.x, a.y - n.y, a.z - n.z).color(r, g, bl, al).endVertex();
            vc.vertex(M, a.x + n.x, a.y + n.y, a.z + n.z).color(r, g, bl, al).endVertex();
            vc.vertex(M, b.x + n.x, b.y + n.y, b.z + n.z).color(r, g, bl, al).endVertex();
            vc.vertex(M, b.x - n.x, b.y - n.y, b.z - n.z).color(r, g, bl, al).endVertex();
        }
    }
    static final int FULL = LightTexture.FULL_BRIGHT;
    private DragonExtras() {}
}
