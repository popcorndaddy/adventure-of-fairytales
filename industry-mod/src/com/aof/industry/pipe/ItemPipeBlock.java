package com.aof.industry.pipe;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Item Pipe: joins other pipes and anything that holds items. Every end starts as Import; the Artificer's Wrench
 * changes an end to Output (wide mouth, orange band), then off, then back. What each side is set to is kept by the block
 * entity; the block state is what it looks like.
 */
public class ItemPipeBlock extends BaseEntityBlock {
    @SuppressWarnings("unchecked")
    public static final EnumProperty<Link>[] SIDES = new EnumProperty[6];
    static { for (Direction d : Direction.values()) SIDES[d.get3DDataValue()] = EnumProperty.create(d.getName(), Link.class); }

    private static final VoxelShape CORE = Block.box(5, 5, 5, 11, 11, 11);
    private static final VoxelShape[] ARM = {Block.box(5, 0, 5, 11, 5, 11), Block.box(5, 11, 5, 11, 16, 11), Block.box(5, 5, 0, 11, 11, 5),
            Block.box(5, 5, 11, 11, 11, 16), Block.box(0, 5, 5, 5, 11, 11), Block.box(11, 5, 5, 16, 11, 11)};
    /** The last 4 pixels of an end, a little wider so they're easy to hit with the wrench. */
    private static final VoxelShape[] MOUTH = {Block.box(3, 0, 3, 13, 4, 13), Block.box(3, 12, 3, 13, 16, 13), Block.box(3, 3, 0, 13, 13, 4),
            Block.box(3, 3, 12, 13, 13, 16), Block.box(0, 3, 3, 4, 13, 13), Block.box(12, 3, 3, 16, 13, 13)};

    public final PipeTier tier;
    public ItemPipeBlock(Properties p, PipeTier tier) {
        super(p); this.tier = tier;
        BlockState s = stateDefinition.any();
        for (var side : SIDES) s = s.setValue(side, Link.NONE);
        registerDefaultState(s);
    }
    /** The same shape for every kind of pipe, worked out once for each way its sides can be. */
    private static final VoxelShape[] SHAPES = new VoxelShape[729];
    static VoxelShape shape(BlockState st) {
        int k = 0;
        for (int i = 5; i >= 0; i--) { Link l = st.getValue(SIDES[i]); k = k * 3 + (l == Link.NONE ? 0 : l.end() ? 2 : 1); }
        if (SHAPES[k] != null) return SHAPES[k];
        VoxelShape v = CORE;
        for (int i = 0; i < 6; i++) {
            Link l = st.getValue(SIDES[i]);
            if (l != Link.NONE) v = Shapes.joinUnoptimized(v, ARM[i], net.minecraft.world.phys.shapes.BooleanOp.OR);
            if (l.end()) v = Shapes.joinUnoptimized(v, MOUTH[i], net.minecraft.world.phys.shapes.BooleanOp.OR);
        }
        return SHAPES[k] = v;
    }
    /** Right-click a placed pipe with a better metal to upgrade it where it stands (owner, 29 Dec). */
    static net.minecraft.world.InteractionResult upgrade(BlockState s, Level l, BlockPos p, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand,
                                                         PipeTier now, java.util.function.Function<PipeTier, Block> to) {
        var held = player.getItemInHand(hand); PipeTier t = PipeTier.of(held);
        if (t == null || t.ordinal() <= now.ordinal()) return net.minecraft.world.InteractionResult.PASS;
        if (!l.isClientSide) {
            l.setBlock(p, to.apply(t).withPropertiesOf(s), 3);
            if (!player.getAbilities().instabuild) held.shrink(1);
            l.playSound(null, p, net.minecraft.sounds.SoundEvents.COPPER_PLACE, net.minecraft.sounds.SoundSource.BLOCKS, 1f, 1.2f);
        }
        return net.minecraft.world.InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(SIDES); }

    public static Link link(BlockState s, Direction d) { return s.getValue(SIDES[d.get3DDataValue()]); }

    /** What side {@code d} of the pipe at {@code p} should be, from its setting and what's next to it. */
    private static Link look(BlockGetter l, BlockPos p, Direction d) {
        SideMode mode = l.getBlockEntity(p) instanceof ItemPipeBlockEntity be ? be.mode(d) : SideMode.IMPORT;
        if (mode == SideMode.OFF) return Link.NONE;
        BlockPos n = p.relative(d);
        if (l.getBlockState(n).getBlock() instanceof ItemPipeBlock)
            return l.getBlockEntity(n) instanceof ItemPipeBlockEntity other && other.mode(d.getOpposite()) == SideMode.OFF ? Link.NONE : Link.PIPE;
        BlockEntity be = l.getBlockEntity(n);
        if (be == null || PipeAccess.of(be, d.getOpposite()) == null) return Link.NONE;
        if (be instanceof com.aof.industry.conveyor.ConveyorBlockEntity) {                      // a belt running in feeds the pipe by itself
            if (com.aof.industry.conveyor.ConveyorRules.runsInto(l, n, p)) return Link.OUTPUT;
            if (mode == SideMode.IMPORT && !com.aof.industry.conveyor.ConveyorRules.feeds(l, n, p)) return Link.NONE;
        }
        return mode == SideMode.OUTPUT ? Link.OUTPUT : Link.IMPORT;
    }

