package com.aof.mysticalbees.garden;

import com.aof.mysticalbees.species.jobs.CropJobs;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The world work of the farming charms (CharmRules has the numbers). Every {@link CharmRules#PASS} ticks each post with
 * an Orchard, Reed, Herbalist's, Shepherd's or Rich Soil Charm works its 7x7 patch; the Season Charm lifts Serene
 * Seasons' out-of-season stop on crops in range.
 */
public final class CharmEvents {
    public static final TagKey<Block> ORCHARD = BlockTags.create(new ResourceLocation("mysticalbees", "orchard_charm_plants"));
    public static final TagKey<Block> REEDS = BlockTags.create(new ResourceLocation("mysticalbees", "reed_charm_plants"));
    public static final TagKey<Block> HERBS = BlockTags.create(new ResourceLocation("mysticalbees", "herbalists_charm_plants"));
    private static final ResourceLocation RICH_FARMLAND = new ResourceLocation("farmersdelight", "rich_soil_farmland");
    private static Boolean seasons;

    private CharmEvents() {}

    /** What a block counts as for the growth charms. */
    public static CharmRules.Plant plant(BlockState s) {
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(s.getBlock());
        boolean bushOrCrop = s.getBlock() instanceof BushBlock || s.getBlock() instanceof CropBlock;
        return CharmRules.plant(s.getBlock() instanceof SaplingBlock || s.is(BlockTags.SAPLINGS), s.is(ORCHARD), s.is(REEDS),
                s.is(HERBS), id == null ? "" : id.getNamespace(), bushOrCrop);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onCropGrowPre(BlockEvent.CropGrowEvent.Pre e) {
        if (seasons == null) seasons = ModList.get().isLoaded("sereneseasons");
        if (!seasons || e.getResult() != Event.Result.DENY || !(e.getLevel() instanceof ServerLevel level)) return;
        boolean charm = Charms.has(PostIndex.charmsReaching(level, e.getPos()), Charms.Kind.SEASON);
        if (CharmRules.seasonLifts(true, charm)) e.setResult(Event.Result.DEFAULT);
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !(e.level instanceof ServerLevel level)) return;
        if (level.getGameTime() % CharmRules.PASS != 7) return;   // off the beat of the garden's other passes
        List<BlockPos> posts = new ArrayList<>();
        for (Set<BlockPos> s : PostIndex.get(level).values()) posts.addAll(s);
        for (BlockPos post : posts) {
            if (!level.isLoaded(post) || !(level.getBlockEntity(post) instanceof GardenPostBlockEntity be)) continue;
            work(level, post, Charms.kind(be.charm(Charms.Slot.GROWTH)), Charms.kind(be.charm(Charms.Slot.HARVEST)));
        }
    }

    private static void work(ServerLevel level, BlockPos post, Charms.Kind growth, Charms.Kind harvest) {
        if (growth == Charms.Kind.SHEPHERD) shepherd(level, post);
        CharmRules.Plant want = growth == Charms.Kind.ORCHARD ? CharmRules.Plant.ORCHARD : growth == Charms.Kind.REED
                ? CharmRules.Plant.REED : growth == Charms.Kind.HERBALIST ? CharmRules.Plant.HERB : CharmRules.Plant.NONE;
        boolean soil = harvest == Charms.Kind.RICH_SOIL;
        if (want == CharmRules.Plant.NONE && !soil) return;
        Block rich = soil ? ForgeRegistries.BLOCKS.getValue(RICH_FARMLAND) : null;
        if (rich == Blocks.AIR) rich = null;
        for (BlockPos p : BlockPos.betweenClosed(post.offset(-3, -1, -3), post.offset(3, 1, 3))) {
            BlockState s = level.getBlockState(p);
            if (want != CharmRules.Plant.NONE && CharmRules.extraTick(plant(s), want, level.getRandom().nextDouble()))
                s.randomTick(level, p.immutable(), level.getRandom());
            if (rich != null && s.is(Blocks.FARMLAND)
                    && CharmRules.soilSpreads(true, richBeside(level, p, rich), level.getRandom().nextDouble())) {
                BlockState to = rich.defaultBlockState();
                if (to.hasProperty(FarmBlock.MOISTURE)) to = to.setValue(FarmBlock.MOISTURE, s.getValue(FarmBlock.MOISTURE));
                level.setBlock(p.immutable(), to, 3);
            }
        }
    }

    private static boolean richBeside(ServerLevel level, BlockPos p, Block rich) {
        for (Direction d : Direction.Plane.HORIZONTAL) if (level.getBlockState(p.relative(d)).is(rich)) return true;
        return false;
    }

    /** Shepherd's Charm: animals in the patch grow up and get ready to breed again one pass sooner each pass. */
    private static void shepherd(ServerLevel level, BlockPos post) {
        AABB box = new AABB(post.offset(-3, -1, -3), post.offset(4, 3, 4));
        for (Animal a : level.getEntitiesOfClass(Animal.class, box)) {
            int age = a.getAge();
            if (age < 0) a.setAge(CropJobs.babyAge(age));
            else if (age > 0) a.setAge(CropJobs.breedingWait(age));
        }
    }

    /** CharmLoot: one more of a fully grown crop's harvest near a Rich Soil (Farmer's Delight) or Herbalist's Charm. */
    public static List<ItemStack> harvest(ServerLevel level, BlockPos pos, BlockState state, List<ItemStack> drops) {
        if (drops.isEmpty()) return drops;
        int[] st = com.aof.mysticalbees.Pollination.stage(state);
        boolean grown = st != null && st[0] >= st[1];
        if (!grown) return drops;
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        List<ItemStack> charms = PostIndex.charmsReaching(level, pos);
        boolean charmed = (id != null && "farmersdelight".equals(id.getNamespace()) && Charms.has(charms, Charms.Kind.RICH_SOIL))
                || (plant(state) == CharmRules.Plant.HERB && Charms.has(charms, Charms.Kind.HERBALIST));
        if (!CharmRules.extraHarvest(true, charmed, level.getRandom().nextDouble())) return drops;
        ItemStack pick = drops.get(0);
        for (ItemStack d : drops)   // the produce, not the seed that replants the crop
            if (!(d.getItem() instanceof net.minecraft.world.item.BlockItem bi && bi.getBlock() == state.getBlock())) { pick = d; break; }
        List<ItemStack> out = new ArrayList<>(drops);
        out.add(pick.copyWithCount(1));
        return out;
    }
}
