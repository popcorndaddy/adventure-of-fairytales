package com.aof.mysticalbees.dragon;

import com.aof.mysticalbees.sets.SetArmor;
import com.aof.mysticalbees.sets.SetRules;
import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SmithingRecipe;
import net.minecraft.world.level.Level;

/**
 * Template + a set armour piece of the template's own dragon (any set for Dune and Astral) + that dragon's dragonsteel
 * ingot: the same piece, marked with the dragon (SetArmor.DRAGON_TAG), replacing any other upgrade (one a piece).
 * Everything else on the piece (enchantments, name, trims) is kept.
 */
public class DragonUpgradeRecipe implements SmithingRecipe {
    private final ResourceLocation id;
    private final String kind;
    private final Ingredient template, base, addition;

    public DragonUpgradeRecipe(ResourceLocation id, String kind, Ingredient template, Ingredient base, Ingredient addition) {
        this.id = id; this.kind = kind; this.template = template; this.base = base; this.addition = addition;
    }

    private boolean baseFits(ItemStack st) {
        return base.test(st) && st.getItem() instanceof SetArmor.Piece piece
                && (kind.equals(SetRules.dragonOf(piece.setId())) || DragonRules.wild(kind)) && !kind.equals(SetArmor.dragon(st));
    }

    @Override public boolean matches(Container c, Level level) { return template.test(c.getItem(0)) && baseFits(c.getItem(1)) && addition.test(c.getItem(2)); }

    @Override public ItemStack assemble(Container c, RegistryAccess access) {
        ItemStack out = c.getItem(1).copy();
        out.setCount(1);
        out.getOrCreateTag().putString(SetArmor.DRAGON_TAG, kind);
        return out;
    }

    @Override public ItemStack getResultItem(RegistryAccess access) {
        ItemStack[] shown = base.getItems();
        if (shown.length == 0) return ItemStack.EMPTY;
        ItemStack out = shown[0].copy();
        out.getOrCreateTag().putString(SetArmor.DRAGON_TAG, kind);
        return out;
    }

    @Override public boolean isTemplateIngredient(ItemStack st) { return template.test(st); }
    @Override public boolean isBaseIngredient(ItemStack st) { return baseFits(st); }
    @Override public boolean isAdditionIngredient(ItemStack st) { return addition.test(st); }
    @Override public boolean isIncomplete() { return template.isEmpty() || base.isEmpty() || addition.isEmpty(); }
    @Override public ResourceLocation getId() { return id; }
    @Override public RecipeSerializer<?> getSerializer() { return Dragon.UPGRADE_SERIALIZER.get(); }

    public static class Serializer implements RecipeSerializer<DragonUpgradeRecipe> {
        @Override public DragonUpgradeRecipe fromJson(ResourceLocation id, JsonObject j) {
            return new DragonUpgradeRecipe(id, GsonHelper.getAsString(j, "dragon"),
                    Ingredient.fromJson(GsonHelper.getNonNull(j, "template")),
                    Ingredient.fromJson(GsonHelper.getNonNull(j, "base")),
                    Ingredient.fromJson(GsonHelper.getNonNull(j, "addition")));
        }
        @Override public DragonUpgradeRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            String kind = buf.readUtf();
            return new DragonUpgradeRecipe(id, kind, Ingredient.fromNetwork(buf), Ingredient.fromNetwork(buf), Ingredient.fromNetwork(buf));
        }
        @Override public void toNetwork(FriendlyByteBuf buf, DragonUpgradeRecipe r) {
            buf.writeUtf(r.kind);
            r.template.toNetwork(buf); r.base.toNetwork(buf); r.addition.toNetwork(buf);
        }
    }
}
