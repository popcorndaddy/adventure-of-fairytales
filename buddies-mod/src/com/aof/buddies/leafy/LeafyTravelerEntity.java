package com.aof.buddies.leafy;

import com.aof.buddies.BuddiesMod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.fml.ModList;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;

/**
 * The Leafy Traveler. Shy: anyone who walks up (instead of sneaking) or any hostile mob within 3 blocks sends him
 * crawling into his pack, where nothing can hurt him. Tame him with berries. Once tamed he carries a
 * Sophisticated Backpack (sneak + right-click to give or take it, right-click to open it) and can sort its
 * contents into nearby chests that already hold the same items. A Traveler's Staff switches him between
 * Follow, Stay and Organize.
 */
public class LeafyTravelerEntity extends TamableAnimal implements GeoEntity {
    public enum Mode { FOLLOW, STAY, ORGANIZE, FREE }   // append only: the ordinal is saved
    public static final int FRIENDLY = 0, HIDDEN = 1, PEEKING = 2;

    private static final String A = "animation.leafy_traveler.";
    private static final RawAnimation IDLE = RawAnimation.begin().thenLoop(A + "friendly_idle");
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop(A + "friendly_walk");
    // startled and hide are "hold on last frame" in the model file; played that way the chain would stop on them,
    // so both are forced to play once and hand over to the next stage
    private static final RawAnimation HIDE = RawAnimation.begin()
            .then(A + "startled", software.bernie.geckolib.core.animation.Animation.LoopType.PLAY_ONCE)
            .then(A + "hide", software.bernie.geckolib.core.animation.Animation.LoopType.PLAY_ONCE)
            .thenLoop(A + "hidden_idle");
    private static final RawAnimation PEEK = RawAnimation.begin().then(A + "peek_out", software.bernie.geckolib.core.animation.Animation.LoopType.PLAY_ONCE);
    private static final RawAnimation SEARCH = RawAnimation.begin().thenLoop(A + "search_chest");
    // expression (docs/animation-directive.md; authored in tools/anim/leafy_expression.py)
    private static final RawAnimation HAPPY_IDLE = RawAnimation.begin().thenLoop(A + "happy_idle");
    private static final RawAnimation SAD_IDLE = RawAnimation.begin().thenLoop(A + "sad_idle");
    private static final RawAnimation NERVOUS_IDLE = RawAnimation.begin().thenLoop(A + "nervous_idle");
    private static final RawAnimation CURIOUS = RawAnimation.begin().thenLoop(A + "curious");
    private static final RawAnimation SKIP = RawAnimation.begin().thenLoop(A + "skip");
    private static final RawAnimation SIT_AND_REST = RawAnimation.begin().thenPlay(A + "sit_down").thenLoop(A + "rest");
    private static final RawAnimation STAND_UP = RawAnimation.begin().thenPlay(A + "stand_up");
    private boolean clientResting;                // client: he's sitting (so leaving needs the stand-up first)
    private int standUntil;
    static final int PEEK_TICKS = 56;              // peek_out is 2.75 s
    static final int HIDE_TICKS = 56;              // startled + crawling in (2.75 s): let it finish before peeking out

