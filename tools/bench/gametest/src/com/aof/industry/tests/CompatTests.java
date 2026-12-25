package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.compat.Molten;
import com.aof.industry.ore.OreMachineBlockEntity;
import com.aof.industry.ore.SifterBlockEntity;
import com.aof.industry.ore.SiftingFinds;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.fml.ModList;

/** Owner, 20 Dec: no dead ends. Ties to Tinkers' Construct, and the Sifter's finds in loose ground. */
public final class CompatTests {
    private CompatTests() {}
    private static final BlockPos AT = new BlockPos(1, 2, 1);
    private static void is(boolean ok, String why) { if (!ok) throw new GameTestAssertException(why); }

    @InGame(ticks = 40)
    public static void tinkersGetsOurMetalsOnlyWhenInstalled(GameTestHelper h) {
        var rm = h.getLevel().getRecipeManager();
        boolean tc = ModList.get().isLoaded("tconstruct");
        for (String m : new String[]{"moonsilver", "emberbrass"})
            for (String r : new String[]{"melt_ingots", "cast_ingot_gold", "material_casting", "material_melting"})
                is(rm.byKey(new ResourceLocation("aof_industry", "tinkers/" + m + "/" + r)).isPresent() == tc, m + " " + r + (tc ? " missing" : " loaded without Tinkers"));
        is((Molten.MOONSILVER.still != null) == tc, "molten fluids should exist only with Tinkers");
        if (tc) is(new ItemStack(Molten.EMBERBRASS.bucket.get()).getItem() != Items.AIR, "no bucket");
        h.succeed();
    }

    @InGame(ticks = 40)
    public static void looseGroundHasFairOdds(GameTestHelper h) {
        for (var b : new net.minecraft.world.item.Item[]{Items.GRAVEL, Items.SAND, Items.RED_SAND, Items.SOUL_SAND}) {
            SiftingFinds f = SiftingFinds.find(h.getLevel(), new ItemStack(b));
            is(f != null, b + " has no finds");
            int some = 0; for (int i = 0; i < 2000; i++) if (!f.roll(h.getLevel().random).isEmpty()) some++;
            is(some > 850 && some < 1600, b + ": " + some + " finds in 2000 should be about two in three");
        }
        SiftingFinds g = SiftingFinds.find(h.getLevel(), new ItemStack(Items.GRAVEL));
        is(g.present().stream().noneMatch(x -> x.stack().is(Items.BARRIER)), "a missing find came through");
        h.succeed();
    }

    @InGame(ticks = 500)
    public static void theSifterSiftsGravel(GameTestHelper h) {
        h.setBlock(AT, Registry.SIFTER.get()); var s = (SifterBlockEntity) h.getBlockEntity(AT);
        h.setBlock(AT.below(), Blocks.CHEST); var chest = (net.minecraft.world.Container) h.getBlockEntity(AT.below());
        s.setItem(0, new ItemStack(Items.GRAVEL, 3)); OreTests.generator(h, AT.east());   // no fuel slot now: a generator heats it
        is(s.goesWithInputs(new ItemStack(Items.SOUL_SAND)), "soul sand should go in");
        h.runAfterDelay(450, () -> { is(s.getItem(0).isEmpty(), "gravel left: " + s.getItem(0)); h.succeed(); });
    }
}
