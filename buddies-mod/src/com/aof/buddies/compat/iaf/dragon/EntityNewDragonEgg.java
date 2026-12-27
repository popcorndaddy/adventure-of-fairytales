/*
 * Parts of this file (the hatching, saving and drop logic) are adapted from Ice and Fire's EntityDragonEgg (https://github.com/AlexModGuy/Ice_and_Fire),
 * licensed under the GNU Lesser General Public License v3.0. This file is therefore also available under the LGPL v3.0.
 * See CREDITS-ART.md.
 */
package com.aof.buddies.compat.iaf.dragon;

import com.aof.buddies.compat.iaf.DragonSkins;
import com.aof.buddies.compat.iaf.IafSkins;
import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonEgg;
import com.github.alexthe666.iceandfire.enums.EnumDragonEgg;
import com.github.alexthe666.iceandfire.misc.IafSoundRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/**
 * An egg of one of our types. Ice and Fire's own egg entity underneath (so its breeding, nests, owner and the other
 * mods that know Ice and Fire's eggs all work), with our colour and our hatching rule:
 *   Dune: sitting on sand under an open sky in daylight, not in rain (the desert sun keeps it warm);
 *   Astral: under the open night sky;
 *   Thorn: under leaves (a canopy within 8 blocks overhead), sitting on grass, moss or dirt;
 *   Umbral: in complete darkness (no light at all where it sits),
 * counted up to Ice and Fire's dragonEggTime. Once it has started warming it keeps going through rain and night until it
 * hatches (owner, 27 Dec: weather shouldn't set it back); only breaking it and placing it again starts it over.
 */
public class EntityNewDragonEgg extends EntityDragonEgg {
    private static final EntityDataAccessor<Integer> KIND = SynchedEntityData.defineId(EntityNewDragonEgg.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COLOUR = SynchedEntityData.defineId(EntityNewDragonEgg.class, EntityDataSerializers.INT);
    /** Warming: sent to players so the egg rocks like Ice and Fire's eggs do when they're about to hatch. */
    private static final EntityDataAccessor<Boolean> WARM = SynchedEntityData.defineId(EntityNewDragonEgg.class, EntityDataSerializers.BOOLEAN);


    public EntityNewDragonEgg(EntityType<? extends EntityNewDragonEgg> type, Level level) { super(type, level); }

    @Override protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(KIND, DragonKind.DUNE.code);
        this.entityData.define(COLOUR, 0);
        this.entityData.define(WARM, false);
    }
    public DragonKind kind() { DragonKind k = DragonKind.byCode(this.entityData.get(KIND)); return k == null ? DragonKind.DUNE : k; }
    public int colour() { return Math.floorMod(this.entityData.get(COLOUR), 4); }
    public void setKind(DragonKind k, int colour) {
        this.entityData.set(KIND, k.code); this.entityData.set(COLOUR, Math.floorMod(colour, 4));
        // Ice and Fire's own egg colour underneath: one of the body's set, so anything that asks gets a sensible answer
        this.setEggType(k.body == DragonKind.Body.ICE ? EnumDragonEgg.BLUE : k.body == DragonKind.Body.LIGHTNING ? EnumDragonEgg.ELECTRIC : EnumDragonEgg.RED);
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("AofDragonKind", kind().id); tag.putInt("AofDragonColour", colour()); tag.putBoolean("AofWarming", isWarming());
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        DragonKind k = DragonKind.byId(tag.getString("AofDragonKind"));
        setKind(k == null ? DragonKind.DUNE : k, tag.getInt("AofDragonColour"));
        this.entityData.set(WARM, tag.getBoolean("AofWarming"));
    }

    public boolean isWarming() { return this.entityData.get(WARM); }

    /** Whether the egg is somewhere it warms up this tick. */
    boolean warming() {
        Level l = level(); BlockPos at = blockPosition();
        DragonKind k = kind();
        if (k == DragonKind.DUNE)
            return l.getBlockState(at.below()).is(BlockTags.SAND) && l.canSeeSky(at.above()) && l.isDay() && !l.isRainingAt(at.above());
        if (k == DragonKind.ASTRAL) return l.canSeeSky(at.above()) && !l.isDay();
        if (k == DragonKind.THORN) {
            var under = l.getBlockState(at.below());
            if (!(under.is(BlockTags.DIRT) || under.is(net.minecraft.world.level.block.Blocks.MOSS_BLOCK))) return false;
            for (int h = 1; h <= 8; h++) if (l.getBlockState(at.above(h)).is(BlockTags.LEAVES)) return true;
            return false;
        }
        if (k == DragonKind.UMBRAL) return l.getMaxLocalRawBrightness(at) == 0;
        return false;
    }

    @Override public void updateEggCondition() {
        IafSkins.eggWaiting(this);                           // a rare skin passes to the dragon that hatches here
        if (!isWarming() && warming()) this.entityData.set(WARM, true);     // once begun, it counts every tick from now on
        if (isWarming()) {
            setDragonAge(getDragonAge() + 1);
            if (level() instanceof ServerLevel s && random.nextInt(40) == 0)          // a little of its breath stirs round it as it warms
                s.sendParticles(DragonBreath.of(kind()).trail, getX(), getY() + .3, getZ(), 2, .25, .1, .25, 0);
        }
        if (getDragonAge() > IafConfig.dragonEggTime) hatch();
    }

    private void hatch() {
        Level l = level();
        EntityDragonBase dragon = NewDragons.entity(kind()).create(l);
        if (dragon == null) return;
        if (hasCustomName()) dragon.setCustomName(getCustomName());
        dragon.setVariant(colour());
        dragon.setGender(random.nextBoolean());
        dragon.setPos(blockPosition().getX() + .5, blockPosition().getY() + 1, blockPosition().getZ() + .5);
        dragon.setHunger(50);
        dragon.setTame(true);
        dragon.setOwnerUUID(getOwnerId());
        if (!l.isClientSide) l.addFreshEntity(dragon);
        if (l instanceof ServerLevel s)
            s.sendParticles(DragonBreath.of(kind()).stream, getX(), getY() + .4, getZ(), 40, .3, .3, .3, .1);
        l.playLocalSound(getX(), getY() + getEyeHeight(), getZ(), DragonBreath.of(kind()).burstSound, getSoundSource(), 2.5f, .8f, false);
        l.playLocalSound(getX(), getY() + getEyeHeight(), getZ(), IafSoundRegistry.EGG_HATCH, getSoundSource(), 2.5f, 1f, false);
        discard();
    }

    /** The egg item it came from, with its rare skin if it has one. */
    public ItemStack asItem() {
        ItemStack s = new ItemStack(DragonItems.of(kind()).eggs.get(colour()).get());
        String skin = IafSkins.skin(this);
        if (skin != null) s.getOrCreateTag().putString(DragonSkins.TAG, skin);
        return s;
    }
    /** Hit, it pops back into an egg item, as Ice and Fire's eggs do. */
    @Override public boolean hurt(DamageSource source, float amount) {
        if (!level().isClientSide && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !isRemoved()) spawnAtLocation(asItem(), 0);
        discard();
        return true;
    }
    @Override public ItemStack getPickResult() { return asItem(); }
}
