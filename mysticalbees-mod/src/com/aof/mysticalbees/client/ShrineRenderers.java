package com.aof.mysticalbees.client;

import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.shrine.HoneyBowlBlockEntity;
import com.aof.mysticalbees.shrine.Shrine;
import com.aof.mysticalbees.shrine.ShrineCoreBlockEntity;
import com.aof.mysticalbees.shrine.ShrineCrystalBlock;
import com.aof.mysticalbees.shrine.ShrineCrystalBlockEntity;
import com.aof.mysticalbees.shrine.ShrineRules;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Matrix4f;

/** The shrine's moving parts: the glowing floor circle, the caged bee in the jar, the beams, the lifting crystals, the
 *  ingredients drifting from the bowls to the jar (timing from ShrineRules) and each ritual's set piece (ShrineSceneRenderer). */
public final class ShrineRenderers {
    private ShrineRenderers() {}
    static final int FULL = 0xF000F0;

    public static void register(EntityRenderersEvent.RegisterRenderers e) {
        e.registerBlockEntityRenderer(Shrine.CORE_BE.get(), Core::new);
        e.registerBlockEntityRenderer(Shrine.CRYSTAL_BE.get(), Crystal::new);
        e.registerBlockEntityRenderer(Shrine.BOWL_BE.get(), Bowl::new);
    }

    static double time(long started, float partial) {
        var level = Minecraft.getInstance().level;
        return started < 0 || level == null ? -1 : level.getGameTime() - started + partial;
    }

    // ---------------------------------------------------------------- the core
    public static class Core implements BlockEntityRenderer<ShrineCoreBlockEntity> {
        private final ModelPart bee;
        public Core(BlockEntityRendererProvider.Context c) { bee = c.bakeLayer(ModelLayers.BEE); }

        @Override public void render(ShrineCoreBlockEntity be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            var level = be.getLevel();
            if (level == null) return;
            double t = be.ritual().isEmpty() ? -1 : time(be.started(), partial);
            double glow = t < 0 ? 0 : ShrineRules.glow(t);
            if (be.formed()) {   // the resting gold circle blends into the set's colour and back (ShrineRules.tint)
                double b = t < 0 ? 0 : ShrineRules.tint(t);
                float bright = (float) (0.7 + 0.3 * glow);
                if (b < 1) circle(ps, buf, "rest", (float) (bright * (1 - b)));
                if (b > 0) circle(ps, buf, be.ritual(), (float) (bright * b));
            }
            if (!be.beeType().isEmpty()) jarBee(be, ps, buf, light, level.getGameTime() + partial, t);
            if (t >= ShrineRules.ANTICIPATION_END && t < ShrineRules.PEAK_END) beams(be, ps, buf, t, glow);
            if (t >= 0) ShrineSceneRenderer.draw(be.ritual(), t, ps, buf, light, Vec3.atLowerCornerOf(be.getBlockPos()));
        }

