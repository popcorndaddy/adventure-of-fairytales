package com.aof.buddies.classes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.block.CropBlock;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.living.BabyEntitySpawnEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.HashMap;
import java.util.Map;

/**
 * Path ranks I to V. Each path keeps its own progress (switching away and back loses nothing), earned by doing that
 * path's job: Knight melee kills, Ranger bow kills, Mage spells, Farmer harvests and breeding, Miner ores, Rogue hits
 * from behind, Human a little of everything. Bosses count big for every path.
 *   Rank I  the signature ability      Rank II  the second ability (Shift + Path Ability key)
 *   Rank III the signature gets stronger  Rank IV  the path's mastery      Rank V  both abilities' capstone
 */
public final class PathRanks {
    private PathRanks() {}
    static final String KEY = "aof_path_ranks";
    /** Progress needed for ranks II, III, IV and V. */
    public static final int[] AT = {0, 300, 1000, 2500, 5000};
    public static final String[] NUMERAL = {"I", "II", "III", "IV", "V"};
    /** Client side: your own progress per path, from the server. */
    public static final Map<String, Integer> MINE = new HashMap<>();

    public static int rankFor(int xp) { int r = 1; for (int i = 1; i < AT.length; i++) if (xp >= AT[i]) r = i + 1; return r; }

    static CompoundTag tag(Player p) {
        CompoundTag pers = ClassData.persisted(p);
        if (!pers.contains(KEY)) pers.put(KEY, new CompoundTag());
        return pers.getCompound(KEY);
    }
    public static int xp(Player p, PlayerClass c) {
        if (p.level().isClientSide) return MINE.getOrDefault(c.id, 0);
        return tag(p).getInt(c.id);
    }
    /** The rank of the player's current path (1 to 5), 0 with no path. */
    public static int rank(Player p) { PlayerClass c = ClassData.get(p); return c == null ? 0 : rankFor(xp(p, c)); }

    public static void add(ServerPlayer p, int amount) {
        PlayerClass c = ClassData.get(p);
        if (c == null || amount <= 0) return;
        int before = tag(p).getInt(c.id), after = Math.min(AT[4], before + amount);
        if (after == before) return;
        tag(p).putInt(c.id, after);
        int r0 = rankFor(before), r1 = rankFor(after);
        if (r1 > r0) rankUp(p, c, r1);
        sync(p);
    }

    /** Hidden advancements the questbook watches (data/aof_buddies/advancements/path/*.json, no toasts or tabs). */
    public static void award(ServerPlayer p, String id) {
        var adv = p.server.getAdvancements().getAdvancement(new net.minecraft.resources.ResourceLocation("aof_buddies", "path/" + id));
        if (adv != null) p.getAdvancements().award(adv, "done");
    }

    static void rankUp(ServerPlayer p, PlayerClass c, int r) {
        for (int i = 2; i <= r; i++) award(p, "rank_" + i);
        String what = switch (r) {
            case 2 -> "Unlocked " + c.ability2 + " (sneak + Path Ability)";
            case 3 -> c.ability + " is stronger";
            case 4 -> "Mastery: " + c.mastery;
            default -> "Both abilities reach their peak";
        };
        // the player's own game shows a tab sliding in at the side (RankUi); the chat keeps a record
        p.sendSystemMessage(Component.literal(c.title + " Rank " + NUMERAL[r - 1] + ": ").withStyle(st -> st.withColor(c.color))
                .append(Component.literal(what).withStyle(st -> st.withColor(0xBDB4A2))));
        p.playNotifySound(SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.9f, 0.8f);
        p.playNotifySound(SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1f, 1.2f);
    }

    public static void sync(ServerPlayer p) {
        Map<String, Integer> m = new HashMap<>();
        for (PlayerClass c : PlayerClass.values()) m.put(c.id, tag(p).getInt(c.id));
        ClassNetwork.to(p, new ClassNetwork.Ranks(m));
    }

    static boolean boss(LivingEntity e) { return e.getType().is(Tags.EntityTypes.BOSSES) || e.getMaxHealth() >= 150; }

    /** The deeds that earn progress. */
    public static class Deeds {
        @SubscribeEvent
        public void onKill(LivingDeathEvent e) {
            var src = e.getSource();
            LivingEntity dead = e.getEntity();
            ServerPlayer p = src.getEntity() instanceof ServerPlayer sp ? sp : null;
            if (p == null || dead == p) return;
            PlayerClass c = ClassData.get(p);
            if (c == null) return;
            boolean hostile = dead instanceof Enemy;
            if (boss(dead)) { add(p, 250); return; }
            if (!hostile) return;
            boolean arrow = src.getDirectEntity() instanceof AbstractArrow;
            boolean melee = src.getDirectEntity() == p;
            int xp = switch (c) {
                case KNIGHT -> melee ? 10 : 0;
                case RANGER -> arrow ? 10 : 0;
                case MAGE -> !melee && !arrow ? 6 : 0;
                case ROGUE -> melee ? 6 : 0;
                case HUMAN -> 6;
                default -> 2;
            };
            add(p, xp);
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onHit(LivingHurtEvent e) {
            if (e.getSource().getDirectEntity() instanceof ServerPlayer p && ClassData.get(p) == PlayerClass.ROGUE
                    && e.getEntity() instanceof Enemy && ClassEffects.behind(p, e.getEntity())) add(p, 3);
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onBreak(BlockEvent.BreakEvent e) {
            if (e.isCanceled() || !(e.getPlayer() instanceof ServerPlayer p) || p.isCreative()) return;
            PlayerClass c = ClassData.get(p);
            if (c == null) return;
            var st = e.getState();
            if (st.is(Tags.Blocks.ORES)) add(p, c == PlayerClass.MINER ? 3 : c == PlayerClass.HUMAN ? 1 : 0);
            else if (st.getBlock() instanceof CropBlock crop && crop.isMaxAge(st)) add(p, c == PlayerClass.FARMER ? 2 : c == PlayerClass.HUMAN ? 1 : 0);
        }

        @SubscribeEvent
        public void onBreed(BabyEntitySpawnEvent e) {
            if (e.getCausedByPlayer() instanceof ServerPlayer p && ClassData.get(p) == PlayerClass.FARMER) add(p, 5);
        }
    }

    /** Iron's Spells: every spell cast counts for a Mage, and the Mage mastery makes spells cheaper. */
    public static class IronsSpells {
        @SubscribeEvent
        public void onCast(io.redspace.ironsspellbooks.api.events.SpellOnCastEvent e) {
            if (!(e.getEntity() instanceof ServerPlayer p) || ClassData.get(p) != PlayerClass.MAGE) return;
            add(p, 4);
            if (rank(p) >= 4) e.setManaCost(Math.round(e.getManaCost() * 0.9f));
        }
    }
}
