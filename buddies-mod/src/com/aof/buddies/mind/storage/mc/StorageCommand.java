package com.aof.buddies.mind.storage.mc;

import com.aof.buddies.mind.storage.StorageRecord;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/** Inspecting the Storage Index (for testing; players get the ledger screen). Needs cheats. */
@Mod.EventBusSubscriber(modid = com.aof.buddies.BuddiesMod.MODID)
public final class StorageCommand {
    /** "category building", "shape minecraft:logs", "item minecraft:iron_bars", or "none". */
    static com.aof.buddies.mind.storage.Storerooms.Purpose parsePurpose(String s) {
        String[] w = s.strip().split("\\s+", 2);
        if (w.length < 2) return null;
        return switch (w[0]) {
            case "category" -> com.aof.buddies.mind.storage.Storerooms.Purpose.category(w[1]);
            case "shape" -> com.aof.buddies.mind.storage.Storerooms.Purpose.shape(w[1]);
            case "item" -> com.aof.buddies.mind.storage.Storerooms.Purpose.item(w[1]);
            default -> null;
        };
    }
    private StorageCommand() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("storage").requires(s -> s.hasPermission(2))
                .then(Commands.literal("stats").executes(ctx -> {
                    var d = StorageIndexData.get(ctx.getSource().getLevel());
                    long ok = d.registry().all().stream().filter(r -> r.access() == com.aof.buddies.mind.storage.Access.OK).count();
                    ctx.getSource().sendSuccess(() -> Component.literal(d.registry().size() + " containers known, " + ok + " accessible; "
                            + StorageIndexData.reconciled + " re-checked in the background; "
                            + com.aof.buddies.leafy.OrganizeChestsGoal.visits + " containers opened by Leafies"), false);
                    return d.registry().size();
                }))
                .then(Commands.literal("at").then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(ctx -> {
                    var level = ctx.getSource().getLevel();
                    var p = StorageIndexData.canonical(level, BlockPosArgument.getLoadedBlockPos(ctx, "pos"));
                    StorageRecord r = StorageIndexData.get(level).registry().at(level.dimension().location().toString(), p.asLong());
                    long now = level.getGameTime();
                    ctx.getSource().sendSuccess(() -> Component.literal(r == null ? "not in the index"
                            : r.id().block() + " gen " + r.id().generation() + " " + r.access() + " " + r.freshness(now) + " free " + r.freeSlots() + "/" + r.totalSlots() + " " + r.contents()), false);
                    return r == null ? 0 : 1;
                })))
                .then(Commands.literal("tx").executes(ctx -> {
                    var log = StorageIndexData.get(ctx.getSource().getLevel()).transfers;
                    StringBuilder b = new StringBuilder(log.recent().size() + " recent transfers, " + log.failures().size() + " failed");
                    for (var t : log.failures().subList(0, Math.min(5, log.failures().size())))
                        b.append("\nFAILED ").append(t.item()).append(": ").append(t.why());
                    for (var t : log.recent().subList(0, Math.min(5, log.recent().size())))
                        b.append("\n").append(t.who()).append(" moved ").append(t.left()).append(" ").append(t.item()).append(t.ok() ? "" : " (" + t.why() + ")");
                    ctx.getSource().sendSuccess(() -> Component.literal(b.toString()), false);
                    return log.failures().size();
                }))
                .then(Commands.literal("why").then(Commands.argument("item", net.minecraft.commands.arguments.item.ItemArgument.item(e.getBuildContext())).executes(ctx -> {
                    var src = ctx.getSource();
                    var stack = net.minecraft.commands.arguments.item.ItemArgument.getItem(ctx, "item").createItemStack(1, false);
                    var leafies = com.aof.buddies.leafy.LeafyTravelerEntity.near(src.getLevel(), new net.minecraft.world.phys.AABB(net.minecraft.core.BlockPos.containing(src.getPosition())).inflate(48));
                    var l = leafies.stream().min(java.util.Comparator.comparingDouble(x -> x.distanceToSqr(src.getPosition()))).orElse(null);
                    String why = l == null ? "no Leafy nearby" : l.explainPlacement(stack);
                    src.sendSuccess(() -> Component.literal(why), false);
                    return l == null ? 0 : 1;
                })))
                .then(Commands.literal("mark").then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(ctx -> {
                    var level = ctx.getSource().getLevel();
                    var p = StorageIndexData.canonical(level, BlockPosArgument.getLoadedBlockPos(ctx, "pos"));
                    var d = StoreroomData.get(level);
                    boolean now = d.rooms().toggleMark(p.asLong()); d.changed(level);
                    ctx.getSource().sendSuccess(() -> Component.literal(now ? "marked " + p.toShortString() : "unmarked " + p.toShortString()), false);
                    return now ? 1 : 0;
                })))
                .then(Commands.literal("room").then(Commands.argument("from", BlockPosArgument.blockPos()).then(Commands.argument("to", BlockPosArgument.blockPos()).executes(ctx -> {
                    var level = ctx.getSource().getLevel();
                    var a = BlockPosArgument.getBlockPos(ctx, "from"); var b = BlockPosArgument.getBlockPos(ctx, "to");
                    var d = StoreroomData.get(level);
                    int r = d.rooms().addBox(a.getX(), a.getY(), a.getZ(), b.getX(), b.getY(), b.getZ(), null);
                    if (r > 0) d.changed(level);
                    ctx.getSource().sendSuccess(() -> Component.literal(r > 0 ? "added to " + d.rooms().room(r).name() : "refused"), false);
                    return Math.max(r, 0);
                }))))
                .then(Commands.literal("rooms").then(Commands.literal("clear").executes(ctx -> {
                    var level = ctx.getSource().getLevel();
                    var d = StoreroomData.get(level);
                    int n = d.rooms().rooms().size();
                    for (var r : new java.util.ArrayList<>(d.rooms().rooms())) d.rooms().removeRoom(r.id());
                    for (long m : new java.util.ArrayList<>(d.rooms().marked())) d.rooms().unmark(m);
                    d.changed(level);
                    ctx.getSource().sendSuccess(() -> Component.literal("removed " + n + " storerooms and every mark"), true);
                    return n;
                })).executes(ctx -> {
                    var d = StoreroomData.get(ctx.getSource().getLevel());
                    StringBuilder sb = new StringBuilder(d.rooms().rooms().size() + " storerooms, " + d.rooms().marked().size() + " marked chests");
                    for (var r : d.rooms().rooms()) sb.append("; ").append(r.name()).append(" (").append(r.boxes().size()).append(" boxes)");
                    ctx.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
                    return d.rooms().rooms().size();
                }))
                .then(Commands.literal("lessons").then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(ctx -> {
                    var level = ctx.getSource().getLevel();
                    long p = BlockPosArgument.getBlockPos(ctx, "pos").asLong();
                    String scope = StoreroomData.get(level).scopeAt(p);
                    var rules = com.aof.buddies.mind.mc.SortRulesData.get(level).rulesAt(level, p);
                    StringBuilder sb = new StringBuilder("here: " + scope + "; " + rules.size() + " lessons apply");
                    for (var r : rules.all()) sb.append("; ").append(r.key()).append(" -> ").append(net.minecraft.core.BlockPos.of(Long.parseLong(r.dest())).toShortString());
                    ctx.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
                    return rules.size();
                })))
                .then(Commands.literal("purpose").then(Commands.argument("pos", BlockPosArgument.blockPos())
                        .then(Commands.argument("what", com.mojang.brigadier.arguments.StringArgumentType.greedyString()).executes(ctx -> {
                    var level = ctx.getSource().getLevel();
                    var pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                    String msg = LedgerActions.chestPurpose(level, pos, parsePurpose(com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "what")));
                    ctx.getSource().sendSuccess(() -> Component.literal(msg == null ? "refused" : msg), false);
                    return msg == null ? 0 : 1;
                }))))
                .then(Commands.literal("roompurpose").then(Commands.argument("pos", BlockPosArgument.blockPos())
                        .then(Commands.argument("what", com.mojang.brigadier.arguments.StringArgumentType.greedyString()).executes(ctx -> {
                    var level = ctx.getSource().getLevel();
                    var pos = BlockPosArgument.getBlockPos(ctx, "pos");
                    Integer room = StoreroomData.get(level).rooms().roomAt(pos.getX(), pos.getY(), pos.getZ());
                    String msg = room == null ? null : LedgerActions.roomPurpose(level, room, parsePurpose(com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "what")));
                    ctx.getSource().sendSuccess(() -> Component.literal(msg == null ? "refused" : msg), false);
                    return msg == null ? 0 : 1;
                }))))
                .then(Commands.literal("overflow").then(Commands.argument("pos", BlockPosArgument.blockPos()).executes(ctx -> {
                    var level = ctx.getSource().getLevel();
                    var pos = BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                    Integer room = StoreroomData.get(level).rooms().roomAt(pos.getX(), pos.getY(), pos.getZ());
                    String msg = room == null ? null : LedgerActions.overflow(level, room, pos);
                    ctx.getSource().sendSuccess(() -> Component.literal(msg == null ? "refused (not in a room)" : msg), false);
                    return msg == null ? 0 : 1;
                })))
                .then(Commands.literal("ledger").executes(ctx -> {
                    var v = com.aof.buddies.leafy.ledger.LedgerServer.view(ctx.getSource().getLevel(), net.minecraft.world.item.ItemStack.EMPTY, net.minecraft.world.item.ItemStack.EMPTY);
                    StringBuilder sb = new StringBuilder(v.rooms.size() + " rooms");
                    for (var r : v.rooms) sb.append(" | ").append(r.name()).append(": for ").append(r.purpose()).append(", overflow ").append(r.overflow())
                            .append(", network ").append(r.network()).append(", ").append(r.chests()).append(" chests, ").append(r.boxes().size()).append(" boxes");
                    for (var c : v.chests) sb.append(" | chest ").append(c.name()).append(" [").append(c.room()).append("] ").append(c.what()).append(" tone ").append(c.tone());
                    for (var l : v.lessons) sb.append(" | lesson ").append(l.scope()).append(" ").append(l.what()).append(" ").append(l.to()).append(" (").append(l.why()).append(")");
                    ctx.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
                    return v.rooms.size();
                }))
                .then(Commands.literal("reservations").executes(ctx -> {
                    var level = ctx.getSource().getLevel();
                    var d = StorageIndexData.get(level);
                    var lines = d.reservations().describe(level.getGameTime());
                    String open = d.transfers.open().size() + " deliveries under way";
                    ctx.getSource().sendSuccess(() -> Component.literal(lines.size() + " reservations, " + open + (lines.isEmpty() ? "" : "\n" + String.join("\n", lines.subList(0, Math.min(10, lines.size()))))), false);
                    return lines.size();
                }))
                .then(Commands.literal("find").then(Commands.argument("item", net.minecraft.commands.arguments.item.ItemArgument.item(e.getBuildContext())).executes(ctx -> {
                    var level = ctx.getSource().getLevel();
                    String id = String.valueOf(ForgeRegistries.ITEMS.getKey(net.minecraft.commands.arguments.item.ItemArgument.getItem(ctx, "item").getItem()));
                    var found = StorageIndexData.get(level).find(level, id);
                    StringBuilder b = new StringBuilder(found.size() + " containers hold " + id + ":");
                    for (StorageRecord r : found.subList(0, Math.min(8, found.size())))
                        b.append(" [").append(net.minecraft.core.BlockPos.of(r.id().pos()).toShortString()).append(" x").append(r.count(id)).append(r.verified() ? "" : " unverified").append("]");
                    ctx.getSource().sendSuccess(() -> Component.literal(b.toString()), false);
                    return found.size();
                }))));
    }
}
