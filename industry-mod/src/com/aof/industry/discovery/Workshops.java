package com.aof.industry.discovery;

import com.aof.industry.Industry;
import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.TemplateStructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.Locale;
import java.util.Optional;

/**
 * The three abandoned workshops (full pass, batch 8): one building in each dimension, where its rare press shape, its blueprint and its
 * artificer's notes are found. The buildings are structure files made by tools/industry_art/blueprints/workshops.py. Which biomes they
 * stand in (tags has_workshop_*) and what's in the chests are data files; how far apart they are is in the config.
 */
public final class Workshops {
    private Workshops() {}

    public enum Kind {
        OVERWORLD(0, Blocks.GRASS_BLOCK, Blocks.DIRT), NETHER(1, Blocks.NETHERRACK, Blocks.NETHERRACK), END(0, Blocks.END_STONE, Blocks.END_STONE);
        /** Which layer of the building is level with the ground, and what the ground under it is made of. */
        public final int ground; final BlockState top, under;
        Kind(int ground, net.minecraft.world.level.block.Block top, net.minecraft.world.level.block.Block under) { this.ground = ground; this.top = top.defaultBlockState(); this.under = under.defaultBlockState(); }
        public String id() { return name().toLowerCase(Locale.ROOT); }
        public static Kind of(String s) { for (Kind k : values()) if (k.id().equals(s)) return k; return OVERWORLD; }
        public ResourceLocation file() { return new ResourceLocation(Industry.MODID, "workshops/" + id()); }
        static final Codec<Kind> CODEC = Codec.STRING.xmap(Kind::of, Kind::id);
    }

