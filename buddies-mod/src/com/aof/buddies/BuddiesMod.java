package com.aof.buddies;

import com.aof.buddies.entity.BunnyCourierEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** AOF: Buddies and Bosses - the pack's own characters and bosses. */
@Mod(BuddiesMod.MODID)
public class BuddiesMod {
    public static final String MODID = "aof_buddies";
    public static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<net.minecraft.sounds.SoundEvent> SOUNDS = DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MODID);
    public static final RegistryObject<net.minecraft.sounds.SoundEvent> COURIER_HORN = SOUNDS.register("courier_horn",
            () -> net.minecraft.sounds.SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, "courier_horn")));
    // Leafy's voice: vanilla sounds re-pitched for a small creature (referenced, not copied), played from his real state
    public static final RegistryObject<net.minecraft.sounds.SoundEvent> LEAFY_CHIRP = sound("leafy.chirp"), LEAFY_HAPPY = sound("leafy.happy"),
            LEAFY_NERVOUS = sound("leafy.nervous"), LEAFY_SAD = sound("leafy.sad");
    private static RegistryObject<net.minecraft.sounds.SoundEvent> sound(String n) {
        return SOUNDS.register(n, () -> net.minecraft.sounds.SoundEvent.createVariableRangeEvent(new ResourceLocation(MODID, n)));
    }
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    /** The Bunny Courier: a little companion, about a block and a half tall with his ears. */
    public static final RegistryObject<EntityType<BunnyCourierEntity>> BUNNY_COURIER = ENTITIES.register("bunny_courier",
            () -> EntityType.Builder.of(BunnyCourierEntity::new, MobCategory.CREATURE)
                    .sized(0.6f, 1.3f).clientTrackingRange(10)
                    .build(new ResourceLocation(MODID, "bunny_courier").toString()));

    public static final RegistryObject<Item> BUNNY_COURIER_SPAWN_EGG = ITEMS.register("bunny_courier_spawn_egg",
            () -> new ForgeSpawnEggItem(BUNNY_COURIER, 0x3a3440, 0x1f6b6b, new Item.Properties()));

    /** The Gate Knight boss, ~5.5 blocks tall. */
    public static final RegistryObject<EntityType<com.aof.buddies.gateknight.entity.GateKnightEntity>> GATE_KNIGHT = ENTITIES.register("gate_knight",
            () -> EntityType.Builder.of(com.aof.buddies.gateknight.entity.GateKnightEntity::new, MobCategory.MONSTER)
                    .sized(1.7f, 5.5f).fireImmune().clientTrackingRange(16).updateInterval(2)
                    .build(new ResourceLocation(MODID, "gate_knight").toString()));

    public static final RegistryObject<Item> GATE_KNIGHT_SPAWN_EGG = ITEMS.register("gate_knight_spawn_egg",
            () -> new ForgeSpawnEggItem(GATE_KNIGHT, 0x141018, 0xA040FF, new Item.Properties()));

    /** The Leafy Traveler: a shy little wanderer with a big pack, about 1.5 blocks tall. */
    public static final RegistryObject<EntityType<com.aof.buddies.leafy.LeafyTravelerEntity>> LEAFY_TRAVELER = ENTITIES.register("leafy_traveler",
            () -> EntityType.Builder.of(com.aof.buddies.leafy.LeafyTravelerEntity::new, MobCategory.CREATURE)
                    .sized(0.7f, 1.45f).clientTrackingRange(10)
                    .build(new ResourceLocation(MODID, "leafy_traveler").toString()));

    public static final RegistryObject<Item> LEAFY_TRAVELER_SPAWN_EGG = ITEMS.register("leafy_traveler_spawn_egg",
            () -> new ForgeSpawnEggItem(LEAFY_TRAVELER, 0x5E8C3A, 0x8A5A2E, new Item.Properties()));

    /** Knights of the old kingdom: errant knights give bounties, sworn swords can be hired, deserters attack. */
    public static final RegistryObject<EntityType<com.aof.buddies.knights.KnightEntity>> ERRANT_KNIGHT = knight("errant_knight", MobCategory.CREATURE);
    public static final RegistryObject<EntityType<com.aof.buddies.knights.KnightEntity>> SWORN_KNIGHT = knight("sworn_knight", MobCategory.CREATURE);
    public static final RegistryObject<EntityType<com.aof.buddies.knights.KnightEntity>> DESERTER = knight("deserter", MobCategory.MONSTER);
    private static RegistryObject<EntityType<com.aof.buddies.knights.KnightEntity>> knight(String id, MobCategory cat) {
        return ENTITIES.register(id, () -> EntityType.Builder.<com.aof.buddies.knights.KnightEntity>of(com.aof.buddies.knights.KnightEntity::new, cat)
                .sized(0.6f, 1.95f).clientTrackingRange(10).build(new ResourceLocation(MODID, id).toString()));
    }
    public static final net.minecraftforge.registries.DeferredRegister<net.minecraft.world.level.levelgen.structure.StructureType<?>> STRUCTURE_TYPES =
            net.minecraftforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.STRUCTURE_TYPE, MODID);
    public static final net.minecraftforge.registries.DeferredRegister<net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType> STRUCTURE_PIECES =
            net.minecraftforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.STRUCTURE_PIECE, MODID);
    public static final RegistryObject<net.minecraft.world.level.levelgen.structure.StructureType<com.aof.buddies.world.BlendedStructure>> BLENDED =
            STRUCTURE_TYPES.register("blended", () -> () -> com.aof.buddies.world.BlendedStructure.CODEC);
    public static final RegistryObject<net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType> BLENDED_PIECE =
            STRUCTURE_PIECES.register("blended", () -> com.aof.buddies.world.BlendedPiece::new);
    public static final RegistryObject<EntityType<com.aof.buddies.world.SpawnMarker>> SPAWN_MARKER = ENTITIES.register("spawn_marker",
            () -> EntityType.Builder.<com.aof.buddies.world.SpawnMarker>of(com.aof.buddies.world.SpawnMarker::new, MobCategory.MISC)
                    .sized(.1f, .1f).clientTrackingRange(1).noSummon().build(new ResourceLocation(MODID, "spawn_marker").toString()));
    public static final RegistryObject<EntityType<com.aof.buddies.butterfly.ButterflyEntity>> BUTTERFLY = ENTITIES.register("butterfly",
            () -> EntityType.Builder.<com.aof.buddies.butterfly.ButterflyEntity>of(com.aof.buddies.butterfly.ButterflyEntity::new, MobCategory.AMBIENT)
                    .sized(.5f, .4f).clientTrackingRange(8).build(new ResourceLocation(MODID, "butterfly").toString()));
    public static final RegistryObject<Item> BUTTERFLY_SPAWN_EGG = ITEMS.register("butterfly_spawn_egg",
            () -> new ForgeSpawnEggItem(BUTTERFLY, 0x8E44C8, 0xE7A8F0, new Item.Properties()));
    public static final RegistryObject<Item> ERRANT_KNIGHT_SPAWN_EGG = ITEMS.register("errant_knight_spawn_egg",
            () -> new ForgeSpawnEggItem(ERRANT_KNIGHT, 0x8A8F99, 0xB8322C, new Item.Properties()));
    public static final RegistryObject<Item> SWORN_KNIGHT_SPAWN_EGG = ITEMS.register("sworn_knight_spawn_egg",
            () -> new ForgeSpawnEggItem(SWORN_KNIGHT, 0x8A8F99, 0x2F4FA8, new Item.Properties()));
    public static final RegistryObject<Item> DESERTER_SPAWN_EGG = ITEMS.register("deserter_spawn_egg",
            () -> new ForgeSpawnEggItem(DESERTER, 0x5A4A3A, 0x1A1A1E, new Item.Properties()));

    public static final RegistryObject<Item> TRAVELER_STAFF = ITEMS.register("traveler_staff",
            () -> new com.aof.buddies.leafy.TravelerStaffItem(new Item.Properties()));

    public static final RegistryObject<Item> SORTING_CHARM = ITEMS.register("sorting_charm",
            () -> new com.aof.buddies.leafy.SortingCharmItem(new Item.Properties()));

    /** Quest reward crates: common, rare, epic, legendary (quests/RewardCrateItem). */
    public static final java.util.Map<String, RegistryObject<Item>> CRATES = new java.util.LinkedHashMap<>();
    static {
        for (var t : com.aof.buddies.quests.RewardCrateItem.Tier.values())
            CRATES.put(t.id, ITEMS.register(t.id + "_reward_crate", () -> new com.aof.buddies.quests.RewardCrateItem(t)));
    }
    public static final RegistryObject<Item> COURIER_HORN_ITEM = ITEMS.register("courier_horn",
            com.aof.buddies.courier.CourierHornItem::new);

    /** Changes your path (formerly the Tome of Rebirth). */
    public static final RegistryObject<Item> EFFIGY_OF_FATE = ITEMS.register("effigy_of_fate",
            com.aof.buddies.classes.EffigyOfFateItem::new);

    /** One emblem per path, drawn in the class screen; not an item players are meant to hold. */
    public static final java.util.Map<String, RegistryObject<Item>> EMBLEMS = new java.util.LinkedHashMap<>();
    static {
        for (var c : com.aof.buddies.classes.PlayerClass.values())
            EMBLEMS.put(c.id, ITEMS.register("emblem_" + c.id, () -> new Item(new Item.Properties().stacksTo(1))));
    }

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.aof_buddies"))
            .icon(() -> new ItemStack(BUNNY_COURIER_SPAWN_EGG.get()))
            .displayItems((p, out) -> { ITEMS.getEntries().forEach(i -> {
                if (i.getId().getPath().startsWith("emblem_")) return;
                if (i.getId().getPath().equals("sorting_crate") && net.minecraftforge.fml.ModList.get().isLoaded("aof_industry")) return;   // it lives there now
                out.accept(i.get()); });
                out.accept(com.aof.buddies.stamp.Stamps.STAMP.get());
                for (var c : net.minecraft.world.item.DyeColor.values()) out.accept(com.aof.buddies.stamp.InkItem.of(c, false));
            }).build());

    public BuddiesMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        com.aof.buddies.cavedweller.CaveDwellers.init(bus);   // the Cave Dweller (deep caves only, very rare)
        com.aof.buddies.leafy.crate.Crates.init(bus);         // the Sorting Crate (before ITEMS: it adds its item there)
        com.aof.buddies.stamp.Stamps.init(bus);
        com.aof.buddies.leafy.StoreroomNet.register();
        com.aof.buddies.leafy.ledger.LedgerNet.register();
        com.aof.buddies.book.Books.init(bus);                // the Book of Creatures (before ITEMS: it adds its item there)
        com.aof.buddies.welcome.Welcome.init();
        com.aof.buddies.classes.ClassTestCommand.init();      // TEMPORARY test command, remove before release               // the first-join title card and fanfare
        com.aof.buddies.rift.Rifts.init();                   // the Rift Blade and its rift (before ITEMS and ENTITIES go on the bus)
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(com.aof.buddies.mind.mc.MindSpecies::onAddReloadListeners);   // species files the book reads
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT)
        {
            com.aof.buddies.stamp.client.StampClient.init(bus);
            com.aof.buddies.rift.client.RiftClient.init(bus);
            com.aof.buddies.welcome.client.WelcomeCard.init(bus);
            com.aof.buddies.classes.client.RankUi.init(bus);
            if (com.aof.buddies.compat.iaf.IafConfig.present()) com.aof.buddies.compat.iaf.client.IafGlowLayer.init(bus);
            if (com.aof.buddies.compat.iaf.IafConfig.present()) com.aof.buddies.compat.iaf.dragon.client.NewDragonsClient.init(bus);   // our dragon types
            com.aof.buddies.leafy.client.StoreroomClient.init();   // outlines while holding the staff
        }
        if (com.aof.buddies.compat.iaf.IafConfig.present()) com.aof.buddies.compat.iaf.dragon.NewDragons.init(bus);   // Dune (and later Astral, Thorn, Umbral) on Ice and Fire's dragon
        ENTITIES.register(bus);
        STRUCTURE_TYPES.register(bus);
        STRUCTURE_PIECES.register(bus);
        ITEMS.register(bus);
        SOUNDS.register(bus);
        com.aof.buddies.gatekeeper.Gatekeepers.register(bus);   // the Ancient Gatekeeper (popcorndaddy), formerly AOF: The Gatekeeper
        TABS.register(bus);
        bus.addListener(this::attributes);
        bus.addListener(this::spawns);
        bus.addListener(this::setup);
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT)
            bus.addListener(com.aof.buddies.client.ClientSetup::renderers);
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT)
            bus.addListener(com.aof.buddies.client.ClientSetup::layers);
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT)
            bus.addListener(com.aof.buddies.classes.client.ClassClient::keys);
        // the Adventure Book opens in the shared AOF book screen (Patchouli's own stays as the classic option)
        com.aof.buddies.books.BookOpener.intercept(new net.minecraft.resources.ResourceLocation("patchouli", "adventure_book"));
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT)
            bus.addListener(com.aof.buddies.client.AdventureBookClient::setup);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(this::remap);
        // Bramble's errands: quest runs, village letters; named dragons
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new com.aof.buddies.courier.Errands());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new com.aof.buddies.courier.QuestRelay());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new com.aof.buddies.courier.VillageLetters());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new com.aof.buddies.world.BossThreat());   // bosses fight hired knights like players
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new com.aof.buddies.courier.DragonNames());
        // Book of Dragons: tamed dragons obey fully and are friendly to the owner's whole team (owner, 19 Dec 22:45)
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.COMMON,
                com.aof.buddies.compat.dragons.DragonConfig.SPEC, "aof_buddies-dragons.toml");
        net.minecraftforge.fml.ModLoadingContext.get().registerConfig(net.minecraftforge.fml.config.ModConfig.Type.COMMON,
                com.aof.buddies.compat.iaf.IafConfig.SPEC, "aof_buddies-iceandfire.toml");
        if (com.aof.buddies.compat.iaf.IafConfig.present()) com.aof.buddies.compat.iaf.IafSkins.init();
        if (com.aof.buddies.compat.dragons.DragonConfig.present())
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new com.aof.buddies.compat.dragons.DragonTeamwork());
        // classes: Choose Your Path
        com.aof.buddies.classes.ClassNetwork.register();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new com.aof.buddies.classes.ClassEvents());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new com.aof.buddies.classes.ClassEffects());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new com.aof.buddies.classes.ClassAbilities());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new com.aof.buddies.classes.PathRanks.Deeds());   // path ranks I to V
        if (net.minecraftforge.fml.ModList.get().isLoaded("irons_spellbooks"))
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new com.aof.buddies.classes.PathRanks.IronsSpells());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new com.aof.buddies.knights.Bounties());
        if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT)
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new com.aof.buddies.classes.client.ClassClient.Ticker());
    }

    private void attributes(EntityAttributeCreationEvent e) {
        e.put(BUNNY_COURIER.get(), BunnyCourierEntity.createAttributes().build());
        e.put(LEAFY_TRAVELER.get(), com.aof.buddies.leafy.LeafyTravelerEntity.createAttributes().build());
        e.put(GATE_KNIGHT.get(), com.aof.buddies.gateknight.entity.GateKnightEntity.createAttributes().build());
        e.put(BUTTERFLY.get(), com.aof.buddies.butterfly.ButterflyEntity.attributes().build());
        for (var k : java.util.List.of(ERRANT_KNIGHT, SWORN_KNIGHT, DESERTER)) e.put(k.get(), com.aof.buddies.knights.KnightEntity.attributes().build());
    }

    private void spawns(net.minecraftforge.event.entity.SpawnPlacementRegisterEvent e) {
        e.register(LEAFY_TRAVELER.get(), net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.aof.buddies.leafy.LeafyTravelerEntity::canSpawn, net.minecraftforge.event.entity.SpawnPlacementRegisterEvent.Operation.REPLACE);
        e.register(BUTTERFLY.get(), net.minecraft.world.entity.SpawnPlacements.Type.ON_GROUND,
                net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                com.aof.buddies.butterfly.ButterflyEntity::canSpawn, net.minecraftforge.event.entity.SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private void setup(net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent e) {
        if (net.minecraftforge.fml.ModList.get().isLoaded("sophisticatedbackpacks"))
            e.enqueueWork(com.aof.buddies.leafy.LeafyBackpacks::register);
    }

    /** Worlds made with the old standalone Gate Knight mod keep their knights and eggs. */
    private void remap(net.minecraftforge.registries.MissingMappingsEvent e) {
        for (var m : e.getMappings(ForgeRegistries.Keys.ENTITY_TYPES, "aof_gateknight"))
            if (m.getKey().getPath().equals("gate_knight")) m.remap(GATE_KNIGHT.get());
        for (var m : e.getMappings(ForgeRegistries.Keys.ITEMS, "aof_gateknight"))
            if (m.getKey().getPath().equals("gate_knight_spawn_egg")) m.remap(GATE_KNIGHT_SPAWN_EGG.get());
        // the Tome of Rebirth became the Effigy of Fate (owner, 27 Dec): old tomes turn into effigies
        for (var m : e.getMappings(ForgeRegistries.Keys.ITEMS, MODID))
            if (m.getKey().getPath().equals("tome_of_rebirth")) m.remap(EFFIGY_OF_FATE.get());
    }
}
