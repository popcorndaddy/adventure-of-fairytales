package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.resonance.AttunerBlockEntity;
import com.aof.industry.resonance.ResonanceFluid;
import com.aof.industry.tank.TankBlockEntity;
import com.aof.industry.resonance.ExtractorBlock;
import com.aof.industry.resonance.ExtractorBlockEntity;
import com.aof.industry.resonance.RawResonance;
import com.aof.industry.resonance.ResonanceCrystalBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

/** Chapter 10 (redesigned with the owner, 22 Dec): the Extractor drains crystals (walkthrough, 23 Dec: Budding Resonance regrows them, the rest stay dark), the one-block Attuner fills the nearest tank with Resonance (owner, 26 Dec: Cells replaced by tanks), and drawing it keeps the change under one mB. */
public final class HumTests {
    private HumTests() {}
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }

    @InGame(ticks = 760)
    public static void extractorDrawsCrystalsDarkAndOnlyBuddingRegrows(GameTestHelper h) {
        BlockPos at = new BlockPos(2, 1, 2), budA = new BlockPos(4, 1, 2), budB = new BlockPos(2, 1, 4), plain = new BlockPos(0, 1, 2);
        h.setBlock(budA, Registry.BUDDING_RESONANCE.get()); h.setBlock(budB, Registry.BUDDING_RESONANCE.get()); h.setBlock(plain, Registry.RESONANCE_BLOCK.get());
        h.setBlock(plain.above(), Registry.RESONANCE_SLIVER.get().defaultBlockState().setValue(AmethystClusterBlock.FACING, Direction.UP));
        h.setBlock(budA.above(), Registry.RESONANCE_SLIVER.get().defaultBlockState().setValue(AmethystClusterBlock.FACING, Direction.UP));    // holds 250
        h.setBlock(budB.above(), Registry.RESONANCE_CLUSTER.get().defaultBlockState().setValue(AmethystClusterBlock.FACING, Direction.UP));   // holds 1500
        h.setBlock(at, Registry.RESONANCE_EXTRACTOR.get().defaultBlockState().setValue(ExtractorBlock.FACING, Direction.NORTH));
        var e = (ExtractorBlockEntity) h.getBlockEntity(at);
        h.runAfterDelay(20, () -> is(e.state() == ExtractorBlockEntity.State.DRAWING && e.drawing() == 3, "draws from all three, no fuel: " + e.state() + " " + e.drawing()));
        h.runAfterDelay(300, () -> is(h.getBlockState(budA.above()).getValue(ResonanceCrystalBlock.Drainable.DRAIN) >= 3, "the sliver is at least half faded"));
        h.runAfterDelay(740, () -> {
            int mb = e.tank().getFluidAmount();
            is(!(h.getBlockState(budA.above()).getBlock() instanceof ResonanceCrystalBlock.Drainable d && h.getBlockState(budA.above()).getValue(ResonanceCrystalBlock.Drainable.DRAIN) == ResonanceCrystalBlock.Drainable.EMPTY), "a drained crystal on Budding Resonance crumbles, so a new one can grow");
            is(h.getBlockState(budA).is(Registry.BUDDING_RESONANCE.get()), "Budding Resonance never dies (walkthrough, 23 Dec)");
            is(h.getBlockState(plain.above()).getValue(ResonanceCrystalBlock.Drainable.DRAIN) == ResonanceCrystalBlock.Drainable.EMPTY, "a crystal on a plain block stays dark for good");
            is(h.getBlockState(budB).is(Registry.BUDDING_RESONANCE.get()), "the cluster's root still grows");
            is(h.getBlockState(budB.above()).getValue(ResonanceCrystalBlock.Drainable.DRAIN) < 3, "the cluster isn't half gone yet");
            is(mb >= 840 && mb <= 875, "250 from each sliver and ~370 from the cluster at 0.5 mB a tick: " + mb);
            h.succeed();
        });
    }

    @InGame(ticks = 640)
    public static void attunerFillsTheNearestTank(GameTestHelper h) {
        // owner, 26 Dec: Resonance is a liquid kept in tanks; the stream goes to the nearest one that holds Resonance or nothing
        BlockPos at = new BlockPos(1, 1, 1), near = new BlockPos(4, 1, 1), far = new BlockPos(5, 1, 4), water = new BlockPos(3, 1, 1);
        h.setBlock(at, Registry.RESONANCE_ATTUNER.get()); h.setBlock(near, Registry.COPPER_TANK.get()); h.setBlock(far, Registry.COPPER_TANK.get());
        h.setBlock(water, Registry.COPPER_TANK.get());
        ((TankBlockEntity) h.getBlockEntity(water)).tank().fill(new FluidStack(net.minecraft.world.level.material.Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE);
        var a = (AttunerBlockEntity) h.getBlockEntity(at);
        a.getCapability(ForgeCapabilities.FLUID_HANDLER).ifPresent(f -> f.fill(new FluidStack(RawResonance.STILL_FLUID.get(), 1000), IFluidHandler.FluidAction.EXECUTE));
        h.runAfterDelay(30, () -> is(a.tank().getFluidAmount() < 1000, "one block works by itself (walkthrough, 23 Dec)"));
        h.runAfterDelay(620, () -> {
            var n = (TankBlockEntity) h.getBlockEntity(near); var f = (TankBlockEntity) h.getBlockEntity(far); var w = (TankBlockEntity) h.getBlockEntity(water);
            int mb = n.tank().getFluidAmount() + f.tank().getFluidAmount();
            is(a.tank().getFluidAmount() == 0 && mb * 25L + a.buffer() == 25000, "a bucket of Raw makes a bucket of Resonance (25,000): " + mb + " mB + " + a.buffer());
            is(n.tank().getFluid().getFluid().isSame(ResonanceFluid.STILL_FLUID.get()) && f.tank().isEmpty(), "the nearest tank takes it: " + n.tank().getFluidAmount() + " / " + f.tank().getFluidAmount());
            is(w.tank().getFluidAmount() == 1000 && w.tank().getFluid().getFluid().isSame(net.minecraft.world.level.material.Fluids.WATER), "a tank of water is passed by");
            h.succeed();
        });
    }

    @InGame(ticks = 20)
    public static void aDrawTakesWholeMbAndKeepsTheChange(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 1, 1), user = new BlockPos(3, 1, 1);
        h.setBlock(at, Registry.COPPER_TANK.get());
        var t = (TankBlockEntity) h.getBlockEntity(at);
        t.tank().fill(new FluidStack(ResonanceFluid.STILL_FLUID.get(), 10), IFluidHandler.FluidAction.EXECUTE);
        var lv = h.getLevel(); BlockPos u = h.absolutePos(user);
        long got = com.aof.industry.resonance.ResonanceStore.draw(lv, u, 8, 2, true);
        is(got == 2 && t.tank().getFluidAmount() == 9, "2 Resonance takes one mB (25), keeping 23 as change: " + t.tank().getFluidAmount());
        for (int i = 0; i < 11; i++) com.aof.industry.resonance.ResonanceStore.draw(lv, u, 8, 2, true);
        is(t.tank().getFluidAmount() == 9, "the change pays for the next 11: " + t.tank().getFluidAmount());
        is(com.aof.industry.resonance.ResonanceStore.draw(lv, u, 8, 1000, true) == 0 && t.tank().getFluidAmount() == 9, "all or nothing: 225 isn't enough for 1,000");
        h.succeed();
    }
}
