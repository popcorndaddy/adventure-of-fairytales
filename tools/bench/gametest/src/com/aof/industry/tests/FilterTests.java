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

/** Owner, 20 Dec: the Item Filter, a clip-on plate set by right-clicking, on belts and pipe ends. */
public final class FilterTests {
    private FilterTests() {}
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    private static BlockPos at(int x, int y, int z) { return new BlockPos(x, y, z); }
    private static void belt(GameTestHelper h, Direction f, BlockPos... ps) { for (BlockPos p : ps) h.setBlock(p, Registry.CONVEYOR.get().defaultBlockState().setValue(ConveyorBlock.FACING, f)); }
    private static ConveyorBlockEntity be(GameTestHelper h, BlockPos p) { return (ConveyorBlockEntity) h.getBlockEntity(p); }
    private static int in(GameTestHelper h, BlockPos p, net.minecraft.world.item.Item i) { return ((Container) h.getBlockEntity(p)).countItem(i); }
    private static ItemFilter of(net.minecraft.world.item.Item... items) { ItemFilter f = new ItemFilter(); for (var i : items) f.add(new ItemStack(i)); return f; }

    /** At a split, what the filter names goes its way and the rest the other way. */
    @InGame(ticks = 600)
    public static void aFilterSortsASplit(GameTestHelper h) {
        belt(h, Direction.SOUTH, at(3, 1, 0), at(3, 1, 1)); belt(h, Direction.WEST, at(2, 1, 1)); belt(h, Direction.EAST, at(4, 1, 1));
        h.setBlock(at(1, 1, 1), Blocks.CHEST); h.setBlock(at(5, 1, 1), Blocks.CHEST);
        h.runAfterDelay(5, () -> {
            be(h, at(2, 1, 1)).setFilter(of(Items.APPLE));
            h.setBlock(at(3, 2, 0), Blocks.HOPPER); var hop = (Container) h.getBlockEntity(at(3, 2, 0));
            hop.setItem(0, new ItemStack(Items.APPLE, 6)); hop.setItem(1, new ItemStack(Items.COBBLESTONE, 6));
        });
        h.runAfterDelay(560, () -> {
            is(in(h, at(1, 1, 1), Items.APPLE) == 6 && in(h, at(1, 1, 1), Items.COBBLESTONE) == 0, "filtered way: " + in(h, at(1, 1, 1), Items.APPLE) + " apples, " + in(h, at(1, 1, 1), Items.COBBLESTONE) + " cobblestone; east " + in(h, at(5, 1, 1), Items.APPLE) + " apples; hopper " + ((Container) h.getBlockEntity(at(3, 2, 0))).countItem(Items.APPLE) + "; split " + be(h, at(3, 1, 1)).rides().stream().map(r -> r.stack + ">" + r.to + "@" + r.pos).toList() + " west " + be(h, at(2, 1, 1)).rides().size() + " first " + be(h, at(3, 1, 0)).rides().size());
            is(in(h, at(5, 1, 1), Items.COBBLESTONE) == 6 && in(h, at(5, 1, 1), Items.APPLE) == 0, "other way: " + in(h, at(5, 1, 1), Items.COBBLESTONE) + " cobblestone, " + in(h, at(5, 1, 1), Items.APPLE) + " apples");
            h.succeed();
        });
    }

    /** On a straight belt it's a gate: anything else waits before it. */
    @InGame(ticks = 200)
    public static void aFilterGatesAStraightBelt(GameTestHelper h) {
        belt(h, Direction.SOUTH, at(2, 1, 0), at(2, 1, 1), at(2, 1, 2)); h.setBlock(at(2, 1, 3), Blocks.CHEST);
        h.runAfterDelay(2, () -> { be(h, at(2, 1, 1)).setFilter(of(Items.APPLE)); be(h, at(2, 1, 0)).put(new ItemStack(Items.COBBLESTONE), false); });
        h.runAfterDelay(150, () -> { is(in(h, at(2, 1, 3), Items.COBBLESTONE) == 0 && be(h, at(2, 1, 0)).rides().size() == 1, "the cobblestone should wait before the gate"); h.succeed(); });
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

    /** By hand: clip on, add items, take them off, take the filter back; and breaking the belt drops it. */
    @InGame(ticks = 60)
    public static void byHand(GameTestHelper h) {
        belt(h, Direction.SOUTH, at(2, 1, 1), at(2, 1, 2)); var p = h.makeMockPlayer(); var l = h.getLevel(); BlockPos at = h.absolutePos(at(2, 1, 2));
        Vec3 gate = Vec3.atBottomCenterOf(at).add(0, 0.8, -0.45);                                  // up among the posts, at the north edge
        BlockHitResult hit = new BlockHitResult(gate, Direction.UP, at, false);
        java.util.function.Consumer<ItemStack> click = s -> { p.setItemInHand(InteractionHand.MAIN_HAND, s); l.getBlockState(at).use(l, p, InteractionHand.MAIN_HAND, hit); };
        click.accept(new ItemStack(Registry.ITEM_FILTER.get()));
        var b = be(h, at(2, 1, 2)); is(b.filter() != null && p.getMainHandItem().isEmpty(), "the filter should clip on");
        is(b.gateSide() == Direction.NORTH, "the gate should stand over the north edge, not " + b.gateSide());
        click.accept(new ItemStack(Items.APPLE)); click.accept(new ItemStack(Items.BREAD)); click.accept(new ItemStack(Items.APPLE, 5));
        is(b.filter().items().size() == 2 && p.getMainHandItem().getCount() == 5, "two items set, the apples kept: " + b.filter().items());
        p.setShiftKeyDown(true); click.accept(ItemStack.EMPTY);
        is(b.filter().items().size() == 1 && b.filter().items().get(0) == Items.APPLE, "sneaking should take off the bread");
        click.accept(ItemStack.EMPTY); click.accept(ItemStack.EMPTY);
        is(b.filter() == null && p.getInventory().countItem(Registry.ITEM_FILTER.get()) == 1, "an empty filter comes off whole");
        p.setShiftKeyDown(false); click.accept(new ItemStack(Registry.ITEM_FILTER.get()));
        l.destroyBlock(at, true);
        h.runAfterDelay(5, () -> { is(!l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(at).inflate(2), e -> e.getItem().is(Registry.ITEM_FILTER.get())).isEmpty(), "breaking the belt should drop its filter"); h.succeed(); });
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
        is(f.allows(new ItemStack(Items.WARPED_STEM)) && !f.allows(new ItemStack(Items.TWISTING_VINES)) && !f.allows(new ItemStack(Items.OAK_PLANKS)), "wood is wood (stems too), planks are planks, vines aren't");
        f = new com.aof.industry.filter.ItemFilter(); f.add(new ItemStack(Items.IRON_ORE));
        is(f.allows(new ItemStack(Items.DEEPSLATE_DIAMOND_ORE)) && !f.allows(new ItemStack(Items.STONE)), "ores, not stone");
        for (var o : new net.minecraft.world.item.Item[]{Items.RAW_IRON, Registry.CRUSHED_IRON.get(), Items.GOLD_NUGGET, Items.DIAMOND, Items.EMERALD, Items.AMETHYST_SHARD})
            is(f.allows(new ItemStack(o)), "ores take raw and crushed ore, nuggets and gems: " + o);
        is(f.allows(new ItemStack(Items.IRON_INGOT)) && !f.allows(new ItemStack(Items.REDSTONE)), "ingots go with ores (owner 18:54), redstone dust doesn't");
        h.succeed();
    }
}
