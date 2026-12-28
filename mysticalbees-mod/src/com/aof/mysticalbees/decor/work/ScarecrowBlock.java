package com.aof.mysticalbees.decor.work;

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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Scarecrow: a straw man two blocks tall with a carved pumpkin head, on a post. Alex's Mobs' crows already fly off
 * from carved pumpkins (its alexsmobs:crow_fears block tag), and the Scarecrow is in that tag, so crows keep clear of
 * the crops around it, up to 20 blocks away. Rabbits keep away from it too, so they stop raiding carrot fields. Its
 * straw body leans and rustles in the wind, and its head turns to watch any crow or rabbit that comes near.
 */
public class ScarecrowBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    static final VoxelShape LOWER = box(6, 0, 6, 10, 16, 10), UPPER = box(2, 0, 4, 14, 15, 12), UPPER_EW = box(4, 0, 2, 12, 15, 14);

    public ScarecrowBlock(Properties p) {
        super(p);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HALF, DoubleBlockHalf.LOWER));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, HALF); }

    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        if (s.getValue(HALF) == DoubleBlockHalf.LOWER) return LOWER;
        return s.getValue(FACING).getAxis() == Direction.Axis.Z ? UPPER : UPPER_EW;
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        BlockPos p = c.getClickedPos();
        if (p.getY() >= c.getLevel().getMaxBuildHeight() - 1 || !c.getLevel().getBlockState(p.above()).canBeReplaced(c)) return null;
        return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
    }

    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState s, LivingEntity by, ItemStack stack) {
        level.setBlock(pos.above(), s.setValue(HALF, DoubleBlockHalf.UPPER), 3);
    }

    @Override public boolean canSurvive(BlockState s, LevelReader l, BlockPos pos) {
        if (s.getValue(HALF) == DoubleBlockHalf.UPPER) return l.getBlockState(pos.below()).is(this);
        return Block.canSupportCenter(l, pos.below(), Direction.UP) || l.getBlockState(pos.below()).is(Blocks.FARMLAND);
    }

    @Override public BlockState updateShape(BlockState s, Direction d, BlockState o, LevelAccessor l, BlockPos p, BlockPos op) {
        DoubleBlockHalf h = s.getValue(HALF);
        if (d.getAxis() == Direction.Axis.Y && (h == DoubleBlockHalf.LOWER) == (d == Direction.UP))
            return o.is(this) && o.getValue(HALF) != h ? s.setValue(FACING, o.getValue(FACING)) : Blocks.AIR.defaultBlockState();
        return h == DoubleBlockHalf.LOWER && d == Direction.DOWN && !canSurvive(s, l, p) ? Blocks.AIR.defaultBlockState() : s;
    }

    /** Break the lower half from the top without dropping a second scarecrow, the way doors do. */
    @Override public void playerWillDestroy(Level level, BlockPos pos, BlockState s, Player player) {
        if (!level.isClientSide && player.isCreative() && s.getValue(HALF) == DoubleBlockHalf.UPPER) {
            BlockPos below = pos.below();
            BlockState low = level.getBlockState(below);
            if (low.is(this)) { level.setBlock(below, Blocks.AIR.defaultBlockState(), 35); level.levelEvent(player, 2001, below, Block.getId(low)); }
        }
        super.playerWillDestroy(level, pos, s, player);
    }

    /** The top half is drawn by ScarecrowRenderer, so its body can sway. */
    @Override public RenderShape getRenderShape(BlockState s) { return s.getValue(HALF) == DoubleBlockHalf.UPPER ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.MODEL; }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState s) { return s.getValue(HALF) == DoubleBlockHalf.UPPER ? new ScarecrowBlockEntity(pos, s) : null; }
}
