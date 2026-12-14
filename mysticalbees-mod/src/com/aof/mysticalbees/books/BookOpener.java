// Copied from books-lib/src/com/aof/books by tools/book_style/sync_lib.py: edit it there, not here.
package com.aof.mysticalbees.books;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.Set;

/**
 * Opens our book screen in place of Patchouli's for the books a mod names here. The item stays Patchouli's guide
 * book (with its "patchouli:book" tag), so recipes, creative tabs, KubeJS and the classic-book setting keep working.
 *
 * The right-click is stopped on both sides: the server would otherwise tell the client to open Patchouli's screen.
 * The client then opens ours, or Patchouli's own when the reader has chosen the classic book.
 */
public final class BookOpener {
    private BookOpener() {}

    private static final ResourceLocation GUIDE_BOOK = new ResourceLocation("patchouli", "guide_book");
    private static final Set<String> BOOKS = new HashSet<>();
    private static boolean listening;

    /** Call from the mod's constructor, on both sides. */
    public static synchronized void intercept(ResourceLocation patchouliBook) {
        BOOKS.add(patchouliBook.toString());
        if (!listening) {
            listening = true;
            MinecraftForge.EVENT_BUS.addListener(BookOpener::onRightClick);
        }
    }

    /** The book this stack is, if it's one of ours; null otherwise. */
    public static ResourceLocation bookOf(ItemStack stack) {
        if (stack.isEmpty() || !GUIDE_BOOK.equals(ForgeRegistries.ITEMS.getKey(stack.getItem()))) return null;
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains("patchouli:book")) return null;
        String id = tag.getString("patchouli:book");
        return BOOKS.contains(id) ? ResourceLocation.tryParse(id) : null;
    }

    private static void onRightClick(PlayerInteractEvent.RightClickItem e) {
        ResourceLocation id = bookOf(e.getItemStack());
        if (id == null) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getLevel().isClientSide()) DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> BookClient.open(id));
    }
}
