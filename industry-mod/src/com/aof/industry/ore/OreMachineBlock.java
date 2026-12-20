package com.aof.industry.ore;

import com.aof.industry.machine.MachineBlock;
import com.aof.industry.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/** The Crusher's and the Sifter's block: a machine with an outline that follows its shape and facing. */
public class OreMachineBlock extends MachineBlock {
    public static final double[][] CRUSHER_SHAPE = {{1, 0, 3, 15, 4, 15}, {2, 4, 0, 14, 6, 4}, {0, 4, 3, 16, 12, 15}, {0, 12, 2, 16, 16, 16}},
            SIFTER_SHAPE = {{1, 0, 3, 15, 4, 15}, {2, 4, 0, 14, 6, 4}, {0, 4, 6, 16, 13, 10}, {2.5, 8, 2, 13.5, 12, 14}, {2.5, 4, 10, 13.5, 16, 15.5}};
    private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

    public OreMachineBlock(Properties p, Supplier<? extends BlockEntityType<? extends MachineBlockEntity>> t, double[][] boxes) {
        super(p, t);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            VoxelShape s = Shapes.empty();
            for (double[] b : boxes) s = Shapes.or(s, turned(b, d));
            shapes.put(d, s);
        }
    }
    /** A box drawn for a north-facing block, turned to face {@code d}. */
    private static VoxelShape turned(double[] b, Direction d) {
        return switch (d) {
            case SOUTH -> Block.box(16 - b[3], b[1], 16 - b[5], 16 - b[0], b[4], 16 - b[2]);
            case EAST -> Block.box(16 - b[5], b[1], b[0], 16 - b[2], b[4], b[3]);
            case WEST -> Block.box(b[2], b[1], 16 - b[3], b[5], b[4], 16 - b[0]);
            default -> Block.box(b[0], b[1], b[2], b[3], b[4], b[5]);
        };
    }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shapes.get(s.getValue(FACING)); }
}
