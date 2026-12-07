package com.aof.buddies.leafy;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

/**
 * Where an item belongs, the way someone keeping a storeroom would group it. Rules run tags first, then the item's
 * kind (sword, armor, potion...), then whole words of its name, so modded items land sensibly without a list per mod.
 * Every category belongs to a family; a chest for the family is the fallback when the category has no chest.
 */
public final class LeafyCategories {
    private LeafyCategories() {}

    public static final List<String> ALL = List.of("blocks", "workstations", "lighting", "redstone", "minerals", "gems",
            "books", "weapons", "armor", "tools", "trinkets", "potions", "food", "farming", "misc");

    private static final Map<String, String> FAMILY = new HashMap<>();
    static {
        for (String c : List.of("blocks", "workstations", "lighting", "redstone")) FAMILY.put(c, "building");
        for (String c : List.of("minerals", "gems")) FAMILY.put(c, "minerals");
        for (String c : List.of("weapons", "armor", "tools", "trinkets")) FAMILY.put(c, "gear");
        for (String c : List.of("food", "farming", "potions")) FAMILY.put(c, "provisions");
        FAMILY.put("books", "books");
        FAMILY.put("misc", "misc");
    }

    public static String family(String category) { return category == null ? null : FAMILY.getOrDefault(category, category); }

    /**
     * How well a chest suits an item, 0 = never. chestCat is the chest's label or theme (null if it has neither).
     * Exact category beats family; a chest already holding the exact item gets a small bonus, and on its own
     * (with no fitting purpose) only counts as a last resort.
     */
    public static int fit(String chestCat, boolean labelled, String itemCat, boolean holdsSame) {
        if (chestCat != null && chestCat.equals(itemCat)) return labelled ? (holdsSame ? 100 : 90) : (holdsSame ? 80 : 70);
        if (chestCat != null && Objects.equals(family(chestCat), family(itemCat))) return 50;
        if (labelled) return 0;                       // a labelled chest is for its label only
        return holdsSame ? 40 : 0;
    }

    private static final Set<String> BOOK = Set.of("book", "books", "tome", "scroll", "grimoire", "codex", "manual", "journal", "spellbook", "lexicon", "almanac");
    private static final Set<String> TRINKET = Set.of("ring", "amulet", "necklace", "talisman", "charm", "belt", "pendant", "bracelet", "trinket", "anklet", "brooch", "circlet");
    private static final Set<String> POTION = Set.of("potion", "flask", "elixir", "tonic", "draught", "brew");
    private static final Set<String> GEM = Set.of("gem", "gems", "diamond", "emerald", "sapphire", "ruby", "topaz", "opal", "peridot", "jade", "onyx", "garnet", "citrine", "tanzanite");
    private static final Set<String> MINERAL = Set.of("ore", "ingot", "nugget", "raw", "dust", "shard", "crystal", "coal", "quartz", "amethyst", "gunpowder", "sulfur", "saltpeter", "alloy", "scrap", "lapis", "redstone", "glowstone");
    private static final Set<String> LIGHT = Set.of("torch", "lantern", "lamp", "candle", "chandelier", "sconce", "campfire_lantern", "brazier");
    private static final Set<String> DECOR = Set.of("sign", "banner", "painting", "frame", "carpet", "curtain", "plush", "statue", "figurine", "vase", "wreath");
    private static final Set<String> STATION = Set.of("table", "bench", "anvil", "furnace", "smelter", "altar", "station", "press", "mixer", "machine",
            "generator", "crusher", "grinder", "kiln", "oven", "stove", "workbench", "cauldron", "loom", "forge", "enchanter", "infuser", "pedestal", "basin", "depot", "bearing", "deployer", "drill", "saw", "spout", "funnel", "chute");
    private static final Set<String> FURNITURE = Set.of("chair", "sofa", "couch", "desk", "drawer", "wardrobe", "shelf", "cabinet", "stool", "counter", "bookshelf", "nightstand", "bench_seat");
    private static final Set<String> FARM = Set.of("seed", "seeds", "sapling", "spore", "spores", "bulb", "sprout", "seedling", "cutting");

