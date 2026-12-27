package com.aof.industry.blueprint;

import com.aof.industry.Industry;
import com.aof.industry.ServerConfig;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One building: its size, the block states it uses (the palette) and which goes in each cell (spec
 * docs/superpowers/specs/2026-12-24-industry-blueprints.md). Ready-made ones come from the data files (recipe type
 * aof_industry:blueprint); captured ones live in the Blueprint item's own data.
 */
public final class Blueprint {
    public static final TagKey<Block> KEEP = TagKey.create(Registries.BLOCK, new ResourceLocation(Industry.MODID, "blueprint_keep"));
    public static final TagKey<Block> SKIP = TagKey.create(Registries.BLOCK, new ResourceLocation(Industry.MODID, "blueprint_skip"));

    /** A boat moored at the Dock: part of the build, set from a boat item. */
    public record Boat(int x, int y, int z, Item item, float yaw) {}
    /** One block of the building in the world, in the order it's built. */
    public record Placed(BlockPos pos, BlockState state) {}

    public final int sx, sy, sz, ground;
    public final List<BlockState> palette;
    public final int[] cells;
    public final List<Boat> boats;
    private List<int[]> order;

    public Blueprint(int sx, int sy, int sz, int ground, List<BlockState> palette, int[] cells, List<Boat> boats) {
        this.sx = sx; this.sy = sy; this.sz = sz; this.ground = ground; this.palette = palette; this.cells = cells; this.boats = boats;
    }

    public int blocks() { return BlueprintRules.filled(cells); }
    public BlockState at(int x, int y, int z) {
        int v = cells[BlueprintRules.index(x, y, z, sx, sz)];
        return v == 0 ? null : palette.get(v - 1);
    }

    /** Cells in building order: the bottom layer first, and in each layer the full blocks before what hangs on them. */
    private List<int[]> order() {
        if (order != null) return order;
        List<int[]> out = new ArrayList<>();
        for (int y = 0; y < sy; y++) for (int z = 0; z < sz; z++) for (int x = 0; x < sx; x++) {
            BlockState s = at(x, y, z); if (s != null) out.add(new int[]{x, y, z, hangs(s) ? 1 : 0});
        }
        out.sort(Comparator.<int[]>comparingInt(c -> c[1]).thenComparingInt(c -> c[3]));
        return order = out;
    }
    private static boolean hangs(BlockState s) { return !s.canOcclude() || s.getBlock() instanceof LiquidBlock; }

    /** Every block in the world for the building's low corner {@code corner}, turned {@code q} quarter turns. */
    public List<Placed> placed(BlockPos corner, int q) {
        List<Placed> out = new ArrayList<>(); Rotation r = Rotation.values()[q & 3];
        for (int[] c : order()) {
            int[] t = BlueprintRules.turn(c[0], c[2], sx, sz, q);
            out.add(new Placed(corner.offset(t[0], c[1], t[1]), at(c[0], c[1], c[2]).rotate(r)));
        }
        return out;
    }
    /** A boat's spot in the world and its turned heading. */
    public BlockPos boatAt(Boat b, BlockPos corner, int q) { int[] t = BlueprintRules.turn(b.x(), b.z(), sx, sz, q); return corner.offset(t[0], b.y(), t[1]); }
    public static float boatYaw(Boat b, int q) { return b.yaw() + 90f * (q & 3); }
    public int[] size(int q) { return BlueprintRules.turnedSize(sx, sy, sz, q); }

