package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.quarry.QuarryControllerBlockEntity;
import com.aof.industry.quarry.QuarryPillarBlock;
import com.aof.industry.resonance.CellBlockEntity;
import com.aof.industry.tank.TankBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

/** Chapter 14: the controller goes down first and sets the area; pillars count only where its outline shows; a 2 x 2 Quarry one
 *  layer deep digs its blocks with a real pickaxe, throws the stone away (the ignore list) and puts the coal in the chest on the
 *  controller; the pickaxe wears 1 durability per 6 blocks; tanks bottle experience. */
public final class QuarryTests {
    private QuarryTests() {}
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    static final BlockPos CONTROLLER = new BlockPos(1, 2, 2);
    /** Where the outline puts the four pillars for the controller below (facing west, so the area lies east of it, width south). */
    static final BlockPos[] PILLARS = {new BlockPos(2, 2, 1), new BlockPos(2, 2, 4), new BlockPos(5, 2, 1), new BlockPos(5, 2, 4)};

    /** A controller facing west, set by typing to 2 wide, 2 long, 1 deep, offset 1: the pillars stand at PILLARS and the area is
     *  x 3..4, z 2..3 on layer y 1. */
    static QuarryControllerBlockEntity build(GameTestHelper h, int pillars) {
        h.setBlock(CONTROLLER, Registry.QUARRY_CONTROLLER.get().defaultBlockState().setValue(com.aof.industry.quarry.QuarryControllerBlock.FACING, Direction.WEST));
        var q = (QuarryControllerBlockEntity) h.getBlockEntity(CONTROLLER);
        var p = h.makeMockPlayer();
        q.press(10000 * (QuarryControllerBlockEntity.WIDTH + 1) + 2, p);
        q.press(10000 * (QuarryControllerBlockEntity.LENGTH + 1) + 2, p);
        q.press(10000 * (QuarryControllerBlockEntity.DEPTH + 1) + 1, p);
        q.press(10000 * (QuarryControllerBlockEntity.OFFSET + 1) + 1, p);
        var up = Registry.QUARRY_PILLAR.get().defaultBlockState().setValue(QuarryPillarBlock.FACING, Direction.UP);
        for (int i = 0; i < pillars; i++) h.setBlock(PILLARS[i], up);
        return q;
    }

    @InGame(ticks = 30)
    public static void pillarsCountOnlyWhereTheOutlineShows(GameTestHelper h) {
        var q = build(h, 1);
        var ar = q.area();
        is(ar.width() == 2 && ar.length() == 2 && q.depth() == 1 && q.offset() == 1, "the typed size took");
        int[] a = ar.a(); BlockPos want = h.absolutePos(PILLARS[0]);
        is(a[0] == want.getX() && a[1] == want.getY() && a[2] == want.getZ(), "the first pillar spot is where the outline shows: " + java.util.Arrays.toString(a));
        h.setBlock(new BlockPos(6, 2, 4), Registry.QUARRY_PILLAR.get().defaultBlockState().setValue(QuarryPillarBlock.FACING, Direction.UP));   // one off its spot
        boolean[] there = q.pillarsThere(ar);
        is(there[0] && !there[1] && !there[2] && !there[3], "only the pillar on its spot counts");
        q.press(10000 * (QuarryControllerBlockEntity.WIDTH + 1) + 9999, h.makeMockPlayer());
        is(q.width() == com.aof.industry.ServerConfig.QUARRY_MOST_SIZE.get(), "a typed size is held to the config's most");
        q.press(10000 * (QuarryControllerBlockEntity.WIDTH + 1) + 2, h.makeMockPlayer());
        h.runAfterDelay(21, () -> {
            is(q.status() == QuarryControllerBlockEntity.Status.PILLARS && q.pillarsPlaced() == 1, "it asks for the other three: " + q.status());
            h.succeed();
        });
    }

