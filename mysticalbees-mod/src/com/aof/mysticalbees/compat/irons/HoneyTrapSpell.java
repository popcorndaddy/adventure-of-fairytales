package com.aof.mysticalbees.compat.irons;

import com.aof.mysticalbees.species.MBEntities;
import com.aof.mysticalbees.spells.HoneyTrap;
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
 * Honey Trap (nature school, batch 8): throws a pool of sticky honey where you look, up to 24 blocks away. Enemies in
 * it are held (Slowness IV, no jumping) while it lasts: 6 seconds plus 1 a level, 2.5 blocks across plus half a block a
 * level. Cooldown 20 seconds.
 */
@AutoSpellConfig
public class HoneyTrapSpell extends AbstractSpell {
    private final ResourceLocation spellId = new ResourceLocation("mysticalbees", "honey_trap");
    private final DefaultConfig defaultConfig = new DefaultConfig().setMinRarity(SpellRarity.COMMON)
            .setSchoolResource(SchoolRegistry.NATURE_RESOURCE).setMaxLevel(5).setCooldownSeconds(20).build();
    public static final double REACH = 24;

    public HoneyTrapSpell() { manaCostPerLevel = 5; baseSpellPower = 1; spellPowerPerLevel = 0; castTime = 0; baseManaCost = 30; }

    public static float radius(int level) { return 2f + 0.5f * level; }
    public static int seconds(int level) { return 5 + level; }

    @Override public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
        return List.of(Component.translatable("ui.irons_spellbooks.radius", String.format("%.1f", radius(spellLevel))),
                Component.translatable("ui.irons_spellbooks.effect_length", seconds(spellLevel) + "s"));
    }
    @Override public CastType getCastType() { return CastType.INSTANT; }
    @Override public DefaultConfig getDefaultConfig() { return defaultConfig; }
    @Override public ResourceLocation getSpellResource() { return spellId; }
    @Override public Optional<SoundEvent> getCastFinishSound() { return Optional.of(SoundEvents.HONEY_BLOCK_PLACE); }

    @Override public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource source, MagicData data) {
        if (level instanceof ServerLevel sl) {
            Vec3 eye = caster.getEyePosition(), end = eye.add(caster.getLookAngle().scale(REACH));
            var hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
            Vec3 at = hit.getLocation();
            // settle on the ground under where it lands, so it never hangs on a wall
            var below = level.clip(new ClipContext(at.add(0, 0.5, 0), at.add(0, -6, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
            at = below.getLocation();
            HoneyTrap trap = MBEntities.HONEY_TRAP.get().create(sl);
            if (trap != null) {
                trap.moveTo(at.x, at.y + 0.02, at.z);
                trap.setup(caster, radius(spellLevel), seconds(spellLevel) * 20);
                sl.addFreshEntity(trap);
                sl.sendParticles(ParticleTypes.FALLING_HONEY, at.x, at.y + 0.6, at.z, 14, 0.6, 0.2, 0.6, 0);
            }
        }
        super.onCast(level, spellLevel, caster, source, data);
    }
}
