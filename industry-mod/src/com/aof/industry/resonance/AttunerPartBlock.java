package com.aof.industry.resonance;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

/**
 * The upper two blocks of the Resonance Attuner: the Column (a glass column the liquid clears in as it rises, with three brass
 * rings that turn while it works) and the Crown (brass prongs round a floating crystal of pure light). They do nothing alone;
 * stacked on a Basin they make it work. Right-click either with an empty hand to see the Basin's readout.
 */
public class AttunerPartBlock extends BaseEntityBlock {
    private final boolean crown;
    private static final VoxelShape COLUMN = Block.box(2.5, 0, 2.5, 13.5, 16, 13.5), CROWN = Block.box(2, 0, 2, 14, 12, 14);

    public AttunerPartBlock(boolean crown, Properties p) { super(p); this.crown = crown; }

    public boolean crown() { return crown; }
    /** The Basin this part sits on, if there is one in the right place. */
    @Nullable public static AttunerBlockEntity basin(BlockGetter level, BlockPos pos, boolean crown) {
        return level.getBlockEntity(pos.below(crown ? 2 : 1)) instanceof AttunerBlockEntity a ? a : null;
    }

    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return crown ? CROWN : COLUMN; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new AttunerPartBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return l.isClientSide ? createTickerHelper(t, Registry.RESONANCE_ATTUNER_PART_BE.get(), AttunerPartBlockEntity::clientTick) : null;
    }

    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand hand, BlockHitResult hit) {
        if (!who.getItemInHand(hand).isEmpty()) return InteractionResult.PASS;
        if (!l.isClientSide) {
            AttunerBlockEntity a = basin(l, p, crown);
            who.displayClientMessage(a != null ? a.status() : net.minecraft.network.chat.Component.translatable("block.aof_industry.resonance_attuner.no_basin"), true);
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