    @InGame(ticks = 400)
    public static void itDigsAndThrowsTheStoneAway(GameTestHelper h) {
        for (int x = 3; x <= 4; x++) for (int z = 2; z <= 3; z++) h.setBlock(new BlockPos(x, 1, z), x == 3 && z == 2 ? Blocks.COAL_ORE : Blocks.STONE);
        var q = build(h, 4);
        h.setBlock(new BlockPos(1, 3, 2), Blocks.CHEST);
        h.setBlock(new BlockPos(0, 2, 4), Registry.RESONANCE_CELL.get());
        ((CellBlockEntity) h.getBlockEntity(new BlockPos(0, 2, 4))).insert(10000, false);
        q.setPickaxe(new ItemStack(Items.DIAMOND_PICKAXE));
        q.press(QuarryControllerBlockEntity.START, h.makeMockPlayer());
        is(q.running(), "it starts: " + q.status());
        h.runAfterDelay(380, () -> {
            for (int x = 3; x <= 4; x++) for (int z = 2; z <= 3; z++) h.assertBlockPresent(Blocks.AIR, new BlockPos(x, 1, z));
            var chest = (ChestBlockEntity) h.getBlockEntity(new BlockPos(1, 3, 2));
            int coal = 0, stone = 0;
            for (int i = 0; i < chest.getContainerSize(); i++) { var s = chest.getItem(i); if (s.is(Items.COAL)) coal += s.getCount(); if (s.is(Items.COBBLESTONE)) stone += s.getCount(); }
            is(coal >= 1, "the coal went in the chest");
            is(stone == 0, "the stone was thrown away (on the ignore list by default)");
            is(!q.running() && q.status() == QuarryControllerBlockEntity.Status.DONE, "it's done: " + q.status());
            is(q.pickaxe().getDamageValue() == 0, "4 blocks don't wear it yet (1 durability per 6)");
            h.succeed();
        });
    }

    /** Owner, 23 Dec: no hidden store. With no Rune Core and no chest against the controller, it says so and won't start. */
    @InGame(ticks = 20)
    public static void itWontStartWithNowhereToPutItems(GameTestHelper h) {
        var q = build(h, 4);
        q.setPickaxe(new ItemStack(Items.DIAMOND_PICKAXE));
        q.press(QuarryControllerBlockEntity.START, h.makeMockPlayer());
        is(!q.running() && q.status() == QuarryControllerBlockEntity.Status.NO_STORAGE, "it asks for a chest: " + q.status());
        h.setBlock(new BlockPos(1, 3, 2), Blocks.CHEST);
        q.press(QuarryControllerBlockEntity.START, h.makeMockPlayer());
        is(q.running(), "with a chest on it, it starts: " + q.status());
        q.press(QuarryControllerBlockEntity.START, h.makeMockPlayer());
        h.succeed();
    }

    @InGame(ticks = 20)
    public static void theIgnoreListTakesItemsTagsAndMods(GameTestHelper h) {
        var q = build(h, 0);
        is(q.ignore("minecraft:gravel", true), "an item id goes on");
        is(q.ignore("#minecraft:logs", true), "a tag goes on");
        is(q.ignore("@minecraft", true), "a mod goes on");
        is(!q.ignore("minecraft:not_a_thing", true) && !q.ignore("@no_such_mod", true), "names that match nothing are refused");
        is(q.ignoreList().contains("minecraft:gravel") && q.ignore("minecraft:gravel", false) && !q.ignoreList().contains("minecraft:gravel"), "and comes off again");
        h.succeed();
    }

    @InGame(ticks = 20)
    public static void aTankBottlesExperience(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 2, 1);
        h.setBlock(at, Registry.COPPER_TANK.get());
        var t = (TankBlockEntity) h.getBlockEntity(at);
        is(t.addExperience(100, false) == 100 && t.tank().getFluidAmount() == 2000, "100 points are 2,000 mB");
        is(t.tank().getCapacity() == 8000, "a Copper Tank holds 8 buckets");
        is(t.addExperience(1000, false) == 300, "it takes only what fits");
        is(t.takeExperience(8) == 8 && t.experience() == 392, "a bottle's worth comes out");
        h.succeed();
    }
}
