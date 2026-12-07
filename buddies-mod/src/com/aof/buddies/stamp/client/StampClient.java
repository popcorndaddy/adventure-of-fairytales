package com.aof.buddies.stamp.client;

import com.aof.buddies.stamp.InkItem;
import com.aof.buddies.stamp.Mark;
import com.aof.buddies.stamp.StampItem;
import com.aof.buddies.stamp.Stamps;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

/**
 * Client side of the Stamp: the marks this player can see, drawn as a 5x5 decal on the stamped face (on the block's
 * real shape, so a chest's mark sits on the chest), tinted with the ink colour and full-bright for glow ink.
 */
public final class StampClient {
    private StampClient() {}
    private static final ResourceLocation MARK = new ResourceLocation("aof_buddies", "textures/misc/stamp_mark.png");
    private static final Map<Long, Mark> MARKS = new HashMap<>();

    public static void chunk(int cx, int cz, Map<Long, Mark> marks) {
        MARKS.keySet().removeIf(l -> { BlockPos b = BlockPos.of(l); return b.getX() >> 4 == cx && b.getZ() >> 4 == cz; });
        MARKS.putAll(marks);
    }
    public static void one(long pos, Mark m) { if (m == null) MARKS.remove(pos); else MARKS.put(pos, m); }

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterColorHandlersEvent.Item e) -> {
            e.register((s, layer) -> layer == 1 ? rgb(StampItem.colour(s), 0x9A8C7A) : -1, Stamps.STAMP.get());
            e.register((s, layer) -> layer == 1 ? rgb(InkItem.colour(s), 0x3A3A44) : -1, Stamps.INK.get());
        });
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> MARKS.clear());
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.level.LevelEvent.Unload e) -> { if (e.getLevel().isClientSide()) MARKS.clear(); });
        MinecraftForge.EVENT_BUS.addListener(StampClient::render);
    }

    private static int rgb(DyeColor c, int none) {
        if (c == null) return none;
        float[] f = c.getTextureDiffuseColors();
        return (int) (f[0] * 255) << 16 | (int) (f[1] * 255) << 8 | (int) (f[2] * 255);
    }

    private static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || MARKS.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        Vec3 cam = e.getCamera().getPosition();
        PoseStack ps = e.getPoseStack();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        VertexConsumer vc = buf.getBuffer(RenderType.entityCutoutNoCull(MARK));
        for (var en : MARKS.entrySet()) {
            BlockPos p = BlockPos.of(en.getKey());
            if (p.distToCenterSqr(cam) > 64 * 64) continue;
            var state = mc.level.getBlockState(p);
            var shape = state.getShape(mc.level, p);
            AABB box = shape.isEmpty() ? new AABB(0, 0, 0, 1, 1, 1) : shape.bounds();
            Mark m = en.getValue();
            int light = m.glow() ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(mc.level, p.relative(m.face()));
            ps.pushPose();
            ps.translate(p.getX() - cam.x, p.getY() - cam.y, p.getZ() - cam.z);
            decal(vc, ps.last().pose(), m, box, light);
            ps.popPose();
        }
        buf.endBatch(RenderType.entityCutoutNoCull(MARK));
    }

    /** The 5x5 mark as one textured quad centred on grid cell (a, b), on the face plane pushed out a hair. */
    private static void decal(VertexConsumer vc, Matrix4f mat, Mark m, AABB box, int light) {
        float[] c = m.colour().getTextureDiffuseColors();
        float a0 = (m.a() - 2) / 16f, a1 = (m.a() + 3) / 16f, b0 = (m.b() - 2) / 16f, b1 = (m.b() + 3) / 16f, e = 0.002f;
        Direction f = m.face();
        float[][] q = new float[4][];
        switch (f) {
            case NORTH -> { float z = (float) box.minZ - e; q = new float[][]{{a0, 1 - b0, z}, {a1, 1 - b0, z}, {a1, 1 - b1, z}, {a0, 1 - b1, z}}; }
            case SOUTH -> { float z = (float) box.maxZ + e; q = new float[][]{{a0, 1 - b0, z}, {a0, 1 - b1, z}, {a1, 1 - b1, z}, {a1, 1 - b0, z}}; }
            case WEST -> { float x = (float) box.minX - e; q = new float[][]{{x, 1 - b0, a0}, {x, 1 - b1, a0}, {x, 1 - b1, a1}, {x, 1 - b0, a1}}; }
            case EAST -> { float x = (float) box.maxX + e; q = new float[][]{{x, 1 - b0, a0}, {x, 1 - b0, a1}, {x, 1 - b1, a1}, {x, 1 - b1, a0}}; }
            case UP -> { float y = (float) box.maxY + e; q = new float[][]{{a0, y, b0}, {a0, y, b1}, {a1, y, b1}, {a1, y, b0}}; }
            case DOWN -> { float y = (float) box.minY - e; q = new float[][]{{a0, y, b0}, {a1, y, b0}, {a1, y, b1}, {a0, y, b1}}; }
        }
        float[][] uv = {{0, 0}, {0, 1}, {1, 1}, {1, 0}};
        for (int i = 0; i < 4; i++)
            vc.vertex(mat, q[i][0], q[i][1], q[i][2]).color(c[0], c[1], c[2], 1f).uv(uv[i][0], uv[i][1])
              .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(f.getStepX(), f.getStepY(), f.getStepZ()).endVertex();
    }
}
