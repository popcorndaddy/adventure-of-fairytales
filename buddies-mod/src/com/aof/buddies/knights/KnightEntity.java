package com.aof.buddies.knights;

import com.aof.buddies.BuddiesMod;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.EnumSet;
import java.util.UUID;

/**
 * Knights of the old kingdom, in three kinds that share one body (the player's shape, wearing Epic Knights armour):
 * errant knights hand out bounties, sworn swords can be hired to follow and fight for you, deserters attack on sight.
 */
public class KnightEntity extends PathfinderMob {
    public enum Kind { ERRANT, SWORN, DESERTER }
    private static final EntityDataAccessor<Integer> SKIN = SynchedEntityData.defineId(KnightEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> STAYING = SynchedEntityData.defineId(KnightEntity.class, EntityDataSerializers.BOOLEAN);
    static final int HIRE_COST = 16;
    // names: a title, a first name, and sometimes a house or an epithet
    private static final String[] TITLES = {"Ser", "Ser", "Ser", "Sir", "Sir", "Lord", "Captain", "Marshal", "Squire", "Knight-Captain", "Ser", "Banneret"};
    private static final String[] GUARD_TITLES = {"Guard", "Sentry", "Watchman", "Sergeant", "Warden", "Gatekeeper", "Corporal", "Watch-Captain"};
    private static final String[] FIRST = {"Aldric", "Bran", "Cedric", "Doran", "Elric", "Gareth", "Halden", "Ivo", "Joren", "Kael", "Leofric", "Merrick",
            "Osric", "Percival", "Roland", "Tristan", "Ulric", "Wystan", "Edwyn", "Hollis", "Alaric", "Bertram", "Corwin", "Duncan", "Eamon", "Fendrel",
            "Godfrey", "Harlan", "Ingram", "Jasper", "Kendric", "Lambert", "Matthias", "Norbert", "Oswin", "Piers", "Quentin", "Rowan", "Sigmund",
            "Theobald", "Ulfric", "Varian", "Walther", "Yorick", "Anselm", "Baldwin", "Conrad", "Dietrich", "Everard", "Florian", "Gilbert", "Hugh",
            "Isidore", "Jocelyn", "Lucan", "Mordaunt", "Neville", "Oberon", "Peregrine", "Reinald", "Simon", "Tybalt", "Ywain", "Garrick", "Brennan",
            "Cassius", "Dorian", "Emeric", "Gawain", "Lancel", "Marek", "Renly"};
    private static final String[] HOUSES = {"Ashford", "Blackmoor", "Briarwood", "Coldwater", "Dunmere", "Eastwatch", "Fairholt", "Greywall", "Harrowgate",
            "Ironvale", "Kingsreach", "Longmarsh", "Mistfall", "Northhollow", "Oakheart", "Pennrock", "Ravenmoor", "Redfield", "Stonebridge", "Thornwatch",
            "Underhill", "Westmarch", "Whitecliff", "Wolfsden", "Highspire", "Hollowmere", "Ironhold", "Amberlee", "Silverbrook", "Duskwood"};
    private static final String[] EPITHETS = {"the Bold", "the Brave", "the Grey", "the Younger", "the Elder", "the Just", "the Steadfast", "the Tall",
            "the Quiet", "the Red", "the Lionhearted", "the Wanderer", "the Unbroken", "the Faithful", "Ironhand", "Stormborn", "the Patient", "the Lucky",
            "Oakshield", "the Silent", "Longsword", "the Gentle", "the Black", "Halfhelm", "the Swift", "Greycloak", "the Valiant", "the Sworn", "Brightblade", "the Last"};
    private static final String[] OUTLAW = {"the Oathbreaker", "the Turncloak", "the Crow", "Scarface", "the Butcher", "the Rat", "Blackhand", "the Cutthroat",
            "the Deserter", "the Hound", "Rotgut", "the Wolf", "One-Eye", "the Scarred", "Bloodaxe", "the Thief", "the Mad", "Cinderjaw", "the Vulture", "Foulmouth"};
    static String knightName(RandomSource r) {
        String n = TITLES[r.nextInt(TITLES.length)] + " " + FIRST[r.nextInt(FIRST.length)];
        float q = r.nextFloat();
        if (q < .3f) n += " of " + HOUSES[r.nextInt(HOUSES.length)];
        else if (q < .55f) n += " " + EPITHETS[r.nextInt(EPITHETS.length)];
        return n;
    }
    static String guardName(RandomSource r) {
        String n = GUARD_TITLES[r.nextInt(GUARD_TITLES.length)] + " " + FIRST[r.nextInt(FIRST.length)];
        return r.nextFloat() < .25f ? n + " of " + HOUSES[r.nextInt(HOUSES.length)] : n;
    }
    static String outlawName(RandomSource r) { return FIRST[r.nextInt(FIRST.length)] + " " + OUTLAW[r.nextInt(OUTLAW.length)]; }
    @Nullable private UUID owner;
    private boolean equipped;
    private int given;          // bitmask of equipment slots holding gear the owner gave; only that gear drops on death
    @Nullable private net.minecraft.core.BlockPos post;
    private boolean guardPending;   // placed by a structure as a guard: takes up its post where it stands
    CompoundTag offer;          // the bounty this knight is offering, until someone accepts it
    private final java.util.List<ItemStack> food = new java.util.ArrayList<>();   // food his owner gave him, eaten when he's hurt
    static final int FOOD_CAP = 64;
    private boolean eating, ateIt;
    private ItemStack stashedOffhand = ItemStack.EMPTY;   // his shield, put away while he eats
    private int eatCooldown;
    private int guardFor, guardDelay, shieldDown;     // shield: how long to keep it up, when to raise it, how long an axe knocked it aside

    public KnightEntity(EntityType<? extends KnightEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        xpReward = 10;
        for (EquipmentSlot sl : EquipmentSlot.values()) setDropChance(sl, 0);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40).add(Attributes.MOVEMENT_SPEED, .3)
                .add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.ARMOR, 2).add(Attributes.KNOCKBACK_RESISTANCE, .3);
    }

    /** Hired by a player (a sworn sword following someone). */
    public boolean hired() { return owner != null; }

    public Kind kind() {
        EntityType<?> t = getType();
        return t == BuddiesMod.DESERTER.get() ? Kind.DESERTER : t == BuddiesMod.SWORN_KNIGHT.get() ? Kind.SWORN : Kind.ERRANT;
    }
    public int skin() { return entityData.get(SKIN); }
    public boolean staying() { return entityData.get(STAYING); }
    @Nullable public UUID owner() { return owner; }
    @Nullable public Player ownerPlayer() { return owner == null ? null : level().getPlayerByUUID(owner); }

    @Override protected void defineSynchedData() { super.defineSynchedData(); entityData.define(SKIN, 0); entityData.define(STAYING, false); }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(1, new com.aof.buddies.mind.mc.MindDriver.RetreatGoal(this));    // the mind: steps back from a fight it's losing
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true) {
            @Override public boolean canUse() { return !ranged() && !eating && super.canUse(); }
            @Override public boolean canContinueToUse() { return !ranged() && !eating && super.canContinueToUse(); }
        });
        goalSelector.addGoal(2, new Shoot());
        goalSelector.addGoal(3, new FollowOwner());
        goalSelector.addGoal(4, new ReturnToPost());
        goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, .8) {
            @Override public boolean canUse() { return !staying() && owner == null && super.canUse(); }
        });
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this, KnightEntity.class));
        if (kind() == Kind.DESERTER) {
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
            targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, KnightEntity.class, 10, true, false, e -> ((KnightEntity) e).kind() != Kind.DESERTER));
        } else {
            targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Mob.class, 10, true, false,
                    e -> (e instanceof Enemy && !(e instanceof Creeper) && !(e instanceof KnightEntity)) || (e instanceof KnightEntity k && k.kind() == Kind.DESERTER)
                            || (hired() && com.aof.buddies.world.BossThreat.isBoss(e))));   // a hired sword stands with you against bosses too
        }
    }

    // ---------------------------------------------------------------- equipment and looks

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType type, @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData d = super.finalizeSpawn(level, difficulty, type, data, tag);
        dress(level.getRandom());
        return d;
    }

    private void dress(RandomSource r) {
        equipped = true;
        Kind k = kind();
        entityData.set(SKIN, r.nextInt(k == Kind.DESERTER ? 2 : 4));
        for (EquipmentSlot sl : EquipmentSlot.values()) defaultGear(sl, r);
        if (k == Kind.DESERTER) { setCustomName(Component.literal(outlawName(r))); setCustomNameVisible(false); }
        if (k != Kind.DESERTER) {
            setCustomName(Component.literal(knightName(r)));
            setCustomNameVisible(false);
        }
    }

    /** The kit a knight of this kind starts with. Deserters' rusty gear sometimes drops; a loyal knight's own kit never does. */
    private void defaultGear(EquipmentSlot sl, RandomSource r) {
        boolean d = kind() == Kind.DESERTER;
        setDropChance(sl, d ? (sl.getType() == EquipmentSlot.Type.HAND ? .06f : .04f) : 0);
        switch (sl) {
            case HEAD -> { if (d) gear(sl, r, "rustedbarbute", "rustedkettlehat", "rustednorman_helmet", "rustedgreathelm");
                           else gear(sl, r, "armet_with_plume", "bascinet", "sallet", "kettlehat", "greathelm", "norman_helmet", "armet"); }
            case CHEST -> { if (d) gear(sl, r, "rustedchainmail_chestplate", "rustedcrusader_chestplate", "rustedhalfarmor_chestplate", "gambeson_chestplate");
                            else gear(sl, r, "knight_chestplate", "brigandine_chestplate", "crusader_chestplate", "halfarmor_chestplate", "platemail_chestplate"); }
            case LEGS -> { if (d) gear(sl, r, "rustedchainmail_leggings"); else gear(sl, r, "knight_leggings", "platemail_leggings", "chainmail_leggings"); }
            case FEET -> { if (d) gear(sl, r, "rustedchainmail_boots", "gambeson_boots"); else gear(sl, r, "knight_boots", "brigandine_boots", "platemail_boots"); }
            case MAINHAND -> { if (d) gear(sl, r, "rusted_bastardsword", "rusted_heavymace", "iron_shortsword");
                               else gear(sl, r, "iron_bastardsword", "iron_heavymace", "noble_sword", "iron_shortsword"); }
            case OFFHAND -> { if (!d) gear(sl, r, "iron_heatershield", "iron_kiteshield", "heatershield", "kiteshield");
                              else if (r.nextBoolean()) gear(sl, r, "roundshield"); else setItemSlot(sl, ItemStack.EMPTY); }
        }
    }

    // ---------------------------------------------------------------- gear the owner gives

    /** Which slot a gift goes in, or null if a knight has no use for it. */
    @Nullable static EquipmentSlot slotFor(ItemStack s) {
        if (s.isEmpty()) return null;
        EquipmentSlot sl = LivingEntity.getEquipmentSlotForItem(s);
        if (sl.getType() == EquipmentSlot.Type.ARMOR) return s.getItem() instanceof net.minecraft.world.item.ArmorItem ? sl : null;
        if (sl == EquipmentSlot.OFFHAND) return sl;                                       // shields
        if (s.getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem) return EquipmentSlot.MAINHAND;   // bows and crossbows
        return s.getAttributeModifiers(EquipmentSlot.MAINHAND).containsKey(Attributes.ATTACK_DAMAGE) ? EquipmentSlot.MAINHAND : null;
    }

    /** Puts one item in the knight's slot. Gear the owner gave him before comes back out; his own kit is put away for good. */
    boolean accept(ItemStack gift, @Nullable Player from) {
        EquipmentSlot sl = slotFor(gift);
        if (sl == null) return false;
        ItemStack one = gift.split(1);
        if ((given & bit(sl)) != 0) returnGear(getItemBySlot(sl), from);
        setItemSlot(sl, one);
        setDropChance(sl, 2f);                    // over 1: always drops, at the durability it had
        given |= bit(sl);
        level().playSound(null, blockPosition(), SoundEvents.ARMOR_EQUIP_IRON, getSoundSource(), 1, 1);
        return true;
    }
    private static int bit(EquipmentSlot sl) { return 1 << sl.ordinal(); }
    private void returnGear(ItemStack s, @Nullable Player to) {
        if (s.isEmpty()) return;
        if (to == null || !to.getInventory().add(s)) spawnAtLocation(s);
    }
    /** Dismissal: hand back everything the owner gave and take up his own kit again. */
    private void giveBackAll(Player to) {
        for (EquipmentSlot sl : EquipmentSlot.values()) if ((given & bit(sl)) != 0) { returnGear(getItemBySlot(sl).copy(), to); defaultGear(sl, random); }
        given = 0;
    }

    private void pickUpGifts() {
        for (net.minecraft.world.entity.item.ItemEntity ie : level().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, getBoundingBox().inflate(1.5))) {
            if (!ie.isAlive() || ie.getOwner() == null || !ie.getOwner().getUUID().equals(owner)) continue;
            ItemStack s = ie.getItem().copy();
            String nm = s.getHoverName().getString();
            if (s.isEdible() && slotFor(s) == null) {
                int took = stow(s);
                if (took > 0) {
                    if (s.isEmpty()) ie.discard(); else ie.setItem(s);
                    level().playSound(null, blockPosition(), SoundEvents.BUNDLE_INSERT, getSoundSource(), .8f, 1);
                    Player p = ownerPlayer();
                    if (p != null) p.displayClientMessage(Component.literal(name() + " packs away " + took + " " + nm + ". (" + foodCount() + " food carried)").withStyle(ChatFormatting.GRAY), true);
                    return;
                }
                continue;
            }
            if (accept(s, ie.getOwner() instanceof Player p ? p : null)) {
                if (s.isEmpty()) ie.discard(); else ie.setItem(s);
                Player p = ownerPlayer();
                if (p != null) p.displayClientMessage(Component.literal(name() + " takes up the " + nm + ".").withStyle(ChatFormatting.GRAY), true);
                return;
            }
        }
    }

    // ---------------------------------------------------------------- food: he carries what you give him and eats when hurt

    int foodCount() { int n = 0; for (ItemStack f : food) n += f.getCount(); return n; }

    /** Packs food away (up to FOOD_CAP items); returns how many he took, shrinking the stack. */
    int stow(ItemStack s) {
        int room = FOOD_CAP - foodCount(), took = 0;
        if (room <= 0 || !s.isEdible()) return 0;
        for (ItemStack f : food) {
            if (room <= 0) break;
            if (ItemStack.isSameItemSameTags(f, s) && f.getCount() < f.getMaxStackSize()) {
                int k = Math.min(Math.min(room, s.getCount()), f.getMaxStackSize() - f.getCount());
                f.grow(k); s.shrink(k); room -= k; took += k;
            }
        }
        if (room > 0 && !s.isEmpty()) { int k = Math.min(room, s.getCount()); food.add(s.split(k)); took += k; }
        return took;
    }

    /** Low on health and carrying food: puts his shield away, eats like a player would, and puts it back. */
    private void maybeEat() {
        if (eatCooldown > 0) eatCooldown--;
        if (eating) {
            if (!isUsingItem()) {                                   // finished, or interrupted
                if (ateIt) {
                    for (java.util.Iterator<ItemStack> it = food.iterator(); it.hasNext(); ) {
                        ItemStack f = it.next(); if (ItemStack.isSameItemSameTags(f, lastFood)) { f.shrink(1); if (f.isEmpty()) it.remove(); break; }
                    }
                }
                setItemSlot(EquipmentSlot.OFFHAND, stashedOffhand); stashedOffhand = ItemStack.EMPTY;
                eating = false; ateIt = false; eatCooldown = 40;
            }
            return;
        }
        if (food.isEmpty() || eatCooldown > 0) return;
        float h = getHealth() / getMaxHealth();
        if (h > .5f || (getTarget() != null && h > .3f && random.nextInt(4) != 0)) return;
        if (isUsingItem()) { if (shieldUp() || (h <= .35f && getUsedItemHand() == InteractionHand.MAIN_HAND)) stopUsingItem(); else return; }   // badly hurt: lowers the bow to eat
        // the most filling thing he has
        ItemStack best = null; int bestN = -1;
        for (ItemStack f : food) {
            var fp = f.getFoodProperties(this);
            int n = fp == null ? 0 : fp.getNutrition();
            if (n > bestN) { best = f; bestN = n; }
        }
        if (best == null) return;
        lastFood = best.copyWithCount(1);
        stashedOffhand = getOffhandItem().copy();
        setItemSlot(EquipmentSlot.OFFHAND, lastFood.copy());
        eating = true; ateIt = false;
        startUsingItem(InteractionHand.OFF_HAND);
    }
    private ItemStack lastFood = ItemStack.EMPTY;

    @Override
    protected void completeUsingItem() {
        boolean food_ = eating && getUseItem().isEdible();
        var fp = food_ ? getUseItem().getFoodProperties(this) : null;
        super.completeUsingItem();
        if (food_ && fp != null) {
            ateIt = true;
            heal(fp.getNutrition() * 1.5f + fp.getNutrition() * fp.getSaturationModifier() * 2f);
            level().playSound(null, blockPosition(), SoundEvents.PLAYER_BURP, getSoundSource(), .5f, .9f + random.nextFloat() * .2f);
        }
    }

    // ---------------------------------------------------------------- shields: raised like a player raises one

    static boolean isShield(ItemStack s) {
        return !s.isEmpty() && (s.getItem() instanceof net.minecraft.world.item.ShieldItem
                || s.getUseAnimation() == net.minecraft.world.item.UseAnim.BLOCK
                || s.canPerformAction(net.minecraftforge.common.ToolActions.SHIELD_BLOCK));
    }
    boolean shieldUp() { return isUsingItem() && getUsedItemHand() == InteractionHand.OFF_HAND && isShield(getUseItem()); }

    /**
     * When to hold the shield up: for a moment after each swing (like a player who strikes and covers), while closing
     * on an archer, when an arrow is flying at him, and when a creeper is about to blow. Never while drawing a bow or eating.
     */
    private void guard() {
        if (shieldDown > 0) shieldDown--;
        boolean can = isShield(getOffhandItem()) && !eating && !ranged() && shieldDown == 0 && !isInWater();
        boolean want = false;
        if (guardDelay > 0 && --guardDelay == 0) guardFor = 10 + random.nextInt(6);
        if (guardFor > 0) { guardFor--; want = true; }
        LivingEntity t = getTarget();
        if (t != null && t.isAlive()) {
            double d = distanceToSqr(t);
            boolean shooter = t.getMainHandItem().getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem
                    || t instanceof net.minecraft.world.entity.monster.RangedAttackMob;
            if (shooter && d > 5 * 5 && d < 40 * 40 && getSensing().hasLineOfSight(t)) want = true;       // walks in behind it
            if (t instanceof Creeper c && c.getSwellDir() > 0 && d < 6 * 6) want = true;
        }
        if (!want && tickCount % 2 == 0) {                          // an arrow or fireball coming his way
            for (net.minecraft.world.entity.projectile.Projectile pr : level().getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class, getBoundingBox().inflate(7))) {
                if (pr.getOwner() == this || (pr.getOwner() != null && owner != null && owner.equals(pr.getOwner().getUUID()))) continue;
                if (pr.getOwner() instanceof KnightEntity k && k.kind() != Kind.DESERTER && kind() != Kind.DESERTER) continue;
                var v = pr.getDeltaMovement();
                if (v.lengthSqr() < .04 || pr.onGround()) continue;
                var toMe = position().add(0, 1, 0).subtract(pr.position());
                if (v.normalize().dot(toMe.normalize()) > .85) { want = true; guardFor = 8; break; }
            }
        }
        if (want && can) {
            if (!isUsingItem()) startUsingItem(InteractionHand.OFF_HAND);
        } else if (shieldUp()) stopUsingItem();
    }

    @Override
    public boolean doHurtTarget(Entity e) {
        if (shieldUp()) stopUsingItem();                            // a player can't swing behind a raised shield either
        boolean hit = super.doHurtTarget(e);
        guardFor = 0; guardDelay = 3;                               // ...and covers again just after the blow
        return hit;
    }

    /** An axe knocks his shield aside for five seconds, exactly as it does a player's. */
    @Override
    protected void blockUsingShield(LivingEntity attacker) {
        super.blockUsingShield(attacker);
        if (attacker.canDisableShield()) {
            stopUsingItem(); shieldDown = 100; guardFor = 0; guardDelay = 0;
            level().broadcastEntityEvent(this, (byte) 30);          // the shield-break clang
        }
    }

    /** Blocking wears the shield down, as it does a player's. */
    @Override
    protected void hurtCurrentlyUsedShield(float dmg) {
        ItemStack sh = getUseItem();
        if (dmg < 3 || !isShield(sh)) return;
        int wear = 1 + net.minecraft.util.Mth.floor(dmg);
        InteractionHand h = getUsedItemHand();
        sh.hurtAndBreak(wear, this, e -> e.broadcastBreakEvent(h));
        if (sh.isEmpty()) { setItemSlot(h == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND, ItemStack.EMPTY); stopUsingItem(); level().playSound(null, blockPosition(), SoundEvents.SHIELD_BREAK, getSoundSource(), .8f, .8f + random.nextFloat() * .4f); }
    }

    // ---------------------------------------------------------------- bows and crossbows

    boolean ranged() { return getMainHandItem().getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem; }
    boolean crossbow() { return getMainHandItem().getItem() instanceof net.minecraft.world.item.CrossbowItem; }

    @Override
    public ItemStack getProjectile(ItemStack weapon) {
        return weapon.getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem ? new ItemStack(Items.ARROW) : super.getProjectile(weapon);
    }

    /** Looses an arrow at the target the way a player would: it arcs, it uses the weapon's enchantments, it wears the weapon. */
    void loose(LivingEntity t, float power, float speed) {
        Player o = ownerPlayer();
        if (o != null) {                                            // don't shoot through the person he's sworn to
            var from = getEyePosition(); var to = t.getEyePosition(); var at = o.position().add(0, 1, 0);
            var d = to.subtract(from); double len = d.length(), k = at.subtract(from).dot(d) / (len * len);
            if (k > 0 && k < 1 && from.add(d.scale(k)).distanceTo(at) < 1.2) return;
        }
        ItemStack weapon = getMainHandItem();
        net.minecraft.world.entity.projectile.AbstractArrow a = net.minecraft.world.entity.projectile.ProjectileUtil.getMobArrow(this, new ItemStack(Items.ARROW), power);
        if (weapon.getItem() instanceof net.minecraft.world.item.BowItem bow) a = bow.customArrow(a);
        double dx = t.getX() - getX(), dy = t.getY(.3333) - a.getY(), dz = t.getZ() - getZ(), h = Math.sqrt(dx * dx + dz * dz);
        a.shoot(dx, dy + h * .2, dz, speed, 3);
        a.pickup = net.minecraft.world.entity.projectile.AbstractArrow.Pickup.DISALLOWED;
        level().addFreshEntity(a);
        level().playSound(null, blockPosition(), crossbow() ? SoundEvents.CROSSBOW_SHOOT : SoundEvents.ARROW_SHOOT, getSoundSource(), 1, 1 / (random.nextFloat() * .4f + .8f));
        weapon.hurtAndBreak(1, this, e -> e.broadcastBreakEvent(EquipmentSlot.MAINHAND));
    }

    /** With a bow: keeps his distance, draws, and looses. With a crossbow: winds it, holds it loaded, and fires. */
    private class Shoot extends Goal {
        private int seen, wait;
        Shoot() { setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK)); }
        @Override public boolean canUse() { LivingEntity t = getTarget(); return t != null && t.isAlive() && ranged() && !eating; }
        @Override public boolean canContinueToUse() { return canUse(); }
        @Override public boolean requiresUpdateEveryTick() { return true; }
        @Override public void start() { setAggressive(true); seen = 0; wait = 10; }
        @Override public void stop() { setAggressive(false); if (isUsingItem() && !eating) stopUsingItem(); getNavigation().stop(); }
        @Override public void tick() {
            LivingEntity t = getTarget();
            if (t == null) return;
            boolean see = getSensing().hasLineOfSight(t);
            seen = see ? Math.max(0, seen) + 1 : Math.min(0, seen) - 1;
            double d = distanceToSqr(t);
            if (d > 14 * 14 || seen < -20) getNavigation().moveTo(t, 1.1);
            else {
                getNavigation().stop();
                if (d < 5 * 5) getMoveControl().strafe(-.5f, random.nextBoolean() ? .3f : -.3f);   // backs off from anything that gets close
            }
            getLookControl().setLookAt(t, 30, 30);
            lookAt(t, 30, 30);
            ItemStack w = getMainHandItem();
            if (!crossbow()) {
                if (isUsingItem()) {
                    if (seen < -40) stopUsingItem();
                    else if (see && getTicksUsingItem() >= 20) { stopUsingItem(); loose(t, net.minecraft.world.item.BowItem.getPowerForTime(20), 1.6f * 1.9f); wait = 12 + random.nextInt(8); }
                } else if (--wait <= 0 && seen > 0) startUsingItem(InteractionHand.MAIN_HAND);
                return;
            }
            if (!net.minecraft.world.item.CrossbowItem.isCharged(w)) {
                if (!isUsingItem()) startUsingItem(InteractionHand.MAIN_HAND);
                else if (getTicksUsingItem() >= net.minecraft.world.item.CrossbowItem.getChargeDuration(w)) {
                    stopUsingItem();
                    net.minecraft.world.item.CrossbowItem.setCharged(w, true);
                    level().playSound(null, blockPosition(), SoundEvents.CROSSBOW_LOADING_END, getSoundSource(), 1, 1);
                    wait = 8 + random.nextInt(10);
                }
            } else if (see && --wait <= 0) {
                loose(t, 1f, 3.15f);
                net.minecraft.world.item.CrossbowItem.setCharged(w, false);
            }
        }
    }

    private void gear(EquipmentSlot slot, RandomSource r, String... names) {
        Item it = ForgeRegistries.ITEMS.getValue(new ResourceLocation("magistuarmory", names[r.nextInt(names.length)]));
        if (it == null || it == Items.AIR) it = switch (slot) {          // Epic Knights missing: plain iron
            case HEAD -> Items.IRON_HELMET; case CHEST -> Items.IRON_CHESTPLATE; case LEGS -> Items.IRON_LEGGINGS;
            case FEET -> Items.IRON_BOOTS; case MAINHAND -> Items.IRON_SWORD; default -> Items.SHIELD;
        };
        setItemSlot(slot, new ItemStack(it));
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide && !equipped) dress(random);
        if (!level().isClientSide && guardPending) {
            guardPending = false; post = blockPosition(); entityData.set(STAYING, true);
            setCustomName(Component.literal(guardName(random)));
        }
    }

    // ---------------------------------------------------------------- the sworn sword: following and defending

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        // the Creature Mind: remembers people, protects its lord, backs off when losing. Its weapons stay its own.
        var mind = com.aof.buddies.mind.mc.MindDriver.tick(this);
        if (mind != null) {
            if (owner != null && !owner.equals(mind.owner())) mind.setOwner(owner);
            if (mind.intent().is("attack")) {                // something is coming at its lord
                var foe = com.aof.buddies.mind.mc.MindDriver.target(this, mind.intent());
                if (foe != null && getTarget() != foe) setTarget(foe);
            }
        }
        if (kind() != Kind.DESERTER) maybeEat();
        guard();
        if (tickCount % 10 == 0 && owner == null && staying() && post != null && getTarget() != null
                && getTarget().distanceToSqr(post.getX() + .5, post.getY(), post.getZ() + .5) > 256) setTarget(null);   // guards don't leave their post for long
        if (tickCount % 10 != 0 || kind() != Kind.SWORN || owner == null) return;
        pickUpGifts();
        if (staying() && post != null && getTarget() != null && getTarget().distanceToSqr(post.getX() + .5, post.getY(), post.getZ() + .5) > 256) setTarget(null);
        Player p = ownerPlayer();
        if (p == null || staying() && post != null && p.distanceToSqr(post.getX() + .5, post.getY(), post.getZ() + .5) > 256) return;
        LivingEntity a = p.getLastHurtByMob(), b = p.getLastHurtMob();
        for (LivingEntity t : new LivingEntity[]{a, b})
            if (t != null && t.isAlive() && t != this && !(t instanceof Player) && distanceToSqr(t) < 400
                    && !(t instanceof KnightEntity k && k.kind() != Kind.DESERTER)) { setTarget(t); break; }
        if (tickCount % 100 == 0 && getHealth() < getMaxHealth()) heal(1);
    }

    @Override
    public boolean hurt(DamageSource src, float amount) {
        if (owner != null && src.getEntity() != null && owner.equals(src.getEntity().getUUID())) return false;
        if (src.getEntity() instanceof KnightEntity k && k.kind() != Kind.DESERTER && kind() != Kind.DESERTER) return false;
        return super.hurt(src, amount);
    }

    @Override
    public void die(DamageSource src) {
        if (eating) { setItemSlot(EquipmentSlot.OFFHAND, stashedOffhand); stashedOffhand = ItemStack.EMPTY; eating = false; }
        if (!level().isClientSide) for (ItemStack f : food) spawnAtLocation(f);
        food.clear();
        Player p = ownerPlayer();
        if (p != null && !level().isClientSide) p.sendSystemMessage(Component.literal(name() + " has fallen.").withStyle(ChatFormatting.GRAY));
        super.die(src);
    }

    /** A knight told to wait holds that spot, and walks back to it after a fight. */
    private class ReturnToPost extends Goal {
        ReturnToPost() { setFlags(EnumSet.of(Flag.MOVE)); }
        private boolean away() { return post != null && distanceToSqr(post.getX() + .5, post.getY(), post.getZ() + .5) > 4; }
        @Override public boolean canUse() { return staying() && getTarget() == null && away(); }
        // guards with no owner also hold their posts
        @Override public boolean canContinueToUse() { return canUse(); }
        private int repath;
        @Override public void start() { repath = 0; }
        @Override public void tick() { if (--repath <= 0) { repath = 10; getNavigation().moveTo(post.getX() + .5, post.getY(), post.getZ() + .5, 1); } }
        @Override public void stop() { getNavigation().stop(); }
    }

    private class FollowOwner extends Goal {
        FollowOwner() { setFlags(EnumSet.of(Flag.MOVE)); }
        @Override public boolean canUse() {
            Player p = ownerPlayer();
            return p != null && !staying() && getTarget() == null && distanceToSqr(p) > 36;
        }
        @Override public boolean canContinueToUse() { Player p = ownerPlayer(); return p != null && !staying() && distanceToSqr(p) > 9 && getTarget() == null; }
        // the goal selector only ticks this every other game tick, so it keeps its own clock: walking, not teleporting
        private int repath, stuck;
        @Override public void start() { repath = 0; stuck = 0; }
        @Override public void tick() {
            Player p = ownerPlayer();
            if (p == null) return;
            getLookControl().setLookAt(p, 10, getMaxHeadXRot());
            double d2 = distanceToSqr(p);
            if (--repath <= 0) {
                repath = 5;
                double speed = d2 > 144 ? 1.45 : d2 > 49 ? 1.25 : 1.05;      // jogs to catch up, walks alongside
                if (!getNavigation().moveTo(p, speed)) stuck++; else stuck = 0;
            }
            if ((d2 > 1024 || (d2 > 256 && stuck > 6)) && p.onGround()) {   // 32 blocks behind, or no path for a while: catch up
                for (int i = 0; i < 10; i++) {
                    double x = p.getX() + random.nextInt(5) - 2, z = p.getZ() + random.nextInt(5) - 2;
                    if (level().noCollision(KnightEntity.this, getBoundingBox().move(x - getX(), p.getY() - getY(), z - getZ()))) {
                        moveTo(x, p.getY(), z, getYRot(), getXRot()); getNavigation().stop(); return;
                    }
                }
            }
        }
        @Override public void stop() { getNavigation().stop(); }
    }

    // ---------------------------------------------------------------- talking to them

    public String name() { return hasCustomName() ? getCustomName().getString() : "The knight"; }
    MutableComponent say(String text) {
        return Component.literal(name() + ": ").withStyle(ChatFormatting.GOLD).append(Component.literal(text).withStyle(ChatFormatting.WHITE));
    }
    static MutableComponent button(String label, String command, String hover) {
        return Component.literal("[" + label + "]").withStyle(s -> s.withColor(ChatFormatting.GREEN).withBold(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(hover))));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand != InteractionHand.MAIN_HAND || kind() == Kind.DESERTER) return super.mobInteract(player, hand);
        if (!(player instanceof ServerPlayer sp)) return InteractionResult.SUCCESS;
        getLookControl().setLookAt(player);
        if (kind() == Kind.ERRANT) Bounties.talk(this, sp);
        else sworn(sp);
        return InteractionResult.SUCCESS;
    }

    private void sworn(ServerPlayer p) {
        if (owner == null) {
            p.sendSystemMessage(say("My sword's for hire. " + HIRE_COST + " emeralds and I'll ride with you until one of us falls. ")
                    .append(button("Hire for " + HIRE_COST + " emeralds", "/aofknight hire " + getUUID(), "Takes " + HIRE_COST + " emeralds from your inventory")));
        } else if (owner.equals(p.getUUID())) {
            ItemStack held = p.getMainHandItem();
            if (!p.isShiftKeyDown() && held.isEdible() && slotFor(held) == null) {
                int took = stow(held);
                p.sendSystemMessage(took > 0 ? say(new String[]{"Much obliged. I'll save it for when I need it.", "Good. A knight marches on his stomach.", "I'll eat when the fighting's done. Or before, if it goes badly."}[random.nextInt(3)])
                        .append(Component.literal(" (" + foodCount() + " food carried)").withStyle(ChatFormatting.GRAY)) : say("My pack's full."));
            } else if (!p.isShiftKeyDown() && slotFor(held) != null) {
                accept(held, p);
                p.sendSystemMessage(say(new String[]{"Fine steel. I'll put it to use.", "My thanks. I'll bring it back to you, one way or another.", "That'll serve."}[random.nextInt(3)]));
            } else if (p.isShiftKeyDown()) {
                entityData.set(STAYING, !staying());
                post = staying() ? blockPosition() : null;
                getNavigation().stop();
                p.sendSystemMessage(say(staying() ? "I'll hold this post until you call." : "With you."));
            } else {
                p.sendSystemMessage(say("At your side. ").append(Component.literal((int) getHealth() + "/" + (int) getMaxHealth() + " health. Carrying " + foodCount() + " food. Sneak-talk to have me hold a post or follow; hand me gear, a bow or crossbow, or food, or throw it at my feet. ").withStyle(ChatFormatting.GRAY))
                        .append(button("Dismiss", "/aofknight dismiss " + getUUID(), "Release him from your service. He gives back any gear you gave him.")));
            }
        } else {
            Player o = ownerPlayer();
            p.sendSystemMessage(say("I'm sworn to " + (o != null ? o.getName().getString() : "another") + "."));
        }
    }

    boolean dismiss(ServerPlayer p) {
        if (owner == null || !owner.equals(p.getUUID()) || distanceToSqr(p) > 100) return false;
        giveBackAll(p);
        owner = null; post = null; entityData.set(STAYING, false); getNavigation().stop(); setTarget(null);
        p.sendSystemMessage(say("Released, then. Your gear's back with you. Fare well."));
        return true;
    }

    boolean hire(ServerPlayer p) {
        if (owner != null || distanceToSqr(p) > 100) return false;
        int have = 0;
        for (ItemStack s : p.getInventory().items) if (s.is(Items.EMERALD)) have += s.getCount();
        if (have < HIRE_COST) { p.sendSystemMessage(say("Sixteen emeralds. I don't fight for promises.")); return false; }
        int left = HIRE_COST;
        for (ItemStack s : p.getInventory().items) if (left > 0 && s.is(Items.EMERALD)) { int k = Math.min(left, s.getCount()); s.shrink(k); left -= k; }
        owner = p.getUUID();
        p.sendSystemMessage(say("Then I'm yours. Lead on."));
        level().playSound(null, blockPosition(), SoundEvents.ARMOR_EQUIP_IRON, getSoundSource(), 1, 1);
        return true;
    }

    // ---------------------------------------------------------------- saving

    @Override public void addAdditionalSaveData(CompoundTag t) {
        super.addAdditionalSaveData(t);
        com.aof.buddies.mind.mc.MindDriver.save(this, t);
        t.putInt("Skin", skin()); t.putBoolean("Staying", staying()); t.putBoolean("Equipped", equipped);
        if (owner != null) t.putUUID("Owner", owner);
        if (offer != null) t.put("Offer", offer);
        t.putInt("Given", given);
        if (post != null) t.putLong("Post", post.asLong());
        net.minecraft.nbt.ListTag fl = new net.minecraft.nbt.ListTag();
        for (ItemStack f : food) fl.add(f.save(new CompoundTag()));
        t.put("Food", fl);
        if (eating) t.put("Stashed", stashedOffhand.save(new CompoundTag()));
    }
    @Override public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        com.aof.buddies.mind.mc.MindDriver.load(this, t);
        entityData.set(SKIN, t.getInt("Skin")); entityData.set(STAYING, t.getBoolean("Staying")); equipped = t.getBoolean("Equipped");
        owner = t.hasUUID("Owner") ? t.getUUID("Owner") : null;
        offer = t.contains("Offer") ? t.getCompound("Offer") : null;
        given = t.getInt("Given");
        post = t.contains("Post") ? net.minecraft.core.BlockPos.of(t.getLong("Post")) : null;
        if (t.getBoolean("GuardPost") && post == null) guardPending = true;
        food.clear();
        for (var e : t.getList("Food", 10)) { ItemStack f = ItemStack.of((CompoundTag) e); if (!f.isEmpty()) food.add(f); }
        if (t.contains("Stashed")) setItemSlot(EquipmentSlot.OFFHAND, ItemStack.of(t.getCompound("Stashed")));   // saved mid-meal: shield back on
    }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override protected boolean shouldDespawnInPeaceful() { return kind() == Kind.DESERTER; }
}
