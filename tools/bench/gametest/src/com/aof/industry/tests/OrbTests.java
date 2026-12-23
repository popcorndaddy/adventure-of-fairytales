package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.runecore.ScryingOrbItem;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Chapter 15: the Scrying Orb remembers its Core, attunement keeps the link, and sneak-use sends the main inventory but
 *  leaves the hotbar and the orb itself. */
public final class OrbTests {
    private OrbTests() {}
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }

    @InGame(ticks = 20)
    public static void attuningKeepsTheLink(GameTestHelper h) {
        ItemStack orb = new ItemStack(Registry.SCRYING_ORB.get());
        is(ScryingOrbItem.link(orb) == null && !ScryingOrbItem.attuned(orb), "a new orb is unlinked and one-world");
        CompoundTag c = new CompoundTag(); c.putString("Dim", "minecraft:overworld"); c.putLong("Pos", new BlockPos(10, 64, -5).asLong());
        orb.getOrCreateTag().put("Core", c);
        ItemStack made = new ItemStack(Registry.SCRYING_ORB.get()); made.setTag(orb.getTag().copy()); ScryingOrbItem.attune(made);
        var at = ScryingOrbItem.link(made);
        is(at != null && at.pos().equals(new BlockPos(10, 64, -5)) && ScryingOrbItem.attuned(made), "the attuned orb keeps its Core: " + at);
        h.succeed();
    }

    @InGame(ticks = 40)
    public static void itSendsTheMainInventoryOnly(GameTestHelper h) {
        var core = CoreTests.build(h, true); core.awaken();
        var p = h.makeMockPlayer(); var inv = p.getInventory();
        inv.setItem(0, new ItemStack(Items.DIAMOND_SWORD));                    // hotbar stays
        inv.setItem(9, new ItemStack(Items.COBBLESTONE, 64));
        inv.setItem(20, new ItemStack(Items.IRON_INGOT, 12));
        inv.setItem(21, new ItemStack(Registry.SCRYING_ORB.get()));           // the orb stays
        int sent = ScryingOrbItem.send(inv, core);
        is(sent == 76, "76 items went: " + sent);
        is(inv.getItem(9).isEmpty() && inv.getItem(20).isEmpty(), "the main inventory emptied");
        is(!inv.getItem(0).isEmpty() && !inv.getItem(21).isEmpty(), "the hotbar and the orb stayed");
        is(core.store().extract(new ItemStack(Items.IRON_INGOT), 64, false).getCount() == 12, "the Core holds the iron");
        h.succeed();
    }
}
