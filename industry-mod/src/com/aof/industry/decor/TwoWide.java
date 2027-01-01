package com.aof.industry.decor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.PushReaction;

/** A block two wide, placed like a bed: the half you place, and the other beside it. FACING is the way its front looks. */
public abstract class TwoWide extends HorizontalDirectionalBlock {
    public static final BooleanProperty OTHER = BooleanProperty.create("other");
    protected TwoWide(Properties p) { super(p.pushReaction(PushReaction.BLOCK)); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(OTHER, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, OTHER); }
    /** From this half to the other one. */
    public static Direction across(BlockState s) { Direction d = s.getValue(FACING).getClockWise(); return s.getValue(OTHER) ? d.getOpposite() : d; }
    /** The half that holds what's in it. */
    public static BlockPos main(BlockPos p, BlockState s) { return s.getValue(OTHER) ? p.relative(across(s)) : p; }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return fits(c, c.getHorizontalDirection().getOpposite()); }
    protected BlockState fits(BlockPlaceContext c, Direction front) {
        BlockState s = defaultBlockState().setValue(FACING, front);
        for (boolean o : new boolean[]{false, true}) {                         // whichever side has room, the right of the one you aim at first
            BlockState t = s.setValue(OTHER, !o); BlockPos q = c.getClickedPos().relative(across(t));
            if (c.getLevel().getBlockState(q).canBeReplaced(c) && c.getLevel().getWorldBorder().isWithinBounds(q) && t.setValue(OTHER, o).canSurvive(c.getLevel(), q) && t.canSurvive(c.getLevel(), c.getClickedPos())) return t;
        }
        return null;
    }
    @Override public void setPlacedBy(Level l, BlockPos p, BlockState s, LivingEntity who, ItemStack i) {
        if (l.isClientSide) return; l.setBlock(p.relative(across(s)), s.cycle(OTHER), 3); l.blockUpdated(p, Blocks.AIR); s.updateNeighbourShapes(l, p, 3);
    }
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState o, LevelAccessor l, BlockPos p, BlockPos q) {
        return d == across(s) && !(o.is(this) && o.getValue(OTHER) != s.getValue(OTHER) && o.getValue(FACING) == s.getValue(FACING)) ? Blocks.AIR.defaultBlockState() : super.updateShape(s, d, o, l, p, q);
    }
    /** Broken in creative from the other half, the main one goes without dropping. */
    @Override public void playerWillDestroy(Level l, BlockPos p, BlockState s, Player who) {
        if (!l.isClientSide && who.isCreative() && s.getValue(OTHER)) { BlockPos m = main(p, s); if (l.getBlockState(m).is(this)) { l.setBlock(m, Blocks.AIR.defaultBlockState(), 35); l.levelEvent(who, 2001, m, Block.getId(s)); } }
        super.playerWillDestroy(l, p, s, who);
    }
}
