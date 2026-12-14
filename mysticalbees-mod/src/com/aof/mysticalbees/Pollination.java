package com.aof.mysticalbees;

import com.blakebr0.mysticalagriculture.api.crop.Crop;
import com.aof.mysticalbees.garden.GardenData;
import com.aof.mysticalbees.garden.GardenRules;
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

    /** A cross-pollination recipe worked inside a Cross Stake's 7x7 area. */
    public record Cross(String bee, ResourceLocation crop, int visits, java.util.function.Supplier<Item> output) {}

    public static final List<Cross> CROSSES = List.of(
            new Cross("productivebees:redstone", new ResourceLocation("mysticalagriculture", "iron"), 2, MysticalBees.CHARGED_POLLEN),
            new Cross("productivebees:amethyst", new ResourceLocation("mysticalagriculture", "obsidian"), 3, MysticalBees.WARDING_POLLEN),
            new Cross("mysticalbees:stormbloom", new ResourceLocation("mysticalbees", "wardlace"), 4, MysticalBees.SOVEREIGN_POLLEN));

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

    public static boolean stakeNear(ServerLevel level, BlockPos pos) {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
        for (int dx = -3; dx <= 3; dx++)
            for (int dz = -3; dz <= 3; dz++)
                for (int dy = -1; dy <= 1; dy++) {
                    m.set(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
                    if (level.getBlockState(m).is(MysticalBees.CROSS_STAKE.get())) return true;
                }
        return false;
    }

    public static Cross crossFor(ResourceLocation crop) {
        for (Cross c : CROSSES) if (c.crop.equals(crop)) return c;
        return null;
    }

    /** The cross active at this spot, or null if no stake is near or the crop isn't part of a cross. */
    public static Cross activeCross(ServerLevel level, BlockPos pos, Crop crop) {
        Cross c = crossFor(crop.getId());
        return c != null && stakeNear(level, pos) ? c : null;
    }

    /** A crop bees tend: any Mystical Agriculture crop, or (config vanillaCrops) one in the bee_tended_crops tag. */
    public static boolean tendable(BlockState state) {
        if (state.getBlock() instanceof MysticalCropBlock) return true;
        return MBConfig.VANILLA_CROPS.get() && state.is(BEE_TENDED) && stage(state) != null;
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
        Cross cross = activeCross(level, pos, crop);
        if (cross != null) {
            if (young || !cross.bee.equals(species)) return false;   // inside a stake's area only the named bee counts
            PollinationData.Mark m = PollinationData.get(level).get(pos, now);
            return m == null || !m.species.equals(species) || m.visits < cross.visits;
        }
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

    public static void visit(ServerLevel level, BlockPos pos, String species) {
        long now = level.getGameTime();
        BlockState state = level.getBlockState(pos);
        Crop crop = crop(state);
        Cross cross = crop == null ? null : activeCross(level, pos, crop);
        double x = pos.getX() + 0.5, y = pos.getY() + 0.6, z = pos.getZ() + 0.5;
        if (cross != null) {
            // a Cross Stake area works exactly as before: no Thriving, the named bee's visits count toward the cross
            PollinationData.Mark m = PollinationData.get(level).visit(pos, species, now);
            if (m.visits >= cross.visits) level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 14, 0.3, 0.3, 0.3, 0.05);
            else level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 6, 0.3, 0.25, 0.3, 0.0);
            return;
        }
        // the harvest-bonus mark is only written by a bee that earns one, so a plain bee can't wipe a matching bee's mark
        // and only on a half-grown crop; younger crops can still become Thriving
        if (crop != null && halfGrown(state) && useful(species, crop)
                && !keepsMark(PollinationData.get(level).get(pos, now), species, crop))
            PollinationData.get(level).visit(pos, species, now);
        if (!tendable(state)) return;
        GardenData garden = GardenData.get(level);
        boolean was = garden.thriving(pos, now);
        int add = crop == null ? 1 : GardenRules.points(BeeMatches.matches(species, crop.getId()));
        long duration = GardenRules.duration(MBConfig.THRIVE_TICKS.get(), distinctKinds(level, pos),
                MBConfig.VARIETY_KINDS.get(), MBConfig.VARIETY_MULTIPLIER.get());
        GardenRules.Plot p = garden.visit(pos, add, now, duration);
        if (!was && p.thriving(now)) level.sendParticles(MysticalBees.THRIVE_GLINT.get(), x, y, z, 8, 0.3, 0.25, 0.3, 0.0);
        else level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y, z, 6, 0.3, 0.25, 0.3, 0.0);
    }

    /** Called from the crop's drop code. Returns the (possibly changed) drop list. */
    public static List<ItemStack> harvest(ServerLevel level, BlockPos pos, BlockState state, List<ItemStack> drops) {
        if (!(state.getBlock() instanceof MysticalCropBlock b)) return drops;
        long now = level.getGameTime();
        Crop crop = b.getCrop();
        Item essence = crop.getEssenceItem();
        RandomSource rand = level.getRandom();

        // Thriving bonus: on its own, whether or not a bee left a harvest mark
        if (b.isMaxAge(state) && essence != null && GardenData.get(level).thriving(pos, now)
                && rand.nextDouble() < com.aof.mysticalbees.garden.GardenEvents.essenceChance()) {
            drops = new ArrayList<>(drops);
            drops.add(new ItemStack(essence));
        }

        PollinationData data = PollinationData.get(level);
        PollinationData.Mark m = data.remove(pos, now);
        if (m == null || !b.isMaxAge(state)) return drops;
        List<ItemStack> out = new ArrayList<>(drops);

        Cross cross = activeCross(level, pos, crop);
        if (cross != null) {
            if (!cross.bee.equals(m.species) || m.visits < cross.visits || essence == null) return out;
            int have = 0;
            for (ItemStack s : out) if (s.is(essence)) have += s.getCount();
            int convert = (have + 1) / 2;
            int left = convert;
            for (ItemStack s : out) {
                if (left <= 0) break;
                if (s.is(essence)) { int take = Math.min(left, s.getCount()); s.shrink(take); left -= take; }
            }
            out.removeIf(ItemStack::isEmpty);
            if (convert > 0) out.add(new ItemStack(cross.output.get(), 1));
            return out;
        }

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
