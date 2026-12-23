package com.aof.industry.runecore;

import com.aof.industry.ServerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The Scrying Orb (Ch 15, owner approved 23 Dec: magic, "NOT SIFI"; "once its linked, it should work anywhere in the world, and have
 * a dimensional upgrade"). A crystal ball on a brass stand. Sneak-right-click a Rune Core to link it. Right-click to look into it:
 * the Core's Storage and Craft screens open, anywhere in the same dimension; attuned on the Rune Table, from every dimension.
 * Sneak-right-click the air: everything in your main inventory (not the hotbar, armour or offhand) goes to the Core. Worn in a Curios
 * charm slot, a key press opens it. While its screen is open the Core's area stays loaded, so far-off chests still answer.
 */
public class ScryingOrbItem extends Item {
    public ScryingOrbItem(Properties p) { super(p); }

    // ---- the link -------------------------------------------------------------------------------------------------------------
    @Nullable public static GlobalPos link(ItemStack s) {
        CompoundTag t = s.getTag(); if (t == null || !t.contains("Core")) return null;
        CompoundTag c = t.getCompound("Core");
        return GlobalPos.of(ResourceKey.create(Registries.DIMENSION, new ResourceLocation(c.getString("Dim"))), BlockPos.of(c.getLong("Pos")));
    }
    public static boolean attuned(ItemStack s) { return s.hasTag() && s.getTag().getBoolean("Dimensional"); }
    public static void attune(ItemStack s) { s.getOrCreateTag().putBoolean("Dimensional", true); }

    @Override public InteractionResult useOn(UseOnContext c) {
        Player p = c.getPlayer(); Level level = c.getLevel();
        if (p == null || !p.isShiftKeyDown() || !(level.getBlockEntity(c.getClickedPos()) instanceof RuneCoreBlockEntity)) return InteractionResult.PASS;
        if (level.isClientSide) return InteractionResult.SUCCESS;
        CompoundTag core = new CompoundTag();
        core.putString("Dim", level.dimension().location().toString()); core.putLong("Pos", c.getClickedPos().asLong());
        c.getItemInHand().getOrCreateTag().put("Core", core);
        BlockPos at = c.getClickedPos();
        p.displayClientMessage(Component.translatable("item.aof_industry.scrying_orb.linked", at.getX(), at.getY(), at.getZ()), true);
        level.playSound(null, at, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.9f, 1.2f);
        return InteractionResult.CONSUME;
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack s = p.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(s);
        if (p instanceof ServerPlayer sp) { if (p.isShiftKeyDown()) sendInventory(sp, s); else open(sp, s); }
        return InteractionResultHolder.consume(s);
    }

    // ---- looking into it ------------------------------------------------------------------------------------------------------
    /** Finds the linked Core (loading its chunk if it has to) and opens its Storage screen; says why not when it can't. */
    public static void open(ServerPlayer p, ItemStack orb) {
        RuneCoreBlockEntity core = reach(p, orb); if (core == null) return;
        watch(p, core);
        core.open(p);
        p.level().playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.8f, 0.8f);
    }
    /** The everyday use away from home: your main inventory goes to the Core in one go. */
    static void sendInventory(ServerPlayer p, ItemStack orb) {
        RuneCoreBlockEntity core = reach(p, orb); if (core == null) return;
        int sent = send(p.getInventory(), core);
        p.displayClientMessage(sent > 0 ? Component.translatable("item.aof_industry.scrying_orb.sent", sent) : Component.translatable("item.aof_industry.scrying_orb.nothing_sent"), true);
        if (sent > 0) p.level().playSound(null, p.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.4f, 1.6f);
    }
    /** Moves the main inventory (slots 9 to 35; never the hotbar, armour, offhand or an orb) into the Core; returns how many went. */
    public static int send(net.minecraft.world.entity.player.Inventory inv, RuneCoreBlockEntity core) {
        int sent = 0;
        for (int i = 9; i < 36; i++) {
            ItemStack s = inv.getItem(i); if (s.isEmpty() || s.getItem() instanceof ScryingOrbItem) continue;
            ItemStack rest = core.store().insert(s, false);
            sent += s.getCount() - rest.getCount(); inv.setItem(i, rest);
        }
        return sent;
    }
    @Nullable static RuneCoreBlockEntity reach(ServerPlayer p, ItemStack orb) {
        GlobalPos at = link(orb);
        if (at == null) { p.displayClientMessage(Component.translatable("item.aof_industry.scrying_orb.unlinked"), true); return null; }
        if (!at.dimension().equals(p.level().dimension()) && !attuned(orb)) {
            p.displayClientMessage(Component.translatable("item.aof_industry.scrying_orb.other_world"), true); return null;
        }
        ServerLevel level = p.server.getLevel(at.dimension());
        if (level == null) { p.displayClientMessage(Component.translatable("item.aof_industry.scrying_orb.lost"), true); return null; }
        level.getChunk(at.pos().getX() >> 4, at.pos().getZ() >> 4);            // loads it if it isn't
        if (!(level.getBlockEntity(at.pos()) instanceof RuneCoreBlockEntity core)) {
            p.displayClientMessage(Component.translatable("item.aof_industry.scrying_orb.lost"), true); return null;
        }
        if (!core.awake()) { p.displayClientMessage(Component.translatable("item.aof_industry.scrying_orb.asleep"), true); return null; }
        keepLoaded(level, at.pos());
        return core;
    }

    // ---- far away: the Core's area stays loaded while you look --------------------------------------------------------------
    static final TicketType<ChunkPos> TICKET = TicketType.create("aof_industry_scrying", Comparator.comparingLong(ChunkPos::toLong), 100);
    private record Watch(GlobalPos core, long until) {}
    private static final Map<UUID, Watch> WATCHING = new ConcurrentHashMap<>();
    static void keepLoaded(ServerLevel level, BlockPos core) {
        int r = Math.min(8, (ServerConfig.CORE_RANGE.get() + ServerConfig.LANTERN_RANGE.get() * 4) / 16 + 1);
        ChunkPos c = new ChunkPos(core);
        level.getChunkSource().addRegionTicket(TICKET, c, r, c);
    }
    static void watch(ServerPlayer p, RuneCoreBlockEntity core) {
        WATCHING.put(p.getUUID(), new Watch(GlobalPos.of(core.getLevel().dimension(), core.getBlockPos()), p.server.getTickCount() + 60));
    }
    /** Whether this player is looking at this Core through an orb (called while its screen is open, which keeps it so). */
    public static boolean viewing(Player p, BlockPos core) {
        if (!(p instanceof ServerPlayer sp)) return false;
        Watch w = WATCHING.get(p.getUUID());
        if (w == null || !w.core().pos().equals(core) || w.until() < sp.server.getTickCount()) return false;
        WATCHING.put(p.getUUID(), new Watch(w.core(), sp.server.getTickCount() + 60));
        ServerLevel level = sp.server.getLevel(w.core().dimension());
        if (level != null && sp.server.getTickCount() % 20 == 0) keepLoaded(level, core);
        return true;
    }
    /** The Core this player is looking at through an orb, wherever it is; null if none. */
    @Nullable public static RuneCoreBlockEntity viewed(ServerPlayer p, BlockPos core) {
        Watch w = WATCHING.get(p.getUUID()); if (w == null || !w.core().pos().equals(core)) return null;
        ServerLevel level = p.server.getLevel(w.core().dimension());
        return level != null && level.getBlockEntity(core) instanceof RuneCoreBlockEntity c ? c : null;
    }

    /** With Curios, the orb in a charm slot answers the key press (set by compat/CuriosCompat). */
    public static java.util.function.Function<Player, ItemStack> fromCurios = p -> ItemStack.EMPTY;
    /** The key press: the first linked orb in your inventory, or in your charm slot. */
    public static void pressed(ServerPlayer p) {
        for (ItemStack s : p.getInventory().items) if (s.getItem() instanceof ScryingOrbItem) { open(p, s); return; }
        for (ItemStack s : p.getInventory().offhand) if (s.getItem() instanceof ScryingOrbItem) { open(p, s); return; }
        ItemStack worn = fromCurios.apply(p);
        if (!worn.isEmpty()) open(p, worn);
        else p.displayClientMessage(Component.translatable("item.aof_industry.scrying_orb.none"), true);
    }

    @Override public boolean isFoil(ItemStack s) { return false; }
    @Override public void appendHoverText(ItemStack s, @Nullable Level l, List<Component> tip, TooltipFlag f) {
        GlobalPos at = link(s);
        if (at == null) tip.add(Component.translatable("item.aof_industry.scrying_orb.tip_unlinked").withStyle(ChatFormatting.GRAY));
        else tip.add(Component.translatable("item.aof_industry.scrying_orb.tip_linked", at.pos().getX(), at.pos().getY(), at.pos().getZ(),
                at.dimension().location().getPath().replace('_', ' ')).withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable(attuned(s) ? "item.aof_industry.scrying_orb.tip_attuned" : "item.aof_industry.scrying_orb.tip_one_world")
                .withStyle(attuned(s) ? ChatFormatting.DARK_AQUA : ChatFormatting.DARK_GRAY));
        tip.add(Component.translatable("item.aof_industry.scrying_orb.tip_use").withStyle(ChatFormatting.DARK_GRAY));
    }
}
