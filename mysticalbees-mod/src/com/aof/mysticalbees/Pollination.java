package com.aof.mysticalbees;

import com.blakebr0.mysticalagriculture.api.crop.Crop;
import com.aof.mysticalbees.garden.Charms;
import com.aof.mysticalbees.garden.CrossRules;
import com.aof.mysticalbees.garden.GardenData;
import com.aof.mysticalbees.garden.GardenEvents;
import com.aof.mysticalbees.garden.GardenRules;
import com.aof.mysticalbees.garden.Hybrids;
import com.aof.mysticalbees.garden.PostIndex;
import com.blakebr0.mysticalagriculture.block.MysticalCropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Core rules: which bees pollinate which crops, and what a pollinated harvest gives. */
public final class Pollination {
    public static final String VANILLA_BEE = "minecraft:bee";

    /** Non-MA crops bees tend (wheat, carrots and so on). Other packs can add their own crops to this tag. */
    public static final TagKey<Block> BEE_TENDED = TagKey.create(Registries.BLOCK, new ResourceLocation(MysticalBees.MODID, "bee_tended_crops"));

    private static Boolean pbLoaded;

    public static String species(Bee bee) {
        if (pbLoaded == null) pbLoaded = ModList.get().isLoaded("productivebees");
        if (pbLoaded) {
            String t = PBCompat.type(bee);
            if (t != null) return t;
        }
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(bee.getType());
        return id == null ? VANILLA_BEE : id.toString();
    }

    public static Crop crop(BlockState state) {
        return state.getBlock() instanceof MysticalCropBlock b ? b.getCrop() : null;
    }

    /**
     * A crop bees tend: any Mystical Agriculture crop, or (config vanillaCrops) any farm crop out of the box (owner,
     * 27 Dec: "they should tend every farm crop out the box"): every crop block and stem, and anything in the
     * minecraft:crops tag (Farmer's Delight and its add-ons, Hexerei and other farm mods), plus the bee_tended_crops tag
     * for anything else a pack wants. Only blocks with a growth stage to read count.
     */
    public static boolean tendable(BlockState state) {
        if (state.getBlock() instanceof MysticalCropBlock) return true;
        if (!MBConfig.VANILLA_CROPS.get()) return false;
        Block b = state.getBlock();
        boolean farmCrop = b instanceof CropBlock || b instanceof StemBlock || state.is(net.minecraft.tags.BlockTags.CROPS) || state.is(BEE_TENDED);
        return farmCrop && stage(state) != null;
    }

    /** {age, max age} of a growing crop, or null when the block has no age to read. */
    public static int[] stage(BlockState state) {
        Block b = state.getBlock();
        if (b instanceof CropBlock c) return new int[]{c.getAge(state), c.getMaxAge()};
        if (b instanceof StemBlock) return new int[]{state.getValue(StemBlock.AGE), StemBlock.MAX_AGE};
        for (Property<?> p : state.getProperties())
            if (p instanceof IntegerProperty ip && p.getName().equals("age")) {
                int max = ip.getPossibleValues().stream().max(Integer::compare).orElse(0);
                return new int[]{state.getValue(ip), max};
            }
        return null;
    }

    /** What makes two crops "different kinds": the MA crop id, otherwise the block id. */
    private static Object kind(BlockState state) {
        Crop c = crop(state);
        return c != null ? c.getId() : state.getBlock();
    }

    /** Different tendable crop kinds within the variety radius (±1 block up and down), this crop included. */
    public static int distinctKinds(ServerLevel level, BlockPos pos) {
        int r = MBConfig.VARIETY_RADIUS.get();
        Set<Object> kinds = new HashSet<>();
        for (BlockPos p : BlockPos.betweenClosed(pos.offset(-r, -1, -r), pos.offset(r, 1, r))) {
            BlockState s = level.getBlockState(p);
            if (tendable(s)) kinds.add(kind(s));
        }
        return kinds.size();
    }

