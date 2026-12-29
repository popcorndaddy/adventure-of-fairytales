package com.aof.mysticalbees.garden;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Garden Post: three blocks tall, with three arms on its top piece, each with a hook: the front one for a growth
 * charm, the left one for a Thriving charm and the right one for a harvest charm (owner, 27 Dec). The charms are held
 * by the block entity on the bottom piece and help everything within 7x7 of the post (see CrossRules.reaches and Charms).
 */
public class GardenPostBlock extends Block implements EntityBlock {
    public enum Part implements StringRepresentable {
        BOTTOM, MIDDLE, TOP;
        @Override public String getSerializedName() { return name().toLowerCase(); }
    }

    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    private static final VoxelShape POST = Block.box(6, 0, 6, 10, 16, 10);
    private static final VoxelShape BOTTOM = Shapes.or(POST, Block.box(5, 0, 5, 11, 2, 11));
    private static final VoxelShape TOP_POST = Shapes.or(Block.box(6, 0, 6, 10, 10, 10), Block.box(5, 10, 5, 11, 11, 11), Block.box(7, 11, 7, 9, 13, 9));
    /** The top piece per facing: the post, its cap and finial, and its three arms with their hooks (front, and the
     *  two sides; the back is bare). */
    private static final java.util.Map<Direction, VoxelShape> TOP = new java.util.EnumMap<>(Direction.class);
    private static final java.util.Map<Direction, VoxelShape> ARM = java.util.Map.of(
            Direction.NORTH, Block.box(7, 4, 0, 9, 9, 6), Direction.SOUTH, Block.box(7, 4, 10, 9, 9, 16),
            Direction.WEST, Block.box(0, 4, 7, 6, 9, 9), Direction.EAST, Block.box(10, 4, 7, 16, 9, 9));
    static {
        for (Direction d : Direction.Plane.HORIZONTAL)
            TOP.put(d, Shapes.or(TOP_POST, ARM.get(d), ARM.get(d.getClockWise()), ARM.get(d.getCounterClockWise())));
    }

    /** Which way each slot's arm points: growth to the front, Thriving clockwise of it, harvest the other side. */
    public static Direction armFor(Direction facing, com.aof.mysticalbees.garden.Charms.Slot slot) {
        return switch (slot) {
            case GROWTH -> facing;
            case THRIVING -> facing.getClockWise();
            case HARVEST -> facing.getCounterClockWise();
        };
    }

    public GardenPostBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD)
                .noOcclusion().pushReaction(PushReaction.BLOCK));
        registerDefaultState(stateDefinition.any().setValue(PART, Part.BOTTOM).setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(PART, FACING); }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) {
        return switch (s.getValue(PART)) {
            case BOTTOM -> BOTTOM;
            case MIDDLE -> POST;
            case TOP -> TOP.get(s.getValue(FACING));
        };
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockPos pos = ctx.getClickedPos();
        Level level = ctx.getLevel();
        if (pos.getY() >= level.getMaxBuildHeight() - 2) return null;
        if (!level.getBlockState(pos.above()).canBeReplaced(ctx) || !level.getBlockState(pos.above(2)).canBeReplaced(ctx)) return null;
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }

    @Override
    public BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(PART, Part.MIDDLE), 3);
        level.setBlock(pos.above(2), state.setValue(PART, Part.TOP), 3);
    }

    /** Only the bottom piece has a block entity; it holds the charm. */
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(PART) == Part.BOTTOM ? new GardenPostBlockEntity(pos, state) : null;
    }

    /** The bottom piece of the post that {@code pos} belongs to. */
    public static BlockPos bottom(BlockPos pos, BlockState state) {
        return pos.below(state.getValue(PART).ordinal());
    }

    /** Use with a charm hangs it on its hook (one of each slot); use with an empty hand takes the newest back. Not sneak-only:
     *  vanilla skips a block's use when a sneaking player holds anything in either hand, a shield included. */
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        boolean takeBack = hand == InteractionHand.MAIN_HAND && held.isEmpty();
        if (!takeBack && !Charms.isCharm(held)) return InteractionResult.PASS;
        if (!(level.getBlockEntity(bottom(pos, state)) instanceof GardenPostBlockEntity post)) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (takeBack) {
            ItemStack charm = post.takeCharm();
            if (charm.isEmpty()) return InteractionResult.PASS;
            // beside the hand, not into it: a charm landing in the empty hand would be hung straight back by the next click
            var inv = player.getInventory();
            int slot = inv.getSlotWithRemainingSpace(charm);
            for (int i = 0; slot < 0 && i < inv.items.size(); i++) if (i != inv.selected && inv.items.get(i).isEmpty()) { inv.setItem(i, charm.copy()); charm.setCount(0); break; }
            if (!charm.isEmpty() && !inv.add(charm)) player.drop(charm, false);
            level.playSound(null, pos, net.minecraft.sounds.SoundEvents.ITEM_FRAME_REMOVE_ITEM, net.minecraft.sounds.SoundSource.BLOCKS, 1.0f, 1.0f);
            return InteractionResult.CONSUME;
        }
        if (!post.canHang(held)) return InteractionResult.FAIL;   // one charm per hook; take the old one off first
        post.setCharm(held.copyWithCount(1));
        if (!player.getAbilities().instabuild) held.shrink(1);
        level.playSound(null, pos, net.minecraft.sounds.SoundEvents.ITEM_FRAME_ADD_ITEM, net.minecraft.sounds.SoundSource.BLOCKS, 1.0f, 1.0f);
        return InteractionResult.CONSUME;
    }

    /** Breaking the post drops its charms too. */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && state.getValue(PART) == Part.BOTTOM
                && level.getBlockEntity(pos) instanceof GardenPostBlockEntity post) {
            for (ItemStack charm = post.takeCharm(); !charm.isEmpty(); charm = post.takeCharm())
                Block.popResource(level, pos.above(2), charm);
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
        Part part = state.getValue(PART);
        if (dir == Direction.UP && part != Part.TOP) {
            Part want = part == Part.BOTTOM ? Part.MIDDLE : Part.TOP;
            if (!other.is(this) || other.getValue(PART) != want) return Blocks.AIR.defaultBlockState();
        }
        if (dir == Direction.DOWN && part != Part.BOTTOM) {
            Part want = part == Part.TOP ? Part.MIDDLE : Part.BOTTOM;
            if (!other.is(this) || other.getValue(PART) != want) return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, dir, other, level, pos, otherPos);
    }

    /** Breaking any piece breaks the bottom, which is the only piece that drops the post. */
    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        Part part = state.getValue(PART);
        if (!level.isClientSide && part != Part.BOTTOM) {
            BlockPos bottom = pos.below(part.ordinal());
            BlockState b = level.getBlockState(bottom);
            if (b.is(this) && b.getValue(PART) == Part.BOTTOM) {
                level.destroyBlock(bottom, !player.isCreative(), player);
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }
}
