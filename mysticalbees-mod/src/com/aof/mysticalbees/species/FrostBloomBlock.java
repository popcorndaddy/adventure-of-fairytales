package com.aof.mysticalbees.species;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Frost Bloom: the Frost Bee's flower. It grows wild only in frozen biomes (owner, 20 Dec), so besides dirt and
 * grass it also takes root in snow (a snow block or a thin snow layer) and on ice. It gives off a faint cold mist.
 */
public class FrostBloomBlock extends FlowerBlock {
    public FrostBloomBlock() {
        super(() -> MobEffects.MOVEMENT_SLOWDOWN, 5, BlockBehaviour.Properties.copy(Blocks.POPPY));
    }

    /** A faint cold mist (bible section 4): snowflakes drifting low and slow around the bloom, on about a third of display ticks. */
    @Override
    public void animateTick(BlockState state, net.minecraft.world.level.Level level, BlockPos pos, net.minecraft.util.RandomSource r) {
        if (!com.aof.mysticalbees.flowers.FlowerRules.mists(r.nextDouble())) return;
        double x = pos.getX() + 0.2 + r.nextDouble() * 0.6, y = pos.getY() + 0.05 + r.nextDouble() * 0.3, z = pos.getZ() + 0.2 + r.nextDouble() * 0.6;
        level.addParticle(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, x, y, z,
                (r.nextDouble() - 0.5) * 0.02, -0.004, (r.nextDouble() - 0.5) * 0.02);
    }

    @Override
    public boolean mayPlaceOn(BlockState below, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(below, level, pos) || below.is(Blocks.SNOW_BLOCK) || below.is(Blocks.SNOW)
                || below.is(Blocks.PACKED_ICE) || below.is(Blocks.ICE);
    }
}
