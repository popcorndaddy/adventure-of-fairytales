package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.arm.TransferArmBlock;
import com.aof.industry.arm.TransferArmBlockEntity;
import com.aof.industry.conveyor.ConveyorBlock;
import com.aof.industry.conveyor.ConveyorBlockEntity;
import com.aof.industry.filter.ItemFilter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

/** Owner, 20 Dec: the Transfer Arm takes from behind and gives in front, no power. 22 Dec: up to 16 of one item a swing. */
public final class ArmTests {
    private ArmTests() {}
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    private static final BlockPos ARM = new BlockPos(2, 1, 2), BEHIND = new BlockPos(2, 1, 3), FRONT = new BlockPos(2, 1, 1);
    private static TransferArmBlockEntity arm(GameTestHelper h) {
        h.setBlock(ARM, Registry.TRANSFER_ARM.get().defaultBlockState().setValue(TransferArmBlock.FACING, Direction.NORTH));
        return (TransferArmBlockEntity) h.getBlockEntity(ARM);
    }
    private static Container chest(GameTestHelper h, BlockPos p, ItemStack... in) {
        h.setBlock(p, Blocks.CHEST); var c = (Container) h.getBlockEntity(p); for (int i = 0; i < in.length; i++) c.setItem(i, in[i]); return c;
    }

    @InGame(ticks = 320)
    public static void aHandfulASwingBehindToFront(GameTestHelper h) {
        var from = chest(h, BEHIND, new ItemStack(Items.APPLE, 40)); var to = chest(h, FRONT); arm(h);
        h.runAfterDelay(60, () -> is(to.countItem(Items.APPLE) == 0 || to.countItem(Items.APPLE) == 16, "16 at a time: " + to.countItem(Items.APPLE)));
        h.runAfterDelay(300, () -> { is(to.countItem(Items.APPLE) == 40 && from.countItem(Items.APPLE) == 0, "40 apples in three swings: " + to.countItem(Items.APPLE)); h.succeed(); });
    }

    @InGame(ticks = 160)
    public static void itCarriesOnlyWhatFitsInFront(GameTestHelper h) {
        var from = chest(h, BEHIND, new ItemStack(Items.APPLE, 20)); var to = chest(h, FRONT); var a = arm(h);
        for (int i = 1; i < 27; i++) to.setItem(i, new ItemStack(Items.DIRT, 64));
        to.setItem(0, new ItemStack(Items.APPLE, 59));
        h.runAfterDelay(140, () -> {
            is(to.countItem(Items.APPLE) == 64 && from.countItem(Items.APPLE) == 15, "only the 5 that fit: " + to.countItem(Items.APPLE) + " / " + from.countItem(Items.APPLE));
            is(a.held().isEmpty() && h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(FRONT)).inflate(1)).isEmpty(), "nothing held or dropped");
            h.succeed();
        });
    }

    @InGame(ticks = 260)
    public static void aFilterChoosesWhatMoves(GameTestHelper h) {
        var from = chest(h, BEHIND, new ItemStack(Items.APPLE, 3), new ItemStack(Items.BREAD, 3)); var to = chest(h, FRONT);
        var a = arm(h); var f = new ItemFilter(); f.add(new ItemStack(Items.BREAD)); f.toggle(Items.BREAD); a.setFilter(f);   // only bread, not all food
        h.runAfterDelay(240, () -> { is(to.countItem(Items.BREAD) == 3 && to.countItem(Items.APPLE) == 0, "only bread: " + to.countItem(Items.BREAD) + " bread, " + to.countItem(Items.APPLE) + " apples"); h.succeed(); });
    }

    @InGame(ticks = 300)
    public static void itWaitsWhenTheFrontIsFull(GameTestHelper h) {
        chest(h, BEHIND, new ItemStack(Items.APPLE, 2)); var to = chest(h, FRONT); var a = arm(h);
        for (int i = 0; i < 27; i++) to.setItem(i, new ItemStack(Items.DIRT, 64));
        h.runAfterDelay(80, () -> is(!a.busy() && a.held().isEmpty(), "it shouldn't pick up what it can't put down"));
        h.runAfterDelay(90, () -> to.setItem(0, ItemStack.EMPTY));
        h.runAfterDelay(250, () -> { is(to.countItem(Items.APPLE) == 2, "with room it carries on: " + to.countItem(Items.APPLE)); h.succeed(); });
    }

    @InGame(ticks = 120)
    public static void openAirSetsItDown(GameTestHelper h) {
        chest(h, BEHIND, new ItemStack(Items.APPLE)); h.setBlock(FRONT.below(), Blocks.STONE); arm(h);
        h.runAfterDelay(100, () -> {
            var got = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(FRONT)).inflate(0.5), e -> e.getItem().is(Items.APPLE));
            is(got.size() == 1, "the apple should be set down in front"); h.succeed();
        });
    }

    @InGame(ticks = 120)
    public static void redstoneHoldsItStill(GameTestHelper h) {
        chest(h, BEHIND, new ItemStack(Items.APPLE)); var to = chest(h, FRONT); arm(h); h.setBlock(new BlockPos(1, 1, 2), Blocks.REDSTONE_BLOCK);
        h.runAfterDelay(100, () -> { is(to.countItem(Items.APPLE) == 0, "a signal should stop it"); h.succeed(); });
    }

    @InGame(ticks = 120)
    public static void ontoABelt(GameTestHelper h) {
        chest(h, BEHIND, new ItemStack(Items.APPLE)); h.setBlock(FRONT, Registry.CONVEYOR.get().defaultBlockState().setValue(ConveyorBlock.FACING, Direction.WEST)); arm(h);
        h.setBlock(new BlockPos(1, 1, 1), Blocks.CHEST);
        h.runAfterDelay(110, () -> {
            int n = ((Container) h.getBlockEntity(new BlockPos(1, 1, 1))).countItem(Items.APPLE) + ((ConveyorBlockEntity) h.getBlockEntity(FRONT)).rides().size();
            is(n == 1, "the apple should be on the belt or at its end"); h.succeed();
        });
    }
}
