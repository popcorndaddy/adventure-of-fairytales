package com.aof.buddies.leafy;

import com.aof.buddies.mind.storage.mc.StorageAdapters;
import com.aof.buddies.mind.storage.mc.StorageIndexData;
import com.aof.buddies.mind.storage.mc.StorageMarksData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * The staff and storage (owner, 13 Dec): sneak-use on a chest marks it as storage, or unmarks it. While a player holds
 * the staff, the marked chests near them are sent to their client to draw a thin white outline. Shared by every player.
 */
@Mod.EventBusSubscriber(modid = com.aof.buddies.BuddiesMod.MODID)
public final class StoreroomTool {
    private StoreroomTool() {}

    /** Sneak-use on storage. Returns false if the block isn't storage (then the staff opens the ledger instead). */
    static boolean toggleMark(ServerLevel level, BlockPos clicked, Player p) {
        if (StorageAdapters.of(level.getBlockEntity(clicked)) == null) return false;
        BlockPos at = StorageIndexData.canonical(level, clicked);
        StorageMarksData d = StorageMarksData.get(level);
        boolean now = d.marks().toggleMark(at.asLong());
        d.changed();
        level.playSound(null, clicked, SoundEvents.AZALEA_LEAVES_STEP, SoundSource.PLAYERS, 1f, now ? 1.6f : 0.8f);
        if (p != null) p.displayClientMessage(Component.translatable(now ? "message.aof_buddies.storage.marked" : "message.aof_buddies.storage.unmarked")
                .withStyle(now ? ChatFormatting.GREEN : ChatFormatting.GRAY), true);
        if (p instanceof ServerPlayer sp) sendOutlines(sp);
        return true;
    }

    static boolean holding(Player p) {
        return p.getMainHandItem().getItem() instanceof TravelerStaffItem || p.getOffhandItem().getItem() instanceof TravelerStaffItem;
    }

    /** The marked chests within 48 blocks, for the outlines (one per double chest). */
    public static void sendOutlines(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        StorageMarksData d = StorageMarksData.get(level);
        BlockPos me = p.blockPosition();
        List<Long> marks = new ArrayList<>();
        boolean tidied = false;
        for (long m : new ArrayList<>(d.marks().marked())) {
            BlockPos mp = BlockPos.of(m);
            if (mp.distSqr(me) >= 48 * 48) continue;
            if (level.getChunkSource().getChunkNow(mp.getX() >> 4, mp.getZ() >> 4) != null) {
                long c = StorageIndexData.canonical(level, mp).asLong();       // both halves of one chest: one mark
                if (c != m) { d.marks().unmark(m); if (!d.marks().isMarked(c)) d.marks().toggleMark(c); tidied = true; m = c; }
            }
            if (!marks.contains(m)) marks.add(m);
        }
        if (tidied) d.changed();
        StoreroomNet.send(p, new StoreroomNet.Outlines(marks));
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer sp) || sp.tickCount % 20 != 0 || !holding(sp)) return;
        sendOutlines(sp);
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level)) return;
        StorageMarksData d = StorageMarksData.get(level);
        long c = StorageIndexData.canonical(level, e.getPos()).asLong();
        if (d.marks().isMarked(c) || d.marks().isMarked(e.getPos().asLong())) {
            d.marks().forgetChest(c); d.marks().forgetChest(e.getPos().asLong()); d.changed();
        }
    }
}
