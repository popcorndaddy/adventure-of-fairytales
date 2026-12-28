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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What each tonic does, drunk or thrown, and the effects only tonics give. */
public final class TonicEffects {
    /** The effects a player tonic gives for {@code ticks}: its potion and its extra (none for world tonics or Mana). */
    public static java.util.List<MobEffectInstance> effects(Tonic t, int ticks) {
        java.util.List<MobEffectInstance> l = new java.util.ArrayList<>();
        switch (t) {
            case STORM -> { l.add(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ticks, 1)); l.add(new MobEffectInstance(Still.GALE.get(), ticks, 0)); }
            case EMBER -> { l.add(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, ticks, 0)); l.add(new MobEffectInstance(Still.KINDLING.get(), ticks, 0)); }
            case FROST -> { l.add(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, ticks, 0)); l.add(new MobEffectInstance(Still.FROST_WARD.get(), ticks, 0)); }
            case VERDANT -> { l.add(new MobEffectInstance(MobEffects.REGENERATION, ticks, 1)); l.add(new MobEffectInstance(Still.SHARED_BLOOM.get(), ticks, 0)); }
            case ECHO -> { l.add(new MobEffectInstance(MobEffects.NIGHT_VISION, ticks, 0)); l.add(new MobEffectInstance(Still.ECHO_SENSE.get(), ticks, 0)); }
            case ANCIENT -> l.add(new MobEffectInstance(MobEffects.LUCK, ticks, 1));
            case GROVE -> { l.add(new MobEffectInstance(MobEffects.DIG_SPEED, ticks, 0)); l.add(new MobEffectInstance(Still.STEADFAST.get(), ticks, 0)); }
            case WRAITH -> l.add(new MobEffectInstance(Still.HAUNTING.get(), ticks, 0));
            default -> {
                if (t.dragon() != null) l.add(new MobEffectInstance(Still.DRAGONWARDS.get(t.dragon()).get(), ticks, 0));
            }
        }
        return l;
    }

    /** Drunk (or splashed on someone, for {@code ticks} scaled by distance). */
    public static void drink(Tonic t, LivingEntity who, int ticks) {
        if (ticks <= 0) return;
        for (MobEffectInstance e : effects(t, ticks)) who.addEffect(e);
        if (t == Tonic.MANA && who instanceof ServerPlayer sp && net.minecraftforge.fml.ModList.get().isLoaded("irons_spellbooks"))
            com.aof.mysticalbees.compat.irons.IronsSpells.addMana(sp, TonicRules.MANA);
    }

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

    /** An effect whose work is done elsewhere (TonicExtras, or the client for Echo Sense). */
    public static class Plain extends MobEffect {
        public Plain(int colour) { super(MobEffectCategory.BENEFICIAL, colour); }
    }

    /** Steadfast (Grove tonic): nothing knocks you back. */
    public static class Steadfast extends MobEffect {
        public Steadfast() {
            super(MobEffectCategory.BENEFICIAL, 0x8FCF55);
            addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, "5b0e8c2a-7d1f-4c39-9a2e-6f1b3c4d5e71", 1.0,
                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADDITION);
        }
    }

    private TonicEffects() {}
}
