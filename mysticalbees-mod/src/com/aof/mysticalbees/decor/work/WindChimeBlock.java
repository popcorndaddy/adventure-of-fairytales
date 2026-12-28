package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Comb Wind Chime: five pieces of comb on strings under a wooden ring, hung from the underside of a block. Out in
 * the open the wind swings them and they clink against each other, softly on a calm day and all the time in rain and
 * storms; indoors they hang still until you tap them. It also gives a redstone signal as strong as the wind outdoors
 * (0 to 15), so it can tell a farm or a door when a storm is blowing in.
 */
public class WindChimeBlock extends Block implements EntityBlock {
    static final VoxelShape SHAPE = box(4, 1, 4, 12, 16, 12);

    public WindChimeBlock(Properties p) { super(p); }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }

    @Override public boolean canSurvive(BlockState s, LevelReader l, BlockPos pos) { return Block.canSupportCenter(l, pos.above(), Direction.DOWN) || l.getBlockState(pos.above()).is(Blocks.CHAIN); }
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState o, LevelAccessor l, BlockPos p, BlockPos op) {
        return d == Direction.UP && !canSurvive(s, l, p) ? Blocks.AIR.defaultBlockState() : s;
    }

    @Override public InteractionResult use(BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!player.getItemInHand(hand).isEmpty()) return InteractionResult.PASS;
        if (!level.isClientSide) level.blockEvent(pos, this, WindChimeBlockEntity.TAP, 0);   // every client nearby sees the tap
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override public boolean triggerEvent(BlockState s, Level level, BlockPos pos, int id, int arg) {
        return level.getBlockEntity(pos) instanceof WindChimeBlockEntity c && c.triggerEvent(id, arg);
    }

    @Override public boolean isSignalSource(BlockState s) { return true; }
    @Override public int getSignal(BlockState s, BlockGetter l, BlockPos pos, Direction d) {
        return l.getBlockEntity(pos) instanceof WindChimeBlockEntity c ? c.signal : 0;
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState s) { return new WindChimeBlockEntity(pos, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState s, BlockEntityType<T> type) {
        if (type != Work.CHIME_BE.get()) return null;
        return level.isClientSide ? (l, p, st, be) -> ((WindChimeBlockEntity) be).clientTick(l, p)
                : (l, p, st, be) -> ((WindChimeBlockEntity) be).serverTick((ServerLevel) l, p, st);
    }
}
