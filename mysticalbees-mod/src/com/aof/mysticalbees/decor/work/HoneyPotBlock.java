package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The Honey Pot: a clay pot that holds 8 bottles of honey, and you can see the level through its mouth. Pour honey
 * bottles in and fill glass bottles back out; with an empty hand you take a spoonful, a small snack that also cures
 * poison, as a honey bottle does. Honey Taps and the Hand Honey Spinner fill a pot set under them, Productive Bees' and
 * Create's honey pipes can fill and empty it, and a comparator reads how full it is.
 */
public class HoneyPotBlock extends Block implements EntityBlock {
    static final VoxelShape SHAPE = box(3, 0, 3, 13, 12, 13);
    /** A spoonful: 2 hunger and a little saturation, for half a bottle of honey. */
    public static final int SPOON_FOOD = 2;
    public static final float SPOON_SATURATION = 0.2f;

    public HoneyPotBlock(Properties p) { super(p); }

    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }

    @Override public InteractionResult use(BlockState s, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof HoneyPotBlockEntity pot)) return InteractionResult.PASS;
        ItemStack held = player.getItemInHand(hand);
        if (held.is(Items.HONEY_BOTTLE)) {
            if (pot.room() < HoneyPotBlockEntity.BOTTLE) return InteractionResult.PASS;
            if (!level.isClientSide) {
                pot.fill(HoneyPotBlockEntity.BOTTLE);
                player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.GLASS_BOTTLE)));
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1f, 0.8f);
                level.gameEvent(player, GameEvent.FLUID_PLACE, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.is(Items.GLASS_BOTTLE)) {
            if (pot.honey < HoneyPotBlockEntity.BOTTLE) return InteractionResult.PASS;
            if (!level.isClientSide) {
                pot.drain(HoneyPotBlockEntity.BOTTLE);
                player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.HONEY_BOTTLE)));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1f, 0.8f);
                level.gameEvent(player, GameEvent.FLUID_PICKUP, pos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.isEmpty() && pot.honey >= HoneyPotBlockEntity.SPOON && (player.canEat(false) || player.hasEffect(MobEffects.POISON))) {
            if (!level.isClientSide) {
                pot.drain(HoneyPotBlockEntity.SPOON);
                player.getFoodData().eat(SPOON_FOOD, SPOON_SATURATION);
                player.removeEffect(MobEffects.POISON);
                level.playSound(null, pos, SoundEvents.HONEY_DRINK, SoundSource.PLAYERS, 0.8f, 1.1f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    @Override public boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override public int getAnalogOutputSignal(BlockState s, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof HoneyPotBlockEntity pot ? pot.signal() : 0;
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState s) { return new HoneyPotBlockEntity(pos, s); }
}
