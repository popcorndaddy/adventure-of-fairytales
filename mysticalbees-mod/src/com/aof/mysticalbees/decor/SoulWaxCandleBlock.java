package com.aof.mysticalbees.decor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** A Soul Wax candle: lit and put out like any candle, but its flame burns soul blue, like soul fire. */
public class SoulWaxCandleBlock extends CandleBlock {
    public SoulWaxCandleBlock(Properties props) {
        super(props);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource r) {
        if (!state.getValue(LIT)) return;
        getParticleOffsets(state).forEach(o -> {
            Vec3 p = o.add(pos.getX(), pos.getY(), pos.getZ());
            float roll = r.nextFloat();
            if (roll < 0.3F) {
                level.addParticle(ParticleTypes.SMOKE, p.x, p.y, p.z, 0.0, 0.0, 0.0);
                if (roll < 0.17F)
                    level.playLocalSound(p.x, p.y, p.z, SoundEvents.CANDLE_AMBIENT, SoundSource.BLOCKS, 1.0F + r.nextFloat(), r.nextFloat() * 0.7F + 0.3F, false);
            }
            level.addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                    p.x, p.y, p.z, 0.0, 0.0, 0.0);
        });
    }
}
