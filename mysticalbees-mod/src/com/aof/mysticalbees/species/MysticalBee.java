package com.aof.mysticalbees.species;

import cy.jdkdigital.productivebees.common.entity.bee.ProductiveBee;
import cy.jdkdigital.productivebees.util.BeeAttribute;
import cy.jdkdigital.productivebees.util.BeeAttributes;
import com.aof.mysticalbees.nests.WildNest;
import com.aof.mysticalbees.species.jobs.JobRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.PoiTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Predicate;

/**
 * Base class for every Mystical Bees species: a real Productive Bees bee (its hives, cages, centrifuge, genes and
 * breeding work on it unchanged), with its values read from data/mysticalbees/mb_species/<name>.json.
 */
public class MysticalBee extends ProductiveBee {
    /** Where our bees can live: every beehive plus our own wild nests (data/mysticalbees/tags/blocks/bee_homes.json). */
    public static final TagKey<Block> HOMES = TagKey.create(Registries.BLOCK, new ResourceLocation("mysticalbees", "bee_homes"));

    private String flowerId;
    private TagKey<Block> flowerKey;

    /** Which rare look-alike this bee is ("" for none), synced so the client can draw it (EasterEggs, EggLayer). */
    private static final net.minecraft.network.syncher.EntityDataAccessor<String> EGG =
            net.minecraft.network.syncher.SynchedEntityData.defineId(MysticalBee.class, net.minecraft.network.syncher.EntityDataSerializers.STRING);
    static final String EGG_TAG = "MBEgg";
    /** The climate the species likes ("cold", "mild", "hot", or "" before the server sets it), synced because species
     *  files are server data: on a dedicated server the client has no species data of its own. */
    private static final net.minecraft.network.syncher.EntityDataAccessor<String> LIKES =
            net.minecraft.network.syncher.SynchedEntityData.defineId(MysticalBee.class, net.minecraft.network.syncher.EntityDataSerializers.STRING);
    /** The server's comfort answer for clients (Jade and the angry puff), packed by packComfort; -1 before it is known. */
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> MOOD =
            net.minecraft.network.syncher.SynchedEntityData.defineId(MysticalBee.class, net.minecraft.network.syncher.EntityDataSerializers.INT);
    /** The blocks that count for each climate near a hive (data/mysticalbees/tags/blocks/climate/*.json). */
    private static final java.util.Map<JobRules.Band, TagKey<Block>> CLIMATE_BLOCKS = java.util.Map.of(
            JobRules.Band.COLD, TagKey.create(Registries.BLOCK, new ResourceLocation("mysticalbees", "climate/cold")),
            JobRules.Band.MILD, TagKey.create(Registries.BLOCK, new ResourceLocation("mysticalbees", "climate/mild")),
            JobRules.Band.HOT, TagKey.create(Registries.BLOCK, new ResourceLocation("mysticalbees", "climate/hot")));
    /** Jack Frost's frosted grass: where and when each patch thaws again (not saved; any left over is ordinary snow). */
    private final java.util.ArrayDeque<long[]> frost = new java.util.ArrayDeque<>();
    /** Jack Frost frosts the grass under him for this many ticks. */
    static final int FROST_TICKS = 1200;

    public MysticalBee(EntityType<? extends Bee> type, Level level) {
        super(type, level);
        // Productive Bees' home search reads this field directly, so set it here as its own SolitaryBee does
        this.beehiveInterests = poi -> poi.is(PoiTypeTags.BEE_HOME) || WildNest.isWildNest(poi);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(4, new HiveTendGoal(this));   // tends crops from the hive's list when the species does
        this.goalSelector.addGoal(5, new com.aof.mysticalbees.species.jobs.BeeJobGoal(this));   // the species' job near its hive
    }

    /** The climate band where the bee is now: biome temperature, and every biome counts as cold high up. */
    public JobRules.Band climateHere() {
        BlockPos pos = blockPosition();
        return JobRules.seasonal(JobRules.band(level().getBiome(pos).value().getBaseTemperature(), pos.getY()),
                com.aof.mysticalbees.compat.Seasons.shift(level()));
    }

