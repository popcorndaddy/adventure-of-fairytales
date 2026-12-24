package com.aof.industry.client;

import com.aof.industry.anim.TransitMotion;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * An item floating through the air on {@link TransitMotion} (to and from the Rune Core, the Assembler and the Quarry), drawn the
 * same way everywhere (owner, 24 Dec: they need the purple trail and glow, and to twirl, and to stand out in daylight):
 * a puff of light over the block it leaves, a violet trail of light behind it with sparks along it, the item itself full bright
 * and turning, and a wide violet glow round it. All the light adds to what's behind it ({@link Glow}).
 */
public final class Flights {
    private Flights() {}
    static final int TRAIL = 10;
    static final double GAP = 1.2;   // ticks between the points of the trail

    /** One flight, {@code ft} ticks after it set off; positions are in blocks, drawn from block {@code o}'s corner. */
    public static void draw(PoseStack ps, MultiBufferSource buf, Level level, BlockPos o, ItemStack stack, double ft, Vec3 from, Vec3 to) {
        double[] a = {from.x, from.y, from.z}, b = {to.x, to.y, to.z};
        var q = TransitMotion.at(ft, a, b);
        if (ft < 0 || q.gone()) return;
        double x = q.x() - o.getX(), y = q.y() - o.getY(), z = q.z() - o.getZ();
        float g = (float) Math.min(1, q.glow());
        // the puff over the block it rises out of
        if (ft < 18) {
            float k = (float) (1 - ft / 18);
            RuneRenderers.halo(ps, buf, a[0] - o.getX(), a[1] - o.getY() + .15, a[2] - o.getZ(), .5f + .6f * (1 - k), (int) (230 * k), Glow.VIOLET);
        }
        // the trail: where it was a moment ago, fading and thinning
        Vec3 last = new Vec3(x, y + .12, z);
        for (int k = 1; k <= TRAIL; k++) {
            double tk = ft - k * GAP; if (tk < 0) break;
            var p = TransitMotion.at(tk, a, b);
            Vec3 at = new Vec3(p.x() - o.getX(), p.y() - o.getY() + .12, p.z() - o.getZ());
            float fade = 1 - (k - 1) / (float) TRAIL;
            CoreRenderers.beam(ps, buf, o, last, at, .06f * fade + .01f, Glow.VIOLET, (int) (200 * fade * g));
            if (k % 3 == 0) RuneRenderers.halo(ps, buf, at.x + .07 * Math.sin(ft * .45 + k), at.y + .05 * Math.cos(ft * .6 + k), at.z + .07 * Math.cos(ft * .4 + k),
                    .1f + .08f * fade, (int) (220 * fade * g), Glow.PALE);
            last = at;
        }
        // the item
        ps.pushPose(); ps.translate(x, y, z);
        ps.mulPose(Axis.YP.rotationDegrees((float) q.yaw())); ps.mulPose(Axis.XP.rotationDegrees((float) q.pitch())); ps.mulPose(Axis.ZP.rotationDegrees((float) q.roll()));
        float sc = (float) q.scale(); ps.scale(sc, sc, sc);
        Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.GROUND, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ps, buf, level, 0);
        ps.popPose();
        // its glow: wide and violet, breathing a little
        float breathe = (float) (1 + .08 * Math.sin(ft * .3));
        RuneRenderers.halo(ps, buf, x, y + .1, z, (float) (.85 * q.scale()) * breathe, (int) (190 * g), Glow.VIOLET);
    }
}
