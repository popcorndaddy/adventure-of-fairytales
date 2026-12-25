package com.aof.industry.runecore;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A Core Pylon: one stands on each corner of the Rune Core's floor. Right-click it with a gem to set the gem in its prongs;
 *  sneak-right-click with an empty hand to take the gem back out, whole, with everything it holds. LIT while the Core is awake. */
public class CorePylonBlock extends BaseEntityBlock {
    public static final BooleanProperty LIT = BooleanProperty.create("lit");
    private static final VoxelShape SHAPE = Shapes.or(Block.box(2, 0, 2, 14, 3, 14), Block.box(4, 3, 4, 12, 12, 12), Block.box(3, 12, 3, 13, 14, 13));
    public CorePylonBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(LIT, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(LIT); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new CorePylonBlockEntity(p, s); }

    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand hand, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof CorePylonBlockEntity e) || hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        ItemStack held = who.getItemInHand(hand);
        if (held.getItem() instanceof GemItem && e.gem().isEmpty()) {
            if (!l.isClientSide) {
                e.setGem(held.copyWithCount(1)); if (!who.getAbilities().instabuild) held.shrink(1);
                l.playSound(null, p, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1f, 1.2f);
            }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        if (held.isEmpty() && who.isShiftKeyDown() && !e.gem().isEmpty()) {
            if (!l.isClientSide) {
                who.getInventory().placeItemBackInInventory(e.gem()); e.setGem(ItemStack.EMPTY);
                l.playSound(null, p, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.BLOCKS, 0.8f, 1.3f);
            }
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override public void onRemove(BlockState s, Level l, BlockPos p, BlockState n, boolean moving) {
        if (!s.is(n.getBlock()) && l.getBlockEntity(p) instanceof CorePylonBlockEntity e && !e.gem().isEmpty())
            Containers.dropItemStack(l, p.getX() + .5, p.getY() + 1, p.getZ() + .5, e.gem());
        BlockPos core = !s.is(n.getBlock()) && l.getBlockEntity(p) instanceof CorePylonBlockEntity e2 ? e2.core() : null;
        super.onRemove(s, l, p, n, moving);
        if (core != null && l.getBlockEntity(core) instanceof RuneCoreBlockEntity c) c.heldChanged();   // its room went with it
    }
}
