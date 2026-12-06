package com.aof.buddies.world;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.io.InputStream;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/** A structure template read straight from its .nbt, split into "objects" (buildings, trees, bones: anything standing on
 *  the ground) and loose ground cover (the soil sheet, flowers, grass). Objects are placed rigidly at the local ground
 *  height; ground cover follows the land. Cached per template. */
public final class BlendTemplate {
    static final Set<String> SOIL = Set.of("grass_block", "dirt", "coarse_dirt", "rooted_dirt", "podzol", "mycelium", "sand", "red_sand", "gravel",
            "snow_block", "mud", "moss_block", "clay");
    static final Set<String> PLANT = Set.of("grass", "short_grass", "tall_grass", "fern", "large_fern", "poppy", "dandelion", "allium", "azure_bluet",
            "oxeye_daisy", "cornflower", "lily_of_the_valley", "red_tulip", "orange_tulip", "white_tulip", "pink_tulip", "blue_orchid", "sweet_berry_bush",
            "dead_bush", "pink_petals", "moss_carpet", "snow", "sunflower", "lilac", "rose_bush", "peony", "brown_mushroom", "red_mushroom", "torchflower",
            "wither_rose", "azalea", "flowering_azalea");
    public static final int R = 12;                       // how far embankments reach out from an object

    public final int X, Y, Z, kg;                         // size, and the template's ground level (top of the soil sheet)
    public final BlockState[] palette; final boolean[] soil, plant, isAir, path, pave;
    static final Set<String> PAVE = Set.of("coarse_dirt", "gravel", "rooted_dirt", "podzol", "mud", "moss_block", "mycelium", "clay", "dirt_path");
    public final boolean[] inside;                        // per template column: part of the structure's own ground (flattened, not sloped)
    /** the blocks, sorted by 16x16 tile: position packed as x<<21|y<<10|z, palette index, and the few block entities by index.
     *  About 6 bytes a block instead of ~28: a castle is ~900k blocks and stays cached once used. */
    public final int[] pos; public final char[] st; public final Map<Integer, CompoundTag> nbt = new HashMap<>(); public final int[] tileStart;
    public static int px(int p) { return p >>> 21; } public static int py(int p) { return (p >>> 10) & 0x7FF; } public static int pz(int p) { return p & 0x3FF; }
    public final List<CompoundTag> entities = new ArrayList<>();
    public final int[] colObj;                            // per template column: object id, or -1 for ground cover
    public final boolean[] touch;                         // the object stands on the ground in this column
    public final int nObj;
    public final int[] dist, near;                        // padded grid (X+2R)x(Z+2R): distance to nearest touching column, and its object
    final int TX, TZ;                                     // template size in 16x16 tiles

    private static final Map<String, BlendTemplate> CACHE = new ConcurrentHashMap<>();

    public static BlendTemplate get(ResourceLocation id, int ground) {
        return CACHE.computeIfAbsent(id + "@" + ground, k -> load(id, ground));
    }

    private static BlendTemplate load(ResourceLocation id, int ground) {
        MinecraftServer srv = ServerLifecycleHooks.getCurrentServer();
        ResourceLocation file = new ResourceLocation(id.getNamespace(), "structures/" + id.getPath() + ".nbt");
        try (InputStream in = srv.getResourceManager().getResource(file).orElseThrow(() -> new IllegalStateException("missing " + file)).open()) {
            return new BlendTemplate(NbtIo.readCompressed(in), ground);
        } catch (Exception e) { throw new RuntimeException("Couldn't load structure " + id, e); }
    }

    static String name(BlockState s) { return BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath(); }
    public int col(int x, int z) { return x * Z + z; }

