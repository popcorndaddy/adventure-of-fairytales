package com.aof.mysticalbees.species.jobs;

import com.aof.mysticalbees.species.SpeciesItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraft.world.entity.animal.Sheep;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The parts of the hive jobs that work on the world around a marked hive rather than on one bee's visit (owner, 27 Dec):
 * the crop bees' animals, drops, trampling, explosions, fishing, dropped items and webs (CropJobs), the Glow Bee's
 * spawn guard, the Grave Bee's Soul Wax and the Cinder Bee's cooking (JobRules). Each effect asks "is a working hive
 * with this job near?", so two such hives near one spot still count once. Only loaded, ticking chunks are touched.
 */
public final class JobEvents {
    private JobEvents() {}

    private static final int R = CropJobs.RANGE;

    private static boolean near(ServerLevel level, Vec3 at, String job, int range) {
        return HiveMarks.near(level, BlockPos.containing(at), job, range);
    }

    // ---------------------------------------------------------------- drops: Cow, Pig, Rabbit, Fire, Grave
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onDrops(LivingDropsEvent e) {
        LivingEntity dead = e.getEntity();
        if (!(dead.level() instanceof ServerLevel level)) return;
        Vec3 at = dead.position();
        String animal = dead instanceof Cow ? "cow" : dead instanceof Pig ? "pig" : dead instanceof Rabbit ? "rabbit" : null;
        if (animal != null && !dead.isBaby() && near(level, at, animal, R)) {
            for (ItemEntity drop : List.copyOf(e.getDrops()))
                if (level.random.nextDouble() < CropJobs.EXTRA_DROP)
                    e.getDrops().add(new ItemEntity(level, at.x, at.y, at.z, drop.getItem().copyWithCount(1)));
        }
        if (near(level, at, "fire", R)) {   // Fire Bee: raw food comes out cooked
            for (ItemEntity drop : e.getDrops()) {
                ItemStack cooked = smelted(level, drop.getItem());
                if (!cooked.isEmpty() && drop.getItem().isEdible()) drop.setItem(cooked.copyWithCount(drop.getItem().getCount()));
            }
        }
        if ((dead.getMobType() == MobType.UNDEAD || dead.getType().is(GRAVE_UNDEAD)) && JobRules.graveDropsWax(true, 0, level.random.nextDouble())
                && near(level, at, "grave_wax", JobRules.GRAVE_RANGE))
            e.getDrops().add(new ItemEntity(level, at.x, at.y, at.z, new ItemStack(SpeciesItems.SOUL_WAX.get())));
    }

    /** Other mods' dead that count as undead for the Grave Bee whatever mob type they carry (Born in Chaos's, batch 8). */
    static final net.minecraft.tags.TagKey<net.minecraft.world.entity.EntityType<?>> GRAVE_UNDEAD = net.minecraft.tags.TagKey.create(
            net.minecraft.core.registries.Registries.ENTITY_TYPE, new net.minecraft.resources.ResourceLocation("mysticalbees", "grave_undead"));