    /** Does this bee have any reason to visit the crop at pos right now? */
    public static boolean visitable(ServerLevel level, BlockPos pos, String species) {
        BlockState state = level.getBlockState(pos);
        if (!tendable(state)) return false;
        long now = level.getGameTime();
        // the base Thriving time is used here (not the variety bonus) so the search stays cheap
        boolean gardenWants = GardenRules.wantsVisit(GardenData.get(level).plot(pos, now), now, MBConfig.THRIVE_TICKS.get());
        if (!(state.getBlock() instanceof MysticalCropBlock b)) {
            int[] st = stage(state);
            return st != null && st[0] < st[1] && gardenWants;
        }
        boolean young = !halfGrown(state);
        Crop crop = b.getCrop();
        if (gardenWants) return true;
        if (young || !useful(species, crop)) return false;   // harvest-bonus marks only go on half-grown crops
        PollinationData.Mark m = PollinationData.get(level).get(pos, now);
        if (keepsMark(m, species, crop)) return false;
        return m == null || !m.species.equals(species) || m.visits < 1;
    }

    /** A Mystical Agriculture crop at least half grown: the stage a bee can leave a harvest-bonus mark on. */
    static boolean halfGrown(BlockState state) {
        return state.getBlock() instanceof MysticalCropBlock b && b.getAge(state) * 2 >= b.getMaxAge();
    }

    /** The matching bee's mark stays: a later bee that doesn't match the crop can't replace it (owner, 14 Dec). */
    static boolean keepsMark(PollinationData.Mark m, String species, Crop crop) {
        return m != null && !m.species.equals(species)
                && BeeMatches.matches(m.species, crop.getId()) && !BeeMatches.matches(species, crop.getId());
    }

    /** A visit only does something if it can lead to a harvest bonus. */
    static boolean useful(String species, Crop crop) {
        if (species.equals(VANILLA_BEE)) return isInferium(crop) || isHoneybloom(crop);
        return BeeMatches.matches(species, crop.getId());
    }

    static boolean isInferium(Crop crop) {
        return crop.getId().getPath().equals("inferium");
    }

    static boolean isHoneybloom(Crop crop) {
        return crop.getId().getPath().equals("honeybloom");
    }

    static boolean isCrownflower(Crop crop) {
        return crop.getId().toString().equals("mysticalbees:crownflower");
    }

