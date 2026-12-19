package com.aof.mysticalbees.species;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.Level;

/** The starter bee: common in plains, meadows and flower forests; home flower is any flower; tends nearby crops. */
public class MeadowBee extends MysticalBee {
    public MeadowBee(EntityType<? extends Bee> type, Level level) {
        super(type, level);
    }

    @Override
    public String speciesId() { return "mysticalbees:meadow_bee"; }
}
