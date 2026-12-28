package com.aof.mysticalbees.compat.irons;

import com.aof.mysticalbees.species.MBEntities;
import com.aof.mysticalbees.spells.PollenWave;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.util.List;
import java.util.Optional;

/**
 * Pollen Burst (nature school, batch 8): a ring of golden pollen rolls out from you and heals you and every ally it
 * reaches (other players and tamed pets) by the spell's power, and clears their poison. 6 blocks, plus 1 a level.
 * Cooldown 25 seconds.
 */
@AutoSpellConfig
public class PollenBurstSpell extends AbstractSpell {
    private final ResourceLocation spellId = new ResourceLocation("mysticalbees", "pollen_burst");
    private final DefaultConfig defaultConfig = new DefaultConfig().setMinRarity(SpellRarity.UNCOMMON)
            .setSchoolResource(SchoolRegistry.NATURE_RESOURCE).setMaxLevel(5).setCooldownSeconds(25).build();

    public PollenBurstSpell() { manaCostPerLevel = 8; baseSpellPower = 4; spellPowerPerLevel = 1; castTime = 15; baseManaCost = 40; }

    public static float radius(int level) { return 5f + level; }

    @Override public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(Component.translatable("ui.irons_spellbooks.healing", String.format("%.1f", getSpellPower(spellLevel, caster))),
                Component.translatable("ui.irons_spellbooks.radius", String.format("%.0f", radius(spellLevel))));
    }
    @Override public CastType getCastType() { return CastType.LONG; }
    @Override public DefaultConfig getDefaultConfig() { return defaultConfig; }
    @Override public ResourceLocation getSpellResource() { return spellId; }
    @Override public Optional<SoundEvent> getCastStartSound() { return Optional.of(SoundEvents.BEE_POLLINATE); }
    @Override public Optional<SoundEvent> getCastFinishSound() { return Optional.of(SoundEvents.AMETHYST_BLOCK_RESONATE); }

    @Override public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource source, MagicData data) {
        if (level instanceof ServerLevel sl) {
            float r = radius(spellLevel), heal = getSpellPower(spellLevel, caster);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(caster.blockPosition()).inflate(r))) {
                boolean ally = e == caster || e instanceof Player || (e instanceof TamableAnimal t && t.isTame());
                if (!ally || e.distanceToSqr(caster) > r * r) continue;
                e.heal(heal);
                e.removeEffect(MobEffects.POISON);
                sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, e.getX(), e.getY() + e.getBbHeight() * 0.6, e.getZ(), 5, 0.3, 0.3, 0.3, 0);
            }
            PollenWave w = MBEntities.POLLEN_WAVE.get().create(sl);
            if (w != null) { w.moveTo(caster.getX(), caster.getY(), caster.getZ()); w.setup(r); sl.addFreshEntity(w); }
        }
        super.onCast(level, spellLevel, caster, source, data);
    }
}
