package com.aof.industry.ore;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;

/** The Sifting Table (redesign v2, Ch 6): lay crushed ore on it, then hold right-click with any brush, as on suspicious sand. */
public class SiftingTableBlock extends BaseEntityBlock {
    private static final VoxelShape SHAPE = Shapes.or(Block.box(0, 10, 0, 16, 13, 16), Block.box(2, 2, 1.5, 14, 4, 14.5),
            Block.box(1, 0, 1, 3, 10, 3), Block.box(13, 0, 1, 15, 10, 3), Block.box(1, 0, 13, 3, 10, 15), Block.box(13, 0, 13, 15, 10, 15));
    public SiftingTableBlock(Properties p) { super(p); }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new SiftingTableBlockEntity(p, s); }

    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (!(l.getBlockEntity(p) instanceof SiftingTableBlockEntity be) || held.getItem() instanceof BrushItem) return InteractionResult.PASS;     // the brush does its own thing
        if (be.accepts(held)) {
            if (!l.isClientSide) be.lay(held, player.getAbilities().instabuild);
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        if (held.isEmpty() && hand == InteractionHand.MAIN_HAND && !be.ore().isEmpty() && !(player.getOffhandItem().getItem() instanceof BrushItem)) {
            if (!l.isClientSide) player.getInventory().placeItemBackInInventory(be.takeBack());
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        return InteractionResult.PASS;
    }
    @Override public void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moving) {
        if (!s.is(now.getBlock()) && l.getBlockEntity(p) instanceof SiftingTableBlockEntity be) popResource(l, p, be.takeBack());
        super.onRemove(s, l, p, now, moving);
    }

    // ---- brushing: the brush item swings by itself; each of its strokes over a table counts ----
    /** Better Archeology's better brushes say how fast they are. */
    private static float speed(ItemStack brush) {
        try { return Math.max(0.1f, (float) brush.getItem().getClass().getMethod("getBrushingSpeed").invoke(brush.getItem())); }
        catch (ReflectiveOperationException | ClassCastException e) { return 1; }
    }
    private static final java.util.Map<net.minecraft.world.item.Item, Integer> PERIOD = new java.util.concurrent.ConcurrentHashMap<>();
    /** Ticks between this brush's strokes: 10 for a vanilla brush. */
    public static int period(ItemStack brush) { return PERIOD.computeIfAbsent(brush.getItem(), i -> Math.max(1, Math.round(10 / speed(brush)))); }

    public static void brushing(LivingEntityUseItemEvent.Tick e) {
        LivingEntity who = e.getEntity();
        if (who.level().isClientSide || !(e.getItem().getItem() instanceof BrushItem) || !(who instanceof Player player)) return;
        int used = e.getItem().getUseDuration() - e.getDuration(), every = period(e.getItem());
        if (used % every != every / 2) return;
        if (player.pick(player.getBlockReach(), 1, false) instanceof BlockHitResult hit && who.level().getBlockEntity(hit.getBlockPos()) instanceof SiftingTableBlockEntity be)
            be.stroke(player, e.getItem());
    }
}
