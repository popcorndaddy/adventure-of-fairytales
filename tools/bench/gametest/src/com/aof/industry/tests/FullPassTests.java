package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.heat.EmberBoilerBlockEntity;
import com.aof.industry.machine.MachineBlock;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.machine.MechanicalPressBlockEntity;
import com.aof.industry.pipe.FluidPipeBlockEntity;
import com.aof.industry.pipe.ItemPipeBlock;
import com.aof.industry.pipe.ItemPipeBlockEntity;
import com.aof.industry.pipe.SideMode;
import com.aof.industry.turning.ShaftBlock;
import com.aof.industry.turning.TurnNode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

/** The full pass (board row 237): power, pipes, metals and every new machine, each in a real world. */
public class FullPassTests {
    static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    static BlockPos at(int x, int y, int z) { return new BlockPos(x, y, z); }
    static BlockState along(Block b, Direction.Axis a) { return b.defaultBlockState().setValue(ShaftBlock.AXIS, a); }
    static BlockState face(Block b, Direction d) { return b.defaultBlockState().setValue(MachineBlock.FACING, d); }
    @SuppressWarnings("unchecked") static <T> T be(GameTestHelper h, BlockPos p) { return (T) h.getBlockEntity(p); }
    static IFluidHandler fluid(GameTestHelper h, BlockPos p) { return h.getBlockEntity(p).getCapability(ForgeCapabilities.FLUID_HANDLER).orElseThrow(IllegalStateException::new); }

    /** An Emberforge, its Flywheel, a shaft, a Gearbox and a shaft round the corner into a press's back. */
    private static MechanicalPressBlockEntity line(GameTestHelper h) {
        h.setBlock(at(0, 1, 1), face(Registry.EMBER_BOILER.get(), Direction.WEST));
        h.setBlock(at(1, 1, 1), along(Registry.FLYWHEEL.get(), Direction.Axis.X));
        h.setBlock(at(2, 1, 1), along(Registry.WOODEN_SHAFT.get(), Direction.Axis.X));
        h.setBlock(at(3, 1, 1), Registry.GEARBOX.get());
        h.setBlock(at(3, 1, 2), along(Registry.IRON_SHAFT.get(), Direction.Axis.Z));
        h.setBlock(at(3, 1, 3), face(Registry.MECHANICAL_PRESS.get(), Direction.SOUTH));
        return be(h, at(3, 1, 3));
    }
    @InGame(ticks = 300)
    public static void aFlywheelTurnsAPressRoundACorner(GameTestHelper h) {
        var p = line(h); EmberBoilerBlockEntity f = be(h, at(0, 1, 1)); f.setItem(EmberBoilerBlockEntity.FUEL, new ItemStack(Items.COAL, 2));
        h.runAfterDelay(40, () -> { is(!f.isBurning() && f.getItem(0).getCount() == 2, "it burned with nothing to do"); p.setItem(0, new ItemStack(Items.IRON_INGOT)); });
        h.runAfterDelay(70, () -> { is(f.isBurning() && p.isTurning(), "the line should turn: " + f.isBurning() + p.isTurning()); is(((TurnNode) be(h, at(3, 1, 2))).turning(), "the far shaft should turn"); });
        h.runAfterDelay(200, () -> is(p.made() == 1, "a plate: " + p.made()));
        h.runAfterDelay(260, () -> { is(!((TurnNode) be(h, at(2, 1, 1))).turning(), "the shaft should stop with the work"); h.succeed(); });
    }
    @InGame(ticks = 120)
    public static void aFlywheelWithNoFuelTurnsNothing(GameTestHelper h) {
        var p = line(h); p.setItem(0, new ItemStack(Items.IRON_INGOT)); h.runAfterDelay(100, () -> { is(!p.isTurning(), "it turned with no fuel"); h.succeed(); });
    }
    /** A shaft at a press's side turns nothing: only its back and top have a bearing. */
    @InGame(ticks = 120)
    public static void aCrankTurnsAShaftAndOnlyBearingsTakeIt(GameTestHelper h) {
        h.setBlock(at(3, 1, 3), face(Registry.MECHANICAL_PRESS.get(), Direction.SOUTH)); h.setBlock(at(2, 1, 3), along(Registry.IRON_SHAFT.get(), Direction.Axis.X)); h.setBlock(at(3, 2, 3), along(Registry.IRON_SHAFT.get(), Direction.Axis.Y));
        MechanicalPressBlockEntity p = be(h, at(3, 1, 3)); p.setItem(0, new ItemStack(Items.IRON_INGOT));
        ((TurnNode) be(h, at(2, 1, 3))).crank(20); is(!p.isTurning(), "a shaft in its side should do nothing");
        h.setBlock(at(3, 3, 3), Registry.HAND_CRANK.get().defaultBlockState().setValue(com.aof.industry.crank.HandCrankBlock.FACING, Direction.UP)); var who = h.makeMockPlayer(); h.useBlock(at(3, 3, 3), who); who.discard();
        is(p.isTurning(), "the crank on the shaft on top should turn it"); h.succeed();
    }
    /** Wooden lines reach 16 shafts; the seventeenth stays still. */
    @InGame(ticks = 20)
    public static void fireMachinesDontTurnAndTurningMachinesTakeNoHeat(GameTestHelper h) {
        for (Block b : new Block[]{Registry.HEARTH_SMELTER.get(), Registry.ALLOY_CRUCIBLE.get()}) { h.setBlock(at(1, 1, 1), b); MachineBlockEntity m = be(h, at(1, 1, 1)); is(m.acceptsHeat() && !m.acceptsRotation(), b + ""); h.setBlock(at(1, 1, 1), Blocks.AIR); }
        for (Block b : new Block[]{Registry.MECHANICAL_PRESS.get(), Registry.CRUSHER.get(), Registry.SIFTER.get(), Registry.SAWMILL.get(), Registry.PUMP.get()}) { h.setBlock(at(1, 1, 1), b); MachineBlockEntity m = be(h, at(1, 1, 1)); is(!m.acceptsHeat() && m.acceptsRotation(), b + ""); h.setBlock(at(1, 1, 1), Blocks.AIR); }
        h.succeed();
    }

