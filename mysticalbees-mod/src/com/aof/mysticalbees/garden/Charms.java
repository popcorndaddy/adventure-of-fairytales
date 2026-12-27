package com.aof.mysticalbees.garden;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Which items hang on a Garden Post and what each does. Charms never wear out and are never used up. A post holds up to
 * three charms, one of each slot (owner, 27 Dec): growth, Thriving and harvest.
 * <ul>
 *   <li>Growth: Honeycomb Wreath and Greater Honeycomb Wreath (crops sometimes grow an extra stage), Season Charm (crops
 *       grow out of season with Serene Seasons), Orchard, Reed and Herbalist's Charms (those plants grow faster),
 *       Shepherd's Charm (animals grow up and breed again sooner).</li>
 *   <li>Thriving: Bloom Bundle and Greater Bloom Bundle (Thriving lasts longer), Hybrid Pollen (crossing toward that
 *       pollen's hybrid is pollenMultiplier times as likely).</li>
 *   <li>Harvest: Essence Charm (one per Mystical Agriculture tier, a chance of one extra essence), Rich Soil Charm
 *       (Farmer's Delight crops can drop an extra harvest, and Rich Soil spreads to the farmland around it).</li>
 * </ul>
 * The rules for the new charms are in CharmRules (unit-tested); their world work is in CharmEvents and CharmLoot.
 */
public final class Charms {
    public enum Kind { WREATH, GREATER_WREATH, SEASON, ORCHARD, REED, HERBALIST, SHEPHERD,
                       BLOOM, GREATER_BLOOM, POLLEN, ESSENCE, RICH_SOIL }

    /** The three hooks on a post: one charm of each. */
    public enum Slot { GROWTH, THRIVING, HARVEST }

    public static Slot slot(Kind k) {
        return switch (k) {
            case WREATH, GREATER_WREATH, SEASON, ORCHARD, REED, HERBALIST, SHEPHERD -> Slot.GROWTH;
            case BLOOM, GREATER_BLOOM, POLLEN -> Slot.THRIVING;
            case ESSENCE, RICH_SOIL -> Slot.HARVEST;
        };
    }

    /** The slot a charm hangs in, null for anything that isn't a charm. */
    public static Slot slot(ItemStack s) {
        Kind k = kind(s);
        return k == null ? null : slot(k);
    }

    /** Each Hybrid Pollen and the hybrid crop it crosses toward, in the order JEI and the Field Guide show them. */
    public static final java.util.Map<net.minecraftforge.registries.RegistryObject<Item>, String> HYBRID_POLLENS = orderedPollens();

    private static java.util.Map<net.minecraftforge.registries.RegistryObject<Item>, String> orderedPollens() {
        var m = new java.util.LinkedHashMap<net.minecraftforge.registries.RegistryObject<Item>, String>();
        m.put(MysticalBees.BLOOM_POLLEN, "mysticalbees:honeybloom");
        m.put(MysticalBees.WARDING_POLLEN, "mysticalbees:wardlace");
        m.put(MysticalBees.CHARGED_POLLEN, "mysticalbees:stormbloom");
        m.put(MysticalBees.SOVEREIGN_POLLEN, "mysticalbees:crownflower");
        m.put(MysticalBees.SMOULDER_POLLEN, "mysticalbees:cinderbloom");
        m.put(MysticalBees.HOARFROST_POLLEN, "mysticalbees:rimebloom");
        m.put(MysticalBees.MOSS_POLLEN, "mysticalbees:mossbloom");
        m.put(MysticalBees.DUSK_POLLEN, "mysticalbees:duskshade");
        return java.util.Collections.unmodifiableMap(m);
    }

    private Charms() {}

    public static boolean isCharm(ItemStack s) { return kind(s) != null; }

    public static Kind kind(ItemStack s) {
        if (s.isEmpty()) return null;
        Item i = s.getItem();
        if (i == MysticalBees.HONEYCOMB_WREATH.get()) return Kind.WREATH;
        if (i == MysticalBees.GREATER_HONEYCOMB_WREATH.get()) return Kind.GREATER_WREATH;
        if (i == MysticalBees.SEASON_CHARM.get()) return Kind.SEASON;
        if (i == MysticalBees.ORCHARD_CHARM.get()) return Kind.ORCHARD;
        if (i == MysticalBees.REED_CHARM.get()) return Kind.REED;
        if (i == MysticalBees.HERBALISTS_CHARM.get()) return Kind.HERBALIST;
        if (i == MysticalBees.SHEPHERDS_CHARM.get()) return Kind.SHEPHERD;
        if (i == MysticalBees.BLOOM_BUNDLE.get()) return Kind.BLOOM;
        if (i == MysticalBees.GREATER_BLOOM_BUNDLE.get()) return Kind.GREATER_BLOOM;
        if (i == MysticalBees.RICH_SOIL_CHARM.get()) return Kind.RICH_SOIL;
        if (essenceTier(s) > 0) return Kind.ESSENCE;
        if (pollenHybrid(s) != null) return Kind.POLLEN;
        return null;
    }

    /** The Mystical Agriculture tier of an Essence Charm (Inferium 1 … Insanium 6), 0 for anything else. */
    public static int essenceTier(ItemStack s) {
        for (int t = 0; t < MysticalBees.ESSENCE_CHARMS.size(); t++)
            if (s.is(MysticalBees.ESSENCE_CHARMS.get(t).get())) return t + 1;
        return 0;
    }

    /** The hybrid crop a Hybrid Pollen crosses toward (for example "mysticalbees:wardlace"), null for anything else. */
    public static String pollenHybrid(ItemStack s) {
        for (var e : HYBRID_POLLENS.entrySet()) if (s.is(e.getKey().get())) return e.getValue();
        return null;
    }

    public static boolean has(List<ItemStack> charms, Kind kind) {
        for (ItemStack s : charms) if (kind(s) == kind) return true;
        return false;
    }

    public static Set<Integer> essenceTiers(List<ItemStack> charms) {
        Set<Integer> out = new HashSet<>();
        for (ItemStack s : charms) { int t = essenceTier(s); if (t > 0) out.add(t); }
        return out;
    }

    public static Set<String> pollenHybrids(List<ItemStack> charms) {
        Set<String> out = new HashSet<>();
        for (ItemStack s : charms) { String h = pollenHybrid(s); if (h != null) out.add(h); }
        return out;
    }
}
