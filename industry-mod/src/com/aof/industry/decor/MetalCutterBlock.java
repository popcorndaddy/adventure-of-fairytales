package com.aof.industry.decor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A stonecutter for metal, two blocks long. */
public class MetalCutterBlock extends TwoWide {
    private static final VoxelShape X = Shapes.or(box(0, 11, 1, 16, 14, 15), box(1, 0, 2, 15, 11, 14)), Z = Shapes.or(box(1, 11, 0, 15, 14, 16), box(2, 0, 1, 14, 11, 15));
    public MetalCutterBlock(Properties p) { super(p); }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return s.getValue(FACING).getAxis() == Direction.Axis.Z ? X : Z; }
    @Override public MenuProvider getMenuProvider(BlockState s, Level l, BlockPos p) { return new SimpleMenuProvider((id, inv, who) -> new MetalCutterMenu(id, inv, ContainerLevelAccess.create(l, p)), Component.translatable("block.aof_industry.metal_cutter")); }
    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player who, InteractionHand h, BlockHitResult hit) {
        if (!l.isClientSide) who.openMenu(s.getMenuProvider(l, p));
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
}
