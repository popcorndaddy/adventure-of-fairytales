package com.aof.industry.sorting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.*;

/**
 * Item families (owner, 21 Dec 15:55-16:01): "a chestplate should mean ANY chestplate", ores with ores. Owner, 24 Dec: everything
 * made of wood is one family (logs, planks, fences, stairs...), everything made of stone another, and seeds and crops a third. Only the item counts, never its data (enchantments, durability, affixes, stats). Data files in
 * {@code data/<namespace>/sorting_families/}: {"priority": 10, "tags": ["minecraft:logs"], "items": [...], "kinds": ["sword"]}.
 * An item belongs to the first family (lowest priority) that names it. Kinds are things no tag covers well: armour slots,
 * swords and each tool, bows, crossbows, shields, enchanted books, potions, food. Used by the Sorting Station for items that
 * never had a home, and later by Item Filters.
 */
public final class Families extends SimpleJsonResourceReloadListener {
    public record Family(ResourceLocation id, int priority, List<TagKey<Item>> tags, List<Item> items, List<String> kinds) {
        boolean has(Item i) {
            if (items.contains(i)) return true;
            ItemStack s = new ItemStack(i);
            for (TagKey<Item> t : tags) if (s.is(t)) return true;
            for (String k : kinds) if (kind(i, k)) return true;
            return false;
        }
    }
    private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
    private static List<Family> all = List.of();
    private static final Map<Item, ResourceLocation> CACHE = new ConcurrentHashMap<>();
    private static final ResourceLocation NONE = new ResourceLocation("aof_industry", "none");

    public Families() { super(new com.google.gson.Gson(), "sorting_families"); }

    /** The family an item belongs to, or null. */
    public static ResourceLocation of(Item i) {
        ResourceLocation f = CACHE.computeIfAbsent(i, k -> { for (Family x : all) if (x.has(k)) return x.id(); return NONE; });
        return f == NONE ? null : f;
    }
    public static List<Family> all() { return all; }

    private static final java.util.Set<net.minecraft.world.level.block.SoundType> WOODEN = java.util.Set.of(
            net.minecraft.world.level.block.SoundType.WOOD, net.minecraft.world.level.block.SoundType.NETHER_WOOD,
            net.minecraft.world.level.block.SoundType.CHERRY_WOOD, net.minecraft.world.level.block.SoundType.BAMBOO_WOOD);
    private static final java.util.Set<net.minecraft.world.level.block.SoundType> STONY = java.util.Set.of(
            net.minecraft.world.level.block.SoundType.STONE, net.minecraft.world.level.block.SoundType.DEEPSLATE,
            net.minecraft.world.level.block.SoundType.DEEPSLATE_BRICKS, net.minecraft.world.level.block.SoundType.DEEPSLATE_TILES,
            net.minecraft.world.level.block.SoundType.POLISHED_DEEPSLATE, net.minecraft.world.level.block.SoundType.TUFF,
            net.minecraft.world.level.block.SoundType.CALCITE, net.minecraft.world.level.block.SoundType.DRIPSTONE_BLOCK,
            net.minecraft.world.level.block.SoundType.NETHER_BRICKS, net.minecraft.world.level.block.SoundType.MUD_BRICKS,
            net.minecraft.world.level.block.SoundType.BASALT);
    static boolean kind(Item i, String k) {
        return switch (k) {
            case "helmet" -> i instanceof ArmorItem a && a.getType() == ArmorItem.Type.HELMET;
            case "chestplate" -> i instanceof ArmorItem a && a.getType() == ArmorItem.Type.CHESTPLATE;
            case "leggings" -> i instanceof ArmorItem a && a.getType() == ArmorItem.Type.LEGGINGS;
            case "boots" -> i instanceof ArmorItem a && a.getType() == ArmorItem.Type.BOOTS;
            case "sword" -> i instanceof SwordItem;
            case "pickaxe" -> i instanceof PickaxeItem;
            case "axe" -> i instanceof AxeItem;
            case "shovel" -> i instanceof ShovelItem;
            case "hoe" -> i instanceof HoeItem;
            case "bow" -> i instanceof BowItem;
            case "crossbow" -> i instanceof CrossbowItem;
            case "shield" -> i instanceof ShieldItem;
            case "enchanted_book" -> i instanceof EnchantedBookItem;
            case "potion" -> i instanceof PotionItem;
            case "food" -> i.isEdible();
            case "spawn_egg" -> i instanceof SpawnEggItem;
            case "music_disc" -> i instanceof RecordItem;
            // owner, 24 Dec: "You should even know which ones belong where": anything made of wood with wood, of stone with stone,
            // and seeds and crops together, so a filter or a chest of one kind takes the whole kind
            case "wooden" -> i instanceof BlockItem b && WOODEN.contains(b.getBlock().defaultBlockState().getSoundType());
            case "stony" -> i instanceof BlockItem b && !(b.getBlock() instanceof net.minecraft.world.level.block.EntityBlock)
                    && STONY.contains(b.getBlock().defaultBlockState().getSoundType());
            case "crop" -> i instanceof BlockItem b && (b.getBlock() instanceof net.minecraft.world.level.block.CropBlock
                    || b.getBlock() instanceof net.minecraft.world.level.block.StemBlock || b.getBlock() instanceof net.minecraft.world.level.block.BushBlock);
            default -> false;
        };
    }

    @Override protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager rm, ProfilerFiller p) {
        List<Family> out = new ArrayList<>();
        files.forEach((id, json) -> {
            try {
                JsonObject o = json.getAsJsonObject();
                List<TagKey<Item>> tags = new ArrayList<>(); List<Item> items = new ArrayList<>(); List<String> kinds = new ArrayList<>();
                if (o.has("tags")) for (JsonElement e : GsonHelper.getAsJsonArray(o, "tags")) tags.add(TagKey.create(Registries.ITEM, new ResourceLocation(e.getAsString())));
                if (o.has("items")) for (JsonElement e : GsonHelper.getAsJsonArray(o, "items")) BuiltInRegistries.ITEM.getOptional(new ResourceLocation(e.getAsString())).ifPresent(items::add);
                if (o.has("kinds")) for (JsonElement e : GsonHelper.getAsJsonArray(o, "kinds")) kinds.add(e.getAsString());
                out.add(new Family(id, GsonHelper.getAsInt(o, "priority", 100), tags, items, kinds));
            } catch (RuntimeException e) { LOG.warn("Sorting family {} is broken: {}", id, e.getMessage()); }
        });
        out.sort(Comparator.comparingInt(Family::priority).thenComparing(f -> f.id().toString()));
        all = List.copyOf(out); CACHE.clear();
    }
}
