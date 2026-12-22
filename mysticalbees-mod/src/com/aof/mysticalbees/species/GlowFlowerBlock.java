package com.aof.mysticalbees.species;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiPredicate;
import java.util.function.Supplier;

/**
 * A batch 2 flower that gives off a faint light (owner, 22 Dec: "Looks right, with glow"): the Emberbell and the Echo
 * Bloom. Each grows wild only in its own place and takes root on that place's ground (owner, 20 Dec), as well as on
 * the dirt and grass any flower takes.
 */
public class GlowFlowerBlock extends FlowerBlock {
    /** Extra ground this flower takes root on: the block below, the level and the flower's own position. */
    private final BiPredicate<BlockState, PlaceCheck> ground;

    /** What a ground check may look at besides the block below. */
    public record PlaceCheck(BlockGetter level, BlockPos pos) {}

    public GlowFlowerBlock(Supplier<MobEffect> effect, int seconds, int light, BiPredicate<BlockState, PlaceCheck> ground) {
        super(effect, seconds, BlockBehaviour.Properties.copy(Blocks.POPPY).lightLevel(s -> light));
        this.ground = ground;
    }

    @Override
    protected boolean mayPlaceOn(BlockState below, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(below, level, pos) || ground.test(below, new PlaceCheck(level, pos));
    }
}
