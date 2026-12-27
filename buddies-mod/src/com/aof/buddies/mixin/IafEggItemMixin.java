package com.aof.buddies.mixin;

import com.aof.buddies.compat.iaf.DragonSkins;
import com.github.alexthe666.iceandfire.entity.EntityDragonEgg;
import com.github.alexthe666.iceandfire.item.ItemDragonEgg;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Placing a skinned egg item puts the skin back on the egg. */
@Mixin(value = ItemDragonEgg.class, remap = false)
public abstract class IafEggItemMixin {
    @Redirect(method = "m_6225_", at = @At(value = "INVOKE", target = "Lcom/github/alexthe666/iceandfire/entity/EntityDragonEgg;onPlayerPlace(Lnet/minecraft/world/entity/player/Player;)V"), remap = false, require = 0)
    private void aofbuddies$place(EntityDragonEgg egg, Player p, UseOnContext c) {
        var tag = c.getItemInHand().getTag();
        if (tag != null && tag.contains(DragonSkins.TAG)) egg.getPersistentData().putString(DragonSkins.TAG, tag.getString(DragonSkins.TAG));
        egg.onPlayerPlace(p);
    }
}
