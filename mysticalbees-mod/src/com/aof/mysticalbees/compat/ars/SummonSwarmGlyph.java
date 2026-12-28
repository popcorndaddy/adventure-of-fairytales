package com.aof.mysticalbees.compat.ars;

import com.aof.mysticalbees.combos.GhostBee;
import com.hollingsworth.arsnouveau.api.spell.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.common.ForgeConfigSpec;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.Set;

/**
 * Summon Swarm (an Ars Nouveau conjuration glyph, rework batch 8): calls up three conjured bees of golden light that
 * sting what you fight, the way Ars's wolves and vexes fight for you. They last 30 seconds (Extend Time adds 10 each),
 * and each Amplify adds a bee and a point of sting damage. Like Ars's other summons it leaves you with Summoning
 * Sickness until they're gone. They are the same summoned bees as Iron's Raise Swarm, drawn as living gold, not ghosts.
 */
public class SummonSwarmGlyph extends AbstractEffect {
    public static final SummonSwarmGlyph INSTANCE = new SummonSwarmGlyph();
    public static final int BEES = 3;
    public static final float STING = 2f;

    private SummonSwarmGlyph() { super(new ResourceLocation("mysticalbees", "glyph_summon_swarm"), "Summon Swarm"); }

    @Override
    public void onResolve(HitResult hit, Level world, @Nullable LivingEntity shooter, SpellStats stats, SpellContext ctx, SpellResolver resolver) {
        if (shooter == null || !canSummon(shooter) || !(world instanceof ServerLevel sl)) return;
        int ticks = (int) (20 * (GENERIC_INT.get() + EXTEND_TIME.get() * stats.getDurationMultiplier()));
        if (ticks <= 0) return;
        int amp = (int) Math.max(0, stats.getAmpMultiplier());
        GhostBee.summon(sl, shooter, BEES + amp, STING + amp, ticks, true);
        applySummoningSickness(shooter, ticks);
    }

    @Override public void buildConfig(ForgeConfigSpec.Builder b) {
        super.buildConfig(b);
        addGenericInt(b, 30, "Base duration in seconds", "duration");
        addExtendTimeConfig(b, 10);
    }
    @Override public int getDefaultManaCost() { return 80; }
    @NotNull @Override public Set<AbstractAugment> getCompatibleAugments() { return getSummonAugments(); }
    @Override public String getBookDescription() {
        return "Calls up three bees of golden light that sting what you fight. Extend Time makes them stay longer, and Amplify adds a bee and makes their stings stronger. Applies Summoning Sickness to the caster.";
    }
    @Override public SpellTier defaultTier() { return SpellTier.TWO; }
    @NotNull @Override public Set<SpellSchool> getSchools() { return setOf(SpellSchools.CONJURATION); }
}
