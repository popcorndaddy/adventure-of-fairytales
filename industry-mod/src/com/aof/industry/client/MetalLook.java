package com.aof.industry.client;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * The colours of the metal on the anvil, taken from the real item's own texture: five tones, darkest to brightest,
 * worked into a small texture for the ingot shape (top, slopes, ends), and glowing by heat. Made once per item and heat
 * step, then reused. Matches tools/industry_art/ch1 (ingot3d.py and the hot-metal ramp).
 */
public final class MetalLook {
    private MetalLook() {}

    /** Texture rows: 0-7 the top (rim highlight and strike dents), 8-11 the long slopes, 12-15 the short ends. */
    public static final float TOP_V0 = 0f, TOP_V1 = 0.5f, SLOPE_V0 = 0.5f, SLOPE_V1 = 0.75f, END_V0 = 0.75f, END_V1 = 1f;
    public static final int HEAT_LEVELS = 10;
    private static final Map<ResourceLocation, int[]> PALETTES = new HashMap<>();
    private static final Map<String, ResourceLocation> TEXTURES = new HashMap<>();
    private static final int[][] GLOW = {{110, 22, 12}, {214, 74, 26}, {255, 158, 58}, {255, 226, 150}};
    private static final double[] GLOW_AT = {0.0, 0.45, 0.75, 1.0};
    private static final String[] DENTS = {"..........", "..x....x..", "....x.....", ".x.....x..", "......x...", "...x......", "........x.", ".........."};

    /** The texture for this item at this heat (0..1), made on first use. */
    public static ResourceLocation texture(ItemStack stack, double heat) {
        ResourceLocation sprite = spriteOf(stack);
        int h = (int) Math.round(Math.max(0, Math.min(1, heat)) * HEAT_LEVELS);
        String key = sprite + "#" + h;
        ResourceLocation loc = TEXTURES.get(key);
        if (loc != null) return loc;
        int[] pal = palette(sprite);
        NativeImage img = new NativeImage(16, 16, false);
        double k = h / (double) HEAT_LEVELS;
        for (int y = 0; y < 16; y++)
            for (int x = 0; x < 16; x++) {
                int c;
                if (y < 8) c = (y == 0 || x == 0) ? pal[4] : DENTS[y].charAt(x % 10) == 'x' ? pal[2] : pal[3];
                else if (y < 12) c = y == 8 ? pal[4] : mix(pal[3], pal[1], (y - 9) / 2.0);
                else c = y == 12 ? pal[3] : mix(pal[2], pal[0], (y - 13) / 2.0);
                img.setPixelRGBA(x, y, abgr(hot(c, k)));
            }
        loc = new ResourceLocation("aof_industry", "anvil_metal/" + Integer.toHexString(key.hashCode()));
        Minecraft.getInstance().getTextureManager().register(loc, new DynamicTexture(img));
        TEXTURES.put(key, loc);
        return loc;
    }

    /** The item's own middle-bright colour, for tinting pale models (crushed ore in a tray, say). */
    public static float[] tint(ItemStack stack) {
        int c = palette(spriteOf(stack))[3];
        return new float[]{(c >> 16 & 0xFF) / 255f, (c >> 8 & 0xFF) / 255f, (c & 0xFF) / 255f};
    }

    private static ResourceLocation spriteOf(ItemStack stack) {
        var model = Minecraft.getInstance().getItemRenderer().getModel(stack, null, null, 0);
        return model.getParticleIcon().contents().name();
    }

    /** Five tones from the item's texture file (opaque pixels sorted by brightness, at 4%, 30%, 55%, 80%, 97%). */
    private static int[] palette(ResourceLocation sprite) {
        return PALETTES.computeIfAbsent(sprite, s -> {
            int[] fallback = {0x3A3A3E, 0x6E6E74, 0xA0A0A6, 0xCFCFD4, 0xF2F2F4};
            var file = new ResourceLocation(s.getNamespace(), "textures/" + s.getPath() + ".png");
            try (var in = Minecraft.getInstance().getResourceManager().open(file); NativeImage img = NativeImage.read(in)) {
                java.util.List<Integer> px = new java.util.ArrayList<>();
                int w = img.getWidth(), hgt = Math.min(img.getHeight(), w);    // animated textures: the first frame
                for (int y = 0; y < hgt; y++) for (int x = 0; x < w; x++) {
                    int abgr = img.getPixelRGBA(x, y);
                    if ((abgr >>> 24) < 128) continue;
                    px.add((abgr & 0xFF) << 16 | (abgr >> 8 & 0xFF) << 8 | (abgr >> 16 & 0xFF));
                }
                if (px.isEmpty()) return fallback;
                px.sort(java.util.Comparator.comparingDouble(MetalLook::luma));
                double[] q = {0.04, 0.3, 0.55, 0.8, 0.97};
                int[] out = new int[5];
                for (int i = 0; i < 5; i++) out[i] = px.get(Math.min(px.size() - 1, (int) (q[i] * px.size())));
                return out;
            } catch (Exception e) {
                return fallback;
            }
        });
    }

    private static double luma(int rgb) { return (rgb >> 16 & 0xFF) * 0.3 + (rgb >> 8 & 0xFF) * 0.59 + (rgb & 0xFF) * 0.11; }
    private static int mix(int a, int b, double k) {
        k = Math.max(0, Math.min(1, k));
        int r = (int) ((a >> 16 & 0xFF) + ((b >> 16 & 0xFF) - (a >> 16 & 0xFF)) * k);
        int g = (int) ((a >> 8 & 0xFF) + ((b >> 8 & 0xFF) - (a >> 8 & 0xFF)) * k);
        int bl = (int) ((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * k);
        return r << 16 | g << 8 | bl;
    }
    /** The metal's own colour, pulled toward the hot-metal ramp by heat (each tone glows by its brightness). */
    private static int hot(int c, double k) {
        if (k <= 0) return c;
        double lum = ((c >> 16 & 0xFF) + (c >> 8 & 0xFF) + (c & 0xFF)) / 765.0;
        double g = Math.min(1, k * (0.55 + 0.45 * lum)), m = Math.min(1, k * 1.25);
        int i = 0; while (i < GLOW_AT.length - 2 && g > GLOW_AT[i + 1]) i++;
        double f = (g - GLOW_AT[i]) / (GLOW_AT[i + 1] - GLOW_AT[i]);
        int hr = (int) (GLOW[i][0] + (GLOW[i + 1][0] - GLOW[i][0]) * f), hg = (int) (GLOW[i][1] + (GLOW[i + 1][1] - GLOW[i][1]) * f),
                hb = (int) (GLOW[i][2] + (GLOW[i + 1][2] - GLOW[i][2]) * f);
        return mix(c, hr << 16 | hg << 8 | hb, m);
    }
    private static int abgr(int rgb) { return 0xFF000000 | (rgb & 0xFF) << 16 | (rgb >> 8 & 0xFF) << 8 | (rgb >> 16 & 0xFF); }
}
