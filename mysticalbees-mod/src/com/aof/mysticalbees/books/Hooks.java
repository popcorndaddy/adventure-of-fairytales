// Copied from books-lib/src/com/aof/books by tools/book_style/sync_lib.py: edit it there, not here.
package com.aof.mysticalbees.books;

import net.minecraft.advancements.Advancement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientAdvancements;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Other mods the book talks to without depending on them at compile time: Patchouli (what the reader has
 * unlocked, its own book screen) and JEI (R and U on a hovered item). Each call fails quietly if the mod is missing
 * or has changed, and the book keeps working without that piece.
 */
public final class Hooks {
    private Hooks() {}

    // ---------------------------------------------------------------- advancements (locked entries)

    private static Method patchouliDone;
    private static boolean patchouliTried;

    /** Whether the reader has this advancement. Patchouli's own record first, the vanilla client copy second. */
    public static boolean done(String advancement) {
        if (advancement == null || advancement.isEmpty()) return true;
        if (!patchouliTried) {
            patchouliTried = true;
            try {
                patchouliDone = Class.forName("vazkii.patchouli.client.base.ClientAdvancements").getMethod("hasDone", String.class);
            } catch (ReflectiveOperationException | LinkageError e) {
                patchouliDone = null;
            }
        }
        if (patchouliDone != null) {
            try {
                return (Boolean) patchouliDone.invoke(null, advancement);
            } catch (ReflectiveOperationException | RuntimeException e) {
                patchouliDone = null;
            }
        }
        return vanillaDone(advancement);
    }

    private static Field progressField;

    @SuppressWarnings("unchecked")
    private static boolean vanillaDone(String advancement) {
        ClientPacketListener conn = Minecraft.getInstance().getConnection();
        ResourceLocation id = ResourceLocation.tryParse(advancement);
        if (conn == null || id == null) return false;
        ClientAdvancements ca = conn.getAdvancements();
        Advancement a = ca.getAdvancements().get(id);
        if (a == null) return false;
        try {
            if (progressField == null) {
                for (Field f : ClientAdvancements.class.getDeclaredFields()) {
                    if (Map.class.isAssignableFrom(f.getType())) { f.setAccessible(true); progressField = f; break; }
                }
            }
            if (progressField == null) return false;
            Object p = ((Map<Object, Object>) progressField.get(ca)).get(a);
            return p != null && (Boolean) p.getClass().getMethod("isDone").invoke(p);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    // ---------------------------------------------------------------- Patchouli's own book

    /** Opens a book in Patchouli's screen (the classic-book setting). False if Patchouli couldn't. */
    public static boolean openPatchouli(ResourceLocation book) {
        try {
            Object api = Class.forName("vazkii.patchouli.api.PatchouliAPI").getMethod("get").invoke(null);
            Class<?> iapi = Class.forName("vazkii.patchouli.api.PatchouliAPI$IPatchouliAPI");
            iapi.getMethod("openBookGUI", ResourceLocation.class).invoke(api, book);
            return true;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            BookModel.LOG.warn("couldn't open {} in Patchouli: {}", book, e.toString());
            return false;
        }
    }

    // ---------------------------------------------------------------- JEI

    /** Shows how to make (uses = false) or what uses (uses = true) this item in JEI. False if JEI isn't there. */
    public static boolean jei(ItemStack stack, boolean uses) {
        if (stack.isEmpty()) return false;
        try {
            Object rt = Class.forName("mezz.jei.common.Internal").getMethod("getJeiRuntime").invoke(null);
            Class<?> irt = Class.forName("mezz.jei.api.runtime.IJeiRuntime");
            Object helpers = irt.getMethod("getJeiHelpers").invoke(rt);
            Object focusFactory = Class.forName("mezz.jei.api.helpers.IJeiHelpers").getMethod("getFocusFactory").invoke(helpers);
            Class<?> roleC = Class.forName("mezz.jei.api.recipe.RecipeIngredientRole");
            Object role = roleC.getField(uses ? "INPUT" : "OUTPUT").get(null);
            Class<?> typeC = Class.forName("mezz.jei.api.ingredients.IIngredientType");
            Object itemType = Class.forName("mezz.jei.api.constants.VanillaTypes").getField("ITEM_STACK").get(null);
            Object focus = Class.forName("mezz.jei.api.recipe.IFocusFactory")
                    .getMethod("createFocus", roleC, typeC, Object.class).invoke(focusFactory, role, itemType, stack);
            Object gui = irt.getMethod("getRecipesGui").invoke(rt);
            Class<?> focusC = Class.forName("mezz.jei.api.recipe.IFocus");
            Class.forName("mezz.jei.api.runtime.IRecipesGui").getMethod("show", focusC).invoke(gui, focus);
            return true;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            return false;
        }
    }

    private static final java.util.Map<net.minecraft.world.item.Item, Boolean> SHOWN = new java.util.HashMap<>();

    /** Whether JEI has anything to show for this item: a way to make it, or a use. True when JEI can't be asked. */
    public static boolean known(ItemStack stack) {
        Boolean b = SHOWN.get(stack.getItem());
        if (b != null) return b;
        try {
            Object rt = Class.forName("mezz.jei.common.Internal").getMethod("getJeiRuntime").invoke(null);
            Class<?> irt = Class.forName("mezz.jei.api.runtime.IJeiRuntime");
            Object focusFactory = Class.forName("mezz.jei.api.helpers.IJeiHelpers").getMethod("getFocusFactory").invoke(irt.getMethod("getJeiHelpers").invoke(rt));
            Class<?> roleC = Class.forName("mezz.jei.api.recipe.RecipeIngredientRole"), typeC = Class.forName("mezz.jei.api.ingredients.IIngredientType");
            Object itemType = Class.forName("mezz.jei.api.constants.VanillaTypes").getField("ITEM_STACK").get(null);
            Object recipes = irt.getMethod("getRecipeManager").invoke(rt);
            boolean any = false;
            for (String r : new String[]{"OUTPUT", "INPUT"}) {
                Object focus = Class.forName("mezz.jei.api.recipe.IFocusFactory").getMethod("createFocus", roleC, typeC, Object.class)
                        .invoke(focusFactory, roleC.getField(r).get(null), itemType, stack);
                Object look = Class.forName("mezz.jei.api.recipe.IRecipeManager").getMethod("createRecipeCategoryLookup").invoke(recipes);
                Class<?> lookC = Class.forName("mezz.jei.api.recipe.IRecipeCategoriesLookup");
                lookC.getMethod("limitFocus", java.util.Collection.class).invoke(look, java.util.List.of(focus));
                any |= ((java.util.stream.Stream<?>) lookC.getMethod("get").invoke(look)).findAny().isPresent();
            }
            SHOWN.put(stack.getItem(), any);
            return any;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            return true;
        }
    }
}
