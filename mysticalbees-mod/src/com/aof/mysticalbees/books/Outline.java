// Copied from books-lib/src/com/aof/books by tools/book_style/sync_lib.py: edit it there, not here.
package com.aof.mysticalbees.books;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

import java.util.Arrays;

/**
 * Where a creature's drawn shape really sits. It is drawn once into a recorder instead of the screen, one block to one
 * unit and in the same pose as the page, and the outermost points give its box: left, top, right, bottom.
 */
final class Outline implements VertexConsumer, MultiBufferSource {
    private float[] xs = new float[4096], ys = new float[4096];
    private int n;
    private boolean count;

    private Outline() {}

    /** The box, or an empty array if the creature drew nothing that can be measured. */
    static float[] of(LivingEntity e, Quaternionf pose) {
        Outline o = new Outline();
        PoseStack ps = new PoseStack();
        ps.mulPoseMatrix(new Matrix4f().scaling(1f, 1f, -1f));
        ps.mulPose(pose);
        EntityRenderDispatcher d = Minecraft.getInstance().getEntityRenderDispatcher();
        d.setRenderShadow(false);
        try {
            d.render(e, 0, 0, 0, 0f, 1f, ps, o, 0xF000F0);
        } catch (RuntimeException | LinkageError ex) {
            return new float[0];
        } finally {
            d.setRenderShadow(true);
        }
        if (o.n < 8) return new float[0];
        float[] x = Arrays.copyOf(o.xs, o.n), y = Arrays.copyOf(o.ys, o.n);
        Arrays.sort(x);
        Arrays.sort(y);
        int cut = o.n / 400;                                  // a stray point or two (a leash, a beam) doesn't shrink the rest
        float[] box = {x[cut], y[cut], x[o.n - 1 - cut], y[o.n - 1 - cut]};
        return box[2] - box[0] < 0.01f || box[3] - box[1] < 0.01f ? new float[0] : box;
    }

    @Override
    public VertexConsumer getBuffer(net.minecraft.client.renderer.RenderType type) {
        count = type.format() == DefaultVertexFormat.NEW_ENTITY;   // the body, not name tags, hitbox lines or beams
        return this;
    }

    @Override
    public VertexConsumer vertex(double x, double y, double z) {
        if (!count) return this;
        if (n == xs.length) { xs = Arrays.copyOf(xs, n * 2); ys = Arrays.copyOf(ys, n * 2); }
        xs[n] = (float) x;
        ys[n++] = (float) y;
        return this;
    }

    @Override public VertexConsumer color(int r, int g, int b, int a) { return this; }
    @Override public VertexConsumer uv(float u, float v) { return this; }
    @Override public VertexConsumer overlayCoords(int u, int v) { return this; }
    @Override public VertexConsumer uv2(int u, int v) { return this; }
    @Override public VertexConsumer normal(float x, float y, float z) { return this; }
    @Override public void endVertex() {}
    @Override public void defaultColor(int r, int g, int b, int a) {}
    @Override public void unsetDefaultColor() {}
}
