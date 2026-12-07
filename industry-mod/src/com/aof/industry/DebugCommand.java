package com.aof.industry;

import com.aof.industry.press.PressingRecipe;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * /aofi: op-only checks used by the bench server (and handy in game):
 *   count <chunkRadius>                 ore blocks around you by height band, ours beside vanilla gold
 *   press <die|none> <[n*]item> ...      which pressing recipe matches, and its result
 *   burn <item>                          furnace burn time in ticks
 *   loot <block> <plain|fortune|silk> <trials>   average drops from mining with an iron pickaxe
 */
public final class DebugCommand {
    private DebugCommand() {}

    public static void register(RegisterCommandsEvent e) {
        CommandDispatcher<CommandSourceStack> d = e.getDispatcher();
        d.register(Commands.literal("aofi").requires(s -> s.hasPermission(2))
            .then(Commands.literal("count").then(Commands.argument("radius", IntegerArgumentType.integer(0, 8)).executes(c -> count(c.getSource(), IntegerArgumentType.getInteger(c, "radius")))))
            .then(Commands.literal("press").then(Commands.argument("spec", StringArgumentType.greedyString()).executes(c -> press(c.getSource(), StringArgumentType.getString(c, "spec")))))
            .then(Commands.literal("burn").then(Commands.argument("item", StringArgumentType.greedyString()).executes(c -> burn(c.getSource(), StringArgumentType.getString(c, "item")))))
            .then(Commands.literal("loot").then(Commands.argument("spec", StringArgumentType.greedyString()).executes(c -> loot(c.getSource(), StringArgumentType.getString(c, "spec"))))));
    }

    private static void say(CommandSourceStack s, String msg) { s.sendSuccess(() -> Component.literal(msg), false); }

    private static Item item(String id) {
        ResourceLocation rl = id.contains(":") ? new ResourceLocation(id) : new ResourceLocation(Industry.MODID, id);
        Item it = ForgeRegistries.ITEMS.getValue(rl);
        if (it == null || it == Items.AIR) throw new IllegalArgumentException("unknown item " + id);
        return it;
    }

    private static int count(CommandSourceStack s, int radius) {
        ServerLevel level = s.getLevel();
        BlockPos at = BlockPos.containing(s.getPosition());
        int cx0 = at.getX() >> 4, cz0 = at.getZ() >> 4;
        Map<Block, int[]> bands = new LinkedHashMap<>();   // bands: <-32, -32..-1, 0..31, 32..79, 80+
        for (Block b : List.of(Registry.EMBERSTONE_ORE.get(), Registry.DEEPSLATE_EMBERSTONE_ORE.get(), Registry.MOONSILVER_ORE.get(), Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE))
            bands.put(b, new int[5]);
        int chunks = 0;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int cx = cx0 - radius; cx <= cx0 + radius; cx++)
            for (int cz = cz0 - radius; cz <= cz0 + radius; cz++) {
                ChunkAccess ch = level.getChunk(cx, cz);
                chunks++;
                for (int y = level.getMinBuildHeight(); y < level.getMaxBuildHeight(); y++)
                    for (int x = 0; x < 16; x++)
                        for (int z = 0; z < 16; z++) {
                            BlockState st = ch.getBlockState(p.set((cx << 4) + x, y, (cz << 4) + z));
                            int[] b = bands.get(st.getBlock());
                            if (b != null) b[y < -32 ? 0 : y < 0 ? 1 : y < 32 ? 2 : y < 80 ? 3 : 4]++;
                        }
            }
        StringBuilder out = new StringBuilder("chunks=" + chunks);
        for (Map.Entry<Block, int[]> en : bands.entrySet()) {
            int[] b = en.getValue();
            out.append(" | ").append(ForgeRegistries.BLOCKS.getKey(en.getKey()).getPath())
               .append(" total=").append(b[0] + b[1] + b[2] + b[3] + b[4])
               .append(" [<-32:").append(b[0]).append(" -32..-1:").append(b[1]).append(" 0..31:").append(b[2]).append(" 32..79:").append(b[3]).append(" 80+:").append(b[4]).append("]");
        }
        say(s, out.toString());
        return 1;
    }

    private static int press(CommandSourceStack s, String spec) {
        String[] t = spec.trim().split("\\s+");
        ItemStack die = t[0].equals("none") ? ItemStack.EMPTY : new ItemStack(item(t[0]));
        List<ItemStack> in = new ArrayList<>();
        for (int i = 1; i < t.length; i++) {
            String tok = t[i]; int n = 1;
            int star = tok.indexOf('*');
            if (star > 0) { n = Integer.parseInt(tok.substring(0, star)); tok = tok.substring(star + 1); }
            in.add(new ItemStack(item(tok), n));
        }
        List<PressingRecipe> hits = new ArrayList<>();
        for (PressingRecipe r : s.getLevel().getRecipeManager().getAllRecipesFor(Registry.PRESSING.get()))
            if (r.matches(in, die)) hits.add(r);
        if (hits.isEmpty()) say(s, "press " + spec + " -> no match");
        for (PressingRecipe r : hits)
            say(s, "press " + spec + " -> " + r.getId() + " = " + r.result().getCount() + "x " + ForgeRegistries.ITEMS.getKey(r.result().getItem()) + " in " + r.time() + "t");
        return hits.size();
    }

    private static int burn(CommandSourceStack s, String id) {
        int t = ForgeHooks.getBurnTime(new ItemStack(item(id.trim())), RecipeType.SMELTING);
        say(s, "burn " + id.trim() + " = " + t);
        return 1;
    }

    private static int loot(CommandSourceStack s, String spec) {
        String[] t = spec.trim().split("\\s+");
        ResourceLocation rl = t[0].contains(":") ? new ResourceLocation(t[0]) : new ResourceLocation(Industry.MODID, t[0]);
        Block block = ForgeRegistries.BLOCKS.getValue(rl);
        String mode = t.length > 1 ? t[1] : "plain";
        int trials = t.length > 2 ? Integer.parseInt(t[2]) : 1000;
        ItemStack tool = new ItemStack(Items.IRON_PICKAXE);
        if (mode.equals("fortune")) tool.enchant(Enchantments.BLOCK_FORTUNE, 3);
        if (mode.equals("silk")) tool.enchant(Enchantments.SILK_TOUCH, 1);
        ServerLevel level = s.getLevel();
        BlockPos pos = BlockPos.containing(s.getPosition());
        Map<String, Integer> totals = new LinkedHashMap<>();
        for (int i = 0; i < trials; i++)
            for (ItemStack d : Block.getDrops(block.defaultBlockState(), level, pos, null, null, tool))
                totals.merge(ForgeRegistries.ITEMS.getKey(d.getItem()).toString(), d.getCount(), Integer::sum);
        StringBuilder out = new StringBuilder("loot " + rl + " " + mode + " x" + trials + ":");
        totals.forEach((k, v) -> out.append(" ").append(k).append(" avg=").append(String.format("%.2f", v / (double) trials)));
        if (totals.isEmpty()) out.append(" nothing");
        say(s, out.toString());
        return 1;
    }
}
