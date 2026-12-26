package com.aof.mysticalbees.verdant;

import com.aof.mysticalbees.storm.StormAbilities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The Rootwood Staff's Grove: a 4-block circle of drifting petals for 8 seconds. Once a second players inside get
 *  Regeneration II and hostile mobs inside are rooted. Never places blocks, and isn't saved. */
public class BloomGrove extends Entity {
    private int age;

    public BloomGrove(EntityType<? extends BloomGrove> type, Level level) { super(type, level); noPhysics = true; }

    public static BloomGrove plant(ServerLevel level, Vec3 at, Entity by) {
        BloomGrove g = Verdant.GROVE.get().create(level);
        if (g == null) return null;
        g.setPos(at.x, at.y, at.z);
        level.addFreshEntity(g);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, at.x, at.y + 0.3, at.z, 24, 1.5, 0.2, 1.5, 0.02);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.AZALEA_PLACE, SoundSource.PLAYERS, 1.0f, 0.9f);
        level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8f, 1.4f);
        return g;
    }

    @Override protected void defineSynchedData() {}

    @Override public void tick() {
        super.tick();
        age++;
        double r = VerdantRules.GROVE_RADIUS;
        if (level().isClientSide) {
            for (int i = 0; i < 2; i++) {
                double a = random.nextDouble() * Math.PI * 2, d = Math.sqrt(random.nextDouble()) * r;
                level().addParticle(ParticleTypes.CHERRY_LEAVES, getX() + Math.cos(a) * d, getY() + 1.6 + random.nextDouble() * 0.6, getZ() + Math.sin(a) * d, 0, -0.02, 0);
            }
            if (age % 4 == 0) {
                double a = age * 0.2;
                level().addParticle(ParticleTypes.COMPOSTER, getX() + Math.cos(a) * r, getY() + 0.1, getZ() + Math.sin(a) * r, 0, 0, 0);
            }
            return;
        }
        if (age >= VerdantRules.GROVE_TICKS) { discard(); return; }
        if (age % 20 == 1) pulse();
    }

    /** Once a second: heal the players inside, root the hostiles inside. Public for the self-test. */
    public int pulse() {
        double r = VerdantRules.GROVE_RADIUS;
        AABB box = new AABB(getX() - r, getY() - 1, getZ() - r, getX() + r, getY() + 3, getZ() + r);
        int n = 0;
        for (LivingEntity m : level().getEntitiesOfClass(LivingEntity.class, box)) {
            if (m.position().distanceToSqr(getX(), m.getY(), getZ()) > r * r) continue;
            if (m instanceof Player p) { p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 1, true, true)); n++; }
            else if (StormAbilities.validTarget(m) && VerdantAbilities.root(m)) n++;
        }
        return n;
    }

    @Override public boolean isPickable() { return false; }
    @Override public boolean shouldBeSaved() { return false; }
    @Override protected void readAdditionalSaveData(CompoundTag t) {}
    @Override protected void addAdditionalSaveData(CompoundTag t) {}
    @Override public net.minecraft.network.protocol.Packet<net.minecraft.network.protocol.game.ClientGamePacketListener> getAddEntityPacket() {
        return net.minecraftforge.network.NetworkHooks.getEntitySpawningPacket(this);
    }
}
