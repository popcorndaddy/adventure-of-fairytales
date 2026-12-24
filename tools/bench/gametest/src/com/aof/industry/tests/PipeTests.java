package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.machine.MechanicalPressBlockEntity;
import com.aof.industry.pipe.ItemPipeBlock;
import com.aof.industry.pipe.ItemPipeBlockEntity;
import com.aof.industry.pipe.Link;
import com.aof.industry.pipe.SideMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Item Pipes in a real world. */
public class PipeTests {
    private static final BlockPos A = new BlockPos(0, 2, 3), B = new BlockPos(5, 2, 3);
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    private static Container box(GameTestHelper h, BlockPos p) { h.setBlock(p, Blocks.BARREL); return (Container) h.getBlockEntity(p); }
    private static int count(Container c, Item i) { return c.countItem(i); }
    /** Barrel, four pipes, barrel; the first end set to Output. */
    private static void run(GameTestHelper h) {
        for (int x = 1; x < 5; x++) h.setBlock(new BlockPos(x, 2, 3), Registry.ITEM_PIPE.get());
        pipe(h, 1).setMode(Direction.WEST, SideMode.OUTPUT);
    }
    private static ItemPipeBlockEntity pipe(GameTestHelper h, int x) { return (ItemPipeBlockEntity) h.getBlockEntity(new BlockPos(x, 2, 3)); }
    private static Link link(GameTestHelper h, int x, Direction d) { return ItemPipeBlock.link(h.getBlockState(new BlockPos(x, 2, 3)), d); }
    private static int moving(GameTestHelper h) { int n = 0; for (int x = 1; x < 5; x++) if (h.getBlockState(new BlockPos(x, 2, 3)).getBlock() instanceof ItemPipeBlock) for (var t : pipe(h, x).trips()) n += t.stack.getCount(); return n; }

    @InGame(ticks = 300)
    public static void pipeMovesEverything(GameTestHelper h) {
        Container a = box(h, A), b = box(h, B); run(h); a.setItem(0, new ItemStack(Items.IRON_INGOT, 20));
        is(link(h, 1, Direction.WEST) == Link.OUTPUT && link(h, 4, Direction.EAST) == Link.IMPORT && link(h, 2, Direction.EAST) == Link.PIPE, "the ends look wrong");
        for (int t = 5; t < 200; t += 5) h.runAfterDelay(t, () -> is(count(a, Items.IRON_INGOT) + count(b, Items.IRON_INGOT) + moving(h) == 20, "items were lost or copied"));
        h.runAfterDelay(200, () -> { is(count(b, Items.IRON_INGOT) == 20, "arrived: " + count(b, Items.IRON_INGOT)); h.succeed(); });
    }

