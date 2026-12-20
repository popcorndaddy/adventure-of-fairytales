package com.aof.industry.machine;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Hearth Smelter: the base tier works exactly like a furnace (one input, one output, vanilla speed). Each tier adds
 * lanes that smelt side by side (1, 3, 5, 7: Hearth, Iron-bound, Emberbrass, Moonsilver); Speed makes every lane
 * faster, Efficiency stretches the fuel.
 * Slots: 0-6 inputs, 7-13 outputs (lane i uses i and 7+i), 14 fuel, 15-17 Speed, Efficiency, Auto-output.
 */
public final class HearthSmelterBlockEntity extends MachineBlockEntity {
    public static final int IN = 0, OUT = 7, FUEL = 14, UPG = 15, SIZE = 18, MAX_LANES = 7, LAYOUT = 2;
    public static final int[] TIER_LANES = {1, 3, 5, 7};
    private static final int[] TOP = {0, 1, 2, 3, 4, 5, 6}, BOTTOM = {7, 8, 9, 10, 11, 12, 13, 14}, SIDES = {14};

    private final double[] progress = new double[MAX_LANES];
    private final int[] total = new int[MAX_LANES];
    private final Map<Item, Optional<SmeltingRecipe>> recipes = new HashMap<>();

    /** Synced to the screen as per-mille values (container data travels as 16-bit numbers). */
    public final ContainerData data = new ContainerData() {
        @Override public int get(int i) {
            if (i == 0) return burnPermille();
            if (i == 1) return lanes();
            int l = i - 2;
            return total[l] <= 0 ? 0 : (int) (1000 * progress[l] / total[l]);
        }
        @Override public void set(int i, int v) {}
        @Override public int getCount() { return 2 + MAX_LANES; }
    };

    public HearthSmelterBlockEntity(BlockPos pos, BlockState state) {
        super(Registry.HEARTH_SMELTER_BE.get(), pos, state, SIZE);
    }

    public int lanes() { return TIER_LANES[getBlockState().getBlock() instanceof MachineBlock b ? Math.min(3, b.tier()) : 0]; }

