package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Mead Keg: a small barrel on a cradle with a tap at the front. Pour in up to 4 honey bottles and as much water
 * (water bottles, or a bucket for all 4), and it brews them into mead over 5 minutes, one bottle of mead for each
 * bottle of honey. While it works the bung lifts now and then as the brew bubbles. Draw the mead off with glass
 * bottles; drinking it warms you (Comfort) and heals a little. Crouch and use it with an empty hand to see how it's
 * coming along. A comparator reads how much mead is ready.
 */
public class MeadKegBlock extends HorizontalDirectionalBlock implements EntityBlock {
    static final VoxelShape NS = Shapes.or(box(3, 0, 1, 13, 3, 15), box(3, 2, 1, 13, 13, 15)),
            EW = Shapes.or(box(1, 0, 3, 15, 3, 13), box(1, 2, 3, 15, 13, 13));

    public MeadKegBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return s.getValue(FACING).getAxis() == Direction.Axis.Z ? NS : EW; }

    @Override public InteractionResult use(BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return level.getBlockEntity(pos) instanceof MeadKegBlockEntity keg && keg.use(player, hand)
                ? InteractionResult.sidedSuccess(level.isClientSide) : InteractionResult.PASS;
    }

    @Override public boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override public int getAnalogOutputSignal(BlockState s, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof MeadKegBlockEntity k ? k.mead * 3 + (k.brewing() ? 1 : 0) : 0;
    }

    /** The bung's pop sends up a few bubbles (MeadKegRenderer lifts the bung on the same beat). */
    @Override public void animateTick(BlockState s, Level level, BlockPos pos, RandomSource r) {
        if (level.getBlockEntity(pos) instanceof MeadKegBlockEntity k && k.brewing() && MeadKegBlockEntity.popPhase(level.getGameTime(), pos) < 4)
            for (int i = 0; i < 2; i++)
                level.addParticle(ParticleTypes.BUBBLE_POP, pos.getX() + 0.5 + (r.nextDouble() - 0.5) * 0.1, pos.getY() + 0.86, pos.getZ() + 0.5 + (r.nextDouble() - 0.5) * 0.1, 0, 0.03, 0);
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState s) { return new MeadKegBlockEntity(pos, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState s, BlockEntityType<T> type) {
        if (type != Work.KEG_BE.get()) return null;
        return level.isClientSide ? (l, p, st, be) -> ((MeadKegBlockEntity) be).clientTick(l, p)
                : (l, p, st, be) -> ((MeadKegBlockEntity) be).serverTick((ServerLevel) l);
    }
}
