package com.aof.mysticalbees.verdant;

import com.aof.mysticalbees.sets.Meters;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetWeapon;
import com.aof.mysticalbees.sets.SetWeapons;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Rootwood Staff: right-click, for 40 Bloom, plants a Grove where you look for 8 seconds. Players inside are healed and hostile
 *  mobs that walk in are rooted. In the main hand it counts as an Iron's Spells nature staff. */
public class RootwoodStaff extends Item implements SetWeapon {
    public RootwoodStaff() { super(new Properties().stacksTo(1).rarity(Rarity.EPIC)); }

    @Override public SetRules.SetId setId() { return SetRules.SetId.VERDANT; }

    @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.MAINHAND) return super.getAttributeModifiers(slot, stack);
        ImmutableMultimap.Builder<Attribute, AttributeModifier> b = ImmutableMultimap.builder();
        SetWeapons.base(b, BASE_ATTACK_DAMAGE_UUID, BASE_ATTACK_SPEED_UUID, SetWeapons.STAFF_DAMAGE, SetWeapons.STAFF_SPEED);
        SetWeapons.staff(b, SetRules.SetId.VERDANT);
        return b.build();
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack st = p.getItemInHand(hand);
        if (level instanceof ServerLevel sl && p instanceof ServerPlayer sp) {
            if (!VerdantRules.groveAllowed(Meters.bloom(sp))) {
                sp.displayClientMessage(Component.translatable("message.mysticalbees.not_enough_bloom_grove"), true);
                return InteractionResultHolder.fail(st);
            }
            Meters.spendBloom(sp, VerdantRules.GROVE_COST);
            BloomGrove.plant(sl, spot(sp), sp);
        }
        p.getCooldowns().addCooldown(this, VerdantRules.STAFF_COOLDOWN_TICKS);
        p.swing(hand, true);
        return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
    }

    /** On the block you look at within 10 blocks, or at your feet. */
    public static Vec3 spot(Player p) {
        Vec3 eye = p.getEyePosition();
        BlockHitResult hit = p.level().clip(new ClipContext(eye, eye.add(p.getLookAngle().scale(VerdantRules.GROVE_REACH)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        if (hit.getType() == HitResult.Type.MISS) return p.position();
        BlockPos b = hit.getBlockPos().relative(hit.getDirection());
        return new Vec3(b.getX() + 0.5, b.getY(), b.getZ() + 0.5);
    }

    @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> c) {
        c.accept(com.aof.mysticalbees.client.StaffRenderer.rootwood());
    }

    @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees.rootwood_staff").withStyle(ChatFormatting.GREEN));
    }
}
