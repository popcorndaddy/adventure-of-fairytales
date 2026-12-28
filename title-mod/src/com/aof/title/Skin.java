package com.aof.title;

import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.resources.ResourceLocation;

import java.io.FileInputStream;

/** Fetches the signed-in player's own skin and cape the way the game does, and hands their pixels to the figure. */
final class Skin {
    private Skin() {}

    static void load(Figure figure) {
        Minecraft mc = Minecraft.getInstance(); var profile = mc.getUser().getGameProfile(); var id = net.minecraft.core.UUIDUtil.getOrCreatePlayerUUID(profile);
        use(figure, DefaultPlayerSkin.getDefaultSkin(id), DefaultPlayerSkin.getSkinModelName(id).equals("slim"), false);
        String test = System.getProperty("aof.title.skin");             // for testing without signing in: a skin file
        if (test != null) {
            try (NativeImage im = NativeImage.read(new FileInputStream(test))) { figure.skin(im.makePixelArray(), Boolean.getBoolean("aof.title.slim")); return; } catch (Exception e) { TitleMod.LOG.warn("Test skin: {}", e.toString()); }
        }
        mc.getSkinManager().registerSkins(profile, (type, at, tex) -> RenderSystem.recordRenderCall(() -> {
            if (type == MinecraftProfileTexture.Type.SKIN) use(figure, at, "slim".equals(tex.getMetadata("model")), false);
            else if (type == MinecraftProfileTexture.Type.CAPE) use(figure, at, false, true);
        }), false);
    }
    private static void use(Figure figure, ResourceLocation at, boolean slim, boolean cape) {
        try {
            RenderSystem.bindTexture(Minecraft.getInstance().getTextureManager().getTexture(at).getId());
            int w = org.lwjgl.opengl.GL11.glGetTexLevelParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0, org.lwjgl.opengl.GL11.GL_TEXTURE_WIDTH), h = org.lwjgl.opengl.GL11.glGetTexLevelParameteri(org.lwjgl.opengl.GL11.GL_TEXTURE_2D, 0, org.lwjgl.opengl.GL11.GL_TEXTURE_HEIGHT);
            int rows = cape ? 32 : 64; if (w < 64 || w % 64 != 0 || h != w / 64 * rows) { TitleMod.LOG.info("Skin picture {} is {}x{}, not used", at, w, h); return; }
            try (NativeImage im = new NativeImage(w, h, false)) {
                im.downloadTexture(0, false); int k = w / 64; int[] px = new int[64 * rows];
                for (int y = 0; y < rows; y++) for (int x = 0; x < 64; x++) { int p = im.getPixelRGBA(x * k + k / 2, y * k + k / 2); px[y * 64 + x] = p & 0xFF00FF00 | (p & 255) << 16 | p >> 16 & 255; }
                if (cape) figure.cape(px); else figure.skin(px, slim);
            }
        } catch (RuntimeException e) { TitleMod.LOG.warn("Couldn't read skin picture {}", at, e); }
    }
}
