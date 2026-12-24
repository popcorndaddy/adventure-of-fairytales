package com.aof.mysticalbees.still;

import com.aof.mysticalbees.MBConfig;
import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.Pollination;
import com.aof.mysticalbees.garden.GardenData;
import com.aof.mysticalbees.still.TonicRules.Tonic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.VanillaGameEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** What each tonic does, drunk or thrown, and the two effects only tonics give. */
public final class TonicEffects {
    /** Drunk (or splashed on someone, for {@code ticks} scaled by distance). */
    public static void drink(Tonic t, LivingEntity who, int ticks) {
        if (ticks <= 0) return;
        switch (t) {
            case STORM -> { give(who, MobEffects.MOVEMENT_SPEED, ticks, 1); give(who, MobEffects.DIG_SPEED, ticks, 0); }
            case EMBER -> { give(who, MobEffects.FIRE_RESISTANCE, ticks, 0); give(who, MobEffects.DAMAGE_BOOST, ticks, 0); }
            case FROST -> { give(who, MobEffects.DAMAGE_RESISTANCE, ticks, 0); give(who, Still.FROST_WARD.get(), ticks, 0); }
            case VERDANT -> give(who, MobEffects.REGENERATION, ticks, 1);
            case ECHO -> { give(who, MobEffects.NIGHT_VISION, ticks, 0); give(who, Still.HUSH.get(), ticks, 0); }
            case ANCIENT -> give(who, MobEffects.LUCK, ticks, 1);
            case MANA -> {
                if (who instanceof ServerPlayer sp && net.minecraftforge.fml.ModList.get().isLoaded("irons_spellbooks"))
                    com.aof.mysticalbees.compat.irons.IronsSpells.addMana(sp, TonicRules.MANA);
            }
            default -> {}
        }
    }

    private static void give(LivingEntity who, MobEffect e, int ticks, int amp) { who.addEffect(new MobEffectInstance(e, ticks, amp)); }

    /** A thrown tonic breaking at {@code at}: world tonics act on crops or the hive it hit, the rest on everyone nearby. */
    public static void splash(ServerLevel level, Tonic t, Vec3 where, BlockPos at, Entity thrower) {
        long now = level.getGameTime();
        switch (t) {
            case GROWTH -> {
                GardenData garden = GardenData.get(level);
                int r = TonicRules.GROWTH_RADIUS;
                for (BlockPos p : BlockPos.betweenClosed(at.offset(-r, -1, -r), at.offset(r, 2, r))) {
                    if (!Pollination.tendable(level.getBlockState(p))) continue;
                    garden.keepThriving(p.immutable(), now, now + MBConfig.THRIVE_TICKS.get());
                    level.sendParticles(MysticalBees.THRIVE_GLINT.get(), p.getX() + 0.5, p.getY() + 0.6, p.getZ() + 0.5, 6, 0.3, 0.25, 0.3, 0.0);
                }
            }
            case HIVE, CALM -> {
                BlockPos hive = TonicMarks.hiveNear(level, at);
                if (hive != null) {
                    TonicMarks.get(level).mark(hive, t == Tonic.HIVE ? TonicMarks.Kind.HIVE : TonicMarks.Kind.CALM,
                            now + (t == Tonic.HIVE ? TonicRules.HIVE_TICKS : TonicRules.CALM_TICKS));
                    level.sendParticles(ParticleTypes.WAX_ON, hive.getX() + 0.5, hive.getY() + 0.8, hive.getZ() + 0.5, 12, 0.4, 0.3, 0.4, 0.0);
                }
            }
            default -> {
                double r = TonicRules.SPLASH_RADIUS;
                for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(where, where).inflate(r, 2, r))) {
                    double d = Math.sqrt(e.distanceToSqr(where));
                    int ticks = t == Tonic.MANA ? 1 : TonicRules.splashTicks(t.seconds * 20, d);
                    if (d < r) drink(t, e, ticks);
                }
            }
        }
    }

    /** Frost Ward (Frost tonic): no freezing, even in powder snow. */
    public static class FrostWard extends MobEffect {
        public FrostWard() { super(MobEffectCategory.BENEFICIAL, 0x9FE3F5); }
        @Override public void applyEffectTick(LivingEntity e, int amp) { if (e.getTicksFrozen() > 0) e.setTicksFrozen(0); }
        @Override public boolean isDurationEffectTick(int duration, int amp) { return true; }
    }

    /** Hush (Echo tonic): your steps and landings make no vibration, so sculk sensors and the Warden don't hear them. */
    public static class Hush extends MobEffect {
        public Hush() { super(MobEffectCategory.BENEFICIAL, 0x2A6F78); }
    }

    @SubscribeEvent
    public static void quietSteps(VanillaGameEvent e) {
        if (e.getCause() instanceof LivingEntity le && le.hasEffect(Still.HUSH.get())
                && (e.getVanillaEvent() == GameEvent.STEP || e.getVanillaEvent() == GameEvent.HIT_GROUND
                || e.getVanillaEvent() == GameEvent.SWIM || e.getVanillaEvent() == GameEvent.SPLASH))
            e.setCanceled(true);
    }

    private TonicEffects() {}
}
