package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Honey Tap: a wooden spigot you fix to the side of a hive, a bee nest or a honey block. Hold a glass bottle to it
 * and turn it, and it glugs out a bottle of honey from a full hive without opening it, so the bees stay calm. Turn it
 * open with an empty hand and it keeps dripping: each time the hive fills, the honey runs down into a Honey Pot set
 * under the spout. FACING is the way the spout points, away from the block it is fixed to.
 */
public class HoneyTapBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    /** The spout's shape for each facing: a 4x6x5 body against the wall. */
    static final VoxelShape N = box(5, 4, 9, 11, 11, 16), S = box(5, 4, 0, 11, 11, 7), E = box(0, 4, 5, 7, 11, 11), W = box(9, 4, 5, 16, 11, 11);

    public HoneyTapBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OPEN, false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, OPEN); }

    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return switch (s.getValue(FACING)) { case SOUTH -> S; case EAST -> E; case WEST -> W; default -> N; };
    }

    public static BlockPos behind(BlockState s, BlockPos pos) { return pos.relative(s.getValue(FACING).getOpposite()); }

    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Direction face = ctx.getClickedFace();
        if (face.getAxis().isHorizontal()) {
            BlockState s = defaultBlockState().setValue(FACING, face);
            return canSurvive(s, ctx.getLevel(), ctx.getClickedPos()) ? s : null;
        }
        for (Direction d : ctx.getNearestLookingDirections()) {
            if (!d.getAxis().isHorizontal()) continue;
            BlockState s = defaultBlockState().setValue(FACING, d.getOpposite());
            if (canSurvive(s, ctx.getLevel(), ctx.getClickedPos())) return s;
        }
        return null;
    }

    @Override public boolean canSurvive(BlockState s, LevelReader level, BlockPos pos) {
        BlockPos back = behind(s, pos);
        BlockState b = level.getBlockState(back);
        return HoneySource.any(b) || b.isFaceSturdy(level, back, s.getValue(FACING));
    }

    @Override public BlockState updateShape(BlockState s, Direction d, BlockState o, LevelAccessor l, BlockPos p, BlockPos op) {
        return d == s.getValue(FACING).getOpposite() && !canSurvive(s, l, p) ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : s;
    }

    @Override public InteractionResult use(BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (!(level.getBlockEntity(pos) instanceof HoneyTapBlockEntity tap)) return InteractionResult.PASS;
        if (held.is(Items.GLASS_BOTTLE)) {
            if (level.isClientSide) return InteractionResult.SUCCESS;
            int d = HoneySource.take(level, behind(s, pos), tap.drained);
            tap.pour();
            if (d < 0) {   // nothing to give: the handle turns and the spout only coughs
                level.playSound(null, pos, SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundSource.BLOCKS, 0.6f, 0.7f);
                return InteractionResult.CONSUME;
            }
            tap.drained = d;
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.HONEY_BOTTLE)));
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1f, 0.8f);
            level.playSound(null, pos, SoundEvents.HONEY_DRINK, SoundSource.BLOCKS, 0.5f, 0.6f);   // the slow glug
            level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
            return InteractionResult.CONSUME;
        }
        if (!held.isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide) {
            level.setBlock(pos, s.cycle(OPEN), 3);
            level.playSound(null, pos, SoundEvents.WOODEN_TRAPDOOR_OPEN, SoundSource.BLOCKS, 0.5f, s.getValue(OPEN) ? 1.3f : 1.6f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Honey dripping from the spout while it is open and the hive behind it is full, and a stream while it pours. */
    @Override public void animateTick(BlockState s, Level level, BlockPos pos, RandomSource r) {
        boolean full = HoneySource.ready(level.getBlockState(behind(s, pos)));
        if (!full || (!s.getValue(OPEN) && r.nextInt(6) != 0)) return;   // open: a steady drip; shut: now and then a bead
        Direction f = s.getValue(FACING);
        double x = pos.getX() + 0.5 + f.getStepX() * 0.12, z = pos.getZ() + 0.5 + f.getStepZ() * 0.12;
        level.addParticle(s.getValue(OPEN) ? ParticleTypes.FALLING_HONEY : ParticleTypes.DRIPPING_HONEY, x, pos.getY() + 0.22, z, 0, 0, 0);
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState s) { return new HoneyTapBlockEntity(pos, s); }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState s, BlockEntityType<T> type) {
        return level.isClientSide || type != Work.TAP_BE.get() ? null
                : (l, p, st, be) -> ((HoneyTapBlockEntity) be).serverTick((ServerLevel) l, p, st);
    }
}
