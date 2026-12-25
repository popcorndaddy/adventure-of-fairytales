package com.aof.mysticalbees.flowers;

import com.aof.mysticalbees.species.GlowFlowerBlock;
import com.aof.mysticalbees.species.SpeciesItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraftforge.event.VanillaGameEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.function.BiPredicate;
import java.util.function.Supplier;

/**
 * The Echo Bloom (bible section 4, built in phase 4): when a sculk sensor within 8 blocks fires, every Echo Bloom
 * around it sways left and right twice and settles, with a soft chime and a puff of sculk charge. The sway is its
 * block state (0 upright, 1 and 3 leaning one way, 2 and 4 the other), stepped by scheduled ticks on the server.
 */
public class EchoBloomBlock extends GlowFlowerBlock {
    public static final IntegerProperty SWAY = IntegerProperty.create("sway", 0, FlowerRules.SWAY_STEPS);

    public EchoBloomBlock(Supplier<MobEffect> effect, int seconds, int light, BiPredicate<BlockState, PlaceCheck> ground) {
        super(effect, seconds, light, ground);
        registerDefaultState(stateDefinition.any().setValue(SWAY, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(SWAY);
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int next = FlowerRules.nextSway(state.getValue(SWAY));
        level.setBlock(pos, state.setValue(SWAY, next), Block.UPDATE_CLIENTS);
        if (next != 0) level.scheduleTick(pos, this, FlowerRules.SWAY_STEP_TICKS);
    }

    /** Starts the sway (a bloom already swaying starts again from the first step). */
    public static void sway(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlock(pos, state.setValue(SWAY, FlowerRules.swayStart()), Block.UPDATE_CLIENTS);
        level.scheduleTick(pos, state.getBlock(), FlowerRules.SWAY_STEP_TICKS);
        level.sendParticles(ParticleTypes.SCULK_CHARGE_POP, pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, 3, 0.2, 0.2, 0.2, 0.0);
    }

    /** A sculk sensor (or calibrated sensor) fired: sway the Echo Blooms around it. Only loaded chunks are read. */
    @SubscribeEvent
    public static void onGameEvent(VanillaGameEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level) || e.getVanillaEvent() != GameEvent.SCULK_SENSOR_TENDRILS_CLICKING) return;
        BlockPos sensor = BlockPos.containing(e.getEventPosition());
        int r = FlowerRules.SWAY_RANGE;
        if (!level.hasChunksAt(sensor.offset(-r, -r, -r), sensor.offset(r, r, r))) return;
        Block echo = SpeciesItems.ECHO_BLOOM.get();
        boolean any = false;
        for (BlockPos p : BlockPos.betweenClosed(sensor.offset(-r, -r, -r), sensor.offset(r, r, r))) {
            if (!FlowerRules.inSwayRange(p.getX() - sensor.getX(), p.getY() - sensor.getY(), p.getZ() - sensor.getZ())) continue;
            BlockState s = level.getBlockState(p);
            if (!s.is(echo)) continue;
            sway(level, p.immutable(), s);
            any = true;
        }
        if (any) level.playSound(null, sensor, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.5F, 0.6F);
    }
}
