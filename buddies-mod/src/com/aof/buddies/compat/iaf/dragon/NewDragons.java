package com.aof.buddies.compat.iaf.dragon;

import com.github.alexthe666.iceandfire.entity.DragonType;
import com.github.alexthe666.iceandfire.entity.EntityDragonBase;
import com.github.alexthe666.iceandfire.entity.EntityDragonEgg;
import com.github.alexthe666.iceandfire.entity.IafEntityRegistry;
import com.github.alexthe666.iceandfire.entity.tile.IafTileEntityRegistry;
import com.github.alexthe666.iceandfire.item.ItemDragonArmor.DragonArmorType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Our dragon types on Ice and Fire's dragon, and the full set of things Ice and Fire gives each of its own types
 * (docs/dragons/build-plan.md). Only touched when Ice and Fire is installed (IafConfig.present()).
 */
public final class NewDragons {
    /** Its own type, so none of Ice and Fire's fire, ice or lightning checks apply to it (see docs/dragons/iaf-type-audit.md). */
    public static final DragonType DUNE = DragonKind.DUNE.type;

    /** Registered under Ice and Fire's name (owner, 27 Dec: Jade and JEI should say Ice and Fire, like its own dragons).
     *  Forge logs one "alternative prefix" warning per registry for this; that's expected. */
    static final String NS = "iceandfire";
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, NS);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, NS);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, NS);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, NS);
    private static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.FEATURES, NS);

    /** The Dune dragon's breath: sand in the eyes, a sandy haze that shortens your view (owner, 27 Dec: Blindness was far
     *  too strong, about a quarter of it). The haze itself is drawn by NewDragonsClient. */
    public static final RegistryObject<MobEffect> SAND_BLIND = EFFECTS.register("sand_blind", () -> new MobEffect(MobEffectCategory.HARMFUL, 0xD8C08A) {});
    // the same size, tracking and update rate Ice and Fire gives its own dragons
    public static final RegistryObject<EntityType<EntityNewDragon.Dune>> DUNE_DRAGON = dragon("dune", EntityNewDragon.Dune::new);
    public static final RegistryObject<EntityType<EntityNewDragon.Astral>> ASTRAL_DRAGON = dragon("astral", EntityNewDragon.Astral::new);
    public static final RegistryObject<EntityType<EntityNewDragon.Thorn>> THORN_DRAGON = dragon("thorn", EntityNewDragon.Thorn::new);
    public static final RegistryObject<EntityType<EntityNewDragon.Umbral>> UMBRAL_DRAGON = dragon("umbral", EntityNewDragon.Umbral::new);
    private static <T extends EntityNewDragon> RegistryObject<EntityType<T>> dragon(String id, EntityType.EntityFactory<T> f) {
        return ENTITIES.register(id + "_dragon", () -> EntityType.Builder.of(f, MobCategory.CREATURE).sized(.78f, 1.2f).setTrackingRange(256).updateInterval(10).build(NS + ":" + id + "_dragon"));
    }
    /** Our eggs, one entity for every type and colour (like Ice and Fire's dragon_egg), the same size as Ice and Fire's. */
    public static final RegistryObject<EntityType<EntityNewDragonEgg>> EGG = ENTITIES.register("new_dragon_egg",
            () -> EntityType.Builder.<EntityNewDragonEgg>of(EntityNewDragonEgg::new, MobCategory.MISC).sized(.45f, .55f).fireImmune().build(NS + ":new_dragon_egg"));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> DUNE_ROOST = FEATURES.register("dune_dragon_roost", () -> new WorldGenNewDragonRoosts(NoneFeatureConfiguration.CODEC, DragonKind.DUNE));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> ASTRAL_ROOST = FEATURES.register("astral_dragon_roost", () -> new WorldGenNewDragonRoosts(NoneFeatureConfiguration.CODEC, DragonKind.ASTRAL));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> THORN_ROOST = FEATURES.register("thorn_dragon_roost", () -> new WorldGenNewDragonRoosts(NoneFeatureConfiguration.CODEC, DragonKind.THORN));
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> UMBRAL_CAVE = FEATURES.register("umbral_dragon_cave", () -> new WorldGenUmbralDragonCave(NoneFeatureConfiguration.CODEC));

    public static EntityType<? extends EntityDragonBase> entity(DragonKind k) {
        if (k == DragonKind.ASTRAL) return ASTRAL_DRAGON.get();
        if (k == DragonKind.THORN) return THORN_DRAGON.get();
        if (k == DragonKind.UMBRAL) return UMBRAL_DRAGON.get();
        return DUNE_DRAGON.get();
    }
    private static final List<RegistryObject<Item>> TAB = new java.util.ArrayList<>();
    private static final Map<DragonKind, List<Runnable>> REPAIR = new HashMap<>();

    static { for (DragonKind k : DragonKind.ALL) registerSet(k); }

    private static RegistryObject<Item> item(String name, Supplier<Item> s) { RegistryObject<Item> r = ITEMS.register(name, s); TAB.add(r); return r; }
    private static RegistryObject<Block> block(String name, Supplier<Block> s, boolean inTab) {
        RegistryObject<Block> b = BLOCKS.register(name, s);
        RegistryObject<Item> i = ITEMS.register(name, () -> new BlockItem(b.get(), new Item.Properties()));
        if (inTab) TAB.add(i);
        return b;
    }

    /** Everything one type has, named the way Ice and Fire names its fire set (dragonsteel_fire_sword -> dragonsteel_dune_sword). */
    private static void registerSet(DragonKind k) {
        DragonItems.Set s = new DragonItems.Set(k); DragonItems.SETS.put(k, s);
        String id = k.id;
        item("spawn_egg_" + id + "_dragon", () -> new ForgeSpawnEggItem(() -> entity(k), k.eggColour1, k.eggColour2, new Item.Properties()));
        for (int c = 0; c < k.colours.size(); c++) {
            String col = k.colours.get(c); int ci = c;
            s.eggs.add(item("dragonegg_" + col, () -> new DragonItems.Egg(k, ci)));
            s.scales.add(item("dragonscales_" + col, () -> new DragonItems.Scales(k, col)));
            s.scaleBlocks.add(block("dragonscale_" + col, () -> new DragonItems.ScaleBlock(k, col), true));
            var mat = DragonItems.scaleArmour(k, col);
            for (ArmorItem.Type slot : ArmorItem.Type.values())
                item("armor_" + col + "_" + slot.getName(), () -> new DragonItems.ScaleArmour(k, col, mat, slot));
            RegistryObject<Item> scale = s.scales.get(c);
            REPAIR.computeIfAbsent(k, x -> new java.util.ArrayList<>()).add(() -> mat.setRepairMaterial(Ingredient.of(scale.get())));
        }
        s.blood = item(id + "_dragon_blood", () -> new Item(new Item.Properties()));
        s.heart = item(id + "_dragon_heart", () -> new Item(new Item.Properties()));
        s.flesh = item(id + "_dragon_flesh", () -> new DragonItems.Flesh(k));
        s.skull = item("dragon_skull_" + id, () -> new DragonItems.Skull(k));
        s.crystal = item("summoning_crystal_" + id, () -> new DragonItems.Crystal(k));
        s.stew = item(id + "_stew", () -> new Item(new Item.Properties().stacksTo(1).craftRemainder(net.minecraft.world.item.Items.BOWL)));
        s.boneSword = item("dragonbone_sword_" + id, () -> new DragonItems.BoneSword(k, DragonItems.boneTier(k)));
        // dragonsteel: ingot, block, tools, armour, dragon armour
        s.ingot = item("dragonsteel_" + id + "_ingot", () -> new Item(new Item.Properties()));
        s.steelBlock = block("dragonsteel_" + id + "_block", DragonItems::steelBlock, true);
        Supplier<Item> ingot = () -> s.ingot.get();
        net.minecraft.world.item.Tier[] tier = new net.minecraft.world.item.Tier[1];
        Supplier<net.minecraft.world.item.Tier> t = () -> { if (tier[0] == null) tier[0] = DragonItems.steelTier(k, ingot); return tier[0]; };
        item("dragonsteel_" + id + "_sword", () -> new DragonItems.SteelSword(k, t.get()));
        item("dragonsteel_" + id + "_pickaxe", () -> new DragonItems.SteelPickaxe(k, t.get()));
        item("dragonsteel_" + id + "_axe", () -> new DragonItems.SteelAxe(k, t.get()));
        item("dragonsteel_" + id + "_shovel", () -> new DragonItems.SteelShovel(k, t.get()));
        item("dragonsteel_" + id + "_hoe", () -> new DragonItems.SteelHoe(k, t.get()));
        var steel = DragonItems.steelArmour(k);
        REPAIR.get(k).add(() -> steel.setRepairMaterial(Ingredient.of(s.ingot.get())));
        int i = 0;
        for (ArmorItem.Type slot : ArmorItem.Type.values()) { int idx = i++;
            item("dragonsteel_" + id + "_" + slot.getName(), () -> new DragonItems.SteelArmour(k, steel, idx, slot)); }
        for (String part : new String[]{"head", "neck", "body", "tail"})       // armour for a dragon, Ice and Fire's own item
            item("dragonarmor_dragonsteel_" + id + "_" + part, () -> dragonArmour(k, part));
        // the forge
        s.bricks = block("dragonforge_" + id + "_brick", () -> new DragonItems.ForgeBricks(k), true);
        s.coreOff = block("dragonforge_" + id + "_core_disabled", () -> new DragonItems.ForgeCore(k, false), true);
        s.core = block("dragonforge_" + id + "_core", () -> new DragonItems.ForgeCore(k, true), false);
        s.input = block("dragonforge_" + id + "_input", () -> new DragonItems.ForgeInput(k), true);
    }

    /** Ice and Fire's dragonsteel dragon armour, which it numbers by its own armour list; ours draw with our textures. */
    private static Item dragonArmour(DragonKind k, String part) {
        int slot = switch (part) { case "head" -> 0; case "neck" -> 1; case "body" -> 2; default -> 3; };
        return new DragonArmour(k, part, slot);
    }
    /** Ice and Fire's dragon armour item, of the dragonsteel kind for the body our type borrows (so it protects the same);
     *  IafDragonArmorLayerMixin draws it with our type's colours. Its name comes from Ice and Fire's own naming rule. */
    public static class DragonArmour extends com.github.alexthe666.iceandfire.item.ItemDragonArmor {
        public final DragonKind kind; public final String part;
        DragonArmour(DragonKind k, String part, int slot) {
            super(k.body == DragonKind.Body.ICE ? DragonArmorType.ICE : k.body == DragonKind.Body.LIGHTNING ? DragonArmorType.LIGHTNING : DragonArmorType.FIRE, slot);
            this.kind = k; this.part = part;
        }
    }

    public static void init(IEventBus mod) {
        ENTITIES.register(mod); ITEMS.register(mod); BLOCKS.register(mod); EFFECTS.register(mod); FEATURES.register(mod);
        mod.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey().location().equals(new ResourceLocation(NS, "items"))) for (RegistryObject<Item> i : TAB) e.accept(i);
        });
        mod.addListener((EntityAttributeCreationEvent e) -> {
            for (DragonKind k : DragonKind.ALL) e.put(entity(k), EntityDragonBase.bakeAttributes().build());
            e.put(EGG.get(), EntityDragonEgg.bakeAttributes().build());
        });
        mod.addListener((FMLCommonSetupEvent e) -> e.enqueueWork(NewDragons::setup));
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(DragonTestCommand::register);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(DragonBreathArmour::onHurt);
    }

    /** After registration: repair items for the armour materials, and our forge blocks accepted by Ice and Fire's forge
     *  block entities (a block entity type lists the blocks it may sit in; ours are added to Ice and Fire's lists). */
    private static void setup() {
        REPAIR.values().forEach(l -> l.forEach(Runnable::run));
        addValid(IafTileEntityRegistry.DRAGONFORGE_CORE.get(), b -> b instanceof DragonItems.ForgeCore);
        addValid(IafTileEntityRegistry.DRAGONFORGE_INPUT.get(), b -> b instanceof DragonItems.ForgeInput);
        addValid(IafTileEntityRegistry.DRAGONFORGE_BRICK.get(), b -> b instanceof DragonItems.ForgeBricks);
    }
    private static void addValid(BlockEntityType<?> type, java.util.function.Predicate<Block> ours) {
        try {
            java.lang.reflect.Field f = ObfuscationReflectionHelper.findField(BlockEntityType.class, "f_58915_");
            @SuppressWarnings("unchecked") Set<Block> now = new HashSet<>((Set<Block>) f.get(type));
            for (Block b : ForgeRegistries.BLOCKS) if (ours.test(b)) now.add(b);
            f.set(type, java.util.Collections.unmodifiableSet(now));
        } catch (Exception ex) { com.aof.buddies.BuddiesMod.LOG.warn("Couldn't add our dragon forge blocks to {}: {}", ForgeRegistries.BLOCK_ENTITY_TYPES.getKey(type), ex.toString()); }
    }
    private NewDragons() {}
}
