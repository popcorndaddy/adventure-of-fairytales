package com.aof.industry.ore;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * What sifting crushed ore can turn up besides its nuggets (walkthrough, 23 Dec: make crushing and sifting worth doing). Each ore has
 * a small chance of a find (config findChance by hand; half that in the Sifter), then the find's tier is picked by weight:
 * common (flint, clay, bone, or an extra nugget of the ore), uncommon (lapis, redstone, amethyst), rare (diamond, emerald, pottery
 * sherds, Better Archeology's shards) and, by hand only, very rare (Overworld armor trim templates; never the Netherite upgrade).
 * The tiers are item tags, aof_industry:sifting_finds/..., so packs can change them.
 */
public final class OreFinds {
    private OreFinds() {}
    public enum Tier {
        COMMON(60), UNCOMMON(25), RARE(13), VERY_RARE(2);
        public final int weight;
        public final TagKey<Item> tag;
        Tier(int weight) { this.weight = weight; tag = ItemTags.create(new ResourceLocation("aof_industry", "sifting_finds/" + name().toLowerCase(java.util.Locale.ROOT))); }
        /** Very rare finds only turn up when brushing by hand. */
        public boolean allowed(boolean byHand) { return byHand || this != VERY_RARE; }
    }
    /** In the common tier, one find in three is an extra nugget of the ore itself. */
    public static final int NUGGET_IN = 3;

    /** The chance of a find for each ore: as configured by hand, half in the Sifter. */
    public static double chance(boolean byHand) {
        double c = com.aof.industry.ServerConfig.SPEC.isLoaded() ? com.aof.industry.ServerConfig.SIFT_FINDS.get() : 0.03;
        return byHand ? c : c / 2;
    }
    /** The chance that a find is from this tier (ignoring tiers with nothing in them). */
    public static double share(Tier t, boolean byHand) {
        int total = 0;
        for (Tier u : Tier.values()) if (u.allowed(byHand) && !empty(u)) total += u.weight;
        return !t.allowed(byHand) || empty(t) || total == 0 ? 0 : t.weight / (double) total;
    }
    private static boolean empty(Tier t) {
        var tags = ForgeRegistries.ITEMS.tags();
        return tags == null || tags.getTag(t.tag).isEmpty();
    }

    /** One ore sifted: a find, or empty. {@code nugget} is the ore's own nugget (or empty). */
    public static ItemStack roll(RandomSource r, boolean byHand, ItemStack nugget) {
        if (r.nextDouble() >= chance(byHand)) return ItemStack.EMPTY;
        int total = 0;
        for (Tier t : Tier.values()) if (t.allowed(byHand) && !empty(t)) total += t.weight;
        if (total == 0) return ItemStack.EMPTY;
        int k = r.nextInt(total);
        for (Tier t : Tier.values()) {
            if (!t.allowed(byHand) || empty(t)) continue;
            if (k >= t.weight) { k -= t.weight; continue; }
            if (t == Tier.COMMON && !nugget.isEmpty() && r.nextInt(NUGGET_IN) == 0) return nugget.copyWithCount(1);
            return ForgeRegistries.ITEMS.tags().getTag(t.tag).getRandomElement(r).map(ItemStack::new).orElse(ItemStack.EMPTY);
        }
        return ItemStack.EMPTY;
    }
}
