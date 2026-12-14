package com.aof.mysticalbees.client;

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
 * Draws the charm hanging from the Garden Post's hook (the block entity sits on the bottom piece; the hook is two
 * blocks up), swinging as {@link CharmSway} describes. At rest it sits exactly where the approved preview showed it.
 */
public class GardenPostRenderer implements BlockEntityRenderer<GardenPostBlockEntity> {
    /** The charm is drawn 10/16 of a block across; its cord loop (its top pixel row) is this far above its centre. */
    private static final float SIZE = 0.625f, LOOP = SIZE / 2 - SIZE / 16;
    /** The charm's centre at rest, for a post facing north (the arm points north): x, y, z in blocks. Its top edge
     *  is at y 2 + 4.5/16, just over the hook, where the approved preview (tools/quality/garden_post.py) draws it. */
    private static final float CX = 0.5f, CY = 2 + 4.5f / 16 - SIZE / 2, CZ = 2.5f / 16;

    private final ItemRenderer items;

    public GardenPostRenderer(BlockEntityRendererProvider.Context ctx) {
        items = ctx.getItemRenderer();
    }

    @Override
    public void render(GardenPostBlockEntity be, float partial, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        ItemStack charm = be.charm();
        Level level = be.getLevel();
        if (charm.isEmpty() || level == null) return;
        Direction facing = be.getBlockState().getValue(GardenPostBlock.FACING);
        int turns = switch (facing) { case EAST -> 1; case SOUTH -> 2; case WEST -> 3; default -> 0; };
        double t = level.getGameTime() + partial;
        double since = be.hungAt == Long.MIN_VALUE ? -1 : t - be.hungAt;
        double phase = CharmSway.phase(be.getBlockPos().asLong());

        ps.pushPose();
        ps.translate(0.5, 0, 0.5);
        ps.mulPose(Axis.YP.rotationDegrees(-90 * turns));   // same turn as the blockstate's y rotation
        ps.translate(CX - 0.5, CY + LOOP, CZ - 0.5);        // the cord loop on the hook is the pivot
        ps.mulPose(Axis.ZP.rotationDegrees((float) CharmSway.swing(t, since, phase)));
        ps.mulPose(Axis.YP.rotationDegrees((float) CharmSway.twist(t, phase)));
        ps.translate(0, -LOOP, 0);
        ps.scale(SIZE, SIZE, SIZE);
        int lit = LevelRenderer.getLightColor(level, be.getBlockPos().above(2));
        items.renderStatic(charm, ItemDisplayContext.FIXED, lit, OverlayTexture.NO_OVERLAY, ps, buf, level, (int) be.getBlockPos().asLong());
        ps.popPose();
    }
}
