package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.farm.SprinklerBlock;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.ward.Wards;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import static com.aof.industry.tests.FullPassTests.*;

/** The full pass, batch 7: the farm machines and the Weather Ward. */
public class FarmTests {
    /** Turns the machine through its back every tick, as a shaft does. */
    private static MachineBlockEntity driven(GameTestHelper h, BlockPos p, net.minecraft.world.level.block.Block b, Direction d) { h.setBlock(p, face(b, d)); MachineBlockEntity m = be(h, p); h.onEachTick(() -> m.turn(d.getOpposite(), 3, 1)); return m; }
    private static int got(MachineBlockEntity m, net.minecraft.world.item.Item i) { return ((Container) m).countItem(i); }

    @InGame(ticks = 200)
    public static void theHarvesterPicksAndReplants(GameTestHelper h) {
        var grown = ((CropBlock) Blocks.WHEAT).getStateForAge(7);
        for (int x = 1; x <= 5; x++) for (int z = 2; z <= 3; z++) { h.setBlock(at(x, 0, z), Blocks.FARMLAND); h.setBlock(at(x, 1, z), z == 2 ? grown : ((CropBlock) Blocks.WHEAT).getStateForAge(3)); }
        h.setBlock(at(6, 1, 3), Blocks.STONE); h.setBlock(at(6, 1, 4), Blocks.PUMPKIN);
        var m = driven(h, at(3, 1, 1), Registry.HARVESTER.get(), Direction.SOUTH);
        h.runAfterDelay(190, () -> {
            is(got(m, Items.WHEAT) == 5, "5 wheat: " + got(m, Items.WHEAT)); is(got(m, Items.PUMPKIN) == 1, "and the pumpkin");
            for (int x = 1; x <= 5; x++) { is(h.getBlockState(at(x, 1, 2)).is(Blocks.WHEAT) && h.getBlockState(at(x, 1, 2)).getValue(CropBlock.AGE) < 7, "replanted"); is(h.getBlockState(at(x, 1, 3)).getValue(CropBlock.AGE) >= 3, "the young ones are left"); }
            h.succeed();
        });
    }
    @InGame(ticks = 760)
    public static void theTreeFellerCutsATreeAndLeavesAHouse(GameTestHelper h) {
        h.setBlock(at(2, 0, 3), Blocks.DIRT); h.setBlock(at(5, 0, 5), Blocks.DIRT);
        for (int y = 1; y <= 4; y++) { h.setBlock(at(2, y, 3), Blocks.OAK_LOG); h.setBlock(at(5, y, 5), Blocks.SPRUCE_LOG); }                                 // a tree, and a post of a house
        for (int x = 1; x <= 3; x++) for (int z = 2; z <= 4; z++) for (int y = 4; y <= 5; y++) if (h.getBlockState(at(x, y, z)).isAir()) h.setBlock(at(x, y, z), Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.DISTANCE, 2));
        for (int x = 4; x <= 6; x++) h.setBlock(at(x, 5, 5), Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
        var m = driven(h, at(3, 1, 1), Registry.TREE_FELLER.get(), Direction.SOUTH);
        h.runAfterDelay(400, () -> h.assertBlockPresent(Blocks.OAK_LOG, at(2, 1, 3)));
        h.runAfterDelay(740, () -> {
            is(got(m, Items.OAK_LOG) == 4 && got(m, Registry.SAWDUST.get()) == 1, "4 logs and some Sawdust: " + got(m, Items.OAK_LOG)); h.assertBlockPresent(Blocks.AIR, at(2, 4, 3)); h.assertBlockPresent(Blocks.AIR, at(1, 5, 2));
            h.assertBlockPresent(Blocks.SPRUCE_LOG, at(5, 1, 5)); h.succeed();
        });
    }
    @InGame(ticks = 460)
    public static void theRancherShearsMilksAndGathers(GameTestHelper h) {
        var m = driven(h, at(3, 1, 1), Registry.RANCHER.get(), Direction.SOUTH); ((Container) m).setItem(0, new ItemStack(Items.BUCKET, 3));
        for (int i = 0; i < 7; i++) for (int j = 0; j < 7; j++) if (i == 0 || i == 6 || j == 0 || j == 6) for (int y = 1; y <= 2; y++) h.setBlock(at(i, y, j), Blocks.GLASS);
        var s = h.spawn(EntityType.SHEEP, at(2, 1, 4)); h.spawn(EntityType.COW, at(4, 1, 4)); h.spawnItem(Items.EGG, 3.5f, 1.2f, 3.5f);
        h.runAfterDelay(450, () -> {
            is(s.isSheared() && got(m, Items.WHITE_WOOL) >= 1, "wool"); is(got(m, Items.MILK_BUCKET) == 1 && ((Container) m).getItem(0).getCount() == 2, "one bucket of milk, not three: " + got(m, Items.MILK_BUCKET)); is(got(m, Items.EGG) >= 1, "the egg"); h.succeed();
        });
    }
    @InGame(ticks = 1000)
    public static void theSprinklerDrawsFromATankAndHelpsCrops(GameTestHelper h) {
        h.setBlock(at(3, 1, 3), Registry.SPRINKLER.get()); h.setBlock(at(4, 1, 3), Registry.COPPER_TANK.get()); fluid(h, at(4, 1, 3)).fill(new FluidStack(Fluids.WATER, 8000), IFluidHandler.FluidAction.EXECUTE);
        for (int x = 0; x <= 6; x++) for (int z = 0; z <= 2; z++) { h.setBlock(at(x, 0, z), Blocks.FARMLAND); h.setBlock(at(x, 1, z), Blocks.WHEAT); }
        for (int x = 1; x <= 5; x += 2) h.setBlock(at(x, 3, 1), Blocks.GLOWSTONE);
        h.runAfterDelay(60, () -> is(h.getBlockState(at(3, 1, 3)).getValue(SprinklerBlock.RUNNING) && h.getBlockState(at(0, 0, 0)).getValue(net.minecraft.world.level.block.FarmBlock.MOISTURE) == 7, "it runs, and the soil is wet"));
        h.runAfterDelay(70, () -> h.setBlock(at(3, 1, 4), Blocks.REDSTONE_BLOCK));
        h.runAfterDelay(100, () -> { is(!h.getBlockState(at(3, 1, 3)).getValue(SprinklerBlock.RUNNING), "redstone stops it"); h.setBlock(at(3, 1, 4), Blocks.AIR); });
        h.runAfterDelay(980, () -> { int n = 0; for (int x = 0; x <= 6; x++) for (int z = 0; z <= 2; z++) n += h.getBlockState(at(x, 1, z)).getValue(CropBlock.AGE); is(n > 0, "something grew"); h.succeed(); });
    }
    @InGame(ticks = 160)
    public static void theWardShelters(GameTestHelper h) {
        h.setBlock(at(3, 1, 3), Registry.WEATHER_WARD.get()); BlockPos p = h.absolutePos(at(3, 1, 3)); var l = h.getLevel();
        h.runAfterDelay(20, () -> { is(!Wards.sheltered(l, p), "with no Resonance it does nothing"); h.setBlock(at(5, 1, 3), Registry.COPPER_TANK.get()); RuneTests.resonance(h, at(5, 1, 3), 10000); });
        h.runAfterDelay(130, () -> {
            is(Wards.sheltered(l, p) && !Wards.sheltered(l, p.offset(16, 0, 0)), "its own chunk and no more"); h.useBlock(at(3, 1, 3));
        });
        h.runAfterDelay(150, () -> { is(!Wards.sheltered(l, p), "switched off"); h.succeed(); });
    }
}
