package com.aof.weather.storm;

import com.aof.weather.Seasons;
import com.aof.weather.TumbleweedEntity;
import com.aof.weather.WeatherConfig;
import com.aof.weather.net.WeatherNet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Runs the weather of each dimension on the server: wind, storms coming and going, and what they do. */
public final class Director {
    public static final TagKey<Block> WARM = TagKey.create(Registries.BLOCK, new ResourceLocation("aof_weather", "warm"));
    private static final UUID SAND_SLOW = UUID.fromString("5d0e4c1e-3a43-4bde-9c7e-0f5a6f6f2a11");
    /** Players a tornado or dust devil has thrown, until this game time: their next landing hurts less. */
    private static final Map<UUID, Long> THROWN = new HashMap<>();
    private static final Map<UUID, Float> FREEZE = new HashMap<>();
    private static final Map<UUID, Boolean> WARM_NEAR = new HashMap<>();

    private Director() {}

    public static boolean hasWeather(ServerLevel l) {
        return WeatherConfig.DIMENSIONS.get().contains(l.dimension().location().toString()) && l.dimensionType().hasSkyLight() && !l.dimensionType().hasCeiling();
    }

    public static void tick(ServerLevel l) {
        if (!hasWeather(l)) return;
        WeatherData d = WeatherData.get(l);
        long now = l.getGameTime();
        RandomSource r = l.random;
        Seasons.Now season = Seasons.now(l);
        if (now % 20 == 0) {
            if (WeatherConfig.WIND.get()) d.wind.step(Wind.seasonBase(season.sub()), r::nextDouble);
            else { d.wind.strength = 0; d.wind.gust = 0; }
        }
        // storms drift and age
        for (var it = d.storms.iterator(); it.hasNext(); ) {
            Storm s = it.next();
            steer(l, d, s, r);
            s.x += s.vx; s.z += s.vz; s.age++;
            if (s.over() || !WeatherConfig.ON.get(s.type).get()) it.remove();
        }
        List<ServerPlayer> players = l.players();
        if (players.isEmpty()) return;
        int check = WeatherConfig.CHECK_SECONDS.get() * 20;
        for (ServerPlayer p : players) {
            if ((now + (p.getId() * 37L)) % check == 0) trySpawn(l, d, p, season, r, check);
            affect(l, d, p, now);
        }
        if (now % 2 == 0) for (Storm s : d.storms) if (s.type.column()) whirl(l, s, now);
        if (now % 20 == 0) {
            for (ServerPlayer p : players) {
                snow(l, d, p, r);
                lightning(l, d, p, r);
                if (now % 100 == 0) TumbleweedEntity.trySpawn(l, p, d, r);
                WeatherNet.send(p, sync(d, p, now));
            }
            THROWN.values().removeIf(t -> t < now);
        }
    }

    // ---- storms coming ----
    private static void trySpawn(ServerLevel l, WeatherData d, ServerPlayer p, Seasons.Now season, RandomSource r, int check) {
        if (d.storms.size() >= WeatherConfig.MOST_STORMS.get()) return;
        for (StormType t : StormType.values()) {
            if (!WeatherConfig.ON.get(t).get()) continue;
            double chance = check / (WeatherConfig.DAYS.get(t).get() * 24000) * t.weight(season.sub());
            if (chance <= 0 || r.nextDouble() >= chance) continue;
            Storm s = place(l, d, t, p, r);
            if (s != null) { d.storms.add(s); sendAll(l, d); return; }       // one new storm per check is plenty
        }
    }

