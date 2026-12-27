package com.aof.buddies.compat.iaf.dragon;

import com.aof.buddies.compat.iaf.IafConfig;
import com.github.alexthe666.iceandfire.api.event.DragonFireDamageWorldEvent;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.util.DragonUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import org.joml.Vector3f;

/**
 * What each of our dragons' breath does where it lands (approved concepts, 26 Dec), all built to Ice and Fire's breath
 * rules: damage of growth stage x Ice and Fire's breath damage, its radius and fall-off by stage, it powers a dragon
 * forge it hits, and blocks change only when mob griefing allows. Every type has its own block change, its own status
 * effects and its own particles; none of them sets fires.
 *   Dune: scouring sand: Sand-Blind, slowness, armour wear; sand packs into sandstone, soil turns coarse, plants go.
 *   Astral: violet starfire: drags what it hits towards the blast, Glowing; leaves blocks alone; charges drop falling stars.
 *   Thorn: a cloud of thorns and spores: a short root (slowness III), a light poison; plants grow, soil greens, moss.
 *   Umbral: shadow mist: a brief Darkness and a light Wither; placed lights in it go out (config umbralSnuffsLights),
 *     never the ones a player holds or wears, which are items, not blocks.
 * Poison and Wither are level I, short, and not topped up while they last, so they warn rather than wear you down.
 */
public abstract class DragonBreath {
    public final DragonKind kind;
    /** the stream from the mouth, the haze where it passes, and the burst of a charge */
    public final ParticleOptions stream, trail;
    final SoundEvent burstSound;
    private DragonBreath(DragonKind k, ParticleOptions stream, ParticleOptions trail, SoundEvent burst) { kind = k; this.stream = stream; this.trail = trail; burstSound = burst; }

    /** What it does to a block in the breath (only called when mob griefing allows). */
    abstract void block(Level level, BlockPos p, BlockState s, EntityDragonBase d);
    /** What it does to a creature it lands a hit on, besides the damage. */
    abstract void creature(LivingEntity t, EntityDragonBase d, int stage, int ticks, Vec3 center);
    /** Extra show and effect where a charge lands. */
    void charge(ServerLevel l, Vec3 at, EntityDragonBase d) {}

