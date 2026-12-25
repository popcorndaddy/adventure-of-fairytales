package com.aof.mysticalbees.flowers;

import com.aof.mysticalbees.species.jobs.JobRules;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * The Moonpetal (batch 3; owner, 22 Dec): the Moon Bee's flower. It grows wild only high on mountains (owner, 20 Dec:
 * "high up with a glow on it"), opens at sunset and closes at sunrise in two steps (owner: "is there a closing
 * animation too?"), and glows faintly while open. Near a hive it also settles a Grave Bee's feud (species/Relations).
 */
public class MoonpetalBlock extends FlowerBlock {
    public enum Bloom implements StringRepresentable {
        CLOSED, HALF, OPEN;
        @Override public String getSerializedName() { return name().toLowerCase(java.util.Locale.ROOT); }
        static Bloom of(JobRules.Bloom3 b) { return values()[b.ordinal()]; }
        JobRules.Bloom3 rule() { return JobRules.Bloom3.values()[ordinal()]; }
    }

    public static final EnumProperty<Bloom> BLOOM = EnumProperty.create("bloom", Bloom.class);
    /** How often a loaded Moonpetal checks the time, so it opens and closes within a few seconds of dusk and dawn. */
    static final int CHECK_EVERY = 100;

    public MoonpetalBlock() {
        super(() -> MobEffects.NIGHT_VISION, 5, BlockBehaviour.Properties.copy(Blocks.POPPY).randomTicks()
                .lightLevel(st -> JobRules.moonpetalLight(st.getValue(BLOOM).rule())));
        registerDefaultState(stateDefinition.any().setValue(BLOOM, Bloom.CLOSED));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(BLOOM);
    }

    /** High mountain ground as well as dirt and grass: stone, calcite, snow and gravel. */
    @Override
    public boolean mayPlaceOn(BlockState below, BlockGetter level, BlockPos pos) {
        return super.mayPlaceOn(below, level, pos) || below.is(Blocks.STONE) || below.is(Blocks.CALCITE)
                || below.is(Blocks.SNOW_BLOCK) || below.is(Blocks.GRAVEL) || below.is(Blocks.ANDESITE) || below.is(Blocks.DIORITE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(BLOOM, Bloom.of(JobRules.moonpetalStage(ctx.getLevel().getDayTime())));
    }

    /** Starts the regular time check; a wild Moonpetal starts it on its first random tick. */
    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        super.onPlace(state, level, pos, old, moved);
        if (!level.isClientSide && !old.is(this)) level.scheduleTick(pos, this, CHECK_EVERY);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        update(state, level, pos);
        if (!level.getBlockTicks().hasScheduledTick(pos, this)) level.scheduleTick(pos, this, CHECK_EVERY);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        update(state, level, pos);
        level.scheduleTick(pos, this, CHECK_EVERY);
    }

    private static void update(BlockState state, ServerLevel level, BlockPos pos) {
        Bloom now = Bloom.of(JobRules.moonpetalStage(level.getDayTime()));
        if (state.getValue(BLOOM) != now) level.setBlock(pos, state.setValue(BLOOM, now), Block.UPDATE_CLIENTS);
    }
}
