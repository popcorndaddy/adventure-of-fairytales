package com.aof.mysticalbees.client;

import com.aof.mysticalbees.sets.MeterRules;
import com.aof.mysticalbees.sets.SetArmor;
import com.aof.mysticalbees.sets.SetRules.SetId;
import com.aof.mysticalbees.sets.SetWeapon;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;

/** A thin meter in the gap between the hotbar and the experience bar: Charge (storm cyan) or Souls (pale soul blue). */
public final class MeterHud implements IGuiOverlay {
    private static int charge, souls;
    private static float shownCharge, shownSouls;   // eased toward the real value so the bar slides

    public static void receive(int c, int s) { charge = c; souls = s; }

    public static void register(RegisterGuiOverlaysEvent e) { e.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "set_meter", new MeterHud()); }

    /** Which set's meter to show: the held weapon decides, then two or more worn pieces. */
    static SetId which(Player p) {
        if (p.getMainHandItem().getItem() instanceof SetWeapon w) return w.setId();
        if (p.getOffhandItem().getItem() instanceof SetWeapon w) return w.setId();
        for (SetId s : SetId.values()) if (SetArmor.pieces(p, s) >= 2) return s;
        return null;
    }

    @Override public void render(ForgeGui gui, GuiGraphics g, float partial, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        if (p == null || mc.options.hideGui || p.isSpectator()) return;
        shownCharge += (charge - shownCharge) * 0.25f;
        shownSouls += (souls - shownSouls) * 0.25f;
        SetId set = which(p);
        if (set == null) return;
        boolean storm = set == SetId.STORM;
        float frac = storm ? shownCharge / MeterRules.CHARGE_MAX : shownSouls / MeterRules.SOULS_MAX;
        boolean full = storm ? charge >= MeterRules.CHARGE_MAX : souls >= MeterRules.SOULS_MAX;
        int x = width / 2 - 91 + 1, y = height - 24, w = 180;
        int rim = storm ? 0xFF14303E : 0xFF201230, fill = storm ? 0xFF5FCBFF : 0xFFB8F4F6, lit = storm ? 0xFFD6F4FF : 0xFFE9FFFF;
        if (full && (p.tickCount / 4) % 2 == 0) fill = lit;   // a gentle flicker when ready
        g.fill(x - 1, y, x + w + 1, y + 2, rim);
        int filled = Math.round(w * Math.max(0, Math.min(1, frac)));
        if (filled > 0) { g.fill(x, y, x + filled, y + 1, lit); g.fill(x, y + 1, x + filled, y + 2, fill); }
    }
}
