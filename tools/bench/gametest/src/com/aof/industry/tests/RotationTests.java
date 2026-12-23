package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.belt.BeltNode;
import com.aof.industry.belt.Belts;
import com.aof.industry.belt.DriveBeltItem;
import com.aof.industry.crank.HandCrankBlock;
import com.aof.industry.heat.EmberBoilerBlockEntity;
import com.aof.industry.machine.MachineBlock;
import com.aof.industry.machine.MechanicalPressBlockEntity;
import com.aof.industry.wheel.WaterWheelBlock;
import com.aof.industry.wrench.FaceMode;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/** Shared heat and rotation in a real world (redesign v2, Ch 3 and 4). A plate takes 134 ticks by hand or water, 67 by engine. */
public class RotationTests {
    private static final int OUT = MechanicalPressBlockEntity.OUT;
    private static final BlockPos PRESS = new BlockPos(3, 2, 3), NORTH = PRESS.north();

    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }

    private static MechanicalPressBlockEntity press(GameTestHelper h, Block block, BlockPos at, int iron) {
        h.setBlock(at, block.defaultBlockState().setValue(MachineBlock.FACING, Direction.SOUTH));
        MechanicalPressBlockEntity p = (MechanicalPressBlockEntity) h.getBlockEntity(at);
        p.setItem(0, new ItemStack(Items.IRON_INGOT, iron));
        return p;
    }
    private static MechanicalPressBlockEntity press(GameTestHelper h, int iron) { return press(h, Registry.MECHANICAL_PRESS.get(), PRESS, iron); }
    private static int plates(MechanicalPressBlockEntity p) { return (int) p.made(); }

    /** A walled channel under the wheel (z = 2), with a source at its east end so the water runs west. */
    private static void channel(GameTestHelper h, boolean running) {
        for (int x = 0; x < 7; x++) {
            h.setBlock(new BlockPos(x, 0, 2), Blocks.STONE);
            h.setBlock(new BlockPos(x, 1, 1), Blocks.STONE);
            h.setBlock(new BlockPos(x, 1, 3), Blocks.STONE);
        }
        h.setBlock(new BlockPos(0, 1, 2), Blocks.STONE); h.setBlock(new BlockPos(6, 1, 2), Blocks.STONE);
        if (running) h.setBlock(new BlockPos(5, 1, 2), Blocks.WATER);
        else for (int x = 1; x < 6; x++) h.setBlock(new BlockPos(x, 1, 2), Blocks.WATER);
    }
    private static final BlockPos WHEEL = NORTH;
    /** The scene for a failed test: every block that isn't air, with its place. */
    private static String scene(GameTestHelper h) {
        var b = new StringBuilder(" | game time " + h.getTick());
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(0, 1, 0), new BlockPos(6, 5, 6))) { var st = h.getBlockState(p); if (!st.isAir() && !st.is(Blocks.STONE)) b.append("; ").append(p.toShortString()).append(' ').append(st.toString().replace("Block{", "").replace("minecraft:", "")); }
        return b.toString();
    }
    private static void wheel(GameTestHelper h) { h.setBlock(WHEEL, Registry.WATER_WHEEL.get().defaultBlockState().setValue(WaterWheelBlock.FACING, Direction.NORTH)); }
    private static Belts.End end(GameTestHelper h, BlockPos p, Direction face) { return new Belts.End(h.absolutePos(p), face); }
    /** Ties a belt the way the item does, or fails with the reason it can't. */
    private static void belt(GameTestHelper h, BlockPos a, Direction af, BlockPos b, Direction bf) {
        String why = Belts.problem(h.getLevel(), end(h, a, af), end(h, b, bf));
        is(why == null, "the belt didn't fit: " + why + scene(h));
        Belts.tie(h.getLevel(), end(h, a, af), end(h, b, bf), 3);
    }
    private static void no(GameTestHelper h, String want, BlockPos a, Direction af, BlockPos b, Direction bf) {
        String why = Belts.problem(h.getLevel(), end(h, a, af), end(h, b, bf)); is(want.equals(why), "expected " + want + ", got " + why);
    }
    private static final BlockPos FAR = new BlockPos(3, 2, 5);

    @InGame(ticks = 400)
    public static void runningWaterTurnsThePress(GameTestHelper h) {
        channel(h, true); wheel(h);
        h.runAfterDelay(60, () -> {
            var p = press(h, Registry.MECHANICAL_PRESS.get(), FAR, 4); belt(h, WHEEL, Direction.UP, FAR, Direction.NORTH);
            h.runAfterDelay(120, () -> is(plates(p) == 0, "a wheel should take about 134 ticks (plate within 120)"));
            h.runAfterDelay(150, () -> { is(plates(p) == 1, "expected 1 plate after 150 ticks, got " + plates(p)); h.succeed(); });
        });
    }

    /** Owner, 20 Dec: a pond should turn it too, just more slowly (walkthrough, 23 Dec: 0.8 of running water, so 60% speed: a plate in
     *  about 167 ticks, not 134). */
    @InGame(ticks = 340)
    public static void stillWaterTurnsItSlowly(GameTestHelper h) {
        channel(h, false); wheel(h); var p = press(h, Registry.MECHANICAL_PRESS.get(), FAR, 4); belt(h, WHEEL, Direction.UP, FAR, Direction.NORTH);
        h.runAfterDelay(60, () -> is(p.isTurning(), "still water should turn it" + scene(h)));
        h.runAfterDelay(150, () -> is(plates(p) == 0, "slower than running water"));
        h.runAfterDelay(320, () -> { is(plates(p) == 1, "a plate by now: " + plates(p)); h.succeed(); });
    }

    /** Owner, 20 Dec: look at water and the wheel sits just above it, however deep. */
    @InGame(ticks = 60)
    public static void aWheelSitsOnTheWater(GameTestHelper h) {
        for (int y = 1; y <= 3; y++) h.setBlock(new BlockPos(3, y, 3), Blocks.WATER);
        var p = h.makeMockSurvivalPlayer(); BlockPos o = h.absolutePos(new BlockPos(3, 6, 3)); p.moveTo(o.getX() + 0.5, o.getY(), o.getZ() + 0.5, 0, 90);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Registry.WATER_WHEEL.get())); p.getMainHandItem().use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        h.assertBlockPresent(Registry.WATER_WHEEL.get(), new BlockPos(3, 4, 3)); is(h.getBlockState(new BlockPos(3, 4, 3)).getValue(WaterWheelBlock.DEEP), "its legs reach down into the water"); p.discard(); h.succeed();
    }

    @InGame(ticks = 300)
    public static void waterDoesNotWashTheWheelAway(GameTestHelper h) {
        press(h, 1); wheel(h);
        h.setBlock(NORTH.above(), Blocks.WATER);
        h.runAfterDelay(100, () -> { h.assertBlockPresent(Registry.WATER_WHEEL.get(), NORTH); h.succeed(); });
    }

    @InGame(ticks = 200)
    public static void beltFallsWhenItsMachineGoes(GameTestHelper h) {
        press(h, Registry.MECHANICAL_PRESS.get(), FAR, 1); wheel(h); belt(h, WHEEL, Direction.UP, FAR, Direction.NORTH);
        var w = (BeltNode) h.getBlockEntity(WHEEL);
        h.runAfterDelay(5, () -> h.setBlock(FAR, Blocks.AIR));
        h.runAfterDelay(30, () -> { is(w.links().isEmpty(), "the belt is still tied"); h.assertItemEntityCountIs(Registry.DRIVE_BELT.get(), FAR, 3, 3); h.succeed(); });
    }

    @InGame(ticks = 500)
    public static void aPostCarriesTheBeltOn(GameTestHelper h) {
        channel(h, true); wheel(h);
        BlockPos post = new BlockPos(1, 2, 4), second = new BlockPos(5, 2, 0), third = new BlockPos(6, 2, 5);
        h.setBlock(post, Registry.BELT_POST.get());
        var p = press(h, Registry.MECHANICAL_PRESS.get(), FAR, 4); var q = press(h, Registry.MECHANICAL_PRESS.get(), second, 4);
        h.setBlock(second, Registry.MECHANICAL_PRESS.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH)); q = (MechanicalPressBlockEntity) h.getBlockEntity(second); q.setItem(0, new ItemStack(Items.IRON_INGOT, 4)); var q2 = q;
        belt(h, FAR, Direction.NORTH, post, Direction.UP); belt(h, post, Direction.UP, WHEEL, Direction.UP); belt(h, second, Direction.SOUTH, WHEEL, Direction.UP);     // one belt on each end of the wheel
        no(h, "loop", post, Direction.UP, WHEEL, Direction.UP); no(h, "has_belt", FAR, Direction.NORTH, WHEEL, Direction.UP);
        press(h, Registry.MECHANICAL_PRESS.get(), third, 1); no(h, "wheel_end", third, Direction.NORTH, WHEEL, Direction.UP);                       // that end is taken
        h.runAfterDelay(80, () -> is(p.isTurning() && q2.isTurning(), "both presses should turn: " + p.isTurning() + " " + q2.isTurning() + scene(h)));
        h.runAfterDelay(81, () -> h.setBlock(post, Blocks.AIR));
        h.runAfterDelay(130, () -> { is(!p.isTurning() && q2.isTurning(), "only the press behind the broken post should stop"); h.assertItemEntityCountIs(Registry.DRIVE_BELT.get(), post, 3, 6); h.succeed(); });
    }

    @InGame(ticks = 100)
    public static void beltRules(GameTestHelper h) {
        wheel(h); press(h, Registry.MECHANICAL_PRESS.get(), FAR, 1); press(h, Registry.MECHANICAL_PRESS.get(), new BlockPos(5, 2, 5), 1);
        no(h, "two_machines", FAR, Direction.NORTH, new BlockPos(5, 2, 5), Direction.NORTH); no(h, "same", WHEEL, Direction.UP, WHEEL, Direction.UP);
        h.setBlock(new BlockPos(3, 2, 4), Blocks.STONE); h.setBlock(new BlockPos(3, 3, 4), Blocks.STONE);
        no(h, "blocked", WHEEL, Direction.UP, FAR, Direction.NORTH);
        BlockPos a = new BlockPos(0, 0, 6), b = new BlockPos(0, 6, 6); h.setBlock(a, Registry.BELT_POST.get()); h.setBlock(b, Registry.BELT_POST.get());
        no(h, "too_far", a, Direction.UP, b, Direction.UP);
        is(Belts.cost(0.6) == 1 && Belts.cost(1.4) == 1 && Belts.cost(1.6) == 2 && Belts.cost(5.5) == 5, "a belt should cover about a block");
        h.succeed();
    }

    /** Colten's screenshot, 20 Dec: the lower strand cut through the post. From one post to another, every way and slope
     *  that's allowed: no strand may touch either post's pole or the bar of its fork. */
    @InGame(ticks = 100)
    public static void beltsNeverCutThroughAPost(GameTestHelper h) {
        BlockPos a = new BlockPos(3, 3, 3); h.setBlock(a, Registry.BELT_POST.get()); int tried = 0;
        for (BlockPos b : BlockPos.betweenClosed(0, 0, 0, 6, 6, 6)) {
            if (b.getX() == 3 && b.getZ() == 3) continue;
            BlockPos at = b.immutable(); h.setBlock(at, Registry.BELT_POST.get());
            if (Belts.problem(h.getLevel(), end(h, a, Direction.UP), end(h, at, Direction.UP)) == null) {
                tried++;
                var path = Belts.path(h.getLevel(), end(h, a, Direction.UP), end(h, at, Direction.UP));
                for (boolean lower : new boolean[]{true, false}) for (var v : Belts.strand(path, lower, 200)) { clear(path.from(), path, v, at); clear(path.to(), path, v, at); }
            }
            h.setBlock(at, Blocks.AIR);
        }
        is(tried > 100, "only " + tried + " runs were allowed"); h.succeed();
    }
    private static void clear(net.minecraft.world.phys.Vec3 pulley, Belts.Path path, net.minecraft.world.phys.Vec3 v, BlockPos to) {
        var d = v.subtract(pulley); double up = d.y * 16, along = Math.abs(d.dot(path.axle())) * 16, across = Math.abs(d.x * path.axle().z - d.z * path.axle().x) * 16;
        is(!(up < -6.9 && up > -8.1 && across < 1.1 && along < 2.6), "cuts the fork's bar towards " + to);
        is(!(up < -7.9 && Math.max(Math.abs(d.x), Math.abs(d.z)) * 16 < 2.1), "cuts the pole towards " + to);
    }

    /** Belts on one post never share space: straight runs sit side by side, a corner gets the next fork up. */
    @InGame(ticks = 100)
    public static void beltsOnAPostKeepApart(GameTestHelper h) {
        BlockPos mid = new BlockPos(3, 1, 3); BlockPos[] ends = {new BlockPos(0, 1, 3), new BlockPos(6, 1, 3), new BlockPos(3, 1, 0), new BlockPos(3, 1, 6)};
        h.setBlock(mid, Registry.BELT_POST.get());
        for (BlockPos e : ends) { h.setBlock(e, Registry.BELT_POST.get()); belt(h, mid, Direction.UP, e, Direction.UP); }
        var n = (BeltNode) h.getBlockEntity(mid); var forks = Belts.forks(h.getLevel(), h.absolutePos(mid), n, null);
        is(forks.size() == 2 && forks.get(0).belts().size() == 2 && forks.get(1).belts().size() == 2, "forks: " + forks);
        for (int i = 0; i < 4; i++) for (int j = 0; j < i; j++) {
            var x = Belts.path(h.getLevel(), end(h, mid, Direction.UP), end(h, ends[i], Direction.UP)).from(); var y = Belts.path(h.getLevel(), end(h, mid, Direction.UP), end(h, ends[j], Direction.UP)).from();
            is(x.distanceTo(y) * 16 > 4.5, "pulleys " + i + " and " + j + " overlap: " + x.distanceTo(y) * 16);
        }
        h.succeed();
    }

    /** A belt can't run through the machine it's tied to, and a press only takes one on its back. */
    @InGame(ticks = 100)
    public static void beltsClearTheirMachine(GameTestHelper h) {
        wheel(h); press(h, Registry.MECHANICAL_PRESS.get(), FAR, 1);
        no(h, "no_grip", WHEEL, Direction.UP, FAR, Direction.SOUTH); no(h, "no_grip", WHEEL, Direction.UP, FAR, Direction.EAST);       // its open front and sides
        is(Belts.problem(h.getLevel(), end(h, WHEEL, Direction.UP), end(h, FAR, Direction.NORTH)) == null, "the facing side should work");
        no(h, "no_grip", WHEEL, Direction.UP, FAR, Direction.UP);                                             // the screw's place, for a crank only
        h.setBlock(FAR, Registry.MECHANICAL_PRESS.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        no(h, "wrong_side", WHEEL, Direction.UP, FAR, Direction.SOUTH);                                     // its back, with the press itself in the way
        h.succeed();
    }

    @InGame(ticks = 100)
    public static void theItemTiesAndTheWrenchUnties(GameTestHelper h) {
        wheel(h); press(h, Registry.MECHANICAL_PRESS.get(), FAR, 1);
        var p = h.makeMockSurvivalPlayer(); var s = new ItemStack(Registry.DRIVE_BELT.get(), 8); p.setItemInHand(InteractionHand.MAIN_HAND, s);
        click(h, p, WHEEL, Direction.UP); is(DriveBeltItem.first(s, h.getLevel()) != null, "the belt should be in hand, tied to the wheel");
        click(h, p, FAR, Direction.NORTH);
        var w = (BeltNode) h.getBlockEntity(WHEEL); is(w.links().size() == 1, "no belt was tied");
        int used = 8 - s.getCount(); is(used >= 1 && used <= 4 && used == w.links().get(0).cost(), "belts used: " + used);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Registry.ARTIFICERS_WRENCH.get()));
        click(h, p, FAR, Direction.NORTH);
        is(w.links().isEmpty(), "the wrench didn't take the belt off"); is(p.getInventory().countItem(Registry.DRIVE_BELT.get()) == used, "belts given back: " + p.getInventory().countItem(Registry.DRIVE_BELT.get()));
        h.succeed();
    }
    static void click(GameTestHelper h, net.minecraft.world.entity.player.Player p, BlockPos at, Direction face) { click(h, p, at, face, net.minecraft.world.phys.Vec3.atCenterOf(h.absolutePos(at)).relative(face, 0.5)); }
    static void click(GameTestHelper h, net.minecraft.world.entity.player.Player p, BlockPos at, Direction face, net.minecraft.world.phys.Vec3 where) {
        var s = p.getMainHandItem(); var hit = new net.minecraft.world.phys.BlockHitResult(where, face, h.absolutePos(at), false);
        s.onItemUseFirst(new net.minecraft.world.item.context.UseOnContext(p, InteractionHand.MAIN_HAND, hit));
    }

    /** Creative motor at z = 1 turning a shaft at z = 2 that runs into the press's north face. */
    private static KineticBlockEntity shaft(GameTestHelper h) {
        h.setBlock(NORTH, AllBlocks.SHAFT.getDefaultState().setValue(RotatedPillarKineticBlock.AXIS, Direction.Axis.Z));
        h.setBlock(NORTH.north(), AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(DirectionalKineticBlock.FACING, Direction.SOUTH));
        return (KineticBlockEntity) h.getBlockEntity(NORTH);
    }
    private static float stress(KineticBlockEntity k) { return k.hasNetwork() ? k.getOrCreateNetwork().members.getOrDefault(k, -1f) : -2f; }

    @InGame(ticks = 400)
    public static void createShaftTurnsThePress(GameTestHelper h) {
        var p = press(h, 4); var k = shaft(h);
        h.runAfterDelay(40, () -> is(k.getSpeed() != 0 && p.isTurning(), "shaft speed " + k.getSpeed() + ", turning " + p.isTurning()));
        h.runAfterDelay(50, () -> is(Math.abs(stress(k) - 4) < 0.01, "the press should cost 4 SU per RPM, got " + stress(k)));
        h.runAfterDelay(180, () -> is(plates(p) == 1, "expected 1 plate, got " + plates(p)));
        h.runAfterDelay(181, () -> h.setBlock(PRESS, Blocks.AIR));
        h.runAfterDelay(185, () -> { is(stress(k) == 0, "with the press gone the shaft still carries " + stress(k)); h.succeed(); });
    }

    @InGame(ticks = 300)
    public static void sidewaysShaftDoesNothing(GameTestHelper h) {
        var p = press(h, 4);
        h.setBlock(NORTH, AllBlocks.SHAFT.getDefaultState().setValue(RotatedPillarKineticBlock.AXIS, Direction.Axis.X));
        h.setBlock(NORTH.west(), AllBlocks.CREATIVE_MOTOR.getDefaultState().setValue(DirectionalKineticBlock.FACING, Direction.EAST));
        h.runAfterDelay(60, () -> { is(!p.isTurning(), "a shaft running past the press turned it"); h.succeed(); });
    }

    @InGame(ticks = 300)
    public static void closedFaceStopsTheShaftAndItsCost(GameTestHelper h) {
        var p = press(h, 4); var k = shaft(h);
        h.runAfterDelay(40, () -> { is(p.isTurning(), "should turn at first"); p.faces().set(Direction.NORTH.get3DDataValue(), FaceMode.CLOSED); p.facesChanged(); });
        h.runAfterDelay(42, () -> is(stress(k) == 0, "closed face still costs " + stress(k)));
        h.runAfterDelay(60, () -> { is(!p.isTurning(), "closed face still turns the press"); h.succeed(); });
    }

    @InGame(ticks = 400, batch = "overstress")
    public static void overstressedShaftStopsThePress(GameTestHelper h) {
        double was = ServerConfig.CREATE_STRESS.get();
        var p = press(h, 4); var k = shaft(h);
        h.runAfterDelay(40, () -> { is(p.isTurning(), "should turn at first"); ServerConfig.CREATE_STRESS.set(1024.0 * 1.0); });
        // a creative motor gives 16384 SU per RPM: seventeen presses' worth of the top setting is out of reach, so load the shaft by hand
        h.runAfterDelay(60, () -> k.getOrCreateNetwork().updateCapacityFor((KineticBlockEntity) h.getBlockEntity(NORTH.north()), 10f));
        h.runAfterDelay(80, () -> {
            boolean over = k.isOverStressed(), turning = p.isTurning();
            ServerConfig.CREATE_STRESS.set(was);
            is(over, "the network should be overstressed"); is(!turning, "an overstressed shaft still turns the press");
            h.succeed();
        });
    }

    @InGame(ticks = 200)
    public static void turnedPressNeverFlickers(GameTestHelper h) {
        var p = press(h, 16);
        for (int t = 1; t < 100; t++) h.runAfterDelay(t, () -> p.turn(Direction.UP, 10));
        for (int t = 5; t < 100; t++) { int at = t; h.runAfterDelay(t, () -> is(p.isWorking(), "the press stopped showing as working at tick " + at)); }
        h.runAfterDelay(125, () -> { is(!p.isWorking(), "still showing as working after the turning stopped"); h.succeed(); });
    }

    @InGame(ticks = 300)
    public static void higherTierKeepsItsBatchWhenTurned(GameTestHelper h) {
        var p = press(h, Registry.IRON_MECHANICAL_PRESS.get(), PRESS, 9);
        for (int t = 1; t < 150; t++) h.runAfterDelay(t, () -> p.turn(Direction.UP, 10));
        h.runAfterDelay(145, () -> { is(plates(p) == 3, "an Iron-bound press should stamp 3 a stroke, got " + plates(p)); h.succeed(); });
    }

    private static com.aof.industry.ore.CrusherBlockEntity crusher(GameTestHelper h, int ore) {
        h.setBlock(PRESS, Registry.CRUSHER.get()); var c = (com.aof.industry.ore.CrusherBlockEntity) h.getBlockEntity(PRESS); c.setItem(0, new ItemStack(Items.RAW_IRON, ore)); return c;
    }
    private static int crushed(com.aof.industry.ore.CrusherBlockEntity c) { int n = c.countItem(Registry.CRUSHED_IRON.get()); for (var e : c.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(c.getBlockPos()).inflate(3))) if (e.getItem().is(Registry.CRUSHED_IRON.get())) n += e.getItem().getCount(); return n; }      // in it, or popped out

    @InGame(ticks = 300)
    public static void fuelWinsBecauseItIsFaster(GameTestHelper h) {
        // the Crusher has no fuel slot now (walkthrough, 23 Dec): a generator's heat is the faster way, so it wins over turning
        var c = crusher(h, 4); OreTests.generator(h, PRESS.west());
        for (int t = 1; t < 120; t++) h.runAfterDelay(t, () -> c.turn(Direction.UP, 10));
        h.runAfterDelay(110, () -> { is(c.isHeated(), "the generator's heat should run it"); is(crushed(c) >= 1 && crushed(c) <= 2, "heated speed expected (one ore, maybe a second crushed ore), got " + crushed(c)); h.succeed(); });
    }

    @InGame(ticks = 100)
    public static void handCrankStrokes(GameTestHelper h) {
        var p = press(h, 4);
        h.setBlock(PRESS.above(), Registry.HAND_CRANK.get().defaultBlockState().setValue(HandCrankBlock.FACING, Direction.UP));
        h.useBlock(PRESS.above());
        h.runAfterDelay(2, () -> { is(p.isTurning(), "a use of the crank should turn the press"); h.succeed(); });
    }

    // ---- shared heat ----
    private static EmberBoilerBlockEntity boiler(GameTestHelper h, BlockPos at) {
        h.setBlock(at, Registry.EMBER_BOILER.get()); return (EmberBoilerBlockEntity) h.getBlockEntity(at);
    }
    private static double burnLeft(EmberBoilerBlockEntity b) { return b.saveWithoutMetadata().getDouble("BurnLeft"); }

    @InGame(ticks = 500)
    public static void boilerHeatsThroughAPipeThenGoesOut(GameTestHelper h) {
        var c = crusher(h, 1); var b = boiler(h, PRESS.east(2));
        h.setBlock(PRESS.east(), Registry.HEAT_PIPE.get());
        b.setItem(EmberBoilerBlockEntity.FUEL, new ItemStack(Items.COAL, 2));
        h.runAfterDelay(60, () -> is(c.isHeated(), "the crusher should be heated"));
        h.runAfterDelay(130, () -> is(crushed(c) >= 1 && crushed(c) <= 2, "expected 1 ore crushed at full speed (35% give a second crushed ore), got " + crushed(c)));
        h.runAfterDelay(220, () -> {
            is(!b.getBlockState().getValue(MachineBlock.LIT), "the boiler is still lit with nothing to do");
            is(!c.getBlockState().getValue(MachineBlock.LIT), "the crusher is still lit with nothing to do");
            double used = 1600 - burnLeft(b);
            is(used > 82 && used < 98, "one ore should cost about 90 (100 less 10%), used " + used);
            is(b.getItem(EmberBoilerBlockEntity.FUEL).getCount() == 1, "only one coal should be lit");
            h.succeed();
        });
    }

    @InGame(ticks = 100)
    public static void everyRecipeLoaded(GameTestHelper h) {
        var m = h.getLevel().getRecipeManager();
        for (String id : new String[]{"water_wheel", "drive_belt", "belt_post", "item_pipe", "alloy_crucible", "crusher", "sifting_table", "sifter", "hand_crank", "ember_boiler", "brass_heat_pipe", "ember_engine", "gear_shape", "wire_shape", "mechanical_press", "moonsilver_spool", "speed_upgrade"})
            is(m.byKey(new net.minecraft.resources.ResourceLocation("aof_industry", id)).isPresent(), "recipe missing: " + id);
        is(!Block.getDrops(Registry.WATER_WHEEL.get().defaultBlockState(), h.getLevel(), h.absolutePos(PRESS), null).isEmpty(), "the Water Wheel drops nothing");
        h.succeed();
    }
}
