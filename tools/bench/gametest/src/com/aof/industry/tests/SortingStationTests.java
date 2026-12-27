package com.aof.industry.tests;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;

import com.aof.industry.Registry;
import com.aof.industry.sorting.SortRules;
import com.aof.industry.sorting.SortingStationBlock;
import com.aof.industry.sorting.SortingStationBlockEntity;
import com.aof.industry.conveyor.ConveyorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/**
 * The Sorting Station in a real world. Station facing north at (2,1,2)-(3,2,2); pillar 0's end faces west at (1,1,2).
 * A pipe runs from there south past two barrels: X at (0,1,3) and Y at (0,1,4).
 */
public class SortingStationTests {
    private static final BlockPos C = new BlockPos(2, 1, 2), X = new BlockPos(0, 1, 3), Y = new BlockPos(0, 1, 4);
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    private static SortingStationBlockEntity station(GameTestHelper h) {
        var s = Registry.SORTING_STATION.get().defaultBlockState().setValue(SortingStationBlock.FACING, Direction.NORTH);
        for (int part = 0; part < 4; part++) h.setBlock(SortingStationBlock.partPos(C, Direction.NORTH, part), s.setValue(SortingStationBlock.PART, part));
        return (SortingStationBlockEntity) h.getBlockEntity(C);
    }
    private static Container barrel(GameTestHelper h, BlockPos p, Item i, int n) {
        h.setBlock(p, Blocks.BARREL); Container c = (Container) h.getBlockEntity(p);
        if (i != null) c.setItem(0, new ItemStack(i, n));
        return c;
    }
    private static void pipes(GameTestHelper h) { for (int z = 2; z <= 4; z++) h.setBlock(new BlockPos(1, 1, z), Registry.ITEM_PIPE.get()); }
    private static void give(SortingStationBlockEntity s, ItemStack... st) { for (int i = 0; i < st.length; i++) s.setItem(i, st[i]); }

    @InGame(ticks = 400, batch = "sorting")
    public static void eachItemGoesWhereItLives(GameTestHelper h) {
        var s = station(h); Container x = barrel(h, X, Items.IRON_INGOT, 1), y = barrel(h, Y, Items.COAL, 1); pipes(h);
        give(s, new ItemStack(Items.IRON_INGOT, 20), new ItemStack(Items.COAL, 10));
        h.runAfterDelay(380, () -> {
            is(x.countItem(Items.IRON_INGOT) == 21 && y.countItem(Items.COAL) == 11, "iron " + x.countItem(Items.IRON_INGOT) + " / coal " + y.countItem(Items.COAL));
            is(x.countItem(Items.COAL) == 0 && y.countItem(Items.IRON_INGOT) == 0 && s.isEmpty(), "something went to the wrong place or stayed");
            h.succeed();
        });
    }

    @InGame(ticks = 300, batch = "sorting")
    public static void aNewItemJoinsItsFamily(GameTestHelper h) {
        var s = station(h); Container x = barrel(h, X, Items.OAK_LOG, 5), y = barrel(h, Y, Items.COBBLESTONE, 5); pipes(h);
        give(s, new ItemStack(Items.CRIMSON_STEM, 8));                            // owner: stems that make planks are wood
        h.runAfterDelay(280, () -> { is(x.countItem(Items.CRIMSON_STEM) == 8 && y.countItem(Items.CRIMSON_STEM) == 0, "stems went to " + x.countItem(Items.CRIMSON_STEM) + " / " + y.countItem(Items.CRIMSON_STEM)); h.succeed(); });
    }

    @InGame(ticks = 200, batch = "sorting")
    public static void withNoHomeItWaitsAndSaysSo(GameTestHelper h) {
        var s = station(h); barrel(h, X, Items.IRON_INGOT, 1); barrel(h, Y, Items.COAL, 1); pipes(h);
        give(s, new ItemStack(Items.FEATHER, 3));
        h.runAfterDelay(150, () -> {
            is(s.countItem(Items.FEATHER) == 3, "the feathers should wait");
            is(s.notices().stream().anyMatch(n -> n.item() == Items.FEATHER && n.why() == SortRules.Why.WAIT), "no notice: " + s.notices());
            h.succeed();
        });
    }

