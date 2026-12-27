package com.aof.mysticalbees.compat;

import com.aof.mysticalbees.MBConfig;
import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.garden.Charms;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

/**
 * What the JEI pages show, built without touching JEI so /mysticalbees selftest can check it on a server too.
 * Every line reads the live config, so the pages match the numbers the game uses.
 */
public final class MBJeiData {
    /** One charm and what it does on a Garden Post. */
    public record CharmPage(ItemStack charm, Component effect) {}

    private MBJeiData() {}

    static String pct(double chance) {
        double p = chance * 100;
        return p == Math.rint(p) ? Long.toString(Math.round(p)) : String.format("%.1f", p);
    }

    static String times(double m) {
        return m == Math.rint(m) ? Long.toString(Math.round(m)) : Double.toString(m);
    }

    public static List<CharmPage> charms() {
        List<CharmPage> out = new ArrayList<>();
        out.add(new CharmPage(new ItemStack(MysticalBees.HONEYCOMB_WREATH.get()),
                Component.translatable("jei.mysticalbees.effect.wreath", pct(MBConfig.WREATH_CHANCE.get()))));
        out.add(new CharmPage(new ItemStack(MysticalBees.BLOOM_BUNDLE.get()),
                Component.translatable("jei.mysticalbees.effect.bloom", times(MBConfig.BLOOM_MULTIPLIER.get()))));
        out.add(new CharmPage(new ItemStack(MysticalBees.GREATER_HONEYCOMB_WREATH.get()),
                Component.translatable("jei.mysticalbees.effect.wreath", pct(MBConfig.GREATER_WREATH_CHANCE.get()))));
        out.add(new CharmPage(new ItemStack(MysticalBees.GREATER_BLOOM_BUNDLE.get()),
                Component.translatable("jei.mysticalbees.effect.bloom", times(MBConfig.GREATER_BLOOM_MULTIPLIER.get()))));
        // rework batch 1: farming charms (their numbers live in CharmRules)
        for (RegistryObject<net.minecraft.world.item.Item> c : List.of(MysticalBees.SEASON_CHARM, MysticalBees.ORCHARD_CHARM,
                MysticalBees.REED_CHARM, MysticalBees.HERBALISTS_CHARM, MysticalBees.SHEPHERDS_CHARM, MysticalBees.RICH_SOIL_CHARM))
            out.add(new CharmPage(new ItemStack(c.get()), Component.translatable("jei.mysticalbees.effect." + c.getId().getPath())));
        int tier = 0;
        for (RegistryObject<net.minecraft.world.item.Item> c : MysticalBees.ESSENCE_CHARMS) {
            ItemStack s = new ItemStack(c.get());
            tier = Charms.essenceTier(s);
            out.add(new CharmPage(s, Component.translatable("jei.mysticalbees.effect.essence", pct(tier * MBConfig.ESSENCE_PER_TIER.get()))));
        }
        return out;
    }
}
