package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Bee Weathervane: a copper bee on a post that swings round to face into the wind, and in a thunderstorm whirls
 * about. It weathers like any copper, from bright copper to green over the days; wax it with honeycomb to keep its
 * colour and scrape it back with an axe. Stand it on a fence post, a wall or any block. A comparator gives a full
 * signal while a thunderstorm blows, so it can warn of storms.
 */
public class WeathervaneBlock extends Block implements EntityBlock {
    public static final IntegerProperty AGE = IntegerProperty.create("age", 0, 3);
    public static final BooleanProperty WAXED = BooleanProperty.create("waxed");
    /** Vanilla copper's chance to weather a step on a random tick (WeatheringCopper's 0.0569). */
    public static final float WEATHER_CHANCE = 0.0569f;
    static final VoxelShape SHAPE = box(6, 0, 6, 10, 16, 10);

    public WeathervaneBlock(Properties p) { super(p.randomTicks()); registerDefaultState(stateDefinition.any().setValue(AGE, 0).setValue(WAXED, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(AGE, WAXED); }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }

    @Override public boolean canSurvive(BlockState s, LevelReader l, BlockPos pos) { return Block.canSupportCenter(l, pos.below(), Direction.UP); }
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState o, LevelAccessor l, BlockPos p, BlockPos op) {
        return d == Direction.DOWN && !canSurvive(s, l, p) ? Blocks.AIR.defaultBlockState() : s;
    }

    @Override public boolean isRandomlyTicking(BlockState s) { return !s.getValue(WAXED) && s.getValue(AGE) < 3; }
    @Override public void randomTick(BlockState s, ServerLevel level, BlockPos pos, RandomSource r) {
        if (r.nextFloat() < WEATHER_CHANCE) level.setBlock(pos, s.setValue(AGE, s.getValue(AGE) + 1), 3);
    }

    @Override public InteractionResult use(BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        BlockState n = null;
        int event = 0;
        if (held.is(Items.HONEYCOMB) && !s.getValue(WAXED)) { n = s.setValue(WAXED, true); event = LevelEvent.PARTICLES_AND_SOUND_WAX_ON; }
        else if (held.getItem() instanceof AxeItem && s.getValue(WAXED)) { n = s.setValue(WAXED, false); event = LevelEvent.PARTICLES_WAX_OFF; }
        else if (held.getItem() instanceof AxeItem && s.getValue(AGE) > 0) { n = s.setValue(AGE, s.getValue(AGE) - 1); event = LevelEvent.PARTICLES_SCRAPE; }
        if (n == null) return InteractionResult.PASS;
        if (!level.isClientSide) {
            level.setBlock(pos, n, 11);
            level.levelEvent(player, event, pos, 0);
            if (event != LevelEvent.PARTICLES_AND_SOUND_WAX_ON)
                level.playSound(null, pos, event == LevelEvent.PARTICLES_WAX_OFF ? SoundEvents.AXE_WAX_OFF : SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1f, 1f);
            if (held.is(Items.HONEYCOMB)) { if (!player.getAbilities().instabuild) held.shrink(1); }
            else held.hurtAndBreak(1, player, pl -> pl.broadcastBreakEvent(hand));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override public boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override public int getAnalogOutputSignal(BlockState s, Level level, BlockPos pos) { return level.isThundering() && level.canSeeSky(pos.above()) ? 15 : 0; }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState s) { return new WeathervaneBlockEntity(pos, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState s, BlockEntityType<T> type) {
        return level.isClientSide || type != Work.VANE_BE.get() ? null : (l, p, st, be) -> ((WeathervaneBlockEntity) be).serverTick(l, p, st);
    }
}