    /** Puts a new storm of this kind where it fits around the player, or null if it can't happen here now. */
    public static Storm place(ServerLevel l, WeatherData d, StormType t, Player p, RandomSource r) {
        BlockPos at = p.blockPosition();
        if (!fits(l, t, at)) return null;
        for (Storm o : d.storms) if (o.type == t && (o.at(at.getX(), at.getZ(), 0) > 0 || t.column() && dist(o, at) < 160)) return null;   // one of a kind per area
        if (t == StormType.TORNADO && rainstormAt(d, at.getX(), at.getZ()) < .6f) return null;
        float radius = t.minRadius + r.nextFloat() * (t.maxRadius - t.minRadius);
        int life = t.minLife + r.nextInt(t.maxLife - t.minLife + 1);
        Wind w = d.wind; double x, z, speed;
        if (t == StormType.DUST_DEVIL) {
            double a = r.nextDouble() * Math.PI * 2, dist = 28 + r.nextDouble() * 40;
            x = at.getX() + Math.cos(a) * dist; z = at.getZ() + Math.sin(a) * dist; speed = .05;
            if (!fits(l, t, BlockPos.containing(x, at.getY(), z))) return null;
        } else if (t == StormType.TORNADO) {
            double dist = 90 + r.nextDouble() * 70, side = (r.nextDouble() - .5) * 100;   // close enough to see in its few minutes
            x = at.getX() - w.dx() * dist - w.dz() * side; z = at.getZ() - w.dz() * dist + w.dx() * side; speed = .12;
        } else {
            // it lasts only a few minutes, so it forms around you, a little upwind, and drifts over while it grows in
            double dist = radius * (.2 + r.nextDouble() * .3);
            x = at.getX() - w.dx() * dist; z = at.getZ() - w.dz() * dist; speed = .03 + r.nextDouble() * .03;
        }
        return new Storm(d.nextId++, t, x, z, w.dx() * speed, w.dz() * speed, radius, life, 0, r.nextLong());
    }
    private static double dist(Storm s, BlockPos p) { return Math.hypot(s.x - p.getX(), s.z - p.getZ()); }

    /** Whether a storm of this kind can happen at this spot (biome and what falls from the sky there). */
    public static boolean fits(ServerLevel l, StormType t, BlockPos at) {
        Holder<Biome> b = l.getBiome(at);
        Biome bio = b.value();
        boolean sandy = b.is(Tags.Biomes.IS_DESERT) || b.is(BiomeTags.IS_BADLANDS);
        boolean wet = bio.hasPrecipitation();
        return switch (t) {
            case BLIZZARD -> wet && bio.coldEnoughToSnow(at);
            case RAINSTORM -> wet && bio.warmEnoughToRain(at) && !sandy;
            case HIGH_WIND -> true;
            case SANDSTORM -> sandy;
            case DUST_DEVIL -> (sandy || b.is(BiomeTags.IS_SAVANNA)) && !l.isRainingAt(at.above(2));
            case TORNADO -> wet && bio.warmEnoughToRain(at) && !b.is(BiomeTags.IS_OCEAN) && !b.is(BiomeTags.IS_MOUNTAIN) && !b.is(BiomeTags.IS_RIVER);
        };
    }
    /** Inside a rainstorm's area at all (however far it has grown in yet). */
    private static boolean underRainstorm(WeatherData d, double x, double z) {
        for (Storm s : d.storms) if (s.type == StormType.RAINSTORM && !s.ending() && Math.hypot(s.x - x, s.z - z) < s.radius) return true;
        return false;
    }
    private static float rainstormAt(WeatherData d, double x, double z) {
        float k = 0; for (Storm s : d.storms) if (s.type == StormType.RAINSTORM) k = Math.max(k, s.at(x, z, 0)); return k;
    }

    /** Storms follow the wind; tornadoes weave, dust devils wander; a column outside the land it needs dies away. */
    private static void steer(ServerLevel l, WeatherData d, Storm s, RandomSource r) {
        Wind w = d.wind;
        if (s.type == StormType.DUST_DEVIL) {
            if (s.age % 20 == 0) { s.vx = Mth.clamp(s.vx + (r.nextDouble() - .5) * .06, -.1, .1); s.vz = Mth.clamp(s.vz + (r.nextDouble() - .5) * .06, -.1, .1); }
        } else if (s.type == StormType.TORNADO) {
            double weave = Math.sin((s.age + (s.seed & 255)) / 140.0) * .05;
            double tx = w.dx() * .12 - w.dz() * weave, tz = w.dz() * .12 + w.dx() * weave;
            s.vx += (tx - s.vx) * .01; s.vz += (tz - s.vz) * .01;
            if (s.age % 20 == 0 && !s.ending() && !s.held && !underRainstorm(d, s.x, s.z)) s.endSoon();   // no storm cloud above it: it ropes out
        } else {
            double sp = Math.hypot(s.vx, s.vz);
            s.vx += (w.dx() * sp - s.vx) * .002; s.vz += (w.dz() * sp - s.vz) * .002;
        }
        if (s.type.column() && !s.held && s.age % 40 == 0 && !s.ending()) {
            BlockPos at = BlockPos.containing(s.x, 64, s.z);
            if (l.isLoaded(at) && !fits(l, s.type, at)) s.endSoon();
        }
    }

