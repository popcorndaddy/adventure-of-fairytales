package com.aof.industry.compat;

import com.aof.industry.resonance.ResonancePhialItem;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;

/**
 * Iron's Spells support, loaded only when it's installed: a full Resonance Phial gives back a share of your mana. It stops just
 * short of full so Iron's own regeneration keeps running and sends the new amount to your screen.
 */
public final class IronsCompat {
    private IronsCompat() {}

    public static void init() {
        ResonancePhialItem.restoreMana = (p, share) -> {
            MagicData data = MagicData.getPlayerMagicData(p);
            double max = p.getAttributeValue(AttributeRegistry.MAX_MANA.get());
            if (data.getMana() >= max - 1) return false;
            data.setMana((float) Math.min(max - 1, data.getMana() + max * share));
            return true;
        };
        ResonancePhialItem.manaLink = true;
    }
}
