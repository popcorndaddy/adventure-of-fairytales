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

/** Shared heat and rotation in a real world (redesign v2, Ch 3 and 4). A plate takes 100 ticks on fuel, 134 turned. */
public class RotationTests {
    private static final int FUEL = MechanicalPressBlockEntity.FUEL, DIE = MechanicalPressBlockEntity.DIE, OUT = MechanicalPressBlockEntity.OUT;
    private static final BlockPos PRESS = new BlockPos(3, 2, 3), NORTH = PRESS.north();

    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }

    private static MechanicalPressBlockEntity press(GameTestHelper h, Block block, BlockPos at, int iron) {
        h.setBlock(at, block.defaultBlockState().setValue(MachineBlock.FACING, Direction.SOUTH));
        MechanicalPressBlockEntity p = (MechanicalPressBlockEntity) h.getBlockEntity(at);
        p.setItem(DIE, new ItemStack(Registry.PLATE_DIE.get()));
        p.setItem(0, new ItemStack(Items.IRON_INGOT, iron));
        return p;
    }
    private static MechanicalPressBlockEntity press(GameTestHelper h, int iron) { return press(h, Registry.MECHANICAL_PRESS.get(), PRESS, iron); }
    private static int plates(MechanicalPressBlockEntity p) { return p.getItem(OUT).is(Registry.IRON_PLATE.get()) ? p.getItem(OUT).getCount() : 0; }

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
    private static void wheel(GameTestHelper h) { h.setBlock(WHEEL, Registry.WATER_WHEEL.get().defaultBlockState().setValue(WaterWheelBlock.FACING, Direction.NORTH)); }
    private static Belts.End end(GameTestHelper h, BlockPos p, Direction face) { return new Belts.End(h.absolutePos(p), face); }
    /** Ties a belt the way the item does, or fails with the reason it can't. */
    private static void belt(GameTestHelper h, BlockPos a, Direction af, BlockPos b, Direction bf) {
        String why = Belts.problem(h.getLevel(), end(h, a, af), end(h, b, bf));
        is(why == null, "the belt didn't fit: " + why);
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
            var p = press(h, Registry.MECHANICAL_PRESS.get(), FAR, 4); belt(h, WHEEL, Direction.UP, FAR, Direction.UP);
            h.runAfterDelay(120, () -> is(plates(p) == 0, "a turned press must be slower than a fuelled one (plate within 120 ticks)"));
            h.runAfterDelay(150, () -> { is(plates(p) == 1, "expected 1 plate after 150 ticks, got " + plates(p)); is(!p.isBurning(), "no fuel may burn"); h.succeed(); });
        });
    }

    @InGame(ticks = 300)
    public static void stillWaterDoesNothing(GameTestHelper h) {
        channel(h, false); wheel(h); var p = press(h, Registry.MECHANICAL_PRESS.get(), FAR, 4); belt(h, WHEEL, Direction.UP, FAR, Direction.UP);
        h.runAfterDelay(200, () -> { is(plates(p) == 0 && !p.isTurning(), "still water turned the press"); h.succeed(); });
    }

    @InGame(ticks = 300)
    public static void waterDoesNotWashTheWheelAway(GameTestHelper h) {
        press(h, 1); wheel(h);
        h.setBlock(NORTH.above(), Blocks.WATER);
        h.runAfterDelay(100, () -> { h.assertBlockPresent(Registry.WATER_WHEEL.get(), NORTH); h.succeed(); });
    }

    @InGame(ticks = 200)
    public static void beltFallsWhenItsMachineGoes(GameTestHelper h) {
        press(h, Registry.MECHANICAL_PRESS.get(), FAR, 1); wheel(h); belt(h, WHEEL, Direction.UP, FAR, Direction.UP);
        var w = (BeltNode) h.getBlockEntity(WHEEL);
        h.runAfterDelay(5, () -> h.setBlock(FAR, Blocks.AIR));
        h.runAfterDelay(30, () -> { is(w.links().isEmpty(), "the belt is still tied"); h.assertItemEntityCountIs(Registry.DRIVE_BELT.get(), FAR, 3, 3); h.succeed(); });
    }

    @InGame(ticks = 500)
    public static void aPostCarriesTheBeltOn(GameTestHelper h) {
        channel(h, true); wheel(h);
        BlockPos post = new BlockPos(1, 2, 4), second = new BlockPos(5, 2, 5);
        h.setBlock(post, Registry.BELT_POST.get());
        var p = press(h, Registry.MECHANICAL_PRESS.get(), FAR, 4); var q = press(h, Registry.MECHANICAL_PRESS.get(), second, 4);
        belt(h, FAR, Direction.UP, post, Direction.UP); belt(h, post, Direction.UP, WHEEL, Direction.UP); belt(h, second, Direction.UP, WHEEL, Direction.UP);
        no(h, "loop", post, Direction.UP, WHEEL, Direction.UP); no(h, "has_belt", FAR, Direction.UP, WHEEL, Direction.UP);
        h.runAfterDelay(80, () -> is(p.isTurning() && q.isTurning(), "both presses should turn: " + p.isTurning() + " " + q.isTurning()));
        h.runAfterDelay(81, () -> h.setBlock(post, Blocks.AIR));
        h.runAfterDelay(130, () -> { is(!p.isTurning() && q.isTurning(), "only the press behind the broken post should stop"); h.assertItemEntityCountIs(Registry.DRIVE_BELT.get(), post, 3, 6); h.succeed(); });
    }

    @InGame(ticks = 100)
    public static void beltRules(GameTestHelper h) {
        wheel(h); press(h, Registry.MECHANICAL_PRESS.get(), FAR, 1); press(h, Registry.MECHANICAL_PRESS.get(), new BlockPos(5, 2, 5), 1);
        no(h, "two_machines", FAR, Direction.UP, new BlockPos(5, 2, 5), Direction.UP); no(h, "same", WHEEL, Direction.UP, WHEEL, Direction.UP);
        h.setBlock(new BlockPos(3, 2, 4), Blocks.STONE); h.setBlock(new BlockPos(3, 3, 4), Blocks.STONE);
        no(h, "blocked", WHEEL, Direction.UP, FAR, Direction.UP);
        BlockPos a = new BlockPos(0, 0, 6), b = new BlockPos(0, 6, 6); h.setBlock(a, Registry.BELT_POST.get()); h.setBlock(b, Registry.BELT_POST.get());
        no(h, "too_far", a, Direction.UP, b, Direction.UP);
        is(Belts.cost(0.6) == 1 && Belts.cost(1.4) == 1 && Belts.cost(1.6) == 2 && Belts.cost(5.5) == 5, "a belt should cover about a block");
        h.succeed();
    }

    @InGame(ticks = 100)
    public static void theItemTiesAndTheWrenchUnties(GameTestHelper h) {
        wheel(h); press(h, Registry.MECHANICAL_PRESS.get(), FAR, 1);
        var p = h.makeMockSurvivalPlayer(); var s = new ItemStack(Registry.DRIVE_BELT.get(), 8); p.setItemInHand(InteractionHand.MAIN_HAND, s);
        click(h, p, WHEEL, Direction.UP); is(DriveBeltItem.first(s, h.getLevel()) != null, "the belt should be in hand, tied to the wheel");
        click(h, p, FAR, Direction.UP);
        var w = (BeltNode) h.getBlockEntity(WHEEL); is(w.links().size() == 1, "no belt was tied");
        int used = 8 - s.getCount(); is(used >= 1 && used <= 4 && used == w.links().get(0).cost(), "belts used: " + used);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Registry.ARTIFICERS_WRENCH.get()));
        click(h, p, FAR, Direction.UP);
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

    @InGame(ticks = 300)
    public static void fuelWinsBecauseItIsFaster(GameTestHelper h) {
        var p = press(h, 4); p.setItem(FUEL, new ItemStack(Items.COAL));
        for (int t = 1; t < 120; t++) h.runAfterDelay(t, () -> p.turn(Direction.UP, 10));
        h.runAfterDelay(110, () -> { is(p.isBurning(), "coal should burn"); is(plates(p) == 1, "fuelled speed expected, got " + plates(p)); h.succeed(); });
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
        var p = press(h, 1); var b = boiler(h, PRESS.east(2));
        h.setBlock(PRESS.east(), Registry.HEAT_PIPE.get());
        b.setItem(EmberBoilerBlockEntity.FUEL, new ItemStack(Items.COAL, 2));
        h.runAfterDelay(60, () -> is(p.isHeated() && p.isWorking(), "the press should be heated and working"));
        h.runAfterDelay(130, () -> is(plates(p) == 1, "expected 1 plate at full speed, got " + plates(p)));
        h.runAfterDelay(220, () -> {
            is(!b.getBlockState().getValue(MachineBlock.LIT), "the boiler is still lit with nothing to do");
            is(!p.getBlockState().getValue(MachineBlock.LIT), "the press is still lit with nothing to do");
            double used = 1600 - burnLeft(b);
            is(used > 75 && used < 95, "one plate should cost about 80 (100 less 20%), used " + used);
            is(b.getItem(EmberBoilerBlockEntity.FUEL).getCount() == 1, "only one coal should be lit");
            h.succeed();
        });
    }

    @InGame(ticks = 300)
    public static void boilerPaysForAHigherTiersExtraItems(GameTestHelper h) {
        var p = press(h, Registry.IRON_MECHANICAL_PRESS.get(), PRESS, 6); var b = boiler(h, PRESS.east());
        b.setItem(EmberBoilerBlockEntity.FUEL, new ItemStack(Items.COAL));
        h.runAfterDelay(230, () -> {
            is(plates(p) == 6, "two strokes of 3 expected, got " + plates(p));
            h.succeedWhen(() -> { double used = 1600 - burnLeft(b); is(used > 300 && used < 490, "6 plates should cost up to 480, used " + used); });
        });
    }

    @InGame(ticks = 100)
    public static void everyRecipeLoaded(GameTestHelper h) {
        var m = h.getLevel().getRecipeManager();
        for (String id : new String[]{"water_wheel", "drive_belt", "belt_post", "item_pipe", "hand_crank", "ember_boiler", "brass_heat_pipe"})
            is(m.byKey(new net.minecraft.resources.ResourceLocation("aof_industry", id)).isPresent(), "recipe missing: " + id);
        is(!Block.getDrops(Registry.WATER_WHEEL.get().defaultBlockState(), h.getLevel(), h.absolutePos(PRESS), null).isEmpty(), "the Water Wheel drops nothing");
        h.succeed();
    }
}
