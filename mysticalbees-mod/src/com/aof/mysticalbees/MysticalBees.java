package com.aof.mysticalbees;

import com.aof.mysticalbees.net.MBNetwork;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

import java.util.List;

@Mod(MysticalBees.MODID)
public class MysticalBees {
    public static final String MODID = "mysticalbees";
    public static final Logger LOG = LogUtils.getLogger();

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, MODID);
    /** The sparkle a Thriving crop gives off (garden/GardenFx, client/ThriveGlintParticle). */
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> THRIVE_GLINT =
            PARTICLES.register("thrive_glint", () -> new net.minecraft.core.particles.SimpleParticleType(false) {});
    /** Sleepyhead's drifting "Z" (batch 3; client/SleepZParticle). */
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> SLEEP_Z =
            PARTICLES.register("sleep_z", () -> new net.minecraft.core.particles.SimpleParticleType(false) {});   // {}: the constructor is protected without Forge's access transformer

    public static final DeferredRegister<net.minecraft.world.level.block.entity.BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, MODID);

    // The Garden Post and the charms that hang on it (garden/Charms).
    public static final RegistryObject<Block> GARDEN_POST = BLOCKS.register("garden_post", com.aof.mysticalbees.garden.GardenPostBlock::new);
    public static final RegistryObject<Item> GARDEN_POST_ITEM = ITEMS.register("garden_post",
            () -> new TipBlockItem(GARDEN_POST.get(), new Item.Properties(), "tooltip.mysticalbees.garden_post"));
    public static final RegistryObject<net.minecraft.world.level.block.entity.BlockEntityType<com.aof.mysticalbees.garden.GardenPostBlockEntity>> GARDEN_POST_BE =
            BLOCK_ENTITIES.register("garden_post", () -> net.minecraft.world.level.block.entity.BlockEntityType.Builder
                    .of(com.aof.mysticalbees.garden.GardenPostBlockEntity::new, GARDEN_POST.get()).build(null));
    public static final RegistryObject<Item> HONEYCOMB_WREATH = ITEMS.register("honeycomb_wreath",
            () -> new TipItem(new Item.Properties().stacksTo(16), "tooltip.mysticalbees.honeycomb_wreath"));
    public static final RegistryObject<Item> BLOOM_BUNDLE = ITEMS.register("bloom_bundle",
            () -> new TipItem(new Item.Properties().stacksTo(16), "tooltip.mysticalbees.bloom_bundle"));
    // rework batch 1 (owner, 27 Dec): stronger tiers made with set pollens, and charms for farming in general
    public static final RegistryObject<Item> GREATER_HONEYCOMB_WREATH = charm("greater_honeycomb_wreath", Rarity.UNCOMMON);
    public static final RegistryObject<Item> GREATER_BLOOM_BUNDLE = charm("greater_bloom_bundle", Rarity.UNCOMMON);
    public static final RegistryObject<Item> SEASON_CHARM = charm("season_charm", Rarity.COMMON);
    public static final RegistryObject<Item> ORCHARD_CHARM = charm("orchard_charm", Rarity.COMMON);
    public static final RegistryObject<Item> REED_CHARM = charm("reed_charm", Rarity.COMMON);
    public static final RegistryObject<Item> SHEPHERDS_CHARM = charm("shepherds_charm", Rarity.COMMON);
    public static final RegistryObject<Item> HERBALISTS_CHARM = charm("herbalists_charm", Rarity.COMMON);
    public static final RegistryObject<Item> RICH_SOIL_CHARM = charm("rich_soil_charm", Rarity.COMMON);
    /** Essence Charms, Inferium (tier 1) to Insanium (tier 6); Insanium only with Mystical Agradditions. */
    public static final List<RegistryObject<Item>> ESSENCE_CHARMS = essenceCharms();
    public static final RegistryObject<Item> BLOOM_POLLEN = ITEMS.register("bloom_pollen",
            () -> new TipItem(new Item.Properties(), "tooltip.mysticalbees.bloom_pollen"));
    public static final RegistryObject<Item> CHARGED_POLLEN = ITEMS.register("charged_pollen",
            () -> new TipItem(new Item.Properties().rarity(Rarity.UNCOMMON), "tooltip.mysticalbees.charged_pollen"));
    // phase 4's set hybrids: each drops its pollen at a Thriving harvest, an ingredient in that set's ingot (rework batch 2)
    public static final RegistryObject<Item> SMOULDER_POLLEN = simple("smoulder_pollen", Rarity.UNCOMMON);
    public static final RegistryObject<Item> HOARFROST_POLLEN = simple("hoarfrost_pollen", Rarity.UNCOMMON);
    public static final RegistryObject<Item> MOSS_POLLEN = simple("moss_pollen", Rarity.UNCOMMON);
    public static final RegistryObject<Item> DUSK_POLLEN = simple("dusk_pollen", Rarity.RARE);

    // The Meadow Bee (phase 2 of the 17 Dec reboot): its comb, its pollen and its spawn egg
    public static final RegistryObject<Item> MEADOW_COMB = ITEMS.register("meadow_comb",
            () -> new TipItem(new Item.Properties(), "tooltip.mysticalbees.meadow_comb"));
    public static final RegistryObject<Item> WILD_POLLEN = ITEMS.register("wild_pollen",
            () -> new com.aof.mysticalbees.species.WildPollenItem(new Item.Properties()));
    public static final RegistryObject<Item> MEADOW_BEE_SPAWN_EGG = ITEMS.register("meadow_bee_spawn_egg",
            () -> new net.minecraftforge.common.ForgeSpawnEggItem(com.aof.mysticalbees.species.MBEntities.MEADOW_BEE, 0xf2d677, 0x7c5d9e, new Item.Properties()));

    // Hybrid flowers: the Nursery Bee breeds on Honeybloom; the set hybrids' flowers are decor and bee flowers. Crafted from 1 crop essence + 1 dandelion.
    public static final RegistryObject<Block> HONEYBLOOM_FLOWER = flower("honeybloom_flower");
    public static final RegistryObject<Block> STORMBLOOM_FLOWER = flower("stormbloom_flower");
    public static final RegistryObject<Block> CINDERBLOOM_FLOWER = flower("cinderbloom_flower");
    public static final RegistryObject<Block> RIMEBLOOM_FLOWER = flower("rimebloom_flower");
    public static final RegistryObject<Block> MOSSBLOOM_FLOWER = flower("mossbloom_flower");
    public static final RegistryObject<Block> DUSKSHADE_FLOWER = flower("duskshade_flower");

    // Comb products (Centrifuge).
    public static final RegistryObject<Item> NURSERY_WAX = simple("nursery_wax", Rarity.COMMON);

    // Phase 5 set ingots (Mystical Agriculture Infusion Altar).
    public static final RegistryObject<Item> STORMFORGED_INGOT = simple("stormforged_ingot", Rarity.EPIC);
    public static final RegistryObject<Item> SOULFORGED_INGOT = simple("soulforged_ingot", Rarity.EPIC);

    public static final RegistryObject<Item> STORMFORGED_HELMET = ITEMS.register("stormforged_helmet", com.aof.mysticalbees.storm.StormArmor.Helmet::new);
    public static final RegistryObject<Item> STORMFORGED_CHESTPLATE = ITEMS.register("stormforged_chestplate", com.aof.mysticalbees.storm.StormArmor.Chestplate::new);
    public static final RegistryObject<Item> STORMFORGED_LEGGINGS = ITEMS.register("stormforged_leggings", com.aof.mysticalbees.storm.StormArmor.Leggings::new);
    public static final RegistryObject<Item> STORMFORGED_BOOTS = ITEMS.register("stormforged_boots", com.aof.mysticalbees.storm.StormArmor.Boots::new);
    public static final RegistryObject<Item> STORMFORGED_SHIELD = ITEMS.register("stormforged_shield", () -> new com.aof.mysticalbees.sets.SetShield(com.aof.mysticalbees.sets.SetRules.SetId.STORM, "tooltip.mysticalbees.stormforged_shield"));
    public static final RegistryObject<Item> THUNDERSTRIKE_HAMMER = ITEMS.register("thunderstrike_hammer", com.aof.mysticalbees.storm.ThunderHammer::new);
    public static final RegistryObject<Item> TEMPEST_SPEAR = ITEMS.register("tempest_spear", com.aof.mysticalbees.storm.TempestSpear::new);
    public static final RegistryObject<Item> STORMCALLER_STAFF = ITEMS.register("stormcaller_staff", com.aof.mysticalbees.storm.StormcallerStaff::new);

    public static final RegistryObject<Item> SOULFORGED_HELMET = ITEMS.register("soulforged_helmet", com.aof.mysticalbees.soul.SoulArmor.Helmet::new);
    public static final RegistryObject<Item> SOULFORGED_CHESTPLATE = ITEMS.register("soulforged_chestplate", com.aof.mysticalbees.soul.SoulArmor.Chestplate::new);
    public static final RegistryObject<Item> SOULFORGED_LEGGINGS = ITEMS.register("soulforged_leggings", com.aof.mysticalbees.soul.SoulArmor.Leggings::new);
    public static final RegistryObject<Item> SOULFORGED_BOOTS = ITEMS.register("soulforged_boots", com.aof.mysticalbees.soul.SoulArmor.Boots::new);
    public static final RegistryObject<Item> SOUL_SCYTHE = ITEMS.register("soul_scythe", com.aof.mysticalbees.soul.SoulScythe::new);
    public static final RegistryObject<Item> GRAVECALLER_STAFF = ITEMS.register("gravecaller_staff", com.aof.mysticalbees.soul.GravecallerStaff::new);
    public static final RegistryObject<Item> WAILING_BOW = ITEMS.register("wailing_bow", com.aof.mysticalbees.soul.WailingBow::new);
    public static final RegistryObject<Item> BONE_WARD = ITEMS.register("bone_ward", () -> new com.aof.mysticalbees.sets.SetShield(com.aof.mysticalbees.sets.SetRules.SetId.SOUL, "tooltip.mysticalbees.bone_ward"));

    public static final RegistryObject<Item> STORM_CHARGE = ITEMS.register("storm_charge",
            () -> new TipItem(new Item.Properties().rarity(Rarity.UNCOMMON), "tooltip.mysticalbees.storm_charge"));
    public static final RegistryObject<Item> STORMCHARGED_ARROW = ITEMS.register("stormcharged_arrow",
            () -> new com.aof.mysticalbees.storm.StormchargedArrowItem(new Item.Properties()));

    private static RegistryObject<Item> simple(String name, Rarity r) {
        return ITEMS.register(name, () -> new TipItem(new Item.Properties().rarity(r), "tooltip.mysticalbees." + name));
    }

    private static List<RegistryObject<Item>> essenceCharms() {
        List<RegistryObject<Item>> out = new java.util.ArrayList<>();
        String[] tiers = {"inferium", "prudentium", "tertium", "imperium", "supremium", "insanium"};
        Rarity[] rarity = {Rarity.COMMON, Rarity.COMMON, Rarity.UNCOMMON, Rarity.UNCOMMON, Rarity.RARE, Rarity.EPIC};
        for (int t = 0; t < tiers.length; t++) {
            if (t == 5 && !net.minecraftforge.fml.ModList.get().isLoaded("mysticalagradditions")) break;
            Rarity r = rarity[t];
            out.add(ITEMS.register(tiers[t] + "_charm", () -> new TipItem(new Item.Properties().stacksTo(16).rarity(r), "tooltip.mysticalbees.essence_charm")));
        }
        return List.copyOf(out);
    }

    private static RegistryObject<Block> flower(String name) {
        RegistryObject<Block> b = BLOCKS.register(name, () -> new net.minecraft.world.level.block.FlowerBlock(
                () -> net.minecraft.world.effect.MobEffects.GLOWING, 5,
                net.minecraft.world.level.block.state.BlockBehaviour.Properties.copy(net.minecraft.world.level.block.Blocks.DANDELION)));
        ITEMS.register(name, () -> new TipBlockItem(b.get(), new Item.Properties(), "tooltip.mysticalbees.hybrid_flower"));
        return b;
    }

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.mysticalbees"))
            .icon(() -> new ItemStack(BLOOM_POLLEN.get()))
            .displayItems((params, out) -> {
                ITEMS.getEntries().forEach(i -> { if (com.aof.mysticalbees.species.SpeciesItems.shown(i.get())) out.accept(i.get().getDefaultInstance()); });
                // the hybrids' seeds and essences (registered by Mystical Agriculture)
                for (String c : BeeList.HYBRIDS)
                    for (String suffix : new String[]{"_seeds", "_essence"}) {
                        Item it = ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("mysticalagriculture", c + suffix));
                        if (it != null && it != net.minecraft.world.item.Items.AIR) out.accept(it);
                    }
                // a spawn egg for every Mystical Bees bee, in Productive Bees' own egg style and colours
                Item egg = ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("productivebees", "spawn_egg_configurable_bee"));
                if (egg != null && egg != net.minecraft.world.item.Items.AIR)
                    for (String b : BeeList.BEES) {
                        ItemStack st = new ItemStack(egg);
                        net.minecraft.nbt.CompoundTag et = new net.minecraft.nbt.CompoundTag();
                        et.putString("type", MODID + ":" + b);
                        st.getOrCreateTag().put("EntityTag", et);
                        out.accept(st);
                    }
            }).build());

    public MysticalBees() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        com.aof.mysticalbees.species.SpeciesItems.init();   // batch 1 bees and items, listed before the registers go on the bus
        com.aof.mysticalbees.swarm.Swarms.init();           // the swarm block, likewise
        com.aof.mysticalbees.altar.HiveAltar.init();        // the Hive Altar (phase 5), likewise
        com.aof.mysticalbees.shrine.Shrine.init();          // the bee shrine (rework batch 3), likewise
        com.aof.mysticalbees.decor.Decor.init();            // phase 4's beeswax blocks, candles and lantern, likewise
        com.aof.mysticalbees.decor.DecorBlocks.init();      // rework batch 7's building blocks
        com.aof.mysticalbees.decor.work.Work.init();         // rework batch 7's working decor
        com.aof.mysticalbees.nests.WildNest.register(bus);   // lists the nests' entries before the shared registers go on the bus
        com.aof.mysticalbees.dragon.Dragonblooms.init();      // rework batch 6: the Dragonblooms and their seeds
        com.aof.mysticalbees.dragon.Dragon.register(bus);     // rework batch 5: dragon templates; lists its items and loot before Ancient registers LOOT
        com.aof.mysticalbees.ancient.Ancient.register(bus);   // phase 6: lists its items before the shared registers go on the bus
        com.aof.mysticalbees.still.Still.register(bus);       // phase 7a: the Nectar Still and its tonics, likewise
        com.aof.mysticalbees.ember.Ember.register(bus);       // phase 7b: the Emberforged set and the Firebomb, likewise
        com.aof.mysticalbees.frost.Frost.register(bus);       // phase 7c: the Frostforged set, likewise
        com.aof.mysticalbees.verdant.Verdant.register(bus);   // phase 7d: the Verdantforged set, likewise
        BLOCKS.register(bus);
        ITEMS.register(bus);
        com.aof.mysticalbees.species.MBEntities.register(bus);
        if (net.minecraftforge.fml.ModList.get().isLoaded("irons_spellbooks"))
            com.aof.mysticalbees.compat.irons.IronsSpells.register(bus);   // Raise Swarm (batch 3); Honey Trap, Pollen Burst, Stinger Volley (rework batch 8)
        if (net.minecraftforge.fml.ModList.get().isLoaded("ars_nouveau"))
            com.aof.mysticalbees.compat.ars.ArsCompat.register();          // Summon Swarm glyph, Thriving crops for the Agronomic Sourcelink (rework batch 8)
        TABS.register(bus);
        BLOCK_ENTITIES.register(bus);
        PARTICLES.register(bus);
        bus.addListener(this::setup);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, MBConfig.SPEC);
        MinecraftForge.EVENT_BUS.register(new ForgeEvents());
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.species.HiveCrops.class);
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.species.Migration.class);
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.species.HiveSurvey.class);   // 1.4.0 test worlds: Frost to Rime
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.garden.GardenEvents.class);
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.garden.CharmEvents.class);   // batch 1: farming charms
        MinecraftForge.EVENT_BUS.addListener(com.aof.mysticalbees.ancient.FieldNotes::wanderer);   // phase 6: Field Notes from the trader
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.ancient.NotesTrades.class);   // batch 8: Beekeeper trades, rare wild spawn eggs
        if (net.minecraftforge.fml.ModList.get().isLoaded("the_bumblezone"))
            MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.worlds.BumblezoneHatch.class);   // batch 9: wild bees from brood blocks
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.garden.GardenFx.class);
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.sets.SetMagic.class);
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.sets.Meters.class);             // sets: the five gauges
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.sets.SetGauges.class);           // sets: gauges fill from kills
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.dragon.Dragon.class);              // sets: dragon upgrades take breath damage off
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.dragon.DragonNests.class);         // batch 6: Dragon Bee Nests by stage 5 dragons
        MinecraftForge.EVENT_BUS.register(new com.aof.mysticalbees.storm.StormAbilities());
        MinecraftForge.EVENT_BUS.register(new com.aof.mysticalbees.storm.StormEffects());
        MinecraftForge.EVENT_BUS.register(new com.aof.mysticalbees.storm.StormSet());
        MinecraftForge.EVENT_BUS.register(new com.aof.mysticalbees.soul.SoulAbilities());       // Soulforged: Souls, sweep, wisps, Last Breath           // full set: dash, lightning, bee guard
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.species.jobs.HiveMarks.class);    // Ember guard, Echo quiet, Frost guard
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.species.jobs.JobEvents.class);    // the crop bees' jobs, Glow, Grave, Cinder
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.combos.StormField.class);          // batch 3's rare combinations
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.combos.ChargedAccelerators.class);
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.combos.MufflingCharm.class);
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.swarm.Swarms.class);               // wild swarms
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.flowers.EchoBloomBlock.class);     // phase 4: Echo Blooms sway
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> { bus.addListener(com.aof.mysticalbees.client.ClientSetup::init); bus.addListener(com.aof.mysticalbees.client.ClientSetup::layers);
                    bus.addListener(com.aof.mysticalbees.client.ClientSetup::layerDefinitions);
                    bus.addListener(com.aof.mysticalbees.client.ClientSetup::particles); bus.addListener(com.aof.mysticalbees.client.ClientSetup::renderers);
                    bus.addListener(com.aof.mysticalbees.client.ClientSetup::itemColors);
                    bus.addListener(com.aof.mysticalbees.client.ClientSetup::extraModels);
                    bus.addListener(com.aof.mysticalbees.client.MeterHud::register);
                    bus.addListener(com.aof.mysticalbees.client.FieldGuideClient::setup); });
        // the Field Guide opens in the shared AOF book screen (Patchouli's own stays as the classic option)
        com.aof.mysticalbees.books.BookOpener.intercept(new net.minecraft.resources.ResourceLocation("mysticalbees", "field_guide"));
    }

    private void setup(FMLCommonSetupEvent e) {
        e.enqueueWork(MBNetwork::init);
        e.enqueueWork(com.aof.mysticalbees.species.SpeciesItems::addPottedPlants);
    }

    /** A Garden Post charm: stacks to 16 and says what it does in its tooltip. */
    private static RegistryObject<Item> charm(String name, Rarity rarity) {
        return ITEMS.register(name, () -> new TipItem(new Item.Properties().stacksTo(16).rarity(rarity), "tooltip.mysticalbees." + name));
    }

    public static void tip(List<Component> list, String key) {
        list.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
    }

    public static class TipItem extends Item {
        private final String key;
        public TipItem(Properties p, String key) { super(p); this.key = key; }
        @Override
        public void appendHoverText(ItemStack stack, Level level, List<Component> list, TooltipFlag flag) { tip(list, key); }
    }

    public static class TipBlockItem extends BlockItem {
        private final String key;
        public TipBlockItem(Block b, Properties p, String key) { super(b, p); this.key = key; }
        @Override
        public void appendHoverText(ItemStack stack, Level level, List<Component> list, TooltipFlag flag) { tip(list, key); }
    }
}
