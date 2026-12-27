package com.aof.mysticalbees.shrine;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The Shrine Core's item. Holding it shows the whole shrine's outline where it would go (ShrineGhost); like the Rune
 * Core, the floor sits on the ground you look at and the Core goes on top of it, and on a floor already laid the Core
 * goes on that. The Core never places the other blocks.
 */
public class ShrineCoreItem extends DoubleHighBlockItem {
    public ShrineCoreItem() { super(Shrine.CORE.get(), new Item.Properties().stacksTo(1)); }

    /** Where the Core goes for a click at {@code clicked}: on a flagstone floor, right there; otherwise one block up. */
    public static BlockPos raised(BlockGetter level, BlockPos clicked) {
        return level.getBlockState(clicked.below()).is(Shrine.FLAGSTONE.get()) ? clicked : clicked.above();
    }

    @Override @Nullable public BlockPlaceContext updatePlacementContext(BlockPlaceContext c) {
        BlockPos at = raised(c.getLevel(), c.getClickedPos());
        if (at.equals(c.getClickedPos())) return c;
        if (!c.getLevel().getBlockState(at).canBeReplaced()) return null;
        return BlockPlaceContext.at(c, at, c.getClickedFace());
    }

    @Override public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> list, TooltipFlag flag) {
        com.aof.mysticalbees.MysticalBees.tip(list, "tooltip.mysticalbees.shrine_core");
    }
}
