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
 * Charge (storm cyan), Souls (pale soul blue), Heat (ember orange), Frost (pale ice blue) or Bloom (leaf green) as a short upright bar inside the left edge of the set weapon's hotbar
 * slot, like a durability bar standing up (owner, 24 Dec): the line in the hotbar gap was too thin to see, and the space
 * above the food row already holds the toughness row and the mana bar in this pack.
 */
public final class MeterHud implements IGuiOverlay {
    private static int charge, souls, heat, frost, bloom;
    private static float shownCharge, shownSouls, shownHeat, shownFrost, shownBloom;   // eased toward the real value so the bar slides

    public static void receive(int c, int s, int h, int f, int b) { charge = c; souls = s; heat = h; frost = f; bloom = b; }

    public static void register(RegisterGuiOverlaysEvent e) { e.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "set_meter", new MeterHud()); }

    @Override public void render(ForgeGui gui, GuiGraphics g, float partial, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        if (p == null || mc.options.hideGui || p.isSpectator()) return;
        shownCharge += (charge - shownCharge) * 0.25f;
        shownSouls += (souls - shownSouls) * 0.25f;
        shownHeat += (heat - shownHeat) * 0.25f;
        shownFrost += (frost - shownFrost) * 0.25f;
        shownBloom += (bloom - shownBloom) * 0.25f;
        boolean[] hotbar = new boolean[9];
        for (int i = 0; i < 9; i++) hotbar[i] = p.getInventory().getItem(i).getItem() instanceof SetWeapon;
        boolean off = p.getOffhandItem().getItem() instanceof SetWeapon;
        int slot = MeterRules.meterSlot(p.getInventory().selected, hotbar, off);
        if (slot == MeterRules.NO_SLOT) return;
        SetId set = ((SetWeapon) (slot == MeterRules.OFFHAND ? p.getOffhandItem() : p.getInventory().getItem(slot)).getItem()).setId();
        float frac;
        boolean full;
        int rim, empty, fill, lit;
        switch (set) {
            case STORM -> { frac = shownCharge / MeterRules.CHARGE_MAX; full = charge >= MeterRules.CHARGE_MAX;
                rim = 0xFF14303E; empty = 0xFF0B1A22; fill = 0xFF5FCBFF; lit = 0xFFD6F4FF; }
            case SOUL -> { frac = shownSouls / MeterRules.SOULS_MAX; full = souls >= MeterRules.SOULS_MAX;
                rim = 0xFF201230; empty = 0xFF120A1C; fill = 0xFFB8F4F6; lit = 0xFFE9FFFF; }
            case FROST -> { frac = shownFrost / com.aof.mysticalbees.frost.FrostRules.FROST_MAX; full = frost >= com.aof.mysticalbees.frost.FrostRules.FROST_MAX;
                rim = 0xFF1C2A3C; empty = 0xFF0D1520; fill = 0xFF9CC8F2; lit = 0xFFEEF6FF; }
            case VERDANT -> { frac = shownBloom / com.aof.mysticalbees.verdant.VerdantRules.BLOOM_MAX; full = bloom >= com.aof.mysticalbees.verdant.VerdantRules.BLOOM_MAX;
                rim = 0xFF1E3313; empty = 0xFF0E1A09; fill = 0xFF7FCF4A; lit = 0xFFDDF7A6; }
            default -> { frac = shownHeat / com.aof.mysticalbees.ember.EmberRules.HEAT_MAX; full = heat >= com.aof.mysticalbees.ember.EmberRules.HEAT_MAX;
                rim = 0xFF3A1608; empty = 0xFF1E0B05; fill = 0xFFFF8A2A; lit = 0xFFFFD27A; }
        }
        int cx = width / 2, x;
        if (slot != MeterRules.OFFHAND) x = cx - 90 + slot * 20;                   // inside the slot, left of the item
        else x = p.getMainArm() == HumanoidArm.LEFT ? cx + 91 + 9 : cx - 91 - 27;   // the offhand slot, either side
        int top = height - 21, h = 18;
        if (full && (p.tickCount / 4) % 2 == 0) fill = lit;   // a gentle flicker when ready
        // 3 pixels wide (owner, 27 Dec: thinner than the old 4): a 1-pixel rim each side of a 1-pixel bar, its top pixel lit
        g.fill(x, top - 1, x + 3, top + h + 1, rim);
        g.fill(x + 1, top, x + 2, top + h, empty);
        int filled = Math.round(h * Math.max(0, Math.min(1, frac)));
        if (filled > 0) { g.fill(x + 1, top + h - filled, x + 2, top + h, fill); g.fill(x + 1, top + h - filled, x + 2, top + h - filled + 1, lit); }
    }
}
