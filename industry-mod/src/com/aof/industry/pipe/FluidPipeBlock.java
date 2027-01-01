package com.aof.industry.pipe;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.capability.IFluidHandler;

/** The Fluid Pipe (owner, 29 Dec): the Item Pipe's rules for liquids. An Output end draws from a tank, Import ends fill. */
public class FluidPipeBlock extends BaseEntityBlock {
    public final PipeTier tier;
    public FluidPipeBlock(Properties p, PipeTier tier) {
        super(p); this.tier = tier;
        BlockState s = stateDefinition.any();
        for (var side : ItemPipeBlock.SIDES) s = s.setValue(side, Link.NONE);
        registerDefaultState(s);
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(ItemPipeBlock.SIDES); }

    public static IFluidHandler tank(BlockGetter l, BlockPos pipe, Direction d) {
        BlockEntity be = l.getBlockEntity(pipe.relative(d));
        return be == null || be instanceof FluidPipeBlockEntity ? null : be.getCapability(ForgeCapabilities.FLUID_HANDLER, d.getOpposite()).orElse(null);
    }
    private static Link look(BlockGetter l, BlockPos p, Direction d) {
        SideMode mode = l.getBlockEntity(p) instanceof FluidPipeBlockEntity be ? be.mode(d) : SideMode.IMPORT;
        if (mode == SideMode.OFF) return Link.NONE;
        if (l.getBlockEntity(p.relative(d)) instanceof FluidPipeBlockEntity o) return o.mode(d.getOpposite()) == SideMode.OFF ? Link.NONE : Link.PIPE;
        if (l.getBlockState(p.relative(d)).getBlock() instanceof FluidPipeBlock) return Link.PIPE;
        return tank(l, p, d) == null ? Link.NONE : mode == SideMode.OUTPUT ? Link.OUTPUT : Link.IMPORT;
    }
    static BlockState connect(BlockState s, BlockGetter l, BlockPos p) {
        for (Direction d : Direction.values()) s = s.setValue(ItemPipeBlock.SIDES[d.get3DDataValue()], look(l, p, d));
        return s;
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return connect(defaultBlockState(), c.getLevel(), c.getClickedPos()); }
    @Override public BlockState updateShape(BlockState s, Direction d, BlockState n, LevelAccessor l, BlockPos p, BlockPos np) { return s.setValue(ItemPipeBlock.SIDES[d.get3DDataValue()], look(l, p, d)); }
    @Override public void neighborChanged(BlockState s, Level l, BlockPos p, Block b, BlockPos from, boolean moving) {
        if (l.isClientSide) return;
        BlockState now = connect(s, l, p); if (now != s) l.setBlock(p, now, 3);
    }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return ItemPipeBlock.shape(s); }
    @Override public boolean propagatesSkylightDown(BlockState s, BlockGetter l, BlockPos p) { return true; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new FluidPipeBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return l.isClientSide ? null : createTickerHelper(t, Registry.FLUID_PIPE_BE.get(), FluidPipeBlockEntity::serverTick);
    }
    @Override public InteractionResult use(BlockState s, Level l, BlockPos p, Player player, InteractionHand hand, BlockHitResult hit) {
        return ItemPipeBlock.upgrade(s, l, p, player, hand, tier, t -> Registry.FLUID_PIPES.get(t.ordinal()).get());
    }
    @SuppressWarnings("deprecation")
    @Override public void onRemove(BlockState s, Level l, BlockPos p, BlockState now, boolean moving) {
        if (!(now.getBlock() instanceof FluidPipeBlock)) super.onRemove(s, l, p, now, moving);      // an upgraded pipe keeps its settings
    }
}
