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

    private static java.util.List<int[]> edges = java.util.List.of();

    public static void set(StoreroomNet.Outlines o) {
        last = o;
        java.util.Map<Integer, java.util.List<com.aof.buddies.mind.storage.Storerooms.Box>> byRoom = new java.util.HashMap<>();
        for (var r : o.boxes())
            byRoom.computeIfAbsent(r.room(), k -> new java.util.ArrayList<>()).add(new com.aof.buddies.mind.storage.Storerooms.Box(r.x1(), r.y1(), r.z1(), r.x2(), r.y2(), r.z2()));
        java.util.List<int[]> all = new java.util.ArrayList<>();
        for (var boxes : byRoom.values()) all.addAll(com.aof.buddies.mind.storage.Storerooms.outline(boxes));
        edges = all;
    }

    private static java.util.List<int[]> roomEdges() { return edges; }

    /** One straight edge, nudged a hair outward-agnostic (lines sit on block corners, drawn after blocks). */
    private static void line(VertexConsumer vc, PoseStack.Pose pose, int[] e, float r, float g, float b, float a) {
        float dx = e[3] - e[0], dy = e[4] - e[1], dz = e[5] - e[2];
        float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        dx /= len; dy /= len; dz /= len;
        vc.vertex(pose.pose(), e[0], e[1], e[2]).color(r, g, b, a).normal(pose.normal(), dx, dy, dz).endVertex();
        vc.vertex(pose.pose(), e[3], e[4], e[5]).color(r, g, b, a).normal(pose.normal(), dx, dy, dz).endVertex();
    }

    /** Thicker lines for rooms than vanilla's thin outline. */
    private static final class RoomLines extends RenderType {
        private RoomLines() { super("x", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_NORMAL, com.mojang.blaze3d.vertex.VertexFormat.Mode.LINES, 256, false, false, () -> {}, () -> {}); }
        static final RenderType ROOM = create("aof_room_lines", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR_NORMAL,
                com.mojang.blaze3d.vertex.VertexFormat.Mode.LINES, 256, false, false,
                CompositeState.builder().setShaderState(RENDERTYPE_LINES_SHADER).setLineState(new LineStateShard(java.util.OptionalDouble.of(3.5)))
                        .setLayeringState(VIEW_OFFSET_Z_LAYERING).setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setOutputState(ITEM_ENTITY_TARGET).setWriteMaskState(COLOR_DEPTH_WRITE).setCullState(NO_CULL).createCompositeState(false));
    }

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
        // rooms: each room's boxes drawn as one shape (outer edges only), thicker and clearer than the chest outlines
        VertexConsumer room = buf.getBuffer(RoomLines.ROOM);
        var pose = ps.last();
        for (int[] ed : roomEdges()) line(room, pose, ed, 0.35f, 0.75f, 1f, 1f);
        buf.endBatch(RoomLines.ROOM);
        vc = buf.getBuffer(RenderType.lines());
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
        if (last.corner() != Long.MIN_VALUE) {
            BlockPos c = BlockPos.of(last.corner());
            LevelRenderer.renderLineBox(ps, vc, new AABB(c).inflate(0.03), 1f, 0.85f, 0.3f, 1f);
        }
        ps.popPose();
        buf.endBatch(RenderType.lines());
    }
}
