package com.aof.mysticalbees.compat.irons;

import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Our Iron's Spells spells, added to Iron's own spell registry. Only touched when Iron's Spells is installed
 * (MysticalBees checks first), so the mod still loads without it. More will come with the necromancy set (phase 5).
 */
public final class IronsSpells {
    private static final DeferredRegister<AbstractSpell> SPELLS = DeferredRegister.create(SpellRegistry.SPELL_REGISTRY_KEY, "mysticalbees");
    public static final RegistryObject<AbstractSpell> RAISE_SWARM = SPELLS.register("raise_swarm", RaiseSwarmSpell::new);
    /** Rework batch 8's three nature spells (walkthrough stop 10). */
    public static final RegistryObject<AbstractSpell> HONEY_TRAP = SPELLS.register("honey_trap", HoneyTrapSpell::new);
    public static final RegistryObject<AbstractSpell> POLLEN_BURST = SPELLS.register("pollen_burst", PollenBurstSpell::new);
    public static final RegistryObject<AbstractSpell> STINGER_VOLLEY = SPELLS.register("stinger_volley", StingerVolleySpell::new);
    /** Our spells whose scrolls Beekeepers trade for Field Notes and bee loot can hold. */
    public static final java.util.List<RegistryObject<AbstractSpell>> BEE_SPELLS = java.util.List.of(HONEY_TRAP, POLLEN_BURST, STINGER_VOLLEY);

    public static void register(IEventBus bus) {
        SPELLS.register(bus);
    }

    private IronsSpells() {}

    /** A level 1 scroll of one of our bee spells (for trades and loot). */
    public static net.minecraft.world.item.ItemStack scroll(int which, int level) {
        var item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("irons_spellbooks", "scroll"));
        if (item == null || item == net.minecraft.world.item.Items.AIR) return net.minecraft.world.item.ItemStack.EMPTY;
        var stack = new net.minecraft.world.item.ItemStack(item);
        io.redspace.ironsspellbooks.api.spells.ISpellContainer.createScrollContainer(BEE_SPELLS.get(Math.floorMod(which, BEE_SPELLS.size())).get(), level, stack);
        return stack;
    }

    /** The Mana tonic: tops up Iron's mana, capped at the player's maximum, and tells their screen. */
    public static void addMana(net.minecraft.server.level.ServerPlayer p, float amount) {
        var data = io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p);
        float max = (float) p.getAttributeValue(io.redspace.ironsspellbooks.api.registry.AttributeRegistry.MAX_MANA.get());
        data.setMana(Math.min(max, data.getMana() + amount));
        io.redspace.ironsspellbooks.setup.Messages.sendToPlayer(new io.redspace.ironsspellbooks.network.SyncManaPacket(data), p);
    }
}
