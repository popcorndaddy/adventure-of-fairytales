package com.aof.industry.vat;

import com.aof.industry.Registry;
import com.google.gson.JsonElement;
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
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * A recipe of our own for the Mixing Vat, for pack makers and for anything no other machine makes. JSON:
 * <pre>{"type":"aof_industry:vat_mixing", "inputs":[{"ingredient":{...},"count":2}, ...] (up to 9),
 *  "fluid":{"fluid":"minecraft:water","amount":250} (optional, used up), "result":{"item":"...","count":1} (optional),
 *  "fluid_result":{"fluid":"...","amount":1000} (optional; one of the two results is needed), "heat":true (optional),
 *  "time":100 (optional), "colour":"#F38BAA" (optional: smoke and brew)}</pre>
 */
public final class VatRecipe implements Recipe<Container> {
    public record Counted(Ingredient ingredient, int count) {}
    private final ResourceLocation id;
    private final List<Counted> inputs;
    private final FluidStack fluid, fluidResult;
    private final ItemStack result;
    private final boolean heat;
    private final int ticks, colour;

    public VatRecipe(ResourceLocation id, List<Counted> inputs, FluidStack fluid, ItemStack result, FluidStack fluidResult, boolean heat, int ticks, int colour) {
        this.id = id; this.inputs = List.copyOf(inputs); this.fluid = fluid; this.result = result; this.fluidResult = fluidResult;
        this.heat = heat; this.ticks = ticks; this.colour = colour;
    }
    public List<Counted> inputs() { return inputs; }
    public FluidStack fluid() { return fluid; }
    public ItemStack result() { return result; }
    public FluidStack fluidResult() { return fluidResult; }
    public boolean heat() { return heat; }
    public int ticks() { return ticks; }
    /** RGB, or -1 for none given. */
    public int colour() { return colour; }

    @Override public boolean matches(Container c, Level level) { return false; }     // the vat matches it itself (VatRules)
    @Override public ItemStack assemble(Container c, RegistryAccess access) { return result.copy(); }
    @Override public boolean canCraftInDimensions(int w, int h) { return true; }
    @Override public ItemStack getResultItem(RegistryAccess access) { return result; }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return Registry.VAT_MIXING_SERIALIZER.get(); }
    @Override public RecipeType<?> getType() { return Registry.VAT_MIXING.get(); }
    @Override public boolean isSpecial() { return true; }
    @Override public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> l = NonNullList.create();
        for (Counted c : inputs) for (int i = 0; i < c.count(); i++) l.add(c.ingredient());
        return l;
    }

    public static final class Serializer implements RecipeSerializer<VatRecipe> {
        @Override public VatRecipe fromJson(ResourceLocation id, JsonObject json) {
            List<Counted> inputs = new ArrayList<>();
            for (JsonElement e : GsonHelper.getAsJsonArray(json, "inputs", new com.google.gson.JsonArray())) {
                JsonObject o = e.getAsJsonObject();
                inputs.add(new Counted(Ingredient.fromJson(o.get("ingredient")), GsonHelper.getAsInt(o, "count", 1)));
            }
            FluidStack fluid = fluid(json, "fluid"), fluidResult = fluid(json, "fluid_result");
            if (inputs.size() > 9 || inputs.isEmpty() && fluid.isEmpty()) throw new IllegalArgumentException("vat recipe " + id + ": 1 to 9 inputs, or a fluid");
            ItemStack result = json.has("result") ? ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result")) : ItemStack.EMPTY;
            if (result.isEmpty() && fluidResult.isEmpty()) throw new IllegalArgumentException("vat recipe " + id + ": needs a result or a fluid_result");
            int colour = json.has("colour") ? Integer.parseInt(GsonHelper.getAsString(json, "colour").replace("#", ""), 16) : -1;
            return new VatRecipe(id, inputs, fluid, result, fluidResult, GsonHelper.getAsBoolean(json, "heat", false), GsonHelper.getAsInt(json, "time", 100), colour);
        }
        private static FluidStack fluid(JsonObject json, String key) {
            if (!json.has(key)) return FluidStack.EMPTY;
            JsonObject o = GsonHelper.getAsJsonObject(json, key);
            var f = ForgeRegistries.FLUIDS.getValue(new ResourceLocation(GsonHelper.getAsString(o, "fluid")));
            if (f == null || f == net.minecraft.world.level.material.Fluids.EMPTY) throw new IllegalArgumentException("unknown fluid " + o.get("fluid"));
            return new FluidStack(f, GsonHelper.getAsInt(o, "amount", 1000));
        }
        @Override public VatRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            int n = buf.readVarInt(); List<Counted> inputs = new ArrayList<>();
            for (int i = 0; i < n; i++) inputs.add(new Counted(Ingredient.fromNetwork(buf), buf.readVarInt()));
            return new VatRecipe(id, inputs, FluidStack.readFromPacket(buf), buf.readItem(), FluidStack.readFromPacket(buf), buf.readBoolean(), buf.readVarInt(), buf.readInt());
        }
        @Override public void toNetwork(FriendlyByteBuf buf, VatRecipe r) {
            buf.writeVarInt(r.inputs.size());
            for (Counted c : r.inputs) { c.ingredient().toNetwork(buf); buf.writeVarInt(c.count()); }
            r.fluid.writeToPacket(buf); buf.writeItem(r.result); r.fluidResult.writeToPacket(buf);
            buf.writeBoolean(r.heat); buf.writeVarInt(r.ticks); buf.writeInt(r.colour);
        }
    }
}
