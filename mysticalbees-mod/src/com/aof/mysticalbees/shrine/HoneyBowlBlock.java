package com.aof.mysticalbees.shrine;

import com.aof.mysticalbees.altar.HivePedestalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A brass bowl on a short pedestal: put one ritual ingredient in it (right-click), take it back with an empty hand. */
public class HoneyBowlBlock extends BaseEntityBlock {
    static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 12, 13);

    public HoneyBowlBlock() { super(BlockBehaviour.Properties.copy(Blocks.POLISHED_DEEPSLATE).requiresCorrectToolForDrops().noOcclusion()); }

    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new HoneyBowlBlockEntity(p, s); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return SHAPE; }

    @Override public InteractionResult use(BlockState s, Level level, BlockPos pos, Player p, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof HoneyBowlBlockEntity be)) return InteractionResult.PASS;
        if (be.started() >= 0 && level.getGameTime() - be.started() < ShrineRules.LENGTH) return InteractionResult.CONSUME;   // mid-ritual
        return HivePedestalBlock.swap(level, pos, p, hand, be);
    }

    @Override public void onRemove(BlockState s, Level level, BlockPos pos, BlockState ns, boolean moving) {
        if (!s.is(ns.getBlock()) && level.getBlockEntity(pos) instanceof HoneyBowlBlockEntity be)
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, be.stack());
        super.onRemove(s, level, pos, ns, moving);
    }
}
