package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.crate.CrateMenu;
import com.aof.industry.crate.SortingCrateBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

/** Searching every touching crate at once (redesign v2, Ch 5). */
public class CrateTests {
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    private static SortingCrateBlockEntity crate(GameTestHelper h, Block b, int x) { BlockPos p = new BlockPos(x, 1, 3); h.setBlock(p, b); return (SortingCrateBlockEntity) h.getBlockEntity(p); }
    private static int has(CrateMenu m, net.minecraft.world.item.Item i) { return m.findAll().stream().filter(f -> f.item().is(i)).mapToInt(CrateMenu.Found::count).sum(); }

    @InGame(ticks = 100)
    public static void searchSeesEveryTouchingCrate(GameTestHelper h) {
        var a = crate(h, Registry.IRON_SORTING_CRATE.get(), 1); var b = crate(h, Registry.EMBERBRASS_SORTING_CRATE.get(), 2); var wood = crate(h, Registry.SORTING_CRATE.get(), 3); var far = crate(h, Registry.IRON_SORTING_CRATE.get(), 5);
        a.container().setItem(0, new ItemStack(Items.IRON_INGOT, 40)); b.container().setItem(3, new ItemStack(Items.IRON_INGOT, 64)); b.container().setItem(9, new ItemStack(Items.IRON_INGOT, 10));
        b.container().setItem(4, new ItemStack(Items.DIAMOND, 2)); wood.container().setItem(0, new ItemStack(Items.IRON_INGOT, 5)); far.container().setItem(0, new ItemStack(Items.IRON_INGOT, 7));
        var p = h.makeMockSurvivalPlayer(); var m = (CrateMenu) a.createMenu(1, p.getInventory(), p); p.containerMenu = m;
        m.broadcastChanges(); is(m.depotSize() == 2, "crates found: " + m.depotSize());
        is(has(m, Items.IRON_INGOT) == 114 && has(m, Items.DIAMOND) == 2, "iron " + has(m, Items.IRON_INGOT));
        is(m.findAll().stream().anyMatch(f -> f.item().is(Items.IRON_INGOT) && f.crates() == 2), "iron should be in 2 crates");
        m.takeFound(p, new ItemStack(Items.IRON_INGOT), CrateMenu.FOUND_STACK); is(m.getCarried().getCount() == 64 && has(m, Items.IRON_INGOT) == 50, "a stack should come from both crates: " + m.getCarried());
        m.takeFound(p, ItemStack.EMPTY, CrateMenu.FOUND_PUT); is(m.getCarried().isEmpty() && has(m, Items.IRON_INGOT) == 114, "putting it back: " + has(m, Items.IRON_INGOT));
        m.takeFound(p, new ItemStack(Items.IRON_INGOT), CrateMenu.FOUND_HALF); is(m.getCarried().getCount() == 32, "half a stack: " + m.getCarried()); m.takeFound(p, ItemStack.EMPTY, CrateMenu.FOUND_PUT);
        m.takeFound(p, new ItemStack(Items.DIAMOND), CrateMenu.FOUND_TO_INVENTORY); is(p.getInventory().countItem(Items.DIAMOND) == 2 && has(m, Items.DIAMOND) == 0, "diamonds to the inventory");
        m.takeFound(p, new ItemStack(Items.EMERALD), CrateMenu.FOUND_STACK); is(m.getCarried().isEmpty(), "took something that isn't there");
        for (int i = 0; i < 36; i++) if (p.getInventory().getItem(i).isEmpty()) p.getInventory().setItem(i, new ItemStack(Items.DIRT, 64));
        m.takeFound(p, new ItemStack(Items.IRON_INGOT), CrateMenu.FOUND_TO_INVENTORY); is(has(m, Items.IRON_INGOT) == 114, "with a full inventory nothing should move: " + has(m, Items.IRON_INGOT));
        is(wood.container().getItem(0).getCount() == 5 && far.container().getItem(0).getCount() == 7, "other crates were touched"); h.succeed();
    }
}
