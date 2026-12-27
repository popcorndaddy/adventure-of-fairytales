package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.conveyor.ConveyorBlock;
import com.aof.industry.conveyor.ConveyorBlockEntity;
import com.aof.industry.filter.ItemFilter;
import com.aof.industry.pipe.ItemPipeBlockEntity;
import com.aof.industry.pipe.SideMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The Item Filter: a clip-on plate set by right-clicking, on chests and other storage and on pipe ends (walkthrough, 23 Dec: not on belts). */
public final class FilterTests {
    private FilterTests() {}
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    private static BlockPos at(int x, int y, int z) { return new BlockPos(x, y, z); }
    private static void belt(GameTestHelper h, Direction f, BlockPos... ps) { for (BlockPos p : ps) h.setBlock(p, Registry.CONVEYOR.get().defaultBlockState().setValue(ConveyorBlock.FACING, f)); }
    private static ConveyorBlockEntity be(GameTestHelper h, BlockPos p) { return (ConveyorBlockEntity) h.getBlockEntity(p); }
    private static int in(GameTestHelper h, BlockPos p, net.minecraft.world.item.Item i) { return ((Container) h.getBlockEntity(p)).countItem(i); }
    private static ItemFilter of(net.minecraft.world.item.Item... items) { ItemFilter f = new ItemFilter(); for (var i : items) f.add(new ItemStack(i)); return f; }

