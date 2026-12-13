package com.aof.buddies.leafy.client;

import com.aof.buddies.leafy.StoreroomNet;
import com.aof.buddies.leafy.TravelerStaffItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;

/**
 * While the player holds the Traveler's Staff: a thin white outline around every marked chest (a double chest as one).
 * Nothing is drawn otherwise.
 */
public final class StoreroomClient {
    private StoreroomClient() {}
    private static StoreroomNet.Outlines last;

    public static void set(StoreroomNet.Outlines o) { last = o; }

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> last = null);
        MinecraftForge.EVENT_BUS.addListener(StoreroomClient::render);
    }

    private static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || last == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        if (!(mc.player.getMainHandItem().getItem() instanceof TravelerStaffItem) && !(mc.player.getOffhandItem().getItem() instanceof TravelerStaffItem)) return;
        Vec3 cam = e.getCamera().getPosition();
        PoseStack ps = e.getPoseStack();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buf.getBuffer(RenderType.lines());
        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        for (long m : last.marks()) {  // marked chests: thin white, hugging the chest's real shape
            BlockPos p = BlockPos.of(m);
            var st = mc.level.getBlockState(p);
            var shape = st.getShape(mc.level, p);
            AABB box = (shape.isEmpty() ? new AABB(0, 0, 0, 1, 1, 1) : shape.bounds()).move(p);
            BlockPos o = com.aof.buddies.mind.storage.mc.StorageAdapters.partner(st, p);
            if (o != null) {
                var os = mc.level.getBlockState(o).getShape(mc.level, o);
                if (!os.isEmpty()) box = box.minmax(os.bounds().move(o));
            }
            LevelRenderer.renderLineBox(ps, vc, box.inflate(0.02), 1f, 1f, 1f, 0.9f);
        }
        ps.popPose();
        buf.endBatch(RenderType.lines());
    }
}