    /** The climate band its species likes, or null before it is known (on a client, until the server syncs it). */
    public JobRules.Band likedClimate() {
        if (!level().isClientSide) {
            SpeciesData d = species();
            return d == null || d.climate() == SpeciesData.Climate.ANY ? null : JobRules.Band.valueOf(d.climate().name());
        }
        String s = this.entityData.get(LIKES);
        return s.isEmpty() || s.equals(ANYWHERE) ? null : JobRules.Band.valueOf(s);
    }

    /** The undead Grave Bee works wither roses as a flower, so their withering never hurts it. */
    @Override
    public boolean canBeAffected(net.minecraft.world.effect.MobEffectInstance effect) {
        if (effect.getEffect() == net.minecraft.world.effect.MobEffects.WITHER && getType().equals(SpeciesItems.GRAVE_BEE.get())) return false;
        return super.canBeAffected(effect);
    }

    /** What LIKES holds for a species that is never uneasy. */
    static final String ANYWHERE = "ANY";

    /** True for a species that is comfortable anywhere (the Grave Bee). Works on both sides. */
    public boolean likesAnywhere() {
        if (!level().isClientSide) {
            SpeciesData d = species();
            return d != null && d.climate() == SpeciesData.Climate.ANY;
        }
        return ANYWHERE.equals(this.entityData.get(LIKES));
    }

    // ---------------------------------------------------------------- comfort (climate and neighbours; species/Relations)
    /** The last answer, worked out on the server every two seconds. */
    private Mood mood;

    /** How the bee feels and why: its comfort, its problems, and what is helping. */
    public record Mood(JobRules.Comfort comfort, java.util.Set<Relations.Problem> problems, boolean eased,
                       boolean moonCalm, boolean calmUpgrade, boolean thunderNear, boolean moonpetalCalm) {
        static final Mood CONTENT = new Mood(JobRules.Comfort.CONTENT, java.util.EnumSet.noneOf(Relations.Problem.class),
                false, false, false, false, false);

        int pack() {
            int bits = comfort.ordinal();
            for (Relations.Problem p : problems) bits |= 1 << (3 + p.ordinal());
            if (eased) bits |= 1 << 8;
            if (moonCalm) bits |= 1 << 9;
            if (calmUpgrade) bits |= 1 << 10;
            if (thunderNear) bits |= 1 << 11;
            if (moonpetalCalm) bits |= 1 << 12;
            return bits;
        }

        static Mood unpack(int bits) {
            if (bits < 0) return CONTENT;
            java.util.Set<Relations.Problem> ps = java.util.EnumSet.noneOf(Relations.Problem.class);
            for (Relations.Problem p : Relations.Problem.values()) if ((bits & (1 << (3 + p.ordinal()))) != 0) ps.add(p);
            return new Mood(JobRules.Comfort.values()[bits & 7], ps, (bits & (1 << 8)) != 0, (bits & (1 << 9)) != 0,
                    (bits & (1 << 10)) != 0, (bits & (1 << 11)) != 0, (bits & (1 << 12)) != 0);
        }
    }

    /** How the bee feels and why. On the server it is worked out (and kept two seconds); clients read the server's. */
    public Mood mood() {
        if (level().isClientSide) return Mood.unpack(this.entityData.get(MOOD));
        if (mood == null) mood = workOutMood();
        return mood;
    }

    /** Content, eased, uneasy or Unhappy (species/Relations). Works on both sides. */
    public JobRules.Comfort comfort() {
        return mood().comfort();
    }

    private Mood workOutMood() {
        JobRules.Band likes = likedClimate();
        boolean climateOff = likes != null && likes != climateHere();
        BlockPos hive = getHivePos();
        // a working Cinder Bee hive nearby warms this hive: its hot bees count as in their climate (owner, 27 Dec)
        if (climateOff && likes == JobRules.Band.HOT && hive != null && level() instanceof net.minecraft.server.level.ServerLevel warm
                && warm.isLoaded(hive) && com.aof.mysticalbees.species.jobs.HiveMarks.nearOther(warm, hive, "cinder_warm", JobRules.CINDER_WARM_RANGE))
            climateOff = false;
        boolean eased = climateOff && climateBlockNearHive(likes);
        HiveSurvey.Look look = hive != null && level() instanceof net.minecraft.server.level.ServerLevel sl && sl.isLoaded(hive)
                ? HiveSurvey.around(sl, hive) : null;
        String path = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath();
        var problems = Relations.problems(path, climateOff && !eased, look == null ? java.util.List.of() : look.neighbours(),
                look != null && look.moonpetalNear());
        boolean moon = look != null && look.moonHiveNear(), calm = look != null && look.calmUpgrade();
        boolean petal = look != null && look.moonpetalNear();
        return new Mood(Relations.comfort(problems, eased, moon, petal, calm), problems, eased, moon, calm,
                look != null && look.thunderHiveNear(), petal);
    }

