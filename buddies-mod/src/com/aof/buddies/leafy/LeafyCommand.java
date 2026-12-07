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
        e.getDispatcher().register(Commands.literal("leafy").requires(src -> src.hasPermission(2))
                .then(Commands.literal("debug").executes(ctx -> {
                    var lvl = ctx.getSource().getLevel();
                    var all = lvl.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(LeafyTravelerEntity.class), x -> true);
                    for (var l : all) ctx.getSource().sendSuccess(() -> Component.literal(l.blockPosition().toShortString() + " " + l.debugState()), false);
                    return all.size();
                }))
                .then(Commands.literal("categories").executes(ctx -> {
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
