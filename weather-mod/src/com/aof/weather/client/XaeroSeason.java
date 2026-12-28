package com.aof.weather.client;

import com.aof.weather.ClientConfig;
import com.aof.weather.Seasons;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.function.Consumer;

/**
 * The season as one of Xaero's Minimap's own info lines, so it sits right under the coordinates in the same font and can
 * be moved or hidden in Xaero's info display settings like any other line. Coloured by season (owner, 26 Dec 20:10):
 * "Summer: Day 1 of 30". Added through Xaero's builder by reflection, so nothing breaks without Xaero.
 */
public final class XaeroSeason {
    private static boolean done, failed;
    private static int tries;
    private XaeroSeason() {}

    public static void tryRegister() {
        if (done || failed || !Seasons.present()) return;
        if (++tries % 40 != 1) return;                                           // Xaero builds its minimap a little after start-up
        if (tries > 40 * 60) { failed = true; return; }
        try {
            Class<?> hud = Class.forName("xaero.common.HudMod");
            Object mod = hud.getField("INSTANCE").get(null);
            if (mod == null) return;
            Object minimap = hud.getMethod("getMinimap").invoke(mod);
            if (minimap == null) return;
            Object displays = minimap.getClass().getMethod("getInfoDisplays").invoke(minimap);
            Object manager = displays.getClass().getMethod("getManager").invoke(displays);
            if (manager.getClass().getMethod("get", String.class).invoke(manager, "aof_season") != null) { done = true; return; }

            Class<?> builderC = Class.forName("xaero.hud.minimap.info.InfoDisplay$Builder");
            Class<?> compileC = Class.forName("xaero.hud.minimap.info.render.compile.InfoDisplayOnCompile");
            Class<?> compilerC = Class.forName("xaero.hud.minimap.info.render.compile.InfoDisplayCompiler");
            Method addLine = compilerC.getMethod("addLine", Component.class);
            Object onCompile = Proxy.newProxyInstance(compileC.getClassLoader(), new Class<?>[]{compileC}, (proxy, m, args) -> {
                if (!"onCompile".equals(m.getName())) return m.getName().equals("hashCode") ? 0 : m.getName().equals("equals") ? proxy == args[0] : "aof_season";
                Object display = args[0];
                if (Boolean.FALSE.equals(display.getClass().getMethod("getEffectiveState").invoke(display)) || !ClientConfig.SEASON_LINE.get()) return null;   // on unless switched off
                var mc = Minecraft.getInstance();
                if (mc.level == null || mc.player == null) return null;
                Seasons.Line line = Seasons.line(mc.level, BlockPos.containing(mc.player.position()));
                if (line != null) addLine.invoke(args[1], Component.literal(line.text()).withStyle(Style.EMPTY.withColor(TextColor.fromRgb(line.color()))));
                return null;
            });
            Object b = builderC.getMethod("begin").invoke(null);
            b = builderC.getMethod("setId", String.class).invoke(b, "aof_season");
            b = builderC.getMethod("setName", Component.class).invoke(b, Component.literal("Season (AOF Weather)"));
            b = builderC.getMethod("setDefaultState", Object.class).invoke(b, Boolean.TRUE);
            Object boolCodec = Class.forName("xaero.lib.common.config.option.value.io.serialization.BuiltInConfigValueIOCodecs").getField("BOOLEAN").get(null);
            b = builderC.getMethod("setCodec", Class.forName("xaero.lib.common.config.option.value.io.serialization.ConfigValueIOCodec")).invoke(b, boolCodec);
            Object offOn = Class.forName("xaero.hud.minimap.info.widget.InfoDisplayCommonWidgetFactories").getField("OFF_ON").get(null);
            b = builderC.getMethod("setWidgetFactory", Class.forName("xaero.hud.minimap.info.widget.InfoDisplayWidgetFactory")).invoke(b, offOn);
            b = builderC.getMethod("setCompiler", compileC).invoke(b, onCompile);
            Consumer<Object> nowhere = d -> {};
            b = builderC.getMethod("setDestination", Consumer.class).invoke(b, nowhere);
            Object display = builderC.getMethod("build").invoke(b);
            // a new line joins the end of Xaero's list; the lines between it and the coordinates are off or only show now and then
            manager.getClass().getMethod("add", Class.forName("xaero.hud.minimap.info.InfoDisplay")).invoke(manager, display);
            // add() only puts it in Xaero's default order; the order in use comes from the saved config, so re-apply it
            // (adaptOrder fills in lines the saved config doesn't know yet) or the line never shows
            manager.getClass().getMethod("applyLocalConfig").invoke(manager);
            done = true;
            com.aof.weather.WeatherMod.LOG.info("AOF Weather: season line added to Xaero's Minimap");
        } catch (ClassNotFoundException e) {
            failed = true;                                                       // no Xaero's Minimap: nothing to add to
        } catch (Throwable t) {
            if (tries > 40 * 5) { failed = true; com.aof.weather.WeatherMod.LOG.warn("AOF Weather: couldn't add the season line to Xaero's Minimap", t); }
        }
    }
}
