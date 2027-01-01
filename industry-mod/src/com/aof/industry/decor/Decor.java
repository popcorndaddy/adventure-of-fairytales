package com.aof.industry.decor;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.AbstractGlassBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Metal decor and Resonant Slate (full pass, batch 9). Every metal has the same six patterns, cut from its block or ingot in the
 * Metal Cutter; some have a grate, framed glass, a lamp, and catwalks too. Blocks are kept by name ("iron_plating").
 */
public final class Decor {
    private Decor() {}
    public static final List<String> METALS = List.of("iron", "copper", "gold", "emberbrass", "moonsilver", "steel", "runesteel");
    /** The patterns, as they're put in a name. Copper's cut blocks are vanilla's own. */
    public static final List<String> PATTERNS = List.of("%s_plating", "riveted_%s", "cut_%s", "%s_checker_plate", "%s_tiles", "%s_pillar");
    public static final Map<String, RegistryObject<Block>> BLOCKS = new LinkedHashMap<>();

    /** Other mods' metals with the same six patterns, and the mod each comes from: always there, but only listed and made when it is. */
    public static final Map<String, String> OTHERS = new LinkedHashMap<>();
    static { for (String s : new String[]{"brass create", "zinc create", "cobalt tconstruct", "manyullyn tconstruct", "ironwood twilightforest", "knightmetal twilightforest", "zanite aether", "gravitite aether", "silver iceandfire", "dragonsteel iceandfire"}) { String[] t = s.split(" "); OTHERS.put(t[0], t[1]); } }
    private static final Map<String, String> MADE_OF = new java.util.HashMap<>();
    /** A block of a metal whose mod isn't installed. */
    public static boolean hidden(String id) { String m = MADE_OF.get(id); return m != null && !net.minecraftforge.fml.ModList.get().isLoaded(OTHERS.get(m)); }

    private static BlockBehaviour.Properties metal(String m) {
        return BlockBehaviour.Properties.copy(switch (m) { case "gold" -> net.minecraft.world.level.block.Blocks.GOLD_BLOCK; case "copper" -> net.minecraft.world.level.block.Blocks.COPPER_BLOCK; default -> net.minecraft.world.level.block.Blocks.IRON_BLOCK; }).strength(3f, 6f);
    }
    private static void add(String name, Supplier<? extends Block> b) { BLOCKS.put(name, Registry.block(name, b)); }

