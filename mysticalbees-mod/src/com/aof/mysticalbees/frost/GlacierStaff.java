package com.aof.mysticalbees.frost;

import com.aof.mysticalbees.sets.Meters;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetWeapon;
import com.aof.mysticalbees.sets.SetWeapons;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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

/** Glacier Staff: right-click, for 30 Frost, raises a wall of ice 3 wide and 2 high where you look. It stops mobs and arrows
 *  for 6 seconds, then cracks and melts; it is never left behind as blocks. In the main hand it counts as an Iron's Spells ice staff. */
public class GlacierStaff extends Item implements SetWeapon {
    public GlacierStaff() { super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)); }

    @Override public SetRules.SetId setId() { return SetRules.SetId.FROST; }

    @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.MAINHAND) return super.getAttributeModifiers(slot, stack);
        ImmutableMultimap.Builder<Attribute, AttributeModifier> b = ImmutableMultimap.builder();
        SetWeapons.base(b, BASE_ATTACK_DAMAGE_UUID, BASE_ATTACK_SPEED_UUID, SetWeapons.STAFF_DAMAGE, SetWeapons.STAFF_SPEED);
        SetWeapons.staff(b, SetRules.SetId.FROST);
        return b.build();
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack st = p.getItemInHand(hand);
        if (level instanceof ServerLevel sl && p instanceof ServerPlayer sp) {
            if (!FrostRules.wallAllowed(Meters.frost(sp))) {
                sp.displayClientMessage(Component.translatable("message.mysticalbees.not_enough_frost_wall"), true);
                return InteractionResultHolder.fail(st);
            }
            Vec3 at = spot(sp);
            Meters.spendFrost(sp, FrostRules.WALL_COST);
            Vec3 look = sp.getLookAngle();
            IceWall.raise(sl, at, Math.abs(look.x) > Math.abs(look.z), sp);
        }
        p.getCooldowns().addCooldown(this, FrostRules.STAFF_COOLDOWN_TICKS);
        p.swing(hand, true);
        return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
    }

    /** The middle of the wall's base: on the block face you look at within 8 blocks, or on the ground 8 blocks ahead. */
    public static Vec3 spot(Player p) {
        Level level = p.level();
        Vec3 eye = p.getEyePosition(), far = eye.add(p.getLookAngle().scale(FrostRules.WALL_REACH));
        BlockHitResult hit = level.clip(new ClipContext(eye, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        BlockPos base;
        if (hit.getType() == HitResult.Type.MISS) base = BlockPos.containing(far);
        else base = hit.getDirection() == Direction.DOWN ? hit.getBlockPos().below(2) : hit.getBlockPos().relative(hit.getDirection());
        for (int i = 0; i < 4 && level.getBlockState(base.below()).getCollisionShape(level, base.below()).isEmpty(); i++) base = base.below();   // settle on the ground
        return new Vec3(base.getX() + 0.5, base.getY(), base.getZ() + 0.5);
    }

    @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> c) {
        c.accept(com.aof.mysticalbees.client.StaffRenderer.glacier());
    }

    @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees.glacier_staff").withStyle(ChatFormatting.AQUA));
    }
    @Override public boolean isFoil(ItemStack s) { return false; }
}