    private Optional<SmeltingRecipe> recipe(ItemStack in) {
        if (in.isEmpty() || level == null) return Optional.empty();
        return recipes.computeIfAbsent(in.getItem(), it -> level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SimpleContainer(in), level));
    }

    private boolean canSmelt(int lane) {
        ItemStack in = items.get(IN + lane);
        Optional<SmeltingRecipe> r = recipe(in);
        if (r.isEmpty()) return false;
        ItemStack result = r.get().getResultItem(level.registryAccess());
        ItemStack out = items.get(OUT + lane);
        return out.isEmpty() || (ItemStack.isSameItemSameTags(out, result) && out.getCount() + result.getCount() <= out.getMaxStackSize());
    }

    // ---- fed by a touching crate (redesign §9.3) ----
    @Override protected boolean hasInputs() {
        for (int l = 0; l < lanes(); l++) if (!items.get(IN + l).isEmpty()) return true;
        return false;
    }

    /** One smeltable item into each empty lane whose output has room (never fuel-only items like coal). */
    @Override protected boolean takeIngredients(net.minecraftforge.items.IItemHandler src) {
        boolean moved = false;
        for (int l = 0; l < lanes(); l++) {
            if (!items.get(IN + l).isEmpty()) continue;
            for (int i = 0; i < src.getSlots(); i++) {
                ItemStack s = src.getStackInSlot(i);
                if (s.isEmpty() || feedFuel(s)) continue;
                var r = recipe(s);
                if (r.isEmpty()) continue;
                ItemStack out = items.get(OUT + l), res = r.get().getResultItem(level.registryAccess());
                if (!out.isEmpty() && (!ItemStack.isSameItemSameTags(out, res) || out.getCount() + res.getCount() > out.getMaxStackSize())) continue;
                items.set(IN + l, src.extractItem(i, 1, false));
                moved = true;
                break;
            }
        }
        return moved;
    }

    @Override protected boolean hasWork() {
        for (int l = 0; l < lanes(); l++) if (canSmelt(l)) return true;
        return false;
    }

    /** Burning but idle: some lane has something to smelt and nowhere to put it (PAUSE), else nothing to smelt. */
    @Override protected com.aof.industry.anim.AnimState stalledState() {
        for (int l = 0; l < lanes(); l++) if (recipe(items.get(IN + l)).isPresent()) return com.aof.industry.anim.AnimState.PAUSE;
        return com.aof.industry.anim.AnimState.STARVED;
    }

    @Override protected void work(double amount) {
        int lanes = lanes();
        for (int l = 0; l < MAX_LANES; l++) {
            if (l >= lanes || !canSmelt(l)) { progress[l] = 0; total[l] = 0; continue; }
            SmeltingRecipe r = recipe(items.get(IN + l)).get();
            total[l] = r.getCookingTime();
            progress[l] += amount;
            if (progress[l] >= total[l]) {
                progress[l] = 0;
                ItemStack result = r.getResultItem(level.registryAccess()).copy();
                ItemStack out = items.get(OUT + l);
                if (out.isEmpty()) items.set(OUT + l, result); else out.grow(result.getCount());
                items.get(IN + l).shrink(1);
                madeItems(result.getCount());
            }
        }
    }

    /** Lanes smelt side by side on one fire, so each item takes its share. */
    @Override protected double unitsEach() {
        double perUnit = 0;
        for (int l = 0; l < lanes(); l++) if (canSmelt(l)) { var r = recipe(items.get(IN + l)).get(); perUnit += r.getResultItem(level.registryAccess()).getCount() / (double) r.getCookingTime(); }
        return perUnit <= 0 ? 0 : 1 / perUnit;
    }

    @Override public void clientTick() { motion.tickWheel(getBlockState().getValue(MachineBlock.LIT)); }

    @Override protected int fuelSlot() { return FUEL; }
    @Override protected int[] outputSlots() { return new int[]{7, 8, 9, 10, 11, 12, 13}; }
    @Override protected int upgradeSlot(Upgrade u) { return UPG + u.ordinal(); }

    // ---- faces: top = inputs, sides = fuel, bottom = results (and empty buckets) ----
    @Override public int[] getSlotsForFace(Direction d) { return d == Direction.UP ? TOP : d == Direction.DOWN ? BOTTOM : SIDES; }
    @Override public boolean canPlaceItem(int i, ItemStack s) {
        if (i < OUT) return true;
        if (i == FUEL) return burnTime(s) > 0 || s.is(Items.BUCKET);
        if (i >= UPG) return Upgrade.values()[i - UPG].is(s);
        return false;
    }
    @Override public boolean canPlaceItemThroughFace(int i, ItemStack s, Direction d) {
        if (i < OUT) return i - IN < lanes() && recipe(s).isPresent();
        return i == FUEL && burnTime(s) > 0;
    }
    @Override public boolean canTakeItemThroughFace(int i, ItemStack s, Direction d) {
        return d == Direction.DOWN && ((i >= OUT && i < FUEL) || (i == FUEL && s.is(Items.BUCKET)));
    }

    @Override protected Component getDefaultName() { return getBlockState().getBlock().getName(); }
    @Override protected AbstractContainerMenu createMenu(int id, Inventory inv) { return new SmelterMenu(id, inv, this, data); }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("Layout", LAYOUT);
        for (int l = 0; l < MAX_LANES; l++) { tag.putDouble("Progress" + l, progress[l]); tag.putInt("Total" + l, total[l]); }
    }
    @Override public void load(CompoundTag tag) {
        if (!tag.contains("Layout") && tag.contains("Items")) remapV1(tag);
        super.load(tag);
        for (int l = 0; l < MAX_LANES; l++) { progress[l] = tag.getDouble("Progress" + l); total[l] = tag.getInt("Total" + l); }
    }

    /**
     * 1.21.0 smelters: inputs 0-4, outputs 5-9, fuel 10, upgrades 11-14 (Speed, Parallel, Efficiency, Auto-output).
     * Moves each stack to its new slot; the retired Parallel upgrade has no slot (and no item) any more.
     */
    private static void remapV1(CompoundTag tag) {
        var list = tag.getList("Items", 10);
        var out = new net.minecraft.nbt.ListTag();
        for (int i = 0; i < list.size(); i++) {
            CompoundTag it = list.getCompound(i).copy();
            int s = it.getByte("Slot") & 255, to;
            if (s < 5) to = s; else if (s < 10) to = s + 2; else if (s == 10) to = FUEL;
            else if (s == 11) to = UPG; else if (s == 13) to = UPG + 1; else if (s == 14) to = UPG + 2; else continue;
            it.putByte("Slot", (byte) to);
            out.add(it);
        }
        tag.put("Items", out);
    }

    /** Burning: flames licking out of both fire ports, smoke from the chimney, a furnace crackle now and then. */
    @Override public void animate(BlockState state, RandomSource rand) {
        if (!state.getValue(MachineBlock.LIT)) return;
        Direction f = state.getValue(MachineBlock.FACING);
        double x = worldPosition.getX() + 0.5, y = worldPosition.getY(), z = worldPosition.getZ() + 0.5;
        if (rand.nextDouble() < 0.12) level.playLocalSound(x, y, z, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0f, 1.0f, false);
        double side = (rand.nextDouble() - 0.5) * 0.4;
        for (double py : new double[]{y + 0.45, y + 0.2}) {
            if (rand.nextDouble() < 0.5) continue;
            double px = x + f.getStepX() * 0.47 + f.getClockWise().getStepX() * side;
            double pz = z + f.getStepZ() * 0.47 + f.getClockWise().getStepZ() * side;
            level.addParticle(ParticleTypes.FLAME, px, py + rand.nextDouble() * 0.15, pz, 0, 0, 0);
        }
        // chimney: model coords (11, 16, 12) for a north-facing smelter, turned with the block
        double cx = 11 / 16.0 - 0.5, cz = 12 / 16.0 - 0.5;
        double[] r = rotate(cx, cz, f);
        for (int i = 0; i < 2; i++)
            level.addParticle(ParticleTypes.SMOKE, x + r[0] + (rand.nextDouble() - 0.5) * 0.1, y + 1.02, z + r[1] + (rand.nextDouble() - 0.5) * 0.1, 0, 0.02, 0);
        if (rand.nextDouble() < 0.3)
            level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, x + r[0], y + 1.05, z + r[1], 0, 0.04, 0);
    }

    /** Turn a point given for a north-facing block (x right, z toward the back) to the block's facing. */
    public static double[] rotate(double x, double z, Direction f) {
        return switch (f) {
            case SOUTH -> new double[]{-x, -z};
            case WEST -> new double[]{z, -x};
            case EAST -> new double[]{-z, x};
            default -> new double[]{x, z};
        };
    }
}
