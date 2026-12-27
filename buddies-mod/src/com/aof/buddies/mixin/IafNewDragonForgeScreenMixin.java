package com.aof.buddies.mixin;

import com.aof.buddies.compat.iaf.dragon.DragonKind;
import com.github.alexthe666.iceandfire.client.gui.GuiDragonForge;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** The forge screen of our types: its own colours (textures/gui/dragonforge_dune.png), Ice and Fire's layout. */
@Mixin(value = GuiDragonForge.class, remap = false)
public abstract class IafNewDragonForgeScreenMixin {
    @Shadow @Final private int dragonType;

    // renderBg (m_7286_) draws the panel and the progress bar with GuiGraphics.blit (m_280218_)
    @ModifyArg(method = "m_7286_", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;m_280218_(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"), index = 0, remap = false, require = 0)
    private ResourceLocation aof$texture(ResourceLocation tex) {
        if (dragonType < 10) return tex;
        DragonKind k = DragonKind.byCode(dragonType);
        return k == null ? tex : new ResourceLocation("iceandfire", "textures/gui/dragonforge_" + k.id + ".png");
    }
}
