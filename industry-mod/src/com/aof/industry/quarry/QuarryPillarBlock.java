package com.aof.industry.quarry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

/**
 * A Quarry Pillar: one stands one block outside each corner of the area the Quarry Controller sets. It points out of the surface
 * it's placed on (FACING), so four on a floor dig down, four on a wall tunnel in, four on a ceiling dig up. LIT while the Quarry
 * runs (the glyph on its shaft glows). No block entity: the controller draws the light, the pickaxes and the
 * flying items for all four.
 */
public class QuarryPillarBlock extends Block {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final BooleanProperty LIT = BooleanProperty.create("lit");
    private static final Map<Direction, VoxelShape> SHAPES = new EnumMap<>(Direction.class);
    static {
        // the dressed base, then the carved shaft with its metal bands
        double[][] boxes = {{2, 0, 2, 14, 3.2, 14}, {4, 3.2, 4, 12, 16, 12}};
        for (Direction d : Direction.values()) {
            VoxelShape s = Shapes.empty();
            for (double[] b : boxes) s = Shapes.or(s, turned(b, d));
            SHAPES.put(d, s);
        }
    }
    /** A box drawn pointing up, turned to point {@code d}. */
    static VoxelShape turned(double[] b, Direction d) {
        double x0 = b[0], y0 = b[1], z0 = b[2], x1 = b[3], y1 = b[4], z1 = b[5];
        return switch (d) {
            case UP -> Block.box(x0, y0, z0, x1, y1, z1);
            case DOWN -> Block.box(x0, 16 - y1, z0, x1, 16 - y0, z1);
            case NORTH -> Block.box(x0, z0, 16 - y1, x1, z1, 16 - y0);
            case SOUTH -> Block.box(x0, z0, y0, x1, z1, y1);
            case WEST -> Block.box(16 - y1, z0, x0, 16 - y0, z1, x1);
            case EAST -> Block.box(y0, z0, x0, y1, z1, x1);
        };
    }
    /** 0 Steel, 1 Moonsilver, 2 Cinderite, 3 Voidstone: how big an area, how many pickaxes, how fast and how cheap (config). */
    public final int tier;
    public QuarryPillarBlock(int tier, Properties p) { super(p); this.tier = tier; registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP).setValue(LIT, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, LIT); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getClickedFace()); }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPES.get(s.getValue(FACING)); }
}
