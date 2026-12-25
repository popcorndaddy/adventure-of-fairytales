package com.aof.mysticalbees.still;

import com.aof.mysticalbees.still.TonicRules.Tonic;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** A thrown splash tonic: breaks like a splash potion; world tonics act on the crops or hive it lands on. */
public class ThrownTonic extends ThrowableItemProjectile {
    public ThrownTonic(EntityType<? extends ThrownTonic> type, Level level) { super(type, level); }
    public ThrownTonic(Level level, LivingEntity owner) { super(Still.THROWN_TONIC.get(), owner, level); }

    @Override protected Item getDefaultItem() { return Still.SPLASH_TONIC.get(); }
    @Override protected float getGravity() { return 0.05F; }

    @Override protected void onHit(HitResult hit) {
        super.onHit(hit);
        if (!(level() instanceof ServerLevel sl)) return;
        Tonic t = TonicItem.tonic(getItem());
        if (t != null) {
            BlockPos at = hit instanceof BlockHitResult b ? b.getBlockPos() : blockPosition();
            TonicEffects.splash(sl, t, hit.getLocation(), at, getOwner());
            // the vanilla splash: glass breaking and a burst in the tonic's colour
            sl.levelEvent(2002, blockPosition(), t.colour);
        }
        discard();
    }
}