    // ---- what it costs ----
    /** The item that builds this block (a water bucket for water, dirt for farmland, two slabs for a double slab), or empty for
     *  the top half of a door, which comes with the bottom half; {@link Items#AIR} when nothing can build it. */
    public static ItemStack cost(BlockState s) {
        if (s.getBlock() instanceof LiquidBlock) {
            if (!s.getFluidState().isSource()) return ItemStack.EMPTY;
            return new ItemStack(s.getFluidState().is(Fluids.WATER) ? Items.WATER_BUCKET : s.getFluidState().is(Fluids.LAVA) ? Items.LAVA_BUCKET : Items.AIR);
        }
        if (follows(s)) return ItemStack.EMPTY;
        if (s.is(Blocks.FARMLAND) || s.is(Blocks.DIRT_PATH)) return new ItemStack(Items.DIRT);
        Item item = s.getBlock().asItem();
        int n = 1;
        if (s.hasProperty(BlockStateProperties.SLAB_TYPE) && s.getValue(BlockStateProperties.SLAB_TYPE) == SlabType.DOUBLE) n = 2;
        if (s.hasProperty(BlockStateProperties.CANDLES)) n = s.getValue(BlockStateProperties.CANDLES);
        return new ItemStack(item, n);
    }
    /** The top half of a door (or the head of a bed): it comes with the other half. */
    public static boolean follows(BlockState s) {
        return s.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) && s.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.UPPER
                || s.hasProperty(BlockStateProperties.BED_PART) && s.getValue(BlockStateProperties.BED_PART) == BedPart.HEAD;
    }
    /** Every material and how many, most first. */
    public Map<Item, Integer> materials() { return count(placed(BlockPos.ZERO, 0).stream().map(Placed::state).toList(), boats); }
    public static Map<Item, Integer> count(List<BlockState> states, List<Boat> boats) {
        Map<Item, Integer> m = new LinkedHashMap<>();
        for (BlockState s : states) { ItemStack c = cost(s); if (!c.isEmpty() && c.getItem() != Items.AIR) m.merge(c.getItem(), c.getCount(), Integer::sum); }
        for (Boat b : boats) m.merge(b.item(), 1, Integer::sum);
        List<Map.Entry<Item, Integer>> es = new ArrayList<>(m.entrySet());
        es.sort(Map.Entry.<Item, Integer>comparingByValue().reversed());
        Map<Item, Integer> out = new LinkedHashMap<>(); for (var e : es) out.put(e.getKey(), e.getValue());
        return out;
    }
    /** Whether the block in the world counts as this cell built (the block itself; any facing a player gave it). */
    public static boolean built(Level level, BlockPos p, BlockState want) {
        if (want.getBlock() instanceof LiquidBlock) return level.getFluidState(p).isSource() && level.getFluidState(p).getType().isSame(want.getFluidState().getType());
        return level.getBlockState(p).is(want.getBlock());
    }

    // ---- capturing with the Quill ----
    /** What a captured Blueprint keeps (spec, piece 5): building blocks and lights; never beds, chests, decorations or machines. */
    public static boolean keeps(Level level, BlockPos p, BlockState s) {
        if (s.isAir()) return false;
        if (s.is(KEEP)) return true;
        if (s.is(SKIP)) return false;
        if (s.getBlock() instanceof LiquidBlock) return s.getFluidState().isSource();
        BlockEntity be = level.getBlockEntity(p);
        if (be != null) return ServerConfig.BLUEPRINT_KEEP_STORAGE.get() && (s.is(Tags.Blocks.CHESTS) || s.is(Tags.Blocks.BARRELS))
                && be.getCapability(ForgeCapabilities.ITEM_HANDLER).isPresent();
        if (s.getBlock().asItem() == Items.AIR && !follows(s)) return false;
        if (s.getLightEmission(level, p) > 0) return true;
        return !s.getCollisionShape(level, p).isEmpty();
    }
    public static Blueprint capture(Level level, BlockPos low, int sx, int sy, int sz) {
        List<BlockState> palette = new ArrayList<>(); Map<BlockState, Integer> index = new java.util.HashMap<>();
        int[] cells = new int[sx * sy * sz];
        for (int y = 0; y < sy; y++) for (int z = 0; z < sz; z++) for (int x = 0; x < sx; x++) {
            BlockPos p = low.offset(x, y, z); BlockState s = level.getBlockState(p);
            if (!keeps(level, p, s)) continue;
            if (s.hasProperty(BlockStateProperties.WATERLOGGED)) s = s.setValue(BlockStateProperties.WATERLOGGED, false);
            Integer i = index.get(s); if (i == null) { i = palette.size(); index.put(s, i); palette.add(s); }
            cells[BlueprintRules.index(x, y, z, sx, sz)] = i + 1;
        }
        return new Blueprint(sx, sy, sz, 0, palette, cells, List.of());
    }

    // ---- data file, network and item data ----
    public static Blueprint fromJson(JsonObject j) {
        JsonArray size = GsonHelper.getAsJsonArray(j, "size");
        int sx = size.get(0).getAsInt(), sy = size.get(1).getAsInt(), sz = size.get(2).getAsInt();
        if (sx < 1 || sy < 1 || sz < 1 || (long) sx * sy * sz > 1 << 20) throw new JsonSyntaxException("Blueprint size out of range");
        List<BlockState> palette = new ArrayList<>();
        for (JsonElement e : GsonHelper.getAsJsonArray(j, "palette")) {
            try { palette.add(BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), e.getAsString(), false).blockState()); }
            catch (com.mojang.brigadier.exceptions.CommandSyntaxException x) { throw new JsonSyntaxException("Blueprint block " + e.getAsString() + ": " + x.getMessage()); }
        }
        JsonArray b = GsonHelper.getAsJsonArray(j, "blocks"); int[] runs = new int[b.size()];
        for (int i = 0; i < runs.length; i++) runs[i] = b.get(i).getAsInt();
        int[] cells = BlueprintRules.decode(runs, sx * sy * sz);
        for (int v : cells) if (v < 0 || v > palette.size()) throw new JsonSyntaxException("Blueprint cell " + v + " is outside the palette");
        List<Boat> boats = new ArrayList<>();
        if (j.has("boats")) for (JsonElement e : GsonHelper.getAsJsonArray(j, "boats")) {
            JsonObject o = e.getAsJsonObject(); JsonArray p = GsonHelper.getAsJsonArray(o, "pos");
            Item item = BuiltInRegistries.ITEM.get(new ResourceLocation(GsonHelper.getAsString(o, "item", "minecraft:oak_boat")));
            boats.add(new Boat(p.get(0).getAsInt(), p.get(1).getAsInt(), p.get(2).getAsInt(), item, GsonHelper.getAsFloat(o, "yaw", 0)));
        }
        return new Blueprint(sx, sy, sz, GsonHelper.getAsInt(j, "ground", 0), palette, cells, boats);
    }
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(sx); buf.writeVarInt(sy); buf.writeVarInt(sz); buf.writeVarInt(ground);
        buf.writeCollection(palette, (b, s) -> b.writeVarInt(Block.getId(s)));
        buf.writeVarIntArray(BlueprintRules.encode(cells));
        buf.writeCollection(boats, (b, x) -> { b.writeVarInt(x.x()); b.writeVarInt(x.y()); b.writeVarInt(x.z()); b.writeId(BuiltInRegistries.ITEM, x.item()); b.writeFloat(x.yaw()); });
    }
    public static Blueprint read(FriendlyByteBuf buf) {
        int sx = buf.readVarInt(), sy = buf.readVarInt(), sz = buf.readVarInt(), ground = buf.readVarInt();
        List<BlockState> palette = buf.readList(b -> Block.stateById(b.readVarInt()));
        int[] cells = BlueprintRules.decode(buf.readVarIntArray(), sx * sy * sz);
        List<Boat> boats = buf.readList(b -> new Boat(b.readVarInt(), b.readVarInt(), b.readVarInt(), b.readById(BuiltInRegistries.ITEM), b.readFloat()));
        return new Blueprint(sx, sy, sz, ground, palette, cells, boats);
    }
    public CompoundTag save() {
        CompoundTag t = new CompoundTag();
        t.putIntArray("Size", new int[]{sx, sy, sz}); if (ground > 0) t.putInt("Ground", ground);
        ListTag p = new ListTag(); for (BlockState s : palette) p.add(NbtUtils.writeBlockState(s)); t.put("Palette", p);
        t.putByteArray("Packed", BlueprintRules.pack(BlueprintRules.encode(cells)));   // squeezed: a 100-block box still fits on an item
        return t;
    }
    /** How many bytes this plan takes on an item. An item's data must stay under 2 MB or the game refuses to send it to you. */
    public int savedBytes() { return BlueprintRules.pack(BlueprintRules.encode(cells)).length + 64 * palette.size() + 64; }
    public static Blueprint load(CompoundTag t) {
        int[] size = t.getIntArray("Size"); if (size.length != 3 || size[0] < 1 || size[1] < 1 || size[2] < 1 || (long) size[0] * size[1] * size[2] > 1 << 20) return null;
        List<BlockState> palette = new ArrayList<>();
        for (Tag e : t.getList("Palette", Tag.TAG_COMPOUND)) palette.add(NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), (CompoundTag) e));
        int[] runs = t.contains("Packed") ? BlueprintRules.unpack(t.getByteArray("Packed")) : t.getIntArray("Blocks");   // "Blocks": drawn before 26 Dec
        int[] cells = BlueprintRules.decode(runs, size[0] * size[1] * size[2]);
        for (int i = 0; i < cells.length; i++) if (cells[i] < 0 || cells[i] > palette.size()) cells[i] = 0;
        return new Blueprint(size[0], size[1], size[2], t.getInt("Ground"), palette, cells, List.of());
    }
}
