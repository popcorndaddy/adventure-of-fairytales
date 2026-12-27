package com.aof.buddies.mixin;

import com.aof.buddies.compat.dragons.DragonConfig;
import com.aof.buddies.compat.dragons.DragonTeamwork;
import net.magister.bookofdragons.entity.base.dragon.DragonBase;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Teammates can use their own Rattlestaff on the team's dragons (owner, 19 Dec 21:32 and 22:45): the staff's three
 *  "is this your dragon?" checks (aiming, binding, and who hears an order) also accept the owner's teammates. */
@Mixin(targets = "net.magister.bookofdragons.item.custom.RattlestaffItem", remap = false)
public abstract class RattlestaffTeamMixin {
    private static final String OWNED_BY =
            "Lnet/magister/bookofdragons/entity/base/dragon/DragonBase;m_21830_(Lnet/minecraft/world/entity/LivingEntity;)Z";

    @Redirect(method = {"getTarget", "handleDragonBinding"}, remap = false, require = 0,
            at = @At(value = "INVOKE", target = OWNED_BY, remap = false))
    private boolean aof$teamOwns(DragonBase dragon, LivingEntity who) {
        return aof$ownedOrTeam(dragon, who);
    }

    @Redirect(method = "lambda$getDragonsToCommand$1", remap = false, require = 0,
            at = @At(value = "INVOKE", target = OWNED_BY, remap = false))
    private static boolean aof$teamHears(DragonBase dragon, LivingEntity who) {
        return aof$ownedOrTeam(dragon, who);
    }

    private static boolean aof$ownedOrTeam(DragonBase dragon, LivingEntity who) {
        if (dragon.isOwnedBy(who)) return true;
        return DragonConfig.teamCommand() && who instanceof Player p && DragonTeamwork.teamCommands(dragon, p);
    }
}
