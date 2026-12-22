package com.aof.mysticalbees.swarm;

import com.aof.mysticalbees.MBConfig;
import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.Pollination;
import com.aof.mysticalbees.garden.GardenData;
import com.aof.mysticalbees.species.EasterEggs;
import com.aof.mysticalbees.species.MysticalBee;
import com.aof.mysticalbees.species.SpeciesData;
import com.aof.mysticalbees.species.SpeciesLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Wild swarms (bible section 15; owner, 22 Dec: "Keep, deeper form"): a second way to get bees, brought to you, often
 * with better genes. Once a minute near each player a swarm may turn up under a tree's natural leaves (SwarmRules says
 * where and how often); your garden decides who comes. A bee Unhappy for three in-game days leaves its hive and forms
 * a swarm of its own on a tree nearby, if there is one.
 */
public final class Swarms {
    public static final RegistryObject<Block> SWARM = MysticalBees.BLOCKS.register("swarm", SwarmBlock::new);
    public static final RegistryObject<BlockEntityType<SwarmBlockEntity>> SWARM_BE = MysticalBees.BLOCK_ENTITIES.register("swarm",
            () -> BlockEntityType.Builder.of(SwarmBlockEntity::new, SWARM.get()).build(null));

    /** The species that swarm: those whose wild nests grow among trees in the Overworld. */
    static final List<String> SWARMERS = List.of("meadow_bee", "bloom_bee", "rime_bee", "gale_bee", "moon_bee");
    /** Species drawn by a Thriving farm as well as their flowers (owner: "a Thriving Mystical Agriculture farm Meadow
     *  and Bloom swarms"). */
    static final List<String> FARM_SWARMERS = List.of("meadow_bee", "bloom_bee");

    /** Test hook for /mysticalbees selftest: when set, every try near a player places a swarm if it can. */
    public static boolean alwaysForTest;

    public static void init() {}

