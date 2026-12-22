package com.aof.industry.press;

import com.aof.industry.machine.MachineBlock;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.machine.MechanicalPressBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

/** The Mechanical Press. It has no screen (owner, 20 Dec): everything is done on the press with what's in your hand. */
public class PressBlock extends MachineBlock {
    private static final VoxelShape BASE = Shapes.or(Block.box(0, 0, 0, 16, 4, 16), Block.box(2, 4, 2, 14, 5, 14));
    private static final VoxelShape NORTH = Shapes.or(BASE, Block.box(3, 4, 13, 13, 16, 16), Block.box(4, 10, 4, 12, 16, 16)), SOUTH = Shapes.or(BASE, Block.box(3, 4, 0, 13, 16, 3), Block.box(4, 10, 0, 12, 16, 12)),
            WEST = Shapes.or(BASE, Block.box(13, 4, 3, 16, 16, 13), Block.box(4, 10, 4, 16, 16, 12)), EAST = Shapes.or(BASE, Block.box(0, 4, 3, 3, 16, 13), Block.box(0, 10, 4, 12, 16, 12));
    public PressBlock(Properties p, Supplier<? extends BlockEntityType<? extends MachineBlockEntity>> t) { super(p, t); }
    public PressBlock(Properties p, Supplier<? extends BlockEntityType<? extends MachineBlockEntity>> t, int tier) { super(p, t, tier); }

    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return switch (s.getValue(FACING)) { case SOUTH -> SOUTH; case WEST -> WEST; case EAST -> EAST; default -> NORTH; };
    }
    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof MechanicalPressBlockEntity be)) return InteractionResult.PASS;
        var r = sigilUse(be, l, p, player, hand, hit);
        return r != null ? r : be.use(player, hand);
    }
}
