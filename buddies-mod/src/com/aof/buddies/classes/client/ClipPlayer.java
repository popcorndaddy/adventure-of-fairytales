package com.aof.buddies.classes.client;

import com.aof.buddies.BuddiesMod;
import com.aof.buddies.classes.PlayerClass;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Plays a recorded in-game clip of a path's ability: JPEG frames in assets/aof_buddies/clips/<path>/, decoded off the
 * render thread when the path is first shown, then streamed one frame at a time into a single texture.
 */
final class ClipPlayer {
    static final int FPS = 15;
    private static final Map<String, Clip> CLIPS = new HashMap<>();

    private static final class Clip {
        volatile List<NativeImage> frames;      // null while loading
        volatile boolean missing;
        DynamicTexture tex;
        ResourceLocation id;
        int w, h, last = -1;
    }

    /** Draws the clip into the box and returns how far through it is (0..1), or -1 if there's no clip (yet). */
    static float draw(GuiGraphics g, Minecraft mc, PlayerClass c, int x, int y, int w, int h, float time) {
        Clip clip = CLIPS.computeIfAbsent(c.id, ClipPlayer::load);
        if (clip.missing || clip.frames == null) return -1;
        if (clip.tex == null) {                                   // first draw on the render thread: make the texture
            NativeImage first = clip.frames.get(0);
            clip.w = first.getWidth(); clip.h = first.getHeight();
            clip.tex = new DynamicTexture(clip.w, clip.h, false);
            clip.id = new ResourceLocation(BuddiesMod.MODID, "dynamic/clip_" + c.id);
            mc.getTextureManager().register(clip.id, clip.tex);
        }
        int n = clip.frames.size(), f = (int) (time * FPS) % n;
        if (f != clip.last) {
            NativeImage px = clip.tex.getPixels();
            if (px != null) { px.copyFrom(clip.frames.get(f)); clip.tex.upload(); }
            clip.last = f;
        }
        // fill the box, cropping the clip's edges if the box is a different shape
        float boxRatio = (float) w / h, clipRatio = (float) clip.w / clip.h;
        int uw = clip.w, vh = clip.h, u = 0, v = 0;
        if (clipRatio > boxRatio) { uw = (int) (clip.h * boxRatio); u = (clip.w - uw) / 2; }
        else { vh = (int) (clip.w / boxRatio); v = (clip.h - vh) / 2; }
        g.blit(clip.id, x, y, w, h, u, v, uw, vh, clip.w, clip.h);
        return (float) f / n;
    }

    private static Clip load(String path) {
        Clip clip = new Clip();
        Minecraft mc = Minecraft.getInstance();
        Map<ResourceLocation, Resource> found = mc.getResourceManager().listResources("clips/" + path,
                rl -> rl.getNamespace().equals(BuddiesMod.MODID) && rl.getPath().endsWith(".jpg"));
        if (found.isEmpty()) { clip.missing = true; return clip; }
        List<ResourceLocation> names = new ArrayList<>(found.keySet());
        names.sort((a, b) -> a.getPath().compareTo(b.getPath()));
        CompletableFuture.runAsync(() -> {
            try {
                List<NativeImage> frames = new ArrayList<>(names.size());
                for (ResourceLocation rl : names) {
                    BufferedImage bi;
                    try (InputStream in = found.get(rl).open()) { bi = ImageIO.read(in); }
                    NativeImage img = new NativeImage(bi.getWidth(), bi.getHeight(), false);
                    for (int yy = 0; yy < bi.getHeight(); yy++)
                        for (int xx = 0; xx < bi.getWidth(); xx++) {
                            int argb = bi.getRGB(xx, yy);
                            img.setPixelRGBA(xx, yy, 0xFF000000 | ((argb & 0xFF) << 16) | (argb & 0xFF00) | ((argb >> 16) & 0xFF));
                        }
                    frames.add(img);
                }
                clip.frames = frames;
            } catch (Throwable t) {
                BuddiesMod.LOG.warn("Couldn't load the {} ability clip, using the drawn preview: {}", path, t.toString());
                clip.missing = true;
            }
        });
        return clip;
    }

    /** Free the textures and frames when the class screen closes. */
    static void release() {
        Minecraft mc = Minecraft.getInstance();
        for (Clip c : CLIPS.values()) {
            if (c.id != null) mc.getTextureManager().release(c.id);
            if (c.frames != null) c.frames.forEach(NativeImage::close);
        }
        CLIPS.clear();
    }

    private ClipPlayer() {}
}
