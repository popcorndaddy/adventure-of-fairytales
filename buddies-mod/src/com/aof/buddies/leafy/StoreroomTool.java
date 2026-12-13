package com.aof.buddies.leafy;

import com.aof.buddies.mind.storage.mc.StorageIndexData;
import com.aof.buddies.mind.storage.mc.StorageAdapters;
import com.aof.buddies.mind.storage.mc.StoreroomData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * What the Traveler's Staff does to storage (owner, 13 Dec). Everything here is shared by every player in the world.
 * <ul>
 *   <li>Sneak-use on a chest (any storage Leafy understands): mark it as storage, or unmark it.</li>
 *   <li>Use on a block: the first corner of a box, then the second; the box joins the room it touches, or starts a new
 *       numbered room. Boxes join into rooms of any shape.</li>
 * </ul>
 * While a player holds the staff, the marked chests and the rooms around them are sent to them to draw as outlines.
 */
@Mod.EventBusSubscriber(modid = com.aof.buddies.BuddiesMod.MODID)
public final class StoreroomTool {
    private StoreroomTool() {}
    static final String CORNER = "AofCorner", CORNER_DIM = "AofCornerDim", ROOM = "AofRoom";

    /** Sneak-use on storage. Returns false if the block isn't storage (then the staff does something else). */
    static boolean toggleMark(ServerLevel level, BlockPos clicked, Player p) {
        if (StorageAdapters.of(level.getBlockEntity(clicked)) == null) return false;
        BlockPos at = StorageIndexData.canonical(level, clicked);
        StoreroomData d = StoreroomData.get(level);
        boolean now = d.rooms().toggleMark(at.asLong());
        d.changed(level);
        level.playSound(null, clicked, SoundEvents.AZALEA_LEAVES_STEP, SoundSource.PLAYERS, 1f, now ? 1.6f : 0.8f);
        if (p != null) p.displayClientMessage(Component.translatable(now ? "message.aof_buddies.storage.marked" : "message.aof_buddies.storage.unmarked")
                .withStyle(now ? ChatFormatting.GREEN : ChatFormatting.GRAY), true);
        if (p instanceof ServerPlayer sp) sendOutlines(sp);
        return true;
    }

    /** Use on a block: a box corner. */
    static void corner(ServerLevel level, BlockPos clicked, Player p, ItemStack staff) {
        var tag = staff.getOrCreateTag();
        String dim = level.dimension().location().toString();
        if (!tag.contains(CORNER) || !dim.equals(tag.getString(CORNER_DIM))) {
            tag.putLong(CORNER, clicked.asLong()); tag.putString(CORNER_DIM, dim);
            level.playSound(null, clicked, SoundEvents.AZALEA_LEAVES_STEP, SoundSource.PLAYERS, 1f, 1.2f);
            if (p != null) p.displayClientMessage(Component.translatable("message.aof_buddies.storage.corner_one"), true);
        } else {
            BlockPos a = BlockPos.of(tag.getLong(CORNER));
            tag.remove(CORNER); tag.remove(CORNER_DIM);
            Integer into = tag.contains(ROOM) ? tag.getInt(ROOM) : null;
            StoreroomData d = StoreroomData.get(level);
            if (into != null && d.rooms().room(into) == null) { into = null; tag.remove(ROOM); }
            int room = d.rooms().addBox(a.getX(), a.getY(), a.getZ(), clicked.getX(), clicked.getY(), clicked.getZ(), into);
            if (room < 0) {
                level.playSound(null, clicked, SoundEvents.AZALEA_LEAVES_STEP, SoundSource.PLAYERS, 1f, 0.6f);
                if (p != null) p.displayClientMessage(Component.translatable("message.aof_buddies.storage.box_refused").withStyle(ChatFormatting.RED), true);
            } else {
                d.changed(level);
                level.playSound(null, clicked, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1f, 1.4f);
                if (p != null) p.displayClientMessage(Component.translatable("message.aof_buddies.storage.box_added", d.rooms().room(room).name())
                        .withStyle(ChatFormatting.GREEN), true);
            }
        }
        if (p instanceof ServerPlayer sp) sendOutlines(sp);
    }

    static boolean holding(Player p) {
        return p.getMainHandItem().getItem() instanceof TravelerStaffItem || p.getOffhandItem().getItem() instanceof TravelerStaffItem;
    }

    /** The marked chests within 48 blocks and the rooms within 64, for the outlines. */
    public static void sendOutlines(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        StoreroomData d = StoreroomData.get(level);
        BlockPos me = p.blockPosition();
        List<Long> marks = new ArrayList<>();
        boolean tidied = false;
        for (long m : new ArrayList<>(d.rooms().marked())) {
            BlockPos mp = BlockPos.of(m);
            if (mp.distSqr(me) >= 48 * 48) continue;
            if (level.getChunkSource().getChunkNow(mp.getX() >> 4, mp.getZ() >> 4) != null) {
                long c = StorageIndexData.canonical(level, mp).asLong();       // both halves of one chest: one mark
                if (c != m) { d.rooms().unmark(m); if (!d.rooms().isMarked(c)) d.rooms().toggleMark(c); tidied = true; m = c; }
            }
            if (!marks.contains(m)) marks.add(m);
        }
        if (tidied) d.changed(level);
        List<StoreroomNet.RoomBox> boxes = new ArrayList<>();
        for (var r : d.rooms().rooms())
            for (var b : r.boxes())
                if (b.x2() >= me.getX() - 64 && b.x1() <= me.getX() + 64 && b.z2() >= me.getZ() - 64 && b.z1() <= me.getZ() + 64)
                    boxes.add(new StoreroomNet.RoomBox(r.id(), r.name(), b.x1(), b.y1(), b.z1(), b.x2(), b.y2(), b.z2()));
        ItemStack staff = p.getMainHandItem().getItem() instanceof TravelerStaffItem ? p.getMainHandItem() : p.getOffhandItem();
        long corner = staff.hasTag() && staff.getTag().contains(CORNER) ? staff.getTag().getLong(CORNER) : Long.MIN_VALUE;
        StoreroomNet.send(p, new StoreroomNet.Outlines(marks, boxes, corner));
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer sp) || sp.tickCount % 20 != 0 || !holding(sp)) return;
        sendOutlines(sp);
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level)) return;
        StoreroomData d = StoreroomData.get(level);
        if (d.rooms().unmark(StorageIndexData.canonical(level, e.getPos()).asLong()) | d.rooms().unmark(e.getPos().asLong())) d.changed(level);
    }
}
