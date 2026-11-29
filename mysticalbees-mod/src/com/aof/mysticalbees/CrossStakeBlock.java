package com.aof.mysticalbees;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A three-block garden stake: inside its 7x7 area only the bee named by a cross recipe pollinates. */
public class CrossStakeBlock extends Block {
    public enum Part implements StringRepresentable {
        BOTTOM, MIDDLE, TOP;
        @Override public String getSerializedName() { return name().toLowerCase(); }
    }

    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    private static final VoxelShape POST = Block.box(6.5, 0, 6.5, 9.5, 16, 9.5);
    private static final VoxelShape TOP_NS = Shapes.or(Block.box(6.5, 0, 6.5, 9.5, 14, 9.5), Block.box(0, 7, 7, 16, 8.5, 9));
    private static final VoxelShape TOP_EW = Shapes.or(Block.box(6.5, 0, 6.5, 9.5, 14, 9.5), Block.box(7, 7, 0, 9, 8.5, 16));

    public CrossStakeBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.0f).sound(SoundType.WOOD)
                .noOcclusion().pushReaction(PushReaction.BLOCK));
        registerDefaultState(stateDefinition.any().setValue(PART, Part.BOTTOM).setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(PART, FACING); }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) {
        if (s.getValue(PART) != Part.TOP) return POST;
        return s.getValue(FACING).getAxis() == Direction.Axis.Z ? TOP_NS : TOP_EW;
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

    /** Breaking any piece breaks the bottom, which is the only piece that drops the stake. */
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
