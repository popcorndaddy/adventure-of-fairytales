package com.aof.mysticalbees.client;

import com.aof.mysticalbees.still.Still;
import com.aof.mysticalbees.still.TonicRules;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * Echo Sense (the Echo tonic's extra, owner, 27 Dec: "a short ping that outlines nearby caves and tunnels through walls"):
 * every 10 seconds a ping spreads out from you and, for 3 seconds, the walls of every cave and tunnel within 16 blocks show
 * through the rock in a faint echo teal, nearest brightest, fading as the ping passes. Only the drinker sees it.
 */
public final class EchoSense {
    private EchoSense() {}

    /** A wall of a cave: the air block's corner and which side of it is rock. */
    private record Face(int x, int y, int z, Direction side) {}

    private static List<Face> faces = List.of();
    private static long pingAt = -1, nextPing = -1;
    private static BlockPos from = BlockPos.ZERO;
    static final int MAX_FACES = 6000;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        var mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || !mc.player.hasEffect(Still.ECHO_SENSE.get())) { nextPing = -1; return; }
        long now = mc.level.getGameTime();
        if (nextPing < 0 || now >= nextPing) {
            from = mc.player.blockPosition();
            faces = scan(mc.level, from);
            pingAt = now;
            nextPing = now + TonicRules.ECHO_EVERY;
            mc.level.playLocalSound(from, net.minecraft.sounds.SoundEvents.SCULK_CLICKING, net.minecraft.sounds.SoundSource.PLAYERS, 0.5f, 1.4f, false);
        }
    }

    /** The walls of the caves round {@code at}: air out of the sky's reach beside solid rock, nearest first. */
    static List<Face> scan(Level level, BlockPos at) {
        int r = TonicRules.ECHO_RADIUS;
        List<Face> out = new ArrayList<>();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(), q = new BlockPos.MutableBlockPos();
        for (int dx = -r; dx <= r; dx++) for (int dy = -r; dy <= r; dy++) for (int dz = -r; dz <= r; dz++) {
            if (dx * dx + dy * dy + dz * dz > r * r) continue;
            p.set(at.getX() + dx, at.getY() + dy, at.getZ() + dz);
            if (!level.getBlockState(p).isAir() || level.canSeeSky(p)) continue;
            for (Direction d : Direction.values()) {
                q.setWithOffset(p, d);
                if (level.getBlockState(q).isSolidRender(level, q)) out.add(new Face(p.getX(), p.getY(), p.getZ(), d));
            }
        }
        out.sort(java.util.Comparator.comparingDouble(f -> at.distSqr(new BlockPos(f.x(), f.y(), f.z()))));
        return out.size() > MAX_FACES ? out.subList(0, MAX_FACES) : out;
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || faces.isEmpty() || pingAt < 0) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) return;
        double age = mc.level.getGameTime() - pingAt + e.getPartialTick();
        if (age < 0 || age > TonicRules.ECHO_SHOWN) return;
        double wave = TonicRules.ECHO_RADIUS * Math.min(1, age / 12.0);   // the ping spreads out over 0.6 seconds
        double fade = 1 - Math.max(0, (age - 20) / (TonicRules.ECHO_SHOWN - 20));
        Vec3 cam = e.getCamera().getPosition();
        PoseStack ps = e.getPoseStack();
        Matrix4f m = ps.last().pose();
        RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); RenderSystem.disableDepthTest(); RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        for (Face f : faces) {
            double d = Math.sqrt(from.distSqr(new BlockPos(f.x(), f.y(), f.z())));
            if (d > wave) continue;
            int a = (int) (70 * fade * (1 - d / (TonicRules.ECHO_RADIUS + 2)) + 10 * fade);
            if (a <= 2) continue;
            quad(b, m, f, cam, a);
        }
        Tesselator.getInstance().end();
        RenderSystem.depthMask(true); RenderSystem.enableDepthTest(); RenderSystem.enableCull(); RenderSystem.disableBlend();
    }

    /** One wall, a hair inside the air so it sits on the rock's face. */
    private static void quad(BufferBuilder b, Matrix4f m, Face f, Vec3 cam, int a) {
        float x = (float) (f.x() - cam.x), y = (float) (f.y() - cam.y), z = (float) (f.z() - cam.z), e = 0.01f;
        Direction d = f.side();
        float[][] c = switch (d) {
            case DOWN -> new float[][]{{0, e, 0}, {1, e, 0}, {1, e, 1}, {0, e, 1}};
            case UP -> new float[][]{{0, 1 - e, 0}, {0, 1 - e, 1}, {1, 1 - e, 1}, {1, 1 - e, 0}};
            case NORTH -> new float[][]{{0, 0, e}, {0, 1, e}, {1, 1, e}, {1, 0, e}};
            case SOUTH -> new float[][]{{0, 0, 1 - e}, {1, 0, 1 - e}, {1, 1, 1 - e}, {0, 1, 1 - e}};
            case WEST -> new float[][]{{e, 0, 0}, {e, 0, 1}, {e, 1, 1}, {e, 1, 0}};
            case EAST -> new float[][]{{1 - e, 0, 0}, {1 - e, 1, 0}, {1 - e, 1, 1}, {1 - e, 0, 1}};
        };
        for (float[] k : c) b.vertex(m, x + k[0], y + k[1], z + k[2]).color(42, 190, 200, a).endVertex();
    }
}