    /** Owner, 24 Dec: a pipe on either half of a double chest reaches the whole chest. */
    @InGame(ticks = 300)
    public static void eitherHalfOfADoubleChestWorks(GameTestHelper h) {
        var chest = Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, Direction.EAST);
        h.setBlock(A, chest.setValue(net.minecraft.world.level.block.ChestBlock.TYPE, net.minecraft.world.level.block.state.properties.ChestType.RIGHT));
        h.setBlock(A.north(), chest.setValue(net.minecraft.world.level.block.ChestBlock.TYPE, net.minecraft.world.level.block.state.properties.ChestType.LEFT));
        Container far = (Container) h.getBlockEntity(A.north()), b = box(h, B); run(h);
        far.setItem(3, new ItemStack(Items.IRON_INGOT, 12));                      // in the half the pipe doesn't touch
        h.runAfterDelay(250, () -> { is(count(b, Items.IRON_INGOT) == 12, "the far half's iron arrived: " + count(b, Items.IRON_INGOT)); h.succeed(); });
    }

    /** Owner, 24 Dec: a chest full of things with nowhere to go doesn't hide the one thing that has somewhere. */
    @InGame(ticks = 300)
    public static void itFindsWhatHasSomewhereToGo(GameTestHelper h) {
        Container a = box(h, A), b = box(h, B); run(h);
        Item[] stuck = {Items.DIRT, Items.SAND, Items.GRAVEL, Items.CLAY_BALL, Items.FLINT, Items.BONE, Items.STRING, Items.FEATHER, Items.LEATHER, Items.PAPER, Items.SUGAR};
        for (int i = 0; i < stuck.length; i++) a.setItem(i, new ItemStack(stuck[i], 4));
        a.setItem(20, new ItemStack(Items.IRON_INGOT, 8));
        FilterTests.label(h, B, Direction.WEST, Items.IRON_INGOT);
        h.runAfterDelay(250, () -> { is(count(b, Items.IRON_INGOT) == 8 && count(b, Items.DIRT) == 0, "only the iron went: " + count(b, Items.IRON_INGOT)); h.succeed(); });
    }

    @InGame(ticks = 200)
    public static void nothingMovesUntilAnEndIsOutput(GameTestHelper h) {
        Container a = box(h, A); box(h, B); run(h); pipe(h, 1).setMode(Direction.WEST, SideMode.IMPORT); a.setItem(0, new ItemStack(Items.IRON_INGOT, 20));
        h.runAfterDelay(100, () -> { is(count(a, Items.IRON_INGOT) == 20, "items moved by themselves"); h.succeed(); });
    }

    @InGame(ticks = 400)
    public static void aFullChestStopsThePipeAndLosesNothing(GameTestHelper h) {
        Container a = box(h, A), b = box(h, B); run(h);
        for (int i = 0; i < 26; i++) b.setItem(i, new ItemStack(Items.DIRT, 64));
        b.setItem(26, new ItemStack(Items.IRON_INGOT, 60)); a.setItem(0, new ItemStack(Items.IRON_INGOT, 20));
        h.runAfterDelay(150, () -> { is(count(b, Items.IRON_INGOT) == 64 && count(a, Items.IRON_INGOT) == 16 && moving(h) == 0, count(a, Items.IRON_INGOT) + " / " + moving(h) + " / " + count(b, Items.IRON_INGOT)); b.setItem(0, ItemStack.EMPTY); });
        h.runAfterDelay(350, () -> { is(count(b, Items.IRON_INGOT) == 80, "it should carry on once there's room: " + count(b, Items.IRON_INGOT)); h.succeed(); });
    }

    @InGame(ticks = 300)
    public static void aChestThatFillsUpOnTheWaySendsItemsHome(GameTestHelper h) {
        Container a = box(h, A), b = box(h, B); run(h); a.setItem(0, new ItemStack(Items.IRON_INGOT, 4));
        h.runAfterDelay(15, () -> { is(moving(h) == 4, "4 should be on their way, " + moving(h)); for (int i = 0; i < 27; i++) b.setItem(i, new ItemStack(Items.DIRT, 64)); });
        h.runAfterDelay(120, () -> { is(count(a, Items.IRON_INGOT) + moving(h) == 4 && count(a, Items.IRON_INGOT) == 4, "home: " + count(a, Items.IRON_INGOT) + ", moving: " + moving(h)); h.succeed(); });
    }

    @InGame(ticks = 200)
    public static void breakingAPipeDropsWhatItCarried(GameTestHelper h) {
        Container a = box(h, A), b = box(h, B); run(h); a.setItem(0, new ItemStack(Items.IRON_INGOT, 4));
        h.runAfterDelay(15, () -> { is(moving(h) == 4, "4 should be on their way"); h.setBlock(new BlockPos(3, 2, 3), Blocks.AIR); });
        h.runAfterDelay(60, () -> { h.assertItemEntityCountIs(Items.IRON_INGOT, new BlockPos(2, 2, 3), 5, 4); is(count(a, Items.IRON_INGOT) + count(b, Items.IRON_INGOT) == 0, "copied"); h.succeed(); });        // dropped items can drift over 3 blocks, so look 5 round
    }

    /** Barrel to press (through its side) to barrel: ingots go in, coal stays behind, plates come out. */
    @InGame(ticks = 500)
    public static void pipesFeedAndEmptyAPress(GameTestHelper h) {
        Container a = box(h, A), b = box(h, B); BlockPos at = new BlockPos(2, 2, 3);
        h.setBlock(at, Registry.MECHANICAL_PRESS.get()); var p = (MechanicalPressBlockEntity) h.getBlockEntity(at); for (int t = 1; t < 418; t++) h.runAfterDelay(t, () -> p.turn(Direction.UP, 10));
        for (int x : new int[]{1, 3, 4}) h.setBlock(new BlockPos(x, 2, 3), Registry.ITEM_PIPE.get());
        pipe(h, 1).setMode(Direction.WEST, SideMode.OUTPUT); pipe(h, 3).setMode(Direction.WEST, SideMode.OUTPUT);
        a.setItem(0, new ItemStack(Items.IRON_INGOT, 3)); a.setItem(1, new ItemStack(Items.COAL, 2));
        h.runAfterDelay(460, () -> {
            is(count(b, Registry.IRON_PLATE.get()) == 3, "plates delivered: " + count(b, Registry.IRON_PLATE.get()));
            is(count(b, Items.IRON_INGOT) + count(b, Items.COAL) == 0, "the pipe took ingots back out"); is(count(a, Items.COAL) == 2, "coal went to a press that burns none");
            is(p.getItem(1).isEmpty(), "something landed on the shape plate's place"); h.succeed();
        });
    }

    @InGame(ticks = 100)
    public static void wrenchOnPipes(GameTestHelper h) {
        box(h, A); box(h, B); run(h); pipe(h, 1).setMode(Direction.WEST, SideMode.IMPORT);
        var p = h.makeMockSurvivalPlayer(); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Registry.ARTIFICERS_WRENCH.get()));
        BlockPos one = new BlockPos(1, 2, 3); Vec3 mouth = Vec3.atCenterOf(h.absolutePos(one)).add(-0.4, 0.3, 0);
        RotationTests.click(h, p, one, Direction.UP, mouth); is(link(h, 1, Direction.WEST) == Link.OUTPUT, "first click: Output");
        RotationTests.click(h, p, one, Direction.UP, mouth); is(link(h, 1, Direction.WEST) == Link.NONE, "second click: off");
        RotationTests.click(h, p, one, Direction.WEST); is(link(h, 1, Direction.WEST) == Link.IMPORT, "third click: Import");
        Vec3 join = Vec3.atCenterOf(h.absolutePos(one)).add(0.4, 0.18, 0);
        RotationTests.click(h, p, one, Direction.UP, join); is(link(h, 1, Direction.EAST) == Link.NONE && link(h, 2, Direction.WEST) == Link.NONE, "both pipes should come apart");
        BlockPos two = new BlockPos(2, 2, 3);
        RotationTests.click(h, p, two, Direction.WEST); is(link(h, 1, Direction.EAST) == Link.PIPE && link(h, 2, Direction.WEST) == Link.PIPE, "and join again from the other side");
        p.setShiftKeyDown(true); RotationTests.click(h, p, two, Direction.UP);
        h.assertBlockPresent(Blocks.AIR, two); is(p.getInventory().countItem(Registry.ITEM_PIPE.get().asItem()) == 1, "sneaking should pick the pipe up");
        h.succeed();
    }

    @InGame(ticks = 100)
    public static void modesAndItemsAreSaved(GameTestHelper h) {
        Container a = box(h, A); box(h, B); run(h); a.setItem(0, new ItemStack(Items.IRON_INGOT, 4));
        h.runAfterDelay(15, () -> {
            var tag = pipe(h, 1).saveWithoutMetadata(); var copy = new ItemPipeBlockEntity(h.absolutePos(new BlockPos(1, 2, 3)), h.getBlockState(new BlockPos(1, 2, 3))); copy.load(tag);
            is(copy.mode(Direction.WEST) == SideMode.OUTPUT && copy.trips().size() == 1 && copy.trips().get(0).stack.getCount() == 4, "not saved"); h.succeed();
        });
    }
}
