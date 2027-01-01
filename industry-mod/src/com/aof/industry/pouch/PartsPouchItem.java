package com.aof.industry.pouch;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** The Parts Pouch (Chapter 1): 9 slots that only take parts (the aof_industry:parts tag). Right-click to open it. */
public class PartsPouchItem extends Item {
    /** The Void Pouch also takes parts its owner walks over. */
    public final boolean gathers;
    public PartsPouchItem(boolean gathers, Properties p) { super(p.stacksTo(1)); this.gathers = gathers; }

    /** Picking up a part with a Void Pouch on you puts it straight in the pouch. */
    public static void pickUp(net.minecraftforge.event.entity.player.EntityItemPickupEvent e) {
        ItemStack s = e.getItem().getItem(); Player p = e.getEntity();
        if (!PouchMenu.isPart(s) || p.containerMenu instanceof PouchMenu) return;
        int was = s.getCount();
        for (int i = 0; i < p.getInventory().getContainerSize() && !s.isEmpty(); i++) {
            ItemStack pouch = p.getInventory().getItem(i);
            if (pouch.getItem() instanceof PartsPouchItem it && it.gathers) s.setCount(PouchMenu.insert(pouch, s.copy()).getCount());
        }
        if (s.getCount() == was) return;
        p.level().playSound(null, p.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.2f, 1.6f);
        e.getItem().setItem(s); if (s.isEmpty()) { e.getItem().discard(); e.setCanceled(true); }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack stack = p.getItemInHand(hand);
        if (p instanceof ServerPlayer sp) {
            net.minecraftforge.network.NetworkHooks.openScreen(sp,
                    new SimpleMenuProvider((id, inv, pl) -> new PouchMenu(id, inv, hand), stack.getHoverName()),
                    buf -> buf.writeEnum(hand));
            level.playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.PLAYERS, 0.6f, 1.2f);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, Level l, List<Component> tip, TooltipFlag f) {
        int n = PouchMenu.count(s);
        tip.add(Component.translatable(gathers ? "tooltip.aof_industry.pouch.void" : "tooltip.aof_industry.pouch").withStyle(net.minecraft.ChatFormatting.GRAY));
        if (n > 0) tip.add(Component.translatable("tooltip.aof_industry.pouch.holds", n).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
    }
}
