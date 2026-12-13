// Copied from books-lib/src/com/aof/books by tools/book_style/sync_lib.py: edit it there, not here.
package com.aof.mysticalbees.books;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A multiblock from a book page: the blocks to draw on the page, layer by layer, what to gather for it, and the
 * hologram. The hologram is Patchouli's own (the one Colten loves in the Field Guide): the eye hands the structure to
 * Patchouli's world preview, which follows the cursor until the player right-clicks to place it, turns solid block
 * by block as the real blocks go down, and counts what's left over the hotbar.
 *
 * Patterns use Patchouli's layout: pattern[layer][row] is a string, the first layer is the top, each character is a
 * block from the mapping, ' ' is air, '_' is anything and '0' marks the centre.
 */
public final class Holo {
    public record Placed(int x, int y, int z, BlockState state) {}
    public record Need(ItemStack item, int count) {}

    public final List<Placed> blocks = new ArrayList<>();
    public final int sizeX, sizeY, sizeZ;
    private final String[][] pattern;
    private final Map<Character, BlockState> mapping = new LinkedHashMap<>();
    private Object patchouliMultiblock;

    private Holo(String[][] pattern, Map<Character, BlockState> mapping) {
        this.pattern = pattern;
        this.mapping.putAll(mapping);
        sizeY = pattern.length;
        int sx = 0, sz = 0;
        for (String[] layer : pattern) {
            sx = Math.max(sx, layer.length);
            for (String row : layer) sz = Math.max(sz, row.length());
        }
        sizeX = sx;
        sizeZ = sz;
        for (int layer = 0; layer < pattern.length; layer++) {
            int y = sizeY - 1 - layer;
            for (int x = 0; x < pattern[layer].length; x++) {
                String row = pattern[layer][x];
                for (int z = 0; z < row.length(); z++) {
                    BlockState st = mapping.get(row.charAt(z));
                    if (st != null && !st.isAir()) blocks.add(new Placed(x, y, z, st));
                }
            }
        }
    }

