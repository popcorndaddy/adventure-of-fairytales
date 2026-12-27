package com.aof.industry.client;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.blueprint.Blueprint;
import com.aof.industry.blueprint.BlueprintItem;
import com.aof.industry.blueprint.BlueprintQuillItem;
import com.aof.industry.blueprint.BlueprintRules;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;

import java.util.List;

/**
 * The Blueprints' outlines in the world (spec, pieces 2 and 4): holding a Blueprint shows its building, see-through, where a Stake
 * would put it (red where something is in the way), with a line round the whole of it; holding the Quill shows its box.
 */
public final class BlueprintClient {
    private BlueprintClient() {}
    /** The most see-through blocks drawn for one building in a frame, nearest the bottom first. */
    public static final int MOST = 3000;

    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) return;
        Minecraft mc = Minecraft.getInstance(); var p = mc.player; Level level = mc.level;
        if (p == null || level == null) return;
        PoseStack ps = e.getPoseStack(); Vec3 cam = e.getCamera().getPosition();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        ItemStack bp = p.getMainHandItem().is(Registry.BLUEPRINT.get()) ? p.getMainHandItem() : p.getOffhandItem().is(Registry.BLUEPRINT.get()) ? p.getOffhandItem() : ItemStack.EMPTY;
        ItemStack quill = p.getMainHandItem().is(Registry.BLUEPRINT_QUILL.get()) ? p.getMainHandItem() : p.getOffhandItem().is(Registry.BLUEPRINT_QUILL.get()) ? p.getOffhandItem() : ItemStack.EMPTY;
        BlockHitResult hit = mc.hitResult instanceof BlockHitResult h && h.getType() == HitResult.Type.BLOCK ? h : null;

        if (!bp.isEmpty() && hit != null) {
            Blueprint b = BlueprintItem.plan(bp, level);
            if (b != null) {
                int q = BlueprintItem.turn(bp);
                BlockPos stake = BlueprintItem.stakeAt(level, hit.getBlockPos(), hit.getDirection());
                BlockPos corner = BlueprintItem.corner(b, stake, p.getDirection(), q);
                ghosts(level, b.placed(corner, q), ps, cam, buf, false);
                MultiblockGhost.ghost(level, stake, Registry.BUILDERS_STAKE.get().defaultBlockState(), ps, stake.getX() - cam.x, stake.getY() - cam.y, stake.getZ() - cam.z, buf);
                buf.endBatch(MultiblockGhost.SEE_THROUGH);
                int[] s = b.size(q);
                box(ps, cam, buf, new AABB(corner, corner.offset(s[0], s[1], s[2])), 0.45f, 0.65f, 1f);
            }
        }
        if (!quill.isEmpty()) {
            BlockPos a = BlueprintQuillItem.corner(quill, "A"), c = BlueprintQuillItem.corner(quill, "B");
            BlockPos aim = hit != null ? hit.getBlockPos() : BlueprintQuillItem.inTheAir(p);   // looking at nothing: the corner goes in the air
            if (c == null && hit == null) box(ps, cam, buf, new AABB(aim).deflate(0.1), 0.75f, 0.85f, 1f);
            if (a != null && c == null) c = aim;
            if (a != null && c != null) {
                boolean fits = BlueprintRules.box(new int[]{a.getX(), a.getY(), a.getZ()}, new int[]{c.getX(), c.getY(), c.getZ()}, ServerConfig.BLUEPRINT_LARGEST.get()) != null;
                AABB box = new AABB(a).minmax(new AABB(c));
                box(ps, cam, buf, box, fits ? 0.45f : 1f, fits ? 0.65f : 0.3f, fits ? 1f : 0.3f);
            } else if (a != null) box(ps, cam, buf, new AABB(a), 0.45f, 0.65f, 1f);
        }
    }

    /** See-through copies of the blocks in {@code placed} that aren't there yet ({@code missingOnly}) or of all of them. */
    public static void ghosts(Level level, List<Blueprint.Placed> placed, PoseStack ps, Vec3 cam, MultiBufferSource buf, boolean missingOnly) {
        int drawn = 0;
        for (Blueprint.Placed x : placed) {
            if (Blueprint.follows(x.state()) && !(x.state().getBlock() instanceof net.minecraft.world.level.block.DoorBlock)) continue;
            if (Blueprint.built(level, x.pos(), x.state())) continue;
            if (x.pos().distToCenterSqr(cam) > 96 * 96) continue;
            MultiblockGhost.ghost(level, x.pos(), x.state(), ps, x.pos().getX() - cam.x, x.pos().getY() - cam.y, x.pos().getZ() - cam.z, buf);
            if (++drawn >= MOST) break;
        }
    }
    public static void box(PoseStack ps, Vec3 cam, MultiBufferSource.BufferSource buf, AABB box, float r, float g, float b) {
        VertexConsumer vc = buf.getBuffer(RenderType.lines());
        LevelRenderer.renderLineBox(ps, vc, box.move(-cam.x, -cam.y, -cam.z).inflate(0.002), r, g, b, 1f);
        buf.endBatch(RenderType.lines());
    }
}
