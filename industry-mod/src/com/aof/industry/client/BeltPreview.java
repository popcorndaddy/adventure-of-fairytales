package com.aof.industry.client;

import com.aof.industry.Registry;
import com.aof.industry.belt.Belts;
import com.aof.industry.belt.DriveBeltItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;

/**
 * The belt you're pulling out: from the first thing you clicked to wherever you look, the way belts are placed in Find The
 * Needle (owner, 20 Dec). Plain while you're still pulling, green on something it can run to, red when it can't. It stops
 * where your belts run out, or at the longest a belt can stretch, and says so above the hotbar.
 */
public final class BeltPreview {
    private BeltPreview() {}
    private static final int PLAIN = 0xFFFFFF, GREEN = 0x9CF29C, RED = 0xFF8078;
    private static Vec3 end;                                       // eased, so the belt follows smoothly
    private static long last;

    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) return;
        Minecraft mc = Minecraft.getInstance(); var p = mc.player; var level = mc.level;
        if (p == null || level == null) return;
        ItemStack s = p.getMainHandItem().is(Registry.DRIVE_BELT.get()) ? p.getMainHandItem() : p.getOffhandItem();
        Belts.End a = s.is(Registry.DRIVE_BELT.get()) ? DriveBeltItem.first(s, level) : null;
        if (a == null || !Belts.canTie(level, a.pos())) { end = null; return; }
        float pt = e.getPartialTick(); Component say = null; int rgb = PLAIN, has = DriveBeltItem.has(p); Belts.Path path;
        HitResult hit = mc.hitResult;
        if (hit instanceof BlockHitResult b && hit.getType() == HitResult.Type.BLOCK && !b.getBlockPos().equals(a.pos()) && Belts.canTie(level, b.getBlockPos())) {
            Belts.End to = new Belts.End(b.getBlockPos(), b.getDirection());
            path = Belts.path(level, a, to);
            String why = Belts.problem(level, a, to); int need = Belts.cost(path.length());
            if (why != null) { rgb = RED; say = DriveBeltItem.message(why); }
            else if (has < need) { rgb = RED; say = DriveBeltItem.noMore(has, need); }
            else { rgb = GREEN; say = Component.translatable("message.aof_industry.belt.connect", need).withStyle(x -> x.withColor(GREEN)); }
            end = path.to();
        } else {
            Vec3 want = hit != null && hit.getType() != HitResult.Type.MISS ? hit.getLocation().add(0, 0.2, 0) : p.getEyePosition(pt).add(p.getViewVector(pt).scale(2.5));
            Vec3 from = Belts.path(level, a, want, null).from(); double len = want.distanceTo(from), most = Math.min(Belts.reach(), has == Integer.MAX_VALUE ? 1e9 : has + 0.5);
            if (len > most) {
                want = from.add(want.subtract(from).scale(most / len)); rgb = RED;
                say = has + 0.5 < Belts.reach() ? Component.translatable("message.aof_industry.belt.ran_out", has).withStyle(net.minecraft.ChatFormatting.RED) : DriveBeltItem.message("too_far");
            } else say = Component.translatable("message.aof_industry.belt.pulling", Belts.cost(len));
            long now = net.minecraft.Util.getMillis(); double k = 1 - Math.exp(-(now - last) / 45.0); last = now;
            end = end == null ? from : end.add(want.subtract(end).scale(k));
            if (end.distanceToSqr(from) < 0.02) end = from.add(0, 0.15, 0);
            path = Belts.path(level, a, end, null);
        }
        mc.gui.setOverlayMessage(say, false);
        PoseStack ps = e.getPoseStack(); Vec3 cam = e.getCamera().getPosition(); var o = a.pos(); MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        ps.pushPose(); ps.translate(o.getX() - cam.x, o.getY() - cam.y, o.getZ() - cam.z);
        BeltRenderer.draw(level, o, path, new Vec3(0, 0, 1), 0, 0, level.getGameTime() + pt, level.getBlockState(o), ps, buf, OverlayTexture.NO_OVERLAY, rgb);
        ps.popPose(); buf.endBatch();
    }
}
