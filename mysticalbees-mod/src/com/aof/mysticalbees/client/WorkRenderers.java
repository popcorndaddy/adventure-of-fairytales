package com.aof.mysticalbees.client;

import com.aof.mysticalbees.decor.work.*;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Matrix4f;

import java.util.List;

/**
 * The renderers for batch 7's working decor (decor/work). Each piece's still parts are an ordinary block model; the
 * parts that move are separate models (tools/quality/rework_b7/work_models.py) turned here about the pivots written in
 * that script. Motion follows the owner's animation directive: springs with a little overshoot for handles and the
 * vane, pendulums for things that hang, a flywheel for the spinner's basket, nothing snapping between poses.
 */
public final class WorkRenderers {
    private WorkRenderers() {}
    static final String NS = "mysticalbees";
    static ResourceLocation m(String n) { return new ResourceLocation(NS, "block/" + n); }
    public static final ResourceLocation TAP_HANDLE = m("honey_tap_handle"), BEE = m("observation_bee"), KEG_HANDLE = m("mead_keg_handle"),
            KEG_BUNG = m("mead_keg_bung"), CRANK = m("hand_honey_spinner_crank"), BASKET = m("hand_honey_spinner_basket"),
            CHIME_STRING = m("comb_wind_chime_string"), CHIME_PIECE = m("comb_wind_chime_piece"),
            SCARECROW_BODY = m("scarecrow_body"), SCARECROW_HEAD = m("scarecrow_head");
    public static final ResourceLocation[] VANE_TOP = {m("bee_weathervane_top_0"), m("bee_weathervane_top_1"), m("bee_weathervane_top_2"), m("bee_weathervane_top_3")};
    public static final List<ResourceLocation> MODELS = List.of(TAP_HANDLE, BEE, KEG_HANDLE, KEG_BUNG, CRANK, BASKET, CHIME_STRING, CHIME_PIECE,
            SCARECROW_BODY, SCARECROW_HEAD, VANE_TOP[0], VANE_TOP[1], VANE_TOP[2], VANE_TOP[3]);

    static float dt() { return Minecraft.getInstance().getDeltaFrameTime(); }
    static double time(Level l, float partial) { return (l == null ? 0 : l.getGameTime()) + partial; }

    static void draw(PoseStack ps, MultiBufferSource buf, BlockState st, ResourceLocation id, int light) {
        var mc = Minecraft.getInstance();
        mc.getBlockRenderer().getModelRenderer().renderModel(ps.last(), buf.getBuffer(RenderType.cutout()), st,
                mc.getModelManager().getModel(id), 1f, 1f, 1f, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.cutout());
    }

    /** Turn the pose to a piece's facing (the models face north), about the block's centre. */
    static void face(PoseStack ps, BlockState st) {
        if (!st.hasProperty(HorizontalDirectionalBlock.FACING)) return;
        ps.translate(0.5, 0, 0.5);
        ps.mulPose(Axis.YP.rotationDegrees(-yRot(st.getValue(HorizontalDirectionalBlock.FACING))));
        ps.translate(-0.5, 0, -0.5);
    }
    static float yRot(Direction d) { return switch (d) { case EAST -> 90; case SOUTH -> 180; case WEST -> 270; default -> 0; }; }

    /** Turn about the y axis through a model point (in pixels). */
    static void aboutY(PoseStack ps, float deg, float x, float z) {
        ps.translate(x / 16, 0, z / 16); ps.mulPose(Axis.YP.rotationDegrees(deg)); ps.translate(-x / 16, 0, -z / 16);
    }

    static TextureAtlasSprite sprite(ResourceLocation id) { return Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(id); }

