package com.aof.industry.ore;

import com.aof.industry.Registry;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * What the Sifter finds in loose ground like gravel, sand or soul sand (owner, 20 Dec: no dead ends). Each block sifted gives
 * one find picked by weight, or nothing. A find can be a tag (any mod's copper nugget) and can name a mod it needs; finds whose
 * mod or tag isn't there are left out, so the odds stay fair in any pack.
 * JSON: {"type":"aof_industry:sifting_finds","ingredient":{...},"nothing":30,
 *        "finds":[{"item":{"item":"minecraft:flint"},"weight":35,"count":1,"mod":"optional mod id"}, ...]}
 */
public final class SiftingFinds implements Recipe<Container> {
    public record Find(Ingredient item, int weight, int count, String mod) {
        /** The item this find gives here, or empty when its mod or tag isn't installed. */
        public ItemStack stack() {
            if (!mod.isEmpty() && !ModList.get().isLoaded(mod)) return ItemStack.EMPTY;
            for (ItemStack s : item.getItems())
                if (!s.isEmpty() && !s.is(Items.BARRIER)) return s.copyWithCount(count);
            return ItemStack.EMPTY;
        }
    }

    private final ResourceLocation id;
    private final Ingredient ingredient;
    private final List<Find> finds;
    private final int nothing;
    public SiftingFinds(ResourceLocation id, Ingredient ingredient, List<Find> finds, int nothing) {
        this.id = id; this.ingredient = ingredient; this.finds = List.copyOf(finds); this.nothing = nothing;
    }
    public Ingredient ingredient() { return ingredient; }
    public List<Find> finds() { return finds; }
    public int nothing() { return nothing; }

    /** The finds available in this pack, in order. */
    public List<Find> present() { List<Find> l = new ArrayList<>(); for (Find f : finds) if (!f.stack().isEmpty()) l.add(f); return l; }
    /** One sift: a find, or empty for nothing. */
    public ItemStack roll(RandomSource r) {
        List<Find> l = present(); int total = nothing;
        for (Find f : l) total += f.weight();
        int k = r.nextInt(Math.max(1, total));
        for (Find f : l) { if (k < f.weight()) return f.stack(); k -= f.weight(); }
        return ItemStack.EMPTY;
    }
    /** The chance of a find, 0 to 1. */
    public double chance(Find f) { int total = nothing; for (Find g : present()) total += g.weight(); return total == 0 ? 0 : f.weight() / (double) total; }

    public static SiftingFinds find(Level l, ItemStack s) {
        if (l == null || s.isEmpty()) return null;
        for (SiftingFinds r : l.getRecipeManager().getAllRecipesFor(Registry.SIFTING_FINDS.get())) if (r.ingredient.test(s)) return r;
        return null;
    }

    @Override public boolean matches(Container c, Level l) { return ingredient.test(c.getItem(0)); }
    @Override public ItemStack assemble(Container c, RegistryAccess a) { return ItemStack.EMPTY; }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(RegistryAccess a) { return ItemStack.EMPTY; }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return Registry.SIFTING_FINDS_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return Registry.SIFTING_FINDS.get(); }
    @Override public boolean isSpecial() { return true; }

    public static final class Serializer implements RecipeSerializer<SiftingFinds> {
        @Override public SiftingFinds fromJson(ResourceLocation id, JsonObject j) {
            List<Find> l = new ArrayList<>();
            for (JsonElement e : GsonHelper.getAsJsonArray(j, "finds")) {
                JsonObject o = e.getAsJsonObject();
                String mod = GsonHelper.getAsString(o, "mod", "");
                if (!mod.isEmpty() && !ModList.get().isLoaded(mod)) continue;          // its item wouldn't even parse
                l.add(new Find(Ingredient.fromJson(o.get("item")), GsonHelper.getAsInt(o, "weight", 1), GsonHelper.getAsInt(o, "count", 1), GsonHelper.getAsString(o, "mod", "")));
            }
            return new SiftingFinds(id, Ingredient.fromJson(j.get("ingredient")), l, GsonHelper.getAsInt(j, "nothing", 0));
        }
        @Override public SiftingFinds fromNetwork(ResourceLocation id, FriendlyByteBuf b) {
            Ingredient in = Ingredient.fromNetwork(b); int nothing = b.readVarInt(), n = b.readVarInt(); List<Find> l = new ArrayList<>();
            for (int i = 0; i < n; i++) l.add(new Find(Ingredient.fromNetwork(b), b.readVarInt(), b.readVarInt(), b.readUtf()));
            return new SiftingFinds(id, in, l, nothing);
        }
        @Override public void toNetwork(FriendlyByteBuf b, SiftingFinds r) {
            r.ingredient.toNetwork(b); b.writeVarInt(r.nothing); b.writeVarInt(r.finds.size());
            for (Find f : r.finds) { f.item().toNetwork(b); b.writeVarInt(f.weight()); b.writeVarInt(f.count()); b.writeUtf(f.mod()); }
        }
    }
}
