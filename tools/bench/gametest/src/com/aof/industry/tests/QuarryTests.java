package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.quarry.QuarryControllerBlockEntity;
import com.aof.industry.quarry.QuarryPillarBlock;
import com.aof.industry.resonance.CellBlockEntity;
import com.aof.industry.tank.TankBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

/** Chapter 14: the controller finds its pillars from pillar A and says how many are missing; a 2 x 2 Quarry one layer deep digs its
 *  blocks with a real pickaxe, throws the stone away and puts the coal in the chest on the controller; tanks bottle experience. */
public final class QuarryTests {
    private QuarryTests() {}
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    static final BlockPos CONTROLLER = new BlockPos(1, 2, 2), A = new BlockPos(2, 2, 2);

    /** A controller against pillar A (east of it), set to 2 wide, 2 long and 1 deep: the area is x 3..4, z 3..4 on layer y 1. */
    static QuarryControllerBlockEntity build(GameTestHelper h, boolean allPillars) {
        var up = Registry.QUARRY_PILLAR.get().defaultBlockState().setValue(QuarryPillarBlock.FACING, Direction.UP);
        h.setBlock(A, up);
        if (allPillars) { h.setBlock(new BlockPos(2, 2, 5), up); h.setBlock(new BlockPos(5, 2, 2), up); h.setBlock(new BlockPos(5, 2, 5), up); }
        h.setBlock(CONTROLLER, Registry.QUARRY_CONTROLLER.get());
        var q = (QuarryControllerBlockEntity) h.getBlockEntity(CONTROLLER);
        var p = h.makeMockPlayer();
        for (int i = 0; i < 5; i++) q.press(0, p);                                 // width 7 to 2
        for (int i = 0; i < 4; i++) q.press(2, p);                                 // length 6 to 2
        for (int i = 0; i < 7; i++) q.press(4, p);                                 // depth 8 to 1
        return q;
    }

    @InGame(ticks = 30)
    public static void itFindsItsPillars(GameTestHelper h) {
        var q = build(h, false);
        var ar = q.area();
        is(ar != null && ar.width() == 2 && ar.length() == 2, "an area from pillar A");
        boolean[] there = q.pillarsThere(ar);
        is(there[0] && !there[1] && !there[2] && !there[3], "only pillar A stands");
        h.runAfterDelay(21, () -> {
            is(q.status() == QuarryControllerBlockEntity.Status.PILLARS && q.pillarsPlaced() == 1, "it asks for the other three: " + q.status());
            h.succeed();
        });
    }

    @InGame(ticks = 400)
    public static void itDigsAndThrowsTheStoneAway(GameTestHelper h) {
        for (int x = 3; x <= 4; x++) for (int z = 3; z <= 4; z++) h.setBlock(new BlockPos(x, 1, z), x == 3 && z == 3 ? Blocks.COAL_ORE : Blocks.STONE);
        var q = build(h, true);
        h.setBlock(new BlockPos(1, 3, 2), Blocks.CHEST);
        h.setBlock(new BlockPos(1, 2, 4), Registry.RESONANCE_CELL.get());
        ((CellBlockEntity) h.getBlockEntity(new BlockPos(1, 2, 4))).insert(10000, false);
        q.setPickaxe(new ItemStack(Items.DIAMOND_PICKAXE));
        q.press(8, h.makeMockPlayer());                                             // Start
        is(q.running(), "it starts: " + q.status());
        h.runAfterDelay(380, () -> {
            for (int x = 3; x <= 4; x++) for (int z = 3; z <= 4; z++) h.assertBlockPresent(Blocks.AIR, new BlockPos(x, 1, z));
            var chest = (ChestBlockEntity) h.getBlockEntity(new BlockPos(1, 3, 2));
            int coal = 0, stone = 0;
            for (int i = 0; i < chest.getContainerSize(); i++) { var s = chest.getItem(i); if (s.is(Items.COAL)) coal += s.getCount(); if (s.is(Items.COBBLESTONE)) stone += s.getCount(); }
            is(coal >= 1, "the coal went in the chest");
            is(stone == 0, "the stone was thrown away (ticked by default)");
            is(!q.running() && q.status() == QuarryControllerBlockEntity.Status.DONE, "it's done: " + q.status());
            is(q.pickaxe().getDamageValue() > 0, "the pickaxe wore a little");
            h.succeed();
        });
    }

    @InGame(ticks = 20)
    public static void aTankBottlesExperience(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 2, 1);
        h.setBlock(at, Registry.COPPER_TANK.get());
        var t = (TankBlockEntity) h.getBlockEntity(at);
        is(t.addExperience(100, false) == 100 && t.tank().getFluidAmount() == 2000, "100 points are 2,000 mB");
        is(t.tank().getCapacity() == 8000, "a Copper Tank holds 8 buckets");
        is(t.addExperience(1000, false) == 300, "it takes only what fits");
        is(t.takeExperience(8) == 8 && t.experience() == 392, "a bottle's worth comes out");
        h.succeed();
    }
}
