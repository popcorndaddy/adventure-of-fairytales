package com.aof.industry.tests;

import static com.aof.industry.conveyor.BeltPath.*;

import com.aof.industry.Registry;
import com.aof.industry.conveyor.BeltPath;
import com.aof.industry.conveyor.ConveyorBlock;
import com.aof.industry.conveyor.ConveyorBlockEntity;
import com.aof.industry.machine.MechanicalPressBlockEntity;
import com.aof.industry.pipe.ItemPipeBlockEntity;
import com.aof.industry.pipe.SideMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The Conveyor Belt in a real world (Ch 7). A level piece takes 16 ticks. */
public class ConveyorTests {
    private static final Direction S = Direction.SOUTH, N = Direction.NORTH, E = Direction.EAST, W = Direction.WEST;
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    private static BlockState state(Direction f, int shape) { return Registry.CONVEYOR.get().defaultBlockState().setValue(ConveyorBlock.FACING, f).setValue(ConveyorBlock.SHAPE, shape); }
    private static BlockPos at(int x, int y, int z) { return new BlockPos(x, y, z); }
    private static void belt(GameTestHelper h, Direction f, BlockPos... ps) { for (BlockPos p : ps) h.setBlock(p, state(f, 0)); }
    private static void up(GameTestHelper h, Direction f, BlockPos... ps) { for (BlockPos p : ps) h.setBlock(p, state(f, HEAD)); }
    private static ConveyorBlockEntity be(GameTestHelper h, BlockPos p) { return (ConveyorBlockEntity) h.getBlockEntity(p); }
    private static int shape(GameTestHelper h, BlockPos p) { return h.getBlockState(p).getValue(ConveyorBlock.SHAPE); }
    private static void shape(GameTestHelper h, BlockPos p, int want) { is(shape(h, p) == want, "shape at " + p.toShortString() + " should be " + want + ", is " + shape(h, p)); }
    private static void chest(GameTestHelper h, BlockPos p) { h.setBlock(p, Blocks.CHEST); }
    private static int in(GameTestHelper h, BlockPos p, net.minecraft.world.item.Item i) { return ((Container) h.getBlockEntity(p)).countItem(i); }
    private static void put(GameTestHelper h, BlockPos p, net.minecraft.world.item.Item i) { is(be(h, p).put(new ItemStack(i), false), "no room at " + p.toShortString()); }
    private static int riding(GameTestHelper h) { return riding(h, null); }
    private static int riding(GameTestHelper h, net.minecraft.world.item.Item i) { int n = 0; for (BlockPos p : BlockPos.betweenClosed(at(0, 0, 0), at(6, 6, 6))) if (h.getLevel().getBlockEntity(h.absolutePos(p)) instanceof ConveyorBlockEntity b) for (var r : b.rides()) if (i == null || r.stack.is(i)) n += r.stack.getCount(); return n; }

    /** Along, round a corner each way, and into a chest. */
    @InGame(ticks = 200)
    public static void itemsRideRoundCornersIntoAChest(GameTestHelper h) {
        belt(h, S, at(1, 1, 0), at(1, 1, 1)); belt(h, E, at(1, 1, 2), at(2, 1, 2)); belt(h, S, at(3, 1, 2), at(3, 1, 3)); chest(h, at(3, 1, 4));
        shape(h, at(1, 1, 0), flatShape(0, 1)); shape(h, at(1, 1, 1), flatShape(1, 1)); shape(h, at(1, 1, 2), flatShape(2, 1)); shape(h, at(3, 1, 2), flatShape(4, 1)); shape(h, at(3, 1, 3), flatShape(1, 0));
        put(h, at(1, 1, 0), Items.APPLE);
        h.runAfterDelay(80, () -> is(in(h, at(3, 1, 4), Items.APPLE) == 0 && riding(h) == 1, "too early"));
        h.runAfterDelay(105, () -> { is(in(h, at(3, 1, 4), Items.APPLE) == 1 && riding(h) == 0, "the apple should be in the chest, riding: " + riding(h)); h.succeed(); });
    }

