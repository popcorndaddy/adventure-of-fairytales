package com.aof.mysticalbees.shrine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A two-block-tall shrine part, placed and broken as one, like a door (the Shrine Core and the Shrine Pillars). */
public abstract class TallShrineBlock extends BaseEntityBlock {
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    private final VoxelShape lower, upper;

    protected TallShrineBlock(Properties p, VoxelShape lower, VoxelShape upper) {
        super(p);
        this.lower = lower; this.upper = upper;
        registerDefaultState(stateDefinition.any().setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(HALF); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) {
        return s.getValue(HALF) == DoubleBlockHalf.LOWER ? lower : upper;
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        BlockPos p = c.getClickedPos();
        Level level = c.getLevel();
        return p.getY() < level.getMaxBuildHeight() - 1 && level.getBlockState(p.above()).canBeReplaced(c) ? defaultBlockState() : null;
    }

    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState s, LivingEntity by, ItemStack stack) {
        level.setBlock(pos.above(), s.setValue(HALF, DoubleBlockHalf.UPPER), 3);
    }

    @Override public boolean canSurvive(BlockState s, LevelReader level, BlockPos pos) {
        if (s.getValue(HALF) == DoubleBlockHalf.LOWER) return true;
        BlockState below = level.getBlockState(pos.below());
        return below.is(this) && below.getValue(HALF) == DoubleBlockHalf.LOWER;
    }

    /** Losing either half takes the other with it. */
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor level, BlockPos pos, BlockPos np) {
        DoubleBlockHalf half = s.getValue(HALF);
        if (d.getAxis() == Direction.Axis.Y && (half == DoubleBlockHalf.LOWER) == (d == Direction.UP)
                && !(n.is(this) && n.getValue(HALF) != half)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(s, d, n, level, pos, np);
    }

    /** Breaking the top half in creative leaves no drop from the bottom one (as vanilla's doors do). */
    @Override public void playerWillDestroy(Level level, BlockPos pos, BlockState s, Player p) {
        if (!level.isClientSide && p.isCreative() && s.getValue(HALF) == DoubleBlockHalf.UPPER) {
            BlockPos below = pos.below();
            BlockState b = level.getBlockState(below);
            if (b.is(this) && b.getValue(HALF) == DoubleBlockHalf.LOWER) {
                level.setBlock(below, Blocks.AIR.defaultBlockState(), 35);
                level.levelEvent(p, 2001, below, Block.getId(b));
            }
        }
        super.playerWillDestroy(level, pos, s, p);
    }

    /** The lower half's position, from either half. */
    public static BlockPos lowerOf(BlockState s, BlockPos pos) {
        return s.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
    }
}
