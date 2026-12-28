package com.aof.mysticalbees.client;

import com.aof.mysticalbees.shrine.Shrine;
import com.aof.mysticalbees.shrine.ShrineCoreBlockEntity;
import com.aof.mysticalbees.shrine.ShrineCoreItem;
import com.aof.mysticalbees.shrine.ShrineRules;
import com.aof.mysticalbees.shrine.TallShrineBlock;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The shrine's build outline (owner, 23 Dec, for every multiblock: "holding the core block should show the outline and when
 * placed it stays until those blocks are placed, similar to the mystical agg alter"). Holding a Shrine Core shows see-through
 * copies of the whole shrine where it would go; once a Core is placed, the copies stay on every part still missing, red
 * where something else is in the way. The Core never places them. The spots for the set's own blocks show nothing, since
 * they depend on the ritual.
 */
public final class ShrineGhost {
    private ShrineGhost() {}
    private static final Set<ShrineCoreBlockEntity> CORES = Collections.newSetFromMap(new WeakHashMap<>());
    private static final float ALPHA = 0.18f;

    static void seen(ShrineCoreBlockEntity e) { CORES.add(e); }

    /** Every block to show, from the core's lower block (the core itself included, for the held outline). */
    private static Map<BlockPos, BlockState> parts(boolean withCore) {
        Map<BlockPos, BlockState> out = new HashMap<>();
        for (ShrineRules.Placed p : ShrineRules.layout()) {
            var b = ShrineCoreBlockEntity.blockFor(p.part());
            if (b == null) continue;
            BlockPos at = new BlockPos(p.x(), p.y(), p.z());
            out.put(at, b.defaultBlockState());
            if (b == Shrine.PILLAR.get()) out.put(at.above(), b.defaultBlockState().setValue(TallShrineBlock.HALF, DoubleBlockHalf.UPPER));
        }
        if (withCore) {
            out.put(BlockPos.ZERO, Shrine.CORE.get().defaultBlockState());
            out.put(BlockPos.ZERO.above(), Shrine.CORE.get().defaultBlockState().setValue(TallShrineBlock.HALF, DoubleBlockHalf.UPPER));
        }
        return out;
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance(); var p = mc.player; Level level = mc.level;
        if (p == null || level == null) return;
        PoseStack ps = e.getPoseStack(); Vec3 cam = e.getCamera().getPosition();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        boolean any = false;
        CORES.removeIf(c -> c.isRemoved() || c.getLevel() != level);
        for (ShrineCoreBlockEntity c : CORES) if (!c.formed()) { draw(level, c.getBlockPos(), parts(false), ps, cam, buf); any = true; }
        var core = Shrine.CORE_ITEM.get();
        if ((p.getMainHandItem().is(core) || p.getOffhandItem().is(core)) && mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK) {
            BlockPos at = level.getBlockState(hit.getBlockPos()).canBeReplaced() ? hit.getBlockPos() : hit.getBlockPos().relative(hit.getDirection());
            draw(level, ShrineCoreItem.raised(level, at), parts(true), ps, cam, buf);
            any = true;
        }
        if (any) buf.endBatch(RenderType.translucent());
    }

    private static void draw(Level level, BlockPos core, Map<BlockPos, BlockState> parts, PoseStack ps, Vec3 cam, MultiBufferSource buf) {
        Set<BlockPos> shown = new java.util.HashSet<>();
        for (var part : parts.entrySet()) { BlockPos at = core.offset(part.getKey()); if (!level.getBlockState(at).is(part.getValue().getBlock())) shown.add(at); }
        for (var part : parts.entrySet()) {
            BlockPos at = core.offset(part.getKey());
            if (shown.contains(at)) ghost(level, at, part.getValue(), ps, at.getX() - cam.x, at.getY() - cam.y, at.getZ() - cam.z, buf, shown);
        }
    }

    private static void ghost(Level level, BlockPos at, BlockState want, PoseStack ps, double x, double y, double z, MultiBufferSource buf, Set<BlockPos> others) {
        var blocks = Minecraft.getInstance().getBlockRenderer();
        boolean blocked = !level.getBlockState(at).canBeReplaced();
        ps.pushPose(); ps.translate(x, y, z);
        ps.translate(0.5, 0.5, 0.5); ps.scale(0.98f, 0.98f, 0.98f); ps.translate(-0.5, -0.5, -0.5);
        VertexConsumer vc = new Faded(buf.getBuffer(RenderType.translucent()), blocked ? 1f : 0.75f, blocked ? 0.35f : 0.85f, blocked ? 0.35f : 1f);
        var model = blocks.getBlockModel(want); var rand = net.minecraft.util.RandomSource.create(42);
        for (Direction d : Direction.values()) {
            if (others.contains(at.relative(d)) && want.isSolidRender(level, at)) continue;
            rand.setSeed(42); for (var q : model.getQuads(want, d, rand, ModelData.EMPTY, null)) vc.putBulkData(ps.last(), q, 1f, 1f, 1f, 0xF000F0, OverlayTexture.NO_OVERLAY);
        }
        rand.setSeed(42); for (var q : model.getQuads(want, null, rand, ModelData.EMPTY, null)) vc.putBulkData(ps.last(), q, 1f, 1f, 1f, 0xF000F0, OverlayTexture.NO_OVERLAY);
        ps.popPose();
    }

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
