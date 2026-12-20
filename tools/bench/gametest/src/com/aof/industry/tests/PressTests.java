package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.belt.Belts;
import com.aof.industry.engine.EmberEngineBlock;
import com.aof.industry.engine.EmberEngineBlockEntity;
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
    private static final BlockPos AT = new BlockPos(3, 2, 3), ENGINE = new BlockPos(3, 2, 6);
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
        is(click(h, who, AT, new ItemStack(Items.IRON_INGOT, 2), false).isEmpty() && p.metal().getCount() == 2, "2 ingots should lie on the press: " + p.metal());
        h.runAfterDelay(30, () -> { is(p.finished().isEmpty() && !p.isWorking(), "it pressed with nothing turning it");});
        for (int t = 31; t < 280; t++) h.runAfterDelay(t, () -> p.turn(Direction.UP, 10));
        h.runAfterDelay(175, () -> {
            is(p.finished().is(Registry.IRON_PLATE.get()) && p.metal().getCount() == 1, "one plate done, one ingot left: " + p.finished() + p.metal());
            click(h, who, AT, ItemStack.EMPTY, false); is(has(who, Registry.IRON_PLATE.get()) == 1 && p.finished().isEmpty() && p.metal().getCount() == 1, "an empty hand should take the plate first");
            who.getInventory().clearContent(); click(h, who, AT, ItemStack.EMPTY, false); is(has(who, Items.IRON_INGOT) == 1 && p.metal().isEmpty(), "then the metal"); who.discard(); h.succeed();
        });
    }

    @InGame(ticks = 300)
    public static void aShapePlateMakesGears(GameTestHelper h) {
        var p = press(h); Player who = h.makeMockPlayer();
        is(click(h, who, AT, new ItemStack(Registry.GEAR_SHAPE.get()), false).isEmpty() && p.shape().is(Registry.GEAR_SHAPE.get()), "the shape plate should lie on it");
        is(click(h, who, AT, new ItemStack(Items.IRON_INGOT, 4), false).getCount() == 4 && p.metal().isEmpty(), "iron has no gear, so it should stay in your hand");
        click(h, who, AT, new ItemStack(Registry.EMBERBRASS_INGOT.get(), 4), false); turn(h, p, 290);
        h.runAfterDelay(285, () -> {
            is(p.finished().is(Registry.EMBERBRASS_GEAR.get()) && p.finished().getCount() == 2 && p.metal().isEmpty(), "2 gears from 4 ingots: " + p.finished() + p.metal());
            is(!p.shape().isEmpty() && !p.shape().isDamaged(), "the shape plate wore out"); who.discard(); h.succeed();
        });
    }

    @InGame(ticks = 300)
    public static void wireThenSprings(GameTestHelper h) {
        var p = press(h); p.setItem(SHAPE, new ItemStack(Registry.WIRE_SHAPE.get())); p.setItem(IN, new ItemStack(Registry.MOONSILVER_INGOT.get())); turn(h, p, 290);
        h.runAfterDelay(140, () -> { is(p.finished().is(Registry.MOONSILVER_WIRE.get()) && p.finished().getCount() == 2, "wire: " + p.finished()); p.setItem(SHAPE, ItemStack.EMPTY); p.setItem(OUT, ItemStack.EMPTY); p.setItem(IN, new ItemStack(Registry.MOONSILVER_WIRE.get(), 2)); });
        h.runAfterDelay(285, () -> { is(p.finished().is(Registry.MOONSILVER_SPRING.get()), "two wires make a spring with no shape: " + p.finished()); h.succeed(); });
    }

    @InGame(ticks = 100)
    public static void changingShapesAndUpgradesByHand(GameTestHelper h) {
        var p = press(h); Player who = h.makeMockPlayer();
        click(h, who, AT, new ItemStack(Items.IRON_INGOT, 3), false); click(h, who, AT, new ItemStack(Registry.GEAR_SHAPE.get()), false);
        is(p.metal().isEmpty() && has(who, Items.IRON_INGOT) == 3, "iron can't be a gear, so it should come back");
        click(h, who, AT, new ItemStack(Registry.WIRE_SHAPE.get()), false); is(p.shape().is(Registry.WIRE_SHAPE.get()) && has(who, Registry.GEAR_SHAPE.get()) == 1, "swapping should give the old shape back");
        is(click(h, who, AT, new ItemStack(Registry.SPEED_UPGRADE.get(), 2), false).getCount() == 1 && p.getItem(SPEED).getCount() == 1, "one upgrade a click");
        click(h, who, AT, new ItemStack(Registry.OUTPUT_UPGRADE.get()), false); is(p.getItem(AUTO).getCount() == 1, "Auto-output should fit");
        who.getInventory().clearContent();
        for (int i = 0; i < 3; i++) { who.getInventory().setPickedItem(ItemStack.EMPTY); click(h, who, AT, ItemStack.EMPTY, true); }
        is(p.shape().isEmpty() && p.getItem(SPEED).isEmpty() && p.getItem(AUTO).isEmpty(), "sneaking with an empty hand should take them off: " + p.shape() + p.getItem(SPEED) + p.getItem(AUTO));
        is(click(h, who, AT, new ItemStack(Items.DIRT), false).getCount() <= 1 && p.metal().isEmpty(), "it took dirt"); who.discard(); h.succeed();
    }

    /** A press from a world saved before the rework keeps its plates and upgrades; what no longer fits drops out. */
    @InGame(ticks = 100)
    public static void aPressFromAnOlderWorld(GameTestHelper h) {
        var p = press(h); var old = new CompoundTag(); var list = new ListTag();
        Object[][] was = {{0, new ItemStack(Items.IRON_INGOT, 9)}, {4, new ItemStack(Items.COAL, 5)}, {5, new ItemStack(Registry.IRON_PLATE.get(), 7)}, {6, new ItemStack(Registry.SPEED_UPGRADE.get(), 2)}, {7, new ItemStack(Registry.EFFICIENCY_UPGRADE.get())}};
        for (Object[] o : was) { var c = ((ItemStack) o[1]).save(new CompoundTag()); c.putByte("Slot", ((Integer) o[0]).byteValue()); list.add(c); }
        old.put("Items", list); p.load(old);
        is(p.finished().getCount() == 7 && p.getItem(SPEED).getCount() == 2 && p.metal().isEmpty() && p.shape().isEmpty(), "kept " + p.finished() + p.getItem(SPEED));
        h.runAfterDelay(10, () -> { h.assertItemEntityCountIs(Items.IRON_INGOT, AT, 5, 9); h.assertItemEntityCountIs(Items.COAL, AT, 5, 5); h.assertItemEntityCountIs(Registry.EFFICIENCY_UPGRADE.get(), AT, 5, 1); h.succeed(); });
    }

    /** The crank needs something to hold: the top of a press, the side plates of a Crusher. Belts the same. */
    @InGame(ticks = 100)
    public static void cranksAndBeltsNeedSomethingToHold(GameTestHelper h) {
        Player who = h.makeMockPlayer(); var l = h.getLevel();
        h.setBlock(AT, Registry.MECHANICAL_PRESS.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        for (Direction d : Direction.values()) is(crank(d).canSurvive(l, h.absolutePos(AT.relative(d))) == (d == Direction.UP), "a press's crank on " + d);
        for (Direction d : Direction.values()) is(Belts.grips(l, new Belts.End(h.absolutePos(AT), d)) == (d == Direction.UP || d == Direction.SOUTH), "a press's belt on " + d);
        h.setBlock(AT, Registry.CRUSHER.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        for (Direction d : Direction.values()) is(crank(d).canSurvive(l, h.absolutePos(AT.relative(d))) == (d == Direction.EAST || d == Direction.WEST || d == Direction.SOUTH), "a crusher's crank on " + d);
        h.setBlock(AT, Registry.MECHANICAL_PRESS.get()); var p = (MechanicalPressBlockEntity) h.getBlockEntity(AT); p.setItem(IN, new ItemStack(Items.IRON_INGOT));
        h.setBlock(AT.above(), crank(Direction.UP)); h.useBlock(AT.above(), who); is(p.isTurning(), "the crank on top should turn it"); who.discard(); h.succeed();
    }
    private static net.minecraft.world.level.block.state.BlockState crank(Direction d) { return Registry.HAND_CRANK.get().defaultBlockState().setValue(com.aof.industry.crank.HandCrankBlock.FACING, d); }

    // ---- the engine ----
    private static EmberEngineBlockEntity engine(GameTestHelper h) {
        h.setBlock(AT, Registry.MECHANICAL_PRESS.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        h.setBlock(ENGINE, Registry.EMBER_ENGINE.get().defaultBlockState().setValue(EmberEngineBlock.FACING, Direction.EAST));
        var a = new Belts.End(h.absolutePos(ENGINE), Direction.UP); var b = new Belts.End(h.absolutePos(AT), Direction.UP);
        String why = Belts.problem(h.getLevel(), a, b); is(why == null, "the belt didn't fit: " + why); Belts.tie(h.getLevel(), a, b, 3);
        return (EmberEngineBlockEntity) h.getBlockEntity(ENGINE);
    }
    private static int burn(EmberEngineBlockEntity e) { return e.saveWithoutMetadata().getInt("BurnLeft"); }

    @InGame(ticks = 400)
    public static void theEngineTurnsAPressTwiceAsFast(GameTestHelper h) {
        var e = engine(h); var p = (MechanicalPressBlockEntity) h.getBlockEntity(AT); Player who = h.makeMockPlayer();
        is(click(h, who, ENGINE, new ItemStack(Items.COAL, 2), false).isEmpty() && e.fuel().getCount() == 2, "coal should go in: " + e.fuel());
        h.runAfterDelay(40, () -> { is(!e.lit() && e.fuel().getCount() == 2, "nothing to press, so it shouldn't burn"); p.setItem(IN, new ItemStack(Items.IRON_INGOT, 2)); });
        h.runAfterDelay(95, () -> is(e.lit() && p.finished().isEmpty(), "lit, and not done yet: " + e.lit() + p.finished()));
        h.runAfterDelay(125, () -> is(p.finished().getCount() == 1, "a plate takes about 67 ticks: " + p.finished()));
        h.runAfterDelay(200, () -> { is(p.finished().getCount() == 2, "two plates: " + p.finished()); is(!e.lit(), "still burning with nothing to do"); int left = burn(e); is(left > 1600 - 170 && left < 1600 - 120, "two plates should burn about 140 of 1600, left " + left);
            h.runAfterDelay(60, () -> { is(burn(e) == left && e.fuel().getCount() == 1, "fuel went on burning"); is(!click(h, who, ENGINE, ItemStack.EMPTY, false).isEmpty() || has(who, Items.COAL) == 1, "an empty hand should take the coal back"); is(e.fuel().isEmpty(), "coal left in it"); who.discard(); h.succeed(); }); });
    }

    @InGame(ticks = 200)
    public static void anEmptyEngineTurnsNothing(GameTestHelper h) {
        var e = engine(h); var p = (MechanicalPressBlockEntity) h.getBlockEntity(AT); p.setItem(IN, new ItemStack(Items.IRON_INGOT));
        h.runAfterDelay(150, () -> { is(!p.isTurning() && p.finished().isEmpty() && !e.lit(), "it ran with no fuel"); h.setBlock(ENGINE, Blocks.AIR); h.assertItemEntityCountIs(Registry.DRIVE_BELT.get(), ENGINE, 5, 3); h.succeed(); });
    }

    @InGame(ticks = 200)
    public static void hoppersFeedTheEngineAndThePress(GameTestHelper h) {
        engine(h); h.setBlock(ENGINE.above(), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN)); ((Container) h.getBlockEntity(ENGINE.above())).setItem(0, new ItemStack(Items.COAL, 3));
        h.setBlock(AT.west(), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.EAST)); ((Container) h.getBlockEntity(AT.west())).setItem(0, new ItemStack(Items.IRON_INGOT)); ((Container) h.getBlockEntity(AT.west())).setItem(1, new ItemStack(Items.DIRT));
        h.setBlock(AT.below(), Blocks.HOPPER);
        h.runAfterDelay(150, () -> { is(((Container) h.getBlockEntity(AT.below())).countItem(Registry.IRON_PLATE.get()) == 1, "a plate should come out below"); is(((Container) h.getBlockEntity(AT.west())).countItem(Items.DIRT) == 1, "dirt went in"); h.succeed(); });
    }
}