    public static BlockPos findCrop(ServerLevel level, Bee bee, String species) {
        int r = MBConfig.VISIT_RADIUS.get();
        BlockPos origin = bee.blockPosition();
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(origin.offset(-r, -3, -r), origin.offset(r, 2, r))) {
            if (tendable(level.getBlockState(p)) && visitable(level, p, species)) {
                found.add(p.immutable());
                if (found.size() >= 12) break;
            }
        }
        return found.isEmpty() ? null : found.get(bee.getRandom().nextInt(found.size()));
    }

    /** A visit with no bee to remember it (the /mysticalbees tend command): tending only, no crossing. */
    public static void visit(ServerLevel level, BlockPos pos, String species) {
        visit(level, pos, species, null);
    }

    /**
     * A bee's visit: may leave a harvest-bonus mark and tends the crop toward Thriving.
     */
    public static void visit(ServerLevel level, BlockPos pos, String species, Bee bee) {
        long now = level.getGameTime();
        BlockState state = level.getBlockState(pos);
        Crop crop = crop(state);
        double x = pos.getX() + 0.5, y = pos.getY() + 0.6, z = pos.getZ() + 0.5;
        // the harvest-bonus mark is only written by a bee that earns one, so a plain bee can't wipe a matching bee's mark
        // and only on a half-grown crop; younger crops can still become Thriving
        if (crop != null && halfGrown(state) && useful(species, crop)
                && !keepsMark(PollinationData.get(level).get(pos, now), species, crop))
            PollinationData.get(level).visit(pos, species, now);
        if (!tendable(state)) return;
        GardenData garden = GardenData.get(level);
        boolean was = garden.thriving(pos, now);
        int add = crop == null ? 1 : GardenRules.points(BeeMatches.matches(species, crop.getId()));
        add = com.aof.mysticalbees.species.Relations.visitPoints(add,
                com.aof.mysticalbees.species.HiveSurvey.meadowAndBloomNear(level, pos));   // good neighbours (bible section 6)
        long duration = GardenRules.duration(MBConfig.THRIVE_TICKS.get(), distinctKinds(level, pos),
                MBConfig.VARIETY_KINDS.get(), MBConfig.VARIETY_MULTIPLIER.get());
        var charms = PostIndex.charmsReaching(level, pos);
        if (Charms.has(charms, Charms.Kind.GREATER_BLOOM)) duration = Math.round(duration * MBConfig.GREATER_BLOOM_MULTIPLIER.get());
        else if (Charms.has(charms, Charms.Kind.BLOOM)) duration = Math.round(duration * MBConfig.BLOOM_MULTIPLIER.get());
        duration = GardenRules.heirloomDuration(duration, garden.heirloom(pos));   // Heirloom crops (phase 6)
        duration = GardenRules.mistedDuration(duration, garden.misted(pos, now));   // a working Mister (owner, 27 Dec)
        GardenRules.Plot p = garden.visit(pos, add, now, duration);
        if (!was && p.thriving(now)) level.sendParticles(MysticalBees.THRIVE_GLINT.get(), x, y, z, 8, 0.3, 0.25, 0.3, 0.0);
        else level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 6, 0.3, 0.25, 0.3, 0.0);
    }

    /** Test hooks for /mysticalbees selftest: the Essence Charm chance (used only when a charm is in range) and the hybrid pollen chance; null in play. */
    public static Double essenceCharmOverride, pollenDropOverride;

    /** Called from the crop's drop code. Returns the (possibly changed) drop list. */
    public static List<ItemStack> harvest(ServerLevel level, BlockPos pos, BlockState state, List<ItemStack> drops) {
        if (!(state.getBlock() instanceof MysticalCropBlock b)) return drops;
        long now = level.getGameTime();
        Crop crop = b.getCrop();
        Item essence = crop.getEssenceItem();
        RandomSource rand = level.getRandom();

        GardenData garden = GardenData.get(level);
        boolean thriving = garden.thriving(pos, now);
        garden.clearCrossed(pos);   // a harvested or broken crop can give a hybrid seed again once replanted

        if (b.isMaxAge(state)) {
            // Thriving bonus: on its own, whether or not a bee left a harvest mark
            // Bloom Bees working near Crownflower raise its chance (rework batch 2)
            double tc = GardenRules.crownEssenceChance(GardenEvents.essenceChance(), isCrownflower(crop),
                    com.aof.mysticalbees.species.jobs.HiveMarks.near(level, pos, "bloom", GardenRules.BLOOM_CROWN_RANGE));
            if (essence != null && thriving && rand.nextDouble() < tc) {
                drops = new ArrayList<>(drops);
                drops.add(new ItemStack(essence));
            }
            // Essence Charm: its own roll, from the highest tier charm in range (two of a tier don't stack)
            if (essence != null) {
                Set<Integer> tiers = Charms.essenceTiers(PostIndex.charmsReaching(level, pos));
                double c = tiers.isEmpty() ? 0 : essenceCharmOverride != null ? essenceCharmOverride
                        : CrossRules.essenceBonus(tiers, MBConfig.ESSENCE_PER_TIER.get());
                if (c > 0 && rand.nextDouble() < c) {
                    drops = new ArrayList<>(drops);
                    drops.add(new ItemStack(essence));
                }
            }
            // a Thriving hybrid crop can drop its Hybrid Pollen
            ItemStack pollen = thriving ? Hybrids.pollenFor(crop) : ItemStack.EMPTY;
            double pc = pollenDropOverride != null ? pollenDropOverride : MBConfig.POLLEN_DROP.get();
            if (!pollen.isEmpty() && rand.nextDouble() < pc) {
                drops = new ArrayList<>(drops);
                drops.add(pollen);
            }
        }

        PollinationData data = PollinationData.get(level);
        PollinationData.Mark m = data.remove(pos, now);
        if (m == null || !b.isMaxAge(state)) return drops;
        List<ItemStack> out = new ArrayList<>(drops);

        if (m.species.equals(VANILLA_BEE)) {
            double c = isInferium(crop) ? MBConfig.BLOOM_CHANCE.get() : isHoneybloom(crop) ? MBConfig.BLOOM_CHANCE_HONEYBLOOM.get() : 0;
            if (rand.nextDouble() < c) out.add(new ItemStack(MysticalBees.BLOOM_POLLEN.get()));
        } else if (essence != null && BeeMatches.matches(m.species, crop.getId())) {
            if (rand.nextDouble() < MBConfig.tierChance(crop.getTier().getValue()))
                out.add(new ItemStack(essence));
        }
        return out;
    }

    private Pollination() {}
}
