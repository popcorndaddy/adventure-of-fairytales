package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.blueprint.Blueprint;
import com.aof.industry.blueprint.BlueprintItem;
import com.aof.industry.blueprint.BlueprintRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** Chapters 8 and 13: the Blueprints. Every ready-made one loads with materials; the Quill keeps building blocks and lights and
 *  leaves out chests; a captured Blueprint goes through its item data unchanged; turning it keeps every block. */
public final class BlueprintTests {
    private BlueprintTests() {}
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }

    @InGame(ticks = 20)
    public static void readyMadeLoad(GameTestHelper h) {
        var all = h.getLevel().getRecipeManager().getAllRecipesFor(Registry.BLUEPRINT_TYPE.get());
        is(all.size() == 18, "18 ready-made Blueprints, got " + all.size());
        is(all.stream().filter(BlueprintRecipe::found).count() == 7, "seven are found only");
        for (BlueprintRecipe r : all) {
            is(r.plan().blocks() > 100 && !r.plan().materials().isEmpty(), r.getId() + " has blocks and materials");
            is(!r.plan().materials().containsKey(Items.AIR), r.getId() + " needs nothing that can't be had");
        }
        var dock = h.getLevel().getRecipeManager().byKey(BlueprintItem.id("dock")).orElseThrow();
        is(((BlueprintRecipe) dock).plan().boats.size() == 3, "the Dock has three boats");
        h.succeed();
    }

    @InGame(ticks = 20)
    public static void quillKeepsBuildingBlocks(GameTestHelper h) {
        h.setBlock(new BlockPos(1, 1, 1), Blocks.STONE_BRICKS);
        h.setBlock(new BlockPos(2, 1, 1), Blocks.LANTERN);
        h.setBlock(new BlockPos(1, 2, 1), Blocks.OAK_STAIRS);
        h.setBlock(new BlockPos(3, 1, 1), Blocks.CHEST);
        h.setBlock(new BlockPos(3, 1, 2), Blocks.RED_CARPET);
        h.setBlock(new BlockPos(2, 1, 2), Blocks.POPPY);
        BlockPos low = h.absolutePos(new BlockPos(1, 1, 1));
        Blueprint b = Blueprint.capture(h.getLevel(), low, 3, 2, 2);
        is(b.blocks() == 3, "stone bricks, the lantern and the stairs; no chest, carpet or flower: " + b.blocks());
        ItemStack s = BlueprintItem.of(b);
        Blueprint back = BlueprintItem.plan(s, h.getLevel());
        is(back != null && back.blocks() == 3 && back.sx == 3 && back.sy == 2 && back.sz == 2, "the item keeps the Blueprint");
        is(back.at(0, 0, 0).is(Blocks.STONE_BRICKS) && back.at(1, 0, 0).is(Blocks.LANTERN), "blocks stay where they were");
        for (int q = 0; q < 4; q++) is(back.placed(BlockPos.ZERO, q).size() == 3, "turn " + q + " keeps every block");
        h.succeed();
    }
}