    /** A box in pixels, each side textured with the sprite's uv rectangle (in sprite pixels). */
    static void box(VertexConsumer v, Matrix4f m, TextureAtlasSprite s, float x0, float y0, float z0, float x1, float y1, float z1,
                    float u0, float v0, float u1, float v1, int light, float r, float g, float b, float a) {
        x0 /= 16; y0 /= 16; z0 /= 16; x1 /= 16; y1 /= 16; z1 /= 16;
        float U0 = s.getU(u0), U1 = s.getU(u1), V0 = s.getV(v0), V1 = s.getV(v1);
        quad(v, m, x0, y1, z0, x1, y1, z0, x1, y0, z0, x0, y0, z0, U0, V0, U1, V1, light, r, g, b, a, 0, 0, -1);
        quad(v, m, x1, y1, z1, x0, y1, z1, x0, y0, z1, x1, y0, z1, U0, V0, U1, V1, light, r, g, b, a, 0, 0, 1);
        quad(v, m, x0, y1, z1, x0, y1, z0, x0, y0, z0, x0, y0, z1, U0, V0, U1, V1, light, r, g, b, a, -1, 0, 0);
        quad(v, m, x1, y1, z0, x1, y1, z1, x1, y0, z1, x1, y0, z0, U0, V0, U1, V1, light, r, g, b, a, 1, 0, 0);
        quad(v, m, x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0, U0, V0, U1, V0 + (V1 - V0) * 0.3f, light, r, g, b, a, 0, 1, 0);
    }
    static void quad(VertexConsumer v, Matrix4f m, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3,
                     float x4, float y4, float z4, float u0, float v0, float u1, float v1, int light, float r, float g, float b, float a, float nx, float ny, float nz) {
        v.vertex(m, x1, y1, z1).color(r, g, b, a).uv(u0, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nx, ny, nz).endVertex();
        v.vertex(m, x2, y2, z2).color(r, g, b, a).uv(u1, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nx, ny, nz).endVertex();
        v.vertex(m, x3, y3, z3).color(r, g, b, a).uv(u1, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nx, ny, nz).endVertex();
        v.vertex(m, x4, y4, z4).color(r, g, b, a).uv(u0, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(nx, ny, nz).endVertex();
    }

    // ---------------------------------------------------------------- Honey Tap
    /** The handle turns a quarter turn open on a spring (a little overshoot and settle), held open while it pours. */
    public static class Tap implements BlockEntityRenderer<HoneyTapBlockEntity> {
        public Tap(BlockEntityRendererProvider.Context c) {}
        @Override public void render(HoneyTapBlockEntity be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            boolean open = be.getBlockState().getValue(HoneyTapBlock.OPEN) || be.pouring(partial);
            float a = be.handle.step(open ? 90 : 0, dt());
            ps.pushPose(); face(ps, be.getBlockState()); aboutY(ps, a, 8, 12);
            draw(ps, buf, be.getBlockState(), TAP_HANDLE, light);
            ps.popPose();
        }
    }

    // ---------------------------------------------------------------- Honey Pot
    /** The honey's surface inside the pot, easing up and down as it fills and empties. */
    public static class Pot implements BlockEntityRenderer<HoneyPotBlockEntity> {
        static final ResourceLocation HONEY = new ResourceLocation("minecraft", "block/honey_block_top");
        public Pot(BlockEntityRendererProvider.Context c) {}
        @Override public void render(HoneyPotBlockEntity be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            float target = be.honey / (float) HoneyPotBlockEntity.CAPACITY;
            if (be.shown < 0) be.shown = target;
            be.shown += (target - be.shown) * Math.min(1f, 0.1f * dt());
            if (be.shown < 0.005f) return;
            float y = (1 + 9.5f * be.shown) / 16, lo = 4.5f / 16, hi = 11.5f / 16;
            TextureAtlasSprite s = sprite(HONEY);
            VertexConsumer v = buf.getBuffer(RenderType.translucent());
            Matrix4f m = ps.last().pose();
            quad(v, m, lo, y, hi, hi, y, hi, hi, y, lo, lo, y, lo, s.getU(4.5), s.getV(4.5), s.getU(11.5), s.getV(11.5), light, 1, 1, 1, 0.92f, 0, 1, 0);
        }
    }

    // ---------------------------------------------------------------- Observation Hive
    /**
     * Little bees crawling on the comb. Each follows its own smooth path, and its own clock runs at a rate that dips to
     * nothing now and then (rate * (1 - cos)), so it walks, slows, stops, and sets off again with no jerk; it always
     * faces the way it walks. By day they are busy and spread over the comb; at night they slow and cluster together.
     */
    public static class Observation implements BlockEntityRenderer<ObservationHiveBlockEntity> {
        public Observation(BlockEntityRendererProvider.Context c) {}
        @Override public void render(ObservationHiveBlockEntity be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            Level l = be.getLevel();
            if (l == null) return;
            double t = time(l, partial);
            long dayTime = l.getDayTime() % 24000;
            float day = Motion.smooth((float) (Math.cos((dayTime - 6000) / 24000.0 * Math.PI * 2) * 2 + 0.6));   // 1 by day, 0 at night, easing at dusk
            long seed = be.getBlockPos().asLong();
            ps.pushPose(); face(ps, be.getBlockState());
            for (int i = 0; i < be.bees; i++) {
                ps.pushPose();
                if (i % 2 == 1) { ps.translate(0.5, 0, 0.5); ps.mulPose(Axis.YP.rotationDegrees(180)); ps.translate(-0.5, 0, -0.5); }   // the far side of the comb
                double ph = ((seed * 31 + i * 977) & 1023) / 1023.0 * 100;
                double rate = 0.012 * (0.25 + 0.75 * day);
                double period = 90 + (i * 37) % 60;
                double tau = rate * (t - period / (2 * Math.PI) * Math.sin(2 * Math.PI * t / period + ph)) + ph;
                double spread = 0.45 + 0.55 * day;
                float[] p = path(tau, i, spread), q = path(tau + 0.02, i, spread);
                float head = (float) Math.toDegrees(Math.atan2(q[0] - p[0], -(q[1] - p[1])));
                ps.translate(p[0] / 16, p[1] / 16, 0);           // to its place on the comb
                ps.mulPose(Axis.ZP.rotationDegrees(-head));      // facing the way it walks
                ps.translate(-0.5, -0.5, 0);                     // the bee model is centred on (8, 8)
                draw(ps, buf, be.getBlockState(), BEE, light);
                ps.popPose();
            }
            ps.popPose();
        }
        /** A bee's place on the comb (pixels, centred on (8, 8)) along its path. */
        static float[] path(double tau, int i, double spread) {
            // at most 4.4 pixels from the middle, so a bee never reaches the frame and never has to stop short against it
            double x = 8 + spread * (3.2 * Math.sin(tau * (1.0 + i * 0.13) + i) + 1.2 * Math.sin(tau * 2.3 + i * 2.7));
            double y = 8 + spread * (3.2 * Math.cos(tau * (0.8 + i * 0.11) + i * 1.9) + 1.2 * Math.sin(tau * 1.9 + i * 0.6));
            return new float[]{(float) x, (float) y};
        }
    }

    // ---------------------------------------------------------------- Candle Rack
    /** The wicks and candles, hanging from the hooks; each swings from its hook when it is hung, dipped, dyed or taken. */
    public static class Rack implements BlockEntityRenderer<CandleRackBlockEntity> {
        static final float[] HOOK = {4.25f, 6.75f, 9.25f, 11.75f};
        static final ResourceLocation WICK = new ResourceLocation("minecraft", "block/tripwire");
        public Rack(BlockEntityRendererProvider.Context c) {}
        @Override public void render(CandleRackBlockEntity be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            ps.pushPose(); face(ps, be.getBlockState());
            VertexConsumer v = buf.getBuffer(RenderType.cutout());
            for (int i = 0; i < CandleRackBlockEntity.HOOKS; i++) {
                Motion.Pendulum p = be.swing[i];
                if (be.touched[i] != be.seen[i]) { if (be.seen[i] != -1) p.speed += 0.05f * (i % 2 == 0 ? 1 : -1); be.seen[i] = be.touched[i]; }
                float a = p.step(0, dt());
                int st = be.stage[i];
                if (st == CandleRackBlockEntity.EMPTY) continue;
                ps.pushPose();
                float c = HOOK[i];
                ps.translate(c / 16, 12.5 / 16, 8 / 16f); ps.mulPose(Axis.XP.rotation(a)); ps.translate(-c / 16, -12.5 / 16, -8 / 16f);
                Matrix4f m = ps.last().pose();
                TextureAtlasSprite w = sprite(WICK);
                float top = 12.5f, body = st == CandleRackBlockEntity.WICK ? 6f : st == CandleRackBlockEntity.ONCE ? 11.5f : 11.25f;
                box(v, m, w, c - 0.15f, body, 7.85f, c + 0.15f, top, 8.15f, 0, 0, 1, 4, light, 0.55f, 0.5f, 0.45f, 1);
                if (st >= CandleRackBlockEntity.ONCE) {
                    float hw = st == CandleRackBlockEntity.ONCE ? 0.65f : 1f, bot = st == CandleRackBlockEntity.ONCE ? 6f : 5.25f;
                    TextureAtlasSprite s = sprite(candle(be.kind[i], be.colour[i]));
                    float k = st == CandleRackBlockEntity.SETTING ? 0.9f : 1f;   // still soft: a touch darker and wetter-looking
                    box(v, m, s, c - hw, bot, 8 - hw, c + hw, body, 8 + hw, 0, 8, 2, 14, light, k, k, k, 1);
                }
                ps.popPose();
            }
            ps.popPose();
        }
        static ResourceLocation candle(int kind, int colour) {
            if (kind == CandleRackBlockEntity.GLOW) return new ResourceLocation(NS, "block/glow_wax_candle");
            if (kind == CandleRackBlockEntity.SOUL) return new ResourceLocation(NS, "block/soul_wax_candle");
            return new ResourceLocation("minecraft", colour < 0 ? "block/candle" : "block/" + DyeColor.byId(colour).getName() + "_candle");
        }
    }

    // ---------------------------------------------------------------- Mead Keg
    /**
     * The tap handle turns open when you draw mead (spring, held for half a second). While it brews, the bung lifts
     * on each bubble: up in three ticks as the gas pushes it, a slight tilt, then it drops and rocks to rest (a damped
     * bounce over about a second), in step with the bubbles and the "blup" from MeadKegBlock and its block entity.
     */
    public static class Keg implements BlockEntityRenderer<MeadKegBlockEntity> {
        public Keg(BlockEntityRendererProvider.Context c) {}
        @Override public void render(MeadKegBlockEntity be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            Level l = be.getLevel();
            double t = time(l, partial);
            ps.pushPose(); face(ps, be.getBlockState());
            float a = be.handle.step(t - be.drawnAt < 10 ? 90 : 0, dt());
            ps.pushPose(); aboutY(ps, a, 8, 0.5f); draw(ps, buf, be.getBlockState(), KEG_HANDLE, light); ps.popPose();
            float lift = 0, tilt = 0;
            if (be.brewing() && l != null) {
                double p = MeadKegBlockEntity.popPhase(l.getGameTime(), be.getBlockPos()) + partial;
                if (p < 3) lift = Motion.smooth((float) (p / 3)) * 0.9f;
                else if (p < 24) { double k = p - 3; lift = (float) (0.9 * Math.exp(-k / 3.5) * Math.cos(k * 0.9)); lift = Math.max(0, lift); tilt = (float) (6 * Math.exp(-k / 4) * Math.sin(k * 1.3)); }
            }
            ps.pushPose();
            ps.translate(0, lift / 16, 0);
            ps.translate(0.5, 12 / 16f, 0.5); ps.mulPose(Axis.ZP.rotationDegrees(tilt)); ps.translate(-0.5, -12 / 16f, -0.5);
            draw(ps, buf, be.getBlockState(), KEG_BUNG, light);
            ps.popPose();
            ps.popPose();
        }
    }

    // ---------------------------------------------------------------- Hand Honey Spinner
    /**
     * The crank swings a quarter turn on each use (spring), and through the gearing the basket gets a push and spins
     * three times as fast as the crank, coasting down on its own once you stop (a flywheel, slowed more with a comb in).
     * The comb itself is drawn spinning in the basket.
     */
    public static class Spinner implements BlockEntityRenderer<HoneySpinnerBlockEntity> {
        public Spinner(BlockEntityRendererProvider.Context c) {}
        @Override public void render(HoneySpinnerBlockEntity be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            float d = dt();
            float crank = be.crank.step(be.cranks * 90f, d);
            // the flywheel, worked out every frame so it never steps: each new crank pushes it, friction slows it
            if (be.seenCranks < 0) be.seenCranks = be.cranks;
            if (be.cranks != be.seenCranks) { be.basketSpeed = Math.min(60f, be.basketSpeed + 9f * (be.cranks - be.seenCranks)); be.seenCranks = be.cranks; }
            be.basketSpeed *= (float) Math.pow(be.comb.isEmpty() ? 0.95 : 0.92, d);   // a comb drags it down faster
            if (be.basketSpeed < 0.2f) be.basketSpeed = 0;
            be.basketAngle = (be.basketAngle + be.basketSpeed * d) % 360f;
            ps.pushPose(); face(ps, be.getBlockState());
            ps.pushPose(); aboutY(ps, -crank, 8, 8); draw(ps, buf, be.getBlockState(), CRANK, light); ps.popPose();
            ps.pushPose(); aboutY(ps, -be.basketAngle, 8, 8); draw(ps, buf, be.getBlockState(), BASKET, light);
            if (!be.comb.isEmpty()) {
                ps.translate(0.5, 6.5 / 16, 0.5); ps.scale(0.45f, 0.45f, 0.45f);
                Minecraft.getInstance().getItemRenderer().renderStatic(be.comb, ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, ps, buf, be.getLevel(), 0);
            }
            ps.popPose();
            ps.popPose();
        }
    }

    // ---------------------------------------------------------------- Comb Wind Chime
    /** Each piece and its string swing from the ring as the pendulums in WindChimeBlockEntity say, across the wind. */
    public static class Chime implements BlockEntityRenderer<WindChimeBlockEntity> {
        public Chime(BlockEntityRendererProvider.Context c) {}
        @Override public void render(WindChimeBlockEntity be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            Level l = be.getLevel();
            float across = Wind.direction(time(l, partial)) + 90;
            for (int i = 0; i < WindChimeBlockEntity.PIECES; i++) {
                double ang = Math.toRadians(i * 72);
                float x = (float) (8 + 2.25 * Math.cos(ang)), z = (float) (8 + 2.25 * Math.sin(ang)), L = WindChimeBlockEntity.LENGTH[i];
                Motion.Pendulum p = be.swing[i];
                float a = p.angle + p.speed * partial;
                ps.pushPose();
                ps.translate(x / 16, 13.5 / 16, z / 16);
                ps.mulPose(Axis.YP.rotationDegrees(-across + i * 9)); ps.mulPose(Axis.XP.rotation(a));
                ps.pushPose(); ps.scale(1, L, 1); ps.translate(-0.5, -1, -0.5); draw(ps, buf, be.getBlockState(), CHIME_STRING, light); ps.popPose();
                ps.translate(-0.5, -L / 16 - 1, -0.5);
                draw(ps, buf, be.getBlockState(), CHIME_PIECE, light);
                ps.popPose();
            }
        }
    }

    // ---------------------------------------------------------------- Bee Weathervane
    /**
     * Out in the open the vane chases the wind's direction on a soft spring (it swings round with weight, overshoots a
     * little and settles), with small jitters as the gusts change; in a thunderstorm it is driven round and round, faster
     * in each gust. Under a roof it stays where it was left.
     */
    public static class Vane implements BlockEntityRenderer<WeathervaneBlockEntity> {
        public Vane(BlockEntityRendererProvider.Context c) {}
        @Override public void render(WeathervaneBlockEntity be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            Level l = be.getLevel();
            double t = time(l, partial);
            float d = dt();
            if (l != null && l.canSeeSky(be.getBlockPos().above())) {
                if (l.isThundering()) {
                    float s = Wind.strength(t, true, true);
                    be.spin += ((12 + 28 * s) - be.spin) * Math.min(1f, 0.05f * d);
                    be.yaw.value = (be.yaw.value + be.spin * d) % 360; be.yaw.speed = be.spin;
                } else {
                    be.spin *= 0.95f;
                    float s = Wind.strength(t, l.isRaining(), false);
                    float target = Wind.direction(t) + (float) (9 * s * Math.sin(t * 0.21) + 4 * s * Math.sin(t * 0.57));
                    be.yaw.stepAngle(target, d);
                }
            }
            int age = be.getBlockState().getValue(WeathervaneBlock.AGE);
            ps.pushPose(); aboutY(ps, -be.yaw.value, 8, 8);
            draw(ps, buf, be.getBlockState(), VANE_TOP[age], light);
            ps.popPose();
        }
    }

    // ---------------------------------------------------------------- Scarecrow
    /**
     * The straw body leans away from the wind about the top of its post and rustles (a slow lean on a soft spring plus a
     * quick small flutter); the pumpkin head turns on a spring to watch the nearest crow or rabbit within 16 blocks,
     * and with nothing to watch it now and then looks slowly from side to side.
     */
    public static class Scarecrow implements BlockEntityRenderer<ScarecrowBlockEntity> {
        static final ResourceLocation CROW = new ResourceLocation("alexsmobs", "crow");
        public Scarecrow(BlockEntityRendererProvider.Context c) {}
        @Override public boolean shouldRenderOffScreen(ScarecrowBlockEntity be) { return true; }
        @Override public void render(ScarecrowBlockEntity be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            Level l = be.getLevel();
            BlockState st = be.getBlockState();
            double t = time(l, partial);
            float d = dt();
            BlockPos pos = be.getBlockPos();
            boolean out = l != null && l.canSeeSky(pos.above());
            float s = out ? Wind.strength(t, l.isRaining(), l.isThundering()) : 0;
            float facing = yRot(st.getValue(ScarecrowBlock.FACING));
            float windTo = Wind.direction(t) + 180;
            // the slow lean, and the straw's rustle: two uneven quick sways so it never ticks like a metronome
            float lean = be.lean.step(s * 7f, d) + s * (float) (0.9 * Math.sin(t * 0.9 + pos.getX()) + 0.5 * Math.sin(t * 2.3 + pos.getZ()));
            // the head: watch the nearest crow or rabbit, else glance about now and then
            float look = 0;
            Entity seen = null;
            if (l != null) {
                double best = 16 * 16;
                for (Entity e : l.getEntities((Entity) null, new AABB(pos).inflate(16), e -> e instanceof Rabbit || CROW.equals(ForgeRegistries.ENTITY_TYPES.getKey(e.getType())))) {
                    double dd = e.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
                    if (dd < best) { best = dd; seen = e; }
                }
            }
            if (seen != null) {
                double dx = seen.getX() - (pos.getX() + 0.5), dz = seen.getZ() - (pos.getZ() + 0.5);
                float world = (float) Math.toDegrees(Math.atan2(dx, -dz));      // 0 = north, 90 = east
                look = Math.max(-75, Math.min(75, ((world - facing) % 360 + 540) % 360 - 180));
            } else {
                double g = Math.sin(t / 140.0 + pos.getZ());
                look = (float) (Math.signum(g) * Math.max(0, Math.abs(g) - 0.6) / 0.4 * 30);
            }
            float head = be.head.stepAngle(look, d);
            ps.pushPose();
            face(ps, st);
            ps.translate(0.5, 0, 0.5);
            ps.mulPose(Axis.YP.rotationDegrees(-(windTo - facing))); ps.mulPose(Axis.XP.rotationDegrees(-lean)); ps.mulPose(Axis.YP.rotationDegrees(windTo - facing));
            ps.translate(-0.5, 0, -0.5);
            draw(ps, buf, st, SCARECROW_BODY, light);
            aboutY(ps, -head, 8, 8);
            draw(ps, buf, st, SCARECROW_HEAD, light);
            ps.popPose();
        }
    }
}
