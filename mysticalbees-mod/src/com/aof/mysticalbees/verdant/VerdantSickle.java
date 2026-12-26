package com.aof.mysticalbees.verdant;

import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetWeapon;
import com.aof.mysticalbees.sets.SetWeapons;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/** Verdant Sickle (the design bible's): right-click a crop to harvest and replant every grown crop in the 3x3 patch around
 *  it, Mystical Agriculture's essence crops included. Its hits have a 1 in 3 chance to root (VerdantAbilities). */
public class VerdantSickle extends Item implements SetWeapon {
    public VerdantSickle() { super(new Properties().stacksTo(1).rarity(Rarity.EPIC)); }

    @Override public SetRules.SetId setId() { return SetRules.SetId.VERDANT; }

    @Override public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        if (slot != EquipmentSlot.MAINHAND) return super.getAttributeModifiers(slot, stack);
        ImmutableMultimap.Builder<Attribute, AttributeModifier> b = ImmutableMultimap.builder();
        SetWeapons.base(b, BASE_ATTACK_DAMAGE_UUID, BASE_ATTACK_SPEED_UUID, SetWeapons.SICKLE_DAMAGE, SetWeapons.SICKLE_SPEED);
        return b.build();
    }

    @Override public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (!(level.getBlockState(ctx.getClickedPos()).getBlock() instanceof CropBlock)) return InteractionResult.PASS;
        if (level instanceof ServerLevel sl) {
            int n = harvest(sl, ctx.getClickedPos(), ctx.getPlayer());
            if (n == 0) return InteractionResult.PASS;
            sl.playSound(null, ctx.getClickedPos(), SoundEvents.CROP_BREAK, SoundSource.PLAYERS, 1.0f, 1.0f);
            sl.playSound(null, ctx.getClickedPos(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.6f, 1.6f);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Harvests every fully grown crop in the 3x3 patch and replants it, keeping one seed back for each. Public for the self-test. */
    public static int harvest(ServerLevel level, BlockPos centre, Player by) {
        int n = 0;
        int r = VerdantRules.SICKLE_RADIUS;
        for (BlockPos q : BlockPos.betweenClosed(centre.offset(-r, 0, -r), centre.offset(r, 0, r))) {
            BlockPos pos = q.immutable();
            BlockState st = level.getBlockState(pos);
            if (!(st.getBlock() instanceof CropBlock crop) || !crop.isMaxAge(st)) continue;
            List<ItemStack> drops = Block.getDrops(st, level, pos, null, by, by == null ? ItemStack.EMPTY : by.getMainHandItem());
            ItemStack seed = crop.getCloneItemStack(level, pos, st);
            boolean kept = false;
            for (ItemStack d : drops) {
                if (!kept && !seed.isEmpty() && ItemStack.isSameItem(d, seed)) { d.shrink(1); kept = true; }
                if (!d.isEmpty()) Block.popResource(level, pos, d);
            }
            level.setBlock(pos, crop.getStateForAge(0), Block.UPDATE_ALL);
            level.levelEvent(2001, pos, Block.getId(st));
            n++;
        }
        return n;
    }

    @Override public void appendHoverText(ItemStack st, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.mysticalbees.verdant_sickle").withStyle(ChatFormatting.GREEN));
    }
}
