package com.aof.industry.vat;

import com.aof.industry.Industry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.Tags;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Every recipe the Mixing Vat can run, read from the game's own recipe list (owner, 21 Dec 20:46): Create's mixing, Farmer's
 * Delight's cooking pot, dyeing as vanilla crafts it, and our own {@code aof_industry:vat_mixing} recipes. Brewing is done
 * apart, through Forge's brewing registry (MixingVatBlockEntity). Create and Farmer's Delight aren't needed to build this mod:
 * their recipes are read by name, as the Assembler's MachineBook does.
 *
 * <p>Left out: anything that would melt or alloy metal (outputs in {@code aof_industry:vat_denied}, item or fluid, or any fluid
 * named molten), Create's superheated recipes, recipes needing more than one fluid or making more than one fluid.
 */
public final class VatRecipes {
    private VatRecipes() {}

    public static final TagKey<Item> DENIED_ITEMS = ItemTags.create(new ResourceLocation(Industry.MODID, "vat_denied"));
    public static final TagKey<Fluid> DENIED_FLUIDS = FluidTags.create(new ResourceLocation(Industry.MODID, "vat_denied"));
    /** Plain steam: food, and anything with no colour of its own. */
    public static final int STEAM = 0xE6E6E6;
    public static final int BROTH = 0x9A6A3A;

    public enum Kind { MIXING, COOKING, DYEING, OWN }
    /** A fluid a recipe needs: what fits, how much, and whether it is used up (dyeing only needs water in the vat). */
    public record FluidNeed(Predicate<FluidStack> fits, int amount, boolean usedUp) {}
    /** A result, with Create's chance (1 for a sure one). */
    public record Out(ItemStack stack, float chance) {}
    /**
     * One recipe as the vat runs it. {@code batch}: run as many copies at once as the contents allow (dyeing, as a crafting
     * grid can be shift-clicked); otherwise one at a time, like the machine it comes from.
     */
    public record Job(Kind kind, ResourceLocation id, List<VatRules.Slot<ItemStack>> slots, FluidNeed fluid, List<Out> outputs,
                      FluidStack fluidOut, boolean heat, int ticks, ItemStack container, boolean batch, int smoke, int brew) {}

    private static RecipeManager builtFor;
    private static List<Job> cache = List.of();

    /** Every job, worked out once per recipe reload. */
    public static List<Job> all(RecipeManager rm, RegistryAccess ra) {
        if (builtFor == rm) return cache;
        List<Job> out = new ArrayList<>();
        if (ServerConfig.VAT_MIXING.get()) read(rm, "create:mixing", r -> mixing(r, ra), out);
        if (ServerConfig.VAT_COOKING.get()) read(rm, "farmersdelight:cooking", r -> cooking(r, ra), out);
        if (ServerConfig.VAT_DYEING.get()) for (CraftingRecipe r : rm.getAllRecipesFor(RecipeType.CRAFTING)) add(out, dyeing(r, ra));
        for (VatRecipe r : rm.getAllRecipesFor(com.aof.industry.Registry.VAT_MIXING.get())) add(out, own(r));
        builtFor = rm; cache = List.copyOf(out);
        return cache;
    }
    private static void add(List<Job> out, Job j) { if (j != null) out.add(j); }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void read(RecipeManager rm, String type, java.util.function.Function<Recipe<?>, Job> f, List<Job> out) {
        RecipeType<?> t = ForgeRegistries.RECIPE_TYPES.getValue(new ResourceLocation(type));
        if (t == null) return;
        for (Object o : rm.getAllRecipesFor((RecipeType) t)) {
            try { add(out, f.apply((Recipe<?>) o)); }
            catch (RuntimeException e) { /* a recipe another mod shapes differently: leave it out */ }
        }
    }

    private static List<VatRules.Slot<ItemStack>> slots(List<Ingredient> ins) {
        List<VatRules.Slot<ItemStack>> s = new ArrayList<>();
        for (Ingredient in : ins) if (!in.isEmpty()) { if (in.getItems().length == 0) return null; s.add(new VatRules.Slot<>(in::test, 1)); }
        return s;
    }
    static boolean denied(ItemStack s) { return s.is(DENIED_ITEMS); }
    static boolean denied(FluidStack f) {
        if (f.isEmpty()) return false;
        ResourceLocation id = ForgeRegistries.FLUIDS.getKey(f.getFluid());
        return f.getFluid().is(DENIED_FLUIDS) || id != null && id.getPath().contains("molten");
    }