    // ---- what storms do ----
    /** Strongest storm of this kind felt at a spot, 0..1. */
    public static float felt(WeatherData d, StormType t, double x, double z) {
        float k = 0; for (Storm s : d.storms) if (s.type == t) k = Math.max(k, s.at(x, z, 0)); return k;
    }
    public static boolean exposed(ServerLevel l, LivingEntity e) { return l.canSeeSky(BlockPos.containing(e.getEyePosition())) && !com.aof.weather.WeatherHooks.sheltered(l, e.blockPosition()); }

    private static void affect(ServerLevel l, WeatherData d, ServerPlayer p, long now) {
        if (p.isCreative() || p.isSpectator()) { clearSlow(p); return; }
        boolean out = exposed(l, p);
        // blizzard: you freeze slowly unless you're dressed for it, by a fire, or under a roof
        float bz = out ? felt(d, StormType.BLIZZARD, p.getX(), p.getZ()) : 0;
        double secs = WeatherConfig.FREEZE_SECONDS.get();
        if (bz > .25f && secs > 0 && p.canFreeze()) {
            if (now % 40 == 0 || !WARM_NEAR.containsKey(p.getUUID())) WARM_NEAR.put(p.getUUID(), warmNear(l, p.blockPosition()));
            if (!WARM_NEAR.get(p.getUUID())) {
                float acc = FREEZE.getOrDefault(p.getUUID(), 0f) + 2 + (float) (p.getTicksRequiredToFreeze() / (secs * 20) * bz);
                int add = (int) acc;
                FREEZE.put(p.getUUID(), acc - add);
                p.setTicksFrozen(Math.min(p.getTicksRequiredToFreeze() + 1, p.getTicksFrozen() + add));
            }
        }
        // sandstorm: sand in your eyes slows you outside, unless you wear a helmet
        if (now % 20 == 0) {
            float sd = out ? felt(d, StormType.SANDSTORM, p.getX(), p.getZ()) : 0;
            boolean helmet = WeatherConfig.HELMET_STOPS_SAND.get() && !p.getItemBySlot(EquipmentSlot.HEAD).isEmpty();
            double slow = helmet ? 0 : WeatherConfig.SAND_SLOW.get() * Math.max(0, (sd - .3f) / .7f);
            AttributeInstance a = p.getAttribute(Attributes.MOVEMENT_SPEED);
            if (a != null) {
                AttributeModifier m = a.getModifier(SAND_SLOW);
                if (slow < .005) { if (m != null) a.removeModifier(SAND_SLOW); }
                else if (m == null || Math.abs(m.getAmount() + slow) > .005) {
                    if (m != null) a.removeModifier(SAND_SLOW);
                    a.addTransientModifier(new AttributeModifier(SAND_SLOW, "Sandstorm", -slow, AttributeModifier.Operation.MULTIPLY_TOTAL));
                }
            }
        }
        // the wind nudges dropped items that lie in the open
        if (now % 5 == 0) {
            float wind = windAt(d, p.getX(), p.getZ());
            if (wind > .45f) for (ItemEntity it : l.getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(24))) {
                if (!it.onGround() || !l.canSeeSky(it.blockPosition()) || com.aof.weather.WeatherHooks.sheltered(l, it.blockPosition())) continue;
                double f = (wind - .45f) * .02;
                it.setDeltaMovement(it.getDeltaMovement().add(d.wind.dx() * f, 0, d.wind.dz() * f));
            }
        }
    }
    private static void clearSlow(Player p) {
        AttributeInstance a = p.getAttribute(Attributes.MOVEMENT_SPEED);
        if (a != null && a.getModifier(SAND_SLOW) != null) a.removeModifier(SAND_SLOW);
    }
    /** Wind strength at a spot, storms included, 0..1. */
    public static float windAt(WeatherData d, double x, double z) {
        float k = d.wind.felt();
        for (Storm s : d.storms) if (!s.type.column()) k = Math.max(k, s.type.wind * s.at(x, z, 0));
        return k;
    }
    private static boolean warmNear(ServerLevel l, BlockPos at) {
        for (BlockPos q : BlockPos.betweenClosed(at.offset(-5, -2, -5), at.offset(5, 3, 5))) {
            BlockState s = l.getBlockState(q);
            if (!s.is(WARM)) continue;
            if (s.hasProperty(BlockStateProperties.LIT) && !s.getValue(BlockStateProperties.LIT)) continue;
            return true;
        }
        return false;
    }

    /** Tornadoes and dust devils pull in, spin, lift and throw what's near them (players are moved on their own client). */
    private static void whirl(ServerLevel l, Storm s, long now) {
        double reach = s.reach();
        AABB box = new AABB(s.x - reach, l.getMinBuildHeight(), s.z - reach, s.x + reach, l.getMaxBuildHeight(), s.z + reach);
        for (Entity e : l.getEntities((Entity) null, box, e -> e instanceof LivingEntity || e instanceof ItemEntity || e instanceof net.minecraft.world.entity.ExperienceOrb || e instanceof TumbleweedEntity)) {
            if (e instanceof Player pl) { if (s.at(e.getX(), e.getZ(), 0) > .1f) THROWN.put(pl.getUUID(), now + 200); continue; }
            if (e.isPassenger() || e.isVehicle() || e.noPhysics || com.aof.weather.WeatherHooks.sheltered(l, e.blockPosition())) continue;
            int ground = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(e.getX()), Mth.floor(e.getZ()));
            Vec3 v = Whirl.push(s, e.getX(), e.getY() - ground, e.getZ(), e.getDeltaMovement(), (float) (double) WeatherConfig.TORNADO_THROW.get(), 2);
            if (v != null) { e.setDeltaMovement(v); e.hurtMarked = true; e.fallDistance = 0; }
        }
    }
    /** Shared by the server and the local player: true if the player was recently thrown. */
    public static boolean thrown(Player p, long now) { Long t = THROWN.get(p.getUUID()); return t != null && t >= now; }

    private static void snow(ServerLevel l, WeatherData d, ServerPlayer p, RandomSource r) {
        int most = WeatherConfig.SNOW_LAYERS.get();
        float k = felt(d, StormType.BLIZZARD, p.getX(), p.getZ());
        if (most <= 0 || k < .5f) return;
        for (int i = 0; i < 3; i++) {
            if (r.nextFloat() > k) continue;
            BlockPos top = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, p.blockPosition().offset(r.nextInt(81) - 40, 0, r.nextInt(81) - 40));
            if (!l.isLoaded(top) || com.aof.weather.WeatherHooks.sheltered(l, top) || !l.getBiome(top).value().coldEnoughToSnow(top) || l.getBrightness(LightLayer.BLOCK, top) >= 10) continue;
            BlockState s = l.getBlockState(top);
            if (s.is(Blocks.SNOW)) {
                int n = s.getValue(SnowLayerBlock.LAYERS);
                if (n < most) l.setBlockAndUpdate(top, s.setValue(SnowLayerBlock.LAYERS, n + 1));
            } else if (s.isAir() && Blocks.SNOW.defaultBlockState().canSurvive(l, top)) l.setBlockAndUpdate(top, Blocks.SNOW.defaultBlockState());
        }
    }

    private static void lightning(ServerLevel l, WeatherData d, ServerPlayer p, RandomSource r) {
        if (!WeatherConfig.LIGHTNING.get()) return;
        float k = Math.max(felt(d, StormType.RAINSTORM, p.getX(), p.getZ()), felt(d, StormType.TORNADO, p.getX(), p.getZ()));
        if (k < .5f || r.nextFloat() > .045f * k) return;
        double a = r.nextDouble() * Math.PI * 2, dist = 30 + r.nextDouble() * 90;
        BlockPos at = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.containing(p.getX() + Math.cos(a) * dist, 0, p.getZ() + Math.sin(a) * dist));
        if (!l.isLoaded(at) || com.aof.weather.WeatherHooks.sheltered(l, at)) return;
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(l);
        if (bolt == null) return;
        bolt.moveTo(Vec3.atBottomCenterOf(at)); bolt.setVisualOnly(true);        // a flash and thunder, never a fire
        l.addFreshEntity(bolt);
    }

    // ---- telling clients ----
    public static WeatherNet.Sync sync(WeatherData d, Player p, long now) {
        List<Storm> near = new ArrayList<>();
        for (Storm s : d.storms) if (Math.hypot(s.x - p.getX(), s.z - p.getZ()) < s.reach() + 640) near.add(s);
        return new WeatherNet.Sync(d.wind.angle, d.wind.strength, d.wind.gust, now, near);
    }
    public static void sendAll(ServerLevel l, WeatherData d) { for (ServerPlayer p : l.players()) WeatherNet.send(p, sync(d, p, l.getGameTime())); }
    public static void forget(UUID id) { THROWN.remove(id); FREEZE.remove(id); WARM_NEAR.remove(id); }
}
