package com.aof.industry.client;

import com.aof.industry.Registry;
import com.aof.industry.runecore.RuneCoreBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.model.data.ModelData;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The Rune Core's build outline (owner, 23 Dec: "holding the core block should show the outline and when placed it stays until
 * those blocks are placed, similar to the mystical agg alter"). While you hold a Rune Core, see-through copies of the floor and
 * pylons show where they'd go, the floor on the ground you're looking at and the Core on top of it. Once a Core is placed, the copies stay on every part still
 * missing, and turn red where something else is in the way. The Core never places them for you. Holding a Rune Table shows its four
 * pedestals the same way (a placed table draws its own, in RuneRenderers.Table).
 */
public final class MultiblockGhost {
    private MultiblockGhost() {}
    private static final Set<RuneCoreBlockEntity> CORES = Collections.newSetFromMap(new WeakHashMap<>());
    // owner, 25 Dec: "at least 75% see-through". Faces between two outline blocks aren't drawn, so looking through a wall of the
    // outline you see two faces, not one per block. 26 Dec: "I can't see through it". With shaders on (Oculus, Complementary) the
    // chunk-layer translucent type drops vertex alpha, so the outline drew solid; the entity translucent type keeps it.
    private static final float ALPHA = 0.2f;
    public static final RenderType SEE_THROUGH = Looks.SEE_THROUGH;

