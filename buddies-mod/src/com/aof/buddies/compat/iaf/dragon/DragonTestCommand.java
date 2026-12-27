package com.aof.buddies.compat.iaf.dragon;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;

/** TEMPORARY (technical test, 26 Dec): /aof_dragontest breathe|burst <ticks>: the nearest Dune dragon breathes or
 *  bursts at a point 8 blocks in front of it, so the breath can be checked on a server with no players. Remove before
 *  release (noted in docs/handoff). Operators only. */
final class DragonTestCommand {
    static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("aof_dragontest").requires(s -> s.hasPermission(2))
                .then(Commands.literal("breathe").then(Commands.argument("ticks", IntegerArgumentType.integer(1, 2400)).executes(c -> run(c.getSource(), false, IntegerArgumentType.getInteger(c, "ticks")))))
                .then(Commands.literal("burst").executes(c -> run(c.getSource(), true, 1)))
                .then(Commands.literal("dig").executes(c -> dig(c.getSource()))));
    }

    static int run(CommandSourceStack src, boolean burst, int ticks) {
        ServerLevel level = src.getLevel(); Vec3 at = src.getPosition();
        EntityNewDragon d = null; double best = Double.MAX_VALUE;
        for (var e : level.getAllEntities()) {
            if (e instanceof EntityNewDragon dd && !dd.isModelDead() && dd.distanceToSqr(at) < best) { d = dd; best = dd.distanceToSqr(at); }   // skips corpses (Ice and Fire dragons leave one)
        }
        if (d == null) { src.sendFailure(Component.literal("none of our dragons loaded")); return 0; }
        final EntityNewDragon dragon = d;
        Vec3 look = Vec3.directionFromRotation(0, dragon.getYRot()).scale(8);
        Vec3 target = dragon.position().add(look).add(0, .5, 0);
        if (burst) { dragon.breath().burst(level, target, dragon); src.sendSuccess(() -> Component.literal("burst at " + fmt(target)), false); return 1; }
        int[] left = {ticks};
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(new java.util.function.Consumer<TickEvent.ServerTickEvent>() {
            public void accept(TickEvent.ServerTickEvent t) {
                if (t.phase != TickEvent.Phase.END || left[0] < 0) return;
                if (left[0]-- == 0 || !dragon.isAlive()) { dragon.setBreathingFire(false); net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(this); return; }
                dragon.setBreathingFire(true); dragon.burnProgress = Math.min(40, dragon.burnProgress + 2);
                dragon.stimulateFire(target.x, target.y, target.z, 1);
            }
        });
        src.sendSuccess(() -> Component.literal("breathing at " + fmt(target) + " for " + ticks + " ticks (stage " + dragon.getDragonStage() + ")"), false);
        return 1;
    }
    /** Ice and Fire's stuck-dragon digging (breakBlocks(true)) on the nearest of ours, to test where it may dig. */
    static int dig(CommandSourceStack src) {
        EntityNewDragon d = null; double best = Double.MAX_VALUE;
        for (var e : src.getLevel().getAllEntities()) if (e instanceof EntityNewDragon dd && !dd.isModelDead() && dd.distanceToSqr(src.getPosition()) < best) { d = dd; best = dd.distanceToSqr(src.getPosition()); }
        if (d == null) return 0;
        for (int i = 0; i < 20; i++) d.breakBlocks(true);
        src.sendSuccess(() -> Component.literal("dug"), false);
        return 1;
    }
    static String fmt(Vec3 v) { return String.format("%.1f %.1f %.1f", v.x, v.y, v.z); }
    private DragonTestCommand() {}
}