    // ---------------------------------------------------------------- forming
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level)
                || level.getGameTime() % SwarmRules.TRY_EVERY != 0) return;
        double chance = MBConfig.SWARM_CHANCE.get();
        if (chance <= 0 && !alwaysForTest) return;
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || (!alwaysForTest && level.getRandom().nextDouble() >= chance)) continue;
            double a = level.getRandom().nextDouble() * Math.PI * 2;
            double d = SwarmRules.MIN_FROM_PLAYER + level.getRandom().nextDouble() * (SwarmRules.MAX_FROM_PLAYER - SwarmRules.MIN_FROM_PLAYER);
            trySwarm(level, (int) Math.floor(p.getX() + Math.cos(a) * d), (int) Math.floor(p.getZ() + Math.sin(a) * d));
        }
    }

    /** Tries to hang a wild swarm in this column. Returns where it went, or null. */
    public static BlockPos trySwarm(ServerLevel level, int x, int z) {
        BlockPos spot = spotUnderCanopy(level, x, z);
        if (spot == null) return null;
        SwarmData data = SwarmData.get(level);
        long now = level.getGameTime();
        if (!data.areaReady(x, z, now) || !SwarmRules.roomFor(x, z, data.hangingXZ())) return null;
        String species = pickSpecies(level, spot);
        if (species == null) return null;
        List<CompoundTag> saved = new ArrayList<>();
        boolean lookalike = level.getRandom().nextInt(SwarmRules.LOOKALIKE_ONE_IN) == 0;
        for (int i = 0; i < SwarmRules.SIZE; i++) {
            CompoundTag t = newBee(level, species, spot, lookalike && i == 0);
            if (t != null) saved.add(t);
        }
        if (saved.isEmpty()) return null;
        if (!place(level, spot, "mysticalbees:" + species, saved)) return null;
        data.added(spot, now, level.getRandom().nextDouble());
        return spot;
    }

    /** The air block just under the lowest leaves of a natural tree top at this column, with open sky above it. */
    public static BlockPos spotUnderCanopy(ServerLevel level, int x, int z) {
        if (!level.hasChunk(x >> 4, z >> 4)) return null;
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z) - 1;
        BlockPos p = new BlockPos(x, top, z);
        BlockState st = level.getBlockState(p);
        boolean sky = level.canSeeSky(p.above());
        if (!natural(st)) return null;
        while (natural(level.getBlockState(p.below())) && p.getY() > level.getMinBuildHeight() + 1) p = p.below();
        BlockPos under = p.below();
        boolean air = level.getBlockState(under).isAir() && level.getBlockState(under.below()).isAir();
        return SwarmRules.goodSpot(true, air, sky) ? under : null;
    }

    static boolean natural(BlockState st) {
        return st.is(BlockTags.LEAVES) && st.hasProperty(LeavesBlock.PERSISTENT) && !st.getValue(LeavesBlock.PERSISTENT);
    }

    /** Weighs every species that could swarm here now by its flowers and crops nearby. */
    static String pickSpecies(ServerLevel level, BlockPos spot) {
        List<String> can = new ArrayList<>();
        for (String sp : SWARMERS) {
            SpeciesData d = SpeciesLoader.get("mysticalbees:" + sp);
            if (d == null || !level.getBiome(spot).is(nestBiomes(sp))) continue;
            int behavior = d.startingGenes().getOrDefault("behavior", 0);
            if (!SwarmRules.out(behavior == 1, level.isDay(), level.isRaining(), d.startingGenes().getOrDefault("weather_tolerance", 0))) continue;
            can.add(sp);
        }
        if (can.isEmpty()) return null;
        int[] near = flowersNear(level, spot, can);
        int[] w = new int[can.size()];
        for (int i = 0; i < w.length; i++) w[i] = SwarmRules.pull(near[i]);
        int i = SwarmRules.pick(w, level.getRandom().nextDouble());
        return i < 0 ? null : can.get(i);
    }

    static TagKey<Biome> nestBiomes(String species) {
        return TagKey.create(Registries.BIOME, new ResourceLocation("mysticalbees", "has_" + species.replace("_bee", "") + "_nest"));
    }

    /** For each species: its flowers within 8 blocks, plus Thriving tended crops for the farm bees. */
    static int[] flowersNear(ServerLevel level, BlockPos spot, List<String> species) {
        int[] out = new int[species.size()];
        List<TagKey<Block>> tags = new ArrayList<>();
        List<List<String>> extra = new ArrayList<>();
        for (String sp : species) {
            SpeciesData d = SpeciesLoader.get("mysticalbees:" + sp);
            tags.add(TagKey.create(Registries.BLOCK, new ResourceLocation(d.flowerTag())));
            extra.add(d.flowerBlocks());
        }
        int r = SwarmRules.FLOWER_REACH;
        BlockPos from = spot.offset(-r, -r - 6, -r), to = spot.offset(r, r, r);   // a little deeper: flowers grow on the ground under the tree
        if (!level.hasChunksAt(from, to)) return out;
        GardenData garden = GardenData.get(level);
        long now = level.getGameTime();
        for (BlockPos p : BlockPos.betweenClosed(from, to)) {
            BlockState st = level.getBlockState(p);
            if (st.isAir()) continue;
            String id = null;
            boolean crop = Pollination.tendable(st) && garden.thriving(p, now);
            for (int i = 0; i < species.size(); i++) {
                if (out[i] > SwarmRules.FLOWER_CAP) continue;
                boolean counts = st.is(tags.get(i)) || (crop && FARM_SWARMERS.contains(species.get(i)));
                if (!counts && !extra.get(i).isEmpty()) {
                    if (id == null) id = ForgeRegistries.BLOCKS.getKey(st.getBlock()).toString();
                    counts = extra.get(i).contains(id);
                }
                if (counts) out[i]++;
            }
        }
        return out;
    }

    /** A swarm bee: a fresh bee of the species with one gene a step higher, saved whole. */
    public static CompoundTag newBee(ServerLevel level, String species, BlockPos at, boolean lookalike) {
        var type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("mysticalbees", species));
        if (type == null || !(type.create(level) instanceof MysticalBee bee)) return null;
        bee.moveTo(at.getX() + 0.5, at.getY() + 0.3, at.getZ() + 0.5);
        bee.setDefaultAttributes();
        List<String> genes = new ArrayList<>(SpeciesData.GENES);
        genes.remove("behavior");   // a step in behavior would change when the bee is out, not make it better
        genes.remove("temper");     // nor would a crosser bee
        String gene = genes.get(level.getRandom().nextInt(genes.size()));
        var attr = cy.jdkdigital.productivebees.util.BeeAttributes.map.get(gene);
        if (attr != null) bee.setAttributeValue(attr, SwarmRules.geneStep(bee.getAttributeValue(attr), SpeciesData.GENE_MAX.get(gene)));
        if (lookalike && bee.egg().isEmpty()) {
            String egg = EasterEggs.eggFor(species);
            if (!egg.isEmpty()) EasterEggs.apply(bee, egg);
        }
        bee.setHealth(bee.getMaxHealth());
        CompoundTag t = new CompoundTag();
        bee.save(t);
        bee.discard();
        return t;
    }

    public static boolean place(ServerLevel level, BlockPos spot, String speciesId, List<CompoundTag> bees) {
        if (!level.setBlock(spot, SWARM.get().defaultBlockState(), 3)) return false;
        if (!(level.getBlockEntity(spot) instanceof SwarmBlockEntity s)) return false;
        s.fill(speciesId, bees, level.getGameTime());
        return true;
    }

    // ---------------------------------------------------------------- catching and homes
    static boolean emptyCage(ItemStack stack) {
        return stack.getItem() instanceof cy.jdkdigital.productivebees.common.item.BeeCage
                && !cy.jdkdigital.productivebees.common.item.BeeCage.isFilled(stack);
    }

    static void capture(Bee bee, ItemStack cage) {
        cy.jdkdigital.productivebees.common.item.BeeCage.captureEntity(bee, cage);
    }

    /** Vanilla keeps a bee's home in a field only its own save code sets, so the home is set or dropped through a save. */
    static void setHome(Bee bee, BlockPos home) {
        CompoundTag t = new CompoundTag();
        bee.addAdditionalSaveData(t);
        if (home == null) t.remove("HivePos");
        else t.put("HivePos", NbtUtils.writeBlockPos(home));
        bee.readAdditionalSaveData(t);
    }

    static void forgetHome(MysticalBee bee) {
        setHome(bee, null);
    }

    // ---------------------------------------------------------------- an Unhappy bee leaving
    /**
     * A bee Unhappy for three in-game days leaves its hive for good (owner, 22 Dec), with an angry buzz. If a tree with
     * natural leaves stands within 12 blocks it forms a swarm of its own there (a swarm of one, with its genes), ready
     * to be caught or moved into a better spot; otherwise it just flies off.
     */
    public static void leaveUnhappy(ServerLevel level, MysticalBee bee) {
        BlockPos left = bee.getHivePos();
        forgetHome(bee);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.ANGRY_VILLAGER, bee.getX(), bee.getY() + 0.6, bee.getZ(), 3, 0.3, 0.2, 0.3, 0);
        level.playSound(null, bee.blockPosition(), net.minecraft.sounds.SoundEvents.BEE_LOOP_AGGRESSIVE, net.minecraft.sounds.SoundSource.NEUTRAL, 0.6F, 1.0F);
        for (int i = 0; i < 10; i++) {
            BlockPos spot = spotUnderCanopy(level, bee.getBlockX() + level.getRandom().nextInt(25) - 12, bee.getBlockZ() + level.getRandom().nextInt(25) - 12);
            if (spot == null) continue;
            CompoundTag t = new CompoundTag();
            bee.save(t);
            if (place(level, spot, bee.speciesId(), List.of(t))) {
                if (level.getBlockEntity(spot) instanceof SwarmBlockEntity s) s.leftFrom(left);
                bee.discard();
                return;
            }
        }
    }

    private Swarms() {}
}
