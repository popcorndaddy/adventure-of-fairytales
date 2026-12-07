package com.aof.industry.machine;

import com.aof.industry.Registry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** The four upgrades, their caps and their effects (design goal 4). */
public enum Upgrade {
    SPEED(4), PARALLEL(4), EFFICIENCY(4), OUTPUT(1);

    public final int max;
    Upgrade(int max) { this.max = max; }

    public Item item() {
        return switch (this) {
            case SPEED -> Registry.SPEED_UPGRADE.get();
            case PARALLEL -> Registry.PARALLEL_UPGRADE.get();
            case EFFICIENCY -> Registry.EFFICIENCY_UPGRADE.get();
            case OUTPUT -> Registry.OUTPUT_UPGRADE.get();
        };
    }

    public boolean is(ItemStack s) { return !s.isEmpty() && s.is(item()); }

    /** Work done per tick while burning: 1.5x per Speed upgrade. */
    public static double workRate(int speed) { return Math.pow(1.5, speed); }
    /** Fuel burnt per tick: 1.3x per Speed upgrade, divided by 1.25 per Efficiency upgrade. */
    public static double fuelRate(int speed, int efficiency) { return Math.pow(1.3, speed) / Math.pow(1.25, efficiency); }
}
