// Copied from books-lib/src/com/aof/books by tools/book_style/sync_lib.py: edit it there, not here.
package com.aof.mysticalbees.books;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.function.Consumer;

/**
 * Opens another mod's own guide from a page of our book, whether or not the reader owns that guide's item.
 * Every kind is reached by reflection, so a missing or changed mod only means the button says so.
 *
 * Kinds (the "kind" and "id" of an aof_guide page):
 *  - patchouli: a Patchouli book id (ours open in our own screen)
 *  - mantle: a static BookData field, "class#FIELD" (Tinkers' Construct's books)
 *  - ponder: Create's Ponder index (id unused)
 *  - screen: a Screen class with a no-argument constructor
 *  - stack_screen: "screenClass|item id": a Screen built from a fresh stack of that item
 *  - bestiary: Ice and Fire's bestiary with every page (id unused)
 *  - static: "class#method", a public static no-argument method (our own books that need the server)
 */
public final class Guides {
    private Guides() {}

    private static final String[] OUR_COPIES = {"com.aof.buddies.books", "com.aof.mysticalbees.books", "com.aof.industry.books"};

    /** Opens the guide; false if it couldn't be opened (the caller tells the reader). */
    public static boolean open(String kind, String id) {
        try {
            switch (kind) {
                case "patchouli" -> {
                    ResourceLocation rl = ResourceLocation.tryParse(id);
                    if (rl == null) return false;
                    if (BookClient.has(rl)) { BookClient.open(rl); return true; }
                    // our other mods carry their own copy of this engine; let the one that has the book open it
                    for (String pkg : OUR_COPIES) {
                        try {
                            Class<?> c = Class.forName(pkg + ".BookClient");
                            if ((Boolean) c.getMethod("has", ResourceLocation.class).invoke(null, rl)) {
                                c.getMethod("open", ResourceLocation.class).invoke(null, rl);
                                return true;
                            }
                        } catch (ReflectiveOperationException | LinkageError e) { /* that mod isn't here */ }
                    }
                    return Hooks.openPatchouli(rl);
                }
                case "mantle" -> {
                    String[] p = id.split("#", 2);
                    Object book = Class.forName(p[0]).getField(p[1]).get(null);
                    Consumer<String> keep = s -> {};
                    book.getClass().getMethod("openGui", Component.class, String.class, Consumer.class).invoke(book, Component.empty(), "", keep);
                    return true;
                }
                case "ponder" -> {
                    Object index = Class.forName("net.createmod.ponder.foundation.ui.PonderIndexScreen").getConstructor().newInstance();
                    Class<?> nav = Class.forName("net.createmod.catnip.gui.NavigatableSimiScreen");
                    Class.forName("net.createmod.catnip.gui.ScreenOpener").getMethod("transitionTo", nav).invoke(null, index);
                    return true;
                }
                case "screen" -> {
                    Screen s = (Screen) Class.forName(id).getConstructor().newInstance();
                    Minecraft.getInstance().setScreen(s);
                    return true;
                }
                case "stack_screen" -> {
                    String[] p = id.split("\\|", 2);
                    ItemStack stack = stack(p[1]);
                    if (stack.isEmpty()) return false;
                    Constructor<?> c = Class.forName(p[0]).getConstructor(ItemStack.class);
                    Minecraft.getInstance().setScreen((Screen) c.newInstance(stack));
                    return true;
                }
                case "bestiary" -> {
                    ItemStack stack = stack("iceandfire:bestiary");
                    if (stack.isEmpty()) return false;
                    Object[] pages = Class.forName("com.github.alexthe666.iceandfire.enums.EnumBestiaryPages").getEnumConstants();
                    int[] all = new int[pages.length];
                    for (int i = 0; i < all.length; i++) all[i] = i;
                    CompoundTag tag = stack.getOrCreateTag();
                    tag.putIntArray("Pages", all);
                    Constructor<?> c = Class.forName("com.github.alexthe666.iceandfire.client.gui.bestiary.GuiBestiary").getConstructor(ItemStack.class);
                    Minecraft.getInstance().setScreen((Screen) c.newInstance(stack));
                    return true;
                }
                case "static" -> {
                    String[] p = id.split("#", 2);
                    Method m = Class.forName(p[0]).getMethod(p[1]);
                    m.invoke(null);
                    return true;
                }
                default -> { return false; }
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            BookModel.LOG.warn("couldn't open the {} guide {}: {}", kind, id, e.toString());
            return false;
        }
    }

    private static ItemStack stack(String item) {
        ResourceLocation rl = ResourceLocation.tryParse(item);
        Item it = rl == null ? null : ForgeRegistries.ITEMS.getValue(rl);
        return it == null || ForgeRegistries.ITEMS.getKey(it).getPath().equals("air") ? ItemStack.EMPTY : new ItemStack(it);
    }
}
