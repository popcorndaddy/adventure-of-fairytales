package com.aof.mysticalbees.compat.irons;

import com.aof.mysticalbees.species.MBEntities;
import com.aof.mysticalbees.spells.Stinger;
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
 * Stinger Volley (nature school, batch 8): fires a fan of stingers where you look, 3 plus one a level, each hitting for
 * the spell's power and poisoning for 3 seconds. Cooldown 8 seconds.
 */
@AutoSpellConfig
public class StingerVolleySpell extends AbstractSpell {
    private final ResourceLocation spellId = new ResourceLocation("mysticalbees", "stinger_volley");
    private final DefaultConfig defaultConfig = new DefaultConfig().setMinRarity(SpellRarity.COMMON)
            .setSchoolResource(SchoolRegistry.NATURE_RESOURCE).setMaxLevel(6).setCooldownSeconds(8).build();
    /** Degrees between neighbouring stingers in the fan, and their speed (an arrow from a full bow is 3). */
    public static final float SPREAD = 6f, SPEED = 2.4f;

    public StingerVolleySpell() { manaCostPerLevel = 4; baseSpellPower = 3; spellPowerPerLevel = 1; castTime = 0; baseManaCost = 20; }

    public static int count(int level) { return 2 + level; }

    @Override public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(Component.translatable("ui.irons_spellbooks.projectile_count", count(spellLevel)),
                Component.translatable("ui.irons_spellbooks.damage", String.format("%.1f", getSpellPower(spellLevel, caster))));
    }
    @Override public CastType getCastType() { return CastType.INSTANT; }
    @Override public DefaultConfig getDefaultConfig() { return defaultConfig; }
    @Override public ResourceLocation getSpellResource() { return spellId; }
    @Override public Optional<SoundEvent> getCastFinishSound() { return Optional.of(SoundEvents.BEE_STING); }

    @Override public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource source, MagicData data) {
        if (level instanceof ServerLevel sl) {
            int n = count(spellLevel);
            float dmg = getSpellPower(spellLevel, caster);
            for (int i = 0; i < n; i++) {
                Stinger s = new Stinger(MBEntities.STINGER.get(), caster, sl);
                float yaw = caster.getYRot() + (i - (n - 1) / 2f) * SPREAD;
                s.shootFromRotation(caster, caster.getXRot(), yaw, 0f, SPEED, 1f);
                s.setBaseDamage(dmg / SPEED);   // an arrow's damage is its base times its speed
                sl.addFreshEntity(s);
            }
        }
        super.onCast(level, spellLevel, caster, source, data);
    }
}
