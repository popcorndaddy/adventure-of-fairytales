package com.aof.mysticalbees.species;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Wild Pollen (from Meadow Combs), owner 20 Dec "Add the uses": used on a small flower it gives you another of that
 * flower; used on grass, ferns or tall flowers it works like bone meal. It does nothing to crops, so it stays a
 * meadow item rather than a second bone meal.
 */
public class WildPollenItem extends MysticalBees.TipItem {
    public WildPollenItem(Properties p) {
        super(p, "tooltip.mysticalbees.wild_pollen");
    }

    /** Grass and flowers Wild Pollen works on like bone meal. */
    static boolean meadowPlant(BlockState s) {
        return s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.GRASS) || s.is(Blocks.FERN) || s.is(BlockTags.TALL_FLOWERS);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockState state = level.getBlockState(pos);
        ItemStack stack = ctx.getItemInHand();
        if (state.is(BlockTags.SMALL_FLOWERS)) {
            if (!level.isClientSide) {
                Block.popResource(level, pos, new ItemStack(state.getBlock()));
                level.levelEvent(1505, pos, 0);   // bone meal sparkles
                if (ctx.getPlayer() == null || !ctx.getPlayer().getAbilities().instabuild) stack.shrink(1);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (meadowPlant(state) && BoneMealItem.applyBonemeal(stack, level, pos, ctx.getPlayer())) {
            if (!level.isClientSide) level.levelEvent(1505, pos, 0);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }
}
