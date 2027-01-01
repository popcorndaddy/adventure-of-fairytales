package com.aof.industry.mail;

import com.aof.industry.Registry;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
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

/** A letter: blank ones open to write on ("To", "Text"), and one that's been sealed opens to read. */
public class LetterItem extends Item {
    public static final int LONGEST = 1000;
    public LetterItem(Properties p) { super(p); }
    public static boolean written(ItemStack s) { return s.getTag() != null && s.getTag().contains("Text"); }
    public static String get(ItemStack s, String k) { return s.getTag() == null ? "" : s.getTag().getString(k); }
    public static ItemStack write(String to, String from, String text) { ItemStack s = new ItemStack(Registry.LETTER.get()); CompoundTag t = s.getOrCreateTag(); t.putString("To", to); t.putString("From", from); t.putString("Text", text); return s; }
    @Override public int getMaxStackSize(ItemStack s) { return written(s) ? 1 : super.getMaxStackSize(s); }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h); if (l.isClientSide) DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.aof.industry.client.WriteScreen.letter(s, h));
        return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }
    @Override public Component getName(ItemStack s) { return written(s) ? Component.translatable("item.aof_industry.letter.to", get(s, "To")) : super.getName(s); }
    @Override public void appendHoverText(ItemStack s, Level l, List<Component> tip, TooltipFlag f) { tip.add((written(s) ? Component.translatable("item.aof_industry.letter.from", get(s, "From")) : Component.translatable("item.aof_industry.letter.blank")).withStyle(ChatFormatting.GRAY)); }
}
