package com.aof.mysticalbees.altar;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Hive Altar (look approved 27 Dec: "Looks right"). No screen: right-click to set down or take back the centre stack, take the result, or use the wand. */
public class HiveAltarBlock extends BaseEntityBlock {
    static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 16, 16);

    /** True while the upgrade plays: the block entity's renderer draws the block (the old one, then this one) as it reshapes. */
    public static final BooleanProperty FORMING = BooleanProperty.create("forming");

    public HiveAltarBlock() {
        super(Properties.of().strength(1.5f, 10f).requiresCorrectToolForDrops().noOcclusion());
        registerDefaultState(stateDefinition.any().setValue(FORMING, false));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FORMING); }

    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new HiveAltarBlockEntity(p, s); }
    @Override public RenderShape getRenderShape(BlockState s) { return s.getValue(FORMING) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return SHAPE; }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState s, BlockEntityType<T> type) {
        return createTickerHelper(type, HiveAltar.ALTAR_BE.get(), level.isClientSide ? HiveAltarBlockEntity::clientTick : HiveAltarBlockEntity::tick);
    }

    @Override public InteractionResult use(BlockState s, Level level, BlockPos pos, Player p, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (s.getValue(FORMING)) return InteractionResult.CONSUME;   // nothing to take or put while the upgrade plays
        if (!(level.getBlockEntity(pos) instanceof HiveAltarBlockEntity be)) return InteractionResult.PASS;
        ItemStack held = p.getItemInHand(hand);
        // Mystical Agriculture's wand starts it, as on their altar
        var id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(held.getItem());
        if (id != null && id.getNamespace().equals("mysticalagriculture") && id.getPath().endsWith("wand")) { be.activate(); return InteractionResult.SUCCESS; }
        if (!be.output().isEmpty()) {
            if (!p.getInventory().add(be.output().copy())) p.drop(be.output().copy(), false);
            be.setOutput(ItemStack.EMPTY);
            return InteractionResult.SUCCESS;
        }
        return HivePedestalBlock.swap(level, pos, p, hand, be);
    }

    /** Breaking it gives back both stacks, the Core and the Mystical Agriculture altar it was made from. */
    @Override public void onRemove(BlockState s, Level level, BlockPos pos, BlockState ns, boolean moving) {
        if (!s.is(ns.getBlock()) && !HiveAltarCoreItem.SWAPPING) {
            boolean upgraded = level.getBlockEntity(pos) instanceof HiveAltarBlockEntity u && u.upgraded;
            if (level.getBlockEntity(pos) instanceof HiveAltarBlockEntity be) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, be.stack());
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, be.output());
            }
            if (!moving && upgraded) {
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, new ItemStack(HiveAltar.CORE.get()));
                Block ma = HiveAltar.maBlock("infusion_altar");
                if (ma != null) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, new ItemStack(ma));
            }
        }
        super.onRemove(s, level, pos, ns, moving);
    }
}
