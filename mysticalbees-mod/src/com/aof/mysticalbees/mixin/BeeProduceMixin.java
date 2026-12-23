package com.aof.mysticalbees.mixin;

import com.aof.mysticalbees.combos.Combos;
import cy.jdkdigital.productivebees.util.BeeHelper;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * Productive Bees works out what a bee brings home from its recipe alone (BeeHelper.getBeeProduce, keyed by the bee's
 * id, with no hook), so a rare combination's extra item (combos/Combos) is added to that list here.
 */
@Mixin(value = BeeHelper.class, remap = false)
public abstract class BeeProduceMixin {
    @Inject(method = "getBeeProduce", at = @At("RETURN"), cancellable = true, remap = false)
    private static void mysticalbees$combos(Level level, Bee bee, boolean combBlock, double modifier, CallbackInfoReturnable<List<ItemStack>> cir) {
        try {
            List<ItemStack> extra = Combos.extras(level, bee);
            if (extra.isEmpty()) return;
            List<ItemStack> out = new ArrayList<>(cir.getReturnValue());
            out.addAll(extra);
            cir.setReturnValue(out);
        } catch (Throwable t) {
            com.aof.mysticalbees.MysticalBees.LOG.error("Rare combination produce failed", t);
        }
    }
}