    /** A filter on a chest, set to {@code items}, as a player would clip it on and click it. */
    static void label(GameTestHelper h, BlockPos chest, Direction face, net.minecraft.world.item.Item... items) {
        var f = com.aof.industry.filter.ChestFilter.on(h.getLevel(), h.absolutePos(chest), face); h.getLevel().addFreshEntity(f);
        var p = h.makeMockPlayer();
        for (var i : items) { p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(i)); f.interact(p, InteractionHand.MAIN_HAND); }
        p.discard();
    }

    /** Walkthrough, 23 Dec: at a split, an item takes the way to a chest labelled for it; the rest go the other way, never into a
     *  chest labelled for something else. */
    @InGame(ticks = 600)
    public static void aLabelSortsASplit(GameTestHelper h) {
        belt(h, Direction.SOUTH, at(3, 1, 0), at(3, 1, 1)); belt(h, Direction.WEST, at(2, 1, 1)); belt(h, Direction.EAST, at(4, 1, 1));
        h.setBlock(at(1, 1, 1), Blocks.CHEST); h.setBlock(at(5, 1, 1), Blocks.CHEST);
        h.runAfterDelay(5, () -> {
            label(h, at(1, 1, 1), Direction.EAST, Items.APPLE);
            h.setBlock(at(3, 2, 0), Blocks.HOPPER); var hop = (Container) h.getBlockEntity(at(3, 2, 0));
            hop.setItem(0, new ItemStack(Items.APPLE, 6)); hop.setItem(1, new ItemStack(Items.COBBLESTONE, 6));
        });
        h.runAfterDelay(560, () -> {
            is(in(h, at(1, 1, 1), Items.APPLE) == 6 && in(h, at(1, 1, 1), Items.COBBLESTONE) == 0, "labelled way: " + in(h, at(1, 1, 1), Items.APPLE) + " apples, " + in(h, at(1, 1, 1), Items.COBBLESTONE) + " cobblestone");
            is(in(h, at(5, 1, 1), Items.COBBLESTONE) == 6 && in(h, at(5, 1, 1), Items.APPLE) == 0, "other way: " + in(h, at(5, 1, 1), Items.COBBLESTONE) + " cobblestone, " + in(h, at(5, 1, 1), Items.APPLE) + " apples");
            h.succeed();
        });
    }

    /** Walkthrough, 23 Dec: a labelled chest beside a belt takes what its label names as it goes by (a full one lets it ride on).
     *  Owner, 26 Dec: a chest with no filter takes what no labelled chest wants, but leaves an item that a chest further on is
     *  labelled for. */
    @InGame(ticks = 300)
    public static void beltsDropIntoLabelledChestsBesideThem(GameTestHelper h) {
        belt(h, Direction.SOUTH, at(2, 1, 0), at(2, 1, 1), at(2, 1, 2), at(2, 1, 3)); h.setBlock(at(2, 1, 4), Blocks.CHEST);
        h.setBlock(at(3, 1, 1), Blocks.CHEST); h.setBlock(at(1, 1, 2), Blocks.CHEST); h.setBlock(at(3, 1, 3), Blocks.CHEST);
        h.runAfterDelay(2, () -> {
            label(h, at(3, 1, 1), Direction.WEST, Items.APPLE); label(h, at(3, 1, 3), Direction.WEST, Items.APPLE);
            var full = (Container) h.getBlockEntity(at(3, 1, 1)); for (int i = 0; i < 27; i++) full.setItem(i, new ItemStack(Items.APPLE, 64));
            be(h, at(2, 1, 0)).put(new ItemStack(Items.APPLE, 3), false);
        });
        h.runAfterDelay(30, () -> be(h, at(2, 1, 0)).put(new ItemStack(Items.COBBLESTONE, 2), false));
        h.runAfterDelay(260, () -> {
            is(in(h, at(3, 1, 3), Items.APPLE) == 3, "the apples should ride past the full chest into the next one labelled for them: " + in(h, at(3, 1, 3), Items.APPLE));
            is(in(h, at(1, 1, 2), Items.APPLE) == 0, "a chest with no filter leaves the apples a chest further on is labelled for");
            is(in(h, at(1, 1, 2), Items.COBBLESTONE) == 2, "and takes what no labelled chest wants: " + in(h, at(1, 1, 2), Items.COBBLESTONE));
            is(in(h, at(2, 1, 4), Items.COBBLESTONE) + in(h, at(2, 1, 4), Items.APPLE) == 0, "so nothing is left for the end");
            h.succeed();
        });
    }

    /** Owner, 26 Dec: a belt between two chests with no filters splits into both, taking turns. */
    @InGame(ticks = 300)
    public static void aBeltSplitsIntoTheChestsEitherSide(GameTestHelper h) {
        belt(h, Direction.SOUTH, at(2, 1, 0), at(2, 1, 1), at(2, 1, 2)); h.setBlock(at(1, 1, 1), Blocks.CHEST); h.setBlock(at(3, 1, 1), Blocks.CHEST);
        for (int i = 0; i < 8; i++) h.runAfterDelay(2 + i * 12, () -> be(h, at(2, 1, 0)).put(new ItemStack(Items.APPLE), false));
        h.runAfterDelay(280, () -> {
            int l = in(h, at(3, 1, 1), Items.APPLE), r = in(h, at(1, 1, 1), Items.APPLE);
            is(l + r == 8 && Math.abs(l - r) <= 1, "both sides fill in turn: " + l + " and " + r);
            h.succeed();
        });
    }

    /** Owner, 26 Dec: any storage beside a belt works, a double chest from either half and a barrel; a labelled double chest too. */
    @InGame(ticks = 300)
    public static void beltsFillDoubleChestsAndBarrels(GameTestHelper h) {
        belt(h, Direction.SOUTH, at(2, 1, 0), at(2, 1, 1), at(2, 1, 2), at(2, 1, 3), at(2, 1, 4));
        h.setBlock(at(3, 1, 1), Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, Direction.WEST)
                .setValue(net.minecraft.world.level.block.ChestBlock.TYPE, net.minecraft.world.level.block.state.properties.ChestType.RIGHT));
        h.setBlock(at(3, 1, 2), Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, Direction.WEST)
                .setValue(net.minecraft.world.level.block.ChestBlock.TYPE, net.minecraft.world.level.block.state.properties.ChestType.LEFT));
        h.setBlock(at(1, 1, 3), Blocks.BARREL);
        h.runAfterDelay(2, () -> {
            label(h, at(3, 1, 1), Direction.WEST, Items.APPLE);
            be(h, at(2, 1, 0)).put(new ItemStack(Items.APPLE, 4), false);
        });
        h.runAfterDelay(30, () -> be(h, at(2, 1, 0)).put(new ItemStack(Items.COBBLESTONE, 3), false));
        h.runAfterDelay(280, () -> {
            int apples = in(h, at(3, 1, 1), Items.APPLE) + in(h, at(3, 1, 2), Items.APPLE);
            is(apples == 4, "the labelled double chest takes the apples: " + apples);
            is(((Container) h.getBlockEntity(at(1, 1, 3))).countItem(Items.COBBLESTONE) == 3, "the barrel takes the rest: "
                    + ((Container) h.getBlockEntity(at(1, 1, 3))).countItem(Items.COBBLESTONE));
            h.succeed();
        });
    }

    /** Pipe ends: an Output end pulls only what its filter allows; an Import end takes only what its filter allows. */
    @InGame(ticks = 300)
    public static void pipeEndsFilter(GameTestHelper h) {
        h.setBlock(at(1, 1, 1), Blocks.CHEST); h.setBlock(at(2, 1, 1), Registry.ITEM_PIPE.get()); h.setBlock(at(3, 1, 1), Registry.ITEM_PIPE.get()); h.setBlock(at(4, 1, 1), Blocks.CHEST);
        h.setBlock(at(2, 1, 3), Blocks.CHEST); h.setBlock(at(3, 1, 3), Registry.ITEM_PIPE.get()); h.setBlock(at(4, 1, 3), Registry.ITEM_PIPE.get()); h.setBlock(at(5, 1, 3), Blocks.CHEST);
        h.runAfterDelay(2, () -> {
            var a = (Container) h.getBlockEntity(at(1, 1, 1)); a.setItem(0, new ItemStack(Items.APPLE, 4)); a.setItem(1, new ItemStack(Items.IRON_INGOT, 4));
            var p = (ItemPipeBlockEntity) h.getBlockEntity(at(2, 1, 1)); p.setMode(Direction.WEST, SideMode.OUTPUT); p.setFilter(Direction.WEST, of(Items.IRON_INGOT));
            var b = (Container) h.getBlockEntity(at(2, 1, 3)); b.setItem(0, new ItemStack(Items.COBBLESTONE, 4)); b.setItem(1, new ItemStack(Items.CARROT, 4));
            ((ItemPipeBlockEntity) h.getBlockEntity(at(3, 1, 3))).setMode(Direction.WEST, SideMode.OUTPUT);
            ((ItemPipeBlockEntity) h.getBlockEntity(at(4, 1, 3))).setFilter(Direction.EAST, of(Items.CARROT));
        });
        h.runAfterDelay(260, () -> {
            is(in(h, at(4, 1, 1), Items.IRON_INGOT) == 4 && in(h, at(4, 1, 1), Items.APPLE) == 0, "output end: " + in(h, at(4, 1, 1), Items.IRON_INGOT) + " iron, " + in(h, at(4, 1, 1), Items.APPLE) + " apples");
            is(in(h, at(5, 1, 3), Items.CARROT) == 4 && in(h, at(5, 1, 3), Items.COBBLESTONE) == 0, "import end: " + in(h, at(5, 1, 3), Items.CARROT) + " carrots, " + in(h, at(5, 1, 3), Items.COBBLESTONE) + " cobblestone");
            h.succeed();
        });
    }

    /** Walkthrough, 23 Dec: a filter no longer clips onto a belt; it stays in the hand. */
    @InGame(ticks = 20)
    public static void filtersDontGoOnBelts(GameTestHelper h) {
        belt(h, Direction.SOUTH, at(2, 1, 1), at(2, 1, 2)); var p = h.makeMockPlayer(); var l = h.getLevel(); BlockPos at = h.absolutePos(at(2, 1, 2));
        BlockHitResult hit = new BlockHitResult(Vec3.atBottomCenterOf(at).add(0, 0.4, 0), Direction.UP, at, false);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Registry.ITEM_FILTER.get())); l.getBlockState(at).use(l, p, InteractionHand.MAIN_HAND, hit);
        is(p.getMainHandItem().getCount() == 1 && be(h, at(2, 1, 2)).rides().isEmpty(), "the filter should stay in the hand"); p.discard(); h.succeed();
    }

    @InGame(ticks = 20)
    public static void oneItemStandsForItsKind(GameTestHelper h) {
        var f = new com.aof.industry.filter.ItemFilter(); f.add(new ItemStack(Items.IRON_INGOT));
        is(f.allows(new ItemStack(Items.GOLD_INGOT)) && !f.allows(new ItemStack(Items.COAL)), "one ingot means any ingot or ore, not coal");
        var sword = new ItemStack(Items.DIAMOND_SWORD); sword.enchant(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, 3); sword.setDamageValue(100);
        f.add(new ItemStack(Items.IRON_SWORD)); is(f.allows(sword), "any sword, enchanted and worn");
        f.add(new ItemStack(Items.DIAMOND_CHESTPLATE)); is(f.allows(new ItemStack(Items.LEATHER_CHESTPLATE)) && !f.allows(new ItemStack(Items.IRON_HELMET)), "chestplates, not helmets");
        f.toggle(Items.IRON_INGOT); is(!f.allows(new ItemStack(Items.GOLD_INGOT)) && f.allows(new ItemStack(Items.IRON_INGOT)), "switched to only iron");
        var back = com.aof.industry.filter.ItemFilter.load(f.save()); is(!back.allows(new ItemStack(Items.GOLD_INGOT)) && back.allows(new ItemStack(Items.NETHERITE_SWORD)), "kept when saved");
        f = new com.aof.industry.filter.ItemFilter(); f.add(new ItemStack(Items.OAK_LOG));
        is(f.allows(new ItemStack(Items.WARPED_STEM)) && !f.allows(new ItemStack(Items.TWISTING_VINES)) && f.allows(new ItemStack(Items.OAK_PLANKS))
                && f.allows(new ItemStack(Items.OAK_FENCE)) && f.allows(new ItemStack(Items.SPRUCE_STAIRS)), "anything made of wood is wood (stems, planks, fences, stairs), vines aren't");
        var stone = new com.aof.industry.filter.ItemFilter(); stone.add(new ItemStack(Items.STONE));
        is(stone.allows(new ItemStack(Items.SANDSTONE)) && stone.allows(new ItemStack(Items.STONE_BRICK_STAIRS)) && stone.allows(new ItemStack(Items.COBBLESTONE_SLAB))
                && !stone.allows(new ItemStack(Items.FURNACE)), "anything made of stone is stone; a furnace isn't");
        var farm = new com.aof.industry.filter.ItemFilter(); farm.add(new ItemStack(Items.WHEAT_SEEDS));
        is(farm.allows(new ItemStack(Items.CARROT)) && farm.allows(new ItemStack(Items.BEETROOT_SEEDS)) && !farm.allows(new ItemStack(Items.COOKED_BEEF)), "seeds and crops go together");
        f = new com.aof.industry.filter.ItemFilter(); f.add(new ItemStack(Items.IRON_ORE));
        is(f.allows(new ItemStack(Items.DEEPSLATE_DIAMOND_ORE)) && !f.allows(new ItemStack(Items.STONE)), "ores, not stone");
        for (var o : new net.minecraft.world.item.Item[]{Items.RAW_IRON, Registry.CRUSHED_IRON.get(), Items.GOLD_NUGGET, Items.DIAMOND, Items.EMERALD, Items.AMETHYST_SHARD})
            is(f.allows(new ItemStack(o)), "ores take raw and crushed ore, nuggets and gems: " + o);
        is(f.allows(new ItemStack(Items.IRON_INGOT)) && !f.allows(new ItemStack(Items.REDSTONE)), "ingots go with ores (owner 18:54), redstone dust doesn't");
        h.succeed();
    }
}
