// Copied from books-lib/src/com/aof/books by tools/book_style/sync_lib.py: edit it there, not here.
package com.aof.mysticalbees.books;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Quaternionf;

import java.util.Map;
import java.util.WeakHashMap;

/** A creature standing in a frame on a page. Used by every book. */
public final class Figure {
    private Figure() {}

    /**
     * Draws a creature to fill its frame. Its real outline is measured first (Outline), because many mods' creatures are
     * far larger, smaller or further off centre than their hitbox says. Small ones stop at 40 px to the block.
     */
    public static void draw(GuiGraphics g, LivingEntity e, int x, int y, int w, int h, float zoom, float yaw) {
        float yb = e.yBodyRot, ybo = e.yBodyRotO, yr = e.getYRot(), yro = e.yRotO, xr = e.getXRot(), xro = e.xRotO, yh = e.yHeadRot, yho = e.yHeadRotO;
        e.yBodyRot = e.yBodyRotO = 180f; e.setYRot(180f); e.yRotO = 180f; e.setXRot(0f); e.xRotO = 0f; e.yHeadRot = e.yHeadRotO = 180f;
        View view = VIEWS.computeIfAbsent(e, k -> look(k, yaw));
        Quaternionf pose = pose(view.wide() ? turn : yaw, view.wide());
        float[] box = view.box();
        float scale, cx, cy;
        if (box.length == 4) {
            scale = Math.min(40f * Math.max(1f, zoom), Math.min((w - 6) / (box[2] - box[0]), (h - 6) / (box[3] - box[1])));
            cx = x + w / 2f - scale * (box[0] + box[2]) / 2f;
            cy = y + h / 2f - scale * (box[1] + box[3]) / 2f;
        } else {                                             // couldn't be measured: go by the hitbox
            float size = Math.max(1f, Math.max(e.getBbHeight(), e.getBbWidth() * 1.1f));
            scale = Math.min(w, h) * 0.8f / size;
            cx = x + w / 2f;
            cy = y + (h + e.getBbHeight() * scale) / 2f;
        }
        int whole = Math.max(1, (int) Math.ceil(scale));     // vanilla's helper takes a whole number; the rest goes on the pose
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().scale(scale / whole, scale / whole, scale / whole);
        try {
            InventoryScreen.renderEntityInInventory(g, 0, 0, whole, pose, new Quaternionf(), e);
        } catch (RuntimeException ex) {
            // a creature that can't be drawn outside the world leaves the card empty rather than closing the book
        } finally {
            g.pose().popPose();
            e.yBodyRot = yb; e.yBodyRotO = ybo; e.setYRot(yr); e.yRotO = yro; e.setXRot(xr); e.xRotO = xro; e.yHeadRot = yh; e.yHeadRotO = yho;
        }
    }

    private record View(float[] box, boolean wide) {}

    private static final Map<LivingEntity, View> VIEWS = new WeakHashMap<>();
    /** How a creature with its wings spread flat is shown: seen from above, turned this far. */
    private static float tilt = 42f, turn = 35f;

    /** Seen from the side, spread wings are a thin line. A creature that comes out very wide is looked at from above instead. */
    private static View look(LivingEntity e, float yaw) {
        float[] box = Outline.of(e, pose(yaw, false));
        if (box.length == 4 && box[2] - box[0] > 2f * (box[3] - box[1])) {
            float[] above = Outline.of(e, pose(turn, true));
            if (above.length == 4) return new View(above, true);
        }
        return new View(box, false);
    }

    private static Quaternionf pose(float yaw, boolean above) {
        Quaternionf q = new Quaternionf().rotateZ((float) Math.PI);
        return above ? q.rotateX((float) Math.toRadians(-tilt)).rotateY((float) Math.toRadians(yaw))
                : q.rotateY((float) Math.toRadians(yaw)).rotateX((float) Math.toRadians(-8));
    }
}
