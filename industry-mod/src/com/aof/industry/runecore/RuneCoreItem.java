package com.aof.industry.runecore;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

/**
 * The Rune Core's item. Its outline (shown while you hold it) puts the floor on the ground you're looking at, with the Core one block
 * up, so the Core is placed there too (owner, 25 Dec: "the outline sinks one block after placing"). On a floor already laid, it goes
 * straight on top of the flagstone, as before.
 */
public class RuneCoreItem extends BlockItem {
    public RuneCoreItem(Block b, Item.Properties p) { super(b, p); }

    /** Where the Core goes when clicked at {@code clicked}: one up unless it already stands on Core flagstone. */
    public static BlockPos raised(net.minecraft.world.level.BlockGetter level, BlockPos clicked) {
        return level.getBlockState(clicked.below()).is(Registry.CORE_FLAGSTONE.get()) ? clicked : clicked.above();
    }

    @Override @Nullable public BlockPlaceContext updatePlacementContext(BlockPlaceContext c) {
        BlockPos at = raised(c.getLevel(), c.getClickedPos());
        if (at.equals(c.getClickedPos())) return c;
        if (!c.getLevel().getBlockState(at).canBeReplaced()) return null;          // no room above: don't place it sunk instead
        return BlockPlaceContext.at(c, at, c.getClickedFace());
    }
}
