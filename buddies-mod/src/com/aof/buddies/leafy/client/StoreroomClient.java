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
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;

/**
 * While the player holds the Traveler's Staff: a thin white outline around every marked chest (a double chest as one),
 * a faint outline of each storeroom's boxes, and the corner waiting for its second click. Nothing is drawn otherwise.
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
        for (var r : last.boxes())     // rooms: faint, just outside the blocks so they don't flicker against walls
            LevelRenderer.renderLineBox(ps, vc, new AABB(r.x1(), r.y1(), r.z1(), r.x2() + 1, r.y2() + 1, r.z2() + 1).inflate(0.01), 0.55f, 0.8f, 1f, 0.45f);
        for (long m : last.marks()) {  // marked chests: thin white, hugging the chest's real shape
            BlockPos p = BlockPos.of(m);
            var st = mc.level.getBlockState(p);
            var shape = st.getShape(mc.level, p);
            AABB box = (shape.isEmpty() ? new AABB(0, 0, 0, 1, 1, 1) : shape.bounds()).move(p);
            if (st.getBlock() instanceof ChestBlock && st.hasProperty(ChestBlock.TYPE) && st.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
                BlockPos o = p.relative(ChestBlock.getConnectedDirection(st));
                var os = mc.level.getBlockState(o).getShape(mc.level, o);
                if (!os.isEmpty()) box = box.minmax(os.bounds().move(o));
            }
            LevelRenderer.renderLineBox(ps, vc, box.inflate(0.02), 1f, 1f, 1f, 0.9f);
        }
        if (last.corner() != Long.MIN_VALUE) {
            BlockPos c = BlockPos.of(last.corner());
            LevelRenderer.renderLineBox(ps, vc, new AABB(c).inflate(0.03), 1f, 0.85f, 0.3f, 1f);
        }
        ps.popPose();
        buf.endBatch(RenderType.lines());
    }
}
