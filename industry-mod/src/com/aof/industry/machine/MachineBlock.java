package com.aof.industry.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.util.RandomSource;
import net.minecraftforge.network.NetworkHooks;

import java.util.function.Supplier;

/** A machine block: faces the player who placed it, LIT while its fire-box burns, drops its contents when broken. */
public class MachineBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    private final Supplier<? extends BlockEntityType<? extends MachineBlockEntity>> type;

    /** 0 = the base machine, then Iron-bound, Emberbrass, Moonsilver. */
    private int tier;
    /** A seasoned machine's item shows how much it has made (redesign §9.3: machines wear in). */
    @Override
    public void appendHoverText(net.minecraft.world.item.ItemStack stack, @org.jetbrains.annotations.Nullable net.minecraft.world.level.BlockGetter level,
                                java.util.List<net.minecraft.network.chat.Component> tip, net.minecraft.world.item.TooltipFlag flag) {
        var be = stack.getTagElement("BlockEntityTag");
        long made = be == null ? 0 : be.getLong("Made");
        if (made <= 0) return;
        String n = java.text.NumberFormat.getIntegerInstance(java.util.Locale.ROOT).format(made);
        int step = com.aof.industry.ServerConfig.SPEC.isLoaded() ? com.aof.industry.ServerConfig.seasoning(made) : 0;
        tip.add(step > 0
                ? net.minecraft.network.chat.Component.translatable("tooltip.aof_industry.seasoned", step, n).withStyle(net.minecraft.ChatFormatting.GOLD)
                : net.minecraft.network.chat.Component.translatable("tooltip.aof_industry.made", n).withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    public int tier() { return tier; }
    public MachineBlock(Properties props, Supplier<? extends BlockEntityType<? extends MachineBlockEntity>> type, int tier) { this(props, type); this.tier = tier; }

    public MachineBlock(Properties props, Supplier<? extends BlockEntityType<? extends MachineBlockEntity>> type) {
        super(props);
        this.type = type;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, LIT); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) { return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite()); }
    @Override public BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override public BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return type.get().create(pos, state); }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> t) {
        if (t != type.get()) return null;
        return level.isClientSide
                ? (l, p, s, be) -> ((MachineBlockEntity) be).clientTick()
                : (l, p, s, be) -> ((MachineBlockEntity) be).serverTick();
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof MachineBlockEntity be)) return InteractionResult.PASS;
        var r = sigilUse(be, level, pos, player, hand, hit);
        return r != null ? r : be.handUse(player, hand);
    }

    /** Sigils by hand (Ch 11): sneak-right-click a marked face with an empty hand to take the sigil off; a glass bottle or an empty
     *  hand takes a Glean sigil's banked experience. Null when it isn't about sigils, so the machine's own handling goes on. */
    @javax.annotation.Nullable
    public static InteractionResult sigilUse(MachineBlockEntity be, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        var held = player.getItemInHand(hand);
        if (hand == InteractionHand.MAIN_HAND && held.isEmpty() && player.isShiftKeyDown()) {      // a sigil comes off the face you clicked
            if (!level.isClientSide) {
                var off = be.unbindSigil(hit.getDirection());
                if (!off.isEmpty()) {
                    player.getInventory().placeItemBackInInventory(off);
                    level.playSound(null, pos, net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_BREAK, net.minecraft.sounds.SoundSource.BLOCKS, 0.7f, 1.4f);
                    return InteractionResult.CONSUME;
                }
            } else if (be.sigils().stream().anyMatch(s -> s.face() == hit.getDirection())) return InteractionResult.SUCCESS;
        }
        if (held.is(net.minecraft.world.item.Items.GLASS_BOTTLE) && be.hasSigil(com.aof.industry.rune.SigilType.GLEAN) && be.gleaned() >= com.aof.industry.rune.RuneRules.BOTTLE_POINTS) {
            if (!level.isClientSide) be.takeGleaned(player, held);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.isEmpty() && !player.isShiftKeyDown() && !level.isClientSide) be.takeGleaned(player, held);   // the experience comes with the results
        return null;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        MachineBlockEntity gone = null;
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof MachineBlockEntity be) {
                Containers.dropContents(level, pos, be);
                be.dropSigils();
                gone = be;
            }
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, moving);
        if (gone != null) gone.releaseShafts();          // after it's gone, so shafts no longer count it
    }

    @Override public boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override public int getAnalogOutputSignal(BlockState s, Level level, BlockPos pos) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
        if (level.getBlockEntity(pos) instanceof MachineBlockEntity be) be.animate(state, rand);
    }
}
