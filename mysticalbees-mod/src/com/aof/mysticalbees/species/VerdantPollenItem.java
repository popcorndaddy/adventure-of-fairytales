package com.aof.mysticalbees.species;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;

/**
 * Verdant Pollen (from Bloom Combs): a stronger fertiliser than bone meal. One use works like bone meal on the clicked
 * plant and on every plant around it in a 3x3 patch.
 */
public class VerdantPollenItem extends MysticalBees.TipItem {
    public VerdantPollenItem(Properties p) {
        super(p, "tooltip.mysticalbees.verdant_pollen");
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos centre = ctx.getClickedPos();
        if (!(level.getBlockState(centre).getBlock() instanceof BonemealableBlock)) return InteractionResult.PASS;
        boolean any = false;
        for (BlockPos p : BlockPos.betweenClosed(centre.offset(-1, 0, -1), centre.offset(1, 0, 1))) {
            if (!(level.getBlockState(p).getBlock() instanceof BonemealableBlock)) continue;
            ItemStack one = ctx.getItemInHand().copyWithCount(1);   // a throwaway stack, so one use costs one pollen
            if (BoneMealItem.applyBonemeal(one, level, p.immutable(), ctx.getPlayer())) {
                any = true;
                if (!level.isClientSide) level.levelEvent(1505, p, 0);
            }
        }
        if (!any) return InteractionResult.PASS;
        if (!level.isClientSide && (ctx.getPlayer() == null || !ctx.getPlayer().getAbilities().instabuild))
            ctx.getItemInHand().shrink(1);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
