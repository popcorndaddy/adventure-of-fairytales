package com.aof.industry.conveyor;

import static com.aof.industry.conveyor.BeltPath.*;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Conveyor Belt (Ch 7; owner, 20 Dec): one block that runs for free and shapes itself (ConveyorRules). It runs the way you face as
 * you place it. Placed on top of another belt it stands upright; sneak to lay it flat there instead. It carries items everywhere,
 * and mobs and players where it's level or sloped (never straight up); sneaking keeps you where you are.
 */
public class ConveyorBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    /** See {@link BeltPath}. */
    public static final IntegerProperty SHAPE = IntegerProperty.create("shape", 0, SHAPES - 1);
    public static final BooleanProperty FEET = BooleanProperty.create("feet");
    private static final VoxelShape[] BOX = new VoxelShape[SHAPES * 4];

    public ConveyorBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(SHAPE, 0).setValue(FEET, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, SHAPE, FEET); }

    // ---- placing ----
    /**
     * Owner, 20 Dec: lines must be easy to build in any shape, without facing the right way. A new belt follows the line it touches:
     * in front of a belt's end it carries straight on; beside the end of a line it turns that end towards itself (so corners and S
     * bends come from placing belts one after another); beside the middle of a line it branches off (a Y); behind the start of a line
     * it feeds it. With nothing to follow it runs the way you face. On top of a line's end it stands up; sneak to lay it flat there.
     */
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        Level l = c.getLevel(); BlockPos p = c.getClickedPos(); BlockState s = defaultBlockState().setValue(FACING, c.getHorizontalDirection());
        BlockPos down = p.below(); BlockState under = l.getBlockState(down);
        if (under.is(this) && !c.isSecondaryUseActive() && (climb(under.getValue(SHAPE)) != 0 || ConveyorRules.exits(l, down).isEmpty() && !ConveyorRules.slopesUpTo(l, down)))
            return s.setValue(FACING, under.getValue(FACING)).setValue(SHAPE, climb(under.getValue(SHAPE)) < 0 ? DROP : HEAD);
        Direction f = plan(l, p);
        return f == null ? s : s.setValue(FACING, f);
    }
    /** Which way a belt placed here should run to follow the belts beside it, or null if there's nothing to follow. */
    static Direction plan(Level l, BlockPos p) {
        Direction[] h = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        for (Direction d : h) { BlockPos n = p.relative(d); if (ConveyorRules.belt(l, n) && l.getBlockState(n).getValue(FACING) == d.getOpposite() && climb(l.getBlockState(n).getValue(SHAPE)) >= 0 && ConveyorRules.levelEnd(l, n)) return d.getOpposite(); }      // fed: carry on
        for (Direction d : h) { BlockPos n = p.relative(d); if (ConveyorRules.belt(l, n) && l.getBlockState(n).getValue(FACING) == d && climb(l.getBlockState(n).getValue(SHAPE)) == 0 && ConveyorRules.startsHere(l, n)) return d; }   // behind a line's start: feed it
        for (Direction d : h) if (turnable(l, p.relative(d), d)) return d.getOpposite();                                       // the end of a line beside: it will turn to us
        for (Direction d : h) { BlockPos n = p.relative(d); if (ConveyorRules.belt(l, n) && climb(l.getBlockState(n).getValue(SHAPE)) == 0 && l.getBlockState(n).getValue(FACING).getAxis() != d.getAxis()) return d.getOpposite(); }   // the side of a line: branch off
        return null;
    }
    /** A level belt at {@code n} (on side {@code d} of the new one) whose line ends there with nothing ahead of it. */
    private static boolean turnable(Level l, BlockPos n, Direction d) {
        if (!ConveyorRules.belt(l, n)) return false;
        BlockState s = l.getBlockState(n); Direction f = s.getValue(FACING);
        if (climb(s.getValue(SHAPE)) != 0 || f.getAxis() == d.getAxis() || !ConveyorRules.exits(l, n).isEmpty() || !flat(s.getValue(SHAPE))) return false;
        BlockPos ahead = n.relative(f);
        return l.getBlockState(ahead).canBeReplaced() || ConveyorRules.belt(l, ahead);
    }
    @Override public void setPlacedBy(Level l, BlockPos p, BlockState s, net.minecraft.world.entity.LivingEntity who, ItemStack stack) {
        super.setPlacedBy(l, p, s, who, stack);
        if (l.isClientSide || climb(s.getValue(SHAPE)) != 0) return;
        for (Direction d : new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) if (ConveyorRules.belt(l, p.relative(d)) && l.getBlockState(p.relative(d)).getValue(FACING) == d.getOpposite()) return;
        Direction away = s.getValue(FACING), from = away.getOpposite(); BlockPos n = p.relative(from);
        if (turnable(l, n, from)) { l.setBlock(n, l.getBlockState(n).setValue(FACING, away), 2 | 16); ConveyorRules.refresh(l, n); ConveyorRules.refresh(l, p); }
    }
    @Override public void onPlace(BlockState s, Level l, BlockPos p, BlockState was, boolean moving) { if (!l.isClientSide && !was.is(this)) ConveyorRules.refresh(l, p); }
    @Override public void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moving) {
        if (s.is(now.getBlock())) return;
        if (l.getBlockEntity(p) instanceof ConveyorBlockEntity be) be.spill();
        super.onRemove(s, l, p, now, moving);
        if (!l.isClientSide) ConveyorRules.refresh(l, p);
    }
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) {
        if (l instanceof Level v && !v.isClientSide && (d == Direction.DOWN || d == Direction.UP)) v.scheduleTick(p, this, 1);      // feet, and head room for a slope
        return s;
    }
    @Override public void tick(BlockState s, net.minecraft.server.level.ServerLevel l, BlockPos p, net.minecraft.util.RandomSource r) { ConveyorRules.refresh(l, p); }
    /** The wrench (owner, 20 Dec: "a way to swap which direction they run"): the whole line runs the other way, ups become downs. */
    public static void wrench(Level l, BlockPos start) {
        java.util.Set<BlockPos> line = new java.util.LinkedHashSet<>(); java.util.ArrayDeque<BlockPos> q = new java.util.ArrayDeque<>();
        q.add(start); line.add(start);
        while (!q.isEmpty() && line.size() < 512) {
            BlockPos p = q.poll(); java.util.List<BlockPos> next = new java.util.ArrayList<>();
            for (var e : ConveyorRules.exits(l, p)) next.add(e.pos());
            for (int k = BACK; k <= RIGHT; k++) { BlockPos f = ConveyorRules.feeder(l, p, k); if (f != null) next.add(f); }
            for (BlockPos v : new BlockPos[]{p.above(), p.below()}) if (ConveyorRules.belt(l, v) && (climb(l.getBlockState(v).getValue(SHAPE)) != 0 || climb(l.getBlockState(p).getValue(SHAPE)) != 0)) next.add(v);
            for (BlockPos n : next) if (ConveyorRules.belt(l, n) && line.add(n.immutable())) q.add(n.immutable());
        }
        java.util.Map<BlockPos, BlockState> now = new java.util.HashMap<>();
        for (BlockPos p : line) {
            BlockState s = l.getBlockState(p); int c = climb(s.getValue(SHAPE)); Direction f = s.getValue(FACING), to = f.getOpposite();
            if (c == 0) for (int k = BACK; k <= RIGHT; k++) { BlockPos from = ConveyorRules.feeder(l, p, k); if (from != null && from.getY() <= p.getY() + 1) { Direction d = Direction.getNearest(from.getX() - p.getX(), 0, from.getZ() - p.getZ()); if (d.getAxis().isHorizontal() && !from.equals(p.below())) { to = d; break; } } }
            now.put(p, s.setValue(FACING, to).setValue(SHAPE, c > 0 ? DROP : c < 0 ? HEAD : 0));
        }
        for (var e : now.entrySet()) { l.setBlock(e.getKey(), e.getValue(), 2 | 16); if (l.getBlockEntity(e.getKey()) instanceof ConveyorBlockEntity be) be.turnedRound(); }
        for (BlockPos p : line) ConveyorRules.refresh(l, p);
    }
    @Override public BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override public BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }

    // ---- by hand ----
    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND || held.is(asItem()) || !(l.getBlockEntity(p) instanceof ConveyorBlockEntity be)) return InteractionResult.PASS;
        if (held.is(Registry.ITEM_FILTER.get()) && be.filter() == null) {                 // clip a filter on at the belt's start
            if (!flat(s.getValue(SHAPE))) { if (!l.isClientSide) player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.aof_industry.filter.flat"), true); return InteractionResult.sidedSuccess(l.isClientSide); }
            if (!l.isClientSide) { be.setFilter(new com.aof.industry.filter.ItemFilter()); com.aof.industry.filter.FilterUse.clipOn(l, p, player, held); }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        if (be.filter() != null && onGate(be, hit.getLocation()) && (!held.isEmpty() || player.isShiftKeyDown())) {
            if (!l.isClientSide) {
                var done = com.aof.industry.filter.FilterUse.click(be.filter(), player, held);
                if (done == com.aof.industry.filter.FilterUse.Done.TAKEN_OFF) { be.setFilter(null); com.aof.industry.filter.FilterUse.giveBack(player); } else be.filterChanged();
                com.aof.industry.filter.FilterUse.sound(l, p, done);
            }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        if (held.isEmpty()) {
            if (be.rides().isEmpty()) return InteractionResult.PASS;
            if (!l.isClientSide) { player.getInventory().placeItemBackInInventory(be.take(be.nearest(hit.getLocation()))); l.playSound(null, p, net.minecraft.sounds.SoundEvents.ITEM_PICKUP, net.minecraft.sounds.SoundSource.BLOCKS, 0.2f, 1.4f); }
        } else if (!l.isClientSide && be.put(held.copy(), false)) { if (!player.getAbilities().instabuild) player.setItemInHand(hand, ItemStack.EMPTY); }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    // ---- riding ----
    /** A pixel a tick, like the items. The ground slows a rider to 0.546 of its speed right after each push. */
    private static final double PUSH = 1 / 16.0 * (1 - 0.546) / 0.546;
    @Override public void stepOn(Level l, BlockPos p, BlockState s, Entity e) { carry(p, s, e); super.stepOn(l, p, s, e); }
    @Override public void entityInside(BlockState s, Level l, BlockPos p, Entity e) {
        if (!l.isClientSide && e instanceof ItemEntity item && item.isAlive() && !item.hasPickUpDelay() && l.getBlockEntity(p) instanceof ConveyorBlockEntity be && be.put(item.getItem().copy(), false)) item.discard();
    }
    /** Push whoever stands on it along. An upright belt is a wall: nobody rides up or down it. */
    private static void carry(BlockPos p, BlockState s, Entity e) {
        if (!ServerConfig.CONVEYOR_RIDERS.get() || e.isShiftKeyDown() || e.isPassenger() || e instanceof Player q && q.getAbilities().flying) return;
        int k = s.getValue(SHAPE); if (k == RISE || k == FALL || e instanceof ItemEntity) return;
        Direction f = s.getValue(FACING); Vec3 v = e.getDeltaMovement();
        double[] at = local(f, (e.getX() - p.getX()) * 16, (e.getZ() - p.getZ()) * 16);
        BeltPath path = of(k, firstIn(k), firstOut(k)); double[] t = path.at(path.nearest(at[0], (e.getY() - p.getY()) * 16, at[1])).t();
        double[] w = world(f, t[0], t[2]);
        e.setDeltaMovement(v.x + w[0] * PUSH, v.y, v.z + w[1] * PUSH); e.hasImpulse = true;
    }
    /** A spot in the block, in pixels, as a belt running south would see it; and a direction back again. */
    static double[] local(Direction f, double x, double z) { return switch (f) { case WEST -> new double[]{z, 16 - x}; case NORTH -> new double[]{16 - x, 16 - z}; case EAST -> new double[]{16 - z, x}; default -> new double[]{x, z}; }; }
    static double[] world(Direction f, double x, double z) { return switch (f) { case WEST -> new double[]{-z, x}; case NORTH -> new double[]{-x, -z}; case EAST -> new double[]{z, -x}; default -> new double[]{x, z}; }; }

    // ---- what you bump into ----
    private static VoxelShape box(Direction f, double x0, double y0, double z0, double x1, double y1, double z1) {
        double[] a = world(f, x0 - 8, z0 - 8), b = world(f, x1 - 8, z1 - 8);
        return Block.box(Math.min(a[0], b[0]) + 8, y0, Math.min(a[1], b[1]) + 8, Math.max(a[0], b[0]) + 8, y1, Math.max(a[1], b[1]) + 8);
    }
    private static VoxelShape shape(int k, Direction f) {
        if (flat(k)) return Block.box(0, 0, 0, 16, 6, 16);
        if (slopeUp(k) || slopeDown(k)) {
            VoxelShape v = Shapes.empty();
            for (int i = 0; i < 4; i++) { double h = 8 + 4 * (slopeUp(k) ? i : 3 - i); v = Shapes.or(v, box(f, 0, Math.max(0, h - 8), i * 4, 16, h, i * 4 + 4)); }
            return v;
        }
        return switch (k) {
            case FOOT -> Shapes.or(box(f, 0, 0, 0, 16, 6, 11), box(f, 0, 6, 8, 16, 16, 11));
            case RISE -> box(f, 0, 0, 8, 16, 16, 11);
            case HEAD -> box(f, 0, 0, 8, 16, 6, 16);
            case DROP -> box(f, 0, 0, 0, 16, 6, 8);
            case FALL -> box(f, 0, 0, 5, 16, 16, 8);
            default -> Shapes.or(box(f, 0, 0, 5, 16, 6, 16), box(f, 0, 6, 5, 16, 16, 8));
        };
    }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        int i = s.getValue(SHAPE) * 4 + s.getValue(FACING).get2DDataValue();
        VoxelShape b = BOX[i] == null ? BOX[i] = shape(s.getValue(SHAPE), s.getValue(FACING)) : BOX[i];
        return l.getBlockEntity(p) instanceof ConveyorBlockEntity be && be.filter() != null ? Shapes.or(b, GATE[be.gateSide().get2DDataValue()]) : b;
    }
    @Override public VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        int i = s.getValue(SHAPE) * 4 + s.getValue(FACING).get2DDataValue();
        return BOX[i] == null ? BOX[i] = shape(s.getValue(SHAPE), s.getValue(FACING)) : BOX[i];
    }
    /** The filter's gate, standing over the edge items come in by (south, west, north, east). */
    private static final VoxelShape[] GATE = {Block.box(0, 6, 13, 16, 16, 16), Block.box(0, 6, 0, 3, 16, 16), Block.box(0, 6, 0, 16, 16, 3), Block.box(13, 6, 0, 16, 16, 16)};
    /** Whether a click at {@code hit} is on the gate: near the edge it stands over, or up among its posts. */
    static boolean onGate(ConveyorBlockEntity be, Vec3 hit) {
        Direction d = be.gateSide(); Vec3 c = Vec3.atCenterOf(be.getBlockPos());
        double toEdge = 0.5 - ((hit.x - c.x) * d.getStepX() + (hit.z - c.z) * d.getStepZ());
        return toEdge < 0.25 || hit.y - be.getBlockPos().getY() > 0.55;
    }
    /** A slope reaches into the block above, like a fence: without this nobody on its upper half would count as standing on it. */
    @Override public boolean collisionExtendsVertically(BlockState s, BlockGetter l, BlockPos p, Entity e) { return slopeUp(s.getValue(SHAPE)) || slopeDown(s.getValue(SHAPE)); }
    @Override public VoxelShape getOcclusionShape(BlockState s, BlockGetter l, BlockPos p) { return Shapes.empty(); }
    @Override public boolean isPathfindable(BlockState s, BlockGetter l, BlockPos p, net.minecraft.world.level.pathfinder.PathComputationType t) { return false; }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new ConveyorBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return createTickerHelper(t, Registry.CONVEYOR_BE.get(), ConveyorBlockEntity::tick); }
}
