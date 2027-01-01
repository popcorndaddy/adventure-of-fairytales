package com.aof.industry.client;

import com.aof.industry.gear.GrappleHook;
import com.aof.industry.gear.GrappleMotion;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** The Grapple's claw and its rope: the rope waves behind the flying claw, snaps straight when it bites, and shivers (GrappleMotion). */
public final class GrappleRenderer extends EntityRenderer<GrappleHook> {
    public static final ResourceLocation CLAW = new ResourceLocation("aof_industry", "block/grapple_claw"), VOID_CLAW = new ResourceLocation("aof_industry", "block/void_grapple_claw");
    public GrappleRenderer(EntityRendererProvider.Context c) { super(c); }
    @Override public ResourceLocation getTextureLocation(GrappleHook e) { return TextureAtlas.LOCATION_BLOCKS; }
    /** Where the gun's muzzle is: from your own eyes, low and to the side; on others, at the hand. */
    private static Vec3 muzzle(Player p, InteractionHand hand, float pt) {
        boolean right = (p.getMainArm() == HumanoidArm.RIGHT) == (hand == InteractionHand.MAIN_HAND); double s = right ? 1 : -1;
        Minecraft mc = Minecraft.getInstance();
        if (p == mc.player && mc.options.getCameraType().isFirstPerson()) {
            Vec3 f = p.getViewVector(pt), side = f.cross(new Vec3(0, 1, 0)); side = side.lengthSqr() < 1e-4 ? Vec3.directionFromRotation(0, p.getYRot() + 90) : side.normalize(); Vec3 up = side.cross(f);
            return p.getEyePosition(pt).add(f.scale(0.9)).add(side.scale(0.38 * s)).add(up.scale(-0.28));
        }
        double yaw = Math.toRadians(Mth.lerp(pt, p.yBodyRotO, p.yBodyRot));
        return p.getPosition(pt).add(-Math.sin(yaw) * 0.75 - Math.cos(yaw) * 0.36 * s, p.getBbHeight() * 0.72, Math.cos(yaw) * 0.75 - Math.sin(yaw) * 0.36 * s);
    }
    @Override public void render(GrappleHook e, float yaw, float pt, PoseStack ps, MultiBufferSource buf, int light) {
        Player p = e.owner(); if (p == null) return;
        Vec3 at = e.getPosition(pt), to = muzzle(p, e.hand(), pt).subtract(at); double len = to.length(); if (len < 0.05) return;
        Vec3 dir = to.scale(-1 / len); double t = e.age + pt, bit = e.bit() < 0 ? -1 : t - e.bit();
        // the claw points the way it flew; a small jolt as it bites
        ps.pushPose(); double jolt = bit < 0 ? 0 : 0.12 * Math.exp(-bit / 1.6);
        ps.translate(dir.x * jolt, dir.y * jolt, dir.z * jolt);
        ps.mulPose(Axis.YP.rotation((float) Math.atan2(dir.x, dir.z))); ps.mulPose(Axis.XP.rotation((float) -Math.asin(dir.y))); ps.mulPose(Axis.ZP.rotationDegrees(bit < 0 ? (float) (t * 22) : 0));
        ps.scale(.9f, .9f, .9f); ps.translate(-.5, -.5, -.9);
        var mr = Minecraft.getInstance().getBlockRenderer(); mr.getModelRenderer().renderModel(ps.last(), buf.getBuffer(RenderType.cutout()), null, Minecraft.getInstance().getModelManager().getModel(e.voidstone ? VOID_CLAW : CLAW), 1, 1, 1, light, OverlayTexture.NO_OVERLAY);
        ps.popPose();
        // the rope: short straight lengths of a twisted line, tan with a red strand (or the Chain Line's dark iron and ember)
        int n = Math.max(6, Math.min(64, (int) (len * 2.5))); double wave = GrappleMotion.wave(t, bit, len);
        Vec3 side = dir.cross(new Vec3(0, 1, 0)); side = side.lengthSqr() < 1e-4 ? new Vec3(1, 0, 0) : side.normalize(); Vec3 up = side.cross(dir).normalize();
        VertexConsumer vc = buf.getBuffer(RenderType.leash()); Matrix4f m = ps.last().pose(); float w = e.chain ? .032f : .026f;
        BlockPos a = BlockPos.containing(at), b = BlockPos.containing(at.add(to)); var l = e.level();
        int ba = l.getBrightness(LightLayer.BLOCK, a), bb = l.getBrightness(LightLayer.BLOCK, b), sa = l.getBrightness(LightLayer.SKY, a), sb = l.getBrightness(LightLayer.SKY, b);
        for (int plane = 0; plane < 2; plane++) {
            Vec3 o = (plane == 0 ? side : up).scale(w);
            for (int i = 0; i <= n; i++) {
                double k = i / (double) n, x = Math.sin(Math.PI * k), y = wave * x * Math.sin(k * len * 1.1 - t * 0.9), z = wave * 0.7 * x * Math.cos(k * len * 0.8 - t * 0.7);
                Vec3 q = to.scale(k).add(side.scale(y)).add(up.scale(z));
                int lit = LightTexture.pack((int) Mth.lerp(k, ba, bb), (int) Mth.lerp(k, sa, sb)); boolean dark = i % 3 == 0;
                float[] c = e.chain ? dark ? new float[]{.94f, .50f, .22f} : new float[]{.20f, .13f, .14f} : dark ? new float[]{.70f, .20f, .16f} : i % 3 == 1 ? new float[]{.80f, .66f, .44f} : new float[]{.66f, .52f, .33f};
                vc.vertex(m, (float) (q.x - o.x), (float) (q.y - o.y), (float) (q.z - o.z)).color(c[0], c[1], c[2], 1).uv2(lit).endVertex();
                vc.vertex(m, (float) (q.x + o.x), (float) (q.y + o.y), (float) (q.z + o.z)).color(c[0], c[1], c[2], 1).uv2(lit).endVertex();
            }
            if (plane == 0) { Vec3 q = to, z = up.scale(w); vc.vertex(m, (float) q.x, (float) q.y, (float) q.z).color(0, 0, 0, 1).uv2(light).endVertex(); vc.vertex(m, 0, 0, 0).color(0, 0, 0, 1).uv2(light).endVertex(); }
        }
    }
}
