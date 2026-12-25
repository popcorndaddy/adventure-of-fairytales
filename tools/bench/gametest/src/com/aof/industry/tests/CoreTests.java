package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.runecore.CorePylonBlockEntity;
import com.aof.industry.runecore.CoreRules;
import com.aof.industry.runecore.RuneCoreBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

/** Chapter 12: the Core wakes only when whole; its pylon gems store items, 63 kinds each; it empties a chest into its gems unless
 *  the chest is kept (then it can't see it at all); a labelled chest keeps what its label names and is filled with it; a gem
 *  upgraded on the Rune Table keeps what it holds. */
public final class CoreTests {
    private CoreTests() {}
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    static final BlockPos CORE = new BlockPos(3, 2, 3);

    /** Lays the floor and the pylons (each with a Rough Gem), then the Core; returns it. */
    static RuneCoreBlockEntity build(GameTestHelper h, boolean pylons) {
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) h.setBlock(CORE.offset(x, -1, z), Registry.CORE_FLAGSTONE.get());
        if (pylons) for (BlockPos o : RuneCoreBlockEntity.PYLONS) {
            h.setBlock(CORE.offset(o), Registry.CORE_PYLON.get());
            ((CorePylonBlockEntity) h.getBlockEntity(CORE.offset(o))).setGem(new ItemStack(Registry.ROUGH_GEM.get()));
        }
        h.setBlock(CORE, Registry.RUNE_CORE.get());
        return (RuneCoreBlockEntity) h.getBlockEntity(CORE);
    }

    @InGame(ticks = 20)
    public static void itWakesOnlyWhenWhole(GameTestHelper h) {
        var e = build(h, false);
        is("no_pylons".equals(e.missingPart()), "no pylons yet: " + e.missingPart());
        h.setBlock(CORE.offset(1, -1, 0), Blocks.STONE);
        is("no_floor".equals(e.missingPart()), "a gap in the floor");
        h.setBlock(CORE.offset(1, -1, 0), Registry.CORE_FLAGSTONE.get());
        for (BlockPos o : RuneCoreBlockEntity.PYLONS) h.setBlock(CORE.offset(o), Registry.CORE_PYLON.get());
        is(e.missingPart() == null, "whole");
        e.awaken();
        is(e.awake(), "it woke");
        h.succeed();
    }

    @InGame(ticks = 40)
    public static void theCoreHoldsTheItemsAndGemsAddRoom(GameTestHelper h) {
        var e = build(h, true); e.awaken();
        var store = e.store();
        is(store.insert(new ItemStack(Items.IRON_INGOT, 64), false).isEmpty(), "64 iron went in");
        is(store.extract(new ItemStack(Items.IRON_INGOT), 10, false).getCount() == 10, "10 came out");
        long[] t = store.gemTotals();
        is(t[0] == 54 && t[1] == 4 * CoreRules.Grade.ROUGH.defaultCapacity && t[3] == 4 * CoreRules.KINDS, "totals: " + java.util.Arrays.toString(t));
        var pylon = (CorePylonBlockEntity) h.getBlockEntity(CORE.offset(RuneCoreBlockEntity.PYLONS[0]));
        is(!pylon.gem().hasTag(), "the gem holds nothing itself (owner, 25 Dec)");
        is(e.ledger().count(new ItemStack(Items.IRON_INGOT)) == 54, "the Core holds the 54 iron");
        ItemStack gem = pylon.gem().copy(); pylon.setGem(ItemStack.EMPTY);
        is(e.ledger().count(new ItemStack(Items.IRON_INGOT)) == 54 && e.ledger().capacity() == 3 * CoreRules.Grade.ROUGH.defaultCapacity,
                "taking a gem off keeps every item and takes its room away");
        pylon.setGem(gem);
        h.succeed();
    }

    @InGame(ticks = 280)
    public static void itEmptiesAChestUnlessKept(GameTestHelper h) {
        var e = build(h, true); e.awaken();
        BlockPos a = CORE.offset(4, 0, 0), b = CORE.offset(-4, 0, 1);
        h.setBlock(a, Blocks.CHEST); h.setBlock(b, Blocks.CHEST);
        ((ChestBlockEntity) h.getBlockEntity(a)).setItem(0, new ItemStack(Items.COBBLESTONE, 32));
        ((ChestBlockEntity) h.getBlockEntity(b)).setItem(0, new ItemStack(Items.OAK_LOG, 32));
        is(e.toggleKeep(h.absolutePos(b)), "the second chest is kept");
        h.runAfterDelay(270, () -> {
            is(((ChestBlockEntity) h.getBlockEntity(a)).getItem(0).isEmpty(), "the joined chest was emptied into the gems");
            is(((ChestBlockEntity) h.getBlockEntity(b)).getItem(0).getCount() == 32, "the kept chest still has its logs");
            var kinds = e.store().kinds();
            is(kinds.stream().anyMatch(k -> k.key().is(Items.COBBLESTONE) && k.count() == 32), "the Core lists the cobblestone");
            is(kinds.stream().noneMatch(k -> k.key().is(Items.OAK_LOG)), "the kept chest is out of its sight (walkthrough, 23 Dec)");
            h.succeed();
        });
    }

    /** Walkthrough, 23 Dec: a chest labelled for iron keeps its iron, takes the iron the Core holds, and gives up everything else. */
    @InGame(ticks = 400)
    public static void aLabelledChestKeepsAndGetsItsItems(GameTestHelper h) {
        var e = build(h, true); e.awaken();
        BlockPos c = CORE.offset(4, 0, 0);
        h.setBlock(c, Blocks.CHEST);
        var chest = (ChestBlockEntity) h.getBlockEntity(c);
        chest.setItem(0, new ItemStack(Items.IRON_INGOT, 10)); chest.setItem(1, new ItemStack(Items.COBBLESTONE, 16));
        FilterTests.label(h, c, net.minecraft.core.Direction.EAST, Items.IRON_INGOT);
        h.runAfterDelay(120, () -> e.store().insert(new ItemStack(Items.IRON_INGOT, 20), false));
        h.runAfterDelay(390, () -> {
            int iron = 0, cobble = 0;
            for (int i = 0; i < chest.getContainerSize(); i++) {
                if (chest.getItem(i).is(Items.IRON_INGOT)) iron += chest.getItem(i).getCount();
                if (chest.getItem(i).is(Items.COBBLESTONE)) cobble += chest.getItem(i).getCount();
            }
            is(iron == 30, "the chest kept its 10 iron and got the 20 put away: " + iron);
            is(cobble == 0, "the cobblestone went to the gems: " + cobble);
            is(e.store().kinds().stream().anyMatch(k -> k.key().is(Items.IRON_INGOT) && k.count() == 30), "the Core still lists the iron");
            h.succeed();
        });
    }

    /** Owner, 25 Dec ("More pylons"): an extra Core Pylon in range joins the Core and its gem adds room. */
    @InGame(ticks = 300)
    public static void anExtraPylonInRangeAddsRoom(GameTestHelper h) {
        var e = build(h, true); e.awaken();
        long before = e.capacity();
        BlockPos at = CORE.offset(4, 0, 0);
        h.setBlock(at, Registry.CORE_PYLON.get());
        ((CorePylonBlockEntity) h.getBlockEntity(at)).setGem(new ItemStack(Registry.CUT_GEM.get()));
        h.runAfterDelay(280, () -> {
            is(e.extraPylons().size() == 1, "the extra pylon joined: " + e.extraPylons());
            is(e.capacity() == before + CoreRules.Grade.CUT.defaultCapacity, "its gem adds room: " + e.capacity());
            is(h.getBlockState(at).getValue(com.aof.industry.runecore.CorePylonBlock.LIT), "and it lights up");
            h.succeed();
        });
    }

    /** Owner, 25 Dec: the Core holds the items, so breaking it keeps them in its item (its loot table copies them). */
    @InGame(ticks = 20)
    public static void aBrokenCoreKeepsWhatItHolds(GameTestHelper h) {
        var e = build(h, true); e.awaken();
        e.store().insert(new ItemStack(Items.DIAMOND, 40), false);
        var drops = net.minecraft.world.level.block.Block.getDrops(h.getBlockState(CORE), h.getLevel(), h.absolutePos(CORE), e);
        is(drops.size() == 1 && drops.get(0).is(Registry.RUNE_CORE.get().asItem()), "the Core drops itself");
        var tag = drops.get(0).getTagElement("BlockEntityTag");
        is(tag != null && tag.getList("Held", 10).size() == 1, "with the 40 diamonds in it: " + tag);
        h.succeed();
    }

    @InGame(ticks = 460)
    public static void anAssemblerInRangeCraftsFromTheCoreAndPutsItBack(GameTestHelper h) {
        var e = build(h, true); e.awaken();
        e.store().insert(new ItemStack(Items.COAL, 1), false); e.store().insert(new ItemStack(Items.STICK, 1), false);
        BlockPos c = CORE.offset(0, 0, 4);                                         // an Assembler just off the floor, touching nothing
        var st = Registry.ASSEMBLER.get().defaultBlockState().setValue(com.aof.industry.assembler.AssemblerBlock.FACING, net.minecraft.core.Direction.NORTH);
        h.setBlock(c, st);
        Registry.ASSEMBLER.get().setPlacedBy(h.getLevel(), h.absolutePos(c), st, null, new ItemStack(Registry.ASSEMBLER.get()));
        var a = (com.aof.industry.assembler.AssemblerBlockEntity) h.getBlockEntity(c);
        h.runAfterDelay(CoreRules.AWAKEN + 25, () -> {
            is(a.storage().core() != null, "the Assembler reaches the Core");
            is(a.request(Items.TORCH, 4, h.makeMockPlayer()), "torches can be made from the gems");
        });
        h.runAfterDelay(450, () -> {
            var k = e.store().kinds();
            is(k.stream().anyMatch(x -> x.key().is(Items.TORCH) && x.count() == 4), "four torches went into the Core: " + k);
            is(k.stream().noneMatch(x -> x.key().is(Items.COAL)), "the coal was used");
            h.succeed();
        });
    }
}
