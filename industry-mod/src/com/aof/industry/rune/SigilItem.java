package com.aof.industry.rune;

import com.aof.industry.machine.MachineBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * A sigil. Sneak-right-click a face of one of our machines to bind it there (the Wisdom Sigil: one of our tanks): its glyph is drawn onto that face in light and stays
 * as a soft glowing mark. Sneak-right-click that face with an empty hand to take it off again, whole. Slots: tiered machines one
 * per tier (base 1 to Moonsilver 4), the others 2.
 */
public class SigilItem extends Item {
    private final SigilType type;
    public SigilItem(SigilType type, Properties p) { super(p); this.type = type; }
    public SigilType type() { return type; }

    @Override public InteractionResult useOn(UseOnContext c) {
        if (c.getPlayer() == null || !c.getPlayer().isShiftKeyDown()) return InteractionResult.PASS;
        Level level = c.getLevel();
        if (level.getBlockEntity(c.getClickedPos()) instanceof com.aof.industry.tank.TankBlockEntity tank) {     // Ch 14: the Wisdom Sigil goes on a tank
            if (level.isClientSide) return InteractionResult.SUCCESS;
            if (type != SigilType.WISDOM) { c.getPlayer().displayClientMessage(Component.translatable("machine.aof_industry.sigil.on_machine"), true); return InteractionResult.FAIL; }
            if (tank.wisdom()) { c.getPlayer().displayClientMessage(Component.translatable("machine.aof_industry.sigil.already"), true); return InteractionResult.FAIL; }
            tank.setWisdom(true);
            if (!c.getPlayer().getAbilities().instabuild) c.getItemInHand().shrink(1);
            level.playSound(null, c.getClickedPos(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.9f, 1.3f);
            level.playSound(null, c.getClickedPos(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.6f, 1.1f);
            return InteractionResult.CONSUME;
        }
        if (!(level.getBlockEntity(c.getClickedPos()) instanceof MachineBlockEntity m)) {
            // Gathering on storage, Plenty on a Mixing Vat, Mending on a Reclaimer (walkthrough, 23 Dec)
            if (level.getBlockEntity(c.getClickedPos()) == null || type == SigilType.KINDLING || type == SigilType.WISDOM) return InteractionResult.PASS;
            if (level.isClientSide) return InteractionResult.SUCCESS;
            var why = SigilMark.bind(type, level, c.getClickedPos(), c.getClickedFace());
            if (why != null) { c.getPlayer().displayClientMessage(why, true); return InteractionResult.FAIL; }
            if (!c.getPlayer().getAbilities().instabuild) c.getItemInHand().shrink(1);
            level.playSound(null, c.getClickedPos(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.9f, 1.3f);
            level.playSound(null, c.getClickedPos(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.6f, 1.1f);
            return InteractionResult.CONSUME;
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;
        var why = m.bindSigil(type, c.getClickedFace());
        if (why != null) { c.getPlayer().displayClientMessage(why, true); return InteractionResult.FAIL; }
        if (!c.getPlayer().getAbilities().instabuild) c.getItemInHand().shrink(1);
        level.playSound(null, c.getClickedPos(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 0.9f, 1.3f);
        level.playSound(null, c.getClickedPos(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.BLOCKS, 0.6f, 1.1f);
        return InteractionResult.CONSUME;
    }

    @Override public void appendHoverText(ItemStack s, @Nullable Level l, List<Component> tip, TooltipFlag f) {
        tip.add(Component.translatable("item.aof_industry." + type.id() + "_sigil.tip").withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("item.aof_industry.sigil.bind").withStyle(ChatFormatting.DARK_GRAY));
    }
}