    /** What a furnace makes of this stack, or empty. */
    static ItemStack smelted(ServerLevel level, ItemStack in) {
        SimpleContainer box = new SimpleContainer(in.copyWithCount(1));
        return level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, box, level)
                .map(r -> r.getResultItem(level.registryAccess()).copy()).orElse(ItemStack.EMPTY);
    }

    // ---------------------------------------------------------------- Cow: more milk
    @SubscribeEvent
    public static void onMilk(PlayerInteractEvent.EntityInteract e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !(e.getTarget() instanceof Cow cow) || cow.isBaby()) return;
        ItemStack held = e.getItemStack();
        if (!held.is(Items.BUCKET) || held.getCount() < 2 || !near(level, cow.position(), "cow", R)
                || level.random.nextDouble() >= CropJobs.EXTRA_MILK) return;
        // vanilla fills one bucket from this stack; a second one from the same stack fills too
        Player p = e.getEntity();
        held.shrink(1);
        if (!p.getInventory().add(new ItemStack(Items.MILK_BUCKET))) p.drop(new ItemStack(Items.MILK_BUCKET), false);
    }

    // ---------------------------------------------------------------- Earth: no trampling
    @SubscribeEvent
    public static void onTrample(BlockEvent.FarmlandTrampleEvent e) {
        if (e.getLevel() instanceof ServerLevel level && HiveMarks.near(level, e.getPos(), "earth", R)) e.setCanceled(true);
    }

    // ---------------------------------------------------------------- Deepslate: no blocks blown up near the hive
    @SubscribeEvent
    public static void onExplode(ExplosionEvent.Detonate e) {
        if (!(e.getLevel() instanceof ServerLevel level) || HiveMarks.hives(level, "deepslate").isEmpty()) return;
        e.getAffectedBlocks().removeIf(p -> HiveMarks.near(level, p, "deepslate", R));
    }

    // ---------------------------------------------------------------- Squid: more treasure
    @SubscribeEvent
    public static void onFished(ItemFishedEvent e) {
        var hook = e.getHookEntity();
        if (!(hook.level() instanceof ServerLevel level) || !near(level, hook.position(), "squid", R)
                || level.random.nextDouble() >= CropJobs.SQUID_TREASURE) return;
        Player player = e.getEntity();
        LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, hook.position())
                .withParameter(LootContextParams.TOOL, player.getMainHandItem()).withParameter(LootContextParams.THIS_ENTITY, hook)
                .withLuck(player.getLuck()).create(LootContextParamSets.FISHING);
        for (ItemStack stack : level.getServer().getLootData().getLootTable(BuiltInLootTables.FISHING_TREASURE).getRandomItems(params)) {
            ItemEntity item = new ItemEntity(level, hook.getX(), hook.getY(), hook.getZ(), stack);
            double dx = player.getX() - hook.getX(), dy = player.getY() - hook.getY(), dz = player.getZ() - hook.getZ();
            item.setDeltaMovement(dx * 0.1, dy * 0.1 + Math.sqrt(Math.sqrt(dx * dx + dy * dy + dz * dz)) * 0.08, dz * 0.1);   // flies to the player as a catch does
            level.addFreshEntity(item);
        }
    }

    // ---------------------------------------------------------------- Glow: no hostile spawns near the hive
    @SubscribeEvent
    public static void onSpawn(MobSpawnEvent.FinalizeSpawn e) {
        if (!(e.getLevel() instanceof ServerLevel level) || !(e.getEntity() instanceof Enemy)) return;
        if (e.getSpawnType() != MobSpawnType.NATURAL) return;
        if (near(level, new Vec3(e.getX(), e.getY(), e.getZ()), "glow", JobRules.GLOW_RANGE)) e.setSpawnCancelled(true);
    }

    // ---------------------------------------------------------------- the world-wide pass
    /** Bee Silk webs placed by Spider Bee hives: where, the mob it holds, and when. */
    private record Web(int mob, long at) {}
    private static final Map<ResourceKey<Level>, Map<Long, Web>> WEBS = new HashMap<>();

    /** Is this Bee Silk still holding its mob? (A stray web, from before a restart, is not.) */
    static boolean webHeld(ServerLevel level, BlockPos pos) {
        Map<Long, Web> m = WEBS.get(level.dimension());
        return m != null && m.containsKey(pos.asLong());
    }

    @SubscribeEvent
    public static void onServerStopped(net.minecraftforge.event.server.ServerStoppedEvent e) {
        WEBS.clear();
    }

    @SubscribeEvent
    public static void onTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        if (now % 5 == 0) air(level);
        if (now % 20 == 0) { webs(level, now); cinderCook(level, now); }
        if (now % CropJobs.PASS != 0) return;
        animals(level);
        spider(level, now);
        mysticalFlower(level);
    }

    /** Living, loaded mobs of {@code type} within range of any working hive with {@code job}, each once. */
    private static <T extends Entity> Set<T> around(ServerLevel level, String job, Class<T> type, int range) {
        Set<T> out = new HashSet<>();
        for (BlockPos hive : HiveMarks.hives(level, job)) {
            AABB box = new AABB(hive).inflate(range);
            if (!level.hasChunksAt(BlockPos.containing(box.minX, box.minY, box.minZ), BlockPos.containing(box.maxX, box.maxY, box.maxZ))) continue;
            for (T t : level.getEntitiesOfClass(type, box)) if (t.isAlive()) out.add(t);
        }
        return out;
    }

    /** Cow, Pig, Chicken, Sheep, Rabbit and Turtle: faster growing, sooner breeding, eggs and wool. */
    private static void animals(ServerLevel level) {
        ageing(around(level, "cow", Cow.class, R));
        ageing(around(level, "pig", Pig.class, R));
        ageing(around(level, "rabbit", Rabbit.class, R));
        ageing(around(level, "turtle", Turtle.class, R));
        for (Chicken c : around(level, "chicken", Chicken.class, R)) {
            if (!c.isBaby()) c.eggTime = CropJobs.eggTime(c.eggTime);
        }
        ageing(around(level, "chicken", Chicken.class, R));
        for (Sheep s : around(level, "sheep", Sheep.class, R)) {
            if (!s.isBaby() && s.isSheared() && level.random.nextDouble() < CropJobs.SHEEP_REGROW) {
                s.setSheared(false);
                level.sendParticles(ParticleTypes.HAPPY_VILLAGER, s.getX(), s.getY() + 1.0, s.getZ(), 3, 0.3, 0.2, 0.3, 0);
            }
        }
        ageing(around(level, "sheep", Sheep.class, R));
    }

    private static void ageing(Set<? extends AgeableMob> mobs) {
        for (AgeableMob m : mobs) {
            int age = m.getAge();
            int next = age < 0 ? CropJobs.babyAge(age) : CropJobs.breedingWait(age);
            if (next != age) m.setAge(next);
        }
    }

    /** Air: dropped items near the hive drift to it and fall into the hopper or chest right under it. */
    private static void air(ServerLevel level) {
        for (BlockPos hive : HiveMarks.hives(level, "air")) {
            BlockPos under = hive.below();
            if (!BeeJobGoal.active(level, under)) continue;
            Container box = HopperBlockEntity.getContainerAt(level, under);
            if (box == null) continue;
            Vec3 target = Vec3.atCenterOf(hive).add(0, 0.6, 0);
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(hive).inflate(R))) {
                if (!item.isAlive() || item.hasPickUpDelay()) continue;
                Vec3 to = target.subtract(item.position());
                if (to.lengthSqr() < 0.6 * 0.6) {   // at the hive: into the container under it
                    HopperBlockEntity.addItem(box, item);
                    continue;
                }
                item.setDeltaMovement(to.normalize().scale(CropJobs.AIR_PULL));
                item.hasImpulse = true;
            }
        }
    }

    /** Spider: hostile mobs near the hive get held by Bee Silk now and then. */
    private static void spider(ServerLevel level, long now) {
        Map<Long, Web> webs = WEBS.computeIfAbsent(level.dimension(), k -> new HashMap<>());
        for (Mob m : around(level, "spider", Mob.class, R)) {
            if (!(m instanceof Enemy) || BeeJobGoal.protectedMob(m) || level.random.nextDouble() >= CropJobs.WEB_CHANCE) continue;
            BlockPos at = m.blockPosition();
            if (!level.isEmptyBlock(at) || !BeeJobGoal.active(level, at)) continue;
            level.setBlock(at, SpeciesItems.BEE_SILK.get().defaultBlockState(), 3);
            webs.put(at.asLong(), new Web(m.getId(), now));
        }
    }

    /** Bee Silk goes when its mob dies or leaves, or after 5 seconds. */
    private static void webs(ServerLevel level, long now) {
        Map<Long, Web> webs = WEBS.get(level.dimension());
        if (webs == null || webs.isEmpty()) return;
        for (Iterator<Map.Entry<Long, Web>> it = webs.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Long, Web> e = it.next();
            BlockPos p = BlockPos.of(e.getKey());
            Entity mob = level.getEntity(e.getValue().mob());
            boolean alive = mob != null && mob.isAlive() && mob.blockPosition().distSqr(p) <= 4;
            if (!CropJobs.webGoes(e.getValue().at(), now, alive)) continue;
            it.remove();
            if (level.isLoaded(p) && level.getBlockState(p).is(SpeciesItems.BEE_SILK.get())) level.removeBlock(p, false);
        }
    }

    /** Cinder: raw food lying near the hive cooks after 10 seconds, as on a campfire. */
    private static final String LYING_SINCE = "mysticalbees_cook_since";

    private static void cinderCook(ServerLevel level, long now) {
        for (ItemEntity item : around(level, "cinder_warm", ItemEntity.class, JobRules.CINDER_COOK_RANGE)) {
            ItemStack stack = item.getItem();
            if (!stack.isEdible()) continue;
            var data = item.getPersistentData();
            if (!data.contains(LYING_SINCE)) { data.putLong(LYING_SINCE, now); continue; }
            if (!JobRules.cooked(now - data.getLong(LYING_SINCE))) continue;
            ItemStack cooked = smelted(level, stack);
            data.remove(LYING_SINCE);
            if (cooked.isEmpty()) { data.putLong(LYING_SINCE, Long.MAX_VALUE / 2); continue; }   // nothing to cook: stop asking
            item.setItem(cooked.copyWithCount(stack.getCount()));
            level.sendParticles(ParticleTypes.SMOKE, item.getX(), item.getY() + 0.2, item.getZ(), 4, 0.1, 0.1, 0.1, 0.01);
        }
    }

    /** Mystical Flower: bees in other Productive Bees hives near it spend a little less time inside (they find flowers sooner). */
    private static void mysticalFlower(ServerLevel level) {
        Set<BlockPos> sources = HiveMarks.hives(level, "mystical_flower");
        if (sources.isEmpty()) return;
        Set<BlockPos> done = new HashSet<>();
        for (BlockPos src : sources)
            for (BlockPos hive : com.aof.mysticalbees.species.HiveSurvey.hivesNear(level, src, R).keySet()) {
                if (hive.equals(src) || !done.add(hive)) continue;
                if (level.getBlockEntity(hive) instanceof cy.jdkdigital.productivebees.common.block.entity.AdvancedBeehiveBlockEntityAbstract adv)
                    for (Object in : adv.getBeeList()) InhabitantTicks.add(in, CropJobs.FLOWER_TICKS);
            }
    }

    /** Productive Bees' inhabitant "ticksInHive", reached by name (it is Productive Bees' own field, never renamed). */
    static final class InhabitantTicks {
        private static java.lang.reflect.Field field;
        private static boolean missing;

        static void add(Object inhabitant, int ticks) {
            if (missing) return;
            try {
                if (field == null) { field = inhabitant.getClass().getDeclaredField("ticksInHive"); field.setAccessible(true); }
                field.setInt(inhabitant, field.getInt(inhabitant) + ticks);
            } catch (ReflectiveOperationException | RuntimeException ex) {
                missing = true;   // a Productive Bees version without it: the Mystical Flower job quietly does nothing
                com.aof.mysticalbees.MysticalBees.LOG.warn("Mystical Flower Bee job off: no ticksInHive on {}", inhabitant.getClass().getName());
            }
        }
    }
}
