package com.aof.buddies.compat.iaf.dragon;

import com.github.alexthe666.iceandfire.api.event.DragonFireDamageWorldEvent;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.util.DragonUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import org.joml.Vector3f;

/** What the Dune dragon's breath does where it lands (approved concept, 26 Dec): a blast of scouring sand that blinds,
 *  slows and wears armour down, scours plants away and packs sand into sandstone. It never sets fires. Built to the same
 *  rules as Ice and Fire's breath: damage per growth stage, the same radius and fall-off, and mob griefing respected. */
public final class DuneBreath {
    static final BlockParticleOption SAND = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState());
    static final DustParticleOptions DUST = new DustParticleOptions(new Vector3f(.86f, .74f, .52f), 2.2f);

    /** One point of the breath stream reaching something (Ice and Fire's destroyAreaBreath, with sand instead of fire). */
    public static void hit(Level level, BlockPos center, EntityDragonBase d) {
        if (MinecraftForge.EVENT_BUS.post(new DragonFireDamageWorldEvent(d, center.getX(), center.getY(), center.getZ()))) return;
        int stage = d.getDragonStage();
        int status = 30 + stage * 12;
        float scale = (float) (com.github.alexthe666.iceandfire.IafConfig.dragonAttackDamageFire * NewDragonConfig.breathDamage());
        double radius = 3.5;
        boolean grief = ForgeEventFactory.getMobGriefingEvent(level, d) && DragonUtils.canGrief(d);
        if (stage <= 3) {
            for (BlockPos p : BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, 1, 1))) {
                if (forge(level, p)) continue;
                if (grief && d.getRandom().nextBoolean()) scour(level, p);
            }
        } else {
            int r = stage == 4 ? 2 : 3; float f = r + .5f, ff = f * f;
            radius = 2.5f + f * 1.2f;
            for (BlockPos p : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
                if (forge(level, p)) continue;
                if (grief && center.distSqr(p) <= ff && level.random.nextFloat() > center.distSqr(p) / ff) scour(level, p);
            }
        }
        float damage = stage * scale;
        for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, new AABB(center).inflate(radius))) {
            if (DragonUtils.onSameTeam(d, t) || d.is(t) || !d.hasLineOfSight(t)) continue;
            // the stream reaches the same target many times a second; like Ice and Fire's breath, only hits that land (not
            // blocked by the hurt cooldown) count, and only those wear armour (owner's test, 27 Dec: netherite was shredded)
            if (!t.hurt(DragonBreathArmour.sand(d), damage)) continue;
            t.addEffect(new MobEffectInstance(NewDragons.SAND_BLIND.get(), status, 0, false, true, true));
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, status, stage >= 4 ? 1 : 0));
            for (EquipmentSlot s : EquipmentSlot.values()) {                     // the sand wears armour down faster
                if (s.getType() != EquipmentSlot.Type.ARMOR) continue;
                ItemStack a = t.getItemBySlot(s);
                if (!a.isEmpty() && a.isDamageableItem()) a.hurtAndBreak(1 + stage / 2, t, e -> e.broadcastBreakEvent(s));
            }
        }
    }

    /** A forge aperture in the breath is powered by it, as Ice and Fire's breath powers its forges. */
    static boolean forge(Level level, BlockPos p) {
        if (level.getBlockEntity(p) instanceof com.github.alexthe666.iceandfire.entity.tile.TileEntityDragonforgeInput in) { in.onHitWithFlame(); return true; }
        return false;
    }

    /** The scouring: plants are stripped away, soil turns coarse, loose sand packs into sandstone. Nothing burns. */
    static void scour(Level level, BlockPos p) {
        BlockState s = level.getBlockState(p);
        if (s.isAir() || level.getBlockEntity(p) != null) return;
        if (s.is(Blocks.SAND)) level.setBlockAndUpdate(p, Blocks.SANDSTONE.defaultBlockState());
        else if (s.is(Blocks.RED_SAND)) level.setBlockAndUpdate(p, Blocks.RED_SANDSTONE.defaultBlockState());
        else if (s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.DIRT) || s.is(Blocks.PODZOL) || s.is(Blocks.MYCELIUM)) level.setBlockAndUpdate(p, Blocks.COARSE_DIRT.defaultBlockState());
        else if (s.is(BlockTags.LEAVES) || s.is(BlockTags.FLOWERS) || s.is(BlockTags.REPLACEABLE_BY_TREES) || s.is(BlockTags.CROPS)) level.removeBlock(p, false);
    }

    /** A breath charge (Ice and Fire's fire charge): a burst of sand where it lands, a little wider than the stream. */
    public static void burst(Level level, Vec3 at, EntityDragonBase d) {
        BlockPos c = BlockPos.containing(at);
        hit(level, c, d);
        if (level instanceof ServerLevel sl) {
            sl.sendParticles(SAND, at.x, at.y, at.z, 60, 1.6, 1.0, 1.6, .25);
            sl.sendParticles(DUST, at.x, at.y + .5, at.z, 40, 2.2, 1.2, 2.2, .02);
        }
        level.playSound(null, c, net.minecraft.sounds.SoundEvents.SAND_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 3f, .6f);
    }
    private DuneBreath() {}
}
