package com.aof.industry.crate;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries;

public class SortingCrateBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    /** Items are waiting in the inbox or the unsure row: the gauge's last lamp breathes amber (owner, 13 Dec). */
    public static final net.minecraft.world.level.block.state.properties.BooleanProperty WAITING =
            net.minecraft.world.level.block.state.properties.BooleanProperty.create("waiting");

    private final CrateTier tier;
    public SortingCrateBlock(CrateTier tier, Properties p) { super(p); this.tier = tier; registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(WAITING, false)); }
    public CrateTier tier() { return tier; }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, WAITING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new SortingCrateBlockEntity(pos, state); }

    /** A held Sophisticated Backpack is poured straight into the inbox; anything else opens the crate. */
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof SortingCrateBlockEntity crate)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        var key = ForgeRegistries.ITEMS.getKey(held.getItem());
        if (key != null && key.getNamespace().equals("sophisticatedbackpacks") && key.getPath().contains("backpack")) {
            var h = held.getCapability(ForgeCapabilities.ITEM_HANDLER).resolve();
            if (h.isPresent()) {
                int n = SortingCrateBlockEntity.pour(h.get(), crate.inbox());
                level.playSound(null, pos, n > 0 ? SoundEvents.BUNDLE_DROP_CONTENTS : SoundEvents.BUNDLE_INSERT, SoundSource.BLOCKS, 0.9f, 0.9f);
                player.displayClientMessage(Component.translatable(n > 0 ? "message.aof_industry.crate.poured" : "message.aof_industry.crate.nothing", n), true);
                return InteractionResult.CONSUME;
            }
        }
        NetworkHooks.openScreen((ServerPlayer) player, crate, buf -> buf.writeByte(crate.tier().ordinal()));
        return InteractionResult.CONSUME;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        if (!state.is(next.getBlock()) && level.getBlockEntity(pos) instanceof SortingCrateBlockEntity crate) {
            Containers.dropContents(level, pos, crate.ownContainer());   // upgrades stay on the dropped crate (loot table copies them)
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, next, moved);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, Registry.SORTING_CRATE_BE.get(), level.isClientSide ? SortingCrateBlockEntity::clientTick : SortingCrateBlockEntity::serverTick);
    }
}
