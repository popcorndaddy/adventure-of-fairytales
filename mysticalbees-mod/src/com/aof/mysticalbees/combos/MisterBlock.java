package com.aof.mysticalbees.combos;

import com.aof.mysticalbees.species.SpeciesItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Mister (steam garden): a honey-wood foot, a copper pipe and a glass globe holding Mist Pollen, with two spray
 * arms on top (owner, 22 Dec: copper). Fed by hand or by hopper, it keeps every crop in a 5 by 5 patch around it
 * Thriving while it has pollen; one pollen lasts 5 minutes. No screen (owner's rule 26): right-click with Mist Pollen
 * to load it, with an empty hand to take the pollen back out. MISTING shows the globe full and spins the arms.
 */
public class MisterBlock extends Block implements EntityBlock {
    public static final BooleanProperty MISTING = BooleanProperty.create("misting");
    private static final VoxelShape SHAPE = Shapes.or(box(3, 0, 3, 13, 2, 13), box(7, 2, 7, 9, 8, 9),
            box(3, 8, 3, 13, 9, 13), box(4, 9, 4, 12, 16, 12));

    public MisterBlock() {
        super(Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(1.5F, 6F).sound(SoundType.COPPER).noOcclusion());
        registerDefaultState(stateDefinition.any().setValue(MISTING, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(MISTING); }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter g, BlockPos p, CollisionContext c) { return SHAPE; }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new MisterBlockEntity(pos, state); }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide || type != SpeciesItems.MISTER_BE.get() ? null
                : (l, p, s, be) -> MisterBlockEntity.tick(l, p, s, (MisterBlockEntity) be);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof MisterBlockEntity m)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        if (held.is(SpeciesItems.MIST_POLLEN.get())) {
            int took = m.add(held.getCount(), level.isClientSide);
            if (took <= 0) return InteractionResult.PASS;
            if (!level.isClientSide) {
                if (!player.getAbilities().instabuild) held.shrink(took);
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.7F, 1.3F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.isEmpty() && hand == InteractionHand.MAIN_HAND && m.stored() > 0) {
            if (!level.isClientSide) {
                player.getInventory().placeItemBackInInventory(new ItemStack(SpeciesItems.MIST_POLLEN.get(), m.takeAll()));
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.7F, 1.3F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof MisterBlockEntity m && m.stored() > 0)
            Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                    new ItemStack(SpeciesItems.MIST_POLLEN.get(), m.takeAll()));
        super.onRemove(state, level, pos, newState, moving);
    }

    /** A little mist drifts from the nozzle while it works. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource r) {
        if (!state.getValue(MISTING)) return;
        for (int i = 0; i < 2; i++) {
            double a = r.nextDouble() * Math.PI * 2, d = 0.15 + r.nextDouble() * 0.3;
            level.addParticle(ParticleTypes.CLOUD, pos.getX() + 0.5 + Math.cos(a) * d, pos.getY() + 1.1, pos.getZ() + 0.5 + Math.sin(a) * d,
                    Math.cos(a) * 0.03, -0.01, Math.sin(a) * 0.03);
        }
        if (r.nextInt(5) == 0)
            level.addParticle(ParticleTypes.FALLING_WATER, pos.getX() + 0.5 + (r.nextDouble() - 0.5) * 3, pos.getY() + 1.0,
                    pos.getZ() + 0.5 + (r.nextDouble() - 0.5) * 3, 0, 0, 0);
    }
}
