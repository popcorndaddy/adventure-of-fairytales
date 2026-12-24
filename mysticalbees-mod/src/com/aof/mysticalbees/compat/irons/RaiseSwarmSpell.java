package com.aof.mysticalbees.compat.irons;

import com.aof.mysticalbees.combos.GhostBee;
import com.aof.mysticalbees.species.MBEntities;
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
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

/**
 * Raise Swarm (blood school; batch 3, the start of the necromancy path): calls up ghost bees round the caster that
 * sting what they fight for 15 seconds. Level 1 raises 3, each level one more (7 at level 5). The sting's damage is the
 * spell's power, 2 to start, so blood spell power makes it stronger. Cooldown 30 seconds.
 */
@AutoSpellConfig
public class RaiseSwarmSpell extends AbstractSpell {
    private final ResourceLocation spellId = new ResourceLocation("mysticalbees", "raise_swarm");
    private final DefaultConfig defaultConfig = new DefaultConfig()
            .setMinRarity(SpellRarity.UNCOMMON)
            .setSchoolResource(SchoolRegistry.BLOOD_RESOURCE)
            .setMaxLevel(5)
            .setCooldownSeconds(30)
            .build();

    public RaiseSwarmSpell() {
        this.manaCostPerLevel = 10;
        this.baseSpellPower = 2;
        this.spellPowerPerLevel = 0;
        this.castTime = 20;
        this.baseManaCost = 40;
    }

    /** How many ghost bees a cast of this level raises. */
    public static int bees(int spellLevel) { return spellLevel + 2; }

    @Override
    public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(Component.translatable("ui.irons_spellbooks.summon_count", bees(spellLevel)),
                Component.translatable("ui.irons_spellbooks.damage", String.format("%.1f", getSpellPower(spellLevel, caster))),
                Component.translatable("ui.irons_spellbooks.effect_length", "15s"));
    }

    @Override
    public CastType getCastType() { return CastType.LONG; }

    @Override
    public DefaultConfig getDefaultConfig() { return defaultConfig; }

    @Override
    public ResourceLocation getSpellResource() { return spellId; }

    @Override
    public Optional<SoundEvent> getCastStartSound() { return Optional.of(SoundEvents.BEE_LOOP_AGGRESSIVE); }

    @Override
    public Optional<SoundEvent> getCastFinishSound() { return Optional.of(SoundEvents.SOUL_ESCAPE); }

    /** Iron's plays spell sounds at volume 2; the angry buzz is loud at that level (owner, 24 Dec), so this spell plays softer. */
    public static final float SOUND_VOLUME = 0.5F;

    @Override
    public void playSound(Optional<SoundEvent> sound, Entity entity) {
        sound.ifPresent(s -> entity.playSound(s, SOUND_VOLUME, 0.9F + entity.level().random.nextFloat() * 0.2F));
    }

    @Override
    public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource source, MagicData data) {
        if (level instanceof ServerLevel sl) {
            int n = bees(spellLevel);
            float damage = getSpellPower(spellLevel, caster);
            for (int i = 0; i < n; i++) {
                GhostBee bee = MBEntities.GHOST_BEE.get().create(sl);
                if (bee == null) continue;
                double a = Math.PI * 2 * i / n + caster.getYRot() * Math.PI / 180;
                bee.moveTo(caster.getX() + Math.cos(a) * 1.5, caster.getY() + 1.2 + sl.getRandom().nextDouble() * 0.6,
                        caster.getZ() + Math.sin(a) * 1.5, caster.getYRot(), 0);
                bee.setup(caster, damage);
                sl.addFreshEntity(bee);
                sl.sendParticles(ParticleTypes.SOUL, bee.getX(), bee.getY(), bee.getZ(), 5, 0.15, 0.15, 0.15, 0.03);
            }
        }
        super.onCast(level, spellLevel, caster, source, data);
    }
}
