package com.aof.buddies.classes;

import com.aof.buddies.BuddiesMod;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Choosing, keeping and showing a class: joining, dying, the picker, the badges and the /class command. */
public class ClassEvents {
    /** Players who were already shown the picker this session (so closing it doesn't make it pop up again). */
    private static final Set<UUID> OFFERED = new HashSet<>();
    /** How long after joining the picker first opens: after the welcome title and the Adventure Book. */
    private static final int FIRST_OPEN_TICKS = 20 * 22;

    // ---------------------------------------------------------------- choosing

    static void choose(ServerPlayer p, PlayerClass c) {
        if (c == null) return;
        PlayerClass now = ClassData.get(p);
        if (now == c) return;
        if (now != null) {
            // changing paths costs an Effigy of Fate
            ItemStack tome = findTome(p);
            if (tome.isEmpty()) {
                p.displayClientMessage(Component.literal("You need an Effigy of Fate to change your path.").withStyle(ChatFormatting.RED), true);
                return;
            }
            if (!p.isCreative()) tome.shrink(1);
        }
        ClassData.set(p, c);
        ClassEffects.apply(p);
        p.refreshDisplayName();
        p.refreshTabListName();
        Map<UUID, String> one = new HashMap<>();
        one.put(p.getUUID(), c.id);
        ClassNetwork.toAll(new ClassNetwork.Sync(false, one));
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 0.8f);
        p.level().playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 0.6f, 1.4f);
        p.displayClientMessage(Component.literal("You walk the ").withStyle(ChatFormatting.GRAY)
                .append(badge(c)).append(Component.literal(c.title + "'s Path").withStyle(Style.EMPTY.withColor(c.color).withBold(true))), false);
        p.displayClientMessage(Component.literal("Your signature ability is ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal(c.ability).withStyle(Style.EMPTY.withColor(c.color)))
                .append(Component.literal(". Press ").withStyle(ChatFormatting.GRAY))
                .append(Component.keybind("key.aof_buddies.path_ability").withStyle(ChatFormatting.WHITE))
                .append(Component.literal(" to use it.").withStyle(ChatFormatting.GRAY)), false);
        p.getPersistentData().remove(ClassAbilities.READY);      // a new path starts with its abilities ready
        p.getPersistentData().remove(ClassAbilities.READY2);
        int r = PathRanks.rank(p);
        PathRanks.award(p, "chosen");
        for (int i = 2; i <= r; i++) PathRanks.award(p, "rank_" + i);
        p.displayClientMessage(Component.literal(c.title + " Rank " + PathRanks.NUMERAL[r - 1] + ". ").withStyle(Style.EMPTY.withColor(c.color))
                .append(Component.literal(r >= 2 ? "Sneak and press the key for " + c.ability2 + "." : c.deeds).withStyle(ChatFormatting.GRAY)), false);
        PathRanks.sync(p);
        BuddiesMod.LOG.info("{} chose the {} class", p.getGameProfile().getName(), c.id);
    }

    static ItemStack findTome(Player p) {
        for (ItemStack s : p.getInventory().items) if (s.is(BuddiesMod.EFFIGY_OF_FATE.get())) return s;
        if (p.getOffhandItem().is(BuddiesMod.EFFIGY_OF_FATE.get())) return p.getOffhandItem();
        return ItemStack.EMPTY;
    }

    /** The player's name in their path's colour (above their head, in chat and in the player list). */
    static MutableComponent tint(Component name, PlayerClass c) {
        return name.copy().withStyle(s -> s.withColor(TextColor.fromRgb(c.color)));
    }

    static final ResourceLocation BADGES = new ResourceLocation("aof_buddies", "badges");
    /** The tiny shield before a name: a glyph from our badge font (tools/class_badges.py), U+E000 + the path's order. */
    public static MutableComponent badge(PlayerClass c) {
        return Component.literal(String.valueOf((char) (0xE000 + c.ordinal()))).withStyle(Style.EMPTY.withFont(BADGES).withColor(0xFFFFFF))
                .append(Component.literal(" ").withStyle(Style.EMPTY.withFont(Style.DEFAULT_FONT)));
    }

    // ---------------------------------------------------------------- joining, dying, leaving

    @SubscribeEvent
    public void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        ClassEffects.apply(p);
        // the newcomer learns everyone's class; everyone learns theirs
        Map<UUID, String> all = new HashMap<>();
        for (ServerPlayer o : p.server.getPlayerList().getPlayers()) {
            PlayerClass c = ClassData.get(o);
            all.put(o.getUUID(), c == null ? "" : c.id);
        }
        ClassNetwork.to(p, new ClassNetwork.Sync(true, all));
        PathRanks.sync(p);
        PlayerClass mine = ClassData.get(p);
        Map<UUID, String> one = new HashMap<>();
        one.put(p.getUUID(), mine == null ? "" : mine.id);
        ClassNetwork.toAll(new ClassNetwork.Sync(false, one));
        p.refreshDisplayName();
        p.refreshTabListName();
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent e) { OFFERED.remove(e.getEntity().getUUID()); }

    @SubscribeEvent
    public void onClone(PlayerEvent.Clone e) {
        // persisted data normally survives death; copy it anyway in case another mod gets in the way
        String id = ClassData.persisted(e.getOriginal()).getString(ClassData.KEY);
        if (!id.isEmpty()) ClassData.persisted(e.getEntity()).putString(ClassData.KEY, id);
        var ranks = ClassData.persisted(e.getOriginal()).getCompound(PathRanks.KEY);
        if (!ranks.isEmpty()) ClassData.persisted(e.getEntity()).put(PathRanks.KEY, ranks.copy());
        for (String k : new String[]{ClassAbilities.READY, ClassAbilities.READY2})
            if (e.getOriginal().getPersistentData().contains(k)) e.getEntity().getPersistentData().putLong(k, e.getOriginal().getPersistentData().getLong(k));
    }

    @SubscribeEvent
    public void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) { ClassEffects.apply(p); p.setHealth(p.getMaxHealth()); }
    }

    @SubscribeEvent
    public void onDimension(PlayerEvent.PlayerChangedDimensionEvent e) {
        if (e.getEntity() instanceof ServerPlayer p) ClassEffects.apply(p);
    }

    /** First time in the world with no class: the picker opens once the welcome is over. */
    @SubscribeEvent
    public void onTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.player instanceof ServerPlayer p)) return;
        if (p.tickCount < FIRST_OPEN_TICKS || p.tickCount % 20 != 0 || OFFERED.contains(p.getUUID())) return;
        OFFERED.add(p.getUUID());
        if (ClassData.get(p) == null) ClassNetwork.to(p, new ClassNetwork.Open(true, false));
    }

    // ---------------------------------------------------------------- badges

    @SubscribeEvent
    public void onName(PlayerEvent.NameFormat e) {
        PlayerClass c = ClassData.get(e.getEntity());
        if (c != null) e.setDisplayname(badge(c).append(tint(e.getDisplayname(), c)));
    }

    @SubscribeEvent
    public void onTabName(PlayerEvent.TabListNameFormat e) {
        PlayerClass c = ClassData.get(e.getEntity());
        if (c == null) return;
        Component base = e.getDisplayName() != null ? e.getDisplayName() : e.getEntity().getName();
        e.setDisplayName(badge(c).append(tint(base, c)));
    }

    // ---------------------------------------------------------------- /class

    @SubscribeEvent
    public void onCommands(RegisterCommandsEvent e) {
        com.aof.buddies.mind.mc.CreatureCommand.register(e.getDispatcher());   // /creature inspect | species | species check
        var classIds = Arrays.stream(PlayerClass.values()).map(c -> c.id).toList();
        e.getDispatcher().register(Commands.literal("class")
                .executes(ctx -> { ClassNetwork.to(ctx.getSource().getPlayerOrException(), new ClassNetwork.Open(false, false)); return 1; })
                .then(Commands.literal("set").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.argument("class", StringArgumentType.word())
                                        .suggests((c, b) -> SharedSuggestionProvider.suggest(classIds, b))
                                        .executes(ctx -> {
                                            PlayerClass c = PlayerClass.byId(StringArgumentType.getString(ctx, "class"));
                                            if (c == null) { ctx.getSource().sendFailure(Component.literal("No such class.")); return 0; }
                                            int n = 0;
                                            for (ServerPlayer p : EntityArgument.getPlayers(ctx, "targets")) {
                                                ClassData.persisted(p).remove(ClassData.KEY);    // no tome needed when an operator sets it
                                                choose(p, c); n++;
                                            }
                                            return n;
                                        }))))
                .then(Commands.literal("progress").requires(s -> s.hasPermission(2))  // quest rewards: path rank progress
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.argument("amount", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 5000)).executes(ctx -> {
                                    int amt = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "amount"), n = 0;
                                    for (ServerPlayer p : EntityArgument.getPlayers(ctx, "targets")) {
                                        if (ClassData.get(p) == null) continue;
                                        PathRanks.add(p, amt);
                                        p.displayClientMessage(Component.literal("+" + amt + " path progress").withStyle(Style.EMPTY.withColor(ClassData.get(p).color)), true);
                                        n++;
                                    }
                                    return n;
                                }))))
                .then(Commands.literal("rank").requires(s -> s.hasPermission(2))      // operators: set someone's rank on their current path
                        .then(Commands.argument("targets", EntityArgument.players())
                                .then(Commands.argument("rank", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 5)).executes(ctx -> {
                                    int r = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "rank"), n = 0;
                                    for (ServerPlayer p : EntityArgument.getPlayers(ctx, "targets")) {
                                        PlayerClass c = ClassData.get(p);
                                        if (c == null) continue;
                                        PathRanks.tag(p).putInt(c.id, PathRanks.AT[r - 1]);
                                        PathRanks.sync(p);
                                        n++;
                                    }
                                    int done = n;
                                    ctx.getSource().sendSuccess(() -> Component.literal("Set " + done + " player(s) to Rank " + PathRanks.NUMERAL[r - 1]), true);
                                    return n;
                                }))))
                .then(Commands.literal("reset").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("targets", EntityArgument.players()).executes(ctx -> {
                            int n = 0;
                            for (ServerPlayer p : EntityArgument.getPlayers(ctx, "targets")) {
                                ClassData.persisted(p).remove(ClassData.KEY);
                                ClassEffects.apply(p);
                                p.refreshDisplayName(); p.refreshTabListName();
                                Map<UUID, String> one = new HashMap<>(); one.put(p.getUUID(), "");
                                ClassNetwork.toAll(new ClassNetwork.Sync(false, one));
                                ClassNetwork.to(p, new ClassNetwork.Open(true, false));
                                n++;
                            }
                            return n;
                        }))));
    }

    /** Clickable reminder after the picker is closed without choosing (sent by the client to itself). */
    public static Component reminder() {
        return Component.literal("You haven't chosen a path yet. ").withStyle(ChatFormatting.GRAY)
                .append(Component.literal("[Choose your path]").withStyle(Style.EMPTY.withColor(0xD8B56A).withUnderlined(true)
                        .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/class"))
                        .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Open the class picker")))));
    }
}
