package com.aof.industry.client;

import com.aof.industry.music.MusicBoxItem;
import com.aof.industry.music.MusicCylinderItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Plays the Music Boxes: your own from anywhere in the hotbar, other people's when they hold theirs. A song starts again when it ends. */
public final class MusicBoxPlayer {
    private MusicBoxPlayer() {}
    private static final Map<UUID, Song> ON = new HashMap<>();

    private static final class Song extends AbstractTickableSoundInstance {
        final Player who; final MusicCylinderItem what; boolean wanted = true;
        Song(Player who, MusicCylinderItem what) {
            super(what.sound(), SoundSource.RECORDS, SoundInstance.createUnseededRandom()); this.who = who; this.what = what; volume = .05f;
            if (who == Minecraft.getInstance().player) { relative = true; attenuation = Attenuation.NONE; } else move();
        }
        private void move() { x = who.getX(); y = who.getY() + 1; z = who.getZ(); }
        /** In and out softly, so swapping a cylinder doesn't cut the tune off. */
        @Override public void tick() {
            if (who.isRemoved()) { stop(); return; } if (!relative) move();
            float most = relative ? .55f : 1; volume = wanted ? Math.min(most, volume + .06f) : volume - .08f; if (volume <= 0) { volume = 0; stop(); }
        }
        @Override public boolean canStartSilent() { return true; }
    }
    private static MusicCylinderItem song(Player p, boolean me) {
        for (var h : net.minecraft.world.InteractionHand.values()) { MusicCylinderItem c = MusicBoxItem.playing(p.getItemInHand(h)); if (c != null) return c; }
        if (me) for (int i = 0; i < 9; i++) { MusicCylinderItem c = MusicBoxItem.playing(p.getInventory().getItem(i)); if (c != null) return c; }
        return null;
    }
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return; Minecraft mc = Minecraft.getInstance(); if (mc.level == null || mc.player == null) { ON.clear(); return; } if (mc.isPaused()) return;
        for (Player p : mc.level.players()) {
            MusicCylinderItem want = p.isSpectator() && p != mc.player ? null : song(p, p == mc.player); Song now = ON.get(p.getUUID());
            if (now != null && (now.what != want || now.who != p)) { now.wanted = false; ON.remove(p.getUUID()); now = null; }
            if (want != null && (now == null || !mc.getSoundManager().isActive(now) && mc.player.tickCount % 20 == 0)) { Song s = new Song(p, want); ON.put(p.getUUID(), s); mc.getSoundManager().play(s); if (p == mc.player && now == null) mc.gui.setNowPlaying(net.minecraft.network.chat.Component.translatable("music.aof_industry." + want.song)); }
            if (want != null && p == mc.player) mc.getMusicManager().stopPlaying();                       // the game's own music waits
        }
        ON.values().removeIf(s -> { boolean gone = s.who.isRemoved(); if (gone) s.wanted = false; return gone; });
    }
}
