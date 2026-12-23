package com.aof.industry.reclaim;

import com.aof.industry.ServerConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * What the Reclaimer turns an item back into (owner, 20-21 Dec): some of what it was crafted from, fewer the more worn it is;
 * its enchantments as raw experience; Apotheosis affixes as that rarity's salvage material; every socketed gem whole, but a
 * badly worn item knocks each gem down one rarity (the Reclaimer warns first). Only the item counts for the recipe, never its
 * data. Gear (anything that doesn't stack) can go in, and anything in the tag {@code aof_industry:reclaimable}.
 */
public final class Reclaiming {
    private Reclaiming() {}
    public static final TagKey<Item> EXTRA = TagKey.create(net.minecraft.core.registries.Registries.ITEM, new ResourceLocation("aof_industry", "reclaimable"));
    private static final String[] RARITIES = {"common", "uncommon", "rare", "epic", "mythic", "ancient"};

    /** What comes out: items, experience points, and whether gems lost a step. */
    public record Result(List<ItemStack> items, int xp, boolean gemsWorn) {
        public boolean isEmpty() { return items.isEmpty() && xp <= 0; }
    }

    public static boolean accepts(ItemStack s) { return !s.isEmpty() && (s.getMaxStackSize() == 1 || s.is(EXTRA)); }
    /** How much is left of it, 0..1 (1 for things that don't wear). */
    public static double health(ItemStack s) { return s.isDamageableItem() ? 1 - (double) s.getDamageValue() / s.getMaxDamage() : 1; }
    /** Worn badly enough that its gems would lose a step. */
    public static boolean worn(ItemStack s) { return health(s) < ServerConfig.RECLAIM_WORN.get(); }
    public static boolean hasGems(ItemStack s) { return !gems(s).isEmpty(); }

    public static Result reclaim(ItemStack s, RecipeManager rm, RegistryAccess ra, RandomSource rnd) { return reclaim(s, rm, ra, rnd, false); }
    /** {@code mended}: a Mending Sigil on the Reclaimer (walkthrough, 23 Dec): worn gear comes apart as if new, gems keep their rarity. */
    public static Result reclaim(ItemStack s, RecipeManager rm, RegistryAccess ra, RandomSource rnd, boolean mended) {
        List<ItemStack> out = new ArrayList<>();
        double share = ServerConfig.RECLAIM_SHARE.get() * (mended ? 1 : health(s));
        materials(s.getItem(), share, rm, ra, out, 0);
        int xp = 0;                                                        // enchantments: about half of what they cost, as raw experience
        for (Map.Entry<Enchantment, Integer> e : EnchantmentHelper.getEnchantments(s).entrySet())
            xp += Math.max(1, e.getKey().getMinCost(e.getValue()));
        xp = (int) Math.round(xp * ServerConfig.RECLAIM_XP.get());
        CompoundTag afx = s.getTagElement("affix_data");                   // Apotheosis: the rarity's material, 1 or 2
        if (afx != null && afx.contains("rarity")) {
            ResourceLocation r = ResourceLocation.tryParse(afx.getString("rarity"));
            if (r != null) BuiltInRegistries.ITEM.getOptional(new ResourceLocation(r.getNamespace(), r.getPath() + "_material"))
                    .ifPresent(m -> out.add(new ItemStack(m, 1 + rnd.nextInt(2))));
        }
        boolean worn = false;
        for (ItemStack g : gems(s)) {                                       // gems come back whole, a step down if it was badly worn
            if (!mended && worn(s)) { stepDown(g); worn = true; }
            out.add(g);
        }
        return new Result(merge(out), xp, worn);
    }

    /** The parts of one item: its crafting recipe's ingredients times {@code share}, or for smithing (netherite) the addition and,
     *  taken apart in turn, the base item. */
    private static void materials(Item item, double share, RecipeManager rm, RegistryAccess ra, List<ItemStack> out, int depth) {
        if (depth > 2) return;
        for (var r : rm.getAllRecipesFor(RecipeType.SMITHING)) {
            if (!(r instanceof SmithingTransformRecipe st) || st.getResultItem(ra).getItem() != item) continue;
            Item base = find(st::isBaseIngredient), add = find(st::isAdditionIngredient);
            if (add != null && share >= 0.25) out.add(new ItemStack(add));
            if (base != null) materials(base, share, rm, ra, out, depth + 1);
            return;
        }
        CraftingRecipe best = null;
        for (CraftingRecipe r : rm.getAllRecipesFor(RecipeType.CRAFTING)) {
            if (r.isSpecial() || r.getResultItem(ra).getItem() != item) continue;
            boolean loops = r.getIngredients().stream().anyMatch(i -> !i.isEmpty() && i.test(new ItemStack(item)));
            if (!loops && (best == null || r.getId().getNamespace().equals("minecraft"))) best = r;
        }
        if (best == null) return;
        int makes = Math.max(1, best.getResultItem(ra).getCount());
        Map<Item, Integer> need = new HashMap<>(); List<Item> order = new ArrayList<>();
        for (Ingredient i : best.getIngredients()) {
            if (i.isEmpty() || i.getItems().length == 0) continue;
            Item m = i.getItems()[0].getItem();
            if (!need.containsKey(m)) order.add(m);
            need.merge(m, 1, Integer::sum);
        }
        for (Item m : order) {
            int n = (int) Math.floor(need.get(m) * share / makes + 1e-9);
            if (n > 0) out.add(new ItemStack(m, n));
        }
    }
    private static Item find(java.util.function.Predicate<ItemStack> test) {
        for (Item i : BuiltInRegistries.ITEM) if (test.test(new ItemStack(i))) return i;
        return null;
    }
    /** Socketed gems (Apotheosis keeps them in affix_data.gems). */
    static List<ItemStack> gems(ItemStack s) {
        List<ItemStack> out = new ArrayList<>();
        CompoundTag afx = s.getTagElement("affix_data");
        if (afx == null) return out;
        for (Tag t : afx.getList("gems", Tag.TAG_COMPOUND)) { ItemStack g = ItemStack.of((CompoundTag) t); if (!g.isEmpty()) { g.setCount(1); out.add(g); } }
        return out;
    }
    /** One rarity lower (a gem keeps its rarity in its own affix_data); the lowest stays as it is. */
    static void stepDown(ItemStack gem) {
        CompoundTag afx = gem.getTagElement("affix_data");
        if (afx == null || !afx.contains("rarity")) return;
        ResourceLocation r = ResourceLocation.tryParse(afx.getString("rarity"));
        if (r == null) return;
        for (int i = 1; i < RARITIES.length; i++)
            if (RARITIES[i].equals(r.getPath())) { afx.putString("rarity", new ResourceLocation(r.getNamespace(), RARITIES[i - 1]).toString()); return; }
    }
    private static List<ItemStack> merge(List<ItemStack> l) {
        List<ItemStack> out = new ArrayList<>();
        for (ItemStack s : l) {
            boolean done = false;
            for (ItemStack o : out) if (ItemStack.isSameItemSameTags(o, s) && o.getCount() + s.getCount() <= o.getMaxStackSize()) { o.grow(s.getCount()); done = true; break; }
            if (!done) out.add(s.copy());
        }
        return out;
    }
}
