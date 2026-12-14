package com.aof.industry;

import com.aof.industry.machine.Upgrade;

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
            .then(Commands.literal("anim").then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                .executes(c -> anim(c.getSource(), net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(c, "pos")))))
            .then(Commands.literal("machine").then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                .executes(c -> {
                    var at = net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(c, "pos");
                    if (!(c.getSource().getLevel().getBlockEntity(at) instanceof com.aof.industry.machine.MachineBlockEntity m)) {
                        c.getSource().sendFailure(net.minecraft.network.chat.Component.literal("not a machine")); return 0; }
                    String line = String.format(java.util.Locale.ROOT, "made %d, seasoning %d, speed %.2f", m.made(), m.seasoning(), m.workRate() / Upgrade.workRate(m.upgrades(Upgrade.SPEED)));
                    c.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal(line), false); return 1; })))
            .then(Commands.literal("setting").then(Commands.literal("seasoning").then(Commands.argument("on", com.mojang.brigadier.arguments.BoolArgumentType.bool())
                .executes(c -> { boolean on = com.mojang.brigadier.arguments.BoolArgumentType.getBool(c, "on");
                    ServerConfig.SEASONING.set(on);
                    c.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("seasoning = " + on), true); return 1; }))))
            .then(Commands.literal("setting").then(Commands.literal("crateFeeding").then(Commands.argument("on", com.mojang.brigadier.arguments.BoolArgumentType.bool())
                .executes(c -> { boolean on = com.mojang.brigadier.arguments.BoolArgumentType.getBool(c, "on");
                    ServerConfig.CRATE_FEEDING.set(on);
                    c.getSource().sendSuccess(() -> net.minecraft.network.chat.Component.literal("crateFeeding = " + on), true); return 1; }))))
            .then(Commands.literal("count").then(Commands.argument("radius", IntegerArgumentType.integer(0, 8)).executes(c -> count(c.getSource(), IntegerArgumentType.getInteger(c, "radius")))))
            .then(Commands.literal("press").then(Commands.argument("spec", StringArgumentType.greedyString()).executes(c -> press(c.getSource(), StringArgumentType.getString(c, "spec")))))
            .then(Commands.literal("burn").then(Commands.argument("item", StringArgumentType.greedyString()).executes(c -> burn(c.getSource(), StringArgumentType.getString(c, "item")))))
            .then(Commands.literal("loot").then(Commands.argument("spec", StringArgumentType.greedyString()).executes(c -> loot(c.getSource(), StringArgumentType.getString(c, "spec")))))
            .then(Commands.literal("cratemenu").then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                .executes(c -> crateMenu(c.getSource(), net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(c, "pos")))))
            .then(Commands.literal("insert").then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                .then(Commands.argument("item", net.minecraft.commands.arguments.ResourceLocationArgument.id()).then(Commands.argument("count", IntegerArgumentType.integer(1, 100000))
                .executes(c -> insert(c.getSource(), net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(c, "pos"),
                        net.minecraft.commands.arguments.ResourceLocationArgument.getId(c, "item").toString(), IntegerArgumentType.getInteger(c, "count")))))))
            .then(Commands.literal("tune").then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                .then(Commands.argument("owner", net.minecraft.commands.arguments.UuidArgument.uuid())
                .then(Commands.argument("a", StringArgumentType.word()).then(Commands.argument("b", StringArgumentType.word())
                .executes(c -> tune(c.getSource(), net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(c, "pos"),
                        net.minecraft.commands.arguments.UuidArgument.getUuid(c, "owner"), StringArgumentType.getString(c, "a"), StringArgumentType.getString(c, "b"))))))))
            .then(Commands.literal("contents").then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                .executes(c -> contents(c.getSource(), net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(c, "pos")))))
            .then(Commands.literal("useon").then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                .then(Commands.argument("face", StringArgumentType.word()).then(Commands.argument("sneak", com.mojang.brigadier.arguments.BoolArgumentType.bool())
                .then(Commands.argument("item", StringArgumentType.greedyString())
                .executes(c -> useOn(c.getSource(), net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(c, "pos"),
                        StringArgumentType.getString(c, "face"), com.mojang.brigadier.arguments.BoolArgumentType.getBool(c, "sneak"), StringArgumentType.getString(c, "item"))))))))
            .then(Commands.literal("craftgrid").then(Commands.argument("items", StringArgumentType.greedyString())
                .executes(c -> craftGrid(c.getSource(), StringArgumentType.getString(c, "items")))))
            .then(Commands.literal("craft").then(Commands.argument("recipe", net.minecraft.commands.arguments.ResourceLocationArgument.id())
                .then(Commands.argument("centre", net.minecraft.commands.arguments.CompoundTagArgument.compoundTag())
                .executes(c -> craft(c.getSource(), net.minecraft.commands.arguments.ResourceLocationArgument.getId(c, "recipe"),
                        net.minecraft.commands.arguments.CompoundTagArgument.getCompoundTag(c, "centre")))))));
    }

    private static int tune(CommandSourceStack s, BlockPos pos, java.util.UUID owner, String a, String b) {
        if (!(s.getLevel().getBlockEntity(pos) instanceof com.aof.industry.crate.SortingCrateBlockEntity crate)) { say(s, "not a crate"); return 0; }
        say(s, com.aof.industry.crate.TuningForkItem.tune(crate, owner, net.minecraft.world.item.DyeColor.byName(a, null), net.minecraft.world.item.DyeColor.byName(b, null)));
        return 1;
    }

    /** What a crate (or its channel) holds: id=count for each item. */
    private static int contents(CommandSourceStack s, BlockPos pos) {
        if (!(s.getLevel().getBlockEntity(pos) instanceof com.aof.industry.crate.SortingCrateBlockEntity crate)) { say(s, "not a crate"); return 0; }
        Map<String, Integer> n = new LinkedHashMap<>();
        for (int i = 0; i < crate.container().getContainerSize(); i++) {
            ItemStack it = crate.container().getItem(i);
            if (!it.isEmpty()) n.merge(String.valueOf(ForgeRegistries.ITEMS.getKey(it.getItem())), it.getCount(), Integer::sum);
        }
        say(s, "contents " + n + " channel=" + (crate.channel() == null ? "none" : crate.channel().a() + "/" + crate.channel().b()));
        return 1;
    }

    /**
     * A real right-click: a fake player (UUID 41c82c87-7afb-4024-ba57-13d2c99cae77) standing 2 blocks out from the face uses
     * the item on the block through the server's own click path (block first unless sneaking), then reports what happened.
     */
    private static int useOn(CommandSourceStack s, BlockPos pos, String faceName, boolean sneak, String spec) {
        var face = net.minecraft.core.Direction.byName(faceName);
        if (face == null) { say(s, "bad face"); return 0; }
        ItemStack st;
        try {
            int brace = spec.indexOf('{');
            st = new ItemStack(item(brace < 0 ? spec.trim() : spec.substring(0, brace).trim()));
            if (brace >= 0) st.setTag(net.minecraft.nbt.TagParser.parseTag(spec.substring(brace)));
        } catch (Exception e) { say(s, "bad item: " + e.getMessage()); return 0; }
        var fake = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(s.getLevel());
        var at = net.minecraft.world.phys.Vec3.atCenterOf(pos).relative(face, 2.0);
        fake.moveTo(at.x, at.y - 1.62, at.z, 0, 0);
        fake.setShiftKeyDown(sneak);
        fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, st);
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos).relative(face, 0.5), face, pos, false);
        var res = fake.gameMode.useItemOn(fake, s.getLevel(), st, net.minecraft.world.InteractionHand.MAIN_HAND, hit);
        fake.setShiftKeyDown(false);
        boolean opened = fake.containerMenu != fake.inventoryMenu;
        if (opened) fake.closeContainer();
        say(s, "result=" + res + " opened=" + opened + " held=" + fake.getMainHandItem().getTag());
        fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        return 1;
    }

    /** Inserts stacks through the block's top face, the way a hopper above it would; reports what was left over. */
    private static int insert(CommandSourceStack s, BlockPos pos, String id, int count) {
        var be = s.getLevel().getBlockEntity(pos);
        var h = be == null ? null : be.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER, net.minecraft.core.Direction.UP).orElse(null);
        if (h == null) { say(s, "no inventory"); return 0; }
        Item it = item(id); int left = 0;
        while (count > 0) {
            int n = Math.min(count, it.getMaxStackSize()); count -= n;
            left += net.minecraftforge.items.ItemHandlerHelper.insertItemStacked(h, new ItemStack(it, n), false).getCount();
        }
        say(s, "left " + left);
        return 1;
    }

    /**
     * Crafts from a grid given as item stacks separated by ' | ' (first slots of a 3x3 grid; '-' = empty), each an item id
     * with optional SNBT tag, e.g. "aof_industry:moonsilver_tuning_fork | minecraft:red_dye". Prints the result and its tag.
     */
    private static int craftGrid(CommandSourceStack s, String spec) {
        var menu = new net.minecraft.world.inventory.AbstractContainerMenu(null, 0) {
            @Override public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player p, int i) { return ItemStack.EMPTY; }
            @Override public boolean stillValid(net.minecraft.world.entity.player.Player p) { return true; }
        };
        var grid = new net.minecraft.world.inventory.TransientCraftingContainer(menu, 3, 3);
        String[] parts = spec.split(" \\| ");
        try {
            for (int i = 0; i < parts.length && i < 9; i++) {
                String p = parts[i].trim();
                if (p.equals("-")) continue;
                int brace = p.indexOf('{');
                ItemStack st = new ItemStack(item(brace < 0 ? p : p.substring(0, brace)));
                if (brace >= 0) st.setTag(net.minecraft.nbt.TagParser.parseTag(p.substring(brace)));
                grid.setItem(i, st);
            }
        } catch (Exception e) { say(s, "bad grid: " + e.getMessage()); return 0; }
        var r = s.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, s.getLevel());
        if (r.isEmpty()) { say(s, "no recipe"); return 1; }
        ItemStack out = r.get().assemble(grid, s.getServer().registryAccess());
        say(s, "recipe=" + r.get().getId() + " result=" + out.getCount() + "x" + ForgeRegistries.ITEMS.getKey(out.getItem()) + " tag=" + out.getTag());
        return 1;
    }

    /** Fills a 3x3 grid with each ingredient's first item, puts {@code centre} as the middle stack's tag, prints the result. */
    private static int craft(CommandSourceStack s, ResourceLocation id, net.minecraft.nbt.CompoundTag centre) {
        var r = s.getServer().getRecipeManager().byKey(id).orElse(null);
        if (!(r instanceof net.minecraft.world.item.crafting.ShapedRecipe shaped)) { say(s, "no shaped recipe " + id); return 0; }
        var menu = new net.minecraft.world.inventory.AbstractContainerMenu(null, 0) {
            @Override public ItemStack quickMoveStack(net.minecraft.world.entity.player.Player p, int i) { return ItemStack.EMPTY; }
            @Override public boolean stillValid(net.minecraft.world.entity.player.Player p) { return true; }
        };
        var grid = new net.minecraft.world.inventory.TransientCraftingContainer(menu, 3, 3);
        var ings = shaped.getIngredients();
        for (int i = 0; i < ings.size(); i++) {
            ItemStack[] opts = ings.get(i).getItems();
            int slot = (i / shaped.getWidth()) * 3 + i % shaped.getWidth();
            if (opts.length > 0) grid.setItem(slot, opts[0].copy());
        }
        grid.getItem(4).setTag(centre.copy());
        boolean ok = shaped.matches(grid, s.getLevel());
        ItemStack out = shaped.assemble(grid, s.getServer().registryAccess());
        say(s, "matches=" + ok + " centre=" + ForgeRegistries.ITEMS.getKey(grid.getItem(4).getItem()) + " result=" + ForgeRegistries.ITEMS.getKey(out.getItem()) + " tag=" + out.getTag());
        return 1;
    }

    private static int count(com.aof.industry.crate.SortingCrateBlockEntity crate, net.minecraft.world.item.Item item) {
        int n = 0;
        for (int i = 0; i < crate.tier().inbox(); i++) if (crate.container().getItem(i).is(item)) n += crate.container().getItem(i).getCount();
        return n;
    }

    /** Opens the crate's menu for a fake player and drives it like a player would: shift-clicks and scrolling. */
    private static int crateMenu(CommandSourceStack s, BlockPos pos) {
        if (!(s.getLevel().getBlockEntity(pos) instanceof com.aof.industry.crate.SortingCrateBlockEntity crate)) { say(s, "not a crate"); return 0; }
        var fake = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(s.getLevel());
        var inv = fake.getInventory();
        inv.clearContent();
        var m = (com.aof.industry.crate.CrateMenu) crate.createMenu(0, inv, fake);
        int invSlot0 = -1;
        for (int i = 0; i < m.slots.size(); i++) if (m.slots.get(i).container == inv && m.slots.get(i).getContainerSlot() == 0) invSlot0 = i;
        say(s, "menu slots=" + m.slots.size() + " cols=" + m.cols + " rows=" + m.totalRows + " upgradeSlots=" + m.upgradeSlotCount());
        inv.setItem(0, new ItemStack(Items.DIAMOND, 64));
        m.quickMoveStack(fake, invSlot0);
        say(s, "shift-click 64 diamonds: inbox has " + count(crate, Items.DIAMOND) + ", hand has " + inv.getItem(0).getCount());
        // Sort: scattered part stacks merge and pack to the front, the unsure row is left alone
        var box = crate.container();
        for (int i = 0; i < crate.tier().inbox(); i++) box.setItem(i, ItemStack.EMPTY);
        box.setItem(crate.tier().inbox() - 1, new ItemStack(Items.STONE, 40));
        box.setItem(5, new ItemStack(Items.APPLE, 3));
        box.setItem(9, new ItemStack(Items.STONE, 40));
        box.setItem(crate.tier().inbox(), new ItemStack(Items.FEATHER, 2));
        while (m.mode() != com.aof.industry.crate.CrateSort.Mode.NAME) m.clickMenuButton(fake, com.aof.industry.crate.CrateMenu.MODE);
        m.clickMenuButton(fake, com.aof.industry.crate.CrateMenu.SORT);
        say(s, "sort by name: " + box.getItem(0) + ", " + box.getItem(1) + ", " + box.getItem(2) + ", " + box.getItem(3) + "; unsure " + box.getItem(crate.tier().inbox()));
        m.clickMenuButton(fake, com.aof.industry.crate.CrateMenu.MODE);
        say(s, "mode now " + m.mode() + " (saved on the crate as " + crate.sortMode() + ")");
        // Take out: only what the player carries, then everything; Put in: never the hotbar
        inv.clearContent();
        inv.setItem(20, new ItemStack(Items.APPLE, 1));
        m.clickMenuButton(fake, com.aof.industry.crate.CrateMenu.TAKE);
        say(s, "take out (carrying an apple): player apples " + inv.countItem(Items.APPLE) + ", stone " + inv.countItem(Items.STONE) + "; crate stone " + count(crate, Items.STONE));
        m.clickMenuButton(fake, com.aof.industry.crate.CrateMenu.TAKE_ALL);
        say(s, "take out all: player stone " + inv.countItem(Items.STONE) + "; crate stone " + count(crate, Items.STONE));
        inv.clearContent();
        inv.setItem(0, new ItemStack(Items.STONE, 10));
        inv.setItem(15, new ItemStack(Items.STONE, 20));
        inv.setItem(16, new ItemStack(Items.BREAD, 5));
        box.setItem(0, new ItemStack(Items.STONE, 1));
        m.clickMenuButton(fake, com.aof.industry.crate.CrateMenu.PUT);
        say(s, "put in: crate stone " + count(crate, Items.STONE) + ", bread " + count(crate, Items.BREAD) + "; hotbar stone " + inv.getItem(0).getCount());
        m.clickMenuButton(fake, com.aof.industry.crate.CrateMenu.PUT_ALL);
        say(s, "put in all: crate bread " + count(crate, Items.BREAD) + "; hotbar stone " + inv.getItem(0).getCount());
        for (int i = 0; i < crate.tier().size(); i++) box.setItem(i, ItemStack.EMPTY);
        inv.clearContent();
        inv.setItem(0, new ItemStack(Registry.SPEED_UPGRADE.get(), 1));
        m.quickMoveStack(fake, invSlot0);
        say(s, "shift-click a speed upgrade: upgrade slot 0 has " + crate.upgradeContainer().getItem(0) + ", speedFactor=" + crate.speedFactor());
        m.removed(fake);
        inv.clearContent();
        return 1;
    }

    /** /aofi anim <pos>: a machine's animation state and how long it has been in it (bench checks). */
    private static int anim(CommandSourceStack src, net.minecraft.core.BlockPos pos) {
        if (!(src.getLevel().getBlockEntity(pos) instanceof com.aof.industry.machine.MachineBlockEntity m)) { src.sendFailure(Component.literal("Not a machine.")); return 0; }
        say(src, "anim " + m.animState().name() + " for " + (src.getLevel().getGameTime() - m.stateStart()) + " ticks");
        return 1;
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
