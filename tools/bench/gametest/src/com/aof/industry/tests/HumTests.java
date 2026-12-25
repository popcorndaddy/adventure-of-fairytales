package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.resonance.AttunerBlockEntity;
import com.aof.industry.resonance.CellBlockEntity;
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

/** Chapter 10 (redesigned with the owner, 22 Dec): the Extractor drains crystals (walkthrough, 23 Dec: Budding Resonance regrows them, the rest stay dark), the one-block Attuner fills Cells, Cells stack and keep their charge. */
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
    public static void attunerFillsTheCellsBottomFirst(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 1, 1), low = new BlockPos(4, 1, 1), high = new BlockPos(4, 2, 1);
        h.setBlock(at, Registry.RESONANCE_ATTUNER.get()); h.setBlock(low, Registry.RESONANCE_CELL.get()); h.setBlock(high, Registry.RESONANCE_CELL.get());
        var a = (AttunerBlockEntity) h.getBlockEntity(at);
        a.getCapability(ForgeCapabilities.FLUID_HANDLER).ifPresent(f -> f.fill(new FluidStack(RawResonance.STILL_FLUID.get(), 1000), IFluidHandler.FluidAction.EXECUTE));
        h.runAfterDelay(30, () -> is(a.tank().getFluidAmount() < 1000, "one block works by itself (walkthrough, 23 Dec)"));
        h.runAfterDelay(620, () -> {
            var b = (CellBlockEntity) h.getBlockEntity(low); var t = (CellBlockEntity) h.getBlockEntity(high);
            long total = b.stored() + t.stored() + a.buffer();
            is(total == 25000 && a.tank().getFluidAmount() == 0, "a bucket makes 25,000, all of it attuned by now: " + total);
            is(b.stored() > 0 && t.stored() == 0, "the bottom Cell fills first: " + b.stored() + " / " + t.stored());
            h.succeed();
        });
    }

    @InGame(ticks = 20)
    public static void aCellKeepsItsChargeWhenBroken(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 1, 1);
        h.setBlock(at, Registry.RESONANCE_CELL.get());
        var c = (CellBlockEntity) h.getBlockEntity(at);
        c.insert(12345, false);
        var drops = Block.getDrops(h.getBlockState(at), h.getLevel(), h.absolutePos(at), c, null, new ItemStack(Items.IRON_PICKAXE));
        is(drops.size() == 1 && drops.get(0).getTag() != null && drops.get(0).getTag().getCompound("BlockEntityTag").getLong("Resonance") == 12345,
                "the dropped Cell carries its 12,345: " + drops);
        h.succeed();
    }
}
