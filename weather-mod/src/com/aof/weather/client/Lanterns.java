package com.aof.weather.client;

import com.aof.weather.ClientConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Hanging lanterns that swing in the wind (owner, 26 Dec: within about 24 blocks, a switch in the config, off on Low).
 * A baked block can't move, so while swaying is on the world mesh leaves hanging lanterns out and we draw each one
 * ourselves: swinging like a pendulum from its hook when it's near you and out in the open, still when it's far or sheltered.
 */
public final class Lanterns {
    private static final Map<BlockState, BakedModel> ORIGINAL = new HashMap<>();
    private static final Long2ObjectOpenHashMap<LongOpenHashSet> BY_CHUNK = new Long2ObjectOpenHashMap<>();
    /** Per lantern: tilt toward +x, tilt toward +z, and their speeds. */
    private static final Long2ObjectOpenHashMap<float[]> SWING = new Long2ObjectOpenHashMap<>();
    private static final RandomSource R = RandomSource.create();
    /** Read on chunk-building threads. */
    private static volatile boolean active;
    private Lanterns() {}

    public static boolean swayable(BlockState s) { return s.getBlock() instanceof LanternBlock && s.hasProperty(LanternBlock.HANGING) && s.getValue(LanternBlock.HANGING); }

    /** Wraps every hanging lantern's block model so the world mesh can leave it out while we draw it. */
    public static void wrap(Map<ResourceLocation, BakedModel> models) {
        ORIGINAL.clear();
        for (var b : ForgeRegistries.BLOCKS.getValues()) {
            if (!(b instanceof LanternBlock)) continue;
            for (BlockState s : b.getStateDefinition().getPossibleStates()) {
                if (!swayable(s)) continue;
                ModelResourceLocation key = BlockModelShaper.stateToModelLocation(s);
                BakedModel m = models.get(key);
                if (m == null || m instanceof Hidden) continue;
                ORIGINAL.put(s, m);
                models.put(key, new Hidden(m));
            }
        }
        active = ClientConfig.SPEC.isLoaded() && ClientConfig.lanterns() && !Safe.off("lanterns");
    }
    static final class Hidden extends BakedModelWrapper<BakedModel> {
        Hidden(BakedModel m) { super(m); }
        @Override public @NotNull List<net.minecraft.client.renderer.block.model.BakedQuad> getQuads(@Nullable BlockState s, @Nullable Direction d, @NotNull RandomSource r) {
            return active ? List.of() : super.getQuads(s, d, r);
        }
        @Override public @NotNull List<net.minecraft.client.renderer.block.model.BakedQuad> getQuads(@Nullable BlockState s, @Nullable Direction d, @NotNull RandomSource r, @NotNull ModelData data, @Nullable RenderType type) {
            return active ? List.of() : super.getQuads(s, d, r, data, type);
        }
    }

