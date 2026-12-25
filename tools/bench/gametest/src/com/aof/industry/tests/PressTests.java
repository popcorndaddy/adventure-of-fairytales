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
    private static final BlockPos AT = new BlockPos(3, 2, 3), ENGINE = new BlockPos(3, 2, 4);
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

    // ---- the engine ----
    private static EmberEngineBlockEntity engine(GameTestHelper h) {
        h.setBlock(AT, Registry.MECHANICAL_PRESS.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        h.setBlock(ENGINE, Registry.EMBER_ENGINE.get().defaultBlockState().setValue(EmberEngineBlock.FACING, Direction.EAST));
        return (EmberEngineBlockEntity) h.getBlockEntity(ENGINE);
    }
    private static int burn(EmberEngineBlockEntity e) { return e.saveWithoutMetadata().getInt("BurnLeft"); }

    @InGame(ticks = 400)
    public static void theEngineTurnsAPressTwiceAsFast(GameTestHelper h) {
        var e = engine(h); var p = (MechanicalPressBlockEntity) h.getBlockEntity(AT); Player who = h.makeMockPlayer();
        e.container().setItem(0, new ItemStack(Items.COAL, 2));
        h.runAfterDelay(40, () -> { is(!e.lit() && e.fuel().getCount() == 2, "nothing to press, so it shouldn't burn"); p.setItem(IN, new ItemStack(Items.IRON_INGOT, 2)); });
        h.runAfterDelay(95, () -> is(e.lit() && count(h, p, Registry.IRON_PLATE.get()) == 0, "lit, and not done yet: " + e.lit() + p.finished()));
        h.runAfterDelay(125, () -> is(count(h, p, Registry.IRON_PLATE.get()) == 1, "a plate takes about 67 ticks: " + p.finished()));
        h.runAfterDelay(200, () -> { is(count(h, p, Registry.IRON_PLATE.get()) == 2, "two plates: " + p.finished()); is(!e.lit(), "still burning with nothing to do"); int left = burn(e); is(left > 1600 - 170 && left < 1600 - 120, "two plates should burn about 140 of 1600, left " + left);
            h.runAfterDelay(60, () -> { is(burn(e) == left && e.fuel().getCount() == 1, "fuel went on burning"); who.discard(); h.succeed(); }); });
    }

    @InGame(ticks = 200)
    public static void anEmptyEngineTurnsNothing(GameTestHelper h) {
        var e = engine(h); var p = (MechanicalPressBlockEntity) h.getBlockEntity(AT); p.setItem(IN, new ItemStack(Items.IRON_INGOT));
        h.runAfterDelay(150, () -> { is(!p.isTurning() && p.made() == 0 && !e.lit(), "it ran with no fuel"); h.setBlock(ENGINE, Blocks.AIR); h.succeed(); });
    }

    @InGame(ticks = 200)
    public static void hoppersFeedTheEngineAndThePress(GameTestHelper h) {
        engine(h); h.setBlock(ENGINE.above(), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN)); ((Container) h.getBlockEntity(ENGINE.above())).setItem(0, new ItemStack(Items.COAL, 3));
        h.setBlock(AT.west(), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.EAST)); ((Container) h.getBlockEntity(AT.west())).setItem(0, new ItemStack(Items.IRON_INGOT)); ((Container) h.getBlockEntity(AT.west())).setItem(1, new ItemStack(Items.DIRT));
        h.setBlock(AT.below(), Blocks.HOPPER);
        h.runAfterDelay(150, () -> { is(((Container) h.getBlockEntity(AT.below())).countItem(Registry.IRON_PLATE.get()) == 1, "a plate should come out below"); is(((Container) h.getBlockEntity(AT.west())).countItem(Items.DIRT) == 1, "dirt went in"); h.succeed(); });
    }

    /** It turns everything it touches, a Crusher as well, and nothing a block away. */
    @InGame(ticks = 300)
    public static void theEngineTurnsWhatItTouches(GameTestHelper h) {
        var e = engine(h); var p = (MechanicalPressBlockEntity) h.getBlockEntity(AT); e.container().setItem(0, new ItemStack(Items.COAL));
        BlockPos above = ENGINE.above(), far = new BlockPos(3, 2, 6); BlockPos[] near = {ENGINE.east(), ENGINE.west(), above, ENGINE.below()};
        for (BlockPos b : near) h.setBlock(b, Registry.MECHANICAL_PRESS.get()); h.setBlock(far, Registry.MECHANICAL_PRESS.get());
        h.setBlock(ENGINE.east(), Registry.CRUSHER.get()); ((com.aof.industry.machine.MachineBlockEntity) h.getBlockEntity(ENGINE.east())).setItem(0, new ItemStack(Items.RAW_IRON));
        p.setItem(IN, new ItemStack(Items.IRON_INGOT, 4)); ((MechanicalPressBlockEntity) h.getBlockEntity(far)).setItem(IN, new ItemStack(Items.IRON_INGOT));
        for (BlockPos b : new BlockPos[]{ENGINE.west(), above, ENGINE.below()}) ((MechanicalPressBlockEntity) h.getBlockEntity(b)).setItem(IN, new ItemStack(Items.IRON_INGOT));
        h.runAfterDelay(110, () -> {
            is(e.lit() && p.made() >= 1, "the press in front: " + p.made());
            for (BlockPos b : new BlockPos[]{ENGINE.west(), above, ENGINE.below()}) is(((MechanicalPressBlockEntity) h.getBlockEntity(b)).made() == 1, "no plate at " + b);
            is(((com.aof.industry.machine.MachineBlockEntity) h.getBlockEntity(ENGINE.east())).isTurning(), "the crusher should turn");
            is(!((MechanicalPressBlockEntity) h.getBlockEntity(far)).isTurning(), "a press it doesn't touch turned"); h.succeed();
        });
    }

    /** Any furnace fuel: Ember Charge burns as long as it does in a furnace, and a lava bucket leaves its bucket, which a hopper may take. */
    @InGame(ticks = 200)
    public static void theEngineBurnsAnyFuel(GameTestHelper h) {
        var e = engine(h); var p = (MechanicalPressBlockEntity) h.getBlockEntity(AT); Player who = h.makeMockPlayer();
        is(EmberEngineBlockEntity.isFuel(new ItemStack(Registry.EMBER_CHARGE.get())) && EmberEngineBlockEntity.isFuel(new ItemStack(Items.OAK_PLANKS)) && EmberEngineBlockEntity.isFuel(new ItemStack(Items.LAVA_BUCKET)) && !EmberEngineBlockEntity.isFuel(new ItemStack(Items.DIRT)) && !EmberEngineBlockEntity.isFuel(new ItemStack(Registry.EMBER_DUST.get())), "what it burns");
        is(click(h, who, ENGINE, new ItemStack(Registry.EMBER_CHARGE.get(), 3), false).isEmpty() && e.fuel().getCount() == 3, "a right-click puts the whole stack in: " + e.fuel());
        click(h, who, ENGINE, ItemStack.EMPTY, false); is(e.fuel().isEmpty() && has(who, Registry.EMBER_CHARGE.get()) == 3, "an empty hand takes it back");
        who.getInventory().clearContent(); click(h, who, ENGINE, new ItemStack(Registry.EMBER_CHARGE.get(), 3), false); who.discard();
        var hopper = e.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER, Direction.DOWN).resolve().orElseThrow(); is(hopper.extractItem(0, 64, true).isEmpty(), "a hopper must not take the fuel back out");
        p.setItem(IN, new ItemStack(Items.IRON_INGOT, 3));
        h.runAfterDelay(30, () -> { is(e.lit() && burn(e) > 23900 && e.fuel().getCount() == 2, "Ember Charge should last 24000 ticks: " + burn(e)); var t = e.saveWithoutMetadata(); t.putInt("BurnLeft", 0); e.load(t); e.container().setItem(0, new ItemStack(Items.LAVA_BUCKET)); });
        h.runAfterDelay(60, () -> { is(e.lit() && burn(e) > 19900 && e.fuel().is(Items.BUCKET) && hopper.extractItem(0, 1, true).is(Items.BUCKET), "lava should leave a bucket: " + e.fuel() + burn(e)); h.succeed(); });
    }

    /** The fuel panel's numbers against what really happens: an engine turning a press, and a smelter on its own fire. */
    @InGame(ticks = 500)
    public static void theFuelPanelTellsTheTruth(GameTestHelper h) {
        var e = engine(h); var p = (MechanicalPressBlockEntity) h.getBlockEntity(AT); e.container().setItem(0, new ItemStack(Items.COAL, 4)); p.setItem(IN, new ItemStack(Items.IRON_INGOT, 3));
        BlockPos at = new BlockPos(0, 2, 0); h.setBlock(at, Registry.HEARTH_SMELTER.get()); var s = (com.aof.industry.machine.HearthSmelterBlockEntity) h.getBlockEntity(at);
        s.setItem(0, new ItemStack(Items.RAW_IRON, 2)); s.setItem(com.aof.industry.machine.HearthSmelterBlockEntity.FUEL, new ItemStack(Items.COAL, 2)); s.setItem(com.aof.industry.machine.HearthSmelterBlockEntity.UPG + 1, new ItemStack(Registry.EFFICIENCY_UPGRADE.get()));
        double[] first = new double[4];
        h.runAfterDelay(20, () -> {
            var r = com.aof.industry.power.PowerReading.read(sent(e)); is(r.left() > 6300 && r.left() <= 6400 && r.perSecond() == 20 && r.state() == com.aof.industry.power.PowerReading.State.BURNING, "engine: " + r);
            var q = com.aof.industry.power.PowerReading.read(sent(s)); is(Math.abs(q.each() - 160 / 1.1) < 0.5 && Math.abs(q.perSecond() - 16) < 0.2 && q.makes() >= 19 && q.makes() <= 22, "smelter (1.1 times a furnace): " + q);
            first[0] = r.left(); first[1] = r.each(); first[2] = q.left(); first[3] = q.each(); is(p.power().state() == com.aof.industry.power.PowerReading.State.TURNED, "press: " + p.power());
        });
        h.runAfterDelay(450, () -> {
            double engineUsed = 6400 - e.power().left(), smelterUsed = 3200 - s.power().left();
            is(p.made() == 3 && Math.abs(engineUsed - 3 * first[1]) < 25, "3 plates took " + engineUsed + ", the panel said " + first[1] + " each");
            is(s.getItem(com.aof.industry.machine.HearthSmelterBlockEntity.OUT).getCount() == 2 && s.isBurning(), "smelted " + s.getItem(7)); is(e.power().state() == com.aof.industry.power.PowerReading.State.IDLE && e.power().makes() == -1, "idle: " + e.power()); h.succeed();
        });
    }
    private static net.minecraft.world.inventory.ContainerData sent(com.aof.industry.power.PowerReading.Source s) {       // as the client gets it: shorts
        var d = com.aof.industry.power.PowerReading.send(s); var c = new net.minecraft.world.inventory.SimpleContainerData(d.getCount()); for (int i = 0; i < d.getCount(); i++) c.set(i, (short) d.get(i)); return c;
    }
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
        Player who = h.makeMockPlayer(); BlockPos c = new BlockPos(1, 2, 1), s = new BlockPos(5, 2, 1), u = new BlockPos(1, 2, 5), g = c.west();   // beside the Crusher, not in front, so the crushed iron pops out into the open
        h.setBlock(c, Registry.CRUSHER.get()); h.setBlock(s, Registry.HEARTH_SMELTER.get()); h.setBlock(u, Registry.ALLOY_CRUCIBLE.get()); h.setBlock(g, Registry.EMBER_BOILER.get());
        ((com.aof.industry.machine.MachineBlockEntity) h.getBlockEntity(g)).setItem(com.aof.industry.heat.EmberBoilerBlockEntity.FUEL, new ItemStack(Items.COAL, 4));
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
