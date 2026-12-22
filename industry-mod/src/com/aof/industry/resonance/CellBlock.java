package com.aof.industry.resonance;

import com.aof.industry.Registry;
import com.aof.industry.power.PowerReading;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A Resonance Cell: right-click with a Phial to fill it; with an empty hand to see what the stack holds. No screen. */
public class CellBlock extends BaseEntityBlock {
    public static final IntegerProperty LEVEL = IntegerProperty.create("level", 0, 8);
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 16, 14);

    public CellBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(LEVEL, 0)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(LEVEL); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new CellBlockEntity(p, s); }
    @Override public void setPlacedBy(Level l, BlockPos p, BlockState s, @javax.annotation.Nullable net.minecraft.world.entity.LivingEntity by, net.minecraft.world.item.ItemStack stack) {
        if (l.getBlockEntity(p) instanceof CellBlockEntity c) c.refresh();   // a Cell keeps its charge when broken
    }

    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand hand, BlockHitResult hit) {
        if (!(l.getBlockEntity(p) instanceof CellBlockEntity cell)) return InteractionResult.PASS;
        var held = who.getItemInHand(hand);
        if (held.is(Registry.RESONANCE_PHIAL.get())) {
            if (!l.isClientSide) ResonancePhialItem.fillFrom(held, cell::extract, who);
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        if (!held.isEmpty()) return InteractionResult.PASS;
        if (!l.isClientSide) {
            long[] t = cell.stackTotals();
            who.displayClientMessage(Component.translatable("block.aof_industry.resonance_cell.holds", PowerReading.number(t[0]), PowerReading.number(t[1])), true);
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
