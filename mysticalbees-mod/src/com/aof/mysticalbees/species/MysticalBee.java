package com.aof.mysticalbees.species;

import cy.jdkdigital.productivebees.common.entity.bee.ProductiveBee;
import cy.jdkdigital.productivebees.util.BeeAttribute;
import cy.jdkdigital.productivebees.util.BeeAttributes;
import com.aof.mysticalbees.nests.WildNest;
import com.aof.mysticalbees.species.jobs.JobRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

/**
 * Base class for every Mystical Bees species: a real Productive Bees bee (its hives, cages, centrifuge, genes and
 * breeding work on it unchanged), with its values read from data/mysticalbees/mb_species/<name>.json.
 */
public class MysticalBee extends ProductiveBee {
    /** Where our bees can live: every beehive plus our own wild nests (data/mysticalbees/tags/blocks/bee_homes.json). */
    public static final TagKey<Block> HOMES = TagKey.create(Registries.BLOCK, new ResourceLocation("mysticalbees", "bee_homes"));

    private String flowerId;
    private TagKey<Block> flowerKey;

    public MysticalBee(EntityType<? extends Bee> type, Level level) {
        super(type, level);
        // Productive Bees' home search reads this field directly, so set it here as its own SolitaryBee does
        this.beehiveInterests = poi -> poi.is(PoiTypeTags.BEE_HOME) || WildNest.isWildNest(poi);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(4, new HiveTendGoal(this));   // tends crops from the hive's list when the species does
        this.goalSelector.addGoal(5, new com.aof.mysticalbees.species.jobs.BeeJobGoal(this));   // the species' job near its hive
    }

    /** The climate band where the bee is now: biome temperature, and every biome counts as cold high up. */
    public JobRules.Band climateHere() {
        BlockPos pos = blockPosition();
        return JobRules.band(level().getBiome(pos).value().getBaseTemperature(), pos.getY());
    }

    /** True when the bee is in its species' climate band (or before its data has loaded). */
    public boolean isComfortable() {
        SpeciesData d = species();
        return d == null || d.climate().name().equals(climateHere().name());
    }

    /**
     * Productive Bees asks this when a bee goes into a hive. A bee outside its climate stays twice as long (half speed,
     * nothing dies; owner, 20 Dec), and a Gale Bee's hive works twice as fast in a thunderstorm.
     */
    @Override
    public int getTimeInHive(boolean hasNectar) {
        int base = super.getTimeInHive(hasNectar);
        SpeciesData d = species();
        if (d == null) return base;
        return JobRules.timeInHive(base, d.job(), level().isThundering(), isComfortable());
    }

    /** An uneasy bee shows it now and then with the angry puff vanilla villagers use. */
    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide && tickCount % 40 == 0 && getRandom().nextInt(3) == 0 && !isComfortable())
            level().addParticle(net.minecraft.core.particles.ParticleTypes.ANGRY_VILLAGER, getX(), getY() + 0.6, getZ(), 0, 0, 0);
    }

    /** The species file's id, which is this bee's entity type id, for example mysticalbees:meadow_bee. */
    public String speciesId() {
        return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(getType()).toString();
    }

    /** This species' data, or null before the data has loaded (only on a client). */
    public SpeciesData species() {
        return SpeciesLoader.get(speciesId());
    }

    /** Productive Bees gives every new bee random genes; ours then take the species' starting values. */
    @Override
    public void setDefaultAttributes() {
        boolean fresh = !hasBeeAttributes();
        super.setDefaultAttributes();
        if (fresh) applyStartingGenes();
    }

    void applyStartingGenes() {
        SpeciesData d = species();
        if (d == null) return;
        d.startingGenes().forEach((name, value) -> {
            BeeAttribute<Integer> a = BeeAttributes.map.get(name);
            if (a != null) setAttributeValue(a, value);
        });
        setHealth(getMaxHealth());
    }

    /** Productive Bees only sends a bee home to blocks in this tag; ours include the Meadow Nest. */
    @Override
    public TagKey<Block> getNestingTag() {
        return HOMES;
    }

    /** Where a homeless bee looks for a new home: any beehive, as Productive Bees' bees do, or a Meadow Nest. */
    @Override
    public Predicate<Holder<PoiType>> getBeehiveInterests() {
        return beehiveInterests;
    }

    @Override
    public boolean isFlowerBlock(BlockState state) {
        SpeciesData d = species();
        if (d == null) return super.isFlowerBlock(state);
        if (!d.flowerTag().equals(flowerId)) {   // built once, not on every block the flower search looks at
            flowerKey = TagKey.create(Registries.BLOCK, new ResourceLocation(d.flowerTag()));
            flowerId = d.flowerTag();
        }
        if (state.is(flowerKey)) return true;
        for (String b : d.flowerBlocks())   // existing blocks that also count (owner, 20 Dec)
            if (net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString().equals(b)) return true;
        return false;
    }
}
