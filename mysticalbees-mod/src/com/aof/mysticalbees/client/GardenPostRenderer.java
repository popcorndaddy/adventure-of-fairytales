package com.aof.mysticalbees.client;

import com.aof.mysticalbees.garden.Charms;
import com.aof.mysticalbees.garden.GardenPostBlock;
import com.aof.mysticalbees.garden.GardenPostBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Draws the charms hanging from the Garden Post's three hooks (the block entity sits on the bottom piece; the hooks are
 * two blocks up), each swinging as {@link CharmSway} describes, a little out of step with the others. The growth charm
 * hangs on the front arm, the Thriving charm on the arm clockwise of it and the harvest charm on the other side
 * (GardenPostBlock.armFor). At rest each sits where the preview (tools/quality/garden_post.py) draws it.
 */
public class GardenPostRenderer implements BlockEntityRenderer<GardenPostBlockEntity> {
    /** The charm is drawn 10/16 of a block across; its cord loop (its top pixel row) is this far above its centre. */
    private static final float SIZE = 0.625f, LOOP = SIZE / 2 - SIZE / 16;
    /** A charm's centre at rest, for an arm pointing north: x, y, z in blocks. Its top edge is at y 2 + 4.5/16, just
     *  over the hook at the arm's end (the arms reach 2 pixels past the block so the three charms never touch). */
    private static final float CX = 0.5f, CY = 2 + 4.5f / 16 - SIZE / 2, CZ = 0.5f / 16;

    private final ItemRenderer items;

    public GardenPostRenderer(BlockEntityRendererProvider.Context ctx) {
        items = ctx.getItemRenderer();
    }

    @Override
    public void render(GardenPostBlockEntity be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        Level level = be.getLevel();
        if (level == null || !be.hasCharm()) return;
        Direction facing = be.getBlockState().getValue(GardenPostBlock.FACING);
        double t = level.getGameTime() + partial;
        int lit = LevelRenderer.getLightColor(level, be.getBlockPos().above(2));
        for (Charms.Slot slot : Charms.Slot.values()) {
            ItemStack charm = be.charm(slot);
            if (charm.isEmpty()) continue;
            Direction arm = GardenPostBlock.armFor(facing, slot);
            int turns = switch (arm) { case EAST -> 1; case SOUTH -> 2; case WEST -> 3; default -> 0; };
            long hung = be.hungAt[slot.ordinal()];
            double since = hung == Long.MIN_VALUE ? -1 : t - hung;
            double phase = CharmSway.phase(be.getBlockPos().asLong() + 31L * slot.ordinal());   // each hook out of step

            ps.pushPose();
            ps.translate(0.5, 0, 0.5);
            ps.mulPose(Axis.YP.rotationDegrees(-90 * turns));   // same turn as the blockstate's y rotation
            ps.translate(CX - 0.5, CY + LOOP, CZ - 0.5);        // the cord loop on the hook is the pivot
            ps.mulPose(Axis.ZP.rotationDegrees((float) CharmSway.swing(t, since, phase)));
            ps.mulPose(Axis.YP.rotationDegrees((float) CharmSway.twist(t, phase)));
            ps.translate(0, -LOOP, 0);
            ps.scale(SIZE, SIZE, SIZE);
            items.renderStatic(charm, ItemDisplayContext.FIXED, lit, OverlayTexture.NO_OVERLAY, ps, buf, level,
                    (int) be.getBlockPos().asLong() + slot.ordinal());
            ps.popPose();
        }
    }
}
