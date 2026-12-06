package com.aof.buddies.world;

import com.aof.buddies.BuddiesMod;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

public class BlendedPiece extends StructurePiece {
    final ResourceLocation tpl; final int ground, ox, oz; final Rotation rot; final int[] base; final boolean water;

    public BlendedPiece(ResourceLocation tpl, int ground, int ox, int oz, Rotation rot, int[] base, boolean water) {
        super(BuddiesMod.BLENDED_PIECE.get(), 0, box(BlendTemplate.get(tpl, ground), ox, oz, rot, base));
        this.tpl = tpl; this.ground = ground; this.ox = ox; this.oz = oz; this.rot = rot; this.base = base; this.water = water;
    }

    public BlendedPiece(StructurePieceSerializationContext ctx, CompoundTag t) {
        super(BuddiesMod.BLENDED_PIECE.get(), t);
        tpl = new ResourceLocation(t.getString("Tpl")); ground = t.contains("Ground") ? t.getInt("Ground") : -1; ox = t.getInt("OX"); oz = t.getInt("OZ");
        rot = Rotation.values()[t.getInt("Rot")]; base = t.getIntArray("Base"); water = t.getBoolean("Water");
    }

    @Override protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag t) {
        t.putString("Tpl", tpl.toString()); t.putInt("Ground", ground); t.putInt("OX", ox); t.putInt("OZ", oz); t.putInt("Rot", rot.ordinal()); t.putIntArray("Base", base); t.putBoolean("Water", water);
    }

    /** template column -> world offset (rotates block cells about the template origin) */
    static int[] rot(Rotation r, int x, int z) {
        return switch (r) { case NONE -> new int[]{x, z}; case CLOCKWISE_90 -> new int[]{-z - 1, x}; case CLOCKWISE_180 -> new int[]{-x - 1, -z - 1}; case COUNTERCLOCKWISE_90 -> new int[]{z, -x - 1}; };
    }
    static int[] inv(Rotation r, int x, int z) {
        return switch (r) { case NONE -> new int[]{x, z}; case CLOCKWISE_90 -> new int[]{z, -x - 1}; case CLOCKWISE_180 -> new int[]{-x - 1, -z - 1}; case COUNTERCLOCKWISE_90 -> new int[]{-z - 1, x}; };
    }
    static double[] rotD(Rotation r, double x, double z) {
        return switch (r) { case NONE -> new double[]{x, z}; case CLOCKWISE_90 -> new double[]{-z, x}; case CLOCKWISE_180 -> new double[]{-x, -z}; case COUNTERCLOCKWISE_90 -> new double[]{z, -x}; };
    }

    static BoundingBox box(BlendTemplate T, int ox, int oz, Rotation r, int[] base) {
        int R = BlendTemplate.R, x0 = Integer.MAX_VALUE, z0 = x0, x1 = Integer.MIN_VALUE, z1 = x1;
        for (int[] c : new int[][]{{-R, -R}, {T.X + R - 1, -R}, {-R, T.Z + R - 1}, {T.X + R - 1, T.Z + R - 1}}) {
            int[] w = rot(r, c[0], c[1]); x0 = Math.min(x0, ox + w[0]); z0 = Math.min(z0, oz + w[1]); x1 = Math.max(x1, ox + w[0]); z1 = Math.max(z1, oz + w[1]);
        }
        int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE; for (int b : base) { lo = Math.min(lo, b); hi = Math.max(hi, b); }
        if (base.length == 0) { lo = 64; hi = 64; }
        return new BoundingBox(x0, Math.max(-64, lo - 48), z0, x1, Math.min(319, hi + T.Y + 8), z1);
    }

    private static BlockState surfaceAt(WorldGenLevel lv, int x, int y, int z) {
        BlockState s = lv.getBlockState(new BlockPos(x, y, z));
        if (!s.getFluidState().isEmpty() || s.isAir() || !s.isSolidRender(lv, new BlockPos(x, y, z))) {
            int f = lv.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, x, z) - 1;
            BlockState g = lv.getBlockState(new BlockPos(x, f, z));
            return g.isAir() || !g.getFluidState().isEmpty() ? Blocks.DIRT.defaultBlockState() : g;
        }
        return s;
    }

    @Override
    public void postProcess(WorldGenLevel lv, StructureManager sm, ChunkGenerator gen, RandomSource random, BoundingBox box, ChunkPos cp, BlockPos pivot) {
        try { place(lv, box); }
        catch (Throwable t) { org.slf4j.LoggerFactory.getLogger("aof_buddies").error("Couldn't finish {} in chunk {}: {}", tpl, cp, t.toString(), t); }
    }

    private void place(WorldGenLevel lv, BoundingBox box) {
        BlendTemplate T = BlendTemplate.get(tpl, ground);
        int sea = lv.getSeaLevel(), minY = lv.getMinBuildHeight(), maxY = lv.getMaxBuildHeight();
        Heightmap.Types hm = water ? Heightmap.Types.OCEAN_FLOOR_WG : Heightmap.Types.WORLD_SURFACE_WG;
        BlockState fluidCarve = water ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
        int[] newH = new int[256];
        BlockPos.MutableBlockPos mp = new BlockPos.MutableBlockPos();
        // 1. the land around and under each object: build it up or cut it down, sloping out to the natural ground
        for (int wx = box.minX(); wx <= box.maxX(); wx++) for (int wz = box.minZ(); wz <= box.maxZ(); wz++) {
            int idx = (wx & 15) * 16 + (wz & 15);
            int H = lv.getHeight(hm, wx, wz); newH[idx] = H;
            int[] t = inv(rot, wx - ox, wz - oz);
            int d = T.distAt(t[0], t[1]); if (d > BlendTemplate.R) continue;
            int k = T.nearAt(t[0], t[1]); if (k < 0) continue;
            boolean in = t[0] >= 0 && t[1] >= 0 && t[0] < T.X && t[1] < T.Z && T.inside[T.col(t[0], t[1])];
            int band = in ? Math.max(0, d - 2) : d;                        // the structure's own ground is levelled; outside it, a slope
            int b = base[k], lo = b - band, hi = b + band;
            BlockState top = surfaceAt(lv, wx, H - 1, wz);
            BlockState fill = top.is(Blocks.GRASS_BLOCK) || top.is(Blocks.PODZOL) || top.is(Blocks.MYCELIUM) ? Blocks.DIRT.defaultBlockState() : top;
            if (H < lo) {
                for (int y = Math.max(minY, H); y < lo && y < maxY; y++) lv.setBlock(mp.set(wx, y, wz), y == lo - 1 ? top : fill, 2);
                newH[idx] = lo;
            } else if (H > hi) {
                int bank = water ? Integer.MIN_VALUE : waterBeside(lv, wx, wz, box, hi, H);   // a river or pond beside the cut: keep a bank to hold it
                for (int y = Math.max(minY, hi); y < H && y < maxY; y++)
                    lv.setBlock(mp.set(wx, y, wz), y < bank ? fill : y < sea && water ? fluidCarve : Blocks.AIR.defaultBlockState(), 2);
                for (int y = H; y < Math.min(maxY, H + 40); y++) {                // grass and trees that grew on the hill we just cut away
                    BlockState v = lv.getBlockState(mp.set(wx, y, wz));
                    if (v.isAir()) continue;
                    if (v.is(BlockTags.LEAVES) || v.is(BlockTags.LOGS) || v.is(BlockTags.FLOWERS) || v.is(BlockTags.SAPLINGS) || v.is(Blocks.VINE)
                            || v.is(Blocks.MOSS_CARPET) || (v.canBeReplaced() && v.getFluidState().isEmpty())) lv.setBlock(mp, Blocks.AIR.defaultBlockState(), 2);
                }
                if (hi - 1 >= minY) lv.setBlock(mp.set(wx, hi - 1, wz), top, 2);
                newH[idx] = hi;
            }
        }
        // 2. the template's blocks in this chunk
        int tx0 = Integer.MAX_VALUE, tz0 = tx0, tx1 = Integer.MIN_VALUE, tz1 = tx1;
        for (int[] c : new int[][]{{box.minX(), box.minZ()}, {box.maxX(), box.minZ()}, {box.minX(), box.maxZ()}, {box.maxX(), box.maxZ()}}) {
            int[] t = inv(rot, c[0] - ox, c[1] - oz); tx0 = Math.min(tx0, t[0]); tz0 = Math.min(tz0, t[1]); tx1 = Math.max(tx1, t[0]); tz1 = Math.max(tz1, t[1]);
        }
        tx0 = Math.max(0, tx0); tz0 = Math.max(0, tz0); tx1 = Math.min(T.X - 1, tx1); tz1 = Math.min(T.Z - 1, tz1);
        if (tx0 <= tx1 && tz0 <= tz1) {
            for (int a = tx0 >> 4; a <= tx1 >> 4; a++) for (int c = tz0 >> 4; c <= tz1 >> 4; c++) {
                int tk = a * T.TZ + c;
                for (int i = T.tileStart[tk]; i < T.tileStart[tk + 1]; i++) {
                    int pk = T.pos[i], x = BlendTemplate.px(pk), y = BlendTemplate.py(pk), z = BlendTemplate.pz(pk), s = T.st[i];
                    if (x < tx0 || x > tx1 || z < tz0 || z > tz1) continue;
                    int[] w = rot(rot, x, z); int wx = ox + w[0], wz = oz + w[1];
                    if (wx < box.minX() || wx > box.maxX() || wz < box.minZ() || wz > box.maxZ()) continue;
                    int k = T.colObj[T.col(x, z)];
                    boolean paving = (T.pave[s] || T.path[s]) && y == T.kg;          // roads, courtyards and paths are laid on the real ground
                    boolean groundSoil = T.soil[s] && y <= T.kg;
                    if (groundSoil && !paving) continue;                               // the real ground replaces the template's soil sheet
                    int wy;
                    if (paving) wy = (k >= 0 ? base[k] : newH[(wx & 15) * 16 + (wz & 15)]) - 1;
                    else if (k >= 0) wy = base[k] - 1 + (y - T.kg);
                    else {
                        if (T.isAir[s]) continue;
                        wy = newH[(wx & 15) * 16 + (wz & 15)] - 1 + (y - T.kg);
                    }
                    if (wy < minY || wy >= maxY) continue;
                    BlockState st = T.palette[s].rotate(rot);
                    mp.set(wx, wy, wz);
                    if (k < 0 && T.plant[s]) {                                         // flowers and grass only where they can grow
                        if (st.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && st.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER) {
                            if (!lv.getBlockState(mp.below()).is(st.getBlock())) continue;
                        } else if (!lv.getBlockState(mp).isAir() || !st.canSurvive(lv, mp)) continue;
                    }
                    if (paving && k < 0) { BlockState g = lv.getBlockState(mp); if (!(g.is(BlockTags.DIRT) || g.is(BlockTags.SAND) || g.is(Blocks.GRAVEL) || g.is(Blocks.SNOW_BLOCK))) continue; }
                    lv.setBlock(mp, st, 2);
                    if (!st.getFluidState().isEmpty()) lv.scheduleTick(mp, st.getFluidState().getType(), 0);   // water that flows like water
                    CompoundTag bt = T.nbt.get(i);
                    if (bt != null) {
                        BlockEntity be = lv.getBlockEntity(mp);
                        if (be != null) { CompoundTag tg = bt.copy(); tg.putInt("x", wx); tg.putInt("y", wy); tg.putInt("z", wz); be.load(tg); be.setChanged(); }
                    }
                }
            }
        }
        // 3. mobs (stored as spawn markers) standing in this chunk
        for (CompoundTag e : T.entities) {
            int[] bp = e.contains("blockPos", Tag.TAG_INT_ARRAY) ? e.getIntArray("blockPos") : listInts(e.getList("blockPos", Tag.TAG_INT));
            if (bp[0] < 0 || bp[2] < 0 || bp[0] >= T.X || bp[2] >= T.Z) continue;
            int[] w = rot(rot, bp[0], bp[2]); int wx = ox + w[0], wz = oz + w[1];
            if (wx < box.minX() || wx > box.maxX() || wz < box.minZ() || wz > box.maxZ()) continue;
            ListTag p = e.getList("pos", Tag.TAG_DOUBLE);
            int k = T.colObj[T.col(bp[0], bp[2])];
            double yOff = p.getDouble(1) - bp[1];
            int wy = k >= 0 ? base[k] - 1 + (bp[1] - T.kg) : newH[(wx & 15) * 16 + (wz & 15)] - 1 + (bp[1] - T.kg);
            double[] d = rotD(rot, p.getDouble(0), p.getDouble(2));
            double px = ox + d[0], py = wy + yOff, pz = oz + d[1];
            CompoundTag nbt = e.getCompound("nbt").copy(); nbt.remove("UUID");
            ListTag pos = new ListTag(); pos.add(DoubleTag.valueOf(px)); pos.add(DoubleTag.valueOf(py)); pos.add(DoubleTag.valueOf(pz)); nbt.put("Pos", pos);
            Entity en = EntityType.loadEntityRecursive(nbt, lv.getLevel(), x -> { x.moveTo(px, py, pz, x.getYRot(), x.getXRot()); return x; });
            if (en != null) lv.addFreshEntity(en);
        }
    }

    /** the top of any water standing in the neighbouring columns above `lo` (that a cut here would leave hanging), else MIN */
    private static int waterBeside(WorldGenLevel lv, int wx, int wz, BoundingBox box, int lo, int hiCol) {
        int best = Integer.MIN_VALUE; BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int nx = wx + d[0], nz = wz + d[1];
            if (nx < box.minX() - 1 || nx > box.maxX() + 1 || nz < box.minZ() - 1 || nz > box.maxZ() + 1) continue;
            for (int y = hiCol; y >= lo; y--) if (!lv.getFluidState(q.set(nx, y, nz)).isEmpty()) { best = Math.max(best, y + 1); break; }
        }
        return best;
    }

    private static int[] listInts(ListTag l) { return new int[]{l.getInt(0), l.getInt(1), l.getInt(2)}; }
}