    /** Up two slopes, along, and down two on the other side. */
    @InGame(ticks = 300)
    public static void slopesUpAndDown(GameTestHelper h) {
        belt(h, S, at(2, 1, 0), at(2, 2, 1), at(2, 3, 2), at(2, 3, 3), at(2, 2, 4), at(2, 1, 5)); chest(h, at(2, 1, 6));
        shape(h, at(2, 1, 0), SLOPE_UP + 1); shape(h, at(2, 2, 1), SLOPE_UP + 2); shape(h, at(2, 3, 2), flatShape(1, 1)); shape(h, at(2, 3, 3), flatShape(1, 1)); shape(h, at(2, 2, 4), SLOPE_DOWN + 1); shape(h, at(2, 1, 5), SLOPE_DOWN + 2);
        put(h, at(2, 1, 0), Items.APPLE);
        h.runAfterDelay(160, () -> { is(in(h, at(2, 1, 6), Items.APPLE) == 1, "lost on the hill, riding: " + riding(h)); h.setBlock(at(2, 3, 1), Blocks.STONE); });
        h.runAfterDelay(170, () -> { is(BeltPath.flat(shape(h, at(2, 2, 1))), "with stone on top there's no room to slope: " + shape(h, at(2, 2, 1))); h.succeed(); });
    }

