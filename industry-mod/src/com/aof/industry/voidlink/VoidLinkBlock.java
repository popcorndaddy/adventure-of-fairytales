package com.aof.industry.voidlink;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/**
 * A Void Link (the full pass; art approved 30 Dec): a small Voidstone part that clips onto a block's face or a pipe, like a
 * button. What it's clipped to can be reached from the other link of its pair as if it stood there: items, liquids, heat and
 * turning, in any dimension. FACING points away from what it's clipped to; COLOUR is the ring that shows its pair.
 */
public final class VoidLinkBlock extends Block implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    public static final EnumProperty<DyeColor> COLOUR = EnumProperty.create("color", DyeColor.class);
    private static final VoxelShape[] SHAPES = {box(4, 12.6, 4, 12, 16, 12), box(4, 0, 4, 12, 3.4, 12), box(4, 4, 12.6, 12, 12, 16), box(4, 4, 0, 12, 12, 3.4), box(12.6, 4, 4, 16, 12, 12), box(0, 4, 4, 3.4, 12, 12)};

    public VoidLinkBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.UP).setValue(COLOUR, DyeColor.LIME)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, COLOUR); }
    public static BlockPos host(BlockPos at, BlockState s) { return at.relative(s.getValue(FACING).getOpposite()); }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPES[s.getValue(FACING).get3DDataValue()]; }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        BlockState s = defaultBlockState().setValue(FACING, c.getClickedFace()).setValue(COLOUR, VoidLinkItem.colour(c.getItemInHand()));
        return s.canSurvive(c.getLevel(), c.getClickedPos()) ? s : null;
    }
    @Override public boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
        BlockState on = l.getBlockState(host(p, s));
        return !(on.getBlock() instanceof VoidLinkBlock) && (on.hasBlockEntity() || on.getBlock() instanceof com.aof.industry.heat.HeatPipeBlock || on.isFaceSturdy(l, host(p, s), s.getValue(FACING)));
    }
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) {
        return d == s.getValue(FACING).getOpposite() && !s.canSurvive(l, p) ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : s;
    }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new VoidLinkBlockEntity(p, s); }
    @SuppressWarnings("unchecked")
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return l.isClientSide || t != Registry.VOID_LINK_BE.get() ? null : (a, b, c, e) -> ((VoidLinkBlockEntity) e).tick();
    }
    @Override public void setPlacedBy(Level l, BlockPos p, BlockState s, LivingEntity who, ItemStack st) {
        if (l.isClientSide || !(l.getBlockEntity(p) instanceof VoidLinkBlockEntity e)) return;
        e.join(VoidLinkItem.pair(st), VoidLinkItem.colour(st));
        if (who instanceof Player pl) pl.displayClientMessage(e.says(), true);
    }
    /** Empty hand (or the Artificer's Wrench): whether it takes from what it's on. A dye changes the pair's ring. */
    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand h, BlockHitResult hit) {
        ItemStack in = who.getItemInHand(h);
        if (!(l.getBlockEntity(p) instanceof VoidLinkBlockEntity e)) return InteractionResult.PASS;
        DyeColor c = DyeColor.getColor(in);
        if (c == null && !in.isEmpty() && !(in.getItem() instanceof com.aof.industry.wrench.WrenchItem)) return InteractionResult.PASS;
        if (l.isClientSide) return InteractionResult.SUCCESS;
        if (c != null) { if (e.dye(c) && !who.getAbilities().instabuild) in.shrink(1); l.playSound(null, p, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1f, 1f); }
        else { e.flip(); l.playSound(null, p, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5f, e.draws() ? 1.6f : 1.3f); who.displayClientMessage(e.says(), true); }
        return InteractionResult.CONSUME;
    }
    @Override public void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moving) {
        if (!s.is(now.getBlock()) && l.getBlockEntity(p) instanceof VoidLinkBlockEntity e) e.leave();
        super.onRemove(s, l, p, now, moving);
    }
    private static ItemStack item(BlockState s, BlockEntity be) {
        ItemStack st = new ItemStack(Registry.VOID_LINK.get());
        if (be instanceof VoidLinkBlockEntity e && e.pair() != null) VoidLinkItem.mark(st, e.pair(), s.getValue(COLOUR));
        return st;
    }
    @SuppressWarnings("deprecation")
    @Override public List<ItemStack> getDrops(BlockState s, LootParams.Builder b) { return List.of(item(s, b.getOptionalParameter(LootContextParams.BLOCK_ENTITY))); }
    @Override public ItemStack getCloneItemStack(BlockGetter l, BlockPos p, BlockState s) { return item(s, l.getBlockEntity(p)); }
}
