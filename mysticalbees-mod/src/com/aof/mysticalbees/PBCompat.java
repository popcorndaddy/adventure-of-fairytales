package com.aof.mysticalbees;

import cy.jdkdigital.productivebees.common.entity.bee.ProductiveBee;
import net.minecraft.world.entity.animal.Bee;

/** Only loaded when Productive Bees is present. */
final class PBCompat {
    static String type(Bee bee) {
        if (bee instanceof ProductiveBee pb) {
            String t = pb.getBeeType();
            return t == null || t.isEmpty() ? null : t;
        }
        return null;
    }
    private PBCompat() {}
}