    /** Straight up and over; then the wrench turns the whole line round and it comes back down. */
    @InGame(ticks = 400)
    public static void straightUpAndStraightDown(GameTestHelper h) {
        belt(h, S, at(2, 1, 1), at(2, 1, 2)); up(h, S, at(2, 2, 2), at(2, 3, 2)); belt(h, S, at(2, 3, 3)); chest(h, at(2, 3, 4));
        shape(h, at(2, 1, 2), FOOT); shape(h, at(2, 2, 2), RISE); shape(h, at(2, 3, 2), HEAD); shape(h, at(2, 3, 3), flatShape(1, 0));
        put(h, at(2, 1, 1), Items.APPLE);
        h.runAfterDelay(100, () -> {
            is(in(h, at(2, 3, 4), Items.APPLE) == 1, "it should have climbed, riding: " + riding(h));
            h.setBlock(at(2, 3, 4), Blocks.AIR); chest(h, at(2, 1, 0));
            var p = h.makeMockSurvivalPlayer(); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Registry.ARTIFICERS_WRENCH.get())); RotationTests.click(h, p, at(2, 2, 2), N); p.discard();
            shape(h, at(2, 3, 2), DROP); shape(h, at(2, 2, 2), FALL); shape(h, at(2, 1, 2), LAND); shape(h, at(2, 3, 3), flatShape(0, 1)); shape(h, at(2, 1, 1), flatShape(1, 0));
            is(h.getBlockState(at(2, 3, 3)).getValue(ConveyorBlock.FACING) == N && h.getBlockState(at(2, 1, 1)).getValue(ConveyorBlock.FACING) == N, "the whole line should run north now");
            put(h, at(2, 3, 3), Items.BREAD);
        });
        h.runAfterDelay(200, () -> { is(in(h, at(2, 1, 0), Items.BREAD) == 1, "it should have come down, riding: " + riding(h, Items.BREAD)); h.succeed(); });
    }

    /** Colten, 20 Dec: corners and S bends took trial and error, and depended on which way you faced. Placed one after another, facing
     *  anywhere, belts follow the line: an S bend, and a branch off the side that makes a Y. */
    @InGame(ticks = 400)
    public static void placingFollowsTheLine(GameTestHelper h) {
        for (int x = 0; x < 7; x++) for (int z = 0; z < 7; z++) h.setBlock(at(x, 0, z), Blocks.STONE);
        var p = h.makeMockSurvivalPlayer(); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Registry.CONVEYOR.get(), 32));
        p.setYRot(0); place(h, p, at(1, 0, 1)); p.setYRot(90);                                                // the first one runs the way you face; then it doesn't matter
        for (BlockPos b : new BlockPos[]{at(1, 0, 2), at(2, 0, 2), at(2, 0, 3), at(3, 0, 3)}) place(h, p, b);
        chest(h, at(4, 1, 3));
        for (BlockPos b : new BlockPos[]{at(1, 1, 2), at(2, 1, 2), at(2, 1, 3)}) is(!BeltPath.splits(shape(h, b)) && Integer.bitCount(BeltPath.in(shape(h, b))) == 1, "a plain bend at " + b.toShortString());
        put(h, at(1, 1, 1), Items.APPLE);
        p.setYRot(180); place(h, p, at(1, 0, 4)); place(h, p, at(1, 0, 5));                              // a second line under the S, then a branch off it
        h.runAfterDelay(120, () -> {
            is(in(h, at(4, 1, 3), Items.APPLE) == 1, "round the S into the chest, riding " + riding(h));
            place(h, p, at(0, 0, 4));                                                                    // beside the second line's end: that end turns to it
            int k = shape(h, at(1, 1, 4)); is(h.getBlockState(at(0, 1, 4)).getValue(ConveyorBlock.FACING) == W && !BeltPath.splits(k) && BeltPath.out(k) != 1, "the end should bend west: " + k);
            place(h, p, at(1, 0, 6));                                                                    // behind its start: feeds it
            is(h.getBlockState(at(1, 1, 6)).getValue(ConveyorBlock.FACING) == N, "it should feed the line's start");
            p.discard(); h.succeed();
        });
    }
    /** A branch placed beside the middle of a line makes a Y that shares items out. */
    @InGame(ticks = 400)
    public static void placingABranchMakesAY(GameTestHelper h) {
        for (int x = 0; x < 7; x++) for (int z = 0; z < 7; z++) h.setBlock(at(x, 0, z), Blocks.STONE);
        var p = h.makeMockSurvivalPlayer(); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Registry.CONVEYOR.get(), 32)); p.setYRot(0);
        for (BlockPos b : new BlockPos[]{at(1, 0, 0), at(1, 0, 1), at(1, 0, 2)}) place(h, p, b);
        p.setYRot(180); place(h, p, at(2, 0, 1)); place(h, p, at(3, 0, 1)); p.discard();
        chest(h, at(1, 1, 3)); chest(h, at(4, 1, 1));
        is(BeltPath.splits(shape(h, at(1, 1, 1))), "a Y: " + shape(h, at(1, 1, 1))); is(h.getBlockState(at(2, 1, 1)).getValue(ConveyorBlock.FACING) == E, "the branch runs away from the line");
        h.setBlock(at(1, 2, 0), Blocks.HOPPER.defaultBlockState()); ((Container) h.getBlockEntity(at(1, 2, 0))).setItem(0, new ItemStack(Items.APPLE, 6));
        h.runAfterDelay(300, () -> { is(in(h, at(1, 1, 3), Items.APPLE) == 3 && in(h, at(4, 1, 1), Items.APPLE) == 3, "half each: " + in(h, at(1, 1, 3), Items.APPLE) + " " + in(h, at(4, 1, 1), Items.APPLE)); h.succeed(); });
    }

    /** A Y shares out in turn; with one way full, the other takes the rest; nothing is lost. */
    @InGame(ticks = 900)
    public static void aYTakesTurns(GameTestHelper h) {
        belt(h, S, at(3, 1, 0), at(3, 1, 1)); belt(h, W, at(2, 1, 1)); belt(h, E, at(4, 1, 1)); chest(h, at(1, 1, 1)); chest(h, at(5, 1, 1)); shape(h, at(3, 1, 1), flatShape(1, 6)); shape(h, at(2, 1, 1), flatShape(1, 0));
        h.setBlock(at(3, 2, 0), Blocks.HOPPER.defaultBlockState()); ((Container) h.getBlockEntity(at(3, 2, 0))).setItem(0, new ItemStack(Items.APPLE, 10));
        h.runAfterDelay(300, () -> {
            is(in(h, at(1, 1, 1), Items.APPLE) == 5 && in(h, at(5, 1, 1), Items.APPLE) == 5, "half each: " + in(h, at(1, 1, 1), Items.APPLE) + " and " + in(h, at(5, 1, 1), Items.APPLE) + ", riding " + riding(h));
            h.setBlock(at(1, 1, 1), Blocks.STONE); ((Container) h.getBlockEntity(at(3, 2, 0))).setItem(0, new ItemStack(Items.BREAD, 12));
        });
        h.runAfterDelay(800, () -> { int got = in(h, at(5, 1, 1), Items.BREAD), on = riding(h, Items.BREAD); is(got >= 8 && got + on == 12, "the open way should take the rest: " + got + " arrived, " + on + " waiting"); h.succeed(); });
    }

    /** Belts joining from both sides and behind take turns, and nothing overlaps or goes missing. */
    @InGame(ticks = 900)
    public static void beltsJoin(GameTestHelper h) {
        belt(h, E, at(1, 1, 2), at(2, 1, 2)); belt(h, W, at(5, 1, 2), at(4, 1, 2)); belt(h, S, at(3, 1, 0), at(3, 1, 1), at(3, 1, 2), at(3, 1, 3)); chest(h, at(3, 1, 4)); shape(h, at(3, 1, 2), flatShape(7, 1));
        net.minecraft.world.item.Item[] what = {Items.APPLE, Items.BREAD, Items.CARROT}; BlockPos[] from = {at(1, 2, 2), at(5, 2, 2), at(3, 2, 0)};
        for (int i = 0; i < 3; i++) { h.setBlock(from[i], Blocks.HOPPER.defaultBlockState()); ((Container) h.getBlockEntity(from[i])).setItem(0, new ItemStack(what[i], 12)); }
        for (int t = 40; t < 400; t += 7) h.runAfterDelay(t, () -> { for (BlockPos p : new BlockPos[]{at(3, 1, 2), at(3, 1, 3)}) { var r = be(h, p).rides(); for (int i = 1; i < r.size(); i++) is(r.get(i - 1).pos - r.get(i).pos >= ConveyorBlockEntity.GAP - 1, "items overlap at " + p.toShortString()); } });
        h.runAfterDelay(250, () -> { int a = in(h, at(3, 1, 4), what[0]), b = in(h, at(3, 1, 4), what[1]), c = in(h, at(3, 1, 4), what[2]); is(Math.max(a, Math.max(b, c)) - Math.min(a, Math.min(b, c)) <= 2 && a > 3, "they should take turns: " + a + " " + b + " " + c); });
        h.runAfterDelay(800, () -> { for (var i : what) is(in(h, at(3, 1, 4), i) == 12, i + ": " + in(h, at(3, 1, 4), i) + ", riding " + riding(h)); h.succeed(); });
    }

    /** Colten, 20 Dec: "will belts be able to run into pipes easily?" A belt into a pipe, the pipe into another belt, into a chest: no wrench. */
    @InGame(ticks = 500)
    public static void theCrateFeedsABelt(GameTestHelper h) {
        h.setBlock(at(0, 1, 2), Registry.SORTING_CRATE.get()); var crate = (Container) h.getBlockEntity(at(0, 1, 2));
        belt(h, E, at(1, 1, 2), at(2, 1, 2), at(3, 1, 2)); chest(h, at(4, 1, 2));
        crate.setItem(5, new ItemStack(Items.APPLE, 12));
        h.runAfterDelay(380, () -> { is(in(h, at(4, 1, 2), Items.APPLE) == 12 && crate.isEmpty(), "the belt took them all to the chest: " + in(h, at(4, 1, 2), Items.APPLE)); h.succeed(); });
    }

    @InGame(ticks = 400)
    public static void beltToPipeToBelt(GameTestHelper h) {
        belt(h, S, at(2, 1, 0)); h.setBlock(at(2, 1, 1), Registry.ITEM_PIPE.get()); h.setBlock(at(2, 2, 1), Registry.ITEM_PIPE.get()); h.setBlock(at(2, 2, 2), Registry.ITEM_PIPE.get()); h.setBlock(at(2, 1, 2), Blocks.STONE); belt(h, S, at(2, 2, 3), at(2, 2, 4)); chest(h, at(2, 2, 5));
        belt(h, N, at(3, 2, 2));                                                                      // runs past the pipe: left alone
        put(h, at(2, 1, 0), Items.APPLE);
        h.runAfterDelay(30, () -> be(h, at(2, 1, 0)).put(new ItemStack(Items.BREAD, 20), false));
        h.runAfterDelay(300, () -> { is(in(h, at(2, 2, 5), Items.APPLE) == 1 && in(h, at(2, 2, 5), Items.BREAD) == 20, "through the pipe: " + in(h, at(2, 2, 5), Items.APPLE) + " apple, " + in(h, at(2, 2, 5), Items.BREAD) + " bread, riding " + riding(h)); is(be(h, at(3, 2, 2)).rides().isEmpty(), "the pipe shouldn't use a belt running past it"); h.succeed(); });
    }
    /** With the wrench, a pipe can also pull things off a belt running past. */
    @InGame(ticks = 300)
    public static void aPipePullsFromABeltRunningPast(GameTestHelper h) {
        belt(h, S, at(2, 1, 1), at(2, 1, 2), at(2, 1, 3)); h.setBlock(at(3, 1, 2), Registry.ITEM_PIPE.get()); chest(h, at(4, 1, 2)); ((ItemPipeBlockEntity) h.getBlockEntity(at(3, 1, 2))).setMode(W, SideMode.OUTPUT);
        put(h, at(2, 1, 1), Items.APPLE); h.runAfterDelay(200, () -> { is(in(h, at(4, 1, 2), Items.APPLE) + riding(h) == 1, "lost"); is(in(h, at(4, 1, 2), Items.APPLE) == 1, "the pipe should have taken it"); h.succeed(); });
    }

    /** Machines beside the belt take what they can use; what they can't goes by. At the end it drops onto what's below. */
    @InGame(ticks = 300)
    public static void machinesHelpThemselves(GameTestHelper h) {
        belt(h, S, at(2, 2, 0), at(2, 2, 1), at(2, 2, 2)); h.setBlock(at(3, 2, 1), Registry.MECHANICAL_PRESS.get()); chest(h, at(2, 1, 3));
        be(h, at(2, 2, 0)).put(new ItemStack(Items.IRON_INGOT, 3), false); h.runAfterDelay(20, () -> put(h, at(2, 2, 0), Items.APPLE));
        h.runAfterDelay(120, () -> { is(((MechanicalPressBlockEntity) h.getBlockEntity(at(3, 2, 1))).metal().getCount() == 3, "the press should take the iron"); is(in(h, at(2, 1, 3), Items.APPLE) == 1, "the apple should drop into the chest below the end, riding " + riding(h)); h.succeed(); });
    }

    /** Thrown on, picked off by hand, put on by hand, saved and loaded, and dropped when the belt is broken. */
    @InGame(ticks = 200)
    public static void byHand(GameTestHelper h) {
        belt(h, S, at(2, 1, 2), at(2, 1, 3)); var l = h.getLevel(); Vec3 c = Vec3.atBottomCenterOf(h.absolutePos(at(2, 1, 2))).add(0, 0.6, 0);
        var e = new ItemEntity(l, c.x, c.y, c.z, new ItemStack(Items.APPLE, 5), 0, 0, 0); l.addFreshEntity(e);
        h.runAfterDelay(60, () -> {
            is(!e.isAlive() && be(h, at(2, 1, 3)).rides().size() == 1, "a thrown stack should land on the belt and wait at its end"); var r = be(h, at(2, 1, 3)).rides().get(0); is(r.stack.getCount() == 5 && r.pos == 16, "at " + r.pos);
            var tag = be(h, at(2, 1, 3)).saveWithoutMetadata(); be(h, at(2, 1, 3)).load(tag); is(be(h, at(2, 1, 3)).rides().size() == 1 && be(h, at(2, 1, 3)).rides().get(0).pos == 16, "saved and loaded");
            var p = h.makeMockSurvivalPlayer(); BlockPos at = h.absolutePos(at(2, 1, 3)); var hit = new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false);
            l.getBlockState(at).use(l, p, InteractionHand.MAIN_HAND, hit); is(p.getInventory().countItem(Items.APPLE) == 5 && be(h, at(2, 1, 3)).rides().isEmpty(), "an empty hand should take it");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BREAD, 7)); l.getBlockState(at).use(l, p, InteractionHand.MAIN_HAND, hit); is(p.getMainHandItem().isEmpty() && riding(h) == 7, "a full hand should put it on"); p.discard();
            h.setBlock(at(2, 1, 3), Blocks.AIR); h.assertItemEntityCountIs(Items.BREAD, at(2, 1, 3), 2, 7); h.succeed();
        });
    }

    /** Placed the way a player does it: facing decides the way it runs, and a belt on top of a belt stands up unless you sneak. */
    @InGame(ticks = 100)
    public static void placing(GameTestHelper h) {
        var p = h.makeMockSurvivalPlayer(); p.setYRot(0); p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Registry.CONVEYOR.get(), 8));
        h.setBlock(at(2, 0, 2), Blocks.STONE); place(h, p, at(2, 0, 2)); is(h.getBlockState(at(2, 1, 2)).getValue(ConveyorBlock.FACING) == S && h.getBlockState(at(2, 1, 2)).getValue(ConveyorBlock.FEET), "facing south, on feet: " + h.getBlockState(at(2, 1, 2)));
        place(h, p, at(2, 1, 2)); shape(h, at(2, 2, 2), HEAD); shape(h, at(2, 1, 2), FOOT); is(!h.getBlockState(at(2, 2, 2)).getValue(ConveyorBlock.FEET), "no feet up there");
        h.setBlock(at(2, 2, 2), Blocks.AIR); shape(h, at(2, 1, 2), flatShape(0, 0)); p.setShiftKeyDown(true); place(h, p, at(2, 1, 2)); shape(h, at(2, 2, 2), flatShape(0, 0)); shape(h, at(2, 1, 2), flatShape(0, 0)); p.discard(); h.succeed();
    }
    private static void place(GameTestHelper h, net.minecraft.world.entity.player.Player p, BlockPos on) {
        BlockPos at = h.absolutePos(on); p.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at).add(0, 0.5, 0), Direction.UP, at, false)));
    }

    /** A pig rides along and up a slope; nobody rides an upright belt. */
    @InGame(ticks = 400)
    public static void mobsRideButNotStraightUp(GameTestHelper h) {
        for (int z = 0; z < 7; z++) for (int x = 0; x < 7; x++) h.setBlock(at(x, 0, z), Blocks.STONE);
        belt(h, S, at(1, 1, 0), at(1, 1, 1), at(1, 1, 2), at(1, 2, 3), at(1, 2, 4), at(1, 2, 5)); h.setBlock(at(1, 3, 6), Blocks.STONE); h.setBlock(at(1, 2, 6), Blocks.STONE);
        belt(h, S, at(5, 1, 0), at(5, 1, 1), at(5, 1, 2)); up(h, S, at(5, 2, 2), at(5, 3, 2), at(5, 4, 2)); belt(h, S, at(5, 4, 3));
        var a = h.spawnWithNoFreeWill(EntityType.CHICKEN, at(1, 2, 0)); var b = h.spawnWithNoFreeWill(EntityType.CHICKEN, at(5, 2, 0)); BlockPos o = h.absolutePos(BlockPos.ZERO);
        double[] z = new double[1]; h.runAfterDelay(14, () -> z[0] = a.getZ()); h.runAfterDelay(22, () -> is(Math.abs(a.getZ() - z[0] - 0.5) < 0.06, "half a block in 8 ticks, as fast as the items: " + (a.getZ() - z[0])));
        h.runAfterDelay(200, () -> { is(a.getY() - o.getY() > 2.3 && a.getZ() - o.getZ() > 4.5, "up the slope to the end: y " + (a.getY() - o.getY()) + " z " + (a.getZ() - o.getZ())); is(b.getY() - o.getY() < 1.8 && b.getZ() - o.getZ() < 3, "nobody rides straight up: y " + (b.getY() - o.getY()) + " z " + (b.getZ() - o.getZ())); h.succeed(); });
    }
}
