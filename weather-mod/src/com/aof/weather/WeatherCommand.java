package com.aof.weather;

import com.aof.weather.storm.Director;
import com.aof.weather.storm.Storm;
import com.aof.weather.storm.StormType;
import com.aof.weather.storm.WeatherData;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

import java.util.Arrays;

/** /aofweather status | start <storm> | stop | wind <degrees> <strength>, for operators (and for testing every storm). */
public final class WeatherCommand {
    private WeatherCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("aofweather").requires(s -> s.hasPermission(2))
                .then(Commands.literal("status").executes(WeatherCommand::status))
                .then(Commands.literal("stop").executes(c -> {
                    ServerLevel l = c.getSource().getLevel(); WeatherData w = WeatherData.get(l);
                    for (Storm s : w.storms) s.endSoon();   // they fade out from where they are, never vanish
                    Director.sendAll(l, w);
                    c.getSource().sendSuccess(() -> Component.literal("Every storm is dying away"), true); return 1;
                }))
                .then(Commands.literal("start").then(Commands.argument("storm", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(StormType.values()).map(StormType::key), b))
                        .executes(WeatherCommand::start)))
                .then(Commands.literal("wind").then(Commands.argument("degrees", FloatArgumentType.floatArg(0, 360))
                        .then(Commands.argument("strength", FloatArgumentType.floatArg(0, 1)).executes(c -> {
                            ServerLevel l = c.getSource().getLevel(); WeatherData w = WeatherData.get(l);
                            w.wind.angle = FloatArgumentType.getFloat(c, "degrees") * Mth.DEG_TO_RAD;
                            w.wind.strength = FloatArgumentType.getFloat(c, "strength");
                            Director.sendAll(l, w);
                            c.getSource().sendSuccess(() -> Component.literal("Wind set"), true); return 1;
                        })))));
    }

    private static int status(CommandContext<CommandSourceStack> c) {
        ServerLevel l = c.getSource().getLevel();
        if (!Director.hasWeather(l)) { c.getSource().sendFailure(Component.literal("This dimension has no AOF weather")); return 0; }
        WeatherData w = WeatherData.get(l);
        var line = Seasons.line(l, net.minecraft.core.BlockPos.containing(c.getSource().getPosition())); String season = line == null ? null : line.text();
        StringBuilder b = new StringBuilder(String.format("Wind: %.0f%%, blowing toward the %s%s", w.wind.felt() * 100, compass(w.wind.angle),
                season == null ? "" : ". Season: " + season));
        for (Storm s : w.storms) b.append(String.format("\n%s #%d at %.0f, %.0f, radius %.0f, %d%% (%ds left)", s.type.key(), s.id, s.x, s.z, s.radius,
                Math.round(s.strength(0) * 100), (s.life - s.age) / 20));
        c.getSource().sendSuccess(() -> Component.literal(b.toString()), false);
        return 1;
    }

    /** 0 radians blows toward +x (east), pi/2 toward +z (south). */
    private static String compass(float a) {
        String[] n = {"east", "south-east", "south", "south-west", "west", "north-west", "north", "north-east"};
        return n[Math.floorMod(Math.round(a * Mth.RAD_TO_DEG / 45f), 8)];
    }

    private static int start(CommandContext<CommandSourceStack> c) {
        StormType t = StormType.byKey(StringArgumentType.getString(c, "storm"));
        if (t == null) { c.getSource().sendFailure(Component.literal("No such storm")); return 0; }
        ServerLevel l = c.getSource().getLevel(); WeatherData w = WeatherData.get(l);
        ServerPlayer p = c.getSource().getPlayer();
        double x = c.getSource().getPosition().x, z = c.getSource().getPosition().z;
        float r = t.minRadius + l.random.nextFloat() * (t.maxRadius - t.minRadius);
        double off = t == StormType.TORNADO ? 60 : t == StormType.DUST_DEVIL ? 18 : 0;          // a column starts a little way off so you can watch it come
        double sx = x - w.wind.dx() * off, sz = z - w.wind.dz() * off;
        double speed = t == StormType.TORNADO ? .12 : t == StormType.DUST_DEVIL ? .05 : .04;
        if (t == StormType.TORNADO) { Storm rain = new Storm(w.nextId++, StormType.RAINSTORM, x, z, w.wind.dx() * .04, w.wind.dz() * .04, 200, 12000, 0, l.random.nextLong()); rain.held = true; w.storms.add(rain); }
        Storm made = new Storm(w.nextId++, t, sx, sz, w.wind.dx() * speed, w.wind.dz() * speed, r, t.maxLife, 0, l.random.nextLong());
        made.held = true;
        w.storms.add(made);
        Director.sendAll(l, w);
        c.getSource().sendSuccess(() -> Component.literal("A " + t.key().replace('_', ' ') + " is starting" + (p == null ? "" : " around you") + "; it builds up over a minute"), true);
        return 1;
    }
}
