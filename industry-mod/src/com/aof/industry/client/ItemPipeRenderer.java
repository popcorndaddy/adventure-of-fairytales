package com.aof.industry.client;

import com.aof.industry.pipe.ItemPipeBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;

/** The items moving through the glass. Each lot rolls slowly as it goes; one that's waiting for room sits in the mouth. */
public class ItemPipeRenderer implements BlockEntityRenderer<ItemPipeBlockEntity> {
    private static final double NEAR = 32 * 32;
    public ItemPipeRenderer(BlockEntityRendererProvider.Context c) {}

    @Override public boolean shouldRenderOffScreen(ItemPipeBlockEntity be) { return true; }
    @Override public int getViewDistance() { return 64; }

    @Override
    public void render(ItemPipeBlockEntity be, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
        var level = be.getLevel(); var mc = Minecraft.getInstance();
        if (level == null) return;
        for (Direction d : Direction.values()) if (be.filter(d) != null) FilterRenderer.grate(ps, buf, be.getBlockState(), d, be.filter(d), level.getGameTime(), light, overlay);
        if (be.trips().isEmpty()) return;
        BlockPos o = be.getBlockPos(); var cam = mc.gameRenderer.getMainCamera().getPosition(); int n = 0;
        for (ItemPipeBlockEntity.Trip t : be.trips()) {
            n++;
            double along = (level.getGameTime() - t.start + pt) / be.pace();
            if (along < 0) along = 0;
            double end = t.turns.length - 0.25;                    // stops inside the mouth, not in the chest
            if (along > end) along = end;
            int k = (int) along; double f = along - k;
            BlockPos p = t.at; int in = t.from;
            for (int i = 0; i < k; i++) { p = p.relative(Direction.from3DDataValue(t.turns[i])); in = t.turns[i] ^ 1; }
            var d = Direction.from3DDataValue(f < 0.5 ? in : t.turns[k]).getNormal(); double off = Math.abs(f - 0.5);
            double x = p.getX() + 0.5 + d.getX() * off, y = p.getY() + 0.5 + d.getY() * off, z = p.getZ() + 0.5 + d.getZ() * off;
            if (cam.distanceToSqr(x, y, z) > NEAR) continue;
            ps.pushPose();
            ps.translate(x - o.getX(), y - o.getY(), z - o.getZ());
            ps.mulPose(Axis.YP.rotationDegrees((float) ((level.getGameTime() + pt) * 4 + n * 70) % 360));
            ps.scale(0.42f, 0.42f, 0.42f);
            mc.getItemRenderer().renderStatic(t.stack, ItemDisplayContext.FIXED, LevelRenderer.getLightColor(level, p), overlay, ps, buf, level, 0);
            ps.popPose();
        }
    }
}
