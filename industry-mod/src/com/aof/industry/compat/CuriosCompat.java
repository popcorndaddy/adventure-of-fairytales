package com.aof.industry.compat;

import com.aof.industry.Registry;
import com.aof.industry.resonance.SpectaclesItem;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * Curios support, loaded only when Curios is installed: the Inspector's Spectacles count as worn in Curios's head slot too
 * (the slot and the item's place in it are data: data/aof_industry/curios and data/curios/tags/items/head.json).
 */
public final class CuriosCompat {
    private CuriosCompat() {}

    public static void init() {
        SpectaclesItem.inCurioSlot = p -> CuriosApi.getCuriosInventory(p)
                .map(h -> h.findFirstCurio(Registry.INSPECTORS_SPECTACLES.get()).isPresent()).orElse(false);
    }
}
