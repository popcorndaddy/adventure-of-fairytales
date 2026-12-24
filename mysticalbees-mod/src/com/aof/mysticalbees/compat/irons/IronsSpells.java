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

    public static void register(IEventBus bus) {
        SPELLS.register(bus);
    }

    private IronsSpells() {}

    /** The Mana tonic: tops up Iron's mana, capped at the player's maximum, and tells their screen. */
    public static void addMana(net.minecraft.server.level.ServerPlayer p, float amount) {
        var data = io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(p);
        float max = (float) p.getAttributeValue(io.redspace.ironsspellbooks.api.registry.AttributeRegistry.MAX_MANA.get());
        data.setMana(Math.min(max, data.getMana() + amount));
        io.redspace.ironsspellbooks.setup.Messages.sendToPlayer(new io.redspace.ironsspellbooks.network.ClientboundSyncMana(data), p);
    }
}
