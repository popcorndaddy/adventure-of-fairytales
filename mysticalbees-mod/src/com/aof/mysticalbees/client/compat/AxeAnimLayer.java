package com.aof.mysticalbees.client.compat;

import com.aof.mysticalbees.client.AxeRenderer;
import com.aof.mysticalbees.ember.AxeMotion;
import dev.kosmx.playerAnim.api.TransformType;
import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.core.util.Vec3f;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import net.minecraft.client.player.AbstractClientPlayer;

/**
 * The Ember Greataxe's wind-up and spin on the player's body, through playerAnimator (in the pack for Iron's Spells).
 * Only loaded when playerAnimator is installed. Poses come from AxeMotion; limbs blend with vanilla's pose by its weight,
 * the head turn is added to where the player looks, and the whole-body bone carries the turn, dip and lean.
 */
public final class AxeAnimLayer implements IAnimation {
    private final AbstractClientPlayer player;
    private AxeMotion.Pose pose;

    private AxeAnimLayer(AbstractClientPlayer player) { this.player = player; }

    /** Adds the layer to every player as the game makes them (call once, in client setup). */
    public static void register() {
        PlayerAnimationAccess.REGISTER_ANIMATION_EVENT.register((player, stack) -> stack.addAnimLayer(1100, new AxeAnimLayer(player)));
    }

    @Override public boolean isActive() { return AxeRenderer.pose(player, 0) != null || pose != null; }

    @Override public void setupAnim(float tickDelta) { pose = AxeRenderer.pose(player, tickDelta); }

    private static float mix(float from, float to, float w) { return from + (to - from) * w; }

    @Override public Vec3f get3DTransform(String part, TransformType type, float tickDelta, Vec3f v) {
        AxeMotion.Pose p = pose;
        if (p == null || type == TransformType.BEND) return v;
        float w = p.weight;
        if (part.equals("body")) {
            if (type == TransformType.POSITION) return new Vec3f(v.getX(), v.getY() + p.bodyY, v.getZ());
            return new Vec3f(v.getX(), v.getY() + p.bodyYaw, v.getZ() + p.bodyLean);
        }
        if (type != TransformType.ROTATION) return v;
        return switch (part) {
            case "head" -> new Vec3f(v.getX(), v.getY() + p.headYaw * w, v.getZ());
            case "torso" -> new Vec3f(v.getX(), mix(v.getY(), p.torsoYaw, w), v.getZ());
            case "rightArm" -> new Vec3f(mix(v.getX(), p.rArmX, w), mix(v.getY(), p.rArmY, w), mix(v.getZ(), p.rArmZ, w));
            case "leftArm" -> new Vec3f(mix(v.getX(), p.lArmX, w), mix(v.getY(), p.lArmY, w), mix(v.getZ(), p.lArmZ, w));
            case "rightLeg" -> new Vec3f(mix(v.getX(), p.rLegX, w), v.getY(), mix(v.getZ(), p.rLegZ, w));
            case "leftLeg" -> new Vec3f(mix(v.getX(), p.lLegX, w), v.getY(), mix(v.getZ(), p.lLegZ, w));
            default -> v;
        };
    }
}
