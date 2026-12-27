package com.aof.industry.client;

import com.aof.industry.blueprint.Blueprint;
import com.aof.industry.blueprint.BlueprintItem;
import com.aof.industry.blueprint.BlueprintTableBlockEntity;
import com.aof.industry.blueprint.BuildersStakeBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.data.ModelData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** The Builder's Stake's outline of what's still missing, and the small turning model over the Blueprint Table. */
public final class BlueprintRenderers {
    private BlueprintRenderers() {}

    /** Every block still missing, see-through (red where something else is in the way), and a line round the building. */
    public static final class Stake implements BlockEntityRenderer<BuildersStakeBlockEntity> {
        public Stake(BlockEntityRendererProvider.Context c) {}
        @Override public void render(BuildersStakeBlockEntity e, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            if (e.getLevel() == null || e.done()) return;
            List<Blueprint.Placed> all = e.placed(); if (all.isEmpty()) return;
            BlockPos o = e.getBlockPos(); Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            // draw from the camera's frame: undo the block entity's offset
            ps.pushPose(); ps.translate(-o.getX(), -o.getY(), -o.getZ()); ps.translate(cam.x, cam.y, cam.z);
            BlueprintClient.ghosts(e.getLevel(), all, ps, cam, buf, true);
            Blueprint b = e.plan();
            if (b != null) {
                int[] s = b.size(e.turn()); BlockPos c = e.corner();
                var lines = buf.getBuffer(RenderType.lines());
                net.minecraft.client.renderer.LevelRenderer.renderLineBox(ps, lines, new AABB(c, c.offset(s[0], s[1], s[2])).move(-cam.x, -cam.y, -cam.z).inflate(0.002), 0.45f, 0.65f, 1f, 0.6f);
            }
            ps.popPose();
        }
        @Override public boolean shouldRenderOffScreen(BuildersStakeBlockEntity e) { return true; }
        @Override public int getViewDistance() { return 128; }
    }

    /** The Blueprint's building, small, turning slowly over the table (spec, piece 3). Only blocks with a face showing are drawn. */
    public static final class Table implements BlockEntityRenderer<BlueprintTableBlockEntity> {
        private static final Map<Blueprint, List<int[]>> SHOWN = new WeakHashMap<>();
        public Table(BlockEntityRendererProvider.Context c) {}
        @Override public void render(BlueprintTableBlockEntity e, float pt, PoseStack ps, MultiBufferSource buf, int light, int overlay) {
            if (e.getLevel() == null) return;
            sheet(e, ps, buf, light);
            Blueprint b = BlueprintItem.plan(e.held(), e.getLevel()); if (b == null) return;
            List<int[]> shown = SHOWN.computeIfAbsent(b, Table::outside);
            float most = Math.max(b.sx, Math.max(b.sy, b.sz)), scale = 0.85f / most;
            var blocks = Minecraft.getInstance().getBlockRenderer();
            ps.pushPose();
            // owner, 26 Dec: raised so it never dips into the board (it bobbed down into it)
            ps.translate(0.5, 1.42 + 0.04 * Math.sin((e.getLevel().getGameTime() + pt) / 20.0), 0.5);
            ps.mulPose(Axis.YP.rotationDegrees((e.getLevel().getGameTime() + pt) * 0.75f));
            ps.scale(scale, scale, scale);
            ps.translate(-b.sx / 2.0, 0, -b.sz / 2.0);
            int lit = net.minecraft.client.renderer.LevelRenderer.getLightColor(e.getLevel(), e.getBlockPos().above());
            for (int[] c : shown) {
                BlockState s = b.at(c[0], c[1], c[2]);
                if (s.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock) s = net.minecraft.world.level.block.Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState();
                ps.pushPose(); ps.translate(c[0], c[1], c[2]);
                blocks.renderSingleBlock(s, ps, buf, lit, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
                ps.popPose();
            }
            ps.popPose();
        }
        /** Owner, 26 Dec: the board is bare wood; the blueprint sheet lies on it only while a Blueprint is in the table. It reads
         *  from the side you stand at when you place the table. */
        private static void sheet(BlueprintTableBlockEntity e, PoseStack ps, MultiBufferSource buf, int light) {
            var held = e.held();
            if (!held.is(com.aof.industry.Registry.BLUEPRINT.get()) && !held.is(com.aof.industry.Registry.BLANK_BLUEPRINT.get())) return;
            var t = Minecraft.getInstance().getTextureAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS)
                    .apply(new net.minecraft.resources.ResourceLocation("aof_industry", "block/drafting_board"));
            net.minecraft.core.Direction f = e.getBlockState().getValue(com.aof.industry.blueprint.BlueprintTableBlock.FACING);
            int turn = switch (f) { case EAST -> 90; case SOUTH -> 180; case WEST -> 270; default -> 0; };   // as the block model turns
            ps.pushPose();
            ps.translate(0.5, 0, 0.5); ps.mulPose(Axis.YP.rotationDegrees(-turn)); ps.translate(-0.5, 0, -0.5);
            var vc = buf.getBuffer(RenderType.entityCutout(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS));
            var m = ps.last().pose(); var n = ps.last().normal(); float y = 17.5f / 16 + 0.002f;
            float[][] c = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
            for (float[] p : c)
                vc.vertex(m, p[0], y, p[1]).color(255, 255, 255, 255).uv(t.getU(p[0] * 16), t.getV(p[1] * 16))
                        .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, 0, 1, 0).endVertex();
            ps.popPose();
        }
        /** Cells with at least one empty neighbour (the rest can't be seen). */
        private static List<int[]> outside(Blueprint b) {
            List<int[]> out = new ArrayList<>();
            int[][] n = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
            for (int y = 0; y < b.sy; y++) for (int z = 0; z < b.sz; z++) for (int x = 0; x < b.sx; x++) {
                BlockState s = b.at(x, y, z); if (s == null) continue;
                for (int[] d : n) {
                    int nx = x + d[0], ny = y + d[1], nz = z + d[2];
                    BlockState t = nx < 0 || ny < 0 || nz < 0 || nx >= b.sx || ny >= b.sy || nz >= b.sz ? null : b.at(nx, ny, nz);
                    if (t == null || !t.canOcclude()) { out.add(new int[]{x, y, z}); break; }
                }
            }
            return out;
        }
    }
}
