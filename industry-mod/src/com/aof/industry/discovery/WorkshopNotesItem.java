package com.aof.industry.discovery;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

import java.util.List;

/** What the artificer of a workshop left written down. "Workshop" says whose it is; the text is in the language file (notes.aof_industry.<workshop>.1, .2 ...). */
public class WorkshopNotesItem extends Item {
    public WorkshopNotesItem(Properties p) { super(p); }
    public static ItemStack of(Workshops.Kind k) { ItemStack s = new ItemStack(com.aof.industry.Registry.WORKSHOP_NOTES.get()); s.getOrCreateTag().putString("Workshop", k.id()); return s; }
    public static Workshops.Kind kind(ItemStack s) { return Workshops.Kind.of(s.getTag() == null ? "" : s.getTag().getString("Workshop")); }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h);
        if (l.isClientSide) DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aof.industry.client.NotesScreen.open(kind(s).id()));
        return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }
    @Override public void appendHoverText(ItemStack s, Level l, List<Component> tip, TooltipFlag f) { tip.add(Component.translatable("notes.aof_industry." + kind(s).id() + ".by").withStyle(ChatFormatting.GRAY)); }
}
