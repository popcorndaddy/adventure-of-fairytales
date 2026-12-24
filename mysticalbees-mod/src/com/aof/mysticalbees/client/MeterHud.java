package com.aof.mysticalbees.client;

import com.aof.mysticalbees.sets.MeterRules;
import com.aof.mysticalbees.sets.SetRules.SetId;
import com.aof.mysticalbees.sets.SetWeapon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;

/**
 * Charge (storm cyan) or Souls (pale soul blue) as a short upright bar inside the left edge of the set weapon's hotbar
 * slot, like a durability bar standing up (owner, 24 Dec): the line in the hotbar gap was too thin to see, and the space
 * above the food row already holds the toughness row and the mana bar in this pack.
 */
public final class MeterHud implements IGuiOverlay {
    private static int charge, souls;
    private static float shownCharge, shownSouls;   // eased toward the real value so the bar slides

    public static void receive(int c, int s) { charge = c; souls = s; }

    public static void register(RegisterGuiOverlaysEvent e) { e.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "set_meter", new MeterHud()); }

    @Override public void render(ForgeGui gui, GuiGraphics g, float partial, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        if (p == null || mc.options.hideGui || p.isSpectator()) return;
        shownCharge += (charge - shownCharge) * 0.25f;
        shownSouls += (souls - shownSouls) * 0.25f;
        boolean[] hotbar = new boolean[9];
        for (int i = 0; i < 9; i++) hotbar[i] = p.getInventory().getItem(i).getItem() instanceof SetWeapon;
        boolean off = p.getOffhandItem().getItem() instanceof SetWeapon;
        int slot = MeterRules.meterSlot(p.getInventory().selected, hotbar, off);
        if (slot == MeterRules.NO_SLOT) return;
        SetId set = ((SetWeapon) (slot == MeterRules.OFFHAND ? p.getOffhandItem() : p.getInventory().getItem(slot)).getItem()).setId();
        boolean storm = set == SetId.STORM;
        float frac = storm ? shownCharge / MeterRules.CHARGE_MAX : shownSouls / MeterRules.SOULS_MAX;
        boolean full = storm ? charge >= MeterRules.CHARGE_MAX : souls >= MeterRules.SOULS_MAX;
        int cx = width / 2, x;
        if (slot != MeterRules.OFFHAND) x = cx - 90 + slot * 20;                   // inside the slot, left of the item
        else x = p.getMainArm() == HumanoidArm.LEFT ? cx + 91 + 9 : cx - 91 - 27;   // the offhand slot, either side
        int top = height - 21, h = 18;
        int rim = storm ? 0xFF14303E : 0xFF201230, empty = storm ? 0xFF0B1A22 : 0xFF120A1C;
        int fill = storm ? 0xFF5FCBFF : 0xFFB8F4F6, lit = storm ? 0xFFD6F4FF : 0xFFE9FFFF;
        if (full && (p.tickCount / 4) % 2 == 0) fill = lit;   // a gentle flicker when ready
        g.fill(x, top - 1, x + 4, top + h + 1, rim);
        g.fill(x + 1, top, x + 3, top + h, empty);
        int filled = Math.round(h * Math.max(0, Math.min(1, frac)));
        if (filled > 0) { g.fill(x + 1, top + h - filled, x + 3, top + h, fill); g.fill(x + 1, top + h - filled, x + 2, top + h, lit); }
    }
}