    private BlendTemplate(CompoundTag t, int ground) {
        ListTag size = t.getList("size", Tag.TAG_INT);
        X = size.getInt(0); Y = size.getInt(1); Z = size.getInt(2);
        ListTag pal = t.getList("palette", Tag.TAG_COMPOUND);
        palette = new BlockState[pal.size()]; pave = new boolean[pal.size()]; soil = new boolean[pal.size()]; plant = new boolean[pal.size()]; isAir = new boolean[pal.size()]; path = new boolean[pal.size()];
        for (int i = 0; i < pal.size(); i++) {
            palette[i] = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), pal.getCompound(i));
            String n = name(palette[i]);
            soil[i] = SOIL.contains(n); pave[i] = PAVE.contains(n); plant[i] = PLANT.contains(n); isAir[i] = palette[i].isAir(); path[i] = n.equals("dirt_path");
        }
        ListTag bl = t.getList("blocks", Tag.TAG_COMPOUND);
        int n = bl.size(); int[] bx = new int[n], by = new int[n], bz = new int[n], bs = new int[n]; CompoundTag[] bnbt = new CompoundTag[n];
        for (int i = 0; i < n; i++) {
            CompoundTag b = bl.getCompound(i); ListTag p = b.getList("pos", Tag.TAG_INT);
            bx[i] = p.getInt(0); by[i] = p.getInt(1); bz[i] = p.getInt(2); bs[i] = b.getInt("state");
            if (b.contains("nbt")) bnbt[i] = b.getCompound("nbt");
        }
        for (Tag e : t.getList("entities", Tag.TAG_COMPOUND)) entities.add((CompoundTag) e);

        // ground level: the most common top-of-soil height
        int[] topSoil = new int[X * Z]; Arrays.fill(topSoil, -1);
        for (int i = 0; i < n; i++) if (soil[bs[i]]) topSoil[col(bx[i], bz[i])] = Math.max(topSoil[col(bx[i], bz[i])], by[i]);
        // measured around the template's outer edge: that's the surrounding ground (a castle's hill rises above it)
        int ring = Math.max(4, Math.min(X, Z) / 10);
        int[] hist = new int[Y + 1], histAll = new int[Y + 1]; int best = 0, bestY = 0, bestAll = 0, bestAllY = 0;
        for (int x = 0; x < X; x++) for (int z = 0; z < Z; z++) {
            int v = topSoil[col(x, z)]; if (v < 0) continue;
            if (++histAll[v] > bestAll) { bestAll = histAll[v]; bestAllY = v; }
            if (Math.min(Math.min(x, z), Math.min(X - 1 - x, Z - 1 - z)) < ring && ++hist[v] > best) { best = hist[v]; bestY = v; }
        }
        kg = ground >= 0 ? ground : best > 0 ? bestY : bestAllY;

        // object columns: anything that isn't ground cover (soil at or below ground level, plants, air)
        boolean[] objCol = new boolean[X * Z]; touch = new boolean[X * Z]; inside = new boolean[X * Z];
        for (int i = 0; i < n; i++) if (!isAir[bs[i]] && by[i] >= kg - 1 && by[i] <= kg) inside[col(bx[i], bz[i])] = true;
        for (int i = 0; i < n; i++) {
            int s = bs[i];
            if (isAir[s] || plant[s] || (soil[s] && by[i] <= kg) || (path[s] && by[i] <= kg)) continue;
            int c = col(bx[i], bz[i]); objCol[c] = true; inside[c] = true;
            if (by[i] <= kg + 1) touch[c] = true;
        }
        // group object columns (touching within 2 blocks) into objects
        colObj = new int[X * Z]; Arrays.fill(colObj, -1); int id = 0;
        ArrayDeque<int[]> q = new ArrayDeque<>();
        for (int x = 0; x < X; x++) for (int z = 0; z < Z; z++) {
            if (!objCol[col(x, z)] || colObj[col(x, z)] >= 0) continue;
            colObj[col(x, z)] = id; q.add(new int[]{x, z});
            while (!q.isEmpty()) {
                int[] c = q.poll();
                for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                    int x2 = c[0] + dx, z2 = c[1] + dz;
                    if (x2 < 0 || z2 < 0 || x2 >= X || z2 >= Z || !objCol[col(x2, z2)] || colObj[col(x2, z2)] >= 0) continue;
                    colObj[col(x2, z2)] = id; q.add(new int[]{x2, z2});
                }
            }
            id++;
        }
        nObj = id;
        // distance from every column (template padded by R) to the nearest column where an object stands on the ground
        int PX = X + 2 * R, PZ = Z + 2 * R;
        dist = new int[PX * PZ]; near = new int[PX * PZ]; Arrays.fill(dist, Integer.MAX_VALUE); Arrays.fill(near, -1);
        ArrayDeque<Integer> bq = new ArrayDeque<>();
        for (int x = 0; x < X; x++) for (int z = 0; z < Z; z++) if (touch[col(x, z)]) {
            int p = (x + R) * PZ + (z + R); dist[p] = 0; near[p] = colObj[col(x, z)]; bq.add(p);
        }
        while (!bq.isEmpty()) {
            int p = bq.poll(); int px = p / PZ, pz = p % PZ;
            if (dist[p] >= R) continue;
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                int x2 = px + dx, z2 = pz + dz; if (x2 < 0 || z2 < 0 || x2 >= PX || z2 >= PZ) continue;
                int p2 = x2 * PZ + z2;
                if (dist[p2] > dist[p] + 1) { dist[p2] = dist[p] + 1; near[p2] = near[p]; bq.add(p2); }
            }
        }
        // bucket blocks by 16x16 tile for per-chunk placement
        TX = (X + 15) / 16; TZ = (Z + 15) / 16;
        tileStart = new int[TX * TZ + 1];
        for (int i = 0; i < n; i++) tileStart[(bx[i] >> 4) * TZ + (bz[i] >> 4) + 1]++;
        for (int k = 0; k < TX * TZ; k++) tileStart[k + 1] += tileStart[k];
        int[] fill = Arrays.copyOf(tileStart, TX * TZ);
        pos = new int[n]; st = new char[n];
        for (int i = 0; i < n; i++) {
            int j = fill[(bx[i] >> 4) * TZ + (bz[i] >> 4)]++;
            pos[j] = bx[i] << 21 | by[i] << 10 | bz[i]; st[j] = (char) bs[i];
            if (bnbt[i] != null) nbt.put(j, bnbt[i]);
        }
    }

    /** distance / nearest object for a template column that may lie outside the template (within R) */
    public int distAt(int x, int z) { int PZ = Z + 2 * R; x += R; z += R; if (x < 0 || z < 0 || x >= X + 2 * R || z >= PZ) return Integer.MAX_VALUE; return dist[x * PZ + z]; }
    public int nearAt(int x, int z) { int PZ = Z + 2 * R; x += R; z += R; if (x < 0 || z < 0 || x >= X + 2 * R || z >= PZ) return -1; return near[x * PZ + z]; }
}
