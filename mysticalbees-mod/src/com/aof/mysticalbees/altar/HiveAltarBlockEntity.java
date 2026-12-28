package com.aof.mysticalbees.altar;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The Hive Altar: Mystical Agriculture's infusion, but the centre and every pedestal hold a whole stack and one activation
 * runs up to 8 crafts at once. It runs any of Mystical Agriculture's infusion recipes, read straight from the recipe manager.
 * Activated like theirs: a redstone signal or a right-click with their wand.
 */
public class HiveAltarBlockEntity extends StackHolder {
    /** The same eight spots as Mystical Agriculture's pedestals, in the same order. */
    static final int[][] PEDESTALS = {{3, 0}, {0, 3}, {-3, 0}, {0, -3}, {2, 2}, {2, -2}, {-2, 2}, {-2, -2}};
    private ItemStack output = ItemStack.EMPTY;
    private int progress;
    private boolean active;

    /** When the upgrade began (HiveAltarForming), or -1. */
    public long formingStart = -1;

    public HiveAltarBlockEntity(BlockPos p, BlockState s) { super(HiveAltar.ALTAR_BE.get(), p, s); }

    void beginForming(long start) { formingStart = start; changed(); }

    public boolean awakened() { return getBlockState().getBlock() instanceof HiveAltarBlock b && b.awakened; }

