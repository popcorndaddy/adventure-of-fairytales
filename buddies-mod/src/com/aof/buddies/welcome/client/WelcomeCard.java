package com.aof.buddies.welcome.client;

import com.aof.buddies.BuddiesMod;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * Draws the "Welcome to Fairytale" title card over the world, about seven seconds long, timed to the fanfare
 * (tools/sound/welcome_fanfare.py): the build-up 0-2.2 s, the orchestra lands at 2.2 s (the title is fully in and a
 * light runs across it), a lift and the home chord, then everything fades by 7 s.
 * Textures: tools/art/welcome_card.py; the logo is cut from the pack's title art (config/fancymenu/assets). The same layout is mocked for previews in tools/art/welcome_card_preview.py.
 */
public final class WelcomeCard {
    private WelcomeCard() {}

    static final ResourceLocation CROWN = new ResourceLocation(BuddiesMod.MODID, "textures/gui/welcome/crown.png");
    static final ResourceLocation DIVIDER = new ResourceLocation(BuddiesMod.MODID, "textures/gui/welcome/divider.png");
    static final ResourceLocation LOGO = new ResourceLocation(BuddiesMod.MODID, "textures/gui/welcome/logo.png");
    static final int LOGO_W = 910, LOGO_H = 276;
    static final ResourceLocation VIGNETTE = new ResourceLocation(BuddiesMod.MODID, "textures/gui/welcome/vignette.png");
    static final ResourceLocation FANFARE = new ResourceLocation(BuddiesMod.MODID, "welcome.fanfare");
    static final int CROWN_W = 35, CROWN_H = 22, DIV_W = 137, DIV_H = 7, VIG_W = 256, VIG_H = 144;
    static final float LENGTH = 7.0f, HIT = 2.2f, OUT = 5.6f;

    private static long startNanos = -1;
    private static long seed;

    public static void init(IEventBus mod) {
        mod.addListener((RegisterGuiOverlaysEvent e) -> e.registerAboveAll("welcome_card", (gui, g, partial, w, h) -> render(g, w, h)));
    }

