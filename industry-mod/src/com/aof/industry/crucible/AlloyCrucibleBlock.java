package com.aof.industry.crucible;

import com.aof.industry.machine.MachineBlock;
import com.aof.industry.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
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

/** The Alloy Crucible (redesign v2, Ch 5). Right-click pops a cooled ingot out of the mould, or else pulls the
 *  lever and pours the next one. With nothing to pour (or while sneaking) it opens the screen. A redstone pulse pours too. */
public class AlloyCrucibleBlock extends MachineBlock {
    private static final VoxelShape SHAPE = Shapes.or(Block.box(1, 0, 1, 15, 8, 15), Block.box(1, 8, 4, 15, 16, 12));
    public AlloyCrucibleBlock(Properties p, Supplier<? extends BlockEntityType<? extends MachineBlockEntity>> t) { super(p, t); }

    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return s.getValue(FACING).getAxis() == net.minecraft.core.Direction.Axis.Z ? SHAPE : SIDEWAYS;
    }
    private static final VoxelShape SIDEWAYS = Shapes.or(Block.box(1, 0, 1, 15, 8, 15), Block.box(4, 8, 1, 12, 16, 15));

    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!player.isShiftKeyDown() && l.getBlockEntity(p) instanceof AlloyCrucibleBlockEntity be && (be.isPouring() || be.ready() || !be.cast().isEmpty())) {
            if (!l.isClientSide && !be.isPouring() && !be.popOut(player)) be.pour();
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        return super.use(s, l, p, player, hand, hit);
    }
    @Override public void neighborChanged(BlockState s, Level l, BlockPos p, Block b, BlockPos from, boolean moving) {
        super.neighborChanged(s, l, p, b, from, moving);
        if (!l.isClientSide && l.getBlockEntity(p) instanceof AlloyCrucibleBlockEntity be) be.signal(l.hasNeighborSignal(p));
    }
}
