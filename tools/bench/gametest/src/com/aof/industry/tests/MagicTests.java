package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.bin.BinBlockEntity;
import com.aof.industry.machine.MachineBlock;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.quarry.QuarryControllerBlockEntity;
import com.aof.industry.quarry.QuarryPillarBlock;
import com.aof.industry.runecore.CorePylonBlockEntity;
import com.aof.industry.runecore.RuneCoreBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

/** The full pass, batch 4: what the Rune Core and the Quarry's pillars do now. */
public class MagicTests {
    private static void is(boolean ok, String what) { FullPassTests.is(ok, what); }
    private static int count(net.minecraft.world.Container c, net.minecraft.world.item.Item i) { return c.countItem(i); }

    @InGame(ticks = 20)
    public static void theBestGemSetsHowFarTheCoreReaches(GameTestHelper h) {
        var e = CoreTests.build(h, true); e.awaken();
        is(e.reach() == 16, "Rough Gems reach 16: " + e.reach());
        ((CorePylonBlockEntity) h.getBlockEntity(CoreTests.CORE.offset(RuneCoreBlockEntity.PYLONS[2]))).setGem(new ItemStack(Registry.RADIANT_GEM.get()));
        h.runAfterDelay(2, () -> { is(e.reach() == 48, "one Radiant Gem reaches 48: " + e.reach()); h.succeed(); });
    }
    /** A press and a smelter in range, with Resonance by the Core and no fuel or turning anywhere. */
    private static MachineBlockEntity[] inRange(GameTestHelper h) {
        var e = CoreTests.build(h, true); e.awaken();
        BlockPos press = new BlockPos(0, 2, 0), smelter = new BlockPos(6, 2, 0), tank = new BlockPos(0, 2, 6);
        h.setBlock(press, Registry.MECHANICAL_PRESS.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        h.setBlock(smelter, Registry.HEARTH_SMELTER.get().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        h.setBlock(tank, Registry.COPPER_TANK.get());
        return new MachineBlockEntity[]{(MachineBlockEntity) h.getBlockEntity(press), (MachineBlockEntity) h.getBlockEntity(smelter)};
    }
    @InGame(ticks = 420)
    public static void theCoreRunsMachinesInRangeOnResonance(GameTestHelper h) {
        var m = inRange(h); RuneTests.resonance(h, new BlockPos(0, 2, 6), 20000);
        h.runAfterDelay(200, () -> { m[0].setItem(0, new ItemStack(Items.IRON_INGOT)); m[1].setItem(0, new ItemStack(Items.RAW_IRON)); });
        h.runAfterDelay(260, () -> is(m[1].isBurning(), "the smelter should be lit from the Core's Resonance"));
        h.runAfterDelay(410, () -> {
            is(((com.aof.industry.machine.MechanicalPressBlockEntity) m[0]).made() == 1, "the press made a plate");
            is(RuneTests.held(h, new BlockPos(0, 2, 6)) < 20000, "it cost Resonance"); h.succeed();
        });
    }
    @InGame(ticks = 320)
    public static void withNoResonanceTheCoreRunsNothing(GameTestHelper h) {
        var m = inRange(h); h.runAfterDelay(160, () -> { m[0].setItem(0, new ItemStack(Items.IRON_INGOT)); m[1].setItem(0, new ItemStack(Items.RAW_IRON)); });
        h.runAfterDelay(310, () -> { is(!m[1].isBurning() && ((com.aof.industry.machine.MechanicalPressBlockEntity) m[0]).made() == 0, "nothing ran"); h.succeed(); });
    }
    @InGame(ticks = 320)
    public static void theCoreFillsBinsAndNeverEmptiesThem(GameTestHelper h) {
        var e = CoreTests.build(h, true); e.awaken();
        h.setBlock(new BlockPos(0, 2, 0), Registry.BLOCKS.getEntries().stream().filter(b -> b.getId().getPath().equals("oak_bin_1")).findFirst().orElseThrow().get());
        BinBlockEntity b = (BinBlockEntity) h.getBlockEntity(new BlockPos(0, 2, 0));
        b.put(new ItemStack(Items.COBBLESTONE, 10), -1, false);
        e.store().insert(new ItemStack(Items.COBBLESTONE, 20), false); e.store().insert(new ItemStack(Items.DIAMOND, 3), false);
        h.runAfterDelay(300, () -> {
            is(b.drawers[0].count == 30, "the Core's cobblestone went home to the Bin: " + b.drawers[0].count);
            is(e.ledger().count(new ItemStack(Items.DIAMOND)) == 3, "what has no Bin stays in the Core"); h.succeed();
        });
    }

    private static void pillars(GameTestHelper h, net.minecraft.world.level.block.Block last) {
        for (int i = 0; i < 4; i++) h.setBlock(QuarryTests.PILLARS[i], (i == 3 ? last : Registry.VOIDSTONE_QUARRY_PILLAR.get()).defaultBlockState().setValue(QuarryPillarBlock.FACING, Direction.UP));
    }
    @InGame(ticks = 20)
    public static void theWeakestPillarSetsTheTier(GameTestHelper h) {
        var q = QuarryTests.build(h, 0);
        pillars(h, Registry.VOIDSTONE_QUARRY_PILLAR.get()); is(q.tier() == 3 && q.pickaxes() == 12, "four Voidstone: " + q.tier());
        pillars(h, Registry.MOONSILVER_QUARRY_PILLAR.get()); is(q.tier() == 1 && q.pickaxes() == 6, "one Moonsilver brings it down: " + q.tier());
        pillars(h, Registry.QUARRY_PILLAR.get()); is(q.tier() == 0 && q.pickaxes() == 3, "one Steel: " + q.tier());
        h.succeed();
    }
    @InGame(ticks = 400)
    public static void theQuarrySealsLiquids(GameTestHelper h) {
        for (int x = 2; x <= 5; x++) for (int z = 1; z <= 4; z++) h.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
        for (int z = 2; z <= 3; z++) h.setBlock(new BlockPos(5, 1, z), Blocks.LAVA);                       // against the wall, outside the area
        h.setBlock(new BlockPos(3, 1, 2), Blocks.WATER); h.setBlock(new BlockPos(4, 1, 3), Blocks.LAVA);   // inside it
        var q = QuarryTests.build(h, 4);
        h.setBlock(new BlockPos(1, 3, 2), Blocks.CHEST); h.setBlock(new BlockPos(0, 2, 4), Registry.COPPER_TANK.get());
        RuneTests.resonance(h, new BlockPos(0, 2, 4), 10000);
        q.setPickaxe(new ItemStack(Items.DIAMOND_PICKAXE)); q.press(QuarryControllerBlockEntity.START, h.makeMockPlayer());
        h.runAfterDelay(380, () -> {
            is(q.status() == QuarryControllerBlockEntity.Status.DONE, "done: " + q.status());
            for (int x = 3; x <= 4; x++) for (int z = 2; z <= 3; z++) h.assertBlockPresent(Blocks.AIR, new BlockPos(x, 1, z));
            for (int z = 2; z <= 3; z++) h.assertBlockPresent(Blocks.COBBLESTONE, new BlockPos(5, 1, z));
            is(RuneTests.held(h, new BlockPos(0, 2, 4)) == 10000 - 25, "4 blocks at 2 each, from one mB: " + RuneTests.held(h, new BlockPos(0, 2, 4))); h.succeed();
        });
    }
}