    private static final DeferredRegister<StructureType<?>> TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, Industry.MODID);
    private static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, Industry.MODID);
    private static final DeferredRegister<StructurePlacementType<?>> PLACEMENTS = DeferredRegister.create(Registries.STRUCTURE_PLACEMENT, Industry.MODID);
    private static final RegistryObject<StructureType<Site>> TYPE = TYPES.register("workshop", () -> () -> Site.CODEC);
    private static final RegistryObject<StructurePieceType> PIECE = PIECES.register("workshop", () -> (StructurePieceType.StructureTemplateType) Piece::new);
    private static final RegistryObject<StructurePlacementType<Spread>> SPREAD = PLACEMENTS.register("workshop", () -> () -> Spread.CODEC);
    public static void register(IEventBus bus) { TYPES.register(bus); PIECES.register(bus); PLACEMENTS.register(bus); }

    /** Vanilla's even spread, with the distance read from the config. */
    public static final class Spread extends RandomSpreadStructurePlacement {
        static final Codec<Spread> CODEC = RecordCodecBuilder.create(i -> i.group(Kind.CODEC.fieldOf("workshop").forGetter(s -> s.kind), ExtraCodecs.NON_NEGATIVE_INT.fieldOf("salt").forGetter(Spread::salt)).apply(i, Spread::new));
        private final Kind kind;
        Spread(Kind kind, int salt) { super(36, 12, RandomSpreadType.LINEAR, salt); this.kind = kind; }
        @Override public int spacing() { return ServerConfig.WORKSHOP_SPACING.get(kind.ordinal()).get(); }
        @Override public int separation() { return Math.max(1, spacing() / 3); }
        @Override public ChunkPos getPotentialStructureChunk(long seed, int x, int z) {
            int far = spacing(), cx = Math.floorDiv(x, far), cz = Math.floorDiv(z, far);
            WorldgenRandom r = new WorldgenRandom(new LegacyRandomSource(0L)); r.setLargeFeatureWithSalt(seed, cx, cz, salt());
            int room = far - separation(); return new ChunkPos(cx * far + r.nextInt(room), cz * far + r.nextInt(room));
        }
        @Override public StructurePlacementType<?> type() { return SPREAD.get(); }
    }

    /** Finds level ground for the building. */
    public static final class Site extends Structure {
        static final Codec<Site> CODEC = RecordCodecBuilder.<Site>mapCodec(i -> i.group(settingsCodec(i), Kind.CODEC.fieldOf("workshop").forGetter(s -> s.kind)).apply(i, Site::new)).codec();
        private final Kind kind;
        Site(StructureSettings s, Kind kind) { super(s); this.kind = kind; }
        @Override public StructureType<?> type() { return TYPE.get(); }
        @Override public Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
            if (!ServerConfig.WORKSHOPS.get()) return Optional.empty();
            Rotation turn = Rotation.getRandom(c.random()); Vec3i size = c.structureTemplateManager().getOrCreate(kind.file()).getSize(turn);
            int x = c.chunkPos().getMinBlockX() + 8 - size.getX() / 2, z = c.chunkPos().getMinBlockZ() + 8 - size.getZ() / 2;
            int y = kind == Kind.NETHER ? cave(c, x, z, size) : open(c, x, z, size);
            if (y == Integer.MIN_VALUE) return Optional.empty();
            BlockPos at = new BlockPos(x, y - kind.ground, z);
            return Optional.of(new GenerationStub(at, b -> b.addPiece(new Piece(c.structureTemplateManager(), kind, at, turn))));
        }
        private static int[][] spots(int x, int z, Vec3i s) { return new int[][]{{x + s.getX() / 2, z + s.getZ() / 2}, {x, z}, {x + s.getX() - 1, z}, {x, z + s.getZ() - 1}, {x + s.getX() - 1, z + s.getZ() - 1}}; }
        /** Under the sky: dry land that rises no more than a few blocks from corner to corner. */
        private int open(GenerationContext c, int x, int z, Vec3i size) {
            int low = Integer.MAX_VALUE, high = Integer.MIN_VALUE, sum = 0; int[][] at = spots(x, z, size);
            for (int[] p : at) {
                int y = c.chunkGenerator().getFirstOccupiedHeight(p[0], p[1], Heightmap.Types.WORLD_SURFACE_WG, c.heightAccessor(), c.randomState());
                if (y != c.chunkGenerator().getFirstOccupiedHeight(p[0], p[1], Heightmap.Types.OCEAN_FLOOR_WG, c.heightAccessor(), c.randomState())) return Integer.MIN_VALUE;
                low = Math.min(low, y); high = Math.max(high, y); sum += y;
            }
            return high - low > (kind == Kind.END ? 6 : 4) || kind == Kind.END && low < 50 || low <= c.heightAccessor().getMinBuildHeight() ? Integer.MIN_VALUE : Math.round(sum / (float) at.length);
        }
        /** In the Nether: a floor above the lava with room over it. */
        private static int cave(GenerationContext c, int x, int z, Vec3i size) {
            int[][] at = spots(x, z, size); NoiseColumn[] col = new NoiseColumn[at.length];
            for (int i = 0; i < at.length; i++) col[i] = c.chunkGenerator().getBaseColumn(at[i][0], at[i][1], c.heightAccessor(), c.randomState());
            int from = 34 + c.random().nextInt(60);
            search:
            for (int i = 0; i < 70; i++) {
                int y = 34 + (from - 34 + i) % 70;
                if (!solid(col[0], y) || !clear(col[0], y + 1, size.getY())) continue;
                for (int k = 1; k < col.length; k++) {
                    boolean ok = false;
                    for (int d = -4; d <= 4 && !ok; d++) ok = solid(col[k], y + d) && clear(col[k], y + d + 1, 7);
                    if (!ok) continue search;
                }
                return y;
            }
            return Integer.MIN_VALUE;
        }
        private static boolean solid(NoiseColumn c, int y) { BlockState s = c.getBlock(y); return !s.isAir() && s.getFluidState().isEmpty(); }
        private static boolean clear(NoiseColumn c, int y, int high) { for (int i = 0; i < high; i++) if (!c.getBlock(y + i).isAir()) return false; return true; }
    }

    /** The building itself: the ground in its way is cleared, then it's placed, then anything it stands on is filled in down to the ground. */
    public static final class Piece extends TemplateStructurePiece {
        private final Kind kind;
        public Piece(StructureTemplateManager m, Kind kind, BlockPos corner, Rotation turn) {
            super(PIECE.get(), 0, m, kind.file(), kind.file().toString(), new StructurePlaceSettings().setRotation(turn), m.getOrCreate(kind.file()).getZeroPositionWithTransform(corner, Mirror.NONE, turn));
            this.kind = kind;
        }
        Piece(StructureTemplateManager m, CompoundTag t) {
            super(PIECE.get(), t, m, id -> new StructurePlaceSettings().setRotation(Rotation.valueOf(t.getString("Turn")))); kind = Kind.of(t.getString("Workshop"));
        }
        @Override protected void addAdditionalSaveData(StructurePieceSerializationContext c, CompoundTag t) { super.addAdditionalSaveData(c, t); t.putString("Turn", placeSettings.getRotation().name()); t.putString("Workshop", kind.id()); }
        @Override protected void handleDataMarker(String name, BlockPos p, ServerLevelAccessor l, RandomSource r, BoundingBox b) {}
        @Override public void postProcess(WorldGenLevel l, StructureManager sm, ChunkGenerator g, RandomSource r, BoundingBox chunk, ChunkPos cp, BlockPos pivot) {
            int floor = boundingBox.minY() + kind.ground; BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            int x0 = Math.max(chunk.minX(), boundingBox.minX()), x1 = Math.min(chunk.maxX(), boundingBox.maxX()), z0 = Math.max(chunk.minZ(), boundingBox.minZ()), z1 = Math.min(chunk.maxZ(), boundingBox.maxZ());
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) for (int y = floor + 1; y <= boundingBox.maxY(); y++) if (!l.getBlockState(p.set(x, y, z)).isAir()) l.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
            super.postProcess(l, sm, g, r, chunk, cp, pivot);
            for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) {
                boolean stands = !l.getBlockState(p.set(x, floor + 1, z)).isAir(), ground = !l.getBlockState(p.set(x, floor, z)).isAir();
                if (!stands && !ground) continue;
                if (!ground) l.setBlock(p, kind.top, 2);
                for (int y = boundingBox.minY() - (kind.ground == 0 ? 1 : 0), n = 0; n < 16 && y > l.getMinBuildHeight(); y--, n++) {
                    BlockState s = l.getBlockState(p.set(x, y, z)); if (!s.isAir() && s.getFluidState().isEmpty() && !s.canBeReplaced()) break;
                    l.setBlock(p, kind.under, 2);
                }
            }
        }
    }

    /** The notes lying on a workshop's lectern are picked up with a right-click (a lectern only knows how to open vanilla's books). */
    public static void takeNotes(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) {
        if (!(e.getLevel().getBlockEntity(e.getPos()) instanceof net.minecraft.world.level.block.entity.LecternBlockEntity l)) return;
        BlockState s = e.getLevel().getBlockState(e.getPos());
        boolean notes = e.getLevel().isClientSide ? false : l.getBook().is(Registry.WORKSHOP_NOTES.get());
        if (!notes) return;
        net.minecraft.world.item.ItemStack book = l.getBook().copy(); l.clearContent(); net.minecraft.world.level.block.LecternBlock.resetBookState(e.getEntity(), e.getLevel(), e.getPos(), s, false);
        net.minecraftforge.items.ItemHandlerHelper.giveItemToPlayer(e.getEntity(), book);
        e.setCanceled(true); e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
    }
}
