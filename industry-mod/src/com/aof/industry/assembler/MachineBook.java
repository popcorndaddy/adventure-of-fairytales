package com.aof.industry.assembler;

import com.aof.industry.machine.MechanicalPressBlockEntity;
import com.aof.industry.press.PressingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The machine recipes the Assembler can plan with: every recipe of the types its touching machines handle, read through the
 * game's own recipe list, so any mod's item-in, item-out machine works. Left out: recipes with fluids (Create's mixing with
 * water, for example), random-only results, and recipes needing items with data. A recipe only counts when at least one of
 * the touching machines can run it right now: our press needs the recipe's die fitted; a Create basin recipe that needs heat
 * needs a lit Blaze Burner under it.
 */
public final class MachineBook {
    /** One machine recipe; {@code inputs} lists every item put in for one run (an ingredient twice when it takes two). */
    public record Job(MachineKinds.Kind kind, Recipe<?> recipe, List<Ingredient> inputs, ItemStack result) {}
    public record Machine(BlockPos pos, MachineKinds.Kind kind) {}

    private static RecipeManager builtFor;
    private static final Map<MachineKinds.Kind, List<Job>> CACHE = new HashMap<>();

    /** Every job any touching machine can run now, by what it makes. */
    public static Map<Item, List<Planner.Recipe<Item>>> book(Level level, List<Machine> machines) {
        if (builtFor != level.getRecipeManager()) { CACHE.clear(); builtFor = level.getRecipeManager(); }
        Map<Item, List<Planner.Recipe<Item>>> out = new HashMap<>();
        Set<Job> seen = new LinkedHashSet<>();
        for (Machine m : machines) for (Job j : jobs(level, m.kind()))
            if (!seen.contains(j) && canRun(level, m, j)) {
                seen.add(j);
                List<List<Item>> slots = new ArrayList<>();
                for (Ingredient in : j.inputs()) {
                    List<Item> opts = new ArrayList<>();
                    for (ItemStack s : in.getItems()) if (!opts.contains(s.getItem())) opts.add(s.getItem());
                    slots.add(opts);
                }
                out.computeIfAbsent(j.result().getItem(), k -> new ArrayList<>()).add(new Planner.Recipe<>(slots, j.result().getItem(), j.result().getCount(), j));
            }
        return out;
    }

    /** Whether this machine can run this job right now. */
    public static boolean canRun(Level level, Machine m, Job j) {
        if (m.kind() != j.kind()) return false;
        if (j.recipe() instanceof PressingRecipe pr && level.getBlockEntity(m.pos()) instanceof MechanicalPressBlockEntity press) {
            ItemStack die = press.shape();
            return pr.needsShape() ? pr.shape().test(die) : die.isEmpty();
        }
        String heat = heat(j.recipe());
        if (heat != null && !heat.equals("NONE")) {
            BlockState below = level.getBlockState(m.pos().below());
            if (m.kind().below() == null || !below.is(m.kind().below())) return false;
            String blaze = below.getValues().entrySet().stream().filter(e -> e.getKey().getName().equals("blaze")).map(e -> e.getValue().toString().toLowerCase(java.util.Locale.ROOT)).findFirst().orElse("none");
            return heat.equals("SUPERHEATED") ? blaze.equals("seething") : !blaze.equals("none") && !blaze.equals("smouldering");
        }
        return true;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static List<Job> jobs(Level level, MachineKinds.Kind kind) {
        return CACHE.computeIfAbsent(kind, k -> {
            List<Job> out = new ArrayList<>();
            for (RecipeType<?> t : k.recipeTypes())
                for (Object o : level.getRecipeManager().getAllRecipesFor((RecipeType) t)) { Recipe<?> r = (Recipe<?>) o;
                    Job j = job(level, k, r);
                    if (j != null) out.add(j);
                }
            return out;
        });
    }

    private static Job job(Level level, MachineKinds.Kind kind, Recipe<?> r) {
        ItemStack result = r.getResultItem(level.registryAccess());
        if (result.isEmpty() || result.hasTag() || hasFluids(r)) return null;
        List<Ingredient> inputs = new ArrayList<>();
        if (r instanceof PressingRecipe pr) { for (PressingRecipe.Counted c : pr.inputs()) for (int i = 0; i < c.count(); i++) inputs.add(c.ingredient()); }
        else for (Ingredient in : r.getIngredients()) if (!in.isEmpty()) inputs.add(in);
        if (inputs.isEmpty()) return null;
        for (Ingredient in : inputs) { ItemStack[] opts = in.getItems(); if (opts.length == 0) return null; for (ItemStack o : opts) if (o.hasTag()) return null; }
        return new Job(kind, r, inputs, result.copy());
    }

    /** Create's recipes carry fluids and heat; read them by name so Create isn't needed to build this mod. */
    private static boolean hasFluids(Recipe<?> r) {
        for (String m : new String[]{"getFluidIngredients", "getFluidResults"}) {
            try { Object v = r.getClass().getMethod(m).invoke(r); if (v instanceof List<?> l && !l.isEmpty()) return true; }
            catch (ReflectiveOperationException ignored) {}
        }
        return false;
    }
    private static String heat(Recipe<?> r) {
        try { Object v = r.getClass().getMethod("getRequiredHeat").invoke(r); return v == null ? null : v.toString(); }
        catch (ReflectiveOperationException e) { return null; }
    }
}
