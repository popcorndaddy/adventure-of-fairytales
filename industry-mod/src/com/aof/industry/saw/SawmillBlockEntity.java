package com.aof.industry.saw;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.ore.OreMachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

/** The Sawmill (owner, 29 Dec): a turning machine that saws any mod's log into half as many planks again as crafting gives, and some Sawdust. */
public final class SawmillBlockEntity extends OreMachineBlockEntity {
    private static final Map<Item, ItemStack> PLANKS = new HashMap<>();
    private static Object from;
    public SawmillBlockEntity(BlockPos p, BlockState s) { super(Registry.SAWMILL_BE.get(), p, s, 2); }

    /** The planks one of this log crafts into, read from the crafting recipes, or empty when it isn't wood. */
    public static ItemStack planks(Level level, ItemStack log) {
        if (level == null || !log.is(ItemTags.LOGS)) return ItemStack.EMPTY;
        if (from != level.getRecipeManager()) { PLANKS.clear(); from = level.getRecipeManager(); }
        return PLANKS.computeIfAbsent(log.getItem(), i -> {
            ItemStack one = new ItemStack(i);
            for (CraftingRecipe r : level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
                ItemStack out = r.getResultItem(level.registryAccess());
                if (!out.is(ItemTags.PLANKS)) continue;
                NonNullList<Ingredient> in = r.getIngredients(); int n = 0; boolean fits = false;
                for (Ingredient g : in) if (!g.isEmpty()) { n++; fits = g.test(one); }
                if (n == 1 && fits) return out.copy();
            }
            return ItemStack.EMPTY;
        });
    }
    public static ItemStack sawn(ItemStack planks) { return planks.copyWithCount(Math.min(64, (int) Math.round(planks.getCount() * ServerConfig.SAW_PLANKS.get()))); }
    @Override protected Job find(ItemStack log) {
        ItemStack p = planks(level, log);
        return p.isEmpty() ? null : new Job(sawn(p), new ItemStack(Registry.SAWDUST.get(), ServerConfig.SAW_DUST.get()), 80);
    }
    @Override protected SoundEvent workSound() { return SoundEvents.UI_STONECUTTER_TAKE_RESULT; }
    @Override protected double[] crumbs() { return new double[]{15, 8}; }
}