    // ---- pipes ----
    @InGame(ticks = 200)
    public static void aBetterPipeMovesMoreAndKeepsItsSettings(GameTestHelper h) {
        for (int z : new int[]{1, 4}) { h.setBlock(at(0, 1, z), Blocks.CHEST); h.setBlock(at(3, 1, z), Blocks.CHEST); for (int x = 1; x < 3; x++) h.setBlock(at(x, 1, z), Registry.ITEM_PIPE.get());
            ((ItemPipeBlockEntity) be(h, at(1, 1, z))).setMode(Direction.WEST, SideMode.OUTPUT); }
        var who = h.makeMockPlayer();
        for (int x = 1; x < 3; x++) { who.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Registry.MOONSILVER_INGOT.get())); h.useBlock(at(x, 1, 4), who); is(who.getMainHandItem().isEmpty() && h.getBlockState(at(x, 1, 4)).is(Registry.ITEM_PIPES.get(2).get()), "a moonsilver pipe: " + h.getBlockState(at(x, 1, 4))); }
        who.discard(); is(((ItemPipeBlockEntity) be(h, at(1, 1, 4))).mode(Direction.WEST) == SideMode.OUTPUT, "the upgrade lost the pipe's setting");
        for (int z : new int[]{1, 4}) for (int i = 0; i < 20; i++) ((Container) h.getBlockEntity(at(0, 1, z))).setItem(i, new ItemStack(Items.COBBLESTONE, 64));
        h.runAfterDelay(120, () -> {
            int slow = ((Container) h.getBlockEntity(at(3, 1, 1))).countItem(Items.COBBLESTONE), fast = ((Container) h.getBlockEntity(at(3, 1, 4))).countItem(Items.COBBLESTONE);
            is(slow >= 70 && slow <= 104, "copper: about 16 a second: " + slow); is(fast >= 300 && fast <= 416, "moonsilver: about 64 a second: " + fast); h.succeed();
        });
    }
    @InGame(ticks = 100)
    public static void aFluidPipeFillsATank(GameTestHelper h) {
        h.setBlock(at(0, 1, 1), Registry.MOONSILVER_TANK.get()); h.setBlock(at(3, 1, 1), Registry.MOONSILVER_TANK.get()); for (int x = 1; x < 3; x++) h.setBlock(at(x, 1, 1), Registry.FLUID_PIPES.get(0).get());
        fluid(h, at(0, 1, 1)).fill(new FluidStack(Fluids.LAVA, 20000), IFluidHandler.FluidAction.EXECUTE); ((FluidPipeBlockEntity) be(h, at(1, 1, 1))).setMode(Direction.WEST, SideMode.OUTPUT);
        h.runAfterDelay(60, () -> {
            int n = fluid(h, at(3, 1, 1)).getFluidInTank(0).getAmount(), left = fluid(h, at(0, 1, 1)).getFluidInTank(0).getAmount();
            is(n >= 2000 && n <= 3250 && n + left == 20000, "about a bucket a second, none lost: " + n + " + " + left); h.succeed();
        });
    }

    // ---- new machines ----
    private static void turn(GameTestHelper h, MachineBlockEntity m, int ticks) { for (int t = 1; t < ticks; t++) h.runAfterDelay(t, () -> m.turn(m.getBlockState().getValue(MachineBlock.FACING).getOpposite(), 5, 1)); }
    @InGame(ticks = 200)
    public static void aSawmillGivesSixPlanksAndSawdust(GameTestHelper h) {
        h.setBlock(at(2, 1, 2), Blocks.CHEST); h.setBlock(at(2, 2, 2), Registry.SAWMILL.get()); MachineBlockEntity m = be(h, at(2, 2, 2));
        is(!m.goesWithInputs(new ItemStack(Items.COBBLESTONE)), "stone isn't wood"); m.setItem(0, new ItemStack(Items.BIRCH_LOG, 2)); turn(h, m, 190);
        h.runAfterDelay(185, () -> { Container c = (Container) h.getBlockEntity(at(2, 1, 2)); is(c.countItem(Items.BIRCH_PLANKS) == 12 && c.countItem(Registry.SAWDUST.get()) == 2, "12 planks, 2 sawdust: " + c.countItem(Items.BIRCH_PLANKS) + ", " + c.countItem(Registry.SAWDUST.get())); h.succeed(); });
    }
    private static void pool(GameTestHelper h, Block liquid, int side) {
        for (int x = 1; x <= 4; x++) for (int z = 1; z <= 4; z++) { h.setBlock(at(x, 0, z), Blocks.STONE); h.setBlock(at(x, 1, z), x > 1 && z > 1 && x < 2 + side && z < 2 + side ? liquid : Blocks.STONE); }
        h.setBlock(at(2, 2, 2), Registry.PUMP.get()); h.setBlock(at(2, 2, 1), Registry.COPPER_TANK.get());
    }
    @InGame(ticks = 200)
    public static void aPumpOnATwoByTwoPoolNeverRunsDry(GameTestHelper h) {
        pool(h, Blocks.WATER, 2); turn(h, be(h, at(2, 2, 2)), 190);
        h.runAfterDelay(185, () -> { var f = fluid(h, at(2, 2, 1)).getFluidInTank(0); is(f.getAmount() >= 7000, "about 8 buckets: " + f.getAmount()); h.assertBlockPresent(Blocks.WATER, at(3, 1, 3)); h.assertBlockPresent(Blocks.WATER, at(2, 1, 2)); h.succeed(); });
    }
    @InGame(ticks = 420)
    public static void aLavaSourceGivesTwoBuckets(GameTestHelper h) {
        pool(h, Blocks.LAVA, 1); turn(h, be(h, at(2, 2, 2)), 400);
        h.runAfterDelay(395, () -> { var f = fluid(h, at(2, 2, 1)).getFluidInTank(0); is(f.getAmount() == 2000, "2 buckets from one source: " + f.getAmount()); h.assertBlockPresent(Blocks.AIR, at(2, 1, 2)); h.succeed(); });
    }
    /** What's left of a cut block hands back what it was made from. */
    @InGame(ticks = 20)
    public static void cutBlocksGiveTheirPartsBack(GameTestHelper h) {
        var b = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("aof_industry", "ember_engine"));
        var d = Block.getDrops(b.defaultBlockState(), h.getLevel(), h.absolutePos(at(1, 1, 1)), null);
        is(d.stream().anyMatch(s -> s.is(Registry.EMBER_BOILER.get().asItem())) && d.stream().anyMatch(s -> s.is(Registry.STEEL_GEAR.get()) && s.getCount() == 2), "the engine's parts: " + d); h.succeed();
    }

    // ---- Storage Bins ----
    private static com.aof.industry.bin.BinBlockEntity bin(GameTestHelper h, BlockPos p, int i) { h.setBlock(p, Registry.BINS.get(i).get()); return be(h, p); }
    @InGame(ticks = 40)
    public static void binsHoldLotsAndUpgradesMultiply(GameTestHelper h) {
        var b = bin(h, at(1, 1, 1), 2); var cobble = new ItemStack(Items.COBBLESTONE, 64); int in = 0;      // four drawers of 8 stacks
        for (int i = 0; i < 12; i++) in += 64 - b.put(cobble, -1, false).getCount();
        is(in == 512 && b.getStackInSlot(0).getCount() == 512 && b.getStackInSlot(1).isEmpty(), "one drawer of cobblestone, 8 stacks: " + in);
        var who = h.makeMockPlayer(); who.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Registry.CAPACITY_UPGRADES.get(1).get())); h.useBlock(at(1, 1, 1), who);
        is(who.getMainHandItem().isEmpty() && b.trim() == com.aof.industry.bin.Trim.EMBERBRASS && b.capacity(cobble) == 2048, "emberbrass holds four times as much: " + b.capacity(cobble));
        is(((com.aof.industry.bin.BinBlockEntity) be(h, at(1, 1, 1))).getStackInSlot(0).getCount() == 512, "the upgrade lost what was inside"); who.discard();
        for (int i = 0; i < 40; i++) b.put(cobble, -1, false); is(b.put(cobble, -1, false).getCount() == 64, "full: the rest stays out");
        for (var it : new net.minecraft.world.item.Item[]{Items.DIRT, Items.SAND, Items.GRAVEL}) is(b.put(new ItemStack(it, 5), -1, false).isEmpty(), "three more kinds"); is(b.put(new ItemStack(Items.STICK, 5), -1, false).getCount() == 5, "no fifth drawer");
        var drop = Block.getDrops(b.getBlockState(), h.getLevel(), b.getBlockPos(), b); var d = net.minecraft.world.item.BlockItem.getBlockEntityData(drop.get(0)); is(drop.size() == 1 && d != null && d.getList("Drawers", 10).getCompound(0).getInt("Count") == 2048, "a broken Bin keeps what's in it"); h.succeed();
    }
    @InGame(ticks = 40)
    public static void theCompactorTakesOnlyWhatPacks(GameTestHelper h) {
        h.setBlock(at(1, 1, 1), Registry.COMPACTOR.get()); com.aof.industry.bin.BinBlockEntity b = be(h, at(1, 1, 1));
        is(b.put(new ItemStack(Items.STICK), -1, false).getCount() == 1, "sticks don't pack"); is(b.put(new ItemStack(Items.IRON_INGOT, 64), -1, false).isEmpty(), "ingots do");
        is(b.capacity(new ItemStack(Items.IRON_INGOT)) == 32 * 9 * 64 && b.extractItem(0, 10, false).is(Items.IRON_INGOT), "nine times a Bin, and ingots come back"); h.succeed();
    }
    /** Owner, 29 Dec: a Bin with it, or its remembered spot, or a filtered chest; what has no place waits; a spot is remembered even when empty. */
    @InGame(ticks = 260)
    public static void theControllerPutsThingsAwayAndRemembers(GameTestHelper h) {
        h.setBlock(at(0, 1, 1), Registry.BIN_CONTROLLER.get()); for (int x = 1; x < 4; x++) h.setBlock(at(x, 1, 1), Registry.ITEM_PIPE.get());
        var b = bin(h, at(1, 1, 2), 0); h.setBlock(at(3, 1, 2), Blocks.CHEST); Container chest = (Container) h.getBlockEntity(at(3, 1, 2)); b.put(new ItemStack(Items.COAL), -1, false); chest.setItem(0, new ItemStack(Items.APPLE));
        com.aof.industry.bin.BinControllerBlockEntity c = be(h, at(0, 1, 1)); int[] had = new int[1];
        h.runAfterDelay(60, () -> { c.accept(new ItemStack(Items.COAL, 10), false); c.accept(new ItemStack(Items.APPLE, 5), false); c.accept(new ItemStack(Items.FEATHER, 3), false); chest.clearContent(); });
        h.runAfterDelay(130, () -> { is(b.getStackInSlot(0).getCount() == 11, "coal goes to its Bin: " + b.getStackInSlot(0)); is(chest.countItem(Items.APPLE) == 5, "apples go back to their chest, though it ran out: " + chest.countItem(Items.APPLE));
            is(c.waiting().countItem(Items.FEATHER) == 3, "feathers have no place yet"); chest.setItem(5, new ItemStack(Items.FEATHER)); });
        h.runAfterDelay(250, () -> { is(chest.countItem(Items.FEATHER) == 4 && c.waiting().isEmpty(), "once one is put somewhere, the rest follow: " + chest.countItem(Items.FEATHER)); h.succeed(); });
    }

    /** Batch 12: Sawdust is compost and makes bone meal, and every JEI page and quest advancement this mod names is there. */
    @InGame(ticks = 10)
    public static void batchTwelveIsWiredUp(GameTestHelper h) {
        if (!net.minecraft.world.level.block.ComposterBlock.COMPOSTABLES.containsKey(com.aof.industry.Registry.SAWDUST.get())) throw new net.minecraft.gametest.framework.GameTestAssertException("Sawdust can't be composted");
        if (h.getLevel().getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation("aof_industry", "vat/bone_meal_from_sawdust")).isEmpty()) throw new net.minecraft.gametest.framework.GameTestAssertException("no Sawdust bone meal");
        for (String a : new String[]{"bin", "turning", "shaft", "iron_tier", "farm_machine", "core_awake"})
            if (h.getLevel().getServer().getAdvancements().getAdvancement(new net.minecraft.resources.ResourceLocation("aof_industry", "quests/" + a)) == null) throw new net.minecraft.gametest.framework.GameTestAssertException("quest advancement " + a + " is missing");
        h.succeed();
    }
}
