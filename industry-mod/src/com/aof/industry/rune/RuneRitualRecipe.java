package com.aof.industry.rune;

import com.aof.industry.Registry;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * A Rune Table ritual. JSON: {"type":"aof_industry:rune_ritual","centre":{...},"pedestals":[{...},...],"resonance":5000,
 * "result":{"item":"..."}}. The centre item lies on the table; each pedestal ingredient sits on its own Rune Pedestal (any of the
 * four, in any order, and no others may hold anything); the Resonance comes from Cells within 6 blocks of the table.
 */
public final class RuneRitualRecipe implements Recipe<Container> {
    private final ResourceLocation id;
    private final Ingredient centre;
    private final NonNullList<Ingredient> pedestals;
    private final int resonance;
    private final ItemStack result;

    public RuneRitualRecipe(ResourceLocation id, Ingredient centre, NonNullList<Ingredient> pedestals, int resonance, ItemStack result) {
        this.id = id; this.centre = centre; this.pedestals = pedestals; this.resonance = resonance; this.result = result;
    }
    public Ingredient centre() { return centre; }
    public List<Ingredient> pedestals() { return pedestals; }
    public int resonance() { return resonance; }
    public ItemStack result() { return result; }

    /** Whether the table's centre item and what stands on the pedestals (empties left out) make this ritual. */
    public boolean matches(ItemStack onTable, List<ItemStack> onPedestals) {
        if (!centre.test(onTable)) return false;
        List<ItemStack> left = new ArrayList<>();
        for (ItemStack s : onPedestals) if (!s.isEmpty()) left.add(s);
        if (left.size() != pedestals.size()) return false;
        for (Ingredient need : pedestals) {
            int at = -1;
            for (int i = 0; i < left.size(); i++) if (need.test(left.get(i))) { at = i; break; }
            if (at < 0) return false;
            left.remove(at);
        }
        return true;
    }

    @Override public boolean matches(Container c, Level level) { return false; }   // the table matches with matches(onTable, onPedestals)
    @Override public ItemStack assemble(Container c, RegistryAccess r) { return result.copy(); }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(RegistryAccess r) { return result; }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return Registry.RUNE_RITUAL_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return Registry.RUNE_RITUAL.get(); }
    @Override public boolean isSpecial() { return true; }

    public static final class Serializer implements RecipeSerializer<RuneRitualRecipe> {
        @Override public RuneRitualRecipe fromJson(ResourceLocation id, JsonObject j) {
            NonNullList<Ingredient> p = NonNullList.create();
            JsonArray a = GsonHelper.getAsJsonArray(j, "pedestals");
            for (var e : a) p.add(Ingredient.fromJson(e));
            if (p.size() > 4) throw new IllegalArgumentException("A Rune Table ritual takes at most 4 pedestal ingredients: " + id);
            return new RuneRitualRecipe(id, Ingredient.fromJson(j.get("centre")), p, GsonHelper.getAsInt(j, "resonance", 0),
                    ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(j, "result")));
        }
        @Override public RuneRitualRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf b) {
            Ingredient c = Ingredient.fromNetwork(b);
            int n = b.readVarInt(); NonNullList<Ingredient> p = NonNullList.create();
            for (int i = 0; i < n; i++) p.add(Ingredient.fromNetwork(b));
            return new RuneRitualRecipe(id, c, p, b.readVarInt(), b.readItem());
        }
        @Override public void toNetwork(FriendlyByteBuf b, RuneRitualRecipe r) {
            r.centre.toNetwork(b); b.writeVarInt(r.pedestals.size()); for (Ingredient i : r.pedestals) i.toNetwork(b);
            b.writeVarInt(r.resonance); b.writeItem(r.result);
        }
    }
}