    /** True when this bee's hive is troubled by a feud (so its bees scuffle with the other side when they meet). */
    public boolean feuding() {
        var ps = mood().problems();
        return !mood().calmUpgrade() && (ps.contains(Relations.Problem.HEAT_FEUD) || ps.contains(Relations.Problem.GRAVE_FEUD));
    }

    /** Is a block of this climate within the configured range of the bee's hive? A campfire only counts while lit. */
    public boolean climateBlockNearHive(JobRules.Band likes) {
        BlockPos hive = getHivePos();
        int r = com.aof.mysticalbees.MBConfig.CLIMATE_BLOCK_RANGE.get();
        if (hive == null || r <= 0) return false;
        BlockPos from = hive.offset(-r, -r, -r), to = hive.offset(r, r, r);
        if (!level().hasChunksAt(from, to)) return false;   // never load chunks for this
        TagKey<Block> tag = CLIMATE_BLOCKS.get(likes);
        for (BlockPos p : BlockPos.betweenClosed(from, to)) {
            BlockState st = level().getBlockState(p);
            if (st.is(tag) && (!st.hasProperty(net.minecraft.world.level.block.CampfireBlock.LIT)
                    || st.getValue(net.minecraft.world.level.block.CampfireBlock.LIT))) return true;
        }
        return false;
    }

    /**
     * Productive Bees asks this when a bee goes into a hive. An uneasy bee stays twice as long (half speed, nothing
     * dies; owner, 20 Dec), an eased one a third longer (owner, 21 Dec), an Unhappy one four times as long (owner,
     * 22 Dec); a Gale Bee's hive works twice as fast in a thunderstorm, or in any rain with a Thunder hive near it.
     */
    @Override
    public int getTimeInHive(boolean hasNectar) {
        int base = super.getTimeInHive(hasNectar);
        SpeciesData d = species();
        if (d == null) return base;
        mood = workOutMood();   // fresh as it goes in
        boolean storm = Relations.galeStormSpeed(level().isThundering(), level().isRaining(), mood.thunderNear());
        boolean fullMoon = JobRules.fullMoonNight(level().getMoonPhase(), level().getDayTime());
        boolean moonNear = "relics".equals(d.job()) && level() instanceof net.minecraft.server.level.ServerLevel sl && getHivePos() != null
                && com.aof.mysticalbees.species.jobs.HiveMarks.moonHiveWithin(sl, getHivePos(), Relations.GOOD_RANGE);
        return JobRules.timeInHive(base, d.job(), storm, mood.comfort(), fullMoon, moonNear);
    }

