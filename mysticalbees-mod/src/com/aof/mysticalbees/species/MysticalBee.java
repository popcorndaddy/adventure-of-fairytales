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
        return JobRules.band(level().getBiome(pos).value().getBaseTemperature(), pos.getY());
    }

    /** The climate band its species likes, or null before it is known (on a client, until the server syncs it). */
    public JobRules.Band likedClimate() {
        if (!level().isClientSide) {
            SpeciesData d = species();
            return d == null ? null : JobRules.Band.valueOf(d.climate().name());
        }
        String s = this.entityData.get(LIKES);
        return s.isEmpty() ? null : JobRules.Band.valueOf(s);
    }

    /** True when the bee is in its species' climate band (or before that is known). Works on both sides. */
    public boolean isComfortable() {
        JobRules.Band likes = likedClimate();
        return likes == null || likes == climateHere();
    }

    /**
     * Productive Bees asks this when a bee goes into a hive. A bee outside its climate stays twice as long (half speed,
     * nothing dies; owner, 20 Dec), and a Gale Bee's hive works twice as fast in a thunderstorm.
     */
    @Override
    public int getTimeInHive(boolean hasNectar) {
        int base = super.getTimeInHive(hasNectar);
        SpeciesData d = species();
        if (d == null) return base;
        return JobRules.timeInHive(base, d.job(), level().isThundering(), isComfortable());
    }

    /** An uneasy bee shows it now and then with the angry puff vanilla villagers use. */
    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            if (tickCount % 40 == 0 && getRandom().nextInt(3) == 0 && !isComfortable())
                level().addParticle(net.minecraft.core.particles.ParticleTypes.ANGRY_VILLAGER, getX(), getY() + 0.6, getZ(), 0, 0, 0);
            if (EasterEggs.THOR.equals(egg()) && thorSparkTick(tickCount, getId()) == 0) {   // a spark off his hammer
                double yaw = Math.toRadians(yBodyRot), side = 0.45, fwd = 0.15;
                level().addParticle(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
                        getX() - Math.cos(yaw) * side - Math.sin(yaw) * fwd, getY() + 0.15,
                        getZ() - Math.sin(yaw) * side + Math.cos(yaw) * fwd, 0, 0.05, 0);
            }
        } else {
            if (this.entityData.get(LIKES).isEmpty()) {   // tell clients the climate it likes (species data is server-only)
                JobRules.Band likes = likedClimate();
                if (likes != null) this.entityData.set(LIKES, likes.name());
            }
            if (EasterEggs.JACK_FROST.equals(egg())) jackFrost();
        }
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
    }

    public String egg() { return this.entityData.get(EGG); }

    public void setEgg(String egg) { this.entityData.set(EGG, egg); }

    @Override
    public void addAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (!egg().isEmpty()) tag.putString(EGG_TAG, egg());
    }

    @Override
    public void readAdditionalSaveData(net.minecraft.nbt.CompoundTag tag) {
        super.readAdditionalSaveData(tag);   // may roll a fresh bee's genes, and its egg, through setDefaultAttributes
        if (tag.contains(EGG_TAG)) setEgg(tag.getString(EGG_TAG));
    }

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