    public static void init() {
        for (String m : METALS) for (String p : PATTERNS) {
            if (m.equals("copper") && p.startsWith("cut")) continue;
            add(String.format(p, m), p.endsWith("pillar") ? () -> new net.minecraft.world.level.block.RotatedPillarBlock(metal(m)) : () -> new Block(metal(m)));
        }
        for (String m : METALS) if (!m.equals("runesteel")) {
            add(m + "_grate", () -> new Grate(metal(m).noOcclusion().isValidSpawn((s, l, q, e) -> false).isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q) -> false)));
            add(m + "_framed_glass", () -> new FramedGlass(BlockBehaviour.Properties.copy(net.minecraft.world.level.block.Blocks.GLASS)));
        }
        for (String m : List.of("iron", "copper", "emberbrass", "moonsilver")) add(m + "_lamp", () -> new net.minecraft.world.level.block.RedstoneLampBlock(metal(m).lightLevel(s -> s.getValue(BlockStateProperties.LIT) ? 15 : 0)));
        for (String m : List.of("iron", "copper")) {
            add(m + "_catwalk", () -> new Catwalk(metal(m).noOcclusion(), () -> (Railing) BLOCKS.get(m + "_railing").get()));
            add(m + "_railing", () -> new Railing(metal(m).noOcclusion()));
            add(m + "_catwalk_stairs", () -> new Stairs(metal(m).noOcclusion()));
        }
        for (String m : OTHERS.keySet()) for (String p : PATTERNS) { String n = String.format(p, m); MADE_OF.put(n, m); add(n, p.endsWith("pillar") ? () -> new net.minecraft.world.level.block.RotatedPillarBlock(metal(m)) : () -> new Block(metal(m))); }
        add("old_gearwork", () -> new Block(metal("copper"))); add("meshed_old_gearwork", () -> new Block(metal("copper")));
        Supplier<BlockBehaviour.Properties> slate = () -> BlockBehaviour.Properties.copy(net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE);
        BLOCKS.put("resonant_slate", Registry.RESONANT_SLATE);                     // the same stone that grows round Resonance pockets
        for (String s : List.of("cobbled_resonant_slate", "polished_resonant_slate", "resonant_slate_bricks", "resonant_slate_tiles", "chiseled_resonant_slate")) {
            add(s, () -> new Block(slate.get()));
            if (s.startsWith("chiseled")) continue;
            String one = s.endsWith("s") ? s.substring(0, s.length() - 1) : s;
            add(one + "_stairs", () -> new net.minecraft.world.level.block.StairBlock(() -> BLOCKS.get(s).get().defaultBlockState(), slate.get()));
            add(one + "_slab", () -> new net.minecraft.world.level.block.SlabBlock(slate.get()));
            add(one + "_wall", () -> new net.minecraft.world.level.block.WallBlock(slate.get().forceSolidOn()));
        }
    }

    /** The Snow Globes, in the order they're listed. */
    public static Map<String, String> globes() {
        Map<String, String> m = new LinkedHashMap<>();
        for (String k : List.of("plains", "taiga", "desert", "jungle", "cherry_grove", "badlands", "swamp", "mushroom_fields", "ocean", "deep_dark", "nether", "end")) m.put(k, "");
        m.put("twilight", "twilightforest"); m.put("aether", "aether"); m.put("alexs_caves", "alexscaves"); m.put("bumblezone", "the_bumblezone"); m.put("otherside", "deeperdarker");
        return m;
    }

    /** See-through metal: no face is drawn between two of the same. */
    public static class Grate extends Block implements SimpleWaterloggedBlock {
        private static final BooleanProperty WET = BlockStateProperties.WATERLOGGED;
        public Grate(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(WET, false)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(WET); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(WET, c.getLevel().getFluidState(c.getClickedPos()).getType() == Fluids.WATER); }
        @Override public FluidState getFluidState(BlockState s) { return s.getValue(WET) ? Fluids.WATER.getSource(false) : super.getFluidState(s); }
        @Override public BlockState updateShape(BlockState s, Direction d, BlockState o, LevelAccessor l, BlockPos p, BlockPos q) { if (s.getValue(WET)) l.scheduleTick(p, Fluids.WATER, Fluids.WATER.getTickDelay(l)); return super.updateShape(s, d, o, l, p, q); }
        @Override public boolean skipRendering(BlockState s, BlockState o, Direction d) { return o.is(this) || super.skipRendering(s, o, d); }
        @Override public VoxelShape getVisualShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return Shapes.empty(); }
        @Override public boolean propagatesSkylightDown(BlockState s, BlockGetter l, BlockPos p) { return !s.getValue(WET); }
        @Override public float getShadeBrightness(BlockState s, BlockGetter l, BlockPos p) { return 1; }
    }

    /** Glass whose frame runs round the whole pane: a side is true where the same glass goes on, and the frame is left out there. */
    public static class FramedGlass extends AbstractGlassBlock {
        public static final Map<Direction, BooleanProperty> SIDES = net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION;
        public FramedGlass(Properties p) { super(p); BlockState s = stateDefinition.any(); for (BooleanProperty b : SIDES.values()) s = s.setValue(b, false); registerDefaultState(s); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { SIDES.values().forEach(b::add); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { BlockState s = defaultBlockState(); for (Direction d : Direction.values()) s = s.setValue(SIDES.get(d), c.getLevel().getBlockState(c.getClickedPos().relative(d)).is(this)); return s; }
        @Override public BlockState updateShape(BlockState s, Direction d, BlockState o, LevelAccessor l, BlockPos p, BlockPos q) { return s.setValue(SIDES.get(d), o.is(this)); }
        @Override public BlockState rotate(BlockState s, Rotation r) { BlockState o = s; for (Direction d : Direction.Plane.HORIZONTAL) o = o.setValue(SIDES.get(r.rotate(d)), s.getValue(SIDES.get(d))); return o; }
        @Override public BlockState mirror(BlockState s, Mirror m) { BlockState o = s; for (Direction d : Direction.Plane.HORIZONTAL) o = o.setValue(SIDES.get(m.mirror(d)), s.getValue(SIDES.get(d))); return o; }
    }

    /** Anything with a railing on some of its four edges. */
    private abstract static class Edged extends Block implements SimpleWaterloggedBlock {
        static final Map<Direction, BooleanProperty> EDGES = new java.util.EnumMap<>(Map.of(Direction.NORTH, BlockStateProperties.NORTH, Direction.SOUTH, BlockStateProperties.SOUTH, Direction.EAST, BlockStateProperties.EAST, Direction.WEST, BlockStateProperties.WEST));
        static final BooleanProperty WET = BlockStateProperties.WATERLOGGED;
        private final Map<BlockState, VoxelShape> shapes = new java.util.concurrent.ConcurrentHashMap<>();
        Edged(Properties p) { super(p); BlockState s = stateDefinition.any().setValue(WET, false); for (BooleanProperty b : EDGES.values()) s = s.setValue(b, false); registerDefaultState(s); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { EDGES.values().forEach(b::add); b.add(WET); }
        @Override public FluidState getFluidState(BlockState s) { return s.getValue(WET) ? Fluids.WATER.getSource(false) : super.getFluidState(s); }
        @Override public BlockState updateShape(BlockState s, Direction d, BlockState o, LevelAccessor l, BlockPos p, BlockPos q) { if (s.getValue(WET)) l.scheduleTick(p, Fluids.WATER, Fluids.WATER.getTickDelay(l)); return s; }
        @Override public BlockState rotate(BlockState s, Rotation r) { BlockState o = s; for (Direction d : Direction.Plane.HORIZONTAL) o = o.setValue(EDGES.get(r.rotate(d)), s.getValue(EDGES.get(d))); return o; }
        @Override public BlockState mirror(BlockState s, Mirror m) { BlockState o = s; for (Direction d : Direction.Plane.HORIZONTAL) o = o.setValue(EDGES.get(m.mirror(d)), s.getValue(EDGES.get(d))); return o; }
        static VoxelShape edge(Direction d, double low, double high) { return switch (d) { case NORTH -> Block.box(0, low, 0, 16, high, 2); case SOUTH -> Block.box(0, low, 14, 16, high, 16); case WEST -> Block.box(0, low, 0, 2, high, 16); default -> Block.box(14, low, 0, 16, high, 16); }; }
        abstract VoxelShape base(); abstract double low();
        private VoxelShape shape(BlockState s) { return shapes.computeIfAbsent(s, k -> { VoxelShape v = base(); for (Direction d : Direction.Plane.HORIZONTAL) if (k.getValue(EDGES.get(d))) v = Shapes.or(v, edge(d, low(), low() + 13.5)); return v; }); }
        @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shape(s); }
        /** Too tall to jump, like a fence. */
        @Override public VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { VoxelShape v = base(); for (Direction d : Direction.Plane.HORIZONTAL) if (s.getValue(EDGES.get(d))) v = Shapes.or(v, edge(d, low(), 24)); return v; }
        @Override public boolean isPathfindable(BlockState s, BlockGetter l, BlockPos p, net.minecraft.world.level.pathfinder.PathComputationType t) { return false; }
        /** The edge nearest to where a block was clicked. */
        static Direction nearest(net.minecraft.world.phys.Vec3 at, BlockPos p) { double x = at.x - p.getX() - .5, z = at.z - p.getZ() - .5; return Math.abs(x) > Math.abs(z) ? x > 0 ? Direction.EAST : Direction.WEST : z > 0 ? Direction.SOUTH : Direction.NORTH; }
    }

    /** A railing along the edges of a block: one goes on the edge you aim at, and another can be added to the same block. */
    public static class Railing extends Edged {
        public Railing(Properties p) { super(p); }
        @Override VoxelShape base() { return Shapes.empty(); }
        @Override double low() { return 0; }
        @Override public boolean canBeReplaced(BlockState s, BlockPlaceContext c) { return !c.isSecondaryUseActive() && c.getItemInHand().is(asItem()) && !s.getValue(EDGES.get(side(c))); }
        private static Direction side(BlockPlaceContext c) { return c.getClickedFace().getAxis().isHorizontal() && !c.replacingClickedOnBlock() ? c.getClickedFace().getOpposite() : nearest(c.getClickLocation(), c.getClickedPos()); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
            BlockState was = c.getLevel().getBlockState(c.getClickedPos()); if (!was.is(this)) was = defaultBlockState().setValue(WET, c.getLevel().getFluidState(c.getClickedPos()).getType() == Fluids.WATER);
            return was.setValue(EDGES.get(side(c)), true);
        }
    }

    /** A thin floor of grating. A Railing used on it stands on the edge nearest to where you aim; the wrench or an empty sneaking hand takes it off. */
    public static class Catwalk extends Edged {
        private static final VoxelShape FLOOR = Block.box(0, 0, 0, 16, 2, 16);
        private final Supplier<Railing> railing;
        public Catwalk(Properties p, Supplier<Railing> railing) { super(p); this.railing = railing; }
        @Override VoxelShape base() { return FLOOR; }
        @Override double low() { return 2; }
        public Block railing() { return railing.get(); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(WET, c.getLevel().getFluidState(c.getClickedPos()).getType() == Fluids.WATER); }
        @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand h, BlockHitResult hit) {
            ItemStack held = who.getItemInHand(h); BooleanProperty e = EDGES.get(nearest(hit.getLocation(), p));
            if (held.is(railing.get().asItem()) && !s.getValue(e)) {
                if (!l.isClientSide) { l.setBlock(p, s.setValue(e, true), 3); l.playSound(null, p, soundType.getPlaceSound(), net.minecraft.sounds.SoundSource.BLOCKS, 1, 1); if (!who.getAbilities().instabuild) held.shrink(1); }
                return InteractionResult.sidedSuccess(l.isClientSide);
            }
            if (held.isEmpty() && who.isSecondaryUseActive() && s.getValue(e)) {
                if (!l.isClientSide) { l.setBlock(p, s.setValue(e, false), 3); l.playSound(null, p, soundType.getBreakSound(), net.minecraft.sounds.SoundSource.BLOCKS, 1, 1); if (!who.getAbilities().instabuild) net.minecraftforge.items.ItemHandlerHelper.giveItemToPlayer(who, new ItemStack(railing.get())); }
                return InteractionResult.sidedSuccess(l.isClientSide);
            }
            return InteractionResult.PASS;
        }
    }

    /** Four open treads that climb the way you were facing, a block up for a block along, so they meet a catwalk at both ends. */
    public static class Stairs extends HorizontalDirectionalBlock implements SimpleWaterloggedBlock {
        private static final BooleanProperty WET = BlockStateProperties.WATERLOGGED;
        private static final Map<Direction, VoxelShape> SHAPES = new java.util.EnumMap<>(Direction.class);
        static {
            for (Direction d : Direction.Plane.HORIZONTAL) { VoxelShape v = Shapes.empty();
                for (int i = 0; i < 4; i++) { double a = 12 - 4 * i, b = a + 4, y = 2 + 4 * i, top = 4 + 4 * i;
                    v = Shapes.or(v, switch (d) { case NORTH -> Block.box(0, y, a, 16, top, b); case SOUTH -> Block.box(0, y, 16 - b, 16, top, 16 - a); case WEST -> Block.box(a, y, 0, b, top, 16); default -> Block.box(16 - b, y, 0, 16 - a, top, 16); }); }
                SHAPES.put(d, v); }
        }
        public Stairs(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(WET, false)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, WET); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection()).setValue(WET, c.getLevel().getFluidState(c.getClickedPos()).getType() == Fluids.WATER); }
        @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPES.get(s.getValue(FACING)); }
        @Override public FluidState getFluidState(BlockState s) { return s.getValue(WET) ? Fluids.WATER.getSource(false) : super.getFluidState(s); }
        @Override public BlockState updateShape(BlockState s, Direction d, BlockState o, LevelAccessor l, BlockPos p, BlockPos q) { if (s.getValue(WET)) l.scheduleTick(p, Fluids.WATER, Fluids.WATER.getTickDelay(l)); return s; }
    }
}
