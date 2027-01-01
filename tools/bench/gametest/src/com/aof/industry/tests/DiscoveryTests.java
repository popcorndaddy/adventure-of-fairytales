package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.blueprint.BlueprintItem;
import com.aof.industry.discovery.Artificers;
import com.aof.industry.discovery.WorkshopNotesItem;
import com.aof.industry.discovery.Workshops;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.List;
import java.util.Map;

import static com.aof.industry.tests.FullPassTests.*;

/** The full pass, batch 8: the abandoned workshops, what's in them, and the Artificer. */
public class DiscoveryTests {
    private static void stands(GameTestHelper h, Workshops.Kind k, net.minecraft.world.item.Item shape, String blueprint) {
        var l = h.getLevel(); BlockPos at = h.absolutePos(at(0, 2, 0));
        var piece = new Workshops.Piece(l.getStructureManager(), k, at, Rotation.values()[k.ordinal()]); BoundingBox b = piece.getBoundingBox();
        piece.postProcess(l, l.structureManager(), l.getChunkSource().getGenerator(), RandomSource.create(5), b, new ChunkPos(at), at);
        Map<BlockPos, Block> was = new java.util.HashMap<>(); BlockPos.betweenClosedStream(b).forEach(p -> { if (!l.getBlockState(p).isAir()) was.put(p.immutable(), l.getBlockState(p).getBlock()); });
        is(was.size() > 300, "it's built: " + was.size());
        var drop = l.getEntitiesOfClass(ItemEntity.class, net.minecraft.world.phys.AABB.of(b)).size();
        // everything is told its neighbours changed: what isn't properly attached falls off
        was.keySet().forEach(p -> { var s = l.getBlockState(p); var t = Block.updateFromNeighbourShapes(s, l, p); if (t != s) l.setBlock(p, t, 3); l.scheduleTick(p, s.getBlock(), 2); });
        h.runAfterDelay(60, () -> {
            var gone = was.entrySet().stream().filter(e -> l.getBlockState(e.getKey()).getBlock() != e.getValue() && !l.getBlockState(e.getKey()).is(net.minecraft.world.level.block.Blocks.DIRT)).map(e -> e.getValue() + " " + e.getKey().subtract(at)).toList();
            is(gone.isEmpty() && drop == 0, "nothing falls off: " + gone + drop + l.getEntitiesOfClass(ItemEntity.class, net.minecraft.world.phys.AABB.of(b).inflate(2)).stream().map(e -> e.getItem() + "@" + e.blockPosition().subtract(at)).toList());
            boolean main = false, notes = false;
            for (BlockPos p : was.keySet()) {
                if (l.getBlockEntity(p) instanceof RandomizableContainerBlockEntity c) { c.unpackLootTable(null); int n = 0; for (int i = 0; i < c.getContainerSize(); i++) if (!c.getItem(i).isEmpty()) n++; is(n > 0, "a chest holds something");
                    if (((Container) c).countItem(shape) == 1) { main = true; boolean plan = false; for (int i = 0; i < c.getContainerSize(); i++) plan |= BlueprintItem.plan(c.getItem(i), l) != null && BlueprintItem.recipe(c.getItem(i)).getPath().endsWith(blueprint); is(plan, "its blueprint is with it"); } }
                if (l.getBlockEntity(p) instanceof LecternBlockEntity t) notes = WorkshopNotesItem.kind(t.getBook()) == k && t.getBook().is(Registry.WORKSHOP_NOTES.get());
            }
            is(main, "the shape is in the chest"); is(notes, "the notes are on the lectern");
            BlockPos.betweenClosedStream(b).forEach(p -> { l.removeBlockEntity(p); l.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16); });
            l.getEntitiesOfClass(ItemEntity.class, net.minecraft.world.phys.AABB.of(b).inflate(4)).forEach(net.minecraft.world.entity.Entity::discard); h.succeed();
        });
    }
    @InGame(ticks = 100) public static void theOverworldsWorkshopStands(GameTestHelper h) { stands(h, Workshops.Kind.OVERWORLD, Registry.CLOCKWORK_SHAPE.get(), "clock_tower"); }
    @InGame(ticks = 100) public static void theNethersFoundryStands(GameTestHelper h) { stands(h, Workshops.Kind.NETHER, Registry.CHAIN_SHAPE.get(), "nether_outpost"); }
    @InGame(ticks = 100) public static void theEndsObservatoryStands(GameTestHelper h) { stands(h, Workshops.Kind.END, Registry.LENS_SHAPE.get(), "end_watch"); }

    /** Runs the real generators (a normal world's, as the test world is flat) over many spots and counts how many suit each workshop. */
    @InGame(ticks = 20)
    public static void workshopsFindGroundInARealWorld(GameTestHelper h) {
        var l = h.getLevel(); var reg = l.registryAccess(); long seed = 20261231L; StringBuilder out = new StringBuilder();
        for (Workshops.Kind k : Workshops.Kind.values()) {
            var set = reg.registryOrThrow(Registries.STRUCTURE_SET).get(new ResourceLocation("aof_industry", "workshop_" + k.id())); var s = reg.registryOrThrow(Registries.STRUCTURE).get(new ResourceLocation("aof_industry", "workshop_" + k.id()));
            is(set != null && s != null, "registered: " + k);
            var noise = reg.lookupOrThrow(Registries.NOISE_SETTINGS).getOrThrow(k == Workshops.Kind.OVERWORLD ? NoiseGeneratorSettings.OVERWORLD : k == Workshops.Kind.NETHER ? NoiseGeneratorSettings.NETHER : NoiseGeneratorSettings.END);
            var biomes = k == Workshops.Kind.END ? net.minecraft.world.level.biome.TheEndBiomeSource.create(reg.lookupOrThrow(Registries.BIOME))
                    : MultiNoiseBiomeSource.createFromPreset(reg.lookupOrThrow(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST).getOrThrow(k == Workshops.Kind.NETHER ? MultiNoiseBiomeSourceParameterLists.NETHER : MultiNoiseBiomeSourceParameterLists.OVERWORLD));
            var gen = new NoiseBasedChunkGenerator(biomes, noise); var state = RandomState.create(noise.value(), reg.lookupOrThrow(Registries.NOISE), seed);
            LevelHeightAccessor tall = LevelHeightAccessor.create(k == Workshops.Kind.OVERWORLD ? -64 : 0, k == Workshops.Kind.OVERWORLD ? 384 : 256);
            var place = (net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement) set.placement(); int tried = 0, built = 0; ChunkPos near = null;
            for (int i = -5; i < 5; i++) for (int j = -5; j < 5; j++) {
                ChunkPos c = place.getPotentialStructureChunk(seed, i * place.spacing(), j * place.spacing()); tried++;
                StructureStart st = s.generate(reg, gen, biomes, state, l.getStructureManager(), seed, c, 0, tall, s.biomes()::contains);
                if (st.isValid()) { built++; if (near == null || c.x * (long) c.x + c.z * (long) c.z < near.x * (long) near.x + near.z * (long) near.z) near = c; }
            }
            out.append(k.id()).append(' ').append(built).append('/').append(tried).append(" nearest ").append(near == null ? "-" : (int) Math.sqrt(Math.pow(near.getMiddleBlockX(), 2) + Math.pow(near.getMiddleBlockZ(), 2))).append(" blocks; ");
            is(built >= 4, "enough spots: " + out);
        }
        System.out.println("WORKSHOPS " + out); h.succeed();
    }
    @InGame(ticks = 40)
    public static void rareShapesPressTheirParts(GameTestHelper h) {
        var m = h.getLevel().getRecipeManager();
        for (var e : Map.of("clockwork", Registry.CLOCKWORK, "cinderite_chain", Registry.CINDERITE_CHAIN, "void_lens", Registry.VOID_LENS).entrySet()) {
            var r = m.byKey(new ResourceLocation("aof_industry", "pressing/" + e.getKey())); is(r.isPresent() && r.get().getResultItem(h.getLevel().registryAccess()).is(e.getValue().get()), e.getKey());
        }
        h.succeed();
    }
    @InGame(ticks = 400)
    public static void aVillagerTakesUpTheAnvilAndTrades(GameTestHelper h) {
        for (int x = 0; x < 6; x++) for (int z = 0; z < 6; z++) { h.setBlock(at(x, 0, z), net.minecraft.world.level.block.Blocks.STONE); if (x == 0 || z == 0 || x == 5 || z == 5) for (int y = 1; y < 4; y++) h.setBlock(at(x, y, z), net.minecraft.world.level.block.Blocks.GLASS); }
        h.setBlock(at(2, 1, 2), Registry.ARTIFICERS_ANVIL.get()); var v = h.spawn(EntityType.VILLAGER, at(3, 1, 3)); h.getLevel().setDayTime(3000);
        h.succeedWhen(() -> {
            is(v.getVillagerData().getProfession() == Artificers.ARTIFICER.get(), "an Artificer"); is(v.getOffers().size() >= 2, "with trades");
            var t = net.minecraft.world.entity.npc.VillagerTrades.TRADES.get(Artificers.ARTIFICER.get()); is(t != null && t.size() == 5, "five levels");
            var r = RandomSource.create(3); for (int i = 0; i < 20; i++) { var o = t.get(5)[0].getOffer(v, r); is(o != null && BlueprintItem.plan(o.getResult(), h.getLevel()) != null, "a blueprint"); String n = BlueprintItem.recipe(o.getResult()).getPath(); is(!List.of("clock_tower", "nether_outpost", "end_watch", "castle_keep").contains(n.substring(n.lastIndexOf('/') + 1)), "never a found-only one"); }
        });
    }
    @InGame(ticks = 20)
    public static void ruinsGiveUpOldThings(GameTestHelper h) {
        var l = h.getLevel(); double was = com.aof.industry.ServerConfig.BRUSH_CHANCE.get(); com.aof.industry.ServerConfig.BRUSH_CHANCE.set(1.0);
        var t = l.getServer().getLootData().getLootTable(new ResourceLocation("minecraft", "archaeology/desert_well")); var p = new net.minecraft.world.level.storage.loot.LootParams.Builder(l).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.ZERO).create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
        var seen = new java.util.HashSet<net.minecraft.world.item.Item>(); for (int i = 0; i < 300; i++) { var got = t.getRandomItems(p, i + 1L); is(got.size() == 1, "one thing each: " + got); seen.add(got.get(0).getItem()); } com.aof.industry.ServerConfig.BRUSH_CHANCE.set(was);
        is(seen.containsAll(java.util.Set.of(Registry.GEAR_FRAGMENT.get(), Registry.LOST_BLUEPRINT.get(), Registry.CYLINDERS.get("cinder").get())), "all three: " + seen); is(l.getServer().getLootData().getLootTable(new ResourceLocation("aof_industry", "archaeology/workshop")) != net.minecraft.world.level.storage.loot.LootTable.EMPTY, "the workshops' own");
        var who = DecorTests.hand(h, new net.minecraft.world.item.ItemStack(Registry.LOST_BLUEPRINT.get())); who.getInventory().setItem(5, new net.minecraft.world.item.ItemStack(Registry.CLOCKWORK_SHAPE.get())); who.getInventory().setItem(6, new net.minecraft.world.item.ItemStack(Registry.CHAIN_SHAPE.get()));
        var got = who.getMainHandItem().use(l, who, net.minecraft.world.InteractionHand.MAIN_HAND).getObject(); is(got.is(Registry.LENS_SHAPE.get()), "the one you don't have: " + got); h.succeed();
    }
    /** Every item, recipe and hologram block in the Journal is real. */
    @InGame(ticks = 20)
    public static void theJournalNamesRealThings(GameTestHelper h) throws Exception {
        var bad = new java.util.ArrayList<String>(); int[] pages = {0}, holo = {0}; var blocks = h.getLevel().holderLookup(Registries.BLOCK); var recipes = h.getLevel().getRecipeManager();
        java.nio.file.Path root = net.minecraftforge.fml.ModList.get().getModFileById("aof_industry").getFile().findResource("assets/aof_industry/patchouli_books/artificers_journal/en_us/entries");
        try (var all = java.nio.file.Files.walk(root)) { for (var f : (Iterable<java.nio.file.Path>) all.filter(x -> x.toString().endsWith(".json"))::iterator) {
            var o = com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(f)).getAsJsonObject(); real(o, "icon", f + "", bad);
            for (var e : o.getAsJsonArray("pages")) { var p = e.getAsJsonObject(); pages[0]++; for (String k : List.of("item", "centre", "p1", "p2", "p3", "p4", "result")) real(p, k, f + "", bad);
                for (String k : List.of("recipe", "recipe2")) if (p.has(k) && recipes.byKey(new ResourceLocation(p.get(k).getAsString())).map(r -> r.getType() != net.minecraft.world.item.crafting.RecipeType.CRAFTING).orElse(true)) bad.add(f.getFileName() + " recipe " + p.get(k));
                if (p.has("multiblock")) { holo[0]++; for (var m : p.getAsJsonObject("multiblock").getAsJsonObject("mapping").entrySet()) try { net.minecraft.commands.arguments.blocks.BlockStateParser.parseForBlock(blocks, m.getValue().getAsString(), false); } catch (com.mojang.brigadier.exceptions.CommandSyntaxException x) { bad.add(f.getFileName() + " " + m.getValue() + " " + x.getMessage()); } } } } }
        is(bad.isEmpty(), "not real: " + bad); is(pages[0] > 150 && holo[0] == 9, pages[0] + " pages, " + holo[0] + " holograms"); h.succeed();
    }
    private static void real(com.google.gson.JsonObject o, String k, String f, List<String> bad) { if (o.has(k) && o.get(k).isJsonPrimitive() && !o.get(k).getAsString().startsWith("tag:") && !net.minecraftforge.registries.ForgeRegistries.ITEMS.containsKey(new ResourceLocation(o.get(k).getAsString()))) bad.add(f + " " + k + " " + o.get(k)); }
}