    /** The category id for a stack. */
    public static String category(ItemStack s) {
        Item item = s.getItem();
        var id = ForgeRegistries.ITEMS.getKey(item);
        String path = id == null ? "" : id.getPath();
        Set<String> w = new HashSet<>(Arrays.asList(path.split("_")));
        Block block = item instanceof BlockItem bi ? bi.getBlock() : null;

        // books and spells
        if (item instanceof EnchantedBookItem || item instanceof BookItem || item instanceof WritableBookItem
                || item instanceof WrittenBookItem || item instanceof KnowledgeBookItem || (block == null && any(w, BOOK))) return "books";
        // gear
        if (item instanceof ArmorItem || item instanceof ShieldItem || item instanceof ElytraItem || item instanceof HorseArmorItem
                || w.contains("helmet") || w.contains("chestplate") || w.contains("leggings") || w.contains("boots")) return block == null ? "armor" : "blocks";
        if (item instanceof SwordItem || item instanceof ProjectileWeaponItem || item instanceof TridentItem || item instanceof ArrowItem) return "weapons";
        if (item instanceof DiggerItem || item instanceof ShearsItem || item instanceof FishingRodItem || item instanceof FlintAndSteelItem
                || item instanceof HoeItem || item instanceof BrushItem || item instanceof SpyglassItem || item instanceof CompassItem) return "tools";
        if (block == null && (any(w, TRINKET) || w.contains("totem") || s.getTags().anyMatch(t -> t.location().getNamespace().equals("curios")))) return "trinkets";
        if (block == null && (w.contains("bait") || w.contains("bobber") || w.contains("lure") || w.contains("hook"))) return "tools";
        if (s.isDamageableItem() && block == null)
            return s.getAttributeModifiers(EquipmentSlot.MAINHAND).containsKey(Attributes.ATTACK_DAMAGE) ? "weapons" : "tools";
        if (item instanceof PotionItem || (block == null && any(w, POTION))) return "potions";
        // gems before minerals; amethyst, lapis and quartz are minerals here
        if (s.is(Tags.Items.GEMS_DIAMOND) || s.is(Tags.Items.GEMS_EMERALD) || (block == null && any(w, GEM) && !w.contains("dust"))) return "gems";
        if (s.is(Tags.Items.INGOTS) || s.is(Tags.Items.NUGGETS) || s.is(Tags.Items.RAW_MATERIALS) || s.is(Tags.Items.ORES)
                || s.is(Tags.Items.STORAGE_BLOCKS) || s.is(Tags.Items.DUSTS) || s.is(Tags.Items.GEMS) || s.is(Tags.Items.GUNPOWDER)
                || s.is(ItemTags.COALS) || (block != null && (w.contains("ore") || w.contains("cluster") || w.contains("bud") && w.contains("amethyst")))) return "minerals";
        if (s.isEdible()) {
            // rotten flesh, spider eyes, pufferfish: edible, but nobody keeps them with the food
            var fp = s.getFoodProperties(null);
            boolean bad = fp != null && fp.getEffects().stream().anyMatch(e -> e.getSecond() >= 0.5f
                    && e.getFirst().getEffect().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL);
            return bad ? "misc" : "food";
        }
        if (block == null && any(w, MINERAL)) return "minerals";
        if (s.is(Tags.Items.SEEDS) || s.is(Tags.Items.CROPS) || s.is(ItemTags.SAPLINGS) || s.is(ItemTags.FLOWERS) || any(w, FARM)) return "farming";
        if (block == null) {
            if (item instanceof MinecartItem || item instanceof BoatItem || item instanceof SaddleItem) return "redstone";   // redstone and transport
            if (w.contains("essence") || w.contains("agglomeratio") || w.contains("ingot") || w.contains("plate") && w.contains("metal")) return "minerals";
            if (item instanceof SignItem || item instanceof HangingSignItem || item instanceof BannerItem || item instanceof HangingEntityItem
                    || item instanceof ArmorStandItem) return "lighting";
            return "misc";
        }
        // placeable things
        if (s.is(ItemTags.RAILS) || block instanceof DiodeBlock || block instanceof RedstoneTorchBlock || block instanceof LeverBlock
                || block instanceof ButtonBlock || block instanceof BasePressurePlateBlock || block instanceof net.minecraft.world.level.block.piston.PistonBaseBlock
                || block instanceof ObserverBlock || block instanceof DispenserBlock || block instanceof HopperBlock
                || block instanceof TargetBlock || block instanceof DaylightDetectorBlock || block instanceof RedstoneLampBlock
                || block instanceof TripWireHookBlock || block instanceof NoteBlock || block instanceof TntBlock || block instanceof RedStoneWireBlock
                || w.contains("redstone") || w.contains("rail")) return "redstone";
        if (block instanceof CraftingTableBlock || block instanceof EnchantmentTableBlock || block instanceof AnvilBlock
                || block instanceof AbstractFurnaceBlock || block instanceof GrindstoneBlock || block instanceof StonecutterBlock
                || block instanceof LoomBlock || block instanceof BrewingStandBlock || block instanceof BeaconBlock
                || block instanceof LecternBlock || block instanceof ComposterBlock || block instanceof CampfireBlock
                || block instanceof CauldronBlock || block instanceof AbstractCauldronBlock || block instanceof JukeboxBlock
                || block instanceof RespawnAnchorBlock || block instanceof ConduitBlock || block instanceof EndPortalFrameBlock) return "workstations";
        boolean full = fullCube(block);
        if (block instanceof TorchBlock || block instanceof LanternBlock || block instanceof CandleBlock || block instanceof SignBlock
                || block instanceof BannerBlock || block instanceof FlowerPotBlock || block instanceof SkullBlock || block instanceof BellBlock
                || block instanceof EndRodBlock || block instanceof CarpetBlock || block instanceof ChainBlock || block instanceof LadderBlock
                || any(w, LIGHT) || any(w, DECOR) || (!full && light(block) > 0)) return "lighting";
        // furniture is decoration, even a "table"
        if (id != null && id.getNamespace().equals("mcwfurnitures") || any(w, FURNITURE)) return "lighting";
        if (any(w, STATION) && !w.contains("chiseled")) return "workstations";
        if (!full && block.defaultBlockState().getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty()) return "misc";   // kelp, vines and other loose plants
        return "blocks";
    }

    private static boolean any(Set<String> words, Set<String> set) {
        for (String x : words) if (set.contains(x)) return true;
        return false;
    }

    private static boolean fullCube(Block b) {
        try { return b.defaultBlockState().isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO); }
        catch (RuntimeException e) { return true; }
    }

    @SuppressWarnings("deprecation")
    private static int light(Block b) {
        try { BlockState st = b.defaultBlockState(); return st.getLightEmission(); }
        catch (RuntimeException e) { return 0; }
    }
}
