package com.aof.mysticalbees.client;

import com.aof.mysticalbees.spells.HoneyTrap;
import com.aof.mysticalbees.spells.Stinger;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/** Renderers for batch 8's spell entities. */
public final class SpellRenderers {
    private SpellRenderers() {}

    /**
     * The Honey Trap's pool: a round sheet of honey on the ground. It runs out fast as it lands and slows to a stop, as
     * thick honey does (ease out over 7 ticks, no bounce), its surface glistens with a slow shimmer while it holds, and over its last second it
     * dries: it shrinks back by a quarter and fades. Drawn as a fan of 24 slices so its edge is round, not a square.
     */
    public static class HoneyTrapRenderer extends EntityRenderer<HoneyTrap> {
        static final ResourceLocation HONEY = new ResourceLocation("minecraft", "textures/block/honey_block_top.png");
        static final int SLICES = 24;
        public HoneyTrapRenderer(EntityRendererProvider.Context c) { super(c); }
        @Override public ResourceLocation getTextureLocation(HoneyTrap e) { return HONEY; }

        /** Size and opacity at a moment of its life, both 0..1 (exposed for the animation check). */
        public static float[] look(float age, int life) {
            float k = Math.min(1f, age / HoneyTrap.SPREAD);
            float spread = 1 - (float) Math.pow(1 - k, 3);   // ease out: thick honey runs fast, then slows to a stop, no bounce
            float left = life - age, dry = Math.max(0f, Math.min(1f, left / HoneyTrap.DRY));
            return new float[]{spread * (0.75f + 0.25f * dry), 0.35f + 0.55f * dry};
        }

        @Override public void render(HoneyTrap e, float yaw, float partial, PoseStack ps, MultiBufferSource buf, int light) {
            float age = e.tickCount + partial;
            float[] l = look(age, e.life());
            float r = e.radius() * l[0];
            if (r <= 0.01f) return;
            float shimmer = 0.9f + 0.1f * (float) Math.sin(age * 0.25);
            VertexConsumer v = buf.getBuffer(RenderType.entityTranslucent(HONEY));
            Matrix4f m = ps.last().pose();
            for (int i = 0; i < SLICES; i++) {
                double a0 = Math.PI * 2 * i / SLICES, a1 = Math.PI * 2 * (i + 1) / SLICES;
                float x0 = (float) Math.cos(a0) * r, z0 = (float) Math.sin(a0) * r, x1 = (float) Math.cos(a1) * r, z1 = (float) Math.sin(a1) * r;
                vert(v, m, 0, 0, 0.5f, 0.5f, light, shimmer, l[1]);
                vert(v, m, x1, z1, 0.5f + x1 / (2 * r), 0.5f + z1 / (2 * r), light, shimmer, l[1] * 0.85f);
                vert(v, m, x0, z0, 0.5f + x0 / (2 * r), 0.5f + z0 / (2 * r), light, shimmer, l[1] * 0.85f);
                vert(v, m, 0, 0, 0.5f, 0.5f, light, shimmer, l[1]);
            }
            super.render(e, yaw, partial, ps, buf, light);
        }
        static void vert(VertexConsumer v, Matrix4f m, float x, float z, float u, float w, int light, float k, float a) {
            v.vertex(m, x, 0.01f, z).color(k, k, k, a).uv(u, w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(0, 1, 0).endVertex();
        }
    }

    /** The Stinger Volley's stingers: drawn like arrows, with their own small dark-tipped dart. */
    public static class StingerRenderer extends ArrowRenderer<Stinger> {
        static final ResourceLocation TEX = new ResourceLocation("mysticalbees", "textures/entity/projectiles/stinger.png");
        public StingerRenderer(EntityRendererProvider.Context c) { super(c); }
        @Override public ResourceLocation getTextureLocation(Stinger s) { return TEX; }
    }
}