    // ---- knowing where they are ----
    public static void clear() { BY_CHUNK.clear(); SWING.clear(); }
    public static void forget(ChunkPos c) { LongOpenHashSet set = BY_CHUNK.remove(c.toLong()); if (set != null) set.forEach(SWING::remove); }
    public static void scan(ChunkAccess chunk) {
        if (ORIGINAL.isEmpty()) return;
        LongOpenHashSet found = null;
        LevelChunkSection[] sections = chunk.getSections();
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection sec = sections[i];
            if (sec == null || sec.hasOnlyAir() || !sec.getStates().maybeHas(Lanterns::swayable)) continue;
            int y0 = chunk.getSectionYFromSectionIndex(i) << 4;
            for (int y = 0; y < 16; y++) for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++)
                if (swayable(sec.getBlockState(x, y, z))) {
                    if (found == null) found = new LongOpenHashSet();
                    found.add(BlockPos.asLong(chunk.getPos().getMinBlockX() + x, y0 + y, chunk.getPos().getMinBlockZ() + z));
                }
        }
        if (found != null) BY_CHUNK.put(chunk.getPos().toLong(), found); else BY_CHUNK.remove(chunk.getPos().toLong());
    }
    /** From the block-update hook: a lantern placed, broken or changed anywhere in the loaded world. */
    public static void changed(BlockPos pos, BlockState now) {
        long c = ChunkPos.asLong(pos.getX() >> 4, pos.getZ() >> 4), p = pos.asLong();
        if (swayable(now)) BY_CHUNK.computeIfAbsent(c, k -> new LongOpenHashSet()).add(p);
        else { LongOpenHashSet set = BY_CHUNK.get(c); if (set != null && set.remove(p)) SWING.remove(p); }
    }

    // ---- swinging ----
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        boolean want = ClientConfig.lanterns() && !ORIGINAL.isEmpty();
        if (want != active) { active = want; mc.levelRenderer.allChanged(); }          // the mesh is rebuilt with or without them
        if (!active || mc.level == null || mc.isPaused()) return;
        Vec3 c = mc.gameRenderer.getMainCamera().getPosition();
        double reach = ClientConfig.LANTERN_DISTANCE.get();
        for (LongOpenHashSet set : BY_CHUNK.values()) for (long p : set) {
            BlockPos at = BlockPos.of(p);
            double d2 = at.distToCenterSqr(c);
            float[] s = SWING.get(p);
            if (d2 > reach * reach) { if (s != null) SWING.remove(p); continue; }
            if (s == null) SWING.put(p, s = new float[4]);
            float sky = mc.level.getBrightness(LightLayer.SKY, at) / 15f;
            float wind = ClientWeather.windAtLocal(at.getX(), at.getZ()) * sky * sky;
            float tilt = wind * .38f;                                                  // a gale holds it out about 22 degrees
            float tx = ClientWeather.dx() * tilt, tz = ClientWeather.dz() * tilt;
            if (wind > .05f && R.nextFloat() < .08f) { s[2] += (R.nextFloat() - .5f) * wind * .06f; s[3] += (R.nextFloat() - .5f) * wind * .06f; }   // gusts knock it about
            s[2] += (tx - s[0]) * .045f - s[2] * .06f;                                 // a weighted pendulum: slow to start, overshoots, settles
            s[3] += (tz - s[1]) * .045f - s[3] * .06f;
            s[0] += s[2]; s[1] += s[3];
        }
    }

    public static void render(RenderLevelStageEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (!active || mc.level == null || BY_CHUNK.isEmpty()) return;
        Vec3 c = e.getCamera().getPosition();
        PoseStack ps = e.getPoseStack();
        var buf = mc.renderBuffers().bufferSource();
        var vc = buf.getBuffer(Sheets.cutoutBlockSheet());
        var renderer = mc.getBlockRenderer().getModelRenderer();
        float partial = e.getPartialTick();
        for (LongOpenHashSet set : BY_CHUNK.values()) for (long p : set) {
            BlockPos at = BlockPos.of(p);
            if (!e.getFrustum().isVisible(new AABB(at))) continue;
            BlockState s = mc.level.getBlockState(at);
            BakedModel m = ORIGINAL.get(s);
            if (m == null) continue;
            float[] sw = SWING.get(p);
            ps.pushPose();
            ps.translate(at.getX() - c.x, at.getY() - c.y, at.getZ() - c.z);
            if (sw != null) {
                float ax = sw[0] + sw[2] * partial, az = sw[1] + sw[3] * partial;
                ps.translate(.5, 1, .5);                                               // swings from its hook at the top of the block
                ps.mulPose(Axis.ZP.rotation(ax)); ps.mulPose(Axis.XP.rotation(-az));
                ps.translate(-.5, -1, -.5);
            }
            renderer.renderModel(ps.last(), vc, s, m, 1, 1, 1, LevelRenderer.getLightColor(mc.level, at), OverlayTexture.NO_OVERLAY, ModelData.EMPTY, RenderType.cutout());
            ps.popPose();
        }
        buf.endBatch(Sheets.cutoutBlockSheet());
    }
}