    /** Plays the card now (from the server's packet). */
    public static void start() {
        Minecraft mc = Minecraft.getInstance();
        startNanos = System.nanoTime();
        seed = startNanos;
        mc.getMusicManager().stopPlaying();   // the fanfare plays alone; the game's music returns on its own later
        // relative + no attenuation: played at the listener, so it follows the player
        mc.getSoundManager().play(new SimpleSoundInstance(FANFARE, SoundSource.MASTER, 1f, 1f, RandomSource.create(),
                false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
    }

    // ---- easing
    static float clamp(float v) { return v < 0 ? 0 : v > 1 ? 1 : v; }
    static float smooth(float v) { v = clamp(v); return v * v * (3 - 2 * v); }
    /** 0 -> 1 between a and b, eased. */
    static float in(float t, float a, float b) { return smooth((t - a) / (b - a)); }
    /** How visible something is: fades in a..b, out over OUT..LENGTH. */
    static float vis(float t, float a, float b) { return in(t, a, b) * (1 - in(t, OUT, LENGTH)); }
    static int argb(float a, int rgb) { return Math.max(5, Math.round(clamp(a) * 255)) << 24 | rgb; }

    static void render(GuiGraphics g, int w, int h) {
        if (startNanos < 0) return;
        float t = (System.nanoTime() - startNanos) / 1e9f;
        if (t > LENGTH) { startNanos = -1; return; }
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) return;
        Font font = mc.font;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();

        // vignette: the edges of the world darken, the middle stays visible
        float v = in(t, 0, 1.2f) * (1 - in(t, OUT + .2f, LENGTH));
        g.setColor(1, 1, 1, v);
        g.blit(VIGNETTE, 0, 0, w, h, 0, 0, VIG_W, VIG_H, VIG_W, VIG_H);
        g.setColor(1, 1, 1, 1);

        // sizes: the logo as wide as fits (up to 300 GUI px); the pixel ornaments at whole scales
        int lw = Math.min(300, w - 60), lh = Math.round(lw * (float) LOGO_H / LOGO_W);
        int o = w >= 400 ? 2 : 1;
        int block = CROWN_H + 8 + 9 + 4 + lh + 6 + DIV_H * o + 6 + 9;
        int cx = w / 2, top = (h - block) / 2 - 6;
        int rise = Math.round((1 - in(t, 0.2f, 2.2f)) * 6);   // everything settles a few pixels upward as it arrives

        // the crown
        float ac = vis(t, 0.4f, 1.6f);
        g.setColor(1, 1, 1, ac);
        g.blit(CROWN, cx - CROWN_W / 2, top + rise, CROWN_W, CROWN_H, 0, 0, CROWN_W, CROWN_H, CROWN_W, CROWN_H);
        g.setColor(1, 1, 1, 1);

        // "Welcome to"
        float aw = vis(t, 0.8f, 1.8f);
        int wy = top + CROWN_H + 8;
        drawScaled(g, font, Component.literal("Welcome to"), cx, wy + rise, 1.5f, argb(aw, 0xEBDDBA), argb(aw * .8f, 0x2A1A08));

        // the pack's logo, fully in on the downbeat
        float at = vis(t, 1.4f, HIT);
        int lx = cx - lw / 2, ly = wy + 13 + rise;
        mc.getTextureManager().getTexture(LOGO).setFilter(true, false);   // painted art, not pixel art: smooth scaling
        g.setColor(1, 1, 1, at);
        g.blit(LOGO, lx, ly, lw, lh, 0, 0, LOGO_W, LOGO_H, LOGO_W, LOGO_H);
        // a light runs across it on the downbeat (the logo drawn again, added on top, inside a moving band)
        float sweep = (t - HIT) / 0.9f;
        if (sweep > 0 && sweep < 1) {
            int band = 40;
            int bx = lx - band + Math.round((lw + 2 * band) * smooth(sweep));
            float sa = (float) Math.sin(Math.PI * sweep) * .55f;
            g.enableScissor(bx, ly, bx + band, ly + lh);
            RenderSystem.blendFunc(com.mojang.blaze3d.platform.GlStateManager.SourceFactor.SRC_ALPHA, com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE);
            g.setColor(1, .95f, .8f, sa);
            g.blit(LOGO, lx, ly, lw, lh, 0, 0, LOGO_W, LOGO_H, LOGO_W, LOGO_H);
            RenderSystem.defaultBlendFunc();
            g.disableScissor();
        }
        g.setColor(1, 1, 1, 1);

        // the gold rule opens out from its gem
        float ad = 1 - in(t, OUT, LENGTH);
        float open = in(t, HIT - .2f, HIT + .5f);
        int dw = DIV_W * o, dh = DIV_H * o, dy = ly + lh + 6 - rise;
        int half = Math.round(dw / 2f * open);
        if (half > 0) {
            g.enableScissor(cx - half, dy, cx + half, dy + dh);
            g.setColor(1, 1, 1, ad);
            g.blit(DIVIDER, cx - dw / 2, dy, dw, dh, 0, 0, DIV_W, DIV_H, DIV_W, DIV_H);
            g.setColor(1, 1, 1, 1);
            g.disableScissor();
        }

        // the line under it
        float as = vis(t, 2.6f, 3.3f);
        Component sub = Component.literal("an old book, a lost road, a crown").withStyle(Style.EMPTY.withItalic(true));
        drawScaled(g, font, sub, cx, dy + dh + 6, 1f, argb(as, 0xDCCDF2), argb(as * .8f, 0x1C1030));

        motes(g, cx, ly + lh / 2, lw, t);
        RenderSystem.disableBlend();
    }

    /** Centred text at a (possibly fractional) scale, with a drop shadow one scaled pixel down-right. */
    static void drawScaled(GuiGraphics g, Font font, Component c, int cx, int y, float scale, int col, int shadow) {
        if ((col >>> 24) <= 5) return;
        var pose = g.pose();
        pose.pushPose();
        pose.translate(cx - font.width(c) * scale / 2f, y, 0);
        pose.scale(scale, scale, 1);
        g.drawString(font, c, 1, 1, shadow, false);
        g.drawString(font, c, 0, 0, col, false);
        pose.popPose();
    }

    /** Gold motes drifting up around the title, twinkling; more of them after the downbeat. */
    static void motes(GuiGraphics g, int cx, int cy, int width, float t) {
        RandomSource r = RandomSource.create(seed);
        int n = 46;
        for (int i = 0; i < n; i++) {
            float born = i < 14 ? r.nextFloat() * HIT : HIT - .3f + r.nextFloat() * 3f;
            float life = 1.6f + r.nextFloat() * 1.6f;
            float x0 = (r.nextFloat() - .5f) * (width + 120);
            float y0 = (r.nextFloat() - .3f) * 90;
            float drift = 14 + r.nextFloat() * 18;
            float phase = r.nextFloat() * 6.28f;
            boolean big = r.nextFloat() < .22f;
            float age = (t - born) / life;
            if (age < 0 || age > 1) continue;
            float a = (float) Math.sin(Math.PI * age) * (.55f + .45f * (float) Math.sin(t * 7 + phase)) * (1 - in(t, OUT, LENGTH));
            int x = cx + Math.round(x0 + (float) Math.sin(t * 1.3f + phase) * 3);
            int y = cy + Math.round(y0 - drift * age);
            int col = argb(a, big ? 0xFFF1B8 : 0xF2C96A);
            g.fill(x, y, x + 1, y + 1, col);
            if (big) {
                int arm = argb(a * .5f, 0xF2C96A);
                g.fill(x - 1, y, x, y + 1, arm); g.fill(x + 1, y, x + 2, y + 1, arm);
                g.fill(x, y - 1, x + 1, y, arm); g.fill(x, y + 1, x + 1, y + 2, arm);
            }
        }
    }
}
