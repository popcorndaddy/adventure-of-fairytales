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

    /** Items whose use happens in the world, where JEI's recipe screens can't show it (rework batch 10): each gets an
     *  information page, its text at jei.mysticalbees.info.<group>. A group covers every item named in it. */
    public static final String[][] INFO = {
            {"shrine", "shrine_core", "shrine_pillar", "shrine_crystal", "honey_bowl", "shrine_flagstone"},
            {"dragon_nest", "fire_dragon_nest", "ice_dragon_nest", "lightning_dragon_nest", "dune_dragon_nest", "astral_dragon_nest", "thorn_dragon_nest", "umbral_dragon_nest"},
            {"seeker_bee", "fire_seeker_bee", "ice_seeker_bee", "lightning_seeker_bee", "dune_seeker_bee", "astral_seeker_bee", "thorn_seeker_bee", "umbral_seeker_bee"},
            {"ancient_amber", "ancient_amber"}, {"beekeepers_veil", "beekeepers_veil"}, {"honey_tap", "honey_tap"},
            {"honey_pot", "honey_pot"}, {"mead_keg", "mead_keg"}, {"hand_honey_spinner", "hand_honey_spinner"},
            {"candle_rack", "candle_rack"}, {"observation_hive", "observation_hive"}, {"bee_smoker", "bee_smoker"},
            {"scarecrow", "scarecrow"}, {"hive_altar", "hive_altar_core"}, {"waxworm", "waxworm"}};

    public static List<ItemStack> infoItems(String[] group) {
        List<ItemStack> out = new ArrayList<>();
        for (int i = 1; i < group.length; i++) {
            var item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, group[i]));
            if (item != null && item != net.minecraft.world.item.Items.AIR) out.add(new ItemStack(item));
        }
        return out;
    }
}
