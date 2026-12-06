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
            Codec.INT.optionalFieldOf("min_depth", -1).forGetter(s -> s.minDepth),
            Codec.BOOL.optionalFieldOf("rigid", false).forGetter(s -> s.rigid)).apply(i, BlendedStructure::new));
    final List<ResourceLocation> templates; final boolean underwater; final int ground;
    /** the most the ground under the structure may rise and fall (10th to 90th percentile, in blocks); -1 = any */
    final int maxSpread, minDepth;
    /** compact builds (camps, gardens, remains): every part stands on one shared ground level, so tents, pens and fires never split apart */
    final boolean rigid;

    public BlendedStructure(StructureSettings s, List<ResourceLocation> templates, boolean underwater, int ground, int maxSpread, int minDepth, boolean rigid) { super(s); this.rigid = rigid; this.templates = templates; this.underwater = underwater; this.ground = ground; this.maxSpread = maxSpread; this.minDepth = minDepth; }

    @Override public StructureType<?> type() { return BuddiesMod.BLENDED.get(); }

    @Override
    public Optional<GenerationStub> findGenerationPoint(GenerationContext ctx) {
        try { return find(ctx); }
        catch (Throwable t) { org.slf4j.LoggerFactory.getLogger("aof_buddies").error("Skipped a {} at {}: {}", templates, ctx.chunkPos(), t.toString(), t); return Optional.empty(); }
    }

    /** spots already turned down (biome, crowding, slope, depth): /locate and worldgen ask about the same chunks again
     *  and again, and the answer never changes for a world */
    private final java.util.concurrent.ConcurrentHashMap<Long, Boolean> rejected = new java.util.concurrent.ConcurrentHashMap<>();

    private Optional<GenerationStub> find(GenerationContext ctx) {
        ChunkPos cp = ctx.chunkPos();
        long key = cp.toLong() * 0x9E3779B97F4A7C15L ^ ctx.seed();
        if (rejected.containsKey(key)) return Optional.empty();
        Optional<GenerationStub> out = place(ctx);
        if (out.isEmpty()) { if (rejected.size() > 20000) rejected.clear(); rejected.put(key, Boolean.TRUE); }
        return out;
    }

    /** Cheapest checks first. Sampling terrain height is the expensive part (each sample runs the noise for a whole
     *  column), so a spot is only sampled in detail once it is in the right biome, clear of other structures, and passes
     *  a rough 5x5 look at its slope and depth. */
    private Optional<GenerationStub> place(GenerationContext ctx) {
        ResourceLocation id = templates.get(ctx.random().nextInt(templates.size()));
        BlendTemplate T = BlendTemplate.get(id, ground);
        Rotation rot = Rotation.getRandom(ctx.random());
        ChunkPos cp = ctx.chunkPos();
        int cx = cp.getMiddleBlockX(), cz = cp.getMiddleBlockZ();
        int[] c = BlendedPiece.rot(rot, T.X / 2, T.Z / 2);
        int ox = cx - c[0], oz = cz - c[1];
        Heightmap.Types hm = underwater ? Heightmap.Types.OCEAN_FLOOR_WG : Heightmap.Types.WORLD_SURFACE_WG;
        Map<Long, Integer> memo = new HashMap<>();
        java.util.function.IntBinaryOperator height = (wx, wz) -> memo.computeIfAbsent(BlockPos.asLong(wx, 0, wz),
                kk -> ctx.chunkGenerator().getBaseHeight(wx, wz, hm, ctx.heightAccessor(), ctx.randomState()));

        // 1. biome, at the centre: one height sample
        int h0 = height.applyAsInt(cx, cz);
        var biome = ctx.chunkGenerator().getBiomeSource().getNoiseBiome(net.minecraft.core.QuartPos.fromBlock(cx), net.minecraft.core.QuartPos.fromBlock(h0),
                net.minecraft.core.QuartPos.fromBlock(cz), ctx.randomState().sampler());
        if (!ctx.validBiome().test(biome)) return Optional.empty();
        // 2. room around it: no height samples at all
        if (crowded(ctx, T)) return Optional.empty();
        // 3. a rough look: 25 samples over the footprint
        if (maxSpread >= 0 || minDepth > 0) {
            List<Integer> rough = new ArrayList<>();
            for (int i = 0; i < 5; i++) for (int j = 0; j < 5; j++) {
                int x = (T.X - 1) * i / 4, z = (T.Z - 1) * j / 4;
                if (!T.touch[T.col(x, z)] && !(i == 2 && j == 2)) continue;
                int[] w = BlendedPiece.rot(rot, x, z); rough.add(height.applyAsInt(ox + w[0], oz + w[1]));
            }
            if (!ok(rough, ctx)) return Optional.empty();
        }
        // 4. the real survey: about 500 samples however big the build is (every object at least once)
        int touched = 0; for (boolean tb : T.touch) if (tb) touched++;
        int step = Math.max(3, (int) Math.ceil(Math.sqrt(touched / 500.0)));
        List<List<Integer>> hs = new ArrayList<>(); for (int k = 0; k < T.nObj; k++) hs.add(new ArrayList<>());
        List<Integer> all = new ArrayList<>();
        for (int x = 0; x < T.X; x++) for (int z = 0; z < T.Z; z++) {
            int col = T.col(x, z); if (!T.touch[col]) continue;
            int k = T.colObj[col]; List<Integer> L = hs.get(k);
            if (!L.isEmpty() && (x % step != 0 || z % step != 0)) continue;
            int[] w = BlendedPiece.rot(rot, x, z);
            int h = height.applyAsInt(ox + w[0], oz + w[1]);
            L.add(h); all.add(h);
        }
        if (!ok(all, ctx)) return Optional.empty();
        int mid = all.isEmpty() ? h0 : median(all);
        int[] base = new int[T.nObj];
        for (int k = 0; k < T.nObj; k++) base[k] = rigid || hs.get(k).isEmpty() ? mid : median(hs.get(k));
        BlockPos pos = new BlockPos(cx, mid, cz);
        return Optional.of(new GenerationStub(pos, b -> b.addPiece(new BlendedPiece(id, ground, ox, oz, rot, base, underwater))));
    }

    /** too steep a hillside, or (sea ruins) water too shallow to cover them */
    private boolean ok(List<Integer> hs, GenerationContext ctx) {
        if (hs.size() < 3) return true;
        List<Integer> s = new ArrayList<>(hs); Collections.sort(s);
        if (maxSpread >= 0 && s.get((int) (s.size() * .9)) - s.get((int) (s.size() * .1)) > maxSpread) return false;
        if (minDepth > 0 && ctx.chunkGenerator().getSeaLevel() - s.get((int) (s.size() * .8)) < minDepth) return false;
        return true;
    }

    /** the other structure sets worth keeping clear of, with how far (in chunks): worked out once per world */
    private volatile Object neighbourKey; private volatile List<Object[]> neighbours;

    /** Vanilla only keeps a structure apart from others of its own set. This keeps ours apart from each other, from
     *  dragon roosts and dens, and from villages, outposts, mansions and monuments. It checks where each of those sets
     *  *could* start, so it errs on the side of leaving room. */
    private boolean crowded(GenerationContext ctx, BlendTemplate T) {
        int own = (Math.max(T.X, T.Z) + 31) / 32;                           // our half-size, in chunks
        ChunkPos cp = ctx.chunkPos(); long seed = ctx.seed();
        List<Object[]> list = neighbours;
        if (list == null || neighbourKey != ctx.registryAccess()) {
            list = new ArrayList<>();
            var sets = ctx.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE_SET);
            for (var en : sets.entrySet()) {
                var set = en.getValue(); ResourceLocation id = en.getKey().location();
                if (!(set.placement() instanceof net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement rs)) continue;
                boolean mine = false;
                for (var sel : set.structures()) if (sel.structure().value() == this) { mine = true; break; }
                if (mine) continue;
                String ns = id.getNamespace(), path = id.getPath();
                // a window big enough to keep footprints apart, small enough that a candidate isn't turned down by
                // every structure set in a 300-mod pack (frequent small sets are left out entirely)
                int extra;
                if (ns.equals("aof_buddies")) extra = 2;                        // our own: never touching, at least ~32 blocks apart
                else if (ns.equals("minecraft") && (path.equals("villages") || path.equals("pillager_outposts")
                        || path.equals("woodland_mansions") || path.equals("ocean_monuments"))) extra = -1;
                else if (ns.equals("iceandfire") || ns.equals("bookofdragons")) extra = -1;   // dragon roosts and dens
                else continue;
                list.add(new Object[]{rs, extra});
            }
            neighbours = list; neighbourKey = ctx.registryAccess();
        }
        for (Object[] e : list) {
            var rs = (net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement) e[0];
            int x = (Integer) e[1];
            int r = x >= 0 ? own + x : own / 2 + 2, sp = rs.spacing();
            for (int gx = Math.floorDiv(cp.x - r, sp); gx <= Math.floorDiv(cp.x + r, sp); gx++)
                for (int gz = Math.floorDiv(cp.z - r, sp); gz <= Math.floorDiv(cp.z + r, sp); gz++) {
                    ChunkPos o = rs.getPotentialStructureChunk(seed, gx * sp, gz * sp);
                    if (Math.abs(o.x - cp.x) <= r && Math.abs(o.z - cp.z) <= r) return true;
                }
        }
        return false;
    }

    /** a little below the middle: buildings settle into a slope rather than perch on it */
    static int median(List<Integer> L) { List<Integer> s = new ArrayList<>(L); Collections.sort(s); return s.get(Math.min(s.size() - 1, (int) (s.size() * .4))); }
}
