package com.aof.weather.client;

import com.aof.weather.ClientConfig;
import com.aof.weather.WeatherHooks;
import com.aof.weather.WeatherMod;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Wires the client side together: ticks, fog, the frost overlay, sounds, lanterns, the tumbleweed and the season line. */
public final class ClientSetup {
    private static final ResourceLocation FROST = new ResourceLocation("textures/misc/powder_snow_outline.png");
    private static float frost;
    private ClientSetup() {}

    public static void init(IEventBus mod) {
        WeatherHooks.rain = ClientWeather::rainLevel;
        WeatherHooks.thunder = ClientWeather::thunderLevel;
        mod.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerEntityRenderer(WeatherMod.TUMBLEWEED.get(), TumbleweedRenderer::new));
        mod.addListener((RegisterGuiOverlaysEvent e) -> e.registerAbove(VanillaGuiOverlay.FROSTBITE.id(), "frost", (gui, g, partial, w, h) -> {
            if (frost < .01f || !ClientConfig.FROST.get() || Minecraft.getInstance().options.hideGui) return;
            RenderSystem.disableDepthTest(); RenderSystem.depthMask(false); RenderSystem.enableBlend();
            g.setColor(1, 1, 1, frost);
            g.blit(FROST, 0, 0, -90, 0, 0, w, h, w, h);
            g.setColor(1, 1, 1, 1);
            RenderSystem.depthMask(true); RenderSystem.enableDepthTest();
        }));
        mod.addListener((ModelEvent.ModifyBakingResult e) -> Lanterns.wrap(e.getModels()));
        var f = MinecraftForge.EVENT_BUS;
        f.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase != TickEvent.Phase.END) return;
            Safe.run("weather", ClientWeather::tick);
            Effects.tick();
            Safe.run("sounds", Sounds::tick);
            Safe.run("lanterns", Lanterns::tick);
            Safe.run("season line", XaeroSeason::tryRegister);
            float want = ClientWeather.blizzard * ClientWeather.exposure * .6f;     // frost creeps in slowly and thaws a little faster
            frost += Math.max(-.012f, Math.min(.004f, want - frost));
        });
        f.addListener((ClientPlayerNetworkEvent.LoggingIn e) -> { ClientWeather.reset(); Lanterns.clear(); });
        f.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> { ClientWeather.reset(); Lanterns.clear(); });
        f.addListener((ClientPlayerNetworkEvent.Clone e) -> ClientWeather.reset());
        f.addListener((ChunkEvent.Load e) -> { if (e.getLevel().isClientSide()) Safe.run("lanterns", () -> Lanterns.scan(e.getChunk())); });
        f.addListener((ChunkEvent.Unload e) -> { if (e.getLevel().isClientSide()) Lanterns.forget(e.getChunk().getPos()); });
        f.addListener((RenderLevelStageEvent e) -> {
            if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS) Safe.run("lanterns", () -> Lanterns.render(e));
        });
        f.addListener(ClientSetup::fog);
        f.addListener(ClientSetup::fogColor);
    }

    /** How much each storm closes the fog in, where you are. 0 when off, underwater, blind, or the world's own fog wins. */
    private static float[] fogFor() {
        if (!ClientConfig.FOG.get() || !ClientWeather.active()) return null;
        var p = Minecraft.getInstance().player;
        if (p == null || p.hasEffect(MobEffects.BLINDNESS) || p.hasEffect(MobEffects.DARKNESS)) return null;
        float seen = .35f + .65f * ClientWeather.exposure;
        return new float[]{ClientWeather.blizzard * seen, ClientWeather.sand * seen, ClientWeather.rain * seen, ClientWeather.tornadoNear * seen};
    }
    private static void fog(ViewportEvent.RenderFog e) {
        if (e.getMode() != FogRenderer.FogMode.FOG_TERRAIN || e.getCamera().getFluidInCamera() != FogType.NONE) return;
        float[] k = fogFor();
        if (k == null) return;
        float far = e.getFarPlaneDistance(), want = far;
        want = Math.min(want, lerp(k[0], far, 22));
        want = Math.min(want, lerp(k[1], far, 26));
        want = Math.min(want, lerp(k[2], far, 72));
        want = Math.min(want, lerp(k[3] * .6f, far, 60));
        if (want >= far - .5f) return;
        e.setFarPlaneDistance(want);
        e.setNearPlaneDistance(Math.min(e.getNearPlaneDistance(), want * .05f));
        e.setCanceled(true);
    }
    private static void fogColor(ViewportEvent.ComputeFogColor e) {
        if (e.getCamera().getFluidInCamera() != FogType.NONE) return;
        float[] k = fogFor();
        if (k == null) return;
        float r = e.getRed(), g = e.getGreen(), b = e.getBlue();
        float day = Math.max(.15f, (r + g + b) / 3);                         // storm colours follow the time of day
        float[][] tint = {{.86f, .89f, .93f}, {.80f, .63f, .42f}, {.36f, .38f, .41f}, {.30f, .31f, .33f}};
        for (int i = 0; i < 4; i++) {
            float a = Math.min(1, k[i] * (i == 2 ? .6f : .85f));
            r = lerp(a, r, tint[i][0] * day * 1.4f); g = lerp(a, g, tint[i][1] * day * 1.4f); b = lerp(a, b, tint[i][2] * day * 1.4f);
        }
        e.setRed(r); e.setGreen(g); e.setBlue(b);
    }
    private static float lerp(float t, float a, float b) { return a + (b - a) * Math.max(0, Math.min(1, t)); }
}