    // ----------------------------------------------------------------- shared rules (Ice and Fire's destroyAreaBreath)
    public void hit(Level level, BlockPos center, EntityDragonBase d) {
        if (MinecraftForge.EVENT_BUS.post(new DragonFireDamageWorldEvent(d, center.getX(), center.getY(), center.getZ()))) return;
        int stage = d.getDragonStage();
        int ticks = 30 + stage * 12;
        float scale = (float) (com.github.alexthe666.iceandfire.IafConfig.dragonAttackDamageFire * NewDragonConfig.breathDamage());
        double radius = 3.5;
        boolean grief = ForgeEventFactory.getMobGriefingEvent(level, d) && DragonUtils.canGrief(d);
        if (stage <= 3) {
            for (BlockPos p : BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, 1, 1))) {
                if (forge(level, p)) continue;
                if (grief && d.getRandom().nextBoolean()) tryBlock(level, p, d);
            }
        } else {
            int r = stage == 4 ? 2 : 3; float f = r + .5f, ff = f * f;
            radius = 2.5f + f * 1.2f;
            for (BlockPos p : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
                if (forge(level, p)) continue;
                if (grief && center.distSqr(p) <= ff && level.random.nextFloat() > center.distSqr(p) / ff) tryBlock(level, p, d);
            }
        }
        float damage = stage * scale;
        Vec3 c = Vec3.atCenterOf(center);
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, new AABB(center).inflate(radius))) {
            if (DragonUtils.onSameTeam(d, t) || d.is(t) || !d.hasLineOfSight(t)) continue;
            // the stream reaches a target many times a second; as with Ice and Fire's breath only hits that land count
            if (!t.hurt(DragonBreathArmour.source(kind, d), damage)) continue;
            creature(t, d, stage, ticks, c);
        }
    }
    private void tryBlock(Level level, BlockPos p, EntityDragonBase d) {
        BlockState s = level.getBlockState(p);
        if (s.isAir() || level.getBlockEntity(p) != null && !(s.getBlock() instanceof CampfireBlock)) return;
        block(level, p.immutable(), s, d);
    }
    static boolean forge(Level level, BlockPos p) {
        if (level.getBlockEntity(p) instanceof com.github.alexthe666.iceandfire.entity.tile.TileEntityDragonforgeInput in) { in.onHitWithFlame(); return true; }
        return false;
    }
    /** A breath charge (Ice and Fire's fire charge): a burst where it lands, a little wider than the stream. */
    public void burst(Level level, Vec3 at, EntityDragonBase d) {
        BlockPos c = BlockPos.containing(at);
        hit(level, c, d);
        if (level instanceof ServerLevel sl) {
            sl.sendParticles(stream, at.x, at.y, at.z, 60, 1.6, 1.0, 1.6, .2);
            sl.sendParticles(trail, at.x, at.y + .5, at.z, 40, 2.2, 1.2, 2.2, .02);
            charge(sl, at, d);
        }
        level.playSound(null, c, burstSound, SoundSource.HOSTILE, 3f, .6f);
    }

    public static DragonBreath of(DragonKind k) { return k == DragonKind.ASTRAL ? ASTRAL : k == DragonKind.THORN ? THORN : k == DragonKind.UMBRAL ? UMBRAL : DUNE; }

    private static void wearArmour(LivingEntity t, int amount) {
        for (EquipmentSlot s : EquipmentSlot.values()) {
            if (s.getType() != EquipmentSlot.Type.ARMOR) continue;
            ItemStack a = t.getItemBySlot(s);
            if (!a.isEmpty() && a.isDamageableItem()) a.hurtAndBreak(amount, t, e -> e.broadcastBreakEvent(s));
        }
    }

    // ----------------------------------------------------------------- Dune
    public static final DragonBreath DUNE = new DragonBreath(DragonKind.DUNE, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()),
            new DustParticleOptions(new Vector3f(.86f, .74f, .52f), 2.2f), SoundEvents.SAND_BREAK) {
        @Override void block(Level level, BlockPos p, BlockState s, EntityDragonBase d) {
            if (s.is(Blocks.SAND)) level.setBlockAndUpdate(p, Blocks.SANDSTONE.defaultBlockState());
            else if (s.is(Blocks.RED_SAND)) level.setBlockAndUpdate(p, Blocks.RED_SANDSTONE.defaultBlockState());
            else if (s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.DIRT) || s.is(Blocks.PODZOL) || s.is(Blocks.MYCELIUM)) level.setBlockAndUpdate(p, Blocks.COARSE_DIRT.defaultBlockState());
            else if (s.is(BlockTags.LEAVES) || s.is(BlockTags.FLOWERS) || s.is(BlockTags.REPLACEABLE_BY_TREES) || s.is(BlockTags.CROPS)) level.removeBlock(p, false);
        }
        @Override void creature(LivingEntity t, EntityDragonBase d, int stage, int ticks, Vec3 c) {
            t.addEffect(new MobEffectInstance(NewDragons.SAND_BLIND.get(), ticks, 0, false, true, true));
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, stage >= 4 ? 1 : 0));
            wearArmour(t, 1 + stage / 2);                                   // the sand wears armour down faster
        }
    };

    // ----------------------------------------------------------------- Astral
    static final DustParticleOptions STARFIRE = new DustParticleOptions(new Vector3f(.62f, .52f, 1f), 1.6f);
    public static final DragonBreath ASTRAL = new DragonBreath(DragonKind.ASTRAL, STARFIRE, ParticleTypes.END_ROD, SoundEvents.AMETHYST_BLOCK_RESONATE) {
        @Override void block(Level level, BlockPos p, BlockState s, EntityDragonBase d) {
            // starfire scorches nothing; only loose plants wither in it
            if (s.is(BlockTags.REPLACEABLE_BY_TREES) || s.is(BlockTags.FLOWERS)) level.removeBlock(p, false);
        }
        @Override void creature(LivingEntity t, EntityDragonBase d, int stage, int ticks, Vec3 c) {
            Vec3 pull = c.subtract(t.position());                           // drawn in towards the heart of the blast
            if (pull.lengthSqr() > .25) t.setDeltaMovement(t.getDeltaMovement().add(pull.normalize().scale(.12 + stage * .03)));
            t.hurtMarked = true;
            t.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks, 0, false, false, true));
        }
        @Override void charge(ServerLevel l, Vec3 at, EntityDragonBase d) {
            // falling stars: a few streaks drop round the blast and land a second, smaller hit each
            for (int i = 0; i < 3 + d.getDragonStage() / 2; i++) {
                Vec3 p = at.add(l.random.nextGaussian() * 3, 0, l.random.nextGaussian() * 3);
                for (int h = 0; h < 12; h++) l.sendParticles(ParticleTypes.END_ROD, p.x, p.y + 8 - h * .7, p.z, 1, .02, .02, .02, 0);
                l.sendParticles(STARFIRE, p.x, p.y + .2, p.z, 12, .4, .2, .4, .02);
                for (LivingEntity t : l.getEntitiesOfClass(LivingEntity.class, new AABB(BlockPos.containing(p)).inflate(1.2)))
                    if (!DragonUtils.onSameTeam(d, t) && !d.is(t)) t.hurt(DragonBreathArmour.source(DragonKind.ASTRAL, d), d.getDragonStage() * 1.5f);
            }
        }
    };

    // ----------------------------------------------------------------- Thorn
    public static final DragonBreath THORN = new DragonBreath(DragonKind.THORN, ParticleTypes.SPORE_BLOSSOM_AIR,
            new DustParticleOptions(new Vector3f(.42f, .62f, .24f), 1.8f), SoundEvents.AZALEA_LEAVES_BREAK) {
        @Override void block(Level level, BlockPos p, BlockState s, EntityDragonBase d) {
            if (level.random.nextInt(4) != 0) return;                         // growth is patchy, not a carpet
            if (s.is(Blocks.DIRT) || s.is(Blocks.COARSE_DIRT)) level.setBlockAndUpdate(p, Blocks.GRASS_BLOCK.defaultBlockState());
            else if (s.is(Blocks.COBBLESTONE)) level.setBlockAndUpdate(p, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
            else if (s.is(Blocks.STONE_BRICKS)) level.setBlockAndUpdate(p, Blocks.MOSSY_STONE_BRICKS.defaultBlockState());
            else if (s.getBlock() instanceof BonemealableBlock g && !s.is(Blocks.GRASS_BLOCK) && level instanceof ServerLevel sl
                    && g.isValidBonemealTarget(level, p, s, false) && g.isBonemealSuccess(level, level.random, p, s))
                g.performBonemeal(sl, level.random, p, s);                   // crops, saplings and flowers grow in it
        }
        @Override void creature(LivingEntity t, EntityDragonBase d, int stage, int ticks, Vec3 c) {
            // a deterrent, not a death sentence (owner, 27 Dec): a short root and a light poison, never stronger than level I
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.max(20, ticks / 3), 2, false, true, true));   // rooted
            if (!t.hasEffect(MobEffects.POISON)) t.addEffect(new MobEffectInstance(MobEffects.POISON, 40 + stage * 8, 0));
        }
    };

    // ----------------------------------------------------------------- Umbral
    public static final DragonBreath UMBRAL = new DragonBreath(DragonKind.UMBRAL, ParticleTypes.SQUID_INK, ParticleTypes.LARGE_SMOKE, SoundEvents.SCULK_SHRIEKER_SHRIEK) {
        @Override void block(Level level, BlockPos p, BlockState s, EntityDragonBase d) {
            if (!IafConfig.umbralSnuffsLights()) return;
            // lights go out: torches and lanterns drop as items, candles and campfires go dark
            if (s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.SOUL_TORCH) || s.is(Blocks.SOUL_WALL_TORCH) || s.is(Blocks.LANTERN) || s.is(Blocks.SOUL_LANTERN))
                level.destroyBlock(p, true, d);
            else if ((s.getBlock() instanceof CandleBlock || s.getBlock() instanceof CampfireBlock || s.is(BlockTags.CANDLE_CAKES)) && s.hasProperty(BlockStateProperties.LIT) && s.getValue(BlockStateProperties.LIT))
                level.setBlockAndUpdate(p, s.setValue(BlockStateProperties.LIT, false));
        }
        @Override void creature(LivingEntity t, EntityDragonBase d, int stage, int ticks, Vec3 c) {
            t.addEffect(new MobEffectInstance(MobEffects.DARKNESS, Math.max(40, ticks / 2), 0, false, true, true));   // lightly: a short Darkness, not Blindness
            if (!t.hasEffect(MobEffects.WITHER)) t.addEffect(new MobEffectInstance(MobEffects.WITHER, 30 + stage * 6, 0));   // a light wither, level I only
        }
    };
}
