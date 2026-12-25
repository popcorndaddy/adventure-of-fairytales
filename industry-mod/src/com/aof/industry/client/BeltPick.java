package com.aof.industry.client;

import com.aof.industry.Net;
import com.aof.industry.belt.BeltNode;
import com.aof.industry.belt.Belts;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.InputEvent;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Hitting a Drive Belt breaks it (owner, 24 Dec: there was nothing to hit, so you had to break the block it was tied to). The belts
 * are drawn, not blocks, so the attack key is checked here: when the belt in front of you is nearer than the block you're aiming
 * at, the swing goes to the belt and the server unties it and hands its belts back.
 */
public final class BeltPick {
    private BeltPick() {}
    private static final Set<BeltNode> SEEN = Collections.newSetFromMap(new WeakHashMap<>());
    private static final double THICK = 0.22;                    // how close the aim must pass to the belt, in blocks

    /** Called by the belt renderer for every wheel and post it draws. */
    static void seen(BeltNode n) { SEEN.add(n); }

    /** The belt you're aiming at, nearer than the block you're aiming at: its node, its other end and where the aim meets it. */
    public record Aim(BeltNode node, BlockPos to, Vec3 at) {}
    @org.jetbrains.annotations.Nullable public static Aim aimed() {
        Minecraft mc = Minecraft.getInstance(); var p = mc.player; var level = mc.level;
        if (p == null || level == null || p.isSpectator()) return null;
        Vec3 eye = p.getEyePosition(), look = p.getViewVector(1f);
        double reach = mc.gameMode == null ? 4.5 : mc.gameMode.getPickRange();
        double limit = mc.hitResult != null && mc.hitResult.getType() != HitResult.Type.MISS ? eye.distanceTo(mc.hitResult.getLocation()) : reach;
        BeltNode best = null; BlockPos bestTo = null; double near = limit;
        SEEN.removeIf(n -> n.isRemoved() || n.getLevel() != level);
        for (BeltNode n : SEEN) for (BeltNode.Link l : n.links()) {
            if (!l.mine()) continue;
            Belts.Path path = Belts.path(level, new Belts.End(n.getBlockPos(), Direction.UP), new Belts.End(l.pos(), l.face() == null ? Direction.UP : l.face()));
            double t = along(eye, look, path.from(), path.to());
            if (t > 0 && t < near) { near = t; best = n; bestTo = l.pos(); }
        }
        return best == null ? null : new Aim(best, bestTo, eye.add(look.scale(near)));
    }
    public static void attack(InputEvent.InteractionKeyMappingTriggered e) {
        if (!e.isAttack()) return;
        Aim a = aimed(); if (a == null) return;
        e.setCanceled(true); e.setSwingHand(true);
        Net.toServer(new Net.BeltCut(a.node().getBlockPos(), a.to()));
    }
    /** How far along the aim it passes within THICK of the segment a-b; -1 if it doesn't. */
    static double along(Vec3 o, Vec3 d, Vec3 a, Vec3 b) {
        Vec3 u = b.subtract(a); double len = u.length(); if (len < 1e-6) return -1; u = u.scale(1 / len);
        Vec3 w = o.subtract(a); double dd = d.dot(u), e1 = d.dot(w), e2 = u.dot(w), den = 1 - dd * dd;
        double t, s;
        if (Math.abs(den) < 1e-6) { t = 0; s = e2; } else { t = (dd * e2 - e1) / den; s = (e2 - dd * e1) / den; }
        s = Math.max(0, Math.min(len, s)); t = Math.max(0, d.dot(a.add(u.scale(s)).subtract(o)));
        Vec3 pa = o.add(d.scale(t)), pb = a.add(u.scale(s));
        return pa.distanceTo(pb) <= THICK ? t : -1;
    }
}
