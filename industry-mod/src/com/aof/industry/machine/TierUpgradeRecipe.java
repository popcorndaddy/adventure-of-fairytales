package com.aof.industry.machine;

import com.google.gson.JsonObject;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

/**
 * Mekanism-style tier crafting: a shaped recipe whose result keeps the settings of the machine in the grid (its
 * upgrades, press die and wear-in), never its contents; a tank keeps its liquid.
 */
public class TierUpgradeRecipe extends ShapedRecipe {
    /** Block-entity data that carries over to the next tier. Contents ({@code Items}) never do; a tank's liquid and its Wisdom
     *  Sigil do (owner, 23 Dec: tanks upgrade in the crafting grid keeping what they hold). */
    static final String[] CARRIED = {"Upgrades", "Die", "Made", "TankFluid", "Wisdom"};

    public TierUpgradeRecipe(ShapedRecipe base) {
        super(base.getId(), base.getGroup(), base.category(), base.getWidth(), base.getHeight(), base.getIngredients(),
                base.getResultItem(null), base.showNotification());
    }

    @Override public ItemStack assemble(CraftingContainer grid, RegistryAccess access) {
        ItemStack out = super.assemble(grid, access);
        for (int i = 0; i < grid.getContainerSize(); i++) {
            CompoundTag be = grid.getItem(i).getTagElement("BlockEntityTag");
            if (be == null) continue;
            CompoundTag keep = new CompoundTag();
            for (String k : CARRIED) if (be.contains(k)) keep.put(k, be.get(k).copy());
            if (!keep.isEmpty()) out.getOrCreateTag().put("BlockEntityTag", keep);
            break;
        }
        return out;
    }

    @Override public RecipeSerializer<?> getSerializer() { return com.aof.industry.Registry.TIER_UPGRADE_SERIALIZER.get(); }

    public static final class Serializer implements RecipeSerializer<TierUpgradeRecipe> {
        @Override public TierUpgradeRecipe fromJson(ResourceLocation id, JsonObject json) { return new TierUpgradeRecipe(RecipeSerializer.SHAPED_RECIPE.fromJson(id, json)); }
        @Override public TierUpgradeRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) { return new TierUpgradeRecipe(RecipeSerializer.SHAPED_RECIPE.fromNetwork(id, buf)); }
        @Override public void toNetwork(FriendlyByteBuf buf, TierUpgradeRecipe r) { RecipeSerializer.SHAPED_RECIPE.toNetwork(buf, r); }
    }
}
