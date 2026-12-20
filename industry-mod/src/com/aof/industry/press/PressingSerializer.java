package com.aof.industry.press;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

import java.util.ArrayList;
import java.util.List;

/**
 * JSON: {"type":"aof_industry:pressing", "shape":{ingredient} (optional), "inputs":[{"ingredient":{...},"count":2}, ...],
 *        "result":{"item":"...","count":2}, "time":100}. The Alloy Crucible's "aof_industry:alloying" and the Crusher's
 * "aof_industry:crushing" are the same without a shape.
 */
public final class PressingSerializer implements RecipeSerializer<PressingRecipe> {
    private final PressingRecipe.Kind kind;
    public PressingSerializer(PressingRecipe.Kind kind) { this.kind = kind; }

    @Override
    public PressingRecipe fromJson(ResourceLocation id, JsonObject json) {
        Ingredient shape = kind == PressingRecipe.Kind.PRESSING && json.has("shape") ? Ingredient.fromJson(json.get("shape")) : Ingredient.EMPTY;
        List<PressingRecipe.Counted> inputs = new ArrayList<>();
        for (JsonElement e : GsonHelper.getAsJsonArray(json, "inputs")) {
            JsonObject o = e.getAsJsonObject();
            inputs.add(new PressingRecipe.Counted(Ingredient.fromJson(o.get("ingredient")), GsonHelper.getAsInt(o, "count", 1)));
        }
        if (inputs.isEmpty() || inputs.size() > 3) throw new IllegalArgumentException("pressing recipe " + id + ": 1 to 3 inputs");
        ItemStack result = ShapedRecipe.itemStackFromJson(GsonHelper.getAsJsonObject(json, "result"));
        return new PressingRecipe(id, shape, inputs, result, GsonHelper.getAsInt(json, "time", 100), kind);
    }

    @Override
    public PressingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
        Ingredient shape = buf.readBoolean() ? Ingredient.fromNetwork(buf) : Ingredient.EMPTY;
        int n = buf.readVarInt();
        List<PressingRecipe.Counted> inputs = new ArrayList<>();
        for (int i = 0; i < n; i++) inputs.add(new PressingRecipe.Counted(Ingredient.fromNetwork(buf), buf.readVarInt()));
        return new PressingRecipe(id, shape, inputs, buf.readItem(), buf.readVarInt(), kind);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buf, PressingRecipe r) {
        buf.writeBoolean(r.needsShape());
        if (r.needsShape()) r.shape().toNetwork(buf);
        buf.writeVarInt(r.inputs().size());
        for (PressingRecipe.Counted c : r.inputs()) { c.ingredient().toNetwork(buf); buf.writeVarInt(c.count()); }
        buf.writeItem(r.result());
        buf.writeVarInt(r.time());
    }
}
