package com.aof.mysticalbees.species;

import cy.jdkdigital.productivebees.common.entity.bee.ProductiveBee;
import cy.jdkdigital.productivebees.util.BeeAttribute;
import cy.jdkdigital.productivebees.util.BeeAttributes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Base class for every Mystical Bees species: a real Productive Bees bee (its hives, cages, centrifuge, genes and
 * breeding work on it unchanged), with its values read from data/mysticalbees/mb_species/<name>.json.
 */
public abstract class MysticalBee extends ProductiveBee {
    protected MysticalBee(EntityType<? extends Bee> type, Level level) {
        super(type, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(4, new HiveTendGoal(this));   // tends crops from the hive's list when the species does
    }

    /** The species file's id, for example mysticalbees:meadow_bee. */
    public abstract String speciesId();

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

    @Override
    public boolean isFlowerBlock(BlockState state) {
        SpeciesData d = species();
        if (d == null) return super.isFlowerBlock(state);
        return state.is(TagKey.create(Registries.BLOCK, new ResourceLocation(d.flowerTag())));
    }
}