    // ---- Create's mixing (read by name) ----
    private static Job mixing(Recipe<?> r, RegistryAccess ra) {
        VatRules.Heat heat = VatRules.createHeat(String.valueOf(call(r, "getRequiredHeat")));
        if (heat == VatRules.Heat.TOO_HOT) return null;
        List<VatRules.Slot<ItemStack>> slots = slots(r.getIngredients());
        if (slots == null) return null;
        FluidNeed fluid = null;
        if (call(r, "getFluidIngredients") instanceof List<?> fl && !fl.isEmpty()) {
            if (fl.size() > 1) return null;
            Object fi = fl.get(0);
            int amount = ((Number) call(fi, "getRequiredAmount")).intValue();
            fluid = new FluidNeed(fs -> test(fi, fs), amount, true);
        }
        if (slots.isEmpty() && fluid == null) return null;
        List<Out> outs = new ArrayList<>();
        if (call(r, "getRollableResults") instanceof List<?> rl) for (Object po : rl) {
            ItemStack st = (ItemStack) call(po, "getStack"); float ch = ((Number) call(po, "getChance")).floatValue();
            if (st != null && !st.isEmpty()) outs.add(new Out(st.copy(), ch));
        } else { ItemStack st = r.getResultItem(ra); if (!st.isEmpty()) outs.add(new Out(st.copy(), 1)); }
        FluidStack fout = FluidStack.EMPTY;
        if (call(r, "getFluidResults") instanceof List<?> fr && !fr.isEmpty()) {
            if (fr.size() > 1) return null;
            fout = ((FluidStack) fr.get(0)).copy();
        }
        if (outs.isEmpty() && fout.isEmpty()) return null;
        for (Out o : outs) if (denied(o.stack())) return null;
        if (denied(fout)) return null;
        int d = call(r, "getProcessingDuration") instanceof Number n ? n.intValue() : 0;
        ItemStack main = outs.isEmpty() ? ItemStack.EMPTY : outs.get(0).stack();
        return new Job(Kind.MIXING, r.getId(), slots, fluid, outs, fout, heat == VatRules.Heat.NEEDED, Math.max(40, d > 0 ? d : 100),
                ItemStack.EMPTY, false, colourOf(main), -1);
    }
    private static boolean test(Object ingredient, FluidStack fs) {
        try { return (Boolean) ingredient.getClass().getMethod("test", FluidStack.class).invoke(ingredient, fs); }
        catch (ReflectiveOperationException e) { return false; }
    }

    // ---- Farmer's Delight's cooking pot (read by name): always needs heat, as the pot does ----
    private static Job cooking(Recipe<?> r, RegistryAccess ra) {
        List<VatRules.Slot<ItemStack>> slots = slots(r.getIngredients());
        ItemStack result = r.getResultItem(ra);
        if (slots == null || slots.isEmpty() || result.isEmpty() || denied(result)) return null;
        ItemStack container = call(r, "getOutputContainer") instanceof ItemStack c ? c.copy() : ItemStack.EMPTY;
        int t = call(r, "getCookTime") instanceof Number n ? n.intValue() : 200;
        return new Job(Kind.COOKING, r.getId(), slots, null, List.of(new Out(result.copy(), 1)), FluidStack.EMPTY, true, Math.max(20, t),
                container, false, STEAM, BROTH);
    }

    // ---- dyeing, as vanilla crafts it: needs water in the vat, which it doesn't use up ----
    private static Job dyeing(CraftingRecipe r, RegistryAccess ra) {
        if (r.isSpecial()) return null;
        ItemStack result = r.getResultItem(ra);
        if (result.isEmpty() || result.hasTag() || denied(result)) return null;
        List<Set<Item>> inputs = new ArrayList<>(); DyeColor colour = null;
        for (Ingredient in : r.getIngredients()) {
            if (in.isEmpty()) continue;
            Set<Item> items = new HashSet<>();
            for (ItemStack s : in.getItems()) { items.add(s.getItem()); if (colour == null && isDye(s.getItem())) colour = DyeColor.getColor(s); }
            inputs.add(items);
        }
        if (colour == null || !VatRules.isDyeing(inputs, VatRecipes::isDye, result.getItem(), result.getCount())) return null;
        int rgb = rgb(colour.getTextureDiffuseColors());
        return new Job(Kind.DYEING, r.getId(), slots(r.getIngredients()), new FluidNeed(fs -> fs.getFluid().isSame(Fluids.WATER), 1, false),
                List.of(new Out(result.copy(), 1)), FluidStack.EMPTY, false, ServerConfig.VAT_DYE_TICKS.get(), ItemStack.EMPTY, true, rgb, rgb);
    }
    static boolean isDye(Item i) { return i instanceof DyeItem || new ItemStack(i).is(Tags.Items.DYES); }

    // ---- our own recipes ----
    private static Job own(VatRecipe r) {
        if (r.result().isEmpty() && r.fluidResult().isEmpty()) return null;
        List<VatRules.Slot<ItemStack>> slots = new ArrayList<>();
        for (VatRecipe.Counted c : r.inputs()) slots.add(new VatRules.Slot<>(c.ingredient()::test, c.count()));
        FluidNeed fluid = r.fluid().isEmpty() ? null : new FluidNeed(fs -> fs.getFluid().isSame(r.fluid().getFluid()), r.fluid().getAmount(), true);
        if (!r.result().isEmpty() && denied(r.result()) || denied(r.fluidResult())) return null;
        int smoke = r.colour() >= 0 ? r.colour() : colourOf(r.result());
        return new Job(Kind.OWN, r.getId(), slots, fluid, r.result().isEmpty() ? List.of() : List.of(new Out(r.result().copy(), 1)),
                r.fluidResult().copy(), r.heat(), r.ticks(), ItemStack.EMPTY, false, smoke, r.colour());
    }

    /** The smoke colour for something made: a block's map colour, food and the rest plain steam. */
    static int colourOf(ItemStack s) {
        if (s.isEmpty() || s.isEdible()) return STEAM;
        if (s.getItem() instanceof DyeItem d) return rgb(d.getDyeColor().getTextureDiffuseColors());
        if (s.getItem() instanceof BlockItem b) { int c = b.getBlock().defaultMapColor().col; return c == 0 ? STEAM : c; }
        return STEAM;
    }
    static int rgb(float[] c) { return ((int) (c[0] * 255) << 16) | ((int) (c[1] * 255) << 8) | (int) (c[2] * 255); }

    private static Object call(Object o, String m) {
        try { return o.getClass().getMethod(m).invoke(o); }
        catch (ReflectiveOperationException | RuntimeException e) { return null; }
    }
}
