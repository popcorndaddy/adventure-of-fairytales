package com.aof.mysticalbees.garden;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Which items hang on a Garden Post and what each does. Charms never wear out and are never used up.
 * <ul>
 *   <li>Honeycomb Wreath: crops around the post sometimes grow an extra stage (config garden_post.wreathChance).</li>
 *   <li>Essence Charm (one per Mystical Agriculture tier): a chance of one extra essence at harvest, tier × essencePerTier.</li>
 *   <li>Bloom Bundle: Thriving lasts bloomMultiplier times as long.</li>
 *   <li>Hybrid Pollen (Bloom, Warding, Charged, Sovereign): crossing toward that pollen's hybrid is pollenMultiplier times as likely.</li>
 * </ul>
 */
public final class Charms {
    public enum Kind { WREATH, ESSENCE, BLOOM, POLLEN }

    private Charms() {}

    public static boolean isCharm(ItemStack s) { return kind(s) != null; }

    public static Kind kind(ItemStack s) {
        if (s.isEmpty()) return null;
        Item i = s.getItem();
        if (i == MysticalBees.HONEYCOMB_WREATH.get()) return Kind.WREATH;
        if (i == MysticalBees.BLOOM_BUNDLE.get()) return Kind.BLOOM;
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
        Item i = s.getItem();
        if (i == MysticalBees.BLOOM_POLLEN.get()) return "mysticalbees:honeybloom";
        if (i == MysticalBees.WARDING_POLLEN.get()) return "mysticalbees:wardlace";
        if (i == MysticalBees.CHARGED_POLLEN.get()) return "mysticalbees:stormbloom";
        if (i == MysticalBees.SOVEREIGN_POLLEN.get()) return "mysticalbees:crownflower";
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
