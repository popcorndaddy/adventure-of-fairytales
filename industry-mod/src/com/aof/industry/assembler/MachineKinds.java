package com.aof.industry.assembler;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fml.ModList;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Which blocks the Assembler can use as machines, read from data packs ({@code data/<ns>/assembler_machines/*.json}), so any
 * mod's machine can be added without code (owner, 20 Dec: "must work directly with ANY other mods"). A machine joins the way
 * storage does: by touching the Assembler, its storage or a bridge. Each file:
 * <pre>
 * { "mod": "create",                          (optional: skipped when that mod isn't loaded)
 *   "blocks": ["create:depot", "#some:tag"],
 *   "recipe_types": ["create:pressing"],
 *   "input": "up", "output": "down", "fuel": "north",   (sides used; "any" for no side; fuel optional)
 *   "above": "create:mechanical_press",       (optional: only counts with this block one or two above it)
 *   "below": "create:blaze_burner" }          (optional: needed for heated recipes; see MachineBook)
 * </pre>
 */
public final class MachineKinds extends SimpleJsonResourceReloadListener {
    public record Kind(ResourceLocation id, List<Block> blocks, List<TagKey<Block>> tags, List<ResourceLocation> types,
                       Direction input, Direction output, Direction fuel, Block above, Block below) {
        public boolean matches(Level level, BlockPos pos, BlockState s) {
            boolean ok = blocks.contains(s.getBlock());
            for (TagKey<Block> t : tags) ok |= s.is(t);
            if (!ok) return false;
            return above == null || level.getBlockState(pos.above()).is(above) || level.getBlockState(pos.above(2)).is(above);   // Create's heads work on the block two below
        }
        public List<RecipeType<?>> recipeTypes() {
            List<RecipeType<?>> out = new ArrayList<>();
            for (ResourceLocation t : types) { RecipeType<?> r = BuiltInRegistries.RECIPE_TYPE.get(t); if (r != null) out.add(r); }
            return out;
        }
    }

    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static List<Kind> kinds = List.of();
    public static List<Kind> all() { return kinds; }
    public static Kind of(Level level, BlockPos pos, BlockState s) {
        for (Kind k : kinds) if (k.matches(level, pos, s)) return k;
        return null;
    }

    public MachineKinds() { super(new com.google.gson.Gson(), "assembler_machines"); }

    @Override protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager rm, ProfilerFiller p) {
        List<Kind> out = new ArrayList<>();
        files.forEach((id, json) -> {
            try {
                JsonObject o = json.getAsJsonObject();
                if (o.has("mod") && !ModList.get().isLoaded(GsonHelper.getAsString(o, "mod"))) return;
                List<Block> blocks = new ArrayList<>(); List<TagKey<Block>> tags = new ArrayList<>();
                for (JsonElement e : GsonHelper.getAsJsonArray(o, "blocks")) {
                    String s = e.getAsString();
                    if (s.startsWith("#")) tags.add(TagKey.create(Registries.BLOCK, new ResourceLocation(s.substring(1))));
                    else BuiltInRegistries.BLOCK.getOptional(new ResourceLocation(s)).ifPresent(blocks::add);
                }
                List<ResourceLocation> types = new ArrayList<>();
                for (JsonElement e : GsonHelper.getAsJsonArray(o, "recipe_types")) types.add(new ResourceLocation(e.getAsString()));
                if (blocks.isEmpty() && tags.isEmpty()) return;
                out.add(new Kind(id, blocks, tags, types, side(o, "input", "up"), side(o, "output", "down"), o.has("fuel") ? side(o, "fuel", "north") : null,
                        block(o, "above"), block(o, "below")));
            } catch (RuntimeException e) {
                LOG.warn("Assembler machine file {} can't be read: {}", id, e.getMessage());
            }
        });
        kinds = List.copyOf(out);
    }
    private static Direction side(JsonObject o, String key, String dflt) {
        String s = GsonHelper.getAsString(o, key, dflt);
        return s.equals("any") ? null : Direction.byName(s);
    }
    private static Block block(JsonObject o, String key) {
        return o.has(key) ? BuiltInRegistries.BLOCK.getOptional(new ResourceLocation(GsonHelper.getAsString(o, key))).orElse(null) : null;
    }
}
