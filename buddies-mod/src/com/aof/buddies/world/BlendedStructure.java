package com.aof.buddies.world;

import com.aof.buddies.BuddiesMod;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;

import java.util.*;

/** A structure that follows the land: each building / tree / skeleton stands at the ground height under it, with the
 *  terrain built up or cut down in a slope around it, and flowers and paths laid on the natural ground. */
public class BlendedStructure extends Structure {
    public static final Codec<BlendedStructure> CODEC = RecordCodecBuilder.create(i -> i.group(settingsCodec(i),
            ResourceLocation.CODEC.listOf().fieldOf("templates").forGetter(s -> s.templates),
            Codec.BOOL.optionalFieldOf("underwater", false).forGetter(s -> s.underwater),
            Codec.INT.optionalFieldOf("ground", -1).forGetter(s -> s.ground),
            Codec.INT.optionalFieldOf("max_spread", -1).forGetter(s -> s.maxSpread),
            Codec.INT.optionalFieldOf("min_depth", -1).forGetter(s -> s.minDepth)).apply(i, BlendedStructure::new));
    final List<ResourceLocation> templates; final boolean underwater; final int ground;
    /** the most the ground under the structure may rise and fall (10th to 90th percentile, in blocks); -1 = any */
    final int maxSpread, minDepth;

    public BlendedStructure(StructureSettings s, List<ResourceLocation> templates, boolean underwater, int ground, int maxSpread, int minDepth) { super(s); this.templates = templates; this.underwater = underwater; this.ground = ground; this.maxSpread = maxSpread; this.minDepth = minDepth; }

    @Override public StructureType<?> type() { return BuddiesMod.BLENDED.get(); }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
        try { return find(ctx); }
        catch (Throwable t) { org.slf4j.LoggerFactory.getLogger("aof_buddies").error("Skipped a {} at {}: {}", templates, ctx.chunkPos(), t.toString(), t); return Optional.empty(); }
    }

    private Optional<GenerationStub> find(GenerationContext ctx) {
        ResourceLocation id = templates.get(ctx.random().nextInt(templates.size()));
        BlendTemplate T = BlendTemplate.get(id, ground);
        Rotation rot = Rotation.getRandom(ctx.random());
        ChunkPos cp = ctx.chunkPos();
        int cx = cp.getMiddleBlockX(), cz = cp.getMiddleBlockZ();
        int[] c = BlendedPiece.rot(rot, T.X / 2, T.Z / 2);
        int ox = cx - c[0], oz = cz - c[1];
        Heightmap.Types hm = underwater ? Heightmap.Types.OCEAN_FLOOR_WG : Heightmap.Types.WORLD_SURFACE_WG;
        List<List<Integer>> hs = new ArrayList<>(); for (int k = 0; k < T.nObj; k++) hs.add(new ArrayList<>());
        List<Integer> all = new ArrayList<>();
        Map<Long, Integer> memo = new HashMap<>();
        for (int x = 0; x < T.X; x++) for (int z = 0; z < T.Z; z++) {
            int col = T.col(x, z); if (!T.touch[col]) continue;
            int k = T.colObj[col]; List<Integer> L = hs.get(k);
            if (!L.isEmpty() && ((x | z) & 1) != 0) continue;                 // sample every other column, but every object at least once
            int[] w = BlendedPiece.rot(rot, x, z); int wx = ox + w[0], wz = oz + w[1];
            long key = BlockPos.asLong(wx, 0, wz);
            int h = memo.computeIfAbsent(key, kk -> ctx.chunkGenerator().getBaseHeight(wx, wz, hm, ctx.heightAccessor(), ctx.randomState()));
            L.add(h); all.add(h);
        }
        if (maxSpread >= 0 && all.size() > 4) {                              // too steep a hillside for this one: try elsewhere
            List<Integer> s = new ArrayList<>(all); Collections.sort(s);
            if (s.get((int) (s.size() * .9)) - s.get((int) (s.size() * .1)) > maxSpread) return Optional.empty();
        }
        if (minDepth > 0 && !all.isEmpty()) {                                // sea ruins: the water here must be deep enough to cover them
            List<Integer> s = new ArrayList<>(all); Collections.sort(s);
            if (ctx.chunkGenerator().getSeaLevel() - s.get((int) (s.size() * .8)) < minDepth) return Optional.empty();
        }
        int mid = all.isEmpty() ? ctx.chunkGenerator().getBaseHeight(cx, cz, hm, ctx.heightAccessor(), ctx.randomState()) : median(all);
        int[] base = new int[T.nObj];
        for (int k = 0; k < T.nObj; k++) base[k] = hs.get(k).isEmpty() ? mid : median(hs.get(k));
        BlockPos pos = new BlockPos(cx, mid, cz);
        return Optional.of(new GenerationStub(pos, b -> b.addPiece(new BlendedPiece(id, ground, ox, oz, rot, base, underwater))));
    }

    /** a little below the middle: buildings settle into a slope rather than perch on it */
    static int median(List<Integer> L) { List<Integer> s = new ArrayList<>(L); Collections.sort(s); return s.get(Math.min(s.size() - 1, (int) (s.size() * .4))); }
}
