package com.aof.buddies.leafy;

import com.aof.buddies.BuddiesMod;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** /leafy categories: writes every item's category to leafy_categories.tsv in the server folder (for checking). */
@Mod.EventBusSubscriber(modid = BuddiesMod.MODID)
public final class LeafyCommand {
    private LeafyCommand() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("leafy")
                .then(Commands.literal("forget")
                        .then(Commands.literal("all").executes(ctx -> {
                            int n = LeafyMemory.get(ctx.getSource().getLevel()).forget(null)
                                    + com.aof.buddies.mind.mc.SortRulesData.get(ctx.getSource().getLevel()).forget(null);
                            ctx.getSource().sendSuccess(() -> Component.translatable("message.aof_buddies.leafy.forgot_all", n), true);
                            return n;
                        }))
                        .then(Commands.argument("item", net.minecraft.commands.arguments.item.ItemArgument.item(e.getBuildContext())).executes(ctx -> {
                            var item = net.minecraft.commands.arguments.item.ItemArgument.getItem(ctx, "item").getItem();
                            String id = String.valueOf(ForgeRegistries.ITEMS.getKey(item));
                            int n = LeafyMemory.get(ctx.getSource().getLevel()).forget(id)
                                    + com.aof.buddies.mind.mc.SortRulesData.get(ctx.getSource().getLevel()).forget(id);
                            ctx.getSource().sendSuccess(() -> Component.translatable("message.aof_buddies.leafy.forgot", new ItemStack(item).getHoverName(), n), true);
                            return n;
                        })))
                .then(Commands.literal("teach").requires(src -> src.hasPermission(2))      // for testing: record a lesson directly
                        .then(Commands.argument("item", net.minecraft.commands.arguments.item.ItemArgument.item(e.getBuildContext()))
                        .then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos()).executes(ctx -> {
                            var item = net.minecraft.commands.arguments.item.ItemArgument.getItem(ctx, "item").getItem();
                            var pos = net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                            var lvl = ctx.getSource().getLevel();
                            String id = String.valueOf(ForgeRegistries.ITEMS.getKey(item));
                            LeafyMemory.get(lvl).learn(id, pos.asLong());          // what new owners' rules start from
                            com.aof.buddies.mind.mc.SortRulesData.get(lvl).teach(lvl, id, Long.toString(pos.asLong()), lvl.getGameTime());
                            ctx.getSource().sendSuccess(() -> Component.literal("taught " + ForgeRegistries.ITEMS.getKey(item) + " -> " + pos.toShortString()), false);
                            return 1;
                        }))))
                .then(Commands.literal("remember").requires(src -> src.hasPermission(2))   // for testing: what showing a crate with the staff does
                        .then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos()).executes(ctx -> {
                            var pos = net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                            int n = TravelerStaffItem.showCrate(ctx.getSource().getLevel(), pos, null, pos, 128);
                            ctx.getSource().sendSuccess(() -> Component.literal(n + " Leafy remember " + pos.toShortString()), false);
                            return n;
                        })))
                .then(Commands.literal("stamp").requires(src -> src.hasPermission(2))      // for testing: what using an inked stamp does
                        .then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                        .then(Commands.argument("face", com.mojang.brigadier.arguments.StringArgumentType.word())
                        .then(Commands.argument("a", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 15))
                        .then(Commands.argument("b", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 15))
                        .then(Commands.argument("colour", com.mojang.brigadier.arguments.StringArgumentType.word())
                        .then(Commands.argument("left", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 64)).executes(ctx -> {
                            var pos = net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                            var face = net.minecraft.core.Direction.byName(com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "face"));
                            var col = net.minecraft.world.item.DyeColor.byName(com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "colour"), net.minecraft.world.item.DyeColor.BLUE);
                            ItemStack st = new ItemStack(com.aof.buddies.stamp.Stamps.STAMP.get());
                            int left = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "left");
                            if (left > 0) com.aof.buddies.stamp.StampItem.setInk(st, col, false, left);
                            boolean ok = face != null && com.aof.buddies.stamp.StampItem.isContainer(ctx.getSource().getLevel(), pos)
                                    && com.aof.buddies.stamp.StampItem.apply(ctx.getSource().getLevel(), pos, face,
                                    com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "a"), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(ctx, "b"), st);
                            ctx.getSource().sendSuccess(() -> Component.literal(ok ? "stamped, left " + com.aof.buddies.stamp.StampItem.left(st) : "the stamp is dry (or not a container)"), false);
                            return ok ? 1 : 0;
                        }))))))))
                .then(Commands.literal("boss").requires(src -> src.hasPermission(2))      // for testing: who each boss near here is after, and Leafy's state
                        .then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos()).executes(ctx -> {
                            var pos = net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                            var lv = ctx.getSource().getLevel();
                            StringBuilder sb = new StringBuilder();
                            for (var m : lv.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(pos).inflate(48),
                                    b -> com.aof.buddies.courier.VillageLetters.counts(b))) {
                                var t = m.getTarget();
                                sb.append("[boss ").append(net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getKey(m.getType()))
                                  .append(" target=").append(t == null ? "none" : !t.getTags().isEmpty() ? String.join(",", t.getTags()) : t.getType().toShortString())
                                  .append(" threat=").append(com.aof.buddies.world.BossThreat.describe(m)).append("] ");
                            }
                            for (var l : lv.getEntitiesOfClass(LeafyTravelerEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(48)))
                                sb.append("[leafy hiding=").append(l.isHiding()).append("] ");
                            String out = sb.toString();
                            ctx.getSource().sendSuccess(() -> Component.literal(out.isEmpty() ? "nothing" : out), false);
                            return 1;
                        })))
                .then(Commands.literal("spawncheck").requires(src -> src.hasPermission(2))   // for testing: the game's own spawn rule, 40 tries
                        .then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                        .then(Commands.argument("reason", com.mojang.brigadier.arguments.StringArgumentType.word()).executes(ctx -> {
                            var pos = net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(ctx, "pos");
                            var reason = net.minecraft.world.entity.MobSpawnType.valueOf(com.mojang.brigadier.arguments.StringArgumentType.getString(ctx, "reason").toUpperCase(java.util.Locale.ROOT));
                            var lv = ctx.getSource().getLevel();
                            int ok = 0;
                            for (int i = 0; i < 40; i++)
                                if (net.minecraft.world.entity.SpawnPlacements.checkSpawnRules(com.aof.buddies.cavedweller.CaveDwellers.CAVE_DWELLER.get(), lv, reason, pos, lv.getRandom())) ok++;
                            int n = ok;
                            ctx.getSource().sendSuccess(() -> Component.literal("cave_dweller allowed " + n + "/40 (" + reason + ")"), false);
                            return 1;
                        }))))
                .then(Commands.literal("stamps").requires(src -> src.hasPermission(2)).executes(ctx -> {
                    StringBuilder sb = new StringBuilder("marks:");
                    com.aof.buddies.stamp.StampStore.get(ctx.getSource().getLevel()).all().forEach((l, m) -> {
                        var b = net.minecraft.core.BlockPos.of(l);
                        sb.append(" [").append(b.getX()).append(',').append(b.getY()).append(',').append(b.getZ()).append(' ').append(m.face().getName())
                          .append(' ').append(m.a()).append(',').append(m.b()).append(' ').append(m.colour().getName()).append(m.glow() ? " glow" : "").append(']');
                    });
                    ctx.getSource().sendSuccess(() -> Component.literal(sb.toString()), false);
                    return 1;
                }))
                .then(Commands.literal("debug").requires(src -> src.hasPermission(2)).executes(ctx -> {
                    var lvl = ctx.getSource().getLevel();
                    var all = lvl.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(LeafyTravelerEntity.class), x -> true);
                    for (var l : all) ctx.getSource().sendSuccess(() -> Component.literal(l.blockPosition().toShortString() + " " + l.debugState()), false);
                    return all.size();
                }))
                .then(Commands.literal("categories").requires(src -> src.hasPermission(2)).executes(ctx -> {
                    List<String> lines = new ArrayList<>();
                    for (var item : ForgeRegistries.ITEMS) {
                        String cat;
                        try { cat = LeafyCategories.category(new ItemStack(item)); }
                        catch (RuntimeException ex) { cat = "error"; }
                        lines.add(ForgeRegistries.ITEMS.getKey(item) + "\t" + cat);
                    }
                    try { Files.write(Path.of("leafy_categories.tsv"), lines); }
                    catch (IOException ex) { ctx.getSource().sendFailure(Component.literal(ex.toString())); return 0; }
                    ctx.getSource().sendSuccess(() -> Component.literal("Wrote " + lines.size() + " items to leafy_categories.tsv"), false);
                    return lines.size();
                })));
    }
}