    /** Called each client tick by every Core near you. */
    public static void seen(RuneCoreBlockEntity e) { CORES.add(e); }

    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance(); var p = mc.player; Level level = mc.level;
        if (p == null || level == null) return;
        PoseStack ps = e.getPoseStack(); Vec3 cam = e.getCamera().getPosition();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        boolean any = false;
        CORES.removeIf(c -> c.isRemoved() || c.getLevel() != level);
        for (RuneCoreBlockEntity c : CORES) if (c.missingPart() != null) { draw(level, c.getBlockPos(), RuneCoreBlockEntity.parts(), ps, cam, buf); any = true; }
        if ((p.getMainHandItem().is(Registry.RUNE_CORE.get().asItem()) || p.getOffhandItem().is(Registry.RUNE_CORE.get().asItem()))
                && mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos at = level.getBlockState(hit.getBlockPos()).canBeReplaced() ? hit.getBlockPos() : hit.getBlockPos().relative(hit.getDirection());
            // owner, 24 Dec: the floor sits on the ground you're looking at, not sunk a block into it; on a floor already laid, the
            // Core goes on top of it. The Core's item places it at this same spot, so the outline doesn't move once it's down.
            at = com.aof.industry.runecore.RuneCoreItem.raised(level, at);
            draw(level, at, RuneCoreBlockEntity.parts(), ps, cam, buf); any = true;
        }
        // the Rune Table too: holding one shows the table and its four pedestals on the diagonals (owner, 24 Dec)
        if ((p.getMainHandItem().is(Registry.RUNE_TABLE.get().asItem()) || p.getOffhandItem().is(Registry.RUNE_TABLE.get().asItem()))
                && mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos at = level.getBlockState(hit.getBlockPos()).canBeReplaced() ? hit.getBlockPos() : hit.getBlockPos().relative(hit.getDirection());
            List<Map.Entry<BlockPos, Block>> table = new java.util.ArrayList<>();
            for (BlockPos o : com.aof.industry.rune.RuneTableBlockEntity.PEDESTALS) table.add(Map.entry(o, Registry.RUNE_PEDESTAL.get()));
            draw(level, at, table, ps, cam, buf); any = true;
        }
        if (any) buf.endBatch(SEE_THROUGH);
    }

    private static void draw(Level level, BlockPos core, List<Map.Entry<BlockPos, Block>> parts, PoseStack ps, Vec3 cam, MultiBufferSource buf) {
        Set<BlockPos> shown = new java.util.HashSet<>();
        for (var part : parts) { BlockPos at = core.offset(part.getKey()); if (!level.getBlockState(at).is(part.getValue())) shown.add(at); }
        for (var part : parts) {
            BlockPos at = core.offset(part.getKey());
            if (!shown.contains(at)) continue;                                        // already built
            ghost(level, at, part.getValue().defaultBlockState(), ps, at.getX() - cam.x, at.getY() - cam.y, at.getZ() - cam.z, buf, shown);
        }
    }
    /** One see-through block (the Quarry's missing pillars use it too), drawn from a block entity renderer at {@code origin}. */
    public static void one(Level level, BlockPos at, BlockState want, PoseStack ps, BlockPos origin, MultiBufferSource buf) {
        if (level == null || level.getBlockState(at).is(want.getBlock())) return;
        ghost(level, at, want, ps, at.getX() - origin.getX(), at.getY() - origin.getY(), at.getZ() - origin.getZ(), buf);
    }
    /** One see-through block at (x, y, z) from where {@code ps} stands (the Blueprints' outlines use it); water and lava show as
     *  tinted glass, since a liquid has no block model. */
    public static void ghost(Level level, BlockPos at, BlockState want, PoseStack ps, double x, double y, double z, MultiBufferSource buf) {
        ghost(level, at, want, ps, x, y, z, buf, Set.of());
    }
    /** As above, leaving out the faces that touch another outline block in {@code others} (they'd only stack up and look solid). */
    public static void ghost(Level level, BlockPos at, BlockState want, PoseStack ps, double x, double y, double z, MultiBufferSource buf, Set<BlockPos> others) {
        if (want.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock)
            want = (want.getFluidState().is(net.minecraft.world.level.material.Fluids.LAVA) ? net.minecraft.world.level.block.Blocks.ORANGE_STAINED_GLASS
                    : net.minecraft.world.level.block.Blocks.LIGHT_BLUE_STAINED_GLASS).defaultBlockState();
        var blocks = Minecraft.getInstance().getBlockRenderer();
        boolean blocked = !level.getBlockState(at).canBeReplaced();                 // something else is in the way: red
        ps.pushPose(); ps.translate(x, y, z);
        ps.translate(0.5, 0.5, 0.5); ps.scale(0.98f, 0.98f, 0.98f); ps.translate(-0.5, -0.5, -0.5);   // just inside the block, so it doesn't flicker
        VertexConsumer vc = new Faded(buf.getBuffer(SEE_THROUGH), blocked ? 1f : 0.75f, blocked ? 0.35f : 0.85f, blocked ? 0.35f : 1f);
        var model = blocks.getBlockModel(want); var rand = net.minecraft.util.RandomSource.create(42);
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            if (others.contains(at.relative(d))) continue;
            rand.setSeed(42); for (var q : model.getQuads(want, d, rand, ModelData.EMPTY, null)) vc.putBulkData(ps.last(), q, 1f, 1f, 1f, 0xF000F0, OverlayTexture.NO_OVERLAY);
        }
        rand.setSeed(42); for (var q : model.getQuads(want, null, rand, ModelData.EMPTY, null)) vc.putBulkData(ps.last(), q, 1f, 1f, 1f, 0xF000F0, OverlayTexture.NO_OVERLAY);
        ps.popPose();
    }

    /** Passes vertices on, tinted and see-through. */
    private record Faded(VertexConsumer in, float r, float g, float b) implements VertexConsumer {
        @Override public VertexConsumer vertex(double x, double y, double z) { in.vertex(x, y, z); return this; }
        @Override public VertexConsumer color(int cr, int cg, int cb, int ca) { in.color((int) (cr * r), (int) (cg * g), (int) (cb * b), (int) (ca * ALPHA)); return this; }
        @Override public VertexConsumer uv(float u, float v) { in.uv(u, v); return this; }
        @Override public VertexConsumer overlayCoords(int u, int v) { in.overlayCoords(u, v); return this; }
        @Override public VertexConsumer uv2(int u, int v) { in.uv2(u, v); return this; }
        @Override public VertexConsumer normal(float x, float y, float z) { in.normal(x, y, z); return this; }
        @Override public void endVertex() { in.endVertex(); }
        @Override public void defaultColor(int cr, int cg, int cb, int ca) { in.defaultColor(cr, cg, cb, ca); }
        @Override public void unsetDefaultColor() { in.unsetDefaultColor(); }
    }
}
