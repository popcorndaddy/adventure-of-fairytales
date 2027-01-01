package com.aof.industry.crank;

import com.aof.industry.Registry;
import com.aof.industry.anim.CrankMotion;
import com.aof.industry.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Hand Crank (redesign v2, Ch 3). Placed on top of the press, where it turns the screw (owner, 20 Dec), or on
 * the side of a Crusher. Hold right-click: every repeat is a quarter turn that keeps the machine working for a moment, at 75%
 * speed and with no fuel. Turning makes you a little hungry, like sprinting. FACING = the way it sticks out.
 */
public class HandCrankBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    private static final VoxelShape[] SHAPES = new VoxelShape[6];
    static {
        for (Direction d : Direction.values()) SHAPES[d.get3DDataValue()] = shape(d);
    }
    /** Mounting plate and hub against the machine, the arm's sweep in front of them. */
    private static VoxelShape shape(Direction d) {
        double a = 4, b = 12;            // across the face
        return switch (d) {
            case NORTH -> Block.box(a, a, 8, b, b, 16);
            case SOUTH -> Block.box(a, a, 0, b, b, 8);
            case EAST -> Block.box(0, a, a, 8, b, b);
            case WEST -> Block.box(8, a, a, 16, b, b);
            case UP -> Block.box(a, 0, a, b, 8, b);
            case DOWN -> Block.box(a, 8, a, b, 16, b);
        };
    }

    public HandCrankBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)); }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        BlockState s = defaultBlockState().setValue(FACING, c.getClickedFace());
        if (canSurvive(s, c.getLevel(), c.getClickedPos())) return s;
        if (c.getPlayer() != null && !c.getLevel().isClientSide && c.getLevel().getBlockEntity(c.getClickedPos().relative(c.getClickedFace().getOpposite())) instanceof MachineBlockEntity m && m.acceptsRotation())
            c.getPlayer().displayClientMessage(net.minecraft.network.chat.Component.translatable(m.takesCrank(Direction.UP) ? "message.aof_industry.crank.top" : "message.aof_industry.crank.side"), true);
        return null;
    }
    @Override public boolean canSurvive(BlockState s, LevelReader l, BlockPos p) {
        Direction back = s.getValue(FACING).getOpposite();
        BlockPos at = p.relative(back);
        // our machines say which of their faces have something to clamp on; anything else needs a solid face
        if (l.getBlockEntity(at) instanceof com.aof.industry.turning.TurnNode n) return n.connects(s.getValue(FACING));
        return l.getBlockEntity(at) instanceof MachineBlockEntity m && m.acceptsRotation() ? m.takesCrank(s.getValue(FACING)) : l.getBlockState(at).isFaceSturdy(l, at, s.getValue(FACING));
    }
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) {
        return d == s.getValue(FACING).getOpposite() && !canSurvive(s, l, p) ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : s;
    }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPES[s.getValue(FACING).get3DDataValue()]; }
    @Override public VoxelShape getCollisionShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return Shapes.empty(); }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new HandCrankBlockEntity(pos, state); }
    @Override public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(Level l, BlockState s,
            net.minecraft.world.level.block.entity.BlockEntityType<T> t) {
        return l.isClientSide ? createTickerHelper(t, Registry.HAND_CRANK_BE.get(), HandCrankBlockEntity::clientTick) : null;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!level.isClientSide) {
            Direction out = state.getValue(FACING);
            boolean drives = level.getBlockEntity(pos.relative(out.getOpposite())) instanceof MachineBlockEntity m ? m.turnByHand(out, CrankMotion.POWER_TICKS)
                    : level.getBlockEntity(pos.relative(out.getOpposite())) instanceof com.aof.industry.turning.TurnNode n && n.crank(CrankMotion.POWER_TICKS);
            player.causeFoodExhaustion(drives ? 0.04f : 0.01f);
            level.blockEvent(pos, this, 1, drives ? 1 : 0);
            level.playSound(null, pos, SoundEvents.WOOD_HIT, SoundSource.BLOCKS, 0.35f, drives ? 0.7f : 1.0f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

}
