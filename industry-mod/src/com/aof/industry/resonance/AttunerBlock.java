package com.aof.industry.resonance;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.fluids.FluidUtil;

/** The Resonance Attuner. No screen: pour Raw Resonance in with a bucket, drop shards in by hand, fill a Phial from it, or
 *  right-click with an empty hand to see what it holds. */
public class AttunerBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 16, 15);
    public AttunerBlock(Properties p) { super(p); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new AttunerBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return createTickerHelper(t, Registry.RESONANCE_ATTUNER_BE.get(), l.isClientSide ? AttunerBlockEntity::clientTick : AttunerBlockEntity::serverTick);
    }

    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand hand, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof AttunerBlockEntity a)) return InteractionResult.PASS;
        var held = who.getItemInHand(hand);
        if (FluidUtil.interactWithFluidHandler(who, hand, l, p, hit.getDirection())) return InteractionResult.sidedSuccess(l.isClientSide);
        if (held.is(Registry.RESONANCE_SHARD.get())) {
            if (!l.isClientSide && a.addShard()) {
                if (!who.getAbilities().instabuild) held.shrink(1);
                l.playSound(null, p, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.8f, 1.2f);
            }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        if (held.is(Registry.RESONANCE_PHIAL.get())) {
            if (!l.isClientSide) ResonancePhialItem.fillFrom(held, a::take, who);
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        if (!held.isEmpty()) return InteractionResult.PASS;
        if (!l.isClientSide) who.displayClientMessage(a.status(), true);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
