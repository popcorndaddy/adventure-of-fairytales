package com.aof.title;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

@Mod("aof_title")
public final class TitleMod {
    static final Logger LOG = LogUtils.getLogger();

    public TitleMod() { if (FMLEnvironment.dist == Dist.CLIENT) Client.init(); }

    private static final class Client {
        static void init() {
            ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, Config.SPEC, "aof_title-client.toml");
            FMLJavaModLoadingContext.get().getModEventBus().addListener((RegisterShadersEvent e) -> {
                try { e.registerShader(new ShaderInstance(e.getResourceProvider(), new ResourceLocation("aof_title", "soft"), DefaultVertexFormat.POSITION_TEX_COLOR), x -> Scene.soft = x); } catch (IOException x) { LOG.warn("No soft shader for the title screen; glows will have edges", x); }
            });
            MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, Client::opening);
            MinecraftForge.EVENT_BUS.addListener(Client::splash);
            MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn e) -> Scene.unload());      // give the memory back while playing
        }
        /** Minecraft's own yellow splash text, moved off the letters to hang from the lower right corner of our logo. */
        private static void splash(ScreenEvent.Render.Post e) {
            if (!(e.getScreen() instanceof TitleScreen screen) || splash == null || shown < .05f || !Config.ENABLED.get()) return;
            double fit = Math.max(screen.width / 1920.0, screen.height / 1080.0), x = screen.width / 2.0 + (1420 - 960) * fit, y = screen.height / 2.0 + (268 - 540) * fit;
            GuiGraphics g = e.getGuiGraphics(); g.pose().pushPose(); g.pose().translate(x - (screen.width / 2.0 + 123), y - 69, 0);     // where Minecraft would draw it
            splash.render(g, screen.width, Minecraft.getInstance().font, Mth.ceil(Math.min(1, shown) * 255) << 24); g.pose().popPose();
        }
        /** Takes the place of the spinning panorama, so the logo, buttons and everything else stay Minecraft's own. */
        private static void opening(ScreenEvent.Opening e) {
            if (!(e.getNewScreen() instanceof TitleScreen screen) || !Config.ENABLED.get()) return;
            if (e.getCurrentScreen() != screen) splash = Minecraft.getInstance().getSplashManager().getSplash();
            try {
                for (Field f : TitleScreen.class.getDeclaredFields()) if (f.getType() == PanoramaRenderer.class && !Modifier.isStatic(f.getModifiers())) {
                    f.setAccessible(true); if (!(f.get(screen) instanceof Backdrop)) f.set(screen, new Backdrop((PanoramaRenderer) f.get(screen)));
                }
            } catch (ReflectiveOperationException | RuntimeException x) { LOG.error("Couldn't set up the campfire title screen", x); }
        }
    }

    private static SplashRenderer splash; private static float shown;

    private static final class Backdrop extends PanoramaRenderer {
        private final PanoramaRenderer vanilla;
        Backdrop(PanoramaRenderer vanilla) { super(TitleScreen.CUBE_MAP); this.vanilla = vanilla; }
        @Override public void render(float delta, float alpha) { boolean ours = Scene.draw(alpha); shown = ours ? alpha : 0; if (!ours) vanilla.render(delta, alpha); }
    }
}
