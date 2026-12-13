package com.aof.buddies.mind.mc;

import com.aof.buddies.mind.Mind;
import com.aof.buddies.mind.Trait;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Locale;

/**
 * Debugging for creature minds (operators only):
 * /creature inspect      the creature you're looking at: what it's doing and why, feelings, needs, traits
 * /creature species      every loaded species
 * /creature species check problems found in the species files at the last reload
 */
public final class CreatureCommand {
    private CreatureCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("creature").requires(s -> s.hasPermission(2))
                .then(Commands.literal("inspect").executes(c -> inspect(c.getSource()))
                        .then(Commands.argument("target", net.minecraft.commands.arguments.EntityArgument.entity())
                                .executes(c -> net.minecraft.commands.arguments.EntityArgument.getEntity(c, "target") instanceof Mob mob
                                        ? report(c.getSource(), mob) : fail(c.getSource()))))
                // why it acts as it does: /creature memory|bonds|prefs|seen <target>
                .then(Commands.literal("memory").then(Commands.argument("target", net.minecraft.commands.arguments.EntityArgument.entity())
                        .executes(c -> view(c, "memory"))))
                .then(Commands.literal("bonds").then(Commands.argument("target", net.minecraft.commands.arguments.EntityArgument.entity())
                        .executes(c -> view(c, "bonds"))))
                .then(Commands.literal("prefs").then(Commands.argument("target", net.minecraft.commands.arguments.EntityArgument.entity())
                        .executes(c -> view(c, "prefs"))))
                .then(Commands.literal("seen").then(Commands.argument("target", net.minecraft.commands.arguments.EntityArgument.entity())
                        .executes(c -> view(c, "seen"))))
                // for testing: /creature event <target> <fed|hurt|petted|gifted|startled|tamed> <detail> [source entity]
                .then(Commands.literal("event").then(Commands.argument("target", net.minecraft.commands.arguments.EntityArgument.entity())
                        .then(Commands.argument("kind", com.mojang.brigadier.arguments.StringArgumentType.word())
                        .then(Commands.argument("detail", com.mojang.brigadier.arguments.StringArgumentType.greedyString()).executes(c -> {
                            var e = net.minecraft.commands.arguments.EntityArgument.getEntity(c, "target");
                            var m = e instanceof Mob mob ? MindHost.of(mob) : null;
                            if (m == null) return fail(c.getSource());
                            var kind = com.aof.buddies.mind.Event.Kind.valueOf(com.mojang.brigadier.arguments.StringArgumentType.getString(c, "kind").toUpperCase(Locale.ROOT));
                            String[] parts = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "detail").split(" ");
                            java.util.UUID src = parts.length > 1 ? java.util.UUID.fromString(parts[1]) : null;
                            m.event(com.aof.buddies.mind.Event.of(kind, src, "-".equals(parts[0]) ? null : parts[0]), e.level().getGameTime());
                            c.getSource().sendSuccess(() -> Component.literal(kind + " given"), false);
                            return 1;
                        })))))
                .then(Commands.literal("need")                       // for testing: /creature need <target> <need> <0..1>
                        .then(Commands.argument("target", net.minecraft.commands.arguments.EntityArgument.entity())
                        .then(Commands.argument("need", com.mojang.brigadier.arguments.StringArgumentType.word())
                        .then(Commands.argument("value", com.mojang.brigadier.arguments.DoubleArgumentType.doubleArg(0, 1)).executes(c -> {
                            var e = net.minecraft.commands.arguments.EntityArgument.getEntity(c, "target");
                            var m = e instanceof Mob mob ? MindHost.of(mob) : null;
                            if (m == null) return fail(c.getSource());
                            var need = com.aof.buddies.mind.Need.valueOf(com.mojang.brigadier.arguments.StringArgumentType.getString(c, "need").toUpperCase(Locale.ROOT));
                            double v = com.mojang.brigadier.arguments.DoubleArgumentType.getDouble(c, "value");
                            m.needs.satisfy(need, 1); m.needs.raise(need, v);
                            c.getSource().sendSuccess(() -> Component.literal(need + " = " + m.need(need)), false);
                            return 1;
                        })))))
                .then(Commands.literal("perf").executes(c -> {     // how much time minds spend thinking since the last call
                    String r = MindHost.perfReport();
                    c.getSource().sendSuccess(() -> Component.literal(r), false);
                    return 1;
                }))
                .then(Commands.literal("mind")                       // switch Leafy between his Creature Mind and the old fixed rules
                        .then(Commands.literal("on").executes(c -> mindSwitch(c.getSource(), true)))
                        .then(Commands.literal("off").executes(c -> mindSwitch(c.getSource(), false))))
                .then(Commands.literal("sorter")                     // switch Leafy between the sorting engine and the old rules
                        .then(Commands.literal("engine").executes(c -> sorter(c.getSource(), true)))
                        .then(Commands.literal("classic").executes(c -> sorter(c.getSource(), false))))
                .then(Commands.literal("species").executes(c -> list(c.getSource()))
                        .then(Commands.literal("check").executes(c -> check(c.getSource())))));
    }

    /** One focused view of a creature's mind, newest first, so a misbehaving creature can be traced to its cause. */
    private static int view(com.mojang.brigadier.context.CommandContext<CommandSourceStack> c, String what) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var e = net.minecraft.commands.arguments.EntityArgument.getEntity(c, "target");
        var m = e instanceof Mob mob ? MindHost.of(mob) : null;
        if (m == null) return fail(c.getSource());
        long now = e.level().getGameTime();
        var lines = new java.util.ArrayList<String>();
        lines.add(e.getName().getString() + " (" + what + "):");
        switch (what) {
            case "memory" -> {
                var eps = new java.util.ArrayList<>(m.memory.episodes.all());
                java.util.Collections.reverse(eps);
                for (var ep : eps.subList(0, Math.min(12, eps.size())))
                    lines.add(String.format(Locale.ROOT, "  %s x%d, %ds ago, feeling %+.1f%s", ep.kind, ep.count, (now - ep.time) / 20, ep.valence,
                            ep.subject == null ? "" : " (" + name(e, ep.subject) + ")"));
                for (var p : m.memory.places.all())
                    lines.add(String.format(Locale.ROOT, "  place %s at %s, %+.1f, sure %.0f%%", p.label, net.minecraft.core.BlockPos.of(p.pos).toShortString(), p.valence, p.confidence * 100));
            }
            case "bonds" -> {
                for (var b : m.memory.relationships.all())
                    lines.add(String.format(Locale.ROOT, "  %s (%s): regard %+.2f, trust %.2f, affection %.2f, fear %.2f, familiar %.2f, met %d times%s",
                            name(e, b.id), b.kind, b.regard(), b.trust, b.affection, b.fear, b.familiarity, b.meetings, b.id.equals(m.owner()) ? ", owner" : ""));
            }
            case "prefs" -> {
                for (var p : m.memory.preferences.all())
                    lines.add(String.format(Locale.ROOT, "  %s = %s (%s, sure %.0f%%)", p.key(), p.value(), p.source(), p.confidence() * 100));
            }
            default -> {                                                        // seen
                lines.add(String.format(Locale.ROOT, "  threat %.2f, discomfort %.2f, light %.0f, day %.0f", m.threat(), m.discomfort(),
                        m.seen().fact("light", -1), m.seen().fact("day", -1)));
                for (var p : m.seen().all())
                    lines.add(String.format(Locale.ROOT, "  %s %s at %.1f%s%s", p.kind(), p.type(), p.distance(), p.threat() > 0 ? String.format(Locale.ROOT, " threat %.2f", p.threat()) : "",
                            p.stealthy() ? " (sneaking)" : ""));
            }
        }
        if (lines.size() == 1) lines.add("  (nothing yet)");
        for (String l : lines) c.getSource().sendSuccess(() -> Component.literal(l), false);
        return 1;
    }

    private static String name(net.minecraft.world.entity.Entity near, java.util.UUID id) {
        var who = ((net.minecraft.server.level.ServerLevel) near.level()).getEntity(id);
        if (who != null) return who.getName().getString();
        var sp = near.getServer() == null ? null : near.getServer().getPlayerList().getPlayer(id);
        return sp != null ? sp.getName().getString() : id.toString().substring(0, 8);
    }

    private static int mindSwitch(CommandSourceStack src, boolean on) {
        com.aof.buddies.leafy.LeafyMind.ENABLED = on;
        MindHost.ENABLED = on;
        src.sendSuccess(() -> Component.literal(on ? "Creatures think with their Creature Mind." : "Creatures use their old fixed rules."), true);
        return 1;
    }

    private static int sorter(CommandSourceStack src, boolean on) {
        com.aof.buddies.leafy.LeafyPlacer.ENABLED = on;
        src.sendSuccess(() -> Component.literal("Leafy sorts with the " + (on ? "new sorting engine" : "classic rules") + "."), true);
        return 1;
    }

    private static int inspect(CommandSourceStack src) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        Player p = src.getPlayerOrException();
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        Mob best = p.level().getEntitiesOfClass(Mob.class, new AABB(eye, eye).inflate(16), m -> MindHost.of(m) != null).stream()
                .filter(m -> {
                    Vec3 to = m.position().add(0, m.getBbHeight() / 2, 0).subtract(eye);
                    return to.length() < 16 && to.normalize().dot(look) > 0.95;
                })
                .min(Comparator.comparingDouble(m -> m.distanceToSqr(p))).orElse(null);
        if (best == null) { src.sendFailure(Component.literal("Look at a creature that has a mind (within 16 blocks).")); return 0; }
        return report(src, best);
    }

    private static int fail(CommandSourceStack src) { src.sendFailure(Component.literal("That creature has no mind.")); return 0; }

    /** One creature's mind in three lines: what it's doing and feeling, its traits, and its owner bond. */
    private static int report(CommandSourceStack src, Mob best) {
        Mind m = MindHost.of(best);
        if (m == null) return fail(src);
        src.sendSuccess(() -> Component.literal(best.getName().getString() + ": " + m.debugLine()), false);
        StringBuilder t = new StringBuilder("traits:");
        for (Trait tr : m.species.traits.keySet()) t.append(String.format(Locale.ROOT, " %s=%.2f", tr.id, m.trait(tr)));
        src.sendSuccess(() -> Component.literal(t.toString()), false);
        if (m.owner() != null) src.sendSuccess(() -> Component.literal(String.format(Locale.ROOT, "owner regard %.2f, job %s, showing %s",
                m.regard(m.owner()), m.assignment(), m.expression().id)), false);
        return 1;
    }

    private static int list(CommandSourceStack src) {
        var all = MindSpecies.REGISTRY.all();
        src.sendSuccess(() -> Component.literal(all.size() + " species: " + String.join(", ", all.stream().map(s -> s.id).toList())), false);
        return all.size();
    }

    private static int check(CommandSourceStack src) {
        var log = MindSpecies.REGISTRY.lastLog();
        if (log.isEmpty()) { src.sendSuccess(() -> Component.literal("Every species file loaded cleanly."), false); return 1; }
        for (String l : log) src.sendSuccess(() -> Component.literal(l), false);
        return log.size();
    }

}
