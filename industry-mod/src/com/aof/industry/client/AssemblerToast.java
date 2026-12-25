package com.aof.industry.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** The pop-up when an Assembler finishes a job (spec, owner 20 Dec 19:46): what was made and how many, with its icon. */
public final class AssemblerToast implements Toast {
    private final ItemStack item; private final int count;
    private AssemblerToast(ItemStack item, int count) { this.item = item; this.count = count; }
    public static void show(ItemStack item, int count) { Minecraft.getInstance().getToasts().addToast(new AssemblerToast(item, count)); }

    @Override public Visibility render(GuiGraphics g, ToastComponent tc, long time) {
        NoteToast.place(g, width());
        g.blit(TEXTURE, 0, 0, 0, 0, width(), height());                       // the dark achievement look (owner, 25 Dec)
        var font = tc.getMinecraft().font;
        g.drawString(font, Component.translatable("toast.aof_industry.assembler.title"), 30, 7, 0xFFFFFF00, false);
        g.drawString(font, Component.translatable("toast.aof_industry.assembler.made", count, item.getHoverName()), 30, 18, 0xFFFFFFFF, false);
        g.renderFakeItem(item, 8, 8);
        g.pose().popPose();
        return time >= 5000L ? Visibility.HIDE : Visibility.SHOW;
    }
}
