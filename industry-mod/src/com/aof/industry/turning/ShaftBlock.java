package com.aof.industry.turning;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A Wooden or Iron Shaft, a Flywheel (on an Emberforge's back) or, with {@link Kind#GEARBOX}, a Gearbox that turns on every side. */
public class ShaftBlock extends RotatedPillarBlock implements EntityBlock {
    public enum Kind { SHAFT, GEARBOX, FLYWHEEL }
    public final Kind kind;
    public ShaftBlock(Kind kind, Properties p) { super(p); this.kind = kind; }

    private static final VoxelShape BOX = Block.box(0, 0, 0, 16, 16, 16);
    private static VoxelShape along(Direction.Axis a, double in) {
        double b = 16 - in;
        return switch (a) { case X -> Block.box(0, in, in, 16, b, b); case Y -> Block.box(in, 0, in, b, 16, b); default -> Block.box(in, in, 0, b, b, 16); };
    }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return kind == Kind.SHAFT ? along(s.getValue(AXIS), 5) : kind == Kind.FLYWHEEL ? along(s.getValue(AXIS), 1) : BOX;
    }
    /** A shaft carries on the line it's placed against; otherwise it runs out from the face clicked. */
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        BlockPos p = c.getClickedPos(); Level l = c.getLevel(); Direction face = c.getClickedFace();
        if (kind != Kind.GEARBOX && (c.getPlayer() == null || !c.getPlayer().isShiftKeyDown()) && l.getBlockEntity(p.relative(face.getOpposite())) instanceof TurnNode n && n.axis() != null && n.axis() != face.getAxis()
                && kind == Kind.SHAFT) return defaultBlockState().setValue(AXIS, n.axis());
        return defaultBlockState().setValue(AXIS, face.getAxis());
    }
    @Override public RenderShape getRenderShape(BlockState s) { return kind == Kind.GEARBOX ? RenderShape.MODEL : RenderShape.ENTITYBLOCK_ANIMATED; }
    @Override public boolean propagatesSkylightDown(BlockState s, BlockGetter l, BlockPos p) { return kind != Kind.GEARBOX; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new ShaftBlockEntity(p, s); }
    @SuppressWarnings("unchecked")
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return l.isClientSide || t != Registry.SHAFT_BE.get() ? null : (w, p, st, be) -> TurnNode.serverTick(w, p, st, (TurnNode) be);
    }
    @SuppressWarnings("deprecation")
    @Override public void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moving) {
        if (!s.is(now.getBlock()) && l.getBlockEntity(p) instanceof TurnNode n) n.untieAll();
        super.onRemove(s, l, p, now, moving);
    }
}
