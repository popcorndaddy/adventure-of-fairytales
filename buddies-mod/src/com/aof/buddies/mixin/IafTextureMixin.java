package com.aof.buddies.mixin;

import com.aof.buddies.compat.iaf.DragonSkins;
import com.aof.buddies.compat.iaf.IafSkins;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.enums.EnumDragonTextures;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A dragon with a rare skin is drawn with it (body, sleeping and eyes); skeletons and dead dragons stay Ice and Fire's own. */
@Mixin(value = EnumDragonTextures.class, remap = false)
public abstract class IafTextureMixin {
    @Inject(method = "getTextureFromDragon", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private static void aofbuddies$body(EntityDragonBase d, CallbackInfoReturnable<ResourceLocation> cir) {
        if (d instanceof com.aof.buddies.compat.iaf.dragon.NewDragon && !d.isModelDead()) { cir.setReturnValue(com.aof.buddies.compat.iaf.dragon.client.NewDragonsClient.body(d)); return; }
        DragonSkins.Skin s = DragonSkins.byId(IafSkins.skin(d));
        if (s == null || d.isModelDead()) return;
        cir.setReturnValue(s.body(Math.max(1, Math.min(5, d.getDragonStage())), d.isSleeping() || d.isBlinking()));
    }
    @Inject(method = "getEyeTextureFromDragon", at = @At("RETURN"), cancellable = true, remap = false, require = 0)
    private static void aofbuddies$eyes(EntityDragonBase d, CallbackInfoReturnable<ResourceLocation> cir) {
        if (d instanceof com.aof.buddies.compat.iaf.dragon.NewDragon) { if (!d.isModelDead()) cir.setReturnValue(com.aof.buddies.compat.iaf.dragon.client.NewDragonsClient.eyes(d)); return; }   // our types' own eyes
        DragonSkins.Skin s = DragonSkins.byId(IafSkins.skin(d));
        if (s == null || d.isModelDead() || cir.getReturnValue() == null) return;
        cir.setReturnValue(s.eyes(Math.max(1, Math.min(5, d.getDragonStage()))));
    }
}