    private static final Ingredient BERRIES = Ingredient.of(Items.SWEET_BERRIES, Items.GLOW_BERRIES);
    private static final EntityDataAccessor<Integer> STATE = SynchedEntityData.defineId(LeafyTravelerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MODE = SynchedEntityData.defineId(LeafyTravelerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> WORKING = SynchedEntityData.defineId(LeafyTravelerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> CHARM = SynchedEntityData.defineId(LeafyTravelerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<ItemStack> BACKPACK = SynchedEntityData.defineId(LeafyTravelerEntity.class, EntityDataSerializers.ITEM_STACK);
    /** His strongest feeling right now (Creature Mind), for clients: the Emotion's ordinal. */
    private static final EntityDataAccessor<Integer> EXPRESSION = SynchedEntityData.defineId(LeafyTravelerEntity.class, EntityDataSerializers.INT);
    /** What clients need to pick his animation from his real state (see LeafyMind.express). */
    private static final EntityDataAccessor<Integer> MOOD = SynchedEntityData.defineId(LeafyTravelerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> ACTIVITY = SynchedEntityData.defineId(LeafyTravelerEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> PACE = SynchedEntityData.defineId(LeafyTravelerEntity.class, EntityDataSerializers.FLOAT);
    public static final int CALM = 0, HAPPY = 1, SAD = 2, NERVOUS = 3;
    public static final int NONE = 0, RESTING = 1, LOOKING = 2, PLAYING = 3;
    int moodCandidate, moodSince;                 // server: a mood must hold 2 s before it shows (no flicker)
    long greetedAt;
    long heardUpTo;                                // the last social-board call he has heard

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    /** The real backpack stack. Sophisticated Backpacks writes into it directly; a copy goes to clients. */
    private ItemStack backpack = ItemStack.EMPTY;
    private int calmTicks, hiddenTicks, peekTicks, waveCooldown = 100, syncTicks;
    private BlockPos home;
    /** Item -> the chest it lives in, for the sorting charm. */
    private final java.util.Map<String, Long> homes = new java.util.HashMap<>();
    public java.util.Map<String, Long> homes() { return homes; }
    public boolean hasCharm() { return entityData.get(CHARM); }

    public LeafyTravelerEntity(EntityType<? extends TamableAnimal> type, Level level) { super(type, level); }

    /** Natural spawns: the usual animal rules, but never more than two travellers within 64 blocks, so they turn up
     *  alone or in pairs along the road rather than in crowds. */
    public static boolean canSpawn(EntityType<? extends net.minecraft.world.entity.animal.Animal> t, net.minecraft.world.level.ServerLevelAccessor lv,
                                   net.minecraft.world.entity.MobSpawnType why, BlockPos pos, net.minecraft.util.RandomSource r) {
        if (!net.minecraft.world.entity.animal.Animal.checkAnimalSpawnRules(t, lv, why, pos, r)) return false;
        if (why == net.minecraft.world.entity.MobSpawnType.SPAWN_EGG || why == net.minecraft.world.entity.MobSpawnType.COMMAND) return true;
        return lv.getEntitiesOfClass(LeafyTravelerEntity.class, new AABB(pos).inflate(64, 32, 64)).size() < 2;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.27).add(Attributes.FOLLOW_RANGE, 24);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(STATE, FRIENDLY);
        entityData.define(MODE, Mode.FOLLOW.ordinal());
        entityData.define(WORKING, false);
        entityData.define(BACKPACK, ItemStack.EMPTY);
        entityData.define(CHARM, false);
        entityData.define(EXPRESSION, 0);
        entityData.define(MOOD, CALM);
        entityData.define(ACTIVITY, NONE);
        entityData.define(PACE, 1f);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        // Sit only when told to stay. Vanilla's goal also sits a tamed mob whenever its owner can't be found (offline,
        // or in another dimension), which froze Organize mode the moment you left for the Nether or logged off.
        goalSelector.addGoal(1, new SitWhenOrderedToGoal(this) {
            @Override public boolean canUse() {
                return isTame() && isOrderedToSit() && !isInWaterOrBubble() && onGround();
            }
        });
        goalSelector.addGoal(1, new LeafyMind.ReflexGoal(this));         // the mind: frights interrupt his jobs
        goalSelector.addGoal(2, organizeGoal = new OrganizeChestsGoal(this));
        goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.15, 6, 2, false) {
            @Override public boolean canUse() { return getMode() == Mode.FOLLOW && !isHiding() && super.canUse(); }
            @Override public boolean canContinueToUse() { return getMode() == Mode.FOLLOW && !isHiding() && super.canContinueToUse(); }
        });
        goalSelector.addGoal(4, new TemptGoal(this, 0.7, BERRIES, false) {
            @Override public boolean canUse() { return !isTame() && super.canUse(); }
        });
        goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.9));
        goalSelector.addGoal(6, new LeafyMind.FreeTimeGoal(this));       // the mind: what he does with his free time
        // the old fixed free time, used only while the mind is switched off
        goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.7) { @Override public boolean canUse() { return !LeafyMind.ENABLED && super.canUse(); } });
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 6) { @Override public boolean canUse() { return !LeafyMind.ENABLED && super.canUse(); } });
        goalSelector.addGoal(9, new RandomLookAroundGoal(this) { @Override public boolean canUse() { return !LeafyMind.ENABLED && super.canUse(); } });
    }

    // ------------------------------------------------------------------ state
    public int getState() { return entityData.get(STATE); }
    public boolean isHiding() { return getState() != FRIENDLY; }
    public Mode getMode() { return Mode.values()[Math.floorMod(entityData.get(MODE), Mode.values().length)]; }
    public boolean isWorking() { return entityData.get(WORKING); }
    void setWorking(boolean w) { entityData.set(WORKING, w); }
    /** A Sorting Crate his owner showed him with the staff (same dimension), or null. */
    private BlockPos homeCrate;
    public BlockPos homeCrate() { return homeCrate; }
    public void rememberCrate(BlockPos p) { homeCrate = p == null ? null : p.immutable(); }

    /** Organizing: he works across HOME_RADIUS but idles within IDLE_RADIUS of his spot, by his chests.
     *  Free: he wanders anywhere within HOME_RADIUS of where he was set. */
    public static final int IDLE_RADIUS = 6;
    private void restrictHome() {
        restrictTo(home, getMode() == Mode.FREE ? OrganizeChestsGoal.HOME_RADIUS : IDLE_RADIUS);
    }

    public BlockPos getHome() { return home != null ? home : blockPosition(); }

    public void setMode(Mode m) {
        entityData.set(MODE, m.ordinal());
        setOrderedToSit(m == Mode.STAY);
        navigation.stop();
        if (m == Mode.ORGANIZE || m == Mode.FREE) { home = blockPosition(); restrictHome(); }
        else { home = null; clearRestriction(); }
    }

    /** The live backpack stack on the server, the synced copy on clients. */
    public ItemStack getBackpack() { return level().isClientSide ? entityData.get(BACKPACK) : backpack; }
    void setBackpack(ItemStack s) { backpack = s; entityData.set(BACKPACK, s.copy()); }
    /** Tier of the backpack inside, for the accent colours: 0 none, then leather, copper, iron, gold, diamond, netherite. */
    public int getBackpackTier() {
        ItemStack s = getBackpack();
        if (s.isEmpty()) return 0;
        String p = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(s.getItem()).getPath();
        return switch (p) {
            case "copper_backpack" -> 2; case "iron_backpack" -> 3; case "gold_backpack" -> 4;
            case "diamond_backpack" -> 5; case "netherite_backpack" -> 6; default -> 1;
        };
    }

    // ------------------------------------------------------------------ hiding
    private boolean threatened() {
        AABB box = getBoundingBox().inflate(isHiding() ? 4.5 : 3.0, 2.0, isHiding() ? 4.5 : 3.0);
        if (!level().getEntitiesOfClass(LivingEntity.class, box, e -> e instanceof Enemy && e.isAlive() && !(e instanceof TamableAnimal)).isEmpty()) return true;
        // bosses: many aren't "monsters" to the game, and they're big, so he watches for them from further off (edge to edge)
        AABB far = getBoundingBox().inflate(isHiding() ? 12 : 9, 4, isHiding() ? 12 : 9);
        if (!level().getEntitiesOfClass(LivingEntity.class, far, e -> e.isAlive() && com.aof.buddies.world.BossThreat.isBoss(e)
                && !(e instanceof TamableAnimal t && t.isTame())).isEmpty()) return true;
        if (isTame()) return false;
        // wild ones only trust someone who comes up slowly (sneaking)
        double r = isHiding() ? 5.0 : 4.0;
        return !level().getEntitiesOfClass(Player.class, getBoundingBox().inflate(r, 2.0, r),
                p -> !p.isSpectator() && !p.isCreative() && !p.isCrouching()).isEmpty();
    }

    @Override
    public void tick() {
        super.tick();
        if (isTame() && ModList.get().isLoaded("sophisticatedbackpacks")) LeafyBackpacks.tickUpgrades(this);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) return;
        if (charmChimeAt > 0 && tickCount >= charmChimeAt) { charmChimeAt = 0; playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1f, 1.2f); sparkle(); }
        LeafyMind.tick(this);
        if (tickCount % 5 == 0) {
            int st = getState();
            // with the mind on, how scared he is depends on who he is, who's with him and what he's been through
            boolean danger = LeafyMind.ENABLED ? LeafyMind.wantsToHide(this) || (st == HIDDEN && LeafyMind.stillAfraid(this)) : threatened();
            if (danger && st != HIDDEN) {
                entityData.set(STATE, HIDDEN); calmTicks = 0; hiddenTicks = 0; navigation.stop(); setWorking(false);
                playSound(SoundEvents.AZALEA_LEAVES_BREAK, 0.8f, 1.4f);
                LeafyMind.alarmKin(this);
            } else if (!danger && st == HIDDEN && (calmTicks += 5) >= 40 && hiddenTicks >= HIDE_TICKS) {
                entityData.set(STATE, PEEKING); peekTicks = PEEK_TICKS;
            }
        }
        if (getState() == HIDDEN) hiddenTicks++;
        if (getState() == PEEKING && --peekTicks <= 0) entityData.set(STATE, FRIENDLY);
        if (isHiding()) { navigation.stop(); setDeltaMovement(getDeltaMovement().multiply(0, 1, 0)); }

        // a friendly wave now and then when someone comes close
        if (--waveCooldown <= 0 && !isHiding() && !isWorking() && tickCount % 10 == 0) {
            Player p = level().getNearestPlayer(this, 5);
            if (p != null && !p.isSpectator() && (isTame() || p.isCrouching())) {
                getLookControl().setLookAt(p, 30, 30);
                triggerAnim("main", "wave");
                waveCooldown = 900 + random.nextInt(600);
            }
        }
        if (hasCharm() && tickCount % 50 == 0 && level() instanceof ServerLevel sl)
            sl.sendParticles(ParticleTypes.WAX_ON, getX(), getY() + 0.9, getZ(), 1, 0.25, 0.2, 0.25, 0);
        // keep clients' copy of the backpack in step with what Sophisticated Backpacks wrote into it
        if (++syncTicks >= 40) {
            syncTicks = 0;
            if (!ItemStack.matches(backpack, entityData.get(BACKPACK))) entityData.set(BACKPACK, backpack.copy());
        }
    }

    @Override
    public void remove(RemovalReason why) {
        if (!level().isClientSide) LeafySocial.releaseAll(this);        // no chest stays claimed by a Leafy who's gone
        super.remove(why);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        boolean hit = super.hurt(src, amount);
        if (hit && !level().isClientSide) LeafyMind.event(this, com.aof.buddies.mind.Event.Kind.HURT, LeafyMind.attacker(src), null);
        return hit;
    }

    public int getExpression() { return entityData.get(EXPRESSION); }
    int getMood() { return entityData.get(MOOD); }

    /** Client-only face state for LeafyTravelerRenderer: the face on show, the one he's changing to, when the
     *  change began, and the eye scale last written (to tell an animation's value from our own). */
    public String faceShown = "", faceTarget = "";
    public float faceChangeAt = -1, eyeWritten = Float.NaN, eyeBase = 1;
    /** Client-only: where his eyes are looking (pupil offset in pixels), the glance in progress, and his next blink. */
    public float gazeX, gazeY, gazeFromX, gazeFromY, gazeToX, gazeToY, gazeAt = -100, gazeLen = 2, nextGlance;
    public float blinkAt = -100, blinkLen = 4, nextBlink = 40;
    public boolean doubleBlink;
    /** Client-only: the worn charm's swing (radians; x outward from his chest, z to the side) and what drives it. */
    public float swingX, swingVx, swingZ, swingVz, charmT = Float.NaN, charmYaw;
    public double charmPx, charmPy, charmPz, charmVx, charmVy, charmVz;

    /** Which face he wears (client): his mood and what he's doing. "" = his usual friendly face; null = hiding (the
     *  hiding animations choose the scared face themselves). */
    public String moodFace() {
        if (getState() != FRIENDLY) return null;
        int a = entityData.get(ACTIVITY);
        if (a == RESTING) return "sleepy";
        if (a == LOOKING) return "curious";
        return switch (entityData.get(MOOD)) { case SAD -> "sad"; case NERVOUS -> "nervous"; default -> ""; };   // happy: his usual face
    }
    void setMood(int m) { if (entityData.get(MOOD) != m) entityData.set(MOOD, m); }
    void setActivity(int a) { if (entityData.get(ACTIVITY) != a) entityData.set(ACTIVITY, a); }
    void setPace(float p) { if (Math.abs(entityData.get(PACE) - p) > 0.005f) entityData.set(PACE, p); }
    void setExpression(com.aof.buddies.mind.Emotion e) { if (e != null && entityData.get(EXPRESSION) != e.ordinal()) entityData.set(EXPRESSION, e.ordinal()); }

    @Override public boolean isImmobile() { return super.isImmobile() || isHiding(); }

    @Override
    public boolean isInvulnerableTo(DamageSource src) {
        if (isHiding() && !src.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
        return super.isInvulnerableTo(src);
    }

    // ------------------------------------------------------------------ interaction
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (held.getItem() instanceof TravelerStaffItem) return InteractionResult.PASS;   // the staff handles it
        boolean client = level().isClientSide;

        if (!isTame()) {
            if (!BERRIES.test(held) || isHiding()) return InteractionResult.PASS;
            if (client) return InteractionResult.CONSUME;
            if (!player.getAbilities().instabuild) held.shrink(1);
            String food = String.valueOf(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(held.getItem()));
            LeafyMind.event(this, com.aof.buddies.mind.Event.Kind.FED, player.getUUID(), food);
            var mind = LeafyMind.mind(this);
            double chance = mind == null ? 1 / 3.0 : 0.25 + 0.5 * Math.max(0, mind.regard(player.getUUID()));   // patience pays
            if (random.nextDouble() < chance && !net.minecraftforge.event.ForgeEventFactory.onAnimalTame(this, player)) {
                tame(player);
                LeafyMind.event(this, com.aof.buddies.mind.Event.Kind.TAMED, player.getUUID(), null);
                navigation.stop();
                setMode(Mode.FOLLOW);
                level().broadcastEntityEvent(this, (byte) 7);
                triggerAnim("main", "wave");
            } else level().broadcastEntityEvent(this, (byte) 6);
            return InteractionResult.SUCCESS;
        }
        // A tame Leafy has a main owner (who commands him with the staff), but he is everyone's travelling
        // companion: any player can feed him, open his backpack, or give him a new or upgraded one.
        if (!isTame() || isHiding()) return InteractionResult.PASS;

        if (BERRIES.test(held) && (getHealth() < getMaxHealth() || LeafyMind.ENABLED)) {
            // anyone can feed him, hurt or not: it's how he gets to know (and like) people
            if (!client) {
                if (!player.getAbilities().instabuild) held.shrink(1);
                if (getHealth() < getMaxHealth()) heal(6);
                LeafyMind.event(this, com.aof.buddies.mind.Event.Kind.FED, player.getUUID(),
                        String.valueOf(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(held.getItem())));
                playSound(SoundEvents.GENERIC_EAT, 0.6f, 1.3f);
                if (level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.HEART, getX(), getY() + 1.1, getZ(), 2, 0.25, 0.15, 0.25, 0);
                triggerAnim("main", "happy_hop");                                   // a little hop of thanks
                playSound(com.aof.buddies.BuddiesMod.LEAFY_CHIRP.get(), 0.6f, 1f);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (held.getItem() instanceof SortingCharmItem) {
            if (hasCharm()) return InteractionResult.PASS;
            if (!client) {
                if (!player.getAbilities().instabuild) held.shrink(1);
                entityData.set(CHARM, true);
                LeafyMind.event(this, com.aof.buddies.mind.Event.Kind.GIFTED, player.getUUID(), "sorting_charm");
                triggerAnim("main", "receive_charm");                // takes it, admires it, puts it on, pats it
                charmChimeAt = tickCount + 22;                      // the chime and sparkle when it settles on his chest
                player.displayClientMessage(Component.translatable("message.aof_buddies.leafy.charm_on"), true);
            }
            return InteractionResult.sidedSuccess(client);
        }
        boolean sb = ModList.get().isLoaded("sophisticatedbackpacks");
        if (player.isShiftKeyDown() && held.isEmpty() && backpack.isEmpty() && hasCharm()) {
            if (!client) {
                entityData.set(CHARM, false);
                ItemStack charm = new ItemStack(BuddiesMod.SORTING_CHARM.get());
                if (!player.getInventory().add(charm)) spawnAtLocation(charm);
                playSound(SoundEvents.AMETHYST_BLOCK_STEP, 1f, 0.9f);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (player.isShiftKeyDown()) {
            if (!sb) return InteractionResult.PASS;
            if (!held.isEmpty() && !LeafyBackpacks.isBackpack(held)) return InteractionResult.PASS;
            if (held.isEmpty() && backpack.isEmpty() && !client) return InteractionResult.PASS;
            if (client) return InteractionResult.SUCCESS;
            ItemStack old = backpack;
            if (!held.isEmpty()) {
                setBackpack(held.split(1)); playSound(SoundEvents.ARMOR_EQUIP_LEATHER, 1f, 1.1f);
                LeafyMind.event(this, com.aof.buddies.mind.Event.Kind.GIFTED, player.getUUID(), "backpack");
            }
            else { setBackpack(ItemStack.EMPTY); playSound(SoundEvents.ARMOR_EQUIP_LEATHER, 1f, 0.8f); }
            if (!old.isEmpty()) { if (held.isEmpty()) player.setItemInHand(hand, old); else if (!player.getInventory().add(old)) spawnAtLocation(old); }
            return InteractionResult.SUCCESS;
        }
        if (sb && !backpack.isEmpty()) {
            if (!client && player instanceof ServerPlayer sp) LeafyBackpacks.open(sp, this);
            return InteractionResult.sidedSuccess(client);
        }
        if (!client && backpack.isEmpty())
            player.displayClientMessage(Component.translatable("message.aof_buddies.leafy.no_backpack"), true);
        return InteractionResult.sidedSuccess(client);
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource src, int looting, boolean hit) {
        super.dropCustomDeathLoot(src, looting, hit);
        if (!backpack.isEmpty()) { spawnAtLocation(backpack); backpack = ItemStack.EMPTY; }
        if (hasCharm()) { spawnAtLocation(new ItemStack(BuddiesMod.SORTING_CHARM.get())); entityData.set(CHARM, false); }
    }

    @Override public boolean isFood(ItemStack stack) { return false; }
    @Override public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) { return null; }
    @Override public boolean canBeLeashed(Player p) { return isTame(); }
    @Override public boolean removeWhenFarAway(double d) { return false; }

    // ------------------------------------------------------------------ save
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        if (!claimExisting) tag.putInt("AofStorageRule", 1);      // left out until the one-time claim is done
        super.addAdditionalSaveData(tag);
        tag.putInt("LeafyMode", getMode().ordinal());
        if (!backpack.isEmpty()) tag.put("Backpack", backpack.save(new CompoundTag()));
        if (home != null) tag.putLong("Home", home.asLong());
        if (homeCrate != null) tag.putLong("HomeCrate", homeCrate.asLong());
        tag.putBoolean("SortingCharm", hasCharm());
        CompoundTag h = new CompoundTag();
        homes.forEach(h::putLong);
        tag.put("ItemHomes", h);
        if (!level().isClientSide && LeafyMind.mind(this) != null) {            // his mind travels with him
            com.aof.buddies.mind.mc.MindHost.save(this);
            tag.put("AofMind", getPersistentData().getCompound(com.aof.buddies.mind.mc.MindHost.KEY).copy());
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        claimExisting = !tag.contains("AofStorageRule");          // saved before the "placed or marked" rule: claim once
        setBackpack(tag.contains("Backpack") ? ItemStack.of(tag.getCompound("Backpack")) : ItemStack.EMPTY);
        entityData.set(MODE, tag.getInt("LeafyMode"));
        homeCrate = tag.contains("HomeCrate") ? BlockPos.of(tag.getLong("HomeCrate")) : null;
        entityData.set(CHARM, tag.getBoolean("SortingCharm"));
        homes.clear();
        CompoundTag h = tag.getCompound("ItemHomes");
        for (String k : h.getAllKeys()) homes.put(k, h.getLong(k));
        if (tag.contains("AofMind")) getPersistentData().put(com.aof.buddies.mind.mc.MindHost.KEY, tag.getCompound("AofMind").copy());
        if (tag.contains("Home")) { home = BlockPos.of(tag.getLong("Home")); if (getMode() == Mode.ORGANIZE || getMode() == Mode.FREE) restrictHome(); }
    }

    // ------------------------------------------------------------------ animation
    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main", 4, state -> {
            int st = getState();
            int activity = entityData.get(ACTIVITY);
            // sitting: sit down once, rest; when anything else is wanted, stand up first (never a snap out of the seat)
            if (activity == RESTING && st == FRIENDLY && !state.isMoving() && !isWorking()) { clientResting = true; return state.setAndContinue(SIT_AND_REST); }
            if (clientResting) { clientResting = false; standUntil = tickCount + 16; }
            if (tickCount < standUntil) return state.setAndContinue(STAND_UP);
            if (st == HIDDEN) return state.setAndContinue(HIDE);
            if (st == PEEKING) return state.setAndContinue(PEEK);
            if (isWorking()) return state.setAndContinue(SEARCH);
            if (state.isMoving()) return state.setAndContinue(activity == PLAYING ? SKIP : WALK);
            if (activity == LOOKING) return state.setAndContinue(CURIOUS);
            return state.setAndContinue(switch (entityData.get(MOOD)) {
                case HAPPY -> HAPPY_IDLE; case SAD -> SAD_IDLE; case NERVOUS -> NERVOUS_IDLE; default -> IDLE;
            });
        }).setAnimationSpeedHandler(l -> (double) l.entityData.get(PACE))    // each Leafy at his own pace (eagerness)
          .triggerableAnim("wave", RawAnimation.begin().thenPlay(A + "friendly_wave"))
          .triggerableAnim("happy_hop", RawAnimation.begin().thenPlay(A + "happy_hop"))
          .triggerableAnim("open_chest", RawAnimation.begin().thenPlay(A + "open_chest"))
          .triggerableAnim("receive_charm", RawAnimation.begin().thenPlay(A + "receive_charm")));
    }

    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    private OrganizeChestsGoal organizeGoal;
    /** Stacks he has moved in or out of storage since he loaded (debug: a sorted room should stop adding to it). */
    public int itemMoves;
    /** A Leafy from a save made before the "placed or marked" storage rule claims the storage around his spot once. */
    private boolean claimExisting;
    boolean claimExisting() { return claimExisting; }
    void claimedExisting() { claimExisting = false; }
    private int charmChimeAt;
    /** Where he'd put this and why (/storage why). */
    public String explainPlacement(ItemStack s) { return organizeGoal == null ? "he isn't sorting" : organizeGoal.explain(s); }

    public String debugState() {
        var mind = LeafyMind.mind(this);
        return (mind == null ? "" : "mind=" + mind.intent().action() + " ") + "mood=" + new String[]{"calm", "happy", "sad", "nervous"}[getMood()]
                + " activity=" + new String[]{"none", "resting", "looking", "playing"}[entityData.get(ACTIVITY)] + String.format(java.util.Locale.ROOT, " pace=%.2f ", entityData.get(PACE))
                + "mode=" + getMode() + " tame=" + isTame() + " hiding=" + isHiding() + " sit=" + isOrderedToSit() + " insit=" + isInSittingPose()
                + " backpack=" + !getBackpack().isEmpty() + " goals=" + goalSelector.getRunningGoals().map(g -> g.getGoal().getClass().getSimpleName()).toList()
                + " moves=" + itemMoves + " | " + (organizeGoal == null ? "-" : organizeGoal.debug());
    }
    BlockPos goalTarget() { return organizeGoal == null ? null : organizeGoal.currentTarget(); }

    void sparkle() { if (level() instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 1, getZ(), 5, 0.3, 0.3, 0.3, 0); }
    public static List<LeafyTravelerEntity> near(Level l, AABB box) { return l.getEntitiesOfClass(LeafyTravelerEntity.class, box); }
}
