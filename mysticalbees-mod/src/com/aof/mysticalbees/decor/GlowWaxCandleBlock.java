package com.aof.mysticalbees.decor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A Glow Wax candle: light without fire. It is placed already glowing, a bare hand turns it off and on again (no flint
 * and steel needed), and since nothing burns it glows underwater too. A soft glow drifts from the wick instead of a
 * flame.
 */
public class GlowWaxCandleBlock extends CandleBlock {
    public GlowWaxCandleBlock(Properties props) {
        super(props);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState s = super.getStateForPlacement(ctx);
        if (s == null) return null;
        // adding a candle to a cluster keeps the cluster on or off as it was; a new one comes lit
        BlockState here = ctx.getLevel().getBlockState(ctx.getClickedPos());
        return s.setValue(LIT, here.is(this) ? here.getValue(LIT) : true);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!player.getItemInHand(hand).isEmpty() || !player.getAbilities().mayBuild) return InteractionResult.PASS;
        boolean on = !state.getValue(LIT);
        level.setBlock(pos, state.setValue(LIT, on), 11);
        level.playSound(null, pos, on ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 0.7F, 1.4F);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Water fills it without putting it out: nothing burns. */
    @Override
    public boolean placeLiquid(net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockState state,
                               net.minecraft.world.level.material.FluidState fluid) {
        if (state.getValue(WATERLOGGED) || fluid.getType() != net.minecraft.world.level.material.Fluids.WATER) return false;
        if (!level.isClientSide()) {
            level.setBlock(pos, state.setValue(WATERLOGGED, true), 3);
            level.scheduleTick(pos, fluid.getType(), fluid.getType().getTickDelay(level));
        }
        return true;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource r) {
        if (!state.getValue(LIT) || r.nextInt(3) != 0) return;
        getParticleOffsets(state).forEach(o -> {
            Vec3 p = o.add(pos.getX(), pos.getY(), pos.getZ());
            level.addParticle(ParticleTypes.GLOW, p.x, p.y, p.z, 0.0, 0.01, 0.0);
        });
    }
}