    @InGame(ticks = 300, batch = "sorting")
    public static void aFullChestOverflowsNextDoor(GameTestHelper h) {
        var s = station(h); Container x = barrel(h, X, null, 0); Container y = barrel(h, Y, null, 0); pipes(h);
        for (int i = 0; i < 27; i++) x.setItem(i, new ItemStack(Items.IRON_INGOT, 64));
        give(s, new ItemStack(Items.IRON_INGOT, 10));
        h.runAfterDelay(280, () -> { is(y.countItem(Items.IRON_INGOT) == 10 && s.isEmpty(), "overflow: " + y.countItem(Items.IRON_INGOT)); h.succeed(); });
    }

    @InGame(ticks = 200, batch = "sorting")
    public static void aFullChestWithNowhereToOverflowIsShownInRed(GameTestHelper h) {
        var s = station(h); Container x = barrel(h, X, null, 0); barrel(h, Y, Items.COAL, 1); pipes(h);
        for (int i = 0; i < 27; i++) x.setItem(i, new ItemStack(Items.IRON_INGOT, 64));
        give(s, new ItemStack(Items.IRON_INGOT, 10));
        h.runAfterDelay(150, () -> {
            is(s.countItem(Items.IRON_INGOT) == 10, "it should wait");
            is(s.notices().stream().anyMatch(n -> n.why() == SortRules.Why.FULL && h.absolutePos(X).equals(n.at())), "no full notice: " + s.notices());
            h.succeed();
        });
    }

    @InGame(ticks = 500, batch = "sorting")
    public static void aChestThatRanDryIsStillHome(GameTestHelper h) {
        var s = station(h); Container x = barrel(h, X, Items.IRON_INGOT, 1), y = barrel(h, Y, Items.COAL, 1); pipes(h);
        give(s, new ItemStack(Items.IRON_INGOT, 4));
        h.runAfterDelay(200, () -> { is(x.countItem(Items.IRON_INGOT) == 5, "first lot: " + x.countItem(Items.IRON_INGOT)); x.clearContent(); give(s, new ItemStack(Items.IRON_INGOT, 6)); });
        h.runAfterDelay(450, () -> { is(x.countItem(Items.IRON_INGOT) == 6 && y.countItem(Items.IRON_INGOT) == 0, "home kept: " + x.countItem(Items.IRON_INGOT)); h.succeed(); });
    }

    @InGame(ticks = 400, batch = "sorting")
    public static void itSendsDownABeltToo(GameTestHelper h) {
        var s = station(h);                                                        // pillar 1's end faces east at (4,1,2)
        for (int x = 4; x <= 5; x++) h.setBlock(new BlockPos(x, 1, 2), Registry.CONVEYOR.get().defaultBlockState().setValue(ConveyorBlock.FACING, Direction.EAST).setValue(ConveyorBlock.SHAPE, 0));
        h.setBlock(new BlockPos(6, 1, 2), Blocks.CHEST); Container c = (Container) h.getBlockEntity(new BlockPos(6, 1, 2)); c.setItem(0, new ItemStack(Items.APPLE, 1));
        give(s, new ItemStack(Items.APPLE, 12));
        h.runAfterDelay(380, () -> { is(c.countItem(Items.APPLE) == 13 && s.isEmpty(), "apples in the chest: " + c.countItem(Items.APPLE)); h.succeed(); });
    }

