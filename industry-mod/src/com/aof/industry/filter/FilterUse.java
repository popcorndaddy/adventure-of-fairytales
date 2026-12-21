package com.aof.industry.filter;

import com.aof.industry.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** What a click does to a filter that's clipped on, the same on belts and pipes. */
public final class FilterUse {
    private FilterUse() {}
    /** The result of a click on a filter. */
    public enum Done { ADDED, SWITCHED, REMOVED, TAKEN_OFF, NOTHING }

    /** {@code held} in hand: add it. Empty hand and sneaking: take off the last item, or the filter itself once it's empty. */
    public static Done click(ItemFilter f, Player p, ItemStack held) {
        if (!held.isEmpty() && !held.is(Registry.ITEM_FILTER.get())) {
            if (f.has(held.getItem())) {                         // the same item again: its family, or only itself
                if (com.aof.industry.sorting.Families.of(held.getItem()) == null) { p.displayClientMessage(Component.translatable("message.aof_industry.filter.already"), true); return Done.NOTHING; }
                f.toggle(held.getItem());
                p.displayClientMessage(Component.translatable("message.aof_industry.filter.takes", f.describe(held.getItem())), true);
                return Done.SWITCHED;
            }
            if (f.add(held)) { p.displayClientMessage(Component.translatable("message.aof_industry.filter.takes", f.describe(held.getItem())), true); return Done.ADDED; }
            p.displayClientMessage(Component.translatable("message.aof_industry.filter.full"), true);
            return Done.NOTHING;
        }
        if (held.isEmpty() && p.isShiftKeyDown()) return f.removeLast().isEmpty() ? Done.TAKEN_OFF : Done.REMOVED;
        return Done.NOTHING;
    }
    public static void sound(Level l, BlockPos p, Done d) {
        if (d == Done.ADDED) l.playSound(null, p, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.6f, 1.2f);
        else if (d == Done.SWITCHED) l.playSound(null, p, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 0.6f, 1.2f);
        else if (d == Done.REMOVED) l.playSound(null, p, SoundEvents.ITEM_FRAME_REMOVE_ITEM, SoundSource.BLOCKS, 0.6f, 1.2f);
        else if (d == Done.TAKEN_OFF) l.playSound(null, p, SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 0.6f, 1.3f);
    }
    public static void clipOn(Level l, BlockPos p, Player who, ItemStack held) {
        if (!who.getAbilities().instabuild) held.shrink(1);
        l.playSound(null, p, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.7f, 1.2f);
    }
    public static void giveBack(Player who) { who.getInventory().placeItemBackInInventory(new ItemStack(Registry.ITEM_FILTER.get())); }
}
