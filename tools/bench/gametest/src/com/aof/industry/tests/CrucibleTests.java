package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.crucible.AlloyCrucibleBlockEntity;
import com.aof.industry.pipe.ItemPipeBlockEntity;
import com.aof.industry.pipe.SideMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** The Alloy Crucible (redesign v2, Ch 5): melt, pour, cool. Steel takes 400 ticks to melt and 90 to pour and cool. */
public class CrucibleTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    private static AlloyCrucibleBlockEntity crucible(GameTestHelper h, int batches) {
        h.setBlock(AT, Registry.ALLOY_CRUCIBLE.get()); var c = (AlloyCrucibleBlockEntity) h.getBlockEntity(AT);
        c.setItem(0, new ItemStack(Items.IRON_INGOT, 3 * batches)); c.setItem(1, new ItemStack(Registry.EMBERBRASS_INGOT.get(), batches)); OreTests.generator(h, AT.north());      // no fire of its own (walkthrough, 23 Dec)
        return c;
    }
    private static int steel(Container c) { return c.countItem(Registry.STEEL_INGOT.get()); }

    /** A crucible with a melted batch of 4 steel waiting. */
    private static AlloyCrucibleBlockEntity melted(GameTestHelper h) {
        h.setBlock(AT, Registry.ALLOY_CRUCIBLE.get()); var c = (AlloyCrucibleBlockEntity) h.getBlockEntity(AT); var tag = c.saveWithoutMetadata();
        tag.put("Molten", new ItemStack(Registry.STEEL_INGOT.get(), 4).save(new net.minecraft.nbt.CompoundTag())); tag.putInt("Batch", 4); c.load(tag); return c;
    }

    @InGame(ticks = 700)
    public static void ironAndEmberbrassMeltIntoSteel(GameTestHelper h) {
        var c = crucible(h, 1);
        h.runAfterDelay(390, () -> is(!c.ready(), "melted too soon"));
        h.runAfterDelay(500, () -> { is(c.ready() && c.molten().is(Registry.STEEL_INGOT.get()) && c.molten().getCount() == 4 && steel(c) == 0, "4 steel should be waiting in the pot"); is(c.getItem(0).isEmpty() && c.getItem(1).isEmpty(), "3 iron and 1 Emberbrass should be used"); h.succeed(); });
    }

    /** Colten, 20 Dec: pour one, it cools, right-click pops it out, then pour another. */
    @InGame(ticks = 300)
    public static void oneIngotAtATime(GameTestHelper h) {
        var c = melted(h); h.useBlock(AT);
        is(c.isPouring(), "right-click should pour");
        h.runAfterDelay(80, () -> { h.useBlock(AT); is(steel(c) == 0, "it came out before it cooled"); });
        h.runAfterDelay(95, () -> { is(steel(c) == 1 && c.molten().getCount() == 3 && !c.isPouring(), "one in the mould, three in the pot: " + steel(c) + ", " + c.molten().getCount()); is(!c.pour(), "it poured into a full mould"); h.useBlock(AT); });
        h.runAfterDelay(96, () -> { is(steel(c) == 0 && !c.isPouring(), "the ingot should pop out, and nothing pour yet"); h.assertItemEntityCountIs(Registry.STEEL_INGOT.get(), AT, 4, 1); h.useBlock(AT); is(c.isPouring(), "the next click should pour another"); });
        h.runAfterDelay(192, () -> { is(steel(c) == 1 && c.molten().getCount() == 2, "second ingot"); h.succeed(); });
    }

    @InGame(ticks = 300)
    public static void redstonePoursOne(GameTestHelper h) {
        var c = melted(h); h.setBlock(AT.east(), Blocks.REDSTONE_BLOCK);
        h.runAfterDelay(200, () -> { is(steel(c) == 1 && c.molten().getCount() == 3, "one pulse, one ingot: " + steel(c)); h.succeed(); });
    }

    @InGame(ticks = 100)
    public static void aPourHalfWayIsSaved(GameTestHelper h) {
        var c = melted(h); c.pour();
        h.runAfterDelay(40, () -> { var d = new AlloyCrucibleBlockEntity(h.absolutePos(AT), h.getBlockState(AT)); d.load(c.saveWithoutMetadata()); is(d.molten().getCount() == 4 && d.isPouring() && d.potFill() == 1, "not saved"); h.succeed(); });
    }

    /** Pipes: mixed metals and coal from one barrel sort themselves out, whichever comes first. */
    @InGame(ticks = 900)
    public static void aPipeLoadsItWithoutJamming(GameTestHelper h) {
        h.setBlock(AT, Registry.ALLOY_CRUCIBLE.get()); var c = (AlloyCrucibleBlockEntity) h.getBlockEntity(AT);
        h.setBlock(AT.west(2), Blocks.BARREL); var b = (Container) h.getBlockEntity(AT.west(2)); h.setBlock(AT.west(), Registry.ITEM_PIPE.get()); ((ItemPipeBlockEntity) h.getBlockEntity(AT.west())).setMode(Direction.WEST, SideMode.OUTPUT);
        OreTests.generator(h, AT.north()); b.setItem(0, new ItemStack(Items.DIRT, 5)); b.setItem(1, new ItemStack(Items.COAL, 2)); b.setItem(2, new ItemStack(Registry.EMBERBRASS_INGOT.get())); b.setItem(3, new ItemStack(Items.IRON_INGOT, 3));
        h.runAfterDelay(550, () -> { is(c.ready(), "it should have melted: " + c.getItem(0) + c.getItem(1) + c.getItem(2) + c.getItem(3)); is(b.countItem(Items.DIRT) == 5 && b.countItem(Items.COAL) == 2, "dirt or coal went in"); h.succeed(); });
    }

    /** Walkthrough, 23 Dec: small Tinkers-style alloys, each only when its metals are in the pack (the bench has Create, so brass). */
    @InGame(ticks = 20)
    public static void otherModsAlloysLoadWhenTheirMetalsExist(GameTestHelper h) {
        var m = h.getLevel().getRecipeManager();
        is(m.byKey(new net.minecraft.resources.ResourceLocation("aof_industry", "alloying/brass")).isPresent() == net.minecraftforge.fml.ModList.get().isLoaded("create"), "brass should load exactly when Create is here");
        is(m.byKey(new net.minecraft.resources.ResourceLocation("aof_industry", "alloying/bronze")).isEmpty() || net.minecraftforge.fml.ModList.get().isLoaded("thermal"), "bronze loaded without Thermal");
        h.succeed();
    }
}
