package com.aof.industry.ward;

import com.aof.industry.Registry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

/** The Weather Ward: keeps rain, storms and seasonal snow off the chunk it stands in (3x3 and 5x5 chunks once it's raised on the Rune
 *  Table), on Resonance. Right-click switches it on and off. It never keeps chunks loaded. */
public final class WeatherWardBlock extends BaseEntityBlock {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private static final VoxelShape SHAPE = Shapes.or(box(0, 0, 0, 16, 3, 16), box(3, 3, 3, 13, 13, 13), box(1, 13, 1, 15, 16, 15));
    public WeatherWardBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(LIT, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(LIT); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new WeatherWardBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return createTickerHelper(t, Registry.WEATHER_WARD_BE.get(), (a, b, c, e) -> e.tick()); }
    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand h, BlockHitResult hit) {
        if (h != InteractionHand.MAIN_HAND || !(l.getBlockEntity(p) instanceof WeatherWardBlockEntity e)) return InteractionResult.PASS;
        if (!l.isClientSide) { who.displayClientMessage(e.flip(), true); l.playSound(null, p, e.on() ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.6f, 1.5f); }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    public static int tier(ItemStack s) { return s.hasTag() && s.getTag().contains("Tier") ? s.getTag().getInt("Tier") : 1; }
    private static ItemStack item(BlockEntity be) { ItemStack s = new ItemStack(Registry.WEATHER_WARD.get()); if (be instanceof WeatherWardBlockEntity e && e.tier() > 1) s.getOrCreateTag().putInt("Tier", e.tier()); return s; }
    @Override public void setPlacedBy(Level l, BlockPos p, BlockState s, net.minecraft.world.entity.LivingEntity who, ItemStack st) { if (l.getBlockEntity(p) instanceof WeatherWardBlockEntity e) e.tier(tier(st)); }
    @SuppressWarnings("deprecation") @Override public List<ItemStack> getDrops(BlockState s, LootParams.Builder b) { return List.of(item(b.getOptionalParameter(LootContextParams.BLOCK_ENTITY))); }
    @Override public ItemStack getCloneItemStack(BlockGetter l, BlockPos p, BlockState s) { return item(l.getBlockEntity(p)); }
    @Override public void appendHoverText(ItemStack s, BlockGetter l, List<Component> tip, TooltipFlag f) { int n = 2 * tier(s) - 1; tip.add(Component.translatable("block.aof_industry.weather_ward.covers", n, n).withStyle(ChatFormatting.GRAY)); }
}
