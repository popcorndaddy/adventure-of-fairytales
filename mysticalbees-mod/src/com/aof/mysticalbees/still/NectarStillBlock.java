package com.aof.mysticalbees.still;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.fluids.FluidUtil;
import org.joml.Vector3f;

/**
 * The Nectar Still. No screen: right-click honey, an essence or gunpowder in; right-click with a glass bottle to take a
 * tonic; sneak with an empty hand to take the essence, gunpowder and spare bottles back. Honey buckets pour in too.
 */
public class NectarStillBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    static final VoxelShape SHAPE = Shapes.or(Block.box(0.5, 0, 0.5, 15.5, 4, 15.5), Block.box(3, 4, 3, 13, 11, 13), Block.box(4.25, 11, 4.25, 11.75, 16, 11.75));

    public NectarStillBlock() {
        super(Properties.of().strength(2.0f, 6f).requiresCorrectToolForDrops().sound(SoundType.COPPER).noOcclusion()
                .lightLevel(s -> 0));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new NectarStillBlockEntity(p, s); }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return SHAPE; }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState s, BlockEntityType<T> type) {
        return level.isClientSide ? null : createTickerHelper(type, Still.STILL_BE.get(), NectarStillBlockEntity::tick);
    }

    @Override public InteractionResult use(BlockState s, Level level, BlockPos pos, Player p, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof NectarStillBlockEntity be)) return InteractionResult.PASS;
        ItemStack held = p.getItemInHand(hand);
        if (FluidUtil.interactWithFluidHandler(p, hand, level, pos, hit.getDirection())) return InteractionResult.sidedSuccess(level.isClientSide);
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (held.is(Items.GLASS_BOTTLE) && be.waiting() > 0) {
            ItemStack tonic = be.takeTonic();
            if (!p.getAbilities().instabuild) held.shrink(1);
            if (!p.getInventory().add(tonic)) p.drop(tonic, false);
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1f, 1f);
            return InteractionResult.SUCCESS;
        }
        if (held.isEmpty()) {
            if (!p.isShiftKeyDown()) return InteractionResult.PASS;
            ItemStack back = be.takeBack();
            if (!back.isEmpty() && !p.getInventory().add(back)) p.drop(back, false);
            return InteractionResult.SUCCESS;
        }
        boolean honeyBottle = held.is(Items.HONEY_BOTTLE);
        ItemStack one = held.copyWithCount(honeyBottle ? 1 : held.getCount());
        ItemStack rest = be.insert(one, false, false);
        int used = one.getCount() - rest.getCount();
        if (used <= 0) return InteractionResult.PASS;
        if (!p.getAbilities().instabuild) held.shrink(used);
        if (honeyBottle) {
            if (!p.getInventory().add(new ItemStack(Items.GLASS_BOTTLE))) p.drop(new ItemStack(Items.GLASS_BOTTLE), false);
            level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1f, 1f);
        } else level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.3f, 1.6f);
        return InteractionResult.SUCCESS;
    }

    /** While it brews, bubbles rise from the pot and coloured steam from the neck. */
    @Override public void animateTick(BlockState s, Level level, BlockPos pos, RandomSource r) {
        if (!(level.getBlockEntity(pos) instanceof NectarStillBlockEntity be) || be.brewing() == null) return;
        double x = pos.getX() + 0.5, y = pos.getY(), z = pos.getZ() + 0.5;
        int c = be.liquidColour();
        Vector3f col = new Vector3f(((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f);
        if (r.nextInt(2) == 0) level.addParticle(new DustParticleOptions(col, 0.8f), x + (r.nextDouble() - 0.5) * 0.2, y + 1.0, z + (r.nextDouble() - 0.5) * 0.2, 0, 0.04, 0);
        if (r.nextInt(5) == 0) level.addParticle(ParticleTypes.BUBBLE_POP, x + (r.nextDouble() - 0.5) * 0.3, y + 0.85, z + (r.nextDouble() - 0.5) * 0.3, 0, 0.02, 0);
        if (r.nextInt(30) == 0) level.playLocalSound(x, y + 0.5, z, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.3f, 0.9f + r.nextFloat() * 0.3f, false);
    }

    @Override public void onRemove(BlockState s, Level level, BlockPos pos, BlockState ns, boolean moving) {
        if (!s.is(ns.getBlock()) && level.getBlockEntity(pos) instanceof NectarStillBlockEntity be)
            for (ItemStack st : be.contents()) Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, st);
        super.onRemove(s, level, pos, ns, moving);
    }
}
