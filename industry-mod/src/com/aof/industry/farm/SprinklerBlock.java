package com.aof.industry.farm;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Sprinkler (owner, 30 Dec): waters a 9x9 area so what grows there grows faster. Runs on water alone. */
public final class SprinklerBlock extends BaseEntityBlock {
    public static final BooleanProperty RUNNING = BlockStateProperties.ENABLED;
    private static final VoxelShape SHAPE = Shapes.or(box(1, 0, 1, 15, 1, 15), box(2, 1, 2, 14, 10.5, 14), box(5, 10.5, 5, 11, 14, 11));
    public SprinklerBlock(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(RUNNING, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(RUNNING); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new SprinklerBlockEntity(p, s); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) { return createTickerHelper(t, Registry.SPRINKLER_BE.get(), (a, b, c, e) -> e.tick()); }
    /** A bucket of water by hand works too. */
    @Override public net.minecraft.world.InteractionResult use(BlockState s, Level l, BlockPos p, net.minecraft.world.entity.player.Player who, net.minecraft.world.InteractionHand h, net.minecraft.world.phys.BlockHitResult hit) {
        return net.minecraftforge.fluids.FluidUtil.interactWithFluidHandler(who, h, l, p, hit.getDirection()) ? net.minecraft.world.InteractionResult.sidedSuccess(l.isClientSide) : net.minecraft.world.InteractionResult.PASS;
    }
}
