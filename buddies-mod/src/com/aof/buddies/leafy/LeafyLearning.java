package com.aof.buddies.leafy;

import com.aof.buddies.BuddiesMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.IItemHandler;

import java.util.*;

/**
 * Watches a player's chest and crate visits and turns the two deliberate moves into lessons (see CarryTracker):
 * a snapshot of the storage is taken when they open it and compared when they close it.
 */
@Mod.EventBusSubscriber(modid = BuddiesMod.MODID)
public final class LeafyLearning {
    private LeafyLearning() {}

    /** leafy: what Leafies moved in (+) or out (-) of this storage while the player had it open. Those changes are
     *  his, not the player's, so they never become lessons. */
    private record Visit(ServerLevel level, BlockPos pos, boolean crate, Map<String, Integer> before, Map<String, ItemStack> samples,
                         Map<String, Integer> leafy) {}
    private static final Map<UUID, Visit> OPEN = new HashMap<>();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onOpen(PlayerInteractEvent.RightClickBlock e) {
        if (!(e.getEntity() instanceof ServerPlayer sp) || !(e.getLevel() instanceof ServerLevel level) || e.isCanceled()) return;
        BlockEntity be = level.getBlockEntity(e.getPos());
        if (be == null || !OrganizeChestsGoal.isStorage(be) || OrganizeChestsGoal.isLoot(be)) return;
        if (com.aof.buddies.stamp.StampStore.isStamped(level, e.getPos())) return;   // stamped: he doesn't watch or learn
        boolean crate = CrateFaces.isCrate(be);
        IItemHandler h = handlerFor(be);
        if (h == null) return;
        Map<String, ItemStack> samples = new HashMap<>();
        OPEN.put(sp.getUUID(), new Visit(level, e.getPos().immutable(), crate, count(h, samples), samples, new HashMap<>()));
    }

    /** A Leafy moved {@code delta} of {@code key} into (+) or out of (-) the storage at pos. */
    public static void leafyMoved(ServerLevel level, long pos, String key, int delta) {
        if (OPEN.isEmpty() || delta == 0) return;
        for (Visit v : OPEN.values())
            if (v.level == level && v.pos.asLong() == pos) v.leafy.merge(key, delta, Integer::sum);
    }

    /** The player's own change of one kind of item: the difference, less what Leafies moved meanwhile. */
    private static int playerChange(Visit v, Map<String, Integer> after, String k) {
        return after.getOrDefault(k, 0) - v.before.getOrDefault(k, 0) - v.leafy.getOrDefault(k, 0);
    }

    @SubscribeEvent
    public static void onClose(PlayerContainerEvent.Close e) {
        if (!(e.getEntity() instanceof ServerPlayer sp)) return;
        Visit v = OPEN.remove(sp.getUUID());
        if (v == null) return;
        com.aof.buddies.mind.storage.mc.StorageIndexData.changed(v.level, v.pos);     // whatever they did, re-read it next survey
        BlockEntity be = v.level.getBlockEntity(v.pos);
        IItemHandler h = be == null ? null : handlerFor(be);
        if (h == null) return;
        Map<String, ItemStack> samples = new HashMap<>(v.samples);
        Map<String, Integer> after = count(h, samples);
        CarryTracker t = LeafyMemory.tracker(v.level);
        long now = v.level.getGameTime(), pos = v.pos.asLong();
        Set<String> keys = new HashSet<>(v.before.keySet());
        keys.addAll(after.keySet());
        for (String k : keys) {                                   // what left first, then what arrived
            int d = playerChange(v, after, k);
            if (d >= 0) continue;
            if (v.crate) t.tookFromUnsure(sp.getUUID(), k, pos, now);
            else t.tookFromChest(sp.getUUID(), k, pos, now);
        }
        if (v.crate) return;                                      // putting things into the crate is just dumping
        for (String k : keys) {
            int d = playerChange(v, after, k);
            if (d <= 0) continue;
            CarryTracker.Source src = t.putIntoChest(sp.getUUID(), k, pos, now);
            if (src == null) continue;
            LeafyMemory.get(v.level).learn(k, pos);
            ItemStack s = samples.get(k);
            if (s != null && LeafyPlacer.ENABLED)                 // the new sorting engine learns from the same move
                LeafyPlacer.learn(v.level, sp.getUUID(), s, pos, src == CarryTracker.Source.LEAFY_PLACED
                        ? com.aof.buddies.mind.sort.SortRules.Seen.PLAYER_MOVED_LEAFYS : com.aof.buddies.mind.sort.SortRules.Seen.PLAYER_PUT_UNKNOWN);
            if (src == CarryTracker.Source.LEAFY_PLACED)                 // he notices being corrected
                for (LeafyTravelerEntity l : LeafyTravelerEntity.near(v.level, new net.minecraft.world.phys.AABB(v.pos).inflate(32, 10, 32)))
                    LeafyMind.event(l, com.aof.buddies.mind.Event.Kind.CORRECTED, sp.getUUID(), k);
            sp.displayClientMessage(Component.translatable("message.aof_buddies.leafy.learned", s == null ? k : s.getHoverName()), true);
        }
    }

    /** The storage's items as Leafy sees them; for a crate, only the unsure row. */
    private static IItemHandler handlerFor(BlockEntity be) {
        if (CrateFaces.isCrate(be)) return CrateFaces.unsure(be);
        return be.getCapability(ForgeCapabilities.ITEM_HANDLER, null).orElse(null);
    }

    private static Map<String, Integer> count(IItemHandler h, Map<String, ItemStack> samples) {
        Map<String, Integer> m = new HashMap<>();
        for (int i = 0; i < h.getSlots(); i++) {
            ItemStack s = h.getStackInSlot(i);
            if (s.isEmpty()) continue;
            String k = OrganizeChestsGoal.key(s);
            m.merge(k, s.getCount(), Integer::sum);
            samples.putIfAbsent(k, s.copyWithCount(1));
        }
        return m;
    }
}
