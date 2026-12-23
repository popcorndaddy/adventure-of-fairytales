package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.machine.HearthSmelterBlockEntity;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.resonance.CellBlockEntity;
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

/** Chapter 11: the ritual makes Runesteel from Cells' Resonance; Kindling burns Resonance instead of coal; a tank with a Wisdom Sigil takes a machine's experience;
 *  Reach brings a smelter its ore from a chest; slots and the one-of-each rule hold. */
public final class RuneTests {
    private RuneTests() {}
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }

    @InGame(ticks = 120)
    public static void aRitualMakesRunesteelFromTheCells(GameTestHelper h) {
        BlockPos t = new BlockPos(3, 1, 3), cell = new BlockPos(3, 1, 6);
        h.setBlock(t, Registry.RUNE_TABLE.get()); h.setBlock(cell, Registry.RESONANCE_CELL.get());
        ((CellBlockEntity) h.getBlockEntity(cell)).insert(2500, false);
        for (BlockPos o : RuneTableBlockEntity.PEDESTALS) {
            h.setBlock(t.offset(o), Registry.RUNE_PEDESTAL.get());
            ((RunePedestalBlockEntity) h.getBlockEntity(t.offset(o))).set(new ItemStack(Registry.RESONANCE_SHARD.get()));
        }
        var table = (RuneTableBlockEntity) h.getBlockEntity(t);
        table.putCentre(new ItemStack(Registry.STEEL_INGOT.get()));
        table.redstone(true);
        h.runAfterDelay(2, () -> {
            is(table.busy(), "the ritual began");
            is(((CellBlockEntity) h.getBlockEntity(cell)).stored() == 500, "2,000 Resonance came from the Cell");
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
        h.setBlock(at, Registry.HEARTH_SMELTER.get()); h.setBlock(cell, Registry.RESONANCE_CELL.get());
        var c = (CellBlockEntity) h.getBlockEntity(cell); c.insert(10000, false);
        var m = (HearthSmelterBlockEntity) h.getBlockEntity(at);
        is(m.bindSigil(SigilType.KINDLING, Direction.NORTH) == null, "Kindling binds");
        is(m.bindSigil(SigilType.REACH, Direction.EAST) != null, "a base smelter has room for one sigil");
        is(m.bindSigil(SigilType.KINDLING, Direction.EAST) != null, "only one of each");
        m.unbindSigil(Direction.NORTH);
        is(m.sigils().isEmpty(), "it comes off");
        h.setBlock(at, Registry.HEARTH_SMELTER.get());                                      // a fresh one for the real run
        var s = (HearthSmelterBlockEntity) h.getBlockEntity(at);
        s.setItem(HearthSmelterBlockEntity.IN, new ItemStack(Items.RAW_IRON, 2));
        h.runAfterDelay(1, () -> is(s.bindSigil(SigilType.KINDLING, Direction.NORTH) == null, "Kindling binds on the fresh smelter"));
        h.runAfterDelay(300, () -> {
            is(s.getItem(HearthSmelterBlockEntity.OUT).is(Items.IRON_INGOT), "it smelted with no fuel in it: " + s.getItem(HearthSmelterBlockEntity.OUT));
            is(c.stored() < 10000, "the Cell paid for the fire: " + c.stored());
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

    @InGame(ticks = 200)
    public static void reachBringsTheSmelterItsOreAndFuel(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 1, 1), chest = new BlockPos(5, 1, 1);
        h.setBlock(at, Registry.HEARTH_SMELTER.get()); h.setBlock(chest, Blocks.CHEST);
        var box = (ChestBlockEntity) h.getBlockEntity(chest);
        box.setItem(0, new ItemStack(Items.DIRT, 10)); box.setItem(1, new ItemStack(Items.RAW_GOLD, 20)); box.setItem(2, new ItemStack(Items.COAL, 4));
        var s = (HearthSmelterBlockEntity) h.getBlockEntity(at);
        is(s.bindSigil(SigilType.REACH, Direction.UP) == null, "Reach binds");
        h.runAfterDelay(180, () -> {
            is(box.getItem(0).getCount() == 10, "it leaves the dirt alone (the smelter can't cook it): " + box.getItem(0) + " " + box.getItem(1) + " " + box.getItem(2) + " smelter " + s.getItem(0) + "," + s.getItem(1) + "," + s.getItem(2) + "," + s.getItem(3));
            is(box.getItem(1).getCount() < 20, "it took raw gold: " + box.getItem(1));
            is(box.getItem(2).getCount() < 4 || s.isBurning(), "it took coal for the fire");
            h.succeed();
        });
    }
}
