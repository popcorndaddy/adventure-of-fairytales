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
 * grass it also takes root in snow (a snow block or a thin snow layer) and on ice.
 */
public class FrostBloomBlock extends FlowerBlock {
    public FrostBloomBlock() {
        super(() -> MobEffects.MOVEMENT_SLOWDOWN, 5, BlockBehaviour.Properties.copy(Blocks.POPPY));
    }

    @Override
    protected boolean mayPlaceOn(BlockState below, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(below, level, pos) || below.is(Blocks.SNOW_BLOCK) || below.is(Blocks.SNOW)
                || below.is(Blocks.PACKED_ICE) || below.is(Blocks.ICE);
    }
}