        /** The honeycomb circle over the 7 by 7 floor, gold at rest and the set's colour in a ritual. */
        private void circle(PoseStack ps, MultiBufferSource buf, String key, float alpha) {
            var tex = new ResourceLocation(MysticalBees.MODID, "textures/block/shrine_circle_" + key + ".png");
            VertexConsumer vc = buf.getBuffer(RenderType.entityTranslucentEmissive(tex));
            Matrix4f m = ps.last().pose();
            float y = 0.004f, a0 = -3f, a1 = 4f;
            int al = (int) (alpha * 255);
            vc.vertex(m, a0, y, a0).color(255, 255, 255, al).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL).normal(0, 1, 0).endVertex();
            vc.vertex(m, a0, y, a1).color(255, 255, 255, al).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL).normal(0, 1, 0).endVertex();
            vc.vertex(m, a1, y, a1).color(255, 255, 255, al).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL).normal(0, 1, 0).endVertex();
            vc.vertex(m, a1, y, a0).color(255, 255, 255, al).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(FULL).normal(0, 1, 0).endVertex();
        }

        /** The caged bee hovering in the jar: a slow drift at rest; in a ritual it turns faster and lifts with the glow. */
        private void jarBee(ShrineCoreBlockEntity be, PoseStack ps, MultiBufferSource buf, int light, double now, double t) {
            String id = be.beeType();
            if (!id.startsWith(MysticalBees.MODID + ":") || !id.endsWith("_bee")) return;
            String folder = id.substring(MysticalBees.MODID.length() + 1, id.length() - 4);
            var tex = new ResourceLocation(MysticalBees.MODID, "textures/entity/bee/" + folder + "/bee.png");
            ModelPart body = bee.getChild("bone");
            float flap = (float) Math.sin(now * 2.2) * 0.6f;
            body.getChild("right_wing").zRot = flap; body.getChild("left_wing").zRot = -flap;
            double spin = now * 1.5 + (t < 0 ? 0 : 160 * ShrineRules.ease(t, 0, ShrineRules.PEAK_END));
            double lift = t < 0 ? 0 : 0.12 * ShrineRules.glow(t);
            ps.pushPose();
            ps.translate(0.5, 1.28 + 0.03 * Math.sin(now * 0.1) + lift, 0.5);
            ps.mulPose(Axis.YP.rotationDegrees((float) spin));
            ps.scale(0.32f, -0.32f, -0.32f);
            bee.render(ps, buf.getBuffer(RenderType.entityCutoutNoCull(tex)), t < 0 ? light : FULL, OverlayTexture.NO_OVERLAY);
            ps.popPose();
        }

        /** A beam from each lifted crystal to the jar, thin and faint in the build-up, full at the peak. */
        private void beams(ShrineCoreBlockEntity be, PoseStack ps, MultiBufferSource buf, double t, double glow) {
            var r = ShrineRules.byKey(be.ritual());
            if (r == null) return;
            int col = r.colour();
            VertexConsumer vc = buf.getBuffer(RenderType.lightning());
            Matrix4f m = ps.last().pose();
            Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            BlockPos o = be.getBlockPos();
            Vec3 jar = new Vec3(0.5, 1.35, 0.5);
            float a = (float) (glow * (0.35 + 0.65 * ShrineRules.ease(t, ShrineRules.BUILD_END, ShrineRules.STREAM_END)));
            float w = (float) (0.04 + 0.06 * glow);
            for (int[] k : ShrineRules.CORNERS) {
                Vec3 from = new Vec3(k[0] + 0.5, 3.55 + ShrineRules.crystalLift(t), k[1] + 0.5);
                Vec3 dir = jar.subtract(from), mid = from.add(dir.scale(0.5)).add(o.getX(), o.getY(), o.getZ());
                Vec3 side = dir.cross(mid.subtract(cam)).normalize().scale(w);
                quad(vc, m, from.subtract(side), from.add(side), jar.add(side), jar.subtract(side), col, a);
            }
        }

        private static void quad(VertexConsumer vc, Matrix4f m, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int col, float alpha) {
            int r = col >> 16 & 255, g = col >> 8 & 255, bl = col & 255, al = (int) (alpha * 255);
            for (Vec3 v : new Vec3[]{a, b, c, d}) vc.vertex(m, (float) v.x, (float) v.y, (float) v.z).color(r, g, bl, al).endVertex();
        }

        @Override public boolean shouldRenderOffScreen(ShrineCoreBlockEntity be) { return true; }
        @Override public int getViewDistance() { return 96; }
    }

    // ---------------------------------------------------------------- the crystals
    public static class Crystal implements BlockEntityRenderer<ShrineCrystalBlockEntity> {
        public Crystal(BlockEntityRendererProvider.Context c) {}

        @Override public void render(ShrineCrystalBlockEntity be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            var state = be.getBlockState();
            double t = time(be.started(), partial);
            boolean lit = state.getValue(ShrineCrystalBlock.GLOW) != ShrineCrystalBlock.Glow.REST;
            ps.pushPose();
            if (t >= 0 && t < ShrineRules.LENGTH) ps.translate(0, ShrineRules.crystalLift(t), 0);
            var blocks = Minecraft.getInstance().getBlockRenderer();   // the model itself: renderSingleBlock would send an animated block to the item renderer
            double b = lit && t >= 0 ? ShrineRules.tint(t) : 0;
            if (b <= 0 || b >= 1) {
                blocks.getModelRenderer().renderModel(ps.last(), buf.getBuffer(RenderType.cutout()), state, blocks.getBlockModel(state), 1f, 1f, 1f,
                        lit ? FULL : light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.cutout());
            } else {   // blending from the resting gold to the set's colour (or back): both, see-through by turns
                var rest = state.setValue(ShrineCrystalBlock.GLOW, ShrineCrystalBlock.Glow.REST);
                blocks.getModelRenderer().renderModel(ps.last(), new Alpha(buf.getBuffer(RenderType.translucent()), (float) (1 - b)), rest,
                        blocks.getBlockModel(rest), 1f, 1f, 1f, FULL, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.translucent());
                blocks.getModelRenderer().renderModel(ps.last(), new Alpha(buf.getBuffer(RenderType.translucent()), (float) b), state,
                        blocks.getBlockModel(state), 1f, 1f, 1f, FULL, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.translucent());
            }
            ps.popPose();
        }
    }

    /** Passes vertices on with their alpha scaled. */
    private record Alpha(VertexConsumer in, float a) implements VertexConsumer {
        @Override public VertexConsumer vertex(double x, double y, double z) { in.vertex(x, y, z); return this; }
        @Override public VertexConsumer color(int r, int g, int b, int al) { in.color(r, g, b, (int) (al * a)); return this; }
        @Override public VertexConsumer uv(float u, float v) { in.uv(u, v); return this; }
        @Override public VertexConsumer overlayCoords(int u, int v) { in.overlayCoords(u, v); return this; }
        @Override public VertexConsumer uv2(int u, int v) { in.uv2(u, v); return this; }
        @Override public VertexConsumer normal(float x, float y, float z) { in.normal(x, y, z); return this; }
        @Override public void endVertex() { in.endVertex(); }
        @Override public void defaultColor(int r, int g, int b, int al) { in.defaultColor(r, g, b, al); }
        @Override public void unsetDefaultColor() { in.unsetDefaultColor(); }
    }

    // ---------------------------------------------------------------- the bowls
    public static class Bowl implements BlockEntityRenderer<HoneyBowlBlockEntity> {
        public Bowl(BlockEntityRendererProvider.Context c) {}

        @Override public void render(HoneyBowlBlockEntity be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            var level = be.getLevel();
            if (level == null || be.stack().isEmpty()) return;
            double now = level.getGameTime() + partial, t = time(be.started(), partial);
            double x = 0.5, y = 0.95 + 0.03 * Math.sin(now * 0.08), z = 0.5, scale = 0.4;
            if (t >= 0 && t < ShrineRules.LENGTH) {
                if (t >= ShrineRules.STREAM_END) return;                          // gone into the jar
                BlockPos core = coreFrom(be);
                if (core != null) {
                    double d = ShrineRules.drift(t);
                    Vec3 to = Vec3.atLowerCornerOf(core.subtract(be.getBlockPos())).add(0.5, 1.35, 0.5);
                    x = 0.5 + (to.x - 0.5) * d; z = 0.5 + (to.z - 0.5) * d;
                    y = 0.95 + (to.y - 0.95) * d + ShrineRules.driftHeight(t);
                    scale = 0.4 * (1 - 0.6 * ShrineRules.ease(t, ShrineRules.BUILD_END + 8, ShrineRules.STREAM_END));
                    light = FULL;
                }
            }
            ps.pushPose();
            ps.translate(x, y, z);
            ps.mulPose(Axis.YP.rotationDegrees((float) (now * 2)));
            ps.scale((float) scale, (float) scale, (float) scale);
            Minecraft.getInstance().getItemRenderer().renderStatic(be.stack(), ItemDisplayContext.FIXED, light, OverlayTexture.NO_OVERLAY, ps, buf,
                    level, (int) be.getBlockPos().asLong());
            ps.popPose();
        }

        /** The core this bowl belongs to: three blocks in from it, on the same level. */
        private static BlockPos coreFrom(HoneyBowlBlockEntity be) {
            for (Direction d : Direction.Plane.HORIZONTAL) {
                BlockPos p = be.getBlockPos().relative(d, 3);
                if (be.getLevel().getBlockEntity(p) instanceof ShrineCoreBlockEntity) return p;
            }
            return null;
        }

        @Override public boolean shouldRenderOffScreen(HoneyBowlBlockEntity be) { return true; }
    }
}
