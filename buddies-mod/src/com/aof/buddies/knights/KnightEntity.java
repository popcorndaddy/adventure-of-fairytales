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
        goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, true));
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
                    e -> (e instanceof Enemy && !(e instanceof Creeper) && !(e instanceof KnightEntity)) || (e instanceof KnightEntity k && k.kind() == Kind.DESERTER)));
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
            if (accept(s, ie.getOwner() instanceof Player p ? p : null)) {
                if (s.isEmpty()) ie.discard(); else ie.setItem(s);
                Player p = ownerPlayer();
                if (p != null) p.displayClientMessage(Component.literal(name() + " takes up the " + nm + ".").withStyle(ChatFormatting.GRAY), true);
                return;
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
        @Override public void tick() { if (tickCount % 10 == 0) getNavigation().moveTo(post.getX() + .5, post.getY(), post.getZ() + .5, 1); }
        @Override public void stop() { getNavigation().stop(); }
    }

    private class FollowOwner extends Goal {
        FollowOwner() { setFlags(EnumSet.of(Flag.MOVE)); }
        @Override public boolean canUse() {
            Player p = ownerPlayer();
            return p != null && !staying() && getTarget() == null && distanceToSqr(p) > 36;
        }
        @Override public boolean canContinueToUse() { Player p = ownerPlayer(); return p != null && !staying() && distanceToSqr(p) > 9 && getTarget() == null; }
        @Override public void tick() {
            Player p = ownerPlayer();
            if (p == null) return;
            getLookControl().setLookAt(p, 10, getMaxHeadXRot());
            if (distanceToSqr(p) > 576 && p.onGround()) {           // 24 blocks behind: catch up
                for (int i = 0; i < 10; i++) {
                    double x = p.getX() + random.nextInt(5) - 2, z = p.getZ() + random.nextInt(5) - 2;
                    if (level().noCollision(KnightEntity.this, getBoundingBox().move(x - getX(), p.getY() - getY(), z - getZ()))) {
                        moveTo(x, p.getY(), z, getYRot(), getXRot()); getNavigation().stop(); return;
                    }
                }
            }
            if (tickCount % 10 == 0) getNavigation().moveTo(p, 1.2);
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
            if (!p.isShiftKeyDown() && slotFor(held) != null) {
                accept(held, p);
                p.sendSystemMessage(say(new String[]{"Fine steel. I'll put it to use.", "My thanks. I'll bring it back to you, one way or another.", "That'll serve."}[random.nextInt(3)]));
            } else if (p.isShiftKeyDown()) {
                entityData.set(STAYING, !staying());
                post = staying() ? blockPosition() : null;
                getNavigation().stop();
                p.sendSystemMessage(say(staying() ? "I'll hold this post until you call." : "With you."));
            } else {
                p.sendSystemMessage(say("At your side. ").append(Component.literal((int) getHealth() + "/" + (int) getMaxHealth() + " health. Sneak-talk to have me hold a post or follow; hand me gear or throw it at my feet to arm me. ").withStyle(ChatFormatting.GRAY))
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
        t.putInt("Skin", skin()); t.putBoolean("Staying", staying()); t.putBoolean("Equipped", equipped);
        if (owner != null) t.putUUID("Owner", owner);
        if (offer != null) t.put("Offer", offer);
        t.putInt("Given", given);
        if (post != null) t.putLong("Post", post.asLong());
    }
    @Override public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        entityData.set(SKIN, t.getInt("Skin")); entityData.set(STAYING, t.getBoolean("Staying")); equipped = t.getBoolean("Equipped");
        owner = t.hasUUID("Owner") ? t.getUUID("Owner") : null;
        offer = t.contains("Offer") ? t.getCompound("Offer") : null;
        given = t.getInt("Given");
        post = t.contains("Post") ? net.minecraft.core.BlockPos.of(t.getLong("Post")) : null;
        if (t.getBoolean("GuardPost") && post == null) guardPending = true;
    }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override protected boolean shouldDespawnInPeaceful() { return kind() == Kind.DESERTER; }
}
