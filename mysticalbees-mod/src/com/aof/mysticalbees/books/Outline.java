// Copied from books-lib/src/com/aof/books by tools/book_style/sync_lib.py: edit it there, not here.
package com.aof.mysticalbees.books;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.client.ForgeHooksClient;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;

/**
 * Where a creature's drawn shape really sits. It is drawn once on a small hidden canvas in the same pose as the page,
 * and its outermost visible pixels give the box: left, top, right, bottom, in blocks from its feet. Looking at pixels
 * works for every mod, however it draws its models.
 */
final class Outline {
    private Outline() {}

    private static final int SIZE = 256;

    /** The box, or an empty array if nothing showed. */
    static float[] of(LivingEntity e, Quaternionf pose) {
        float reach = Math.max(0.5f, Math.max(e.getBbHeight(), e.getBbWidth())) * 8f;      // how many blocks the canvas spans
        float[] box = look(e, pose, reach, 0, 0);
        if (box.length == 4 && touches(box, reach)) box = look(e, pose, reach * 3, 0, 0);
        if (box.length != 4) return box;
        // a second look, close up, for a tight fit
        float span = Math.max(box[2] - box[0], box[3] - box[1]) * 1.3f;
        float[] close = look(e, pose, span, (box[0] + box[2]) / 2, (box[1] + box[3]) / 2);
        return close.length == 4 ? close : box;
    }

    private static boolean touches(float[] b, float reach) {
        float edge = reach / 2 * 0.98f;
        return b[0] < -edge || b[1] < -edge || b[2] > edge || b[3] > edge;
    }

    private static float[] look(LivingEntity e, Quaternionf pose, float reach, float cx, float cy) {
        Minecraft mc = Minecraft.getInstance();
        boolean scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        if (scissor) GL11.glDisable(GL11.GL_SCISSOR_TEST);
        RenderTarget canvas = new TextureTarget(SIZE, SIZE, true, Minecraft.ON_OSX);
        PoseStack view = RenderSystem.getModelViewStack();
        RenderSystem.backupProjectionMatrix();
        view.pushPose();
        try {
            canvas.setClearColor(0f, 0f, 0f, 0f);
            canvas.clear(Minecraft.ON_OSX);
            canvas.bindWrite(true);
            float far = ForgeHooksClient.getGuiFarPlane();
            RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0f, SIZE, SIZE, 0f, 1000f, far), VertexSorting.ORTHOGRAPHIC_Z);
            view.setIdentity();
            view.translate(0f, 0f, 1000f - far);
            RenderSystem.applyModelViewMatrix();
            float scale = SIZE / reach;
            int whole = Math.max(1, (int) Math.ceil(scale));
            GuiGraphics g = new GuiGraphics(mc, mc.renderBuffers().bufferSource());
            g.pose().translate(SIZE / 2f - cx * scale, SIZE / 2f - cy * scale, 0f);
            g.pose().scale(scale / whole, scale / whole, scale / whole);
            InventoryScreen.renderEntityInInventory(g, 0, 0, whole, pose, new Quaternionf(), e);
            g.flush();
            try (NativeImage im = new NativeImage(SIZE, SIZE, false)) {
                RenderSystem.bindTexture(canvas.getColorTextureId());
                im.downloadTexture(0, false);
                im.flipY();
                int x0 = SIZE, y0 = SIZE, x1 = -1, y1 = -1;
                for (int y = 0; y < SIZE; y++) for (int x = 0; x < SIZE; x++) {
                    if ((im.getPixelRGBA(x, y) >>> 24) < 40) continue;
                    x0 = Math.min(x0, x); x1 = Math.max(x1, x);
                    y0 = Math.min(y0, y); y1 = Math.max(y1, y);
                }
                if (x1 < x0 + 1 || y1 < y0 + 1) return new float[0];
                float half = SIZE / 2f;
                return new float[]{cx + (x0 - half) / scale, cy + (y0 - half) / scale, cx + (x1 + 1 - half) / scale, cy + (y1 + 1 - half) / scale};
            }
        } catch (RuntimeException | LinkageError ex) {
            return new float[0];
        } finally {
            view.popPose();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.restoreProjectionMatrix();
            canvas.destroyBuffers();
            mc.getMainRenderTarget().bindWrite(true);
            if (scissor) GL11.glEnable(GL11.GL_SCISSOR_TEST);
        }
    }
}
