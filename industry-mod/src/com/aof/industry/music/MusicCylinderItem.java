package com.aof.industry.music;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.function.Supplier;

/** A song for the Music Box. */
public class MusicCylinderItem extends Item {
    public final String song; private final Supplier<SoundEvent> sound;
    public MusicCylinderItem(String song, Supplier<SoundEvent> sound, Properties p) { super(p); this.song = song; this.sound = sound; }
    public SoundEvent sound() { return sound.get(); }
    @Override public void appendHoverText(ItemStack s, Level l, List<Component> tip, TooltipFlag f) { tip.add(Component.translatable("music.aof_industry." + song).withStyle(ChatFormatting.GRAY)); }
}
