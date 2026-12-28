package com.aof.mysticalbees.decor.work;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.ICondition;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * What the Hand Honey Spinner gets from each comb: the same as Productive Bees' centrifuge, read from the very same
 * recipe files (type productivebees:centrifuge, from Productive Bees, us and any other mod or datapack), so every comb
 * that spins in a centrifuge spins in the spinner and the two never disagree. Read straight from the json, so it needs
 * nothing from Productive Bees' code. Honey comes out as millibuckets; other fluids are left in the comb.
 */
public final class SpinnerRecipes extends SimpleJsonResourceReloadListener {
    public static final String TYPE = "productivebees:centrifuge";
    record Out(Ingredient item, int min, int max, int chance) {}
    public record Recipe(Ingredient comb, List<Out> items, int honey) {}
    static volatile List<Recipe> ALL = List.of();
    private final ICondition.IContext ctx;

    SpinnerRecipes(ICondition.IContext ctx) { super(new Gson(), "recipes"); this.ctx = ctx; }

    @SubscribeEvent public static void register(AddReloadListenerEvent e) { e.addListener(new SpinnerRecipes(e.getConditionContext())); }

    public static Recipe find(ItemStack comb) {
        for (Recipe r : ALL) if (r.comb.test(comb)) return r;
        return null;
    }

    /** Roll one comb's items, as the centrifuge does: each output by its chance in percent, between its min and max. */
    public static List<ItemStack> roll(Recipe r, RandomSource rand) {
        List<ItemStack> out = new ArrayList<>();
        for (Out o : r.items) {
            if (rand.nextInt(100) >= o.chance) continue;
            ItemStack[] m = o.item.getItems();
            if (m.length == 0) continue;
            int n = o.min + (o.max > o.min ? rand.nextInt(o.max - o.min + 1) : 0);
            if (n > 0) out.add(new ItemStack(m[0].getItem(), n));
        }
        return out;
    }

    @Override protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager rm, ProfilerFiller p) {
        List<Recipe> list = new ArrayList<>();
        for (JsonElement el : files.values()) {
            try {
                if (!el.isJsonObject()) continue;
                JsonObject j = el.getAsJsonObject();
                if (!TYPE.equals(GsonHelper.getAsString(j, "type", ""))) continue;
                if (!CraftingHelper.processConditions(j, "conditions", ctx)) continue;
                Ingredient comb = CraftingHelper.getIngredient(j.get("ingredient"), false);
                List<Out> items = new ArrayList<>();
                int honey = 0;
                for (JsonElement oe : GsonHelper.getAsJsonArray(j, "outputs", new com.google.gson.JsonArray())) {
                    JsonObject o = oe.getAsJsonObject();
                    if (o.has("item")) {
                        items.add(new Out(CraftingHelper.getIngredient(o.get("item"), false), GsonHelper.getAsInt(o, "min", 1),
                                GsonHelper.getAsInt(o, "max", GsonHelper.getAsInt(o, "min", 1)), GsonHelper.getAsInt(o, "chance", 100)));
                    } else if (o.has("fluid")) {
                        JsonObject f = o.getAsJsonObject("fluid");
                        String id = f.has("fluid") ? GsonHelper.getAsString(f, "fluid") : GsonHelper.getAsString(f, "tag", "");
                        if (id.endsWith(":honey") || id.endsWith("/honey")) honey += GsonHelper.getAsInt(o, "amount", 250);
                    }
                }
                list.add(new Recipe(comb, items, honey));
            } catch (RuntimeException ignored) {
                // a recipe for an item that isn't loaded, or a shape we don't know: the centrifuge alone handles it
            }
        }
        ALL = List.copyOf(list);
    }
}