    static BlockState connect(BlockState s, BlockGetter l, BlockPos p) {
        for (Direction d : Direction.values()) s = s.setValue(SIDES[d.get3DDataValue()], look(l, p, d));
        return s;
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return connect(defaultBlockState(), c.getLevel(), c.getClickedPos()); }
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) {
        return s.setValue(SIDES[d.get3DDataValue()], look(l, p, d));
    }
    /** Some containers only offer their items a moment after they're placed, so look again when they say they changed. */
    @Override public void neighborChanged(BlockState s, Level l, BlockPos p, Block b, BlockPos from, boolean moving) {
        if (l.isClientSide) return;
        BlockState now = connect(s, l, p);
        if (now != s) l.setBlock(p, now, 3);
    }

    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shape(s); }
    @Override public boolean propagatesSkylightDown(BlockState s, BlockGetter l, BlockPos p) { return true; }

    /** Which side of the pipe a click landed on: the arm that was hit, or the clicked face when it hit the middle. */
    public static Direction side(Vec3 hit, BlockPos p, Direction face) {
        double x = hit.x - p.getX() - 0.5, y = hit.y - p.getY() - 0.5, z = hit.z - p.getZ() - 0.5, core = 3.05 / 16;
        double ax = Math.abs(x), ay = Math.abs(y), az = Math.abs(z), m = Math.max(ax, Math.max(ay, az));
        if (m <= core) return face;
        return m == ax ? (x > 0 ? Direction.EAST : Direction.WEST) : m == ay ? (y > 0 ? Direction.UP : Direction.DOWN) : (z > 0 ? Direction.SOUTH : Direction.NORTH);
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new ItemPipeBlockEntity(pos, state); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return l.isClientSide ? null : createTickerHelper(t, Registry.ITEM_PIPE_BE.get(), ItemPipeBlockEntity::serverTick);
    }
    /** The pipe end nearest a click, or null when the pipe has no ends. */
    public static Direction nearestEnd(BlockState s, BlockPos p, Vec3 hit) {
        Direction best = null; double near = Double.MAX_VALUE;
        for (Direction d : Direction.values()) {
            if (!link(s, d).end()) continue;
            double k = hit.distanceToSqr(Vec3.atCenterOf(p).add(d.getStepX() * 0.5, d.getStepY() * 0.5, d.getStepZ() * 0.5));
            if (k < near) { near = k; best = d; }
        }
        return best;
    }
    /** Item Filters (owner, 20 Dec): clip one onto the nearest end, then right-click it with items to set it. No screen. */
    @Override public net.minecraft.world.InteractionResult use(BlockState s, Level l, BlockPos p, net.minecraft.world.entity.player.Player player,
                                                                net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) {
        var held = player.getItemInHand(hand);
        if (hand != net.minecraft.world.InteractionHand.MAIN_HAND || held.is(Registry.ARTIFICERS_WRENCH.get()) || !(l.getBlockEntity(p) instanceof ItemPipeBlockEntity be)) return net.minecraft.world.InteractionResult.PASS;
        var up = upgrade(s, l, p, player, hand, tier, t -> Registry.ITEM_PIPES.get(t.ordinal()).get());
        if (up != net.minecraft.world.InteractionResult.PASS) return up;
        Direction d = nearestEnd(s, p, hit.getLocation());
        if (d == null) return net.minecraft.world.InteractionResult.PASS;
        var f = be.filter(d);
        if (f == null) {
            if (!held.is(Registry.ITEM_FILTER.get())) return net.minecraft.world.InteractionResult.PASS;
            if (!l.isClientSide) { be.setFilter(d, new com.aof.industry.filter.ItemFilter()); com.aof.industry.filter.FilterUse.clipOn(l, p, player, held); }
            return net.minecraft.world.InteractionResult.sidedSuccess(l.isClientSide);
        }
        if (held.isEmpty() && !player.isShiftKeyDown()) return net.minecraft.world.InteractionResult.PASS;
        if (!l.isClientSide) {
            var done = com.aof.industry.filter.FilterUse.click(f, player, held);
            if (done == com.aof.industry.filter.FilterUse.Done.TAKEN_OFF) { be.setFilter(d, null); com.aof.industry.filter.FilterUse.giveBack(player); } else be.filterChanged();
            com.aof.industry.filter.FilterUse.sound(l, p, done);
        }
        return net.minecraft.world.InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override public void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moving) {
        if (now.getBlock() instanceof ItemPipeBlock) return;                     // an upgraded pipe keeps its settings and what it carries
        if (!s.is(now.getBlock()) && l.getBlockEntity(p) instanceof ItemPipeBlockEntity be) be.spill();
        super.onRemove(s, l, p, now, moving);
    }
}
