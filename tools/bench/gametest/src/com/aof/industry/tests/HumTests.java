package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.resonance.AttunerBlockEntity;
import com.aof.industry.resonance.CellBlockEntity;
import com.aof.industry.resonance.ExtractorBlock;
import com.aof.industry.resonance.ExtractorBlockEntity;
import com.aof.industry.resonance.RawResonance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

/** Chapter 10 (owner approved 22 Dec): the Extractor draws from a pocket, the Attuner fills Cells, Cells stack and keep their charge. */
public final class HumTests {
    private HumTests() {}
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }

    @InGame(ticks = 260)
    public static void extractorDrawsFromThePocket(GameTestHelper h) {
        BlockPos at = new BlockPos(2, 1, 2);
        for (int x = 1; x <= 3; x++) h.setBlock(new BlockPos(x, 1, 3), Registry.SINGING_STONE.get());   // three stones, the tap in the middle one
        h.setBlock(at, Registry.RESONANCE_EXTRACTOR.get().defaultBlockState().setValue(ExtractorBlock.FACING, Direction.NORTH));
        var e = (ExtractorBlockEntity) h.getBlockEntity(at);
        h.runAfterDelay(20, () -> is(e.state() == ExtractorBlockEntity.State.NO_FUEL, "waits for fuel: " + e.state()));
        h.runAfterDelay(21, () -> e.getCapability(ForgeCapabilities.ITEM_HANDLER).ifPresent(i -> i.insertItem(0, new ItemStack(Items.COAL), false)));
        h.runAfterDelay(240, () -> {
            int mb = e.tank().getFluidAmount();
            is(e.stones() == 3, "counts the pocket's stones: " + e.stones());
            is(mb >= 30 && mb <= 34, "3 stones for ~11 s at 1 mB a second each: " + mb);
            h.succeed();
        });
    }

    @InGame(ticks = 200)
    public static void attunerFillsTheCellsBottomFirst(GameTestHelper h) {
        BlockPos at = new BlockPos(1, 1, 1), low = new BlockPos(4, 1, 1), high = new BlockPos(4, 2, 1);
        h.setBlock(at, Registry.RESONANCE_ATTUNER.get()); h.setBlock(low, Registry.RESONANCE_CELL.get()); h.setBlock(high, Registry.RESONANCE_CELL.get());
        var a = (AttunerBlockEntity) h.getBlockEntity(at);
        a.getCapability(ForgeCapabilities.FLUID_HANDLER).ifPresent(f -> f.fill(new FluidStack(RawResonance.STILL_FLUID.get(), 1000), IFluidHandler.FluidAction.EXECUTE));
        h.runAfterDelay(160, () -> {
            var b = (CellBlockEntity) h.getBlockEntity(low); var t = (CellBlockEntity) h.getBlockEntity(high);
            long total = b.stored() + t.stored() + a.buffer();
            is(total == 10000 && a.tank().getFluidAmount() == 0, "a bucket makes 10,000, all of it attuned by now: " + total);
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
