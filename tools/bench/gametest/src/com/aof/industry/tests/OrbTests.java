package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.runecore.ScryingOrbItem;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** Chapter 15: the Scrying Orb remembers its Core and attunement keeps the link (the old sneak-use that sent your inventory was
 *  cut in the walkthrough, 23 Dec). */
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
}
