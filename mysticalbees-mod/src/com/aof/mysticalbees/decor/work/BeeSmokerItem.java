package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Bee Smoker: a beekeeper's bellows smoker. Squeeze it (use) and it puffs cool smoke in front of you. Every bee in
 * the smoke, wild or Productive Bees', stops being angry, and every hive and nest in it is smoked for a minute: bees
 * that come out of it while you take its honey or combs stay calm, as if a campfire sat under it. Repair it with
 * leather.
 */
public class BeeSmokerItem extends Item {
    /** How far the smoke reaches around the point you aim at, how long it lasts, uses and the wait between puffs. */
    public static final double REACH = 4.5, RADIUS = 5;
    public static final int CALM_TICKS = 1200, USES = 128, COOLDOWN = 12;

    public BeeSmokerItem(Properties p) { super(p.durability(USES)); }

    @Override public boolean isValidRepairItem(ItemStack s, ItemStack r) { return r.is(Items.LEATHER); }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack s = player.getItemInHand(hand);
        Vec3 eye = player.getEyePosition(), look = player.getLookAngle();
        Vec3 at = eye.add(look.scale(REACH));
        player.getCooldowns().addCooldown(this, COOLDOWN);
        level.playSound(player, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.25f, 1.7f);
        if (level instanceof ServerLevel sl) {
            // the puff: a cone of cosy smoke rolling out of the spout and spreading
            Vec3 spout = eye.add(look.scale(0.8)).add(0, -0.25, 0);
            for (int i = 0; i < 14; i++) {
                double k = i / 14.0;
                Vec3 p = spout.add(look.scale(k * REACH));
                double spread = 0.15 + k * 0.9;
                sl.sendParticles(i % 3 == 0 ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.SMOKE, p.x, p.y, p.z, 2,
                        spread * 0.4, spread * 0.3, spread * 0.4, 0.01);
            }
            long until = level.getGameTime() + CALM_TICKS;
            for (Bee b : level.getEntitiesOfClass(Bee.class, new AABB(at, at).inflate(RADIUS))) Calm.calm(b, until);
            BlockPos c = BlockPos.containing(at);
            int r = (int) Math.ceil(RADIUS);
            for (BlockPos p : BlockPos.betweenClosed(c.offset(-r, -r, -r), c.offset(r, r, r)))
                if (level.getBlockEntity(p) instanceof BeehiveBlockEntity) Calm.smoke(sl, p.immutable(), until);
            s.hurtAndBreak(1, player, pl -> pl.broadcastBreakEvent(hand));
        }
        return InteractionResultHolder.sidedSuccess(s, level.isClientSide);
    }
}
