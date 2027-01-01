package com.aof.industry.tank;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.fluids.FluidUtil;

import javax.annotation.Nullable;

/**
 * A tank (Ch 14, look approved 23 Dec: slim glass in a dark metal frame, a step wider each tier, Copper 8 px, Emberbrass 10,
 * Moonsilver 12). Holds one liquid, keeps it when broken, and moves up a tier in a crafting grid with what it holds. Buckets and
 * pipes fill and empty it. With liquid experience: right-click with an empty hand to take what you need for your next level (hold
 * it to keep going), a glass bottle for a Bottle o' Enchanting, a Bottle o' Enchanting to pour one in; orbs landing on top go in.
 * Sneak-right-click with an empty hand takes a Wisdom Sigil off.
 */
public class TankBlock extends BaseEntityBlock {
    public final int tier;
    private final VoxelShape shape;
    public TankBlock(int tier, Properties p) {
        super(p); this.tier = tier;
        double h = width() / 2.0; shape = Block.box(8 - h, 0, 8 - h, 8 + h, 16, 8 + h);
    }
    /** How wide, in pixels: 8, 10, 12. */
    public int width() { return Math.min(12, 8 + 2 * tier); }
    @Override public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shape; }
    @Override public RenderShape getRenderShape(BlockState s) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new TankBlockEntity(p, s); }
    @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return l.isClientSide ? null : createTickerHelper(t, Registry.TANK_BE.get(), TankBlockEntity::serverTick);
    }
    @Override public boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override public int getAnalogOutputSignal(BlockState s, Level l, BlockPos p) {
        return l.getBlockEntity(p) instanceof TankBlockEntity t && t.tank().getFluidAmount() > 0 ? 1 + 14 * t.tank().getFluidAmount() / t.tank().getCapacity() : 0;
    }

    @Override public InteractionResult use(BlockState s, Level level, BlockPos pos, Player who, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof TankBlockEntity t)) return InteractionResult.PASS;
        ItemStack held = who.getItemInHand(hand);
        if (held.isEmpty() && who.isShiftKeyDown() && t.wisdom()) {                 // the Wisdom Sigil comes off
            if (!level.isClientSide) {
                t.setWisdom(false); who.getInventory().placeItemBackInInventory(new ItemStack(Registry.WISDOM_SIGIL.get()));
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_BREAK, SoundSource.BLOCKS, 0.7f, 1.4f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.is(Items.GLASS_BOTTLE) && t.experience() >= TankRules.BOTTLE_POINTS) {
            if (!level.isClientSide) {
                t.takeExperience(TankRules.BOTTLE_POINTS);
                if (!who.getAbilities().instabuild) held.shrink(1);
                who.getInventory().placeItemBackInInventory(new ItemStack(Items.EXPERIENCE_BOTTLE));
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.8f, 1.2f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.is(Items.EXPERIENCE_BOTTLE) && t.addExperience(TankRules.BOTTLE_POINTS, true) == TankRules.BOTTLE_POINTS) {
            if (!level.isClientSide) {
                t.addExperience(TankRules.BOTTLE_POINTS, false);
                if (!who.getAbilities().instabuild) held.shrink(1);
                who.getInventory().placeItemBackInInventory(new ItemStack(Items.GLASS_BOTTLE));
                level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 0.8f, 1.2f);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.isEmpty() && t.experience() > 0) {                                // one level at a time; holding right-click repeats
            if (!level.isClientSide) {
                int want = TankRules.toNextLevel(who.experienceLevel, who.experienceProgress);
                int got = t.takeExperience(want);
                if (got > 0) { who.giveExperiencePoints(got); level.playSound(null, pos, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.PLAYERS, 0.5f, 0.9f + level.random.nextFloat() * 0.3f); }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (FluidUtil.interactWithFluidHandler(who, hand, level, pos, hit.getDirection())) return InteractionResult.sidedSuccess(level.isClientSide);
        return held.isEmpty() ? InteractionResult.PASS : InteractionResult.sidedSuccess(level.isClientSide && FluidUtil.getFluidHandler(held).isPresent());
    }
}