    /** From a page's "multiblock" object. Null if it has none or can't be read. */
    public static Holo parse(JsonObject page) {
        if (!page.has("multiblock") || !page.get("multiblock").isJsonObject()) {
            if (page.has("multiblock_id")) BookModel.LOG.info("multiblock_id pages aren't drawn yet: {}", page.get("multiblock_id"));
            return null;
        }
        JsonObject mb = page.getAsJsonObject("multiblock");
        try {
            JsonArray layers = mb.getAsJsonArray("pattern");
            String[][] pattern = new String[layers.size()][];
            for (int i = 0; i < layers.size(); i++) {
                JsonArray rows = layers.get(i).getAsJsonArray();
                pattern[i] = new String[rows.size()];
                for (int j = 0; j < rows.size(); j++) pattern[i][j] = rows.get(j).getAsString();
            }
            Map<Character, BlockState> map = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> e : mb.getAsJsonObject("mapping").entrySet()) {
                if (e.getKey().length() != 1) continue;
                BlockState st = state(e.getValue().getAsString());
                if (st != null) map.put(e.getKey().charAt(0), st);
            }
            return new Holo(pattern, map);
        } catch (RuntimeException e) {
            BookModel.LOG.warn("couldn't read a multiblock page: {}", e.toString());
            return null;
        }
    }

    private static BlockState state(String s) {
        try {
            if (s.startsWith("#")) {                        // a block tag: the page shows its first block
                var tag = net.minecraft.tags.BlockTags.create(new net.minecraft.resources.ResourceLocation(s.substring(1)));
                for (var h : BuiltInRegistries.BLOCK.getTagOrEmpty(tag)) return h.value().defaultBlockState();
                return null;
            }
            return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), s, false).blockState();
        } catch (Exception e) {
            BookModel.LOG.warn("multiblock block '{}' couldn't be read: {}", s, e.getMessage());
            return null;
        }
    }

    /** The blocks drawn when stepping through layers: layer -1 is everything, 0 the bottom layer alone, and so on. */
    public List<Placed> upTo(int layer) {
        if (layer < 0) return blocks;
        List<Placed> out = new ArrayList<>();
        for (Placed p : blocks) if (p.y() <= layer) out.add(p);
        return out;
    }

    /** What to gather, one row per item, most first. Tall blocks (stakes, doors, beds) count once, by their base. */
    public List<Need> needs() {
        Map<Item, Integer> counts = new LinkedHashMap<>();
        for (Placed p : blocks) {
            if (!isBase(p.state())) continue;
            ItemStack st = itemFor(p.state());
            if (st.isEmpty()) continue;
            counts.merge(st.getItem(), 1, Integer::sum);
        }
        List<Need> out = new ArrayList<>();
        counts.forEach((it, n) -> out.add(new Need(new ItemStack(it), n)));
        out.sort((a, b) -> b.count() - a.count());
        return out;
    }

    private static boolean isBase(BlockState st) {
        for (Property<?> p : st.getProperties()) {
            String name = p.getName();
            if (!name.equals("part") && !name.equals("half")) continue;
            String v = valueName(st, p);
            return v.equals("bottom") || v.equals("lower") || v.equals("foot");
        }
        return true;
    }

    private static <T extends Comparable<T>> String valueName(BlockState st, Property<T> p) {
        return p.getName(st.getValue(p));
    }

    @SuppressWarnings("deprecation")
    private static ItemStack itemFor(BlockState st) {
        Block b = st.getBlock();
        Item it = b.asItem();
        if (it != Items.AIR) return new ItemStack(it);
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return ItemStack.EMPTY;
        try {
            return b.getCloneItemStack(mc.level, BlockPos.ZERO, st);   // crops give their seeds
        } catch (RuntimeException e) {
            return ItemStack.EMPTY;
        }
    }

    // ================================================================ the hologram (Patchouli)

    private static Object api() throws ReflectiveOperationException {
        return Class.forName("vazkii.patchouli.api.PatchouliAPI").getMethod("get").invoke(null);
    }

    private static Class<?> iapi() throws ClassNotFoundException {
        return Class.forName("vazkii.patchouli.api.PatchouliAPI$IPatchouliAPI");
    }

    private Object patchouli() throws ReflectiveOperationException {
        if (patchouliMultiblock == null) {
            List<Object> targets = new ArrayList<>();
            mapping.forEach((c, st) -> { targets.add(c); targets.add(st); });
            patchouliMultiblock = iapi().getMethod("makeMultiblock", String[][].class, Object[].class)
                    .invoke(api(), (Object) pattern, targets.toArray());
        }
        return patchouliMultiblock;
    }

    /** Whether this structure is the one showing in the world right now. */
    public boolean showing() {
        if (patchouliMultiblock == null) return false;
        try {
            Object current = iapi().getMethod("getCurrentMultiblock").invoke(api());
            if (current != patchouliMultiblock) return false;
            Field has = handler().getField("hasMultiblock");
            return has.getBoolean(null);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            return false;
        }
    }

    private static Class<?> handler() throws ClassNotFoundException {
        return Class.forName("vazkii.patchouli.client.handler.MultiblockVisualizationHandler");
    }

    /** Shows the structure in the world, or hides it if it's already showing. False if Patchouli couldn't. */
    public boolean toggle(Component name) {
        try {
            Object mb = patchouli();
            boolean on = showing();
            try {
                Class<?> imb = Class.forName("vazkii.patchouli.api.IMultiblock");
                Class<?> bookmark = Class.forName("vazkii.patchouli.client.base.PersistentData$Bookmark");
                Method set = handler().getMethod("setMultiblock", imb, Component.class, bookmark, boolean.class);
                if (on) set.invoke(null, null, name, null, false);
                else set.invoke(null, mb, name, null, false);      // follows the cursor until the player places it
                return true;
            } catch (ReflectiveOperationException | LinkageError e) {
                // Patchouli's inner handler moved: use the public API, which places it in front of the player
                if (on) {
                    iapi().getMethod("clearMultiblock").invoke(api());
                } else {
                    Minecraft mc = Minecraft.getInstance();
                    BlockPos at = mc.player == null ? BlockPos.ZERO : mc.player.blockPosition().relative(mc.player.getDirection(), 3);
                    Class<?> imb = Class.forName("vazkii.patchouli.api.IMultiblock");
                    iapi().getMethod("showMultiblock", imb, Component.class, BlockPos.class, Rotation.class)
                            .invoke(api(), mb, name, at, Rotation.NONE);
                }
                return true;
            }
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            BookModel.LOG.warn("couldn't show the multiblock in the world: {}", e.toString());
            return false;
        }
    }
}
