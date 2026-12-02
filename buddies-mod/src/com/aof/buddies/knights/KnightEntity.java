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
    private static final String[] NAMES = {"Aldric", "Bran", "Cedric", "Doran", "Elric", "Gareth", "Halden", "Ivo", "Joren", "Kael",
            "Leofric", "Merrick", "Osric", "Percival", "Roland", "Tristan", "Ulric", "Wystan", "Edwyn", "Hollis"};
    @Nullable private UUID owner;
    private boolean equipped;
    CompoundTag offer;          // the bounty this knight is offering, until someone accepts it

    public KnightEntity(EntityType<? extends KnightEntity> type, Level level) {
        super(type, level);
        setPersistenceRequired();
        xpReward = 10;
        setDropChance(EquipmentSlot.HEAD, .04f); setDropChance(EquipmentSlot.CHEST, .04f); setDropChance(EquipmentSlot.LEGS, .04f);
        setDropChance(EquipmentSlot.FEET, .04f); setDropChance(EquipmentSlot.MAINHAND, .06f); setDropChance(EquipmentSlot.OFFHAND, .06f);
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
        if (k == Kind.DESERTER) {
            gear(EquipmentSlot.HEAD, r, "rustedbarbute", "rustedkettlehat", "rustednorman_helmet", "rustedgreathelm");
            gear(EquipmentSlot.CHEST, r, "rustedchainmail_chestplate", "rustedcrusader_chestplate", "rustedhalfarmor_chestplate", "gambeson_chestplate");
            gear(EquipmentSlot.LEGS, r, "rustedchainmail_leggings");
            gear(EquipmentSlot.FEET, r, "rustedchainmail_boots", "gambeson_boots");
            gear(EquipmentSlot.MAINHAND, r, "rusted_bastardsword", "rusted_heavymace", "iron_shortsword");
            if (r.nextBoolean()) gear(EquipmentSlot.OFFHAND, r, "roundshield");
        } else {
            gear(EquipmentSlot.HEAD, r, "armet_with_plume", "bascinet", "sallet", "kettlehat", "greathelm", "norman_helmet", "armet");
            gear(EquipmentSlot.CHEST, r, "knight_chestplate", "brigandine_chestplate", "crusader_chestplate", "halfarmor_chestplate", "platemail_chestplate");
            gear(EquipmentSlot.LEGS, r, "knight_leggings", "platemail_leggings", "chainmail_leggings");
            gear(EquipmentSlot.FEET, r, "knight_boots", "brigandine_boots", "platemail_boots");
            gear(EquipmentSlot.MAINHAND, r, "iron_bastardsword", "iron_heavymace", "noble_sword", "iron_shortsword");
            gear(EquipmentSlot.OFFHAND, r, "iron_heatershield", "iron_kiteshield", "heatershield", "kiteshield");
            setCustomName(Component.literal("Ser " + NAMES[r.nextInt(NAMES.length)]));
            setCustomNameVisible(false);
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
    }

    // ---------------------------------------------------------------- the sworn sword: following and defending

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (tickCount % 10 != 0 || kind() != Kind.SWORN) return;
        Player p = ownerPlayer();
        if (p == null) return;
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
            if (p.isShiftKeyDown()) {
                entityData.set(STAYING, !staying());
                getNavigation().stop();
                p.sendSystemMessage(say(staying() ? "I'll hold here until you call." : "With you."));
            } else {
                p.sendSystemMessage(say("At your side. ").append(Component.literal((int) getHealth() + "/" + (int) getMaxHealth() + " health. Sneak and talk to me to have me wait or follow.").withStyle(ChatFormatting.GRAY)));
            }
        } else {
            Player o = ownerPlayer();
            p.sendSystemMessage(say("I'm sworn to " + (o != null ? o.getName().getString() : "another") + "."));
        }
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
    }
    @Override public void readAdditionalSaveData(CompoundTag t) {
        super.readAdditionalSaveData(t);
        entityData.set(SKIN, t.getInt("Skin")); entityData.set(STAYING, t.getBoolean("Staying")); equipped = t.getBoolean("Equipped");
        owner = t.hasUUID("Owner") ? t.getUUID("Owner") : null;
        offer = t.contains("Offer") ? t.getCompound("Offer") : null;
    }
    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override protected boolean shouldDespawnInPeaceful() { return kind() == Kind.DESERTER; }
}
