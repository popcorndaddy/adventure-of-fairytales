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
    private StorageCommand() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("storage").requires(s -> s.hasPermission(2))
                .then(Commands.literal("stats").executes(ctx -> {
                    var d = StorageIndexData.get(ctx.getSource().getLevel());
                    long ok = d.registry().all().stream().filter(r -> r.access() == com.aof.buddies.mind.storage.Access.OK).count();
                    ctx.getSource().sendSuccess(() -> Component.literal(d.registry().size() + " containers known, " + ok + " accessible"), false);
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
