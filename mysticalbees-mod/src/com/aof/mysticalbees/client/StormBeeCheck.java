package com.aof.mysticalbees.client;

import net.minecraft.world.entity.animal.Bee;
import net.minecraftforge.fml.ModList;

/** Reads a Productive Bees bee's type on the client without hard-loading Productive Bees classes elsewhere. */
final class StormBeeCheck {
    private static Boolean pb;
    static String type(Bee bee) {
        if (pb == null) pb = ModList.get().isLoaded("productivebees");
        if (!pb) return null;
        return bee instanceof cy.jdkdigital.productivebees.common.entity.bee.ProductiveBee p ? p.getBeeType() : null;
    }
    private StormBeeCheck() {}
}
