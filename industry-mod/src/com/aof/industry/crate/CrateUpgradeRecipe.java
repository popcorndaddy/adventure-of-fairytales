package com.aof.industry.crate;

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
 * Mekanism-style tier crafting: a shaped recipe whose result keeps the settings of the crate or machine in the grid
 * (its upgrades, Moonsilver channel and press die), never its contents.
 */
public class CrateUpgradeRecipe extends ShapedRecipe {
    /** Block-entity data that carries over to the next tier. Contents ({@code Items}) never do. */
    static final String[] CARRIED = {"Upgrades", "Channel", "Die", "Made"};

    public CrateUpgradeRecipe(ShapedRecipe base) {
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

    @Override public RecipeSerializer<?> getSerializer() { return com.aof.industry.Registry.CRATE_UPGRADE_SERIALIZER.get(); }

    public static final class Serializer implements RecipeSerializer<CrateUpgradeRecipe> {
        @Override public CrateUpgradeRecipe fromJson(ResourceLocation id, JsonObject json) { return new CrateUpgradeRecipe(RecipeSerializer.SHAPED_RECIPE.fromJson(id, json)); }
        @Override public CrateUpgradeRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) { return new CrateUpgradeRecipe(RecipeSerializer.SHAPED_RECIPE.fromNetwork(id, buf)); }
        @Override public void toNetwork(FriendlyByteBuf buf, CrateUpgradeRecipe r) { RecipeSerializer.SHAPED_RECIPE.toNetwork(buf, r); }
    }
}
