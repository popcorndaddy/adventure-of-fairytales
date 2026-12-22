package com.aof.mysticalbees.swarm;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A wild swarm (owner, 22 Dec: "Keep, deeper form"): a wax comb clump hanging under a tree's leaves with bees crawling
 * on it (SwarmRenderer). Right-click with an empty Productive Bees bee cage to take one bee; an empty hive within 4
 * blocks takes in the rest. Breaking it lets the bees out, angry at whoever broke it. It never drops itself.
 */
public class SwarmBlock extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = box(2.5, 0, 2.5, 13.5, 16, 13.5);

    public SwarmBlock() {
        super(Properties.of().mapColor(MapColor.COLOR_YELLOW).strength(0.3F).sound(SoundType.HONEY_BLOCK).noOcclusion().noLootTable());
    }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return SHAPE; }

    @Override
    public RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new SwarmBlockEntity(pos, state); }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != Swarms.SWARM_BE.get() ? null
                : (l, p, s, be) -> SwarmBlockEntity.tick(l, p, s, (SwarmBlockEntity) be);
    }

    /** Hangs from leaves only. */
    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level.getBlockState(pos.above()).is(BlockTags.LEAVES);
    }

    @Override
    public BlockState updateShape(BlockState state, Direction dir, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
        if (dir == Direction.UP && !other.is(BlockTags.LEAVES) && level instanceof net.minecraft.server.level.ServerLevel sl
                && sl.getBlockEntity(pos) instanceof SwarmBlockEntity s) {
            s.end(sl, null);
            return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, dir, other, level, pos, otherPos);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof SwarmBlockEntity s)) return InteractionResult.PASS;
        if (!Swarms.emptyCage(player.getItemInHand(hand))) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        return s.cage(player, hand) ? InteractionResult.CONSUME : InteractionResult.PASS;
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (level instanceof net.minecraft.server.level.ServerLevel sl && level.getBlockEntity(pos) instanceof SwarmBlockEntity s)
            s.end(sl, player);
        super.playerWillDestroy(level, pos, state, player);
    }

    /** However the block goes (an explosion, /setblock, another mod), the saved list forgets it. */
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level instanceof net.minecraft.server.level.ServerLevel sl) SwarmData.get(sl).gone(pos);
        super.onRemove(state, level, pos, newState, moving);
    }

    /** The buzz of a swarm, now and then. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource r) {
        if (r.nextInt(6) == 0)
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, SoundEvents.BEEHIVE_WORK, SoundSource.BLOCKS, 0.6F, 1.0F, false);
    }
}
