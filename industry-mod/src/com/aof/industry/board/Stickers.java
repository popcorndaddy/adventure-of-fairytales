package com.aof.industry.board;

import com.aof.industry.Registry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

import java.util.List;
import java.util.function.Consumer;

/** What goes on a Pin Board: shape stickers in any dye colour, picture stickers of any item, and Sticky Notes. */
public final class Stickers {
    private Stickers() {}
    public static final List<String> SHAPES = List.of("dot", "star", "heart", "arrow", "crown", "skull", "tick", "cross");
    public static DyeColor colour(ItemStack s, DyeColor or) { return s.getTag() != null && s.getTag().contains("Color") ? DyeColor.byName(s.getTag().getString("Color"), or) : or; }
    private static ItemStack coloured(ItemStack s, DyeColor c) { s.getOrCreateTag().putString("Color", c.getName()); return s; }

    /** Sneak and use it in the air to pick the shape. */
    public static class Shape extends Item {
        public Shape(Properties p) { super(p); }
        public static int shape(ItemStack s) { return s.getTag() == null ? 0 : Math.floorMod(s.getTag().getInt("Shape"), SHAPES.size()); }
        @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
            ItemStack s = p.getItemInHand(h); if (!p.isSecondaryUseActive()) return InteractionResultHolder.pass(s);
            if (!l.isClientSide) { int n = (shape(s) + 1) % SHAPES.size(); s.getOrCreateTag().putInt("Shape", n); p.displayClientMessage(Component.translatable("sticker.aof_industry." + SHAPES.get(n)), true); }
            return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
        }
        @Override public Component getName(ItemStack s) { return Component.translatable("item.aof_industry.sticker.named", Component.translatable("color.minecraft." + colour(s, DyeColor.RED).getName()), Component.translatable("sticker.aof_industry." + SHAPES.get(shape(s)))); }
        @Override public void appendHoverText(ItemStack s, Level l, List<Component> tip, TooltipFlag f) { tip.add(Component.translatable("item.aof_industry.sticker.tip").withStyle(ChatFormatting.GRAY)); }
    }
    public static class Picture extends Item {
        public Picture(Properties p) { super(p); }
        public static ItemStack of(ItemStack shown) { ItemStack s = new ItemStack(Registry.PICTURE_STICKER.get()); CompoundTag t = shown.copyWithCount(1).save(new CompoundTag()); s.getOrCreateTag().put("Shown", t); return s; }
        public static ItemStack shown(ItemStack s) { return s.getTag() == null ? ItemStack.EMPTY : ItemStack.of(s.getTag().getCompound("Shown")); }
        @Override public Component getName(ItemStack s) { ItemStack i = shown(s); return i.isEmpty() ? super.getName(s) : Component.translatable("item.aof_industry.picture_sticker.named", i.getHoverName()); }
        @Override public void initializeClient(Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> c) { c.accept(com.aof.industry.client.PictureStickerRenderer.extension()); }
    }
    public static class Note extends Item {
        public static final int LONGEST = 160;
        public Note(Properties p) { super(p); }
        public static String text(ItemStack s) { return s.getTag() == null ? "" : s.getTag().getString("Text"); }
        @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) { ItemStack s = p.getItemInHand(h); if (l.isClientSide) DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aof.industry.client.WriteScreen.note(s, h)); return InteractionResultHolder.sidedSuccess(s, l.isClientSide); }
        @Override public void appendHoverText(ItemStack s, Level l, List<Component> tip, TooltipFlag f) { String t = text(s); if (t.isEmpty()) tip.add(Component.translatable("item.aof_industry.sticky_note.blank").withStyle(ChatFormatting.GRAY)); else for (String x : t.split("\n")) tip.add(Component.literal(x).withStyle(ChatFormatting.GRAY)); }
    }
    /** A Sticker Base with a dye, or with anything else, which stays in the grid. A Sticky Note with a dye. */
    public static class Make extends CustomRecipe {
        public Make(ResourceLocation id, CraftingBookCategory c) { super(id, c); }
        private static int[] two(CraftingContainer g) { int base = -1, with = -1; for (int i = 0; i < g.getContainerSize(); i++) { ItemStack s = g.getItem(i); if (s.isEmpty()) continue; if (base < 0 && (s.is(Registry.STICKER_BASE.get()) || s.is(Registry.STICKY_NOTE.get()))) base = i; else if (with < 0) with = i; else return null; } return base < 0 || with < 0 ? null : new int[]{base, with}; }
        private static ItemStack result(CraftingContainer g) {
            int[] t = two(g); if (t == null) return ItemStack.EMPTY; ItemStack b = g.getItem(t[0]), w = g.getItem(t[1]); DyeColor d = DyeColor.getColor(w);
            if (b.is(Registry.STICKY_NOTE.get())) return d == null ? ItemStack.EMPTY : coloured(b.copyWithCount(1), d);
            if (w.is(Items.PAPER) || w.is(Registry.STICKER_BASE.get()) || w.is(Registry.STICKER.get()) || w.is(Registry.PICTURE_STICKER.get()) || w.is(Registry.STICKY_NOTE.get())) return ItemStack.EMPTY;
            return d != null ? coloured(new ItemStack(Registry.STICKER.get()), d) : Picture.of(w);
        }
        @Override public boolean matches(CraftingContainer g, Level l) { return !result(g).isEmpty(); }
        @Override public ItemStack assemble(CraftingContainer g, RegistryAccess r) { return result(g); }
        @Override public NonNullList<ItemStack> getRemainingItems(CraftingContainer g) { NonNullList<ItemStack> l = NonNullList.withSize(g.getContainerSize(), ItemStack.EMPTY); int[] t = two(g); if (t != null && result(g).is(Registry.PICTURE_STICKER.get())) l.set(t[1], g.getItem(t[1]).copyWithCount(1)); return l; }
        @Override public boolean canCraftInDimensions(int w, int h) { return w * h >= 2; }
        @Override public RecipeSerializer<?> getSerializer() { return Registry.STICKER_MAKING.get(); }
    }
}