    @InGame(ticks = 60, batch = "sorting")
    public static void hoppersCantReachIn(GameTestHelper h) {
        var s = station(h);
        is(!s.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER, Direction.UP).isPresent(), "it shouldn't offer its items");
        is(com.aof.industry.pipe.ItemPipeBlock.link(placePipe(h), Direction.EAST) == com.aof.industry.pipe.Link.OUTPUT, "a pipe on a pillar end should get an Output end");
        h.succeed();
    }
    @InGame(ticks = 400, batch = "sorting")
    public static void aFilterOnAChestDecides(GameTestHelper h) {
        var s = station(h); Container x = barrel(h, X, null, 0), y = barrel(h, Y, Items.IRON_INGOT, 1); pipes(h);
        var f = com.aof.industry.filter.ChestFilter.on(h.getLevel(), h.absolutePos(X), Direction.WEST);
        h.getLevel().addFreshEntity(f);
        var p = h.makeMockPlayer(); p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.COAL)); f.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND);
        is(f.filter().has(Items.COAL), "clicking with coal should set it");
        give(s, new ItemStack(Items.COAL, 5), new ItemStack(Items.IRON_INGOT, 5));
        h.runAfterDelay(380, () -> {
            is(x.countItem(Items.COAL) == 5 && x.countItem(Items.IRON_INGOT) == 0 && y.countItem(Items.IRON_INGOT) == 6, "coal to the filtered chest, iron home: " + x.countItem(Items.COAL) + " " + y.countItem(Items.IRON_INGOT));
            h.succeed();
        });
    }

    @InGame(ticks = 80, batch = "sorting")
    public static void aChestFilterFallsOffWithItsChest(GameTestHelper h) {
        barrel(h, X, null, 0);
        var f = com.aof.industry.filter.ChestFilter.on(h.getLevel(), h.absolutePos(X), Direction.WEST); h.getLevel().addFreshEntity(f);
        is(com.aof.industry.filter.ChestFilter.of(h.getLevel(), h.absolutePos(X)) != null, "the chest should report its filter");
        h.setBlock(X, Blocks.AIR);
        h.runAfterDelay(40, () -> {
            is(f.isRemoved(), "the filter should come off");
            is(!h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(h.absolutePos(X)).inflate(2), e -> e.getItem().is(Registry.ITEM_FILTER.get())).isEmpty(), "and drop");
            h.succeed();
        });
    }

    private static net.minecraft.world.level.block.state.BlockState placePipe(GameTestHelper h) {
        BlockPos p = new BlockPos(1, 1, 2); h.setBlock(p, Registry.ITEM_PIPE.get());
        var st = com.aof.industry.pipe.ItemPipeBlock.class; h.getLevel().neighborChanged(h.absolutePos(p), Blocks.AIR, h.absolutePos(C));
        return h.getBlockState(p);
    }

    @InGame(ticks = 300, batch = "sorting")
    public static void aBackpackHungOnTheGlassEmptiesAndComesBack(GameTestHelper h) {
        // owner, 26 Dec: "It sits on the glass while it empties", from either half of the glass; right-click again to take it back
        var s = station(h); Container x = barrel(h, X, Items.IRON_INGOT, 1); pipes(h);
        Item bp = BuiltInRegistries.ITEM.get(new ResourceLocation("sophisticatedbackpacks", "backpack"));
        if (bp == Items.AIR) { h.succeed(); return; }      // needs Sophisticated Backpacks: run the bench with WITH="<its jars>"
        ItemStack pack = new ItemStack(bp);
        pack.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(i -> i.insertItem(0, new ItemStack(Items.IRON_INGOT, 12), false));
        Player p = h.makeMockPlayer(); p.setItemInHand(InteractionHand.MAIN_HAND, pack);
        BlockPos other = SortingStationBlock.partPos(C, Direction.NORTH, 2), abs = h.absolutePos(other);   // the other pillar's half
        var hit = new BlockHitResult(Vec3.atCenterOf(abs), Direction.NORTH, abs, false);
        is(pack.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent(), "the bench's backpack has an inventory");
        var r = h.getLevel().getBlockState(abs).use(h.getLevel(), p, InteractionHand.MAIN_HAND, hit);
        is(p.getMainHandItem().isEmpty() && !s.pack().isEmpty(), "the backpack hangs on the glass from the second half: " + r + ", hand " + p.getMainHandItem() + ", hung " + s.pack());
        h.runAfterDelay(260, () -> {
            is(x.countItem(Items.IRON_INGOT) == 13, "it emptied and the iron was sorted: " + x.countItem(Items.IRON_INGOT));
            h.getLevel().getBlockState(abs).use(h.getLevel(), p, InteractionHand.MAIN_HAND, hit);
            is(p.getMainHandItem().is(bp) && s.pack().isEmpty(), "an empty hand on the glass takes it back");
            h.succeed();
        });
    }
}
