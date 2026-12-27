package com.aof.industry.runecore;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Rune Core (Ch 12, the Armillary, owner's pick 22 Dec). It stands in the middle of a 5x5 floor of Core Flagstones with a Core
 * Pylon on each corner of the floor. Strike it with one of our hammers once it's built and it wakes; after that, right-click opens
 * its screen: everything in its storage in one place.
 */
public class RuneCoreBlock extends BaseEntityBlock {
    public static final BooleanProperty AWAKE = BooleanProperty.create("awake");
    private static final VoxelShape SHAPE = Shapes.or(Block.box(0.5, 0, 0.5, 15.5, 3.5, 15.5), Block.box(1.5, 3.5, 1.5, 14.5, 13, 14.5), Block.box(2.5, 13, 2.5, 13.5, 16, 13.5));
    public RuneCoreBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(AWAKE, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(AWAKE); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new RuneCoreBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return createTickerHelper(t, Registry.RUNE_CORE_BE.get(), l.isClientSide ? RuneCoreBlockEntity::clientTick : RuneCoreBlockEntity::serverTick);
    }

    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND || !(l.getBlockEntity(p) instanceof RuneCoreBlockEntity e)) return InteractionResult.PASS;
        if (l.isClientSide) return InteractionResult.SUCCESS;
        var held = who.getItemInHand(hand);
        if (held.getItem() instanceof com.aof.industry.anvil.HammerItem && !e.awake()) {
            String missing = e.missingPart();
            if (missing != null) who.displayClientMessage(Component.translatable("block.aof_industry.rune_core." + missing), true);
            else e.awaken();
            return InteractionResult.CONSUME;
        }
        if (e.awake() && unload(e, held, who)) return InteractionResult.CONSUME;
        if (e.awake() && who instanceof ServerPlayer sp) { e.open(sp); return InteractionResult.CONSUME; }
        String missing = e.missingPart();
        who.displayClientMessage(Component.translatable(missing != null ? "block.aof_industry.rune_core." + missing : "block.aof_industry.rune_core.asleep"), true);
        return InteractionResult.CONSUME;
    }

    /** Owner, 26 Dec: a fast way to empty a backpack into the Core. Using a backpack (or anything else that carries items inside
     *  it) on an awake Core moves everything the Core has room for out of it; the backpack itself stays in your hand. */
    static boolean unload(RuneCoreBlockEntity e, net.minecraft.world.item.ItemStack held, Player who) {
        if (held.isEmpty() || held.getItem() instanceof GemItem) return false;
        var inside = held.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER).resolve().orElse(null);
        if (inside == null || inside.getSlots() == 0) return false;
        int moved = 0, left = 0;
        for (int i = 0; i < inside.getSlots(); i++) {
            var in = inside.getStackInSlot(i); if (in.isEmpty()) continue;
            var took = inside.extractItem(i, in.getCount(), true);
            if (took.isEmpty()) continue;
            var rest = e.store().insert(took.copy(), false);
            int n = took.getCount() - rest.getCount();
            if (n > 0) { inside.extractItem(i, n, false); moved += n; }
            left += rest.getCount();
        }
        if (moved == 0 && left == 0) return false;                              // an empty backpack: open the Core as usual
        who.displayClientMessage(Component.translatable(left > 0 ? "block.aof_industry.rune_core.unloaded_some" : "block.aof_industry.rune_core.unloaded",
                moved, left), true);
        e.getLevel().playSound(null, e.getBlockPos(), net.minecraft.sounds.SoundEvents.BUNDLE_DROP_CONTENTS, net.minecraft.sounds.SoundSource.BLOCKS, 0.8f, 1.0f);
        return true;
    }

    @Override public void onRemove(BlockState s, Level l, BlockPos p, BlockState n, boolean moving) {
        if (!s.is(n.getBlock()) && l.getBlockEntity(p) instanceof RuneCoreBlockEntity e) e.broken();
        super.onRemove(s, l, p, n, moving);
    }
}
