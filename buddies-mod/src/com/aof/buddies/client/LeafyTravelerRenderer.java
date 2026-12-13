package com.aof.buddies.client;

import com.aof.buddies.BuddiesMod;
import com.aof.buddies.leafy.LeafyTravelerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class LeafyTravelerRenderer extends GeoEntityRenderer<LeafyTravelerEntity> {
    public LeafyTravelerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new Model());
        this.shadowRadius = 0.4f;
    }

    static class Model extends GeoModel<LeafyTravelerEntity> {
        private static final ResourceLocation GEO = new ResourceLocation(BuddiesMod.MODID, "geo/leafy_traveler.geo.json");
        private static final ResourceLocation ANIM = new ResourceLocation(BuddiesMod.MODID, "animations/leafy_traveler.animation.json");
        private static final String[] TIER = {"", "_leather", "_copper", "_iron", "_gold", "_diamond", "_netherite"};
        private static final ResourceLocation[] TEX = new ResourceLocation[TIER.length];
        static { for (int i = 0; i < TIER.length; i++) TEX[i] = new ResourceLocation(BuddiesMod.MODID, "textures/entity/leafy_traveler" + TIER[i] + ".png"); }
        @Override public ResourceLocation getModelResource(LeafyTravelerEntity e) { return GEO; }
        /** The pack's buckle, rim and stitching take the colour of the backpack he's carrying. */
        @Override public ResourceLocation getTextureResource(LeafyTravelerEntity e) { return TEX[Math.min(e.getBackpackTier(), TEX.length - 1)]; }
        @Override public ResourceLocation getAnimationResource(LeafyTravelerEntity e) { return ANIM; }

        private static final String[] MOODS = {"sad", "nervous", "curious", "sleepy"};

        /**
         * His face shows his mood, and changes the way a face does: the old eyes close, the expression changes while
         * they're shut, then the new eyes open and settle. The speed carries the feeling: nervous eyes snap open a
         * little too wide, sad lids sink slowly, sleepy eyes drift shut. Times are in ticks, sampled every frame.
         * Open-eyed mood faces also blink on his own rhythm (every 3.5 to 5.5 s).
         */
        @Override
        public void setCustomAnimations(LeafyTravelerEntity e, long id, software.bernie.geckolib.core.animation.AnimationState<LeafyTravelerEntity> st) {
            super.setCustomAnimations(e, id, st);
            charm(e, st);
            float now = e.tickCount + st.getPartialTick();
            String target = e.moodFace();
            if (target == null) {                                        // hiding: the hide animations own his face
                for (String m : MOODS) { hide(m + "_face", true); hide(m + "_eyes", true); }
                e.faceShown = e.faceTarget = ""; e.faceChangeAt = -1;
                return;
            }
            if (!target.equals(e.faceTarget)) {
                // a new mood: start closing, unless the eyes are already shut mid-change (then just open to the new face)
                boolean shut = e.faceChangeAt >= 0 && now - e.faceChangeAt >= close(e.faceShown, e.faceTarget);
                e.faceTarget = target;
                e.faceChangeAt = shut ? now - close(e.faceShown, target) : now;
            }
            float eyes = 1f;
            if (e.faceChangeAt >= 0) {
                float t = now - e.faceChangeAt, c = close(e.faceShown, e.faceTarget), o = open(e.faceTarget);
                if (t < c) eyes = 1f - 0.92f * easeInQuad(t / c);        // closing: slow start, quick finish, like a lid
                else {
                    e.faceShown = e.faceTarget;
                    float u = (t - c) / o;
                    if (u >= 1) { e.faceChangeAt = -1; }
                    else eyes = 0.08f + 0.92f * openCurve(u, overshoot(e.faceTarget));
                }
            }
            String face = e.faceShown;
            boolean usual = face.isEmpty();
            float wince = wince(e, st.getPartialTick());                 // hurt: he screws his eyes shut, then opens them
            eyes *= wince;
            look(e, now, face, wince < 0.9f);
            for (String m : MOODS) { boolean on = m.equals(face); hide(m + "_face", !on); hide(m + "_eyes", !on); }
            hide("friendly_face", !usual);
            hide("friendly_eyes", !usual);
            if (usual) {
                // his usual eyes are blinked by the animations: scale on top of what they set this frame
                float k = eyes;
                gaze("friendly_pupils", e, FRIENDLY_ROOM);
                getBone("friendly_eyes").ifPresent(b -> {
                    float y = b.getScaleY();
                    float base = y == e.eyeWritten ? e.eyeBase : y;       // unchanged since our write: no animation touched it
                    e.eyeBase = base; e.eyeWritten = base * k; b.setScaleY(e.eyeWritten);
                });
                return;
            }
            if (!face.equals("sleepy") && e.faceChangeAt < 0) eyes *= blink(e, now, face);
            gaze(face + "_pupils", e, switch (face) { case "nervous" -> NERVOUS_ROOM; case "sad" -> SAD_ROOM; default -> CURIOUS_ROOM; });
            float k = eyes;
            getBone(face + "_eyes").ifPresent(b -> b.setScaleY(k));
        }

        /**
         * Where he looks. His eyes glance on their own, in a way that fits how he feels: calm, they wander a little and
         * come back to you; nervous, they dart about quickly; sad, they sink and drift slowly; curious, they settle on
         * one side and stay. When a player is close and he isn't frightened, he mostly looks them in the eye (his head
         * already turns toward them, so that's his pupils at centre). Each glance is a quick eased move, like a real eye.
         */
        private static void look(LeafyTravelerEntity e, float now, String face, boolean wincing) {
            java.util.concurrent.ThreadLocalRandom r = java.util.concurrent.ThreadLocalRandom.current();
            if (wincing) { e.gazeToX = e.gazeToY = 0; }
            else if (now >= e.nextGlance) {
                var me = net.minecraft.client.Minecraft.getInstance().player;
                boolean near = me != null && me.distanceToSqr(e) < 25;
                float x, y, wait, len;
                switch (face) {
                    case "nervous" -> { x = r.nextFloat(-1, 1); y = r.nextFloat(-0.6f, 0.6f); wait = r.nextFloat(6, 18); len = 1f; }
                    case "sad" -> { x = r.nextFloat(-0.5f, 0.5f); y = r.nextFloat(-1f, -0.6f); wait = r.nextFloat(40, 90); len = 3.5f; }
                    case "curious" -> { x = r.nextBoolean() ? 0.9f : -0.9f; y = 0.3f; wait = r.nextFloat(50, 100); len = 2f; }
                    case "sleepy" -> { x = 0; y = 0; wait = 40; len = 3; }
                    default -> {
                        boolean contact = near ? r.nextFloat() < 0.7f : r.nextFloat() < 0.35f;
                        x = contact ? 0 : r.nextFloat(-1, 1); y = contact ? 0 : r.nextFloat(-0.5f, 0.5f);
                        wait = contact && near ? r.nextFloat(40, 90) : r.nextFloat(25, 70); len = 1.8f;
                    }
                }
                e.gazeFromX = e.gazeX; e.gazeFromY = e.gazeY; e.gazeToX = x; e.gazeToY = y;
                e.gazeAt = now; e.gazeLen = len; e.nextGlance = now + wait;
            }
            float u = Math.min(1f, (now - e.gazeAt) / e.gazeLen), q = 1f - (1f - u) * (1f - u);
            e.gazeX = e.gazeFromX + (e.gazeToX - e.gazeFromX) * q;
            e.gazeY = e.gazeFromY + (e.gazeToY - e.gazeFromY) * q;
        }

        /** How far each face's pupils can move inside its eyes (pixels: left, right, down, up), measured from the
         *  model by tools/anim/leafy_face_sim.py and kept to 85% so they never touch the edge. His usual pupils sit
         *  against one side by design, so they can only glance one way and down. */
        private static final float[] FRIENDLY_ROOM = {-0.5f, 0f, -0.39f, 0f}, SAD_ROOM = {-0.39f, 0.39f, -0.06f, 0.2f},
                NERVOUS_ROOM = {-0.6f, 0.6f, -0.51f, 0.72f}, CURIOUS_ROOM = {-0.49f, 0.15f, -0.31f, 0.15f};

        private void gaze(String bone, LeafyTravelerEntity e, float[] room) {
            float x = e.gazeX < 0 ? -e.gazeX * room[0] : e.gazeX * room[1];
            float y = e.gazeY < 0 ? -e.gazeY * room[2] : e.gazeY * room[3];
            getBone(bone).ifPresent(b -> { b.setPosX(x); b.setPosY(y); });
        }

        /**
         * His blinks, which change with how he feels: calm, an ordinary blink every 3 to 5.5 s; nervous, quick blinks
         * every 1.2 to 2.2 s, often doubled; sad, long heavy blinks; curious, rarely, because he's watching something.
         */
        private static float blink(LeafyTravelerEntity e, float now, String face) {
            java.util.concurrent.ThreadLocalRandom r = java.util.concurrent.ThreadLocalRandom.current();
            if (now >= e.nextBlink) {
                e.blinkAt = now;
                switch (face) {
                    case "nervous" -> { e.blinkLen = 2.5f; e.doubleBlink = r.nextFloat() < 0.4f; e.nextBlink = now + r.nextFloat(24, 44); }
                    case "sad" -> { e.blinkLen = 8f; e.doubleBlink = false; e.nextBlink = now + r.nextFloat(70, 130); }
                    case "curious" -> { e.blinkLen = 4f; e.doubleBlink = false; e.nextBlink = now + r.nextFloat(100, 170); }
                    default -> { e.blinkLen = 4f; e.doubleBlink = r.nextFloat() < 0.15f; e.nextBlink = now + r.nextFloat(60, 110); }
                }
            }
            float t = now - e.blinkAt;
            float v = lid(t, e.blinkLen);
            if (e.doubleBlink) v = Math.min(v, lid(t - e.blinkLen - 1.5f, e.blinkLen));
            return v;
        }

        /** One blink: the lid falls (40%), stays shut (20%), lifts (40%). */
        private static float lid(float t, float len) {
            if (t < 0 || t >= len) return 1f;
            float a = len * 0.4f, b = len * 0.6f;
            if (t < a) { float x = t / a; return 1f - 0.92f * x * x; }
            if (t < b) return 0.08f;
            float x = (t - b) / (len - b); return 0.08f + 0.92f * (1f - (1f - x) * (1f - x));
        }

        /** Hurt: he squeezes his eyes shut for a moment, then opens them again (hurtTime counts down from 10). */
        private static float wince(LeafyTravelerEntity e, float partial) {
            float h = e.hurtTime - partial;
            if (h <= 0) return 1f;
            if (h > 8) return 1f - 0.88f * (10 - h) / 2f;
            if (h > 4) return 0.12f;
            float x = (4 - h) / 4f; return 0.12f + 0.88f * x * x;
        }

        private static final String[] CHARM = {"charm_cord_l", "charm_cord_r", "charm", "charm_swing"};

        /**
         * His Sorting Charm, worn when he has it. The pendant hangs from its bail like a real weight: it stays hanging
         * down when he bows or leans (it counters the pitch of the bones it hangs from), and a damped spring swings it
         * when he starts, stops or turns, and bounces it on hops and landings. It swings out from his chest, never into
         * it: at his chest it stops with a small knock. Positive x here is outward (GeckoLib flips the animation files'
         * sign); checked in the preview renderer, which mirrors GeckoLib.
         */
        private void charm(LeafyTravelerEntity e, software.bernie.geckolib.core.animation.AnimationState<LeafyTravelerEntity> st) {
            boolean on = e.hasCharm();
            for (String b : CHARM) hide(b, !on);
            if (!on) { e.charmT = Float.NaN; return; }
            float pt = st.getPartialTick(), now = e.tickCount + pt;
            double x = net.minecraft.util.Mth.lerp(pt, e.xo, e.getX()), y = net.minecraft.util.Mth.lerp(pt, e.yo, e.getY()), z = net.minecraft.util.Mth.lerp(pt, e.zo, e.getZ());
            float yaw = net.minecraft.util.Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot);
            if (Float.isNaN(e.charmT) || now - e.charmT > 10 || now < e.charmT) {     // first frame, or a gap: start at rest
                e.charmT = now; e.charmPx = x; e.charmPy = y; e.charmPz = z; e.charmVx = e.charmVy = e.charmVz = 0; e.charmYaw = yaw;
                e.swingX = e.swingVx = e.swingZ = e.swingVz = 0;
            }
            float dt = now - e.charmT;
            if (dt > 1e-3f) {
                double vx = (x - e.charmPx) / dt, vy = (y - e.charmPy) / dt, vz = (z - e.charmPz) / dt;
                double ax = (vx - e.charmVx) / dt, ay = (vy - e.charmVy) / dt, az = (vz - e.charmVz) / dt;
                double r = Math.toRadians(yaw), fx = -Math.sin(r), fz = Math.cos(r);
                double forward = ax * fx + az * fz, side = ax * fz - az * fx;
                double turn = Math.toRadians(net.minecraft.util.Mth.wrapDegrees(yaw - e.charmYaw)) / dt;
                // how the bones it hangs from are pitched right now: hanging straight down means the opposite
                float parents = 0;
                for (String b : new String[]{"root", "traveler", "body", "charm"}) {
                    var bone = getBone(b); if (bone.isPresent()) parents += bone.get().getRotX();
                }
                float hang = -parents;
                double driveX = -forward * 2.0 + Math.abs(ay) * 1.2;   // speeding up lays it back, braking and bumps throw it out
                double driveZ = side * 2.0 + turn * 0.3;
                for (float left = Math.min(dt, 3); left > 1e-4f; ) {      // spring, in small steps (k 0.35, damping 0.35 per tick)
                    float h = Math.min(0.5f, left); left -= h;
                    e.swingVx += (float) ((-(0.35 * (e.swingX - hang)) - 0.35 * e.swingVx + driveX) * h);
                    e.swingX += e.swingVx * h;
                    e.swingVz += (float) ((-(0.35 * e.swingZ) - 0.35 * e.swingVz + driveZ) * h);
                    e.swingZ += e.swingVz * h;
                    if (e.swingX < 0) { e.swingX = 0; if (e.swingVx < 0) e.swingVx *= -0.2f; }   // stops at his chest
                    if (e.swingX > 1.0f) { e.swingX = 1.0f; e.swingVx = Math.min(0, e.swingVx); }
                    e.swingZ = net.minecraft.util.Mth.clamp(e.swingZ, -0.6f, 0.6f);
                }
                e.charmPx = x; e.charmPy = y; e.charmPz = z; e.charmVx = vx; e.charmVy = vy; e.charmVz = vz; e.charmYaw = yaw; e.charmT = now;
            }
            float sx = e.swingX, sz = e.swingZ;
            getBone("charm_swing").ifPresent(b -> { b.setRotX(sx); b.setRotZ(sz); });
        }

        private void hide(String bone, boolean h) { getBone(bone).ifPresent(b -> b.setHidden(h)); }

        /** Ticks for the old eyes to close. Already-closed sleepy eyes need none; falling asleep is slow. */
        private static float close(String from, String to) {
            if (from.equals("sleepy")) return 0.01f;
            return switch (to) { case "nervous" -> 1.5f; case "curious" -> 2f; case "sad" -> 4f; case "sleepy" -> 7f; default -> 2.5f; };
        }
        /** Ticks for the new eyes to open. Sleepy eyes are a closed line already, so they just appear. */
        private static float open(String to) {
            return switch (to) { case "nervous" -> 2f; case "curious" -> 3f; case "sad" -> 5f; case "sleepy" -> 0.01f; default -> 3.5f; };
        }
        private static float overshoot(String to) {
            return switch (to) { case "nervous" -> 0.14f; case "curious" -> 0.1f; case "" -> 0.05f; default -> 0f; };
        }
        private static float easeInQuad(float x) { return x * x; }
        /** Opens fast and eases out, rising to 1 + over at 65% before settling back to 1. */
        static float openCurve(float u, float over) {
            if (over <= 0) return 1f - (1f - u) * (1f - u) * (1f - u);
            if (u < 0.65f) { float v = u / 0.65f; return (1f + over) * (1f - (1f - v) * (1f - v)); }
            float v = (u - 0.65f) / 0.35f; return 1f + over * (1f - v * v * (3f - 2f * v));
        }
    }

}
