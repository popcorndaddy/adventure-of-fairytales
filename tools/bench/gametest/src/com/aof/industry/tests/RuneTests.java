package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.machine.HearthSmelterBlockEntity;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.rune.RunePedestalBlockEntity;
import com.aof.industry.rune.RuneRules;
import com.aof.industry.rune.RuneTableBlockEntity;
import com.aof.industry.rune.SigilType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

/** Chapter 11: the ritual makes Runesteel from Resonance in a tank; Kindling burns Resonance instead of coal; a tank with a Wisdom Sigil takes a machine's experience;
 *  Gathering, Plenty and Mending (walkthrough, 23 Dec); slots and the one-of-each rule hold. */
public final class RuneTests {
    private RuneTests() {}
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }

    @InGame(ticks = 120)
    public static void aRitualMakesRunesteelFromATank(GameTestHelper h) {
        BlockPos t = new BlockPos(3, 1, 3), cell = new BlockPos(3, 1, 6);
        h.setBlock(t, Registry.RUNE_TABLE.get()); h.setBlock(cell, Registry.COPPER_TANK.get());
        resonance(h, cell, 2500);
        for (BlockPos o : RuneTableBlockEntity.PEDESTALS) {
            h.setBlock(t.offset(o), Registry.RUNE_PEDESTAL.get());
            ((RunePedestalBlockEntity) h.getBlockEntity(t.offset(o))).set(new ItemStack(Registry.RESONANCE_SHARD.get()));
        }
        var table = (RuneTableBlockEntity) h.getBlockEntity(t);
        table.putCentre(new ItemStack(Registry.STEEL_INGOT.get()));
        table.redstone(true);
        h.runAfterDelay(2, () -> {
            is(table.busy(), "the ritual began");
            is(held(h, cell) == 500, "2,000 Resonance came from the tank: " + held(h, cell));
            for (BlockPos o : RuneTableBlockEntity.PEDESTALS) is(((RunePedestalBlockEntity) h.getBlockEntity(t.offset(o))).item().isEmpty(), "the shards were taken");
        });
        h.runAfterDelay(RuneRules.END + 4, () -> {
            is(!table.busy() && table.result().is(Registry.RUNESTEEL_INGOT.get()), "a Runesteel Ingot waits on the table: " + table.result());
            table.redstone(false); table.redstone(true);
            is(!table.busy(), "nothing more to make, and not enough Resonance left");
            h.succeed();
        });
    }

    @InGame(ticks = 320)
    public static void kindlingSmeltsOnResonance(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 1, 1), cell = new BlockPos(4, 1, 1);
        h.setBlock(at, Registry.HEARTH_SMELTER.get()); h.setBlock(cell, Registry.COPPER_TANK.get());
        resonance(h, cell, 10000);
        var m = (HearthSmelterBlockEntity) h.getBlockEntity(at);
        is(m.bindSigil(SigilType.KINDLING, Direction.NORTH) == null, "Kindling binds");
        is(m.bindSigil(SigilType.PLENTY, Direction.EAST) != null, "Plenty doesn't go on a smelter");
        is(m.bindSigil(SigilType.KINDLING, Direction.EAST) != null, "only one of each");
        m.unbindSigil(Direction.NORTH);
        is(m.sigils().isEmpty(), "it comes off");
        h.setBlock(at, Registry.HEARTH_SMELTER.get());                                      // a fresh one for the real run
        var s = (HearthSmelterBlockEntity) h.getBlockEntity(at);
        s.setItem(HearthSmelterBlockEntity.IN, new ItemStack(Items.RAW_IRON, 2));
        h.runAfterDelay(1, () -> is(s.bindSigil(SigilType.KINDLING, Direction.NORTH) == null, "Kindling binds on the fresh smelter"));
        h.runAfterDelay(300, () -> {
            is(s.getItem(HearthSmelterBlockEntity.OUT).is(Items.IRON_INGOT), "it smelted with no fuel in it: " + s.getItem(HearthSmelterBlockEntity.OUT));
            is(held(h, cell) < 10000, "the tank paid for the fire: " + held(h, cell));
            h.succeed();
        });
    }

    @InGame(ticks = 40)
    public static void wisdomTankTakesTheMachinesExperience(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 1, 1), tankAt = new BlockPos(4, 1, 1);
        h.setBlock(at, Registry.MECHANICAL_PRESS.get()); h.setBlock(tankAt, Registry.COPPER_TANK.get());
        var m = (MachineBlockEntity) h.getBlockEntity(at);
        is(m.bindSigil(SigilType.WISDOM, Direction.NORTH) != null, "the Wisdom Sigil won't bind on a machine");
        var t = (com.aof.industry.tank.TankBlockEntity) h.getBlockEntity(tankAt);
        for (int i = 0; i < 100; i++) m.madeItems(1);
        is(t.experience() == 0, "with no sigil the tank takes nothing");
        t.setWisdom(true);
        for (int i = 0; i < 200; i++) m.madeItems(1);
        is(t.experience() == 20, "200 plates send 20 points: " + t.experience());
        is(t.tank().getFluidAmount() == 400, "as 400 mB of liquid experience: " + t.tank().getFluidAmount());
        is(t.takeExperience(8) == 8 && t.experience() == 12, "a bottle's worth comes out");
        h.succeed();
    }

    /** Walkthrough, 23 Dec: a Gathering Sigil on a chest pulls loose items nearby into it. */
    @InGame(ticks = 60)
    public static void gatheringPullsLooseItemsIntoAChest(GameTestHelper h) {
        BlockPos chest = new BlockPos(1, 1, 1); h.setBlock(chest, Blocks.CHEST);
        is(com.aof.industry.rune.SigilMark.bind(SigilType.GATHERING, h.getLevel(), h.absolutePos(chest), Direction.NORTH) == null, "Gathering binds on a chest");
        is(com.aof.industry.rune.SigilMark.bind(SigilType.GATHERING, h.getLevel(), h.absolutePos(chest), Direction.EAST) != null, "only one");
        var e = h.spawnItem(Items.APPLE, 5.5f, 2f, 4.5f); e.setNoPickUpDelay();
        h.runAfterDelay(40, () -> { is(((ChestBlockEntity) h.getBlockEntity(chest)).countItem(Items.APPLE) == 1, "the apple should be pulled in"); h.succeed(); });
    }

    /** Walkthrough, 23 Dec: a Plenty Sigil on a Crusher gives one more now and then, paid in Resonance (here every time). */
    @InGame(ticks = 200)
    public static void plentyGivesOneMore(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 1, 1), cell = new BlockPos(4, 1, 1);
        h.setBlock(at, Registry.CRUSHER.get()); h.setBlock(cell, Registry.COPPER_TANK.get()); OreTests.generator(h, at.south());
        resonance(h, cell, 10000);
        var m = (MachineBlockEntity) h.getBlockEntity(at); m.setItem(0, new ItemStack(Items.BONE, 2));
        is(m.bindSigil(SigilType.PLENTY, Direction.NORTH) == null, "Plenty binds on a Crusher");
        double was = com.aof.industry.ServerConfig.PLENTY_CHANCE.get(); com.aof.industry.ServerConfig.PLENTY_CHANCE.set(1.0);
        h.runAfterDelay(180, () -> {
            com.aof.industry.ServerConfig.PLENTY_CHANCE.set(was);
            int meal = 0; for (var e : h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(h.absolutePos(at)).inflate(3))) if (e.getItem().is(Items.BONE_MEAL)) meal += e.getItem().getCount();
            meal += m.countItem(Items.BONE_MEAL);
            is(meal == 12, "2 bones make 10 bone meal, and 1 more each with Plenty: " + meal);
            is(held(h, cell) < 10000, "the tank paid: " + held(h, cell));
            h.succeed();
        });
    }

    /** Walkthrough, 23 Dec: with a Mending Sigil on the Reclaimer, worn gear comes apart as if new. */
    @InGame(ticks = 20)
    public static void mendingTreatsWornGearAsNew(GameTestHelper h) {
        ItemStack sword = new ItemStack(Items.IRON_SWORD); sword.setDamageValue(sword.getMaxDamage() - 5);
        var rm = h.getLevel().getRecipeManager(); var ra = h.getLevel().registryAccess();
        int worn = 0, mended = 0;
        for (int i = 0; i < 40; i++) {
            for (var s : com.aof.industry.reclaim.Reclaiming.reclaim(sword, rm, ra, h.getLevel().random, false).items()) if (s.is(Items.IRON_INGOT) || s.is(Items.IRON_NUGGET)) worn += s.getCount();
            for (var s : com.aof.industry.reclaim.Reclaiming.reclaim(sword, rm, ra, h.getLevel().random, true).items()) if (s.is(Items.IRON_INGOT) || s.is(Items.IRON_NUGGET)) mended += s.getCount();
        }
        is(mended > worn, "mended gives back more: " + mended + " against " + worn);
        h.succeed();
    }

    /** Fills the tank at {@code at} with that much Resonance (25 to the mB). */
    static void resonance(GameTestHelper h, BlockPos at, long amount) {
        ((com.aof.industry.tank.TankBlockEntity) h.getBlockEntity(at)).tank().fill(new net.minecraftforge.fluids.FluidStack(
                com.aof.industry.resonance.ResonanceFluid.STILL_FLUID.get(), (int) (amount / 25)), net.minecraftforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
    }
    /** The Resonance a tank holds. */
    static long held(GameTestHelper h, BlockPos at) { return 25L * ((com.aof.industry.tank.TankBlockEntity) h.getBlockEntity(at)).tank().getFluidAmount(); }
}
