package com.aof.mysticalbees.storm;

import com.aof.mysticalbees.MBConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Right-click: blasts nearby hostiles back. No damage. */
public class ThunderBellItem extends Item {
    public ThunderBellItem(Properties p) { super(p.stacksTo(1).rarity(Rarity.EPIC)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel sl) {
            double r = MBConfig.BELL_RADIUS.get();
            double shock = MBConfig.BELL_SHOCK_RADIUS.get();
            Vec3 chest = player.position().add(0, player.getBbHeight() * 0.6, 0);
            java.util.List<Vec3[]> bolts = new java.util.ArrayList<>();
            for (LivingEntity e : sl.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(r), StormAbilities::validTarget)) {
                if (e.distanceTo(player) > r) continue;
                // small shock for anything close, then throw it back about 12 blocks
                if (e.distanceTo(player) <= shock) {
                    e.invulnerableTime = 0;
                    e.hurt(sl.damageSources().lightningBolt(), MBConfig.BELL_SHOCK_DAMAGE.get().floatValue());
                    bolts.add(new Vec3[]{chest, e.position().add(0, e.getBbHeight() * 0.5, 0)});
                }
                Vec3 d = e.position().subtract(player.position()).multiply(1, 0, 1);
                d = d.lengthSqr() < 1e-4 ? player.getLookAngle().multiply(1, 0, 1).normalize() : d.normalize();
                double push = MBConfig.BELL_PUSH.get();
                e.setDeltaMovement(d.x * push, 0.5, d.z * push);
                e.hurtMarked = true;
            }
            if (!bolts.isEmpty()) com.aof.mysticalbees.net.MBNetwork.sendBolts(sl, player.position(), bolts);
            sl.playSound(null, player.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 2.0f, 0.6f);
            sl.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.6f, 1.6f);
            sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1, player.getZ(), 24, r / 3, 0.4, r / 3, 0.15);
            player.getCooldowns().addCooldown(this, MBConfig.BELL_COOLDOWN.get());
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees.thunder_bell").withStyle(ChatFormatting.GRAY));
    }
}