    /** The upgrade's sounds and particles at its beats, then the end: the blocks drawn by the renderer go back to their models. */
    private static void forming(Level level, BlockPos pos, HiveAltarBlockEntity be) {
        long t = level.getGameTime() - be.formingStart;
        if (level instanceof ServerLevel sl) {
            double x = pos.getX() + 0.5, y = pos.getY() + 1, z = pos.getZ() + 0.5;
            if (t == 2) sl.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0f, 0.8f);
            for (int i = 0; i < 8; i++) if (t == HiveAltarForming.ANTICIPATION_END + i * 3)
                sl.playSound(null, pos.offset(HiveAltarForming.RING[i][0], 0, HiveAltarForming.RING[i][1]), SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.BLOCKS, 0.7f, 1.2f);
            if (t == 30) sl.playSound(null, pos, SoundEvents.BEEHIVE_WORK, SoundSource.BLOCKS, 1.0f, 1.0f);
            if (t == 46) sl.playSound(null, pos, SoundEvents.BEE_LOOP, SoundSource.BLOCKS, 0.8f, 1.1f);
            if (t == HiveAltarForming.GATHER_END) sl.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.0f, 1.0f);
            for (int i = 0; i < 8; i++) if (t == (long) Math.ceil(HiveAltarForming.reshapeAt(i))) {
                BlockPos p = pos.offset(HiveAltarForming.RING[i][0], 0, HiveAltarForming.RING[i][1]);
                sl.playSound(null, p, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 0.9f, 0.9f);
                sl.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK, net.minecraft.world.level.block.Blocks.HONEYCOMB_BLOCK.defaultBlockState()),
                        p.getX() + 0.5, p.getY() + 0.6, p.getZ() + 0.5, 14, 0.25, 0.3, 0.25, 0.05);
            }
            if (t == HiveAltarForming.PULSE_AT) {
                sl.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.0f, 1.2f);
                sl.playSound(null, pos, SoundEvents.BEEHIVE_ENTER, SoundSource.BLOCKS, 1.2f, 0.8f);
                sl.sendParticles(ParticleTypes.WAX_ON, x, y, z, 40, 2.0, 0.3, 2.0, 0.1);
            }
            if (t == 144) sl.playSound(null, pos, SoundEvents.BEEHIVE_ENTER, SoundSource.BLOCKS, 0.8f, 1.1f);
        }
        if (t < HiveAltarForming.LENGTH) return;
        be.formingStart = -1; be.formingFrom = "";
        for (BlockPos p : be.pedestalPositions()) {
            BlockState s = level.getBlockState(p);
            if (s.hasProperty(HivePedestalBlock.FORMING)) level.setBlock(p, s.setValue(HivePedestalBlock.FORMING, false), 3);
            if (level.getBlockEntity(p) instanceof HivePedestalBlockEntity pe) pe.endForming();
        }
        BlockState s = level.getBlockState(pos);
        if (s.hasProperty(HiveAltarBlock.FORMING)) level.setBlock(pos, s.setValue(HiveAltarBlock.FORMING, false), 3);
        be.changed();
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, HiveAltarBlockEntity be) {
        if (be.formingStart < 0) return;
        long t = level.getGameTime() - be.formingStart;
        if (t >= 0 && t < HiveAltarForming.LENGTH) com.aof.mysticalbees.client.HiveAltarFx.tick(level, pos, t);
    }

    public ItemStack output() { return output; }
    public void setOutput(ItemStack s) { output = s; changed(); }
    public int progress() { return progress; }
    public void activate() { active = true; }

    @SuppressWarnings("unchecked")
    static RecipeType<Recipe<Container>> infusion() {
        return (RecipeType<Recipe<Container>>) net.minecraftforge.registries.ForgeRegistries.RECIPE_TYPES.getValue(new ResourceLocation("mysticalagriculture", "infusion"));
    }

    public List<BlockPos> pedestalPositions() {
        List<BlockPos> l = new ArrayList<>();
        for (int[] o : PEDESTALS) l.add(worldPosition.offset(o[0], 0, o[1]));
        return l;
    }

    List<HivePedestalBlockEntity> pedestals() {
        List<HivePedestalBlockEntity> l = new ArrayList<>();
        if (level == null) return l;
        for (BlockPos p : pedestalPositions()) if (level.getBlockEntity(p) instanceof HivePedestalBlockEntity pe) l.add(pe);
        return l;
    }

    /** One of everything: slot 0 the centre, then the pedestals in order, as Mystical Agriculture's recipes expect. */
    private SimpleContainer single(List<HivePedestalBlockEntity> peds) {
        SimpleContainer c = new SimpleContainer(9);
        c.setItem(0, stack.copyWithCount(Math.min(1, stack.getCount())));
        for (int i = 0; i < peds.size() && i < 8; i++) { ItemStack s = peds.get(i).stack(); c.setItem(i + 1, s.isEmpty() ? ItemStack.EMPTY : s.copyWithCount(1)); }
        return c;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, HiveAltarBlockEntity be) {
        if (be.formingStart >= 0) { forming(level, pos, be); return; }
        if (be.stack.isEmpty()) { be.reset(); return; }
        if (!be.active && level.hasNeighborSignal(pos)) be.active = true;
        if (!be.active) { be.progress = 0; return; }
        RecipeType<Recipe<Container>> type = infusion();
        List<HivePedestalBlockEntity> peds = be.pedestals();
        SimpleContainer one = be.single(peds);
        Optional<Recipe<Container>> r = type == null ? Optional.empty() : level.getRecipeManager().getRecipeFor(type, one, level);
        if (r.isEmpty()) { be.reset(); return; }
        ItemStack result = r.get().assemble(one, level.registryAccess());
        if (!be.output.isEmpty() && !ItemStack.isSameItemSameTags(be.output, result)) { be.reset(); return; }   // take the last result out first
        if (HiveAltarRules.fit(1, be.output.getCount(), result.getCount(), result.getMaxStackSize()) == 0) { be.reset(); return; }   // output full
        be.progress++;
        if (level instanceof ServerLevel sl && be.progress % 4 == 0)
            for (HivePedestalBlockEntity p : peds) {
                if (p.stack().isEmpty()) continue;
                BlockPos pp = p.getBlockPos();
                sl.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, p.stack()), pp.getX() + 0.5, pp.getY() + 1.2, pp.getZ() + 0.5, 0,
                        pos.getX() - pp.getX(), 0.25, pos.getZ() - pp.getZ(), 0.18);
            }
        if (be.progress % 2 == 0) be.changed();   // the client draws the circling bees from progress
        if (be.progress < HiveAltarRules.craftTicks(be.awakened())) return;
        be.craft(level, r.get(), one, peds, result);
    }

    private void craft(Level level, Recipe<Container> recipe, SimpleContainer one, List<HivePedestalBlockEntity> peds, ItemStack result) {
        int[] counts = new int[8], needed = new int[8];
        for (int i = 0; i < peds.size() && i < 8; i++) { counts[i] = peds.get(i).stack().getCount(); needed[i] = peds.get(i).stack().isEmpty() ? 0 : 1; }
        int n = HiveAltarRules.batch(stack.getCount(), counts, needed, HiveAltarRules.maxBatch(awakened()));
        n = HiveAltarRules.fit(n, output.getCount(), result.getCount(), result.getMaxStackSize());
        if (n <= 0) { reset(); return; }
        var remaining = recipe.getRemainingItems(one);   // buckets and the like, once per craft
        List<ItemStack> spill = new ArrayList<>();
        for (int i = 0; i < peds.size() && i < 8; i++) {
            HivePedestalBlockEntity p = peds.get(i);
            if (p.stack().isEmpty()) continue;
            ItemStack left = p.stack().copy(); left.shrink(n);
            ItemStack back = remaining.get(i + 1);
            if (!back.isEmpty()) { if (left.isEmpty()) left = back.copyWithCount(Math.min(back.getMaxStackSize(), back.getCount() * n)); else spill.add(back.copyWithCount(back.getCount() * n)); }
            p.setStack(left);
            if (level instanceof ServerLevel sl) sl.sendParticles(ParticleTypes.SMOKE, p.getBlockPos().getX() + 0.5, p.getBlockPos().getY() + 1.2, p.getBlockPos().getZ() + 0.5, 6, 0.1, 0.1, 0.1, 0.02);
        }
        ItemStack centre = stack.copy(); centre.shrink(n);
        ItemStack centreBack = remaining.get(0);
        if (!centreBack.isEmpty()) { if (centre.isEmpty()) centre = centreBack.copyWithCount(centreBack.getCount() * n); else spill.add(centreBack.copyWithCount(centreBack.getCount() * n)); }
        stack = centre;
        output = output.isEmpty() ? result.copyWithCount(result.getCount() * n) : output.copyWithCount(output.getCount() + result.getCount() * n);
        for (ItemStack s : spill) Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.2, worldPosition.getZ() + 0.5, s);
        if (level instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.HAPPY_VILLAGER, worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, 10, 0.3, 0.3, 0.3, 0.1);
            sl.playSound(null, worldPosition, SoundEvents.BEEHIVE_WORK, SoundSource.BLOCKS, 1.0f, 1.0f);
        }
        reset();
        changed();
    }

    private void reset() {
        boolean was = progress > 0 || active;
        progress = 0; active = false;
        if (was) changed();
    }

    @Override public void load(CompoundTag t) {
        super.load(t);
        output = ItemStack.of(t.getCompound("Output"));
        progress = t.getInt("Progress");
        active = t.getBoolean("Active");
        formingStart = t.contains("FormingStart") ? t.getLong("FormingStart") : -1;
    }
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        t.put("Output", output.save(new CompoundTag()));
        t.putInt("Progress", progress);
        t.putBoolean("Active", active);
        t.putLong("FormingStart", formingStart);
    }
    @Override public AABB getRenderBoundingBox() { return new AABB(worldPosition).inflate(formingStart >= 0 ? 8 : 2); }   // the bees fly in from far off
}
