package com.aof.industry.heat;

import com.aof.industry.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Brass Heat Pipe (Ch 4): joins an Ember Boiler to machines further away. It links to other pipes, boilers and our
 * machines on any side, and glows while it carries heat (the boiler sets HOT).
 */
public class HeatPipeBlock extends Block {
    public static final BooleanProperty HOT = BooleanProperty.create("hot");
    public static final BooleanProperty[] SIDES = {BlockStateProperties.DOWN, BlockStateProperties.UP, BlockStateProperties.NORTH,
            BlockStateProperties.SOUTH, BlockStateProperties.WEST, BlockStateProperties.EAST};
    private static final VoxelShape CORE = Block.box(5, 5, 5, 11, 11, 11);
    private static final VoxelShape[] ARM = {Block.box(5, 0, 5, 11, 5, 11), Block.box(5, 11, 5, 11, 16, 11), Block.box(5, 5, 0, 11, 11, 5),
            Block.box(5, 5, 11, 11, 11, 16), Block.box(0, 5, 5, 5, 11, 11), Block.box(11, 5, 5, 16, 11, 11)};

    public HeatPipeBlock(Properties p) {
        super(p);
        BlockState s = stateDefinition.any().setValue(HOT, false);
        for (BooleanProperty b : SIDES) s = s.setValue(b, false);
        registerDefaultState(s);
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(SIDES); b.add(HOT); }

    static boolean links(BlockGetter l, BlockPos p) {
        return l.getBlockState(p).getBlock() instanceof HeatPipeBlock || l.getBlockEntity(p) instanceof MachineBlockEntity || l.getBlockState(p).getBlock() instanceof com.aof.industry.voidlink.VoidLinkBlock;
    }

    private BlockState connect(BlockState s, BlockGetter l, BlockPos p) {
        for (Direction d : Direction.values()) s = s.setValue(SIDES[d.get3DDataValue()], links(l, p.relative(d)));
        return s;
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return connect(defaultBlockState(), c.getLevel(), c.getClickedPos()); }
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) {
        return s.setValue(SIDES[d.get3DDataValue()], links(l, np));
    }

    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        VoxelShape v = CORE;
        for (int i = 0; i < 6; i++) if (s.getValue(SIDES[i])) v = Shapes.or(v, ARM[i]);
        return v;
    }

    /** Set by the boiler: a pipe carrying heat glows. */
    public static void setHot(Level level, BlockPos p, boolean hot) {
        BlockState s = level.getBlockState(p);
        if (s.getBlock() instanceof HeatPipeBlock && s.getValue(HOT) != hot) level.setBlock(p, s.setValue(HOT, hot), 2);
    }
}
