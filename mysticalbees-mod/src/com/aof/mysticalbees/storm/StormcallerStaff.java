package com.aof.mysticalbees.storm;

import com.aof.mysticalbees.sets.Meters;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetWeapon;
import com.aof.mysticalbees.sets.SetWeapons;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/** Stormcaller Staff: right-click spends 50 Charge to throw chain lightning at the mob you look at (or the nearest hostile).
 *  In the main hand it counts as an Iron's Spells lightning staff. */
public class StormcallerStaff extends Item implements SetWeapon {
    public StormcallerStaff() { super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)); }

    @Override public SetRules.SetId setId() { return SetRules.SetId.STORM; }

    @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.MAINHAND) return super.getAttributeModifiers(slot, stack);
        ImmutableMultimap.Builder<Attribute, AttributeModifier> b = ImmutableMultimap.builder();
        SetWeapons.base(b, BASE_ATTACK_DAMAGE_UUID, BASE_ATTACK_SPEED_UUID, SetWeapons.STAFF_DAMAGE, SetWeapons.STAFF_SPEED);
        SetWeapons.staff(b, SetRules.SetId.STORM);
        return b.build();
    }

    /** The mob under the crosshair within reach, else the nearest hostile around the player. */
    static LivingEntity target(Player p, double range) {
        Vec3 eye = p.getEyePosition(), end = eye.add(p.getLookAngle().scale(range));
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(p.level(), p, eye, end, p.getBoundingBox().expandTowards(p.getLookAngle().scale(range)).inflate(1),
                e -> e instanceof LivingEntity le && StormAbilities.validTarget(le));
        if (hit != null && hit.getEntity() instanceof LivingEntity le && p.hasLineOfSight(le)) return le;
        List<LivingEntity> near = p.level().getEntitiesOfClass(LivingEntity.class, new AABB(p.blockPosition()).inflate(range),
                e -> StormAbilities.validTarget(e) && e.distanceToSqr(p) <= range * range && p.hasLineOfSight(e));
        return near.stream().min(Comparator.comparingDouble(e -> e.distanceToSqr(p))).orElse(null);
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack st = p.getItemInHand(hand);
        if (!(level instanceof ServerLevel sl) || !(p instanceof ServerPlayer sp)) return InteractionResultHolder.success(st);
        LivingEntity t = target(p, StormRules.STAFF_RANGE);
        if (t == null || Meters.charge(sp) < StormRules.STAFF_COST) {
            sp.displayClientMessage(Component.translatable(t == null ? "message.mysticalbees.staff_no_target" : "message.mysticalbees.not_enough_charge"), true);
            level.playSound(null, p.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.4f, 1.6f);
            return InteractionResultHolder.fail(st);
        }
        Meters.spendCharge(sp, StormRules.STAFF_COST);
        Vec3 tip = p.getEyePosition().add(p.getLookAngle().scale(0.8)).add(0, 0.3, 0);
        StormAbilities.chain(sl, sp, tip, t, StormRules.HAMMER_CHAIN, StormAbilities.chainDamage() * 1.5f, true);
        p.getCooldowns().addCooldown(this, 20);
        p.swing(hand, true);
        return InteractionResultHolder.consume(st);
    }

    @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> c) {
        c.accept(com.aof.mysticalbees.client.StaffRenderer.stormcaller());
    }

    @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees.stormcaller_staff").withStyle(ChatFormatting.AQUA));
    }
    @Override public boolean isFoil(ItemStack s) { return false; }
}