    /** An uneasy bee shows it now and then with the angry puff vanilla villagers use; an Unhappy one more often. */
    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            var c = comfort();
            if (tickCount % 40 == 0 && (c == JobRules.Comfort.UNHAPPY || (c == JobRules.Comfort.UNEASY && getRandom().nextInt(3) == 0)))
                level().addParticle(net.minecraft.core.particles.ParticleTypes.ANGRY_VILLAGER, getX(), getY() + 0.6, getZ(), 0, 0, 0);
            if (EasterEggs.THOR.equals(egg()) && thorSparkTick(tickCount, getId()) == 0) {   // a spark off his hammer
                double yaw = Math.toRadians(yBodyRot), side = 0.45, fwd = 0.15;
                level().addParticle(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
                        getX() - Math.cos(yaw) * side - Math.sin(yaw) * fwd, getY() + 0.15,
                        getZ() - Math.sin(yaw) * side + Math.cos(yaw) * fwd, 0, 0.05, 0);
            }
            eggParticles();
        } else {
            if (this.entityData.get(LIKES).isEmpty()) {   // tell clients the climate it likes (species data is server-only)
                JobRules.Band likes = likedClimate();
                if (likes != null) this.entityData.set(LIKES, likes.name());
                else if (likesAnywhere()) this.entityData.set(LIKES, ANYWHERE);
            }
            if ((tickCount + getId()) % 40 == 0) {   // how it feels, for Jade and the puff; feuds and staying Unhappy
                mood = workOutMood();
                int packed = mood.pack();
                if (packed != this.entityData.get(MOOD)) this.entityData.set(MOOD, packed);
                unhappyClock();
                if (feuding()) scuffle();
            }
            if (oldWildFrost) { oldWildFrost = false; Migration.migrate(this); return; }
            if (EasterEggs.JACK_FROST.equals(egg())) jackFrost();
            if (!checkedTrip) { checkedTrip = true; madeTrip(); }
        }
    }

    // ---------------------------------------------------------------- feuds and staying Unhappy (owner, 22 Dec)
    static final String UNHAPPY_SINCE = "MBUnhappySince";
    /** When this bee last scuffled (not saved: a restart only lets the next scuffle come a little sooner). */
    private long lastScuffle = Long.MIN_VALUE / 2;

    /** Remembers when the bee became Unhappy; Relations.leavesAsSwarm says when it has had enough (swarm/Swarms). */
    private void unhappyClock() {
        long now = level().getGameTime();
        var data = getPersistentData();
        if (comfort() != JobRules.Comfort.UNHAPPY) { data.remove(UNHAPPY_SINCE); return; }
        if (!data.contains(UNHAPPY_SINCE)) data.putLong(UNHAPPY_SINCE, now);
        if (Relations.leavesAsSwarm(data.getLong(UNHAPPY_SINCE), now)) {
            data.remove(UNHAPPY_SINCE);
            com.aof.mysticalbees.swarm.Swarms.leaveUnhappy((net.minecraft.server.level.ServerLevel) level(), this);
        }
    }

    /**
     * Bees of feuding hives scuffle when they meet (owner, 22 Dec: "i wish they were slightly hostile to each other ...
     * not just work slower"): they bump apart with an angry puff, and about one scuffle in four ends in a sting
     * ("never enough to REALLY hurt or kill them"): 1 damage, never below 2 health, and the stinger keeps its sting. The
     * sting has no attacker, so it never sets off a bee's real anger.
     */
    private void scuffle() {
        var level = (net.minecraft.server.level.ServerLevel) level();
        long now = level.getGameTime();
        if (now - lastScuffle < Relations.SCUFFLE_EVERY) return;
        String me = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath();
        for (MysticalBee other : level.getEntitiesOfClass(MysticalBee.class, getBoundingBox().inflate(Relations.SCUFFLE_RANGE))) {
            if (other == this || !other.isAlive() || now - other.lastScuffle < Relations.SCUFFLE_EVERY) continue;
            String them = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(other.getType()).getPath();
            if (!Relations.feud(me, them)) continue;
            lastScuffle = other.lastScuffle = now;
            var away = other.position().subtract(position()).normalize().scale(0.35);
            other.push(away.x, 0.1, away.z);
            push(-away.x, 0.1, -away.z);
            for (MysticalBee b : java.util.List.of(this, other))
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.ANGRY_VILLAGER, b.getX(), b.getY() + 0.6, b.getZ(), 1, 0, 0, 0, 0);
            level.playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.BEE_HURT, net.minecraft.sounds.SoundSource.NEUTRAL, 0.5F, 1.3F);
            if (getRandom().nextInt(Relations.STING_ONE_IN) == 0) {
                MysticalBee stung = getRandom().nextBoolean() ? other : this;
                float dmg = Relations.stingDamage(stung.getHealth());
                if (dmg > 0) {
                    stung.hurt(level.damageSources().generic(), dmg);
                    level.playSound(null, stung.blockPosition(), net.minecraft.sounds.SoundEvents.BEE_STING, net.minecraft.sounds.SoundSource.NEUTRAL, 0.6F, 1.0F);
                }
            }
            return;
        }
    }

    // ---------------------------------------------------------------- bees made from others
    // Ember Bees from Cinder Bees near lava (owner, 22 Dec: "Lava only"); Frost Bees from Rime Bees kept somewhere
    // bitterly cold (owner, 22 Dec). Only from a hive the player keeps, never a wild nest; the new bee keeps the old
    // one's genes, name and home.
    static final String LAVA_TRIPS = "MBLavaTrips", FROST_TRIPS = "MBFrostTrips";
    /** Where a Rime Bee's hive can turn it into a Frost Bee: the Twilight Forest's snowy forest and glacier, Aquamirae's
     *  Ice Maze (data/mysticalbees/tags/worldgen/biome/makes_frost_bees.json). */
    public static final TagKey<net.minecraft.world.level.biome.Biome> MAKES_FROST = TagKey.create(Registries.BIOME,
            new ResourceLocation("mysticalbees", "makes_frost_bees"));
    /** Checked once per entity: a bee that has just come out of its hive starts right at the hive. */
    private boolean checkedTrip;

    /** A bee that has just come out of a player's hive counts a trip toward turning into another kind. */
    private void madeTrip() {
        if (!(level() instanceof net.minecraft.server.level.ServerLevel level) || tickCount > 2) return;
        boolean cinder = getType().equals(SpeciesItems.CINDER_BEE.get()), rime = getType().equals(SpeciesItems.RIME_BEE.get());
        if (!cinder && !rime) return;
        BlockPos hive = getHivePos();
        if (hive == null || hive.getCenter().distanceToSqr(position()) > 4.0 || !level.isLoaded(hive)) return;
        boolean wild = level.getBlockEntity(hive) instanceof com.aof.mysticalbees.nests.WildNestBlockEntity;
        if (cinder) {
            if (wild || !lavaNear(level, hive)) return;
            int trip = getPersistentData().getInt(LAVA_TRIPS) + 1;
            getPersistentData().putInt(LAVA_TRIPS, trip);
            if (JobRules.lavaChanges(trip, getRandom().nextDouble())) become(level, SpeciesItems.EMBER_BEE.get());
        } else {
            boolean cold = level.getBiome(hive).is(MAKES_FROST);
            if (wild || !cold) return;
            int trip = getPersistentData().getInt(FROST_TRIPS) + 1;
            getPersistentData().putInt(FROST_TRIPS, trip);
            if (JobRules.frostChanges(trip, cold, wild, getRandom().nextDouble())) become(level, SpeciesItems.FROST_BEE.get());
        }
    }

    public static boolean lavaNear(net.minecraft.server.level.ServerLevel level, BlockPos hive) {
        int r = JobRules.LAVA_RANGE;
        BlockPos from = hive.offset(-r, -r, -r), to = hive.offset(r, r, r);
        if (!level.hasChunksAt(from, to)) return false;
        for (BlockPos p : BlockPos.betweenClosed(from, to))
            if (level.getFluidState(p).is(net.minecraft.tags.FluidTags.LAVA)) return true;
        return false;
    }

    /**
     * Swaps this bee for one of {@code type} in the same place, with the same genes, name and home. Its look-alike
     * carries over (Prometheus becomes the Phoenix, a Snow Queen becomes Jack Frost). A Rime Bee with none rolls for
     * Jack Frost as it turns, since Frost Bees are only made (owner, 22 Dec: Jack Frost "should be for the frost bee");
     * an Ember Bee made from lava keeps the Cinder Bee's look-alike or none, as approved for batch 2.
     */
    public void become(net.minecraft.server.level.ServerLevel level, EntityType<MysticalBee> type) {
        MysticalBee made = type.create(level);
        if (made == null) return;
        net.minecraft.nbt.CompoundTag t = this.saveWithoutId(new net.minecraft.nbt.CompoundTag());
        t.remove("UUID");
        t.remove("Leash");   // a lead stays with the old bee's knot; the new bee starts free
        made.load(t);
        String path = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(type).getPath();
        String egg = EasterEggs.afterChange(path, egg());
        if (egg.isEmpty() && type == SpeciesItems.FROST_BEE.get()) egg = EasterEggs.roll(path, getRandom());
        made.setEgg(egg);
        made.getPersistentData().remove(LAVA_TRIPS);
        made.getPersistentData().remove(FROST_TRIPS);
        made.checkedTrip = true;
        level.addFreshEntity(made);
        boolean frost = type == SpeciesItems.FROST_BEE.get();
        level.sendParticles(frost ? net.minecraft.core.particles.ParticleTypes.SNOWFLAKE : net.minecraft.core.particles.ParticleTypes.FLAME,
                getX(), getY() + 0.3, getZ(), 12, 0.25, 0.2, 0.25, 0.02);
        level.playSound(null, blockPosition(), frost ? net.minecraft.sounds.SoundEvents.GLASS_BREAK : net.minecraft.sounds.SoundEvents.BLAZE_SHOOT,
                net.minecraft.sounds.SoundSource.NEUTRAL, 0.4F, 1.6F);
        this.discard();
    }

    /** Now and then a small flame off Prometheus's torch or the Phoenix's tail, a soul off Little Warden's heart or a
     *  sleepy "Zz" from Sleepyhead. */
    private void eggParticles() {
        String egg = egg();
        if (egg.isEmpty() || EasterEggs.THOR.equals(egg)) return;
        net.minecraft.core.particles.ParticleOptions p;
        double side, fwd, up;   // where on the bee, in blocks: to its right, ahead, above its feet
        if (EasterEggs.PROMETHEUS.equals(egg)) {
            if (tickCount % 6 != 0 || getRandom().nextInt(3) != 0) return;
            p = net.minecraft.core.particles.ParticleTypes.SMALL_FLAME; side = 0.31; fwd = 0.22; up = 0.55;
        } else if (EasterEggs.PHOENIX.equals(egg)) {
            if (tickCount % 10 != 0 || getRandom().nextInt(2) != 0) return;
            p = net.minecraft.core.particles.ParticleTypes.SMALL_FLAME; side = 0; fwd = -0.6; up = 0.4;
        } else if (EasterEggs.LITTLE_WARDEN.equals(egg)) {
            if (tickCount % 80 != 0 || getRandom().nextInt(2) != 0) return;
            p = net.minecraft.core.particles.ParticleTypes.SCULK_SOUL; side = 0; fwd = -0.06; up = 0.6;
        } else if (EasterEggs.SLEEPYHEAD.equals(egg)) {   // "Zz": two letters, a moment apart, while it hovers
            int t = (tickCount + getId() * 13) % 90;
            if ((t != 0 && t != 12) || getDeltaMovement().lengthSqr() > 0.01) return;
            p = com.aof.mysticalbees.MysticalBees.SLEEP_Z.get(); side = 0.1; fwd = 0.2; up = 0.7;
        } else return;
        double yaw = Math.toRadians(yBodyRot);
        level().addParticle(p, getX() - Math.cos(yaw) * side - Math.sin(yaw) * fwd, getY() + up,
                getZ() - Math.sin(yaw) * side + Math.cos(yaw) * fwd, 0, 0.01, 0);
    }

    /** How long Thor's hammer waits between crackles, and how long one lasts, in ticks. */
    public static final int THOR_CYCLE = 60, THOR_CRACKLE = 6;

    /** Where this tick falls in Thor's crackle: 0 to THOR_CRACKLE - 1 while it crackles, -1 otherwise. */
    public static int thorSparkTick(int tickCount, int id) {
        int t = Math.floorMod(tickCount + id * 37, THOR_CYCLE);
        return t < THOR_CRACKLE ? t : -1;
    }

    /** Now and then a light frost (a thin snow layer) on the grass block under Jack Frost, which thaws after a minute. */
    private void jackFrost() {
        net.minecraft.server.level.ServerLevel level = (net.minecraft.server.level.ServerLevel) level();
        long now = level.getGameTime();
        while (!frost.isEmpty() && frost.peekFirst()[1] <= now) {
            BlockPos p = BlockPos.of(frost.pollFirst()[0]);
            if (level.isLoaded(p) && level.getBlockState(p).is(net.minecraft.world.level.block.Blocks.SNOW)
                    && level.getBlockState(p).getValue(net.minecraft.world.level.block.SnowLayerBlock.LAYERS) == 1)
                level.removeBlock(p, false);
        }
        if (tickCount % 100 != 0 || getRandom().nextInt(3) != 0 || climateHere() == JobRules.Band.HOT || frost.size() >= 8) return;
        BlockPos.MutableBlockPos p = blockPosition().mutable();
        for (int i = 0; i < 4 && level.isLoaded(p) && level.getBlockState(p).isAir(); i++) p.move(net.minecraft.core.Direction.DOWN);
        if (!level.isLoaded(p) || !level.getBlockState(p).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)) return;
        BlockPos top = p.above();
        if (!level.getBlockState(top).isAir()) return;
        level.setBlockAndUpdate(top, net.minecraft.world.level.block.Blocks.SNOW.defaultBlockState());
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE, top.getX() + 0.5, top.getY() + 0.2, top.getZ() + 0.5, 6, 0.3, 0.1, 0.3, 0.01);
        frost.addLast(new long[]{top.asLong(), now + FROST_TICKS});
    }

    /** The species file's id, which is this bee's entity type id, for example mysticalbees:meadow_bee. */
    public String speciesId() {
        return net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(getType()).toString();
    }

    /** This species' data, or null before the data has loaded (only on a client). */
    public SpeciesData species() {
        return SpeciesLoader.get(speciesId());
    }

    /** Productive Bees gives every new bee random genes; ours then take the species' starting values and, rarely,
     *  turn out to be one of the look-alikes (rolled once here, so young never inherit it). */
    @Override
    public void setDefaultAttributes() {
        boolean fresh = !hasBeeAttributes();
        super.setDefaultAttributes();
        if (fresh) {
            applyStartingGenes();
            String egg = EasterEggs.roll(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath(), getRandom());
            if (!egg.isEmpty()) EasterEggs.apply(this, egg);
        }
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(EGG, "");
        this.entityData.define(LIKES, "");
        this.entityData.define(MOOD, -1);
    }

    public String egg() { return this.entityData.get(EGG); }

    public void setEgg(String egg) { this.entityData.set(EGG, egg); }

    /** Set when this bee loaded from a 1.4.0 save as an old wild frost_bee; it becomes a Rime Bee on its next tick. */
    private boolean oldWildFrost;

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!egg().isEmpty()) tag.putString(EGG_TAG, egg());
        tag.putBoolean(Migration.SAVED_V3, true);
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);   // may roll a fresh bee's genes, and its egg, through setDefaultAttributes
        if (tag.contains(EGG_TAG)) setEgg(tag.getString(EGG_TAG));
        String path = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(getType()).getPath();
        // a bee Productive Bees saved always has bee_type; a /summon or spawn egg tag doesn't, so a new Frost Bee made
        // from such a tag isn't taken for an old one
        oldWildFrost = tag.contains("bee_type") && Migration.oldWildFrost(path, tag.getBoolean(Migration.SAVED_V3));
    }

    /** True for a bee that loaded from a 1.4.0 save as an old wild frost_bee (for the self-test). */
    public boolean needsMigration() { return oldWildFrost; }

    /** Thor, Jack Frost and the May Queen go by their own names unless a player names them. */
    @Override
    protected net.minecraft.network.chat.Component getTypeName() {
        String egg = egg();
        return egg.isEmpty() ? super.getTypeName() : net.minecraft.network.chat.Component.translatable("entity.mysticalbees.egg." + egg);
    }

    void applyStartingGenes() {
        SpeciesData d = species();
        if (d == null) return;
        d.startingGenes().forEach((name, value) -> {
            BeeAttribute<Integer> a = BeeAttributes.map.get(name);
            if (a != null) setAttributeValue(a, value);
        });
        setHealth(getMaxHealth());
    }

    /** Productive Bees only sends a bee home to blocks in this tag; ours include the Meadow Nest. */
    @Override
    public TagKey<Block> getNestingTag() {
        return HOMES;
    }

    /** Where a homeless bee looks for a new home: any beehive, as Productive Bees' bees do, or a Meadow Nest. */
    @Override
    public Predicate<Holder<PoiType>> getBeehiveInterests() {
        return beehiveInterests;
    }

    @Override
    public boolean isFlowerBlock(BlockState state) {
        SpeciesData d = species();
        if (d == null) return super.isFlowerBlock(state);
        if (!d.flowerTag().equals(flowerId)) {   // built once, not on every block the flower search looks at
            flowerKey = TagKey.create(Registries.BLOCK, new ResourceLocation(d.flowerTag()));
            flowerId = d.flowerTag();
        }
        if (state.is(flowerKey)) return true;
        for (String b : d.flowerBlocks())   // existing blocks that also count (owner, 20 Dec)
            if (net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString().equals(b)) return true;
        return false;
    }
}
