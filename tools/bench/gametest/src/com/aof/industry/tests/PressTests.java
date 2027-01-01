package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.belt.Belts;
import com.aof.industry.machine.MachineBlock;
import com.aof.industry.machine.MechanicalPressBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;

import static com.aof.industry.machine.MechanicalPressBlockEntity.*;

/** The press with no screen, its shape plates, and the Ember Engine (owner, 20 Dec). */
public class PressTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    private static MechanicalPressBlockEntity press(GameTestHelper h) { h.setBlock(AT, Registry.MECHANICAL_PRESS.get()); return (MechanicalPressBlockEntity) h.getBlockEntity(AT); }
    /** Right-click {@code at} with this in hand; returns what's left in the hand. */
    private static ItemStack click(GameTestHelper h, Player p, BlockPos at, ItemStack held, boolean sneak) {
        p.setItemInHand(InteractionHand.MAIN_HAND, held); p.setShiftKeyDown(sneak); h.useBlock(at, p); return p.getMainHandItem();
    }
    private static int has(Player p, Item i) { return p.getInventory().countItem(i); }
    private static void turn(GameTestHelper h, MechanicalPressBlockEntity p, int ticks) { for (int t = 1; t < ticks; t++) h.runAfterDelay(t, () -> p.turn(Direction.UP, 10)); }

    @InGame(ticks = 300)
    public static void layMetalTurnItTakeThePlates(GameTestHelper h) {
        var p = press(h); Player who = h.makeMockPlayer();
        is(click(h, who, AT, new ItemStack(Items.IRON_INGOT, 2), false).getCount() == 1 && p.metal().getCount() == 1, "one ingot a click: " + p.metal());
        click(h, who, AT, new ItemStack(Items.IRON_INGOT, 1), false); is(p.metal().getCount() == 2, "the second click adds one more");
        h.runAfterDelay(30, () -> { is(count(h, p, Registry.IRON_PLATE.get()) == 0 && !p.isWorking(), "it pressed with nothing turning it");});
        for (int t = 31; t < 280; t++) h.runAfterDelay(t, () -> p.turn(Direction.UP, 10));
        h.runAfterDelay(175, () -> {
            is(count(h, p, Registry.IRON_PLATE.get()) == 1 && p.finished().isEmpty() && p.metal().getCount() == 1, "one plate popped out, one ingot left: " + p.finished() + p.metal());
            h.assertItemEntityCountIs(Registry.IRON_PLATE.get(), AT.relative(h.getBlockState(AT).getValue(MachineBlock.FACING)), 1.2, 1);
            who.getInventory().clearContent(); click(h, who, AT, ItemStack.EMPTY, false); is(has(who, Items.IRON_INGOT) == 1 && p.metal().isEmpty(), "then the metal"); who.discard(); h.succeed();
        });
    }

    @InGame(ticks = 300)
    public static void aShapePlateMakesGears(GameTestHelper h) {
        var p = press(h); Player who = h.makeMockPlayer();
        is(click(h, who, AT, new ItemStack(Registry.GEAR_SHAPE.get()), false).isEmpty() && p.shape().is(Registry.GEAR_SHAPE.get()), "the shape plate should lie on it");
        is(click(h, who, AT, new ItemStack(Items.IRON_INGOT, 4), false).getCount() == 4 && p.metal().isEmpty(), "iron has no gear, so it should stay in your hand");
        for (int i = 0; i < 4; i++) click(h, who, AT, new ItemStack(Registry.EMBERBRASS_INGOT.get()), false); turn(h, p, 290);
        h.runAfterDelay(285, () -> {
            is(count(h, p, Registry.EMBERBRASS_GEAR.get()) == 2 && p.metal().isEmpty(), "2 gears from 4 ingots: " + count(h, p, Registry.EMBERBRASS_GEAR.get()) + p.metal());
            is(!p.shape().isEmpty() && !p.shape().isDamaged(), "the shape plate wore out"); who.discard(); h.succeed();
        });
    }

    @InGame(ticks = 300)
    public static void wireThenSprings(GameTestHelper h) {
        var p = press(h); p.setItem(SHAPE, new ItemStack(Registry.WIRE_SHAPE.get())); p.setItem(IN, new ItemStack(Registry.MOONSILVER_INGOT.get())); turn(h, p, 290);
        h.runAfterDelay(140, () -> { is(count(h, p, Registry.MOONSILVER_WIRE.get()) == 2, "wire: " + count(h, p, Registry.MOONSILVER_WIRE.get())); p.setItem(SHAPE, ItemStack.EMPTY); p.setItem(OUT, ItemStack.EMPTY); p.setItem(IN, new ItemStack(Registry.MOONSILVER_WIRE.get(), 2)); });
        h.runAfterDelay(285, () -> { is(count(h, p, Registry.MOONSILVER_SPRING.get()) == 1, "two wires make a spring with no shape"); h.succeed(); });
    }

    @InGame(ticks = 100)
    public static void changingShapesAndUpgradesByHand(GameTestHelper h) {
        var p = press(h); Player who = h.makeMockPlayer();
        for (int i = 0; i < 3; i++) click(h, who, AT, new ItemStack(Items.IRON_INGOT), false); click(h, who, AT, new ItemStack(Registry.GEAR_SHAPE.get()), false);
        is(p.metal().isEmpty() && has(who, Items.IRON_INGOT) == 3, "iron can't be a gear, so it should come back");
        click(h, who, AT, new ItemStack(Registry.WIRE_SHAPE.get()), false); is(p.shape().is(Registry.WIRE_SHAPE.get()) && has(who, Registry.GEAR_SHAPE.get()) == 1, "swapping should give the old shape back");
        is(click(h, who, AT, new ItemStack(Registry.SPEED_UPGRADE.get(), 2), false).getCount() == 1 && p.getItem(SPEED).getCount() == 1, "one upgrade a click");
        who.getInventory().clearContent();
        for (int i = 0; i < 2; i++) { who.getInventory().setPickedItem(ItemStack.EMPTY); click(h, who, AT, ItemStack.EMPTY, true); }
        is(p.shape().isEmpty() && p.getItem(SPEED).isEmpty(), "sneaking with an empty hand should take them off: " + p.shape() + p.getItem(SPEED));
        is(click(h, who, AT, new ItemStack(Items.DIRT), false).getCount() <= 1 && p.metal().isEmpty(), "it took dirt"); who.discard(); h.succeed();
    }

    /** A press from a world saved before the rework keeps its plates and upgrades; what no longer fits drops out. */
    @InGame(ticks = 100)
    public static void aPressFromAnOlderWorld(GameTestHelper h) {
        var p = press(h); var old = new CompoundTag(); var list = new ListTag();
        Object[][] was = {{0, new ItemStack(Items.IRON_INGOT, 9)}, {4, new ItemStack(Items.COAL, 5)}, {5, new ItemStack(Registry.IRON_PLATE.get(), 7)}, {6, new ItemStack(Registry.SPEED_UPGRADE.get(), 2)}, {7, new ItemStack(Registry.EFFICIENCY_UPGRADE.get())}};
        for (Object[] o : was) { var c = ((ItemStack) o[1]).save(new CompoundTag()); c.putByte("Slot", ((Integer) o[0]).byteValue()); list.add(c); }
        old.put("Items", list); p.load(old);
        is(count(h, p, Registry.IRON_PLATE.get()) == 7 && p.getItem(SPEED).getCount() == 2 && p.metal().isEmpty() && p.shape().isEmpty(), "kept " + p.finished() + p.getItem(SPEED));
        h.runAfterDelay(10, () -> { h.assertItemEntityCountIs(Items.IRON_INGOT, AT, 5, 9); h.assertItemEntityCountIs(Items.COAL, AT, 5, 5); h.assertItemEntityCountIs(Registry.EFFICIENCY_UPGRADE.get(), AT, 5, 1); h.succeed(); });
    }

    /** The crank needs something to hold: the top of a press, the side plates of a Crusher. Belts the same. */
    @InGame(ticks = 100)
    public static void cranksAndBeltsNeedSomethingToHold(GameTestHelper h) {
        Player who = h.makeMockPlayer(); var l = h.getLevel();
        h.setBlock(AT, Registry.MECHANICAL_PRESS.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        for (Direction d : Direction.values()) is(crank(d).canSurvive(l, h.absolutePos(AT.relative(d))) == (d == Direction.UP), "a press's crank on " + d);
        for (Direction d : Direction.values()) is(Belts.grips(l, new Belts.End(h.absolutePos(AT), d)) == (d == Direction.SOUTH), "a press's belt on " + d);
        h.setBlock(AT, Registry.CRUSHER.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        for (Direction d : Direction.values()) is(crank(d).canSurvive(l, h.absolutePos(AT.relative(d))) == (d == Direction.EAST || d == Direction.WEST || d == Direction.SOUTH), "a crusher's crank on " + d);
        h.setBlock(AT, Registry.MECHANICAL_PRESS.get()); var p = (MechanicalPressBlockEntity) h.getBlockEntity(AT); p.setItem(IN, new ItemStack(Items.IRON_INGOT));
        h.setBlock(AT.above(), crank(Direction.UP)); h.useBlock(AT.above(), who); is(p.isTurning(), "the crank on top should turn it"); who.discard(); h.succeed();
    }
    private static net.minecraft.world.level.block.state.BlockState crank(Direction d) { return Registry.HAND_CRANK.get().defaultBlockState().setValue(com.aof.industry.crank.HandCrankBlock.FACING, d); }

    /** What a press made of {@code item}: waiting on it, and popped out around it. */
    static int count(GameTestHelper h, MechanicalPressBlockEntity p, net.minecraft.world.item.Item item) {
        int n = p.finished().is(item) ? p.finished().getCount() : 0;
        for (var e : h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(p.getBlockPos()).inflate(2.5))) if (e.getItem().is(item)) n += e.getItem().getCount();
        return n;
    }
    /** Colten, 20 Dec: parts don't wait on the press. A belt or a pipe touching it takes them; with nothing there they pop out the front. */
    @InGame(ticks = 300)
    public static void partsLeaveThePress(GameTestHelper h) {
        var p = press(h); p.setItem(IN, new ItemStack(Items.IRON_INGOT, 2));
        h.setBlock(AT.east(), Registry.CONVEYOR.get().defaultBlockState().setValue(com.aof.industry.conveyor.ConveyorBlock.FACING, Direction.EAST)); h.setBlock(AT.east(2), Blocks.CHEST);
        turn(h, p, 290);
        h.runAfterDelay(285, () -> { is(((net.minecraft.world.Container) h.getBlockEntity(AT.east(2))).countItem(Registry.IRON_PLATE.get()) == 2 && p.finished().isEmpty(), "the belt should carry both plates to the chest"); h.succeed(); });
    }
    /** Walkthrough, 23 Dec: machines without a screen are worked by hand: an ingredient a click, upgrades a click; an empty hand takes
     *  what's made, then the ingredients; sneaking takes the upgrades. The Crusher, Sifter and Crucible have no fire of their own, so fuel
     *  doesn't go in; an Ember Generator beside the Crusher runs it, and what it makes pops out. The smelter and the generator open a
     *  screen instead (a mock player gets no screen, so nothing goes in). */
    @InGame(ticks = 300)
    public static void machinesByHand(GameTestHelper h) {
        Player who = h.makeMockPlayer(); BlockPos c = new BlockPos(1, 2, 1), s = new BlockPos(5, 2, 1), u = new BlockPos(1, 2, 5), g = c.south();   // beside the Crusher, not in front, so the crushed iron pops out into the open
        h.setBlock(c, Registry.CRUSHER.get()); h.setBlock(s, Registry.HEARTH_SMELTER.get()); h.setBlock(u, Registry.ALLOY_CRUCIBLE.get()); OreTests.generator(h, g);
        var cr = (com.aof.industry.machine.MachineBlockEntity) h.getBlockEntity(c);
        is(click(h, who, c, new ItemStack(Items.RAW_IRON, 2), false).getCount() == 1 && cr.getItem(0).getCount() == 1, "one raw iron a click");
        is(click(h, who, c, new ItemStack(Items.COAL, 5), false).getCount() == 5, "the Crusher has no fire of its own: coal stays in the hand");
        click(h, who, c, new ItemStack(Registry.SPEED_UPGRADE.get(), 2), false); is(cr.upgrades(com.aof.industry.machine.Upgrade.SPEED) == 1, "one upgrade a click");
        click(h, who, c, ItemStack.EMPTY, true); is(cr.upgrades(com.aof.industry.machine.Upgrade.SPEED) == 0 && has(who, Registry.SPEED_UPGRADE.get()) == 1, "sneaking takes the upgrade");
        var sm = (com.aof.industry.machine.MachineBlockEntity) h.getBlockEntity(s);
        click(h, who, s, new ItemStack(Items.RAW_GOLD), false); is(sm.getItem(0).isEmpty(), "the smelter opens its screen rather than taking items by hand");
        var al = (com.aof.industry.machine.MachineBlockEntity) h.getBlockEntity(u);
        for (var i : new net.minecraft.world.item.Item[]{Items.COPPER_INGOT, Items.COPPER_INGOT, Items.GOLD_INGOT, Registry.EMBER_DUST.get()}) click(h, who, u, new ItemStack(i), false);
        int metal = 0; for (int i = 0; i < 3; i++) metal += al.getItem(i).getCount(); is(metal == 4, "four metals in the crucible: " + metal);
        who.getInventory().clearContent();
        h.runAfterDelay(250, () -> {
            is(count(h, c, Registry.CRUSHED_IRON.get()) >= 1 && cr.getItem(2).isEmpty(), "the crushed iron should pop out: " + count(h, c, Registry.CRUSHED_IRON.get()) + " in " + cr.getItem(0) + "/" + cr.getItem(1) + "/" + cr.getItem(2) + "/" + cr.getItem(3));
            who.discard(); h.succeed();
        });
    }

    /** Walkthrough, 23 Dec: items thrown onto a Crusher go in (ingredients only: coal stays where it lands). */
    @InGame(ticks = 60)
    public static void thrownItemsGoIn(GameTestHelper h) {
        BlockPos c = new BlockPos(1, 2, 1); h.setBlock(c, Registry.CRUSHER.get()); var cr = (com.aof.industry.machine.MachineBlockEntity) h.getBlockEntity(c);
        h.spawnItem(Items.RAW_COPPER, 1.5f, 3.2f, 1.5f); h.spawnItem(Items.COAL, 1.5f, 3.2f, 1.5f);
        h.runAfterDelay(40, () -> { is(cr.getItem(0).is(Items.RAW_COPPER), "the raw copper should be caught: " + cr.getItem(0)); h.assertItemEntityPresent(Items.COAL, c.above(), 1.5); h.succeed(); });
    }
    static int count(GameTestHelper h, BlockPos at, net.minecraft.world.item.Item item) {
        int n = 0; for (var e : h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(h.absolutePos(at)).inflate(4))) if (e.getItem().is(item)) n += e.getItem().getCount(); return n;
    }
}
