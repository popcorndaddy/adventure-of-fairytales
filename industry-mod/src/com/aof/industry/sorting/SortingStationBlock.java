package com.aof.industry.sorting;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Sorting Station (owner, 21 Dec): 2 long, 1 deep, 2 tall, placed whole like a bed. FACING is its front (the glass column
 * with the backpack sign). PART = across * 2 + up: across 0 is the pillar at the model's x = 0 end (on your right as you face
 * the glass), 1 the other; up 0..1. The bottom of pillar 0 (PART 0) holds the block entity and draws the whole still model.
 * Breaking any part takes the whole thing down, spills what it holds, and gives the item back once.
 */
public class SortingStationBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty PART = IntegerProperty.create("part", 0, 3);
    public static final int CONTROLLER = 0;
    private static final VoxelShape[][] SHAPES = new VoxelShape[4][4];

    public SortingStationBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, CONTROLLER)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, PART); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }

    /** The model's +x. */
    public static Direction right(Direction front) { return front.getClockWise(); }
    public static BlockPos partPos(BlockPos controller, Direction front, int part) { return controller.relative(right(front), part / 2).above(part % 2); }
    public static BlockPos controller(BlockPos pos, BlockState s) { int part = s.getValue(PART); return pos.relative(right(s.getValue(FACING)), -(part / 2)).below(part % 2); }

    /** Whether {@code face} of this part is one of the pillar faces items leave by: a bottom part's outer end, front or back. */
    public static boolean exportFace(BlockState s, Direction face) {
        int part = s.getValue(PART);
        if (part % 2 != 0) return false;
        Direction front = s.getValue(FACING), r = right(front);
        return face == (part / 2 == 0 ? r.getOpposite() : r) || face == front || face == front.getOpposite();
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        Direction front = c.getHorizontalDirection().getOpposite();
        BlockPos at = c.getClickedPos(); Level l = c.getLevel();
        for (int part = 1; part < 4; part++) {
            BlockPos p = partPos(at, front, part);
            if (!l.getBlockState(p).canBeReplaced(c) || !l.getWorldBorder().isWithinBounds(p) || p.getY() >= l.getMaxBuildHeight()) return null;
        }
        return defaultBlockState().setValue(FACING, front).setValue(PART, CONTROLLER);
    }
    @Override public void setPlacedBy(Level l, BlockPos pos, BlockState s, LivingEntity who, ItemStack stack) {
        if (l.isClientSide) return;
        for (int part = 1; part < 4; part++) l.setBlock(partPos(pos, s.getValue(FACING), part), s.setValue(PART, part), 3);
    }

    private static final ThreadLocal<Boolean> clearing = ThreadLocal.withInitial(() -> false);
    private static final ThreadLocal<Boolean> broken = ThreadLocal.withInitial(() -> false);
    @Override public void onRemove(BlockState s, Level l, BlockPos pos, BlockState now, boolean moving) {
        if (!s.is(now.getBlock()) && !l.isClientSide && !clearing.get()) {
            BlockPos c = controller(pos, s);
            if (l.getBlockEntity(c) instanceof SortingStationBlockEntity be) be.spill();
            clearing.set(true);
            try {
                for (int part = 0; part < 4; part++) {
                    BlockPos p = partPos(c, s.getValue(FACING), part);
                    BlockState o = l.getBlockState(p);
                    if (!p.equals(pos) && o.is(this) && o.getValue(PART) == part) l.setBlock(p, Blocks.AIR.defaultBlockState(), 35);
                }
            } finally { clearing.set(false); }
            if (!broken.get()) popResource(l, c, new ItemStack(this));
        }
        super.onRemove(s, l, pos, now, moving);
    }
    @Override public void playerWillDestroy(Level l, BlockPos pos, BlockState s, Player p) { broken.set(p.getAbilities().instabuild); super.playerWillDestroy(l, pos, s, p); }
    @Override public void playerDestroy(Level l, Player p, BlockPos pos, BlockState s, BlockEntity be, ItemStack tool) { super.playerDestroy(l, p, pos, s, be, tool); broken.set(false); }
    @Override public boolean canSurvive(BlockState s, LevelReader l, BlockPos pos) { return true; }

    /** A backpack in hand hangs on the front glass and empties into it bit by bit (owner, 26 Dec); right-clicking the glass with
     *  an empty hand takes it back; anything else opens its screen. Your own inventory is never touched. */
    @Override public InteractionResult use(BlockState s, Level l, BlockPos pos, Player p, InteractionHand hand, BlockHitResult hit) {
        if (p.getItemInHand(hand).is(Registry.ARTIFICERS_WRENCH.get())) return InteractionResult.PASS;
        if (!(l.getBlockEntity(controller(pos, s)) instanceof SortingStationBlockEntity be)) return InteractionResult.PASS;
        ItemStack held = p.getItemInHand(hand);
        if (SortingStationBlockEntity.isBackpack(held)) {
            if (!l.isClientSide) {
                if (be.hang(held)) {
                    l.playSound(null, pos, net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER, net.minecraft.sounds.SoundSource.BLOCKS, 0.8f, 1f);
                    p.displayClientMessage(Component.translatable("message.aof_industry.sorting_station.hung"), true);
                } else p.displayClientMessage(Component.translatable("message.aof_industry.sorting_station.one_pack"), true);
            }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        if (held.isEmpty() && !be.pack().isEmpty() && hit.getDirection() == s.getValue(FACING)) {
            if (!l.isClientSide) { p.setItemInHand(hand, be.unhang()); l.playSound(null, pos, net.minecraft.sounds.SoundEvents.ARMOR_EQUIP_LEATHER, net.minecraft.sounds.SoundSource.BLOCKS, 0.8f, 1.2f); }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        if (!l.isClientSide && p instanceof ServerPlayer sp) be.open(sp);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return s.getValue(PART) == CONTROLLER ? new SortingStationBlockEntity(p, s) : null; }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return s.getValue(PART) != CONTROLLER || l.isClientSide ? null : createTickerHelper(t, Registry.SORTING_STATION_BE.get(), SortingStationBlockEntity::serverTick);
    }

    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos pos, CollisionContext c) {
        int part = s.getValue(PART), f = s.getValue(FACING).get2DDataValue();
        if (SHAPES[part][f] == null) SHAPES[part][f] = turn(part % 2 == 0 ? new double[]{0, 0, 0, 16, 16, 16} : new double[]{0, 0, 2, 16, 14, 14}, s.getValue(FACING));
        return SHAPES[part][f];
    }
    private static VoxelShape turn(double[] b, Direction front) {
        double x0 = b[0], z0 = b[2], x1 = b[3], z1 = b[5];
        double[] r = switch (front) {
            case SOUTH -> new double[]{16 - x1, 16 - z1, 16 - x0, 16 - z0};
            case EAST -> new double[]{16 - z1, x0, 16 - z0, x1};
            case WEST -> new double[]{z0, 16 - x1, z1, 16 - x0};
            default -> new double[]{x0, z0, x1, z1};
        };
        return Block.box(r[0], b[1], r[1], r[2], b[4], r[3]);
    }
    @Override public BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override public BlockState mirror(BlockState s, Mirror m) { return s; }
    @Override public boolean hasAnalogOutputSignal(BlockState s) { return s.getValue(PART) == CONTROLLER; }
    @Override public int getAnalogOutputSignal(BlockState s, Level l, BlockPos pos) {
        return net.minecraft.world.inventory.AbstractContainerMenu.getRedstoneSignalFromBlockEntity(l.getBlockEntity(pos));
    }
}
