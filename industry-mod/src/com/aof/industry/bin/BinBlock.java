package com.aof.industry.bin;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import java.util.List;

/**
 * A Storage Bin (owner, 29 Dec: "like storage drawers"): 1, 2 or 4 drawers in one block, each a lot of one item. Right-click the front
 * to put in (twice for everything you carry of it), left-click to take a stack (sneak for one). {@code packed} is the Compactor: one
 * drawer that only takes things that pack into a block, and holds nine times as much of them.
 */
public class BinBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<Trim> TRIM = EnumProperty.create("trim", Trim.class);
    /** The drawer pulled out a little just now, from 1 (the renderer draws that one); 0 for none. */
    public static final IntegerProperty OPEN = IntegerProperty.create("open", 0, 4);
    public final int drawers; public final boolean packed;
    public BinBlock(int drawers, boolean packed, Properties p) {
        super(p); this.drawers = drawers; this.packed = packed;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(TRIM, Trim.NONE).setValue(OPEN, 0));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, TRIM, OPEN); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()).setValue(TRIM, trimOf(c.getItemInHand())); }
    private static Trim trimOf(ItemStack s) { var t = BlockItem.getBlockEntityData(s); return t == null ? Trim.NONE : Trim.values()[Math.min(Trim.values().length - 1, t.getByte("Trim"))]; }
    @Override public BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
    @Override public BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new BinBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return s.getValue(OPEN) == 0 ? null : createTickerHelper(t, Registry.BIN_BE.get(), BinBlockEntity::tick);
    }

    /** The drawer at this spot on the front, or -1 anywhere else. Drawers count left to right, top row first, as you face them. */
    public int drawer(BlockState s, BlockPos p, Vec3 at, Direction face) {
        Direction f = s.getValue(FACING);
        if (face != f) return -1;
        if (drawers == 1) return 0;
        double x = at.x - p.getX() - 0.5, z = at.z - p.getZ() - 0.5; Direction right = f.getCounterClockWise();
        boolean low = at.y - p.getY() < 0.5, r = x * right.getStepX() + z * right.getStepZ() > 0;
        return drawers == 2 ? (low ? 1 : 0) : (low ? 2 : 0) + (r ? 1 : 0);
    }

    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof BinBlockEntity be) || hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof BinUpgradeItem u) {
            if (l.isClientSide) return InteractionResult.SUCCESS;
            ItemStack back = be.fit(u, held);
            if (back == null) { player.displayClientMessage(Component.translatable("message.aof_industry.bin.has_upgrade"), true); return InteractionResult.CONSUME; }
            if (!player.getAbilities().instabuild) held.shrink(1);
            if (!back.isEmpty()) player.getInventory().placeItemBackInInventory(back);
            l.playSound(null, p, SoundEvents.ARMOR_EQUIP_IRON, SoundSource.BLOCKS, 0.7f, 1.2f);
            return InteractionResult.CONSUME;
        }
        if (held.isEmpty() && player.isShiftKeyDown()) {                            // the upgrades come off again, if what's inside still fits
            if (l.isClientSide) return InteractionResult.SUCCESS;
            ItemStack off = be.takeUpgrade();
            if (off == null) player.displayClientMessage(Component.translatable("message.aof_industry.bin.too_full"), true);
            else if (!off.isEmpty()) player.getInventory().placeItemBackInInventory(off);
            return InteractionResult.CONSUME;
        }
        int d = drawer(s, p, hit.getLocation(), hit.getDirection());
        if (d < 0) return InteractionResult.PASS;
        if (!l.isClientSide) be.putByHand(player, d);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    /** Left-click on the front takes items instead of breaking the Bin; any other side breaks it as usual. */
    public static void leftClick(PlayerInteractEvent.LeftClickBlock e) {
        BlockState s = e.getLevel().getBlockState(e.getPos());
        if (!(s.getBlock() instanceof BinBlock b) || e.getFace() != s.getValue(FACING)) return;
        HitResult h = e.getEntity().pick(6, 1, false);
        int d = b.drawer(s, e.getPos(), h.getLocation(), e.getFace());
        if (d < 0) return;
        e.setCanceled(true);
        if (!e.getLevel().isClientSide && e.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START && e.getLevel().getBlockEntity(e.getPos()) instanceof BinBlockEntity be) be.takeByHand(e.getEntity(), d);
    }

    /** A Bin keeps what's in it when it's broken, like a shulker box. */
    @SuppressWarnings("deprecation")
    @Override public List<ItemStack> getDrops(BlockState s, LootParams.Builder b) {
        ItemStack out = new ItemStack(this);
        if (b.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof BinBlockEntity be && !be.plain()) BlockItem.setBlockEntityData(out, be.getType(), be.write(new CompoundTag()));
        return List.of(out);
    }
    @Override public ItemStack getCloneItemStack(BlockGetter l, BlockPos p, BlockState s) { return new ItemStack(this); }
    @Override public void appendHoverText(ItemStack s, BlockGetter l, List<Component> tip, TooltipFlag f) {
        CompoundTag t = BlockItem.getBlockEntityData(s);
        if (t == null) return;
        for (var x : t.getList("Drawers", 10)) { Drawer d = new Drawer(); d.load((CompoundTag) x); if (d.count > 0) tip.add(Component.literal(String.format(java.util.Locale.ROOT, "%,d ", d.count)).append(d.kind.getHoverName()).withStyle(net.minecraft.ChatFormatting.GRAY)); }
    }
    @Override public boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override public int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) { return l.getBlockEntity(p) instanceof BinBlockEntity be ? be.signal() : 0; }
}
