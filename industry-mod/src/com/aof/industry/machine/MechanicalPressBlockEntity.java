package com.aof.industry.machine;

import com.aof.industry.Registry;
import com.aof.industry.press.PressingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * Mechanical Press: crushes, alloys and stamps, chosen by the die (or no die) and what goes in.
 * Slots: 0-2 inputs, 3 die, 4 fuel, 5 output, 6-8 Speed, Efficiency, Auto-output.
 *
 * Motion: the server tells clients when a stroke runs and how fast; each client advances the stroke itself every tick
 * and the renderer interpolates between ticks, so the head glides instead of stepping.
 */
public final class MechanicalPressBlockEntity extends MachineBlockEntity {
    @Override public boolean acceptsRotation() { return true; }

    public static final int IN = 0, DIE = 3, FUEL = 4, OUT = 5, SIZE = 9;
    public static final TagKey<Item> DIES = ItemTags.create(new ResourceLocation("aof_industry", "dies"));
    private static final int[] TOP = {0, 1, 2}, BOTTOM = {5}, SIDES = {4};
    /** Stroke phases (fractions of one recipe's time): wind up, stamp, hold, rise. */

    private PressingRecipe current;
    private double progress;
    private int time;
    // client-side mirror for the renderer
    private boolean working;
    private double rate;
    private double clientProgress, prevClientProgress;
    private ItemStack shown = ItemStack.EMPTY;

    public final ContainerData data = new ContainerData() {
        @Override public int get(int i) { return i == 0 ? burnPermille() : time <= 0 ? 0 : (int) (1000 * progress / time); }
        @Override public void set(int i, int v) {}
        @Override public int getCount() { return 2; }
    };

    public MechanicalPressBlockEntity(BlockPos pos, BlockState state) {
        super(Registry.MECHANICAL_PRESS_BE.get(), pos, state, SIZE);
    }

    private List<ItemStack> inputs() { return List.of(items.get(0), items.get(1), items.get(2)); }

    private PressingRecipe find() {
        if (level == null) return null;
        if (current != null && current.matches(inputs(), items.get(DIE))) return current;
        for (PressingRecipe r : level.getRecipeManager().getAllRecipesFor(Registry.PRESSING.get()))
            if (r.matches(inputs(), items.get(DIE))) return r;
        return null;
    }

    // ---- fed by a touching crate (redesign §9.3) ----
    @Override protected boolean hasInputs() { return !inputs().stream().allMatch(ItemStack::isEmpty); }

    /** With empty inputs: find a recipe that fits the fitted die (or none) whose ingredients the crate has, and take
     *  exactly one craft's worth, each ingredient into its own input slot. */
    @Override protected boolean takeIngredients(net.minecraftforge.items.IItemHandler src) {
        if (level == null || hasInputs()) return false;
        ItemStack die = items.get(DIE);
        for (PressingRecipe r : level.getRecipeManager().getAllRecipesFor(Registry.PRESSING.get())) {
            if (r.needsDie() ? !r.die().test(die) : !die.isEmpty()) continue;
            if (r.inputs().size() > 3) continue;
            int[] from = new int[r.inputs().size()];
            boolean[] used = new boolean[src.getSlots()];
            boolean ok = true;
            for (int k = 0; k < from.length && ok; k++) {
                PressingRecipe.Counted c = r.inputs().get(k);
                from[k] = -1;
                for (int i = 0; i < src.getSlots(); i++) {
                    ItemStack s = src.getStackInSlot(i);
                    if (!used[i] && !s.isEmpty() && c.ingredient().test(s) && s.getCount() >= c.count()) { from[k] = i; used[i] = true; break; }
                }
                ok = from[k] >= 0;
            }
            if (!ok || !fits(r.result())) continue;
            for (int k = 0; k < from.length; k++) items.set(k, src.extractItem(from[k], r.inputs().get(k).count(), false));
            return true;
        }
        return false;
    }

    private boolean fits(ItemStack result) {
        ItemStack out = items.get(OUT);
        return out.isEmpty() || (ItemStack.isSameItemSameTags(out, result) && out.getCount() + result.getCount() <= out.getMaxStackSize());
    }

    @Override protected boolean hasWork() {
        PressingRecipe r = find();
        boolean ok = r != null && fits(r.result());
        if (r != current || !ok) {
            boolean changed = (r != current) || working;
            current = ok ? r : null;
            if (!ok) progress = 0;
            if (changed && !ok && working) { working = false; syncToClients(); }
        }
        return ok;
    }

    @Override protected void work(double amount) {
        time = current.time();
        boolean starting = progress == 0;
        progress += amount;
        double newRate = amount;
        if (starting || !working || newRate != rate) { working = true; rate = newRate; syncToClients(); }
        if (progress >= time) {
            // one stroke presses up to the tier's batch (1/3/5/7), as long as inputs, die, output room and fuel allow
            int batch = BATCH[getBlockState().getBlock() instanceof MachineBlock b ? Math.min(3, b.tier()) : 0];
            double perItem = time * Upgrade.fuelRate(upgrades(Upgrade.SPEED), upgrades(Upgrade.EFFICIENCY)) / workRate();
            PressingRecipe r = current;
            for (int n = 0; n < batch; n++) {
                if (n > 0) {                                    // extra items: same recipe still matches, and fuel pays for them
                    if (!r.matches(inputs(), items.get(DIE)) || !fits(r.result()) || !payExtra(perItem)) break;
                }
                pressOnce(r);
            }
            progress = 0;
            syncToClients();
        }
    }

    public static final int[] BATCH = {1, 3, 5, 7};

    /** Burning but idle: output full (PAUSE), a die recipe matches but there's no die (JAMMED), or nothing to press. */
    @Override protected com.aof.industry.anim.AnimState stalledState() {
        PressingRecipe r = find();
        if (r != null && !fits(r.result())) return com.aof.industry.anim.AnimState.PAUSE;
        if (r == null && items.get(DIE).isEmpty() && level != null)
            for (PressingRecipe d : level.getRecipeManager().getAllRecipesFor(Registry.PRESSING.get()))
                if (d.needsDie() && d.die().getItems().length > 0 && d.matches(inputs(), d.die().getItems()[0]))
                    return com.aof.industry.anim.AnimState.JAMMED;
        return com.aof.industry.anim.AnimState.STARVED;
    }

    private void pressOnce(PressingRecipe r) {
        int[] pick = r.assignment(inputs(), items.get(DIE));
        ItemStack result = r.result().copy();
        for (int k = 0; k < pick.length; k++) items.get(pick[k]).shrink(r.inputs().get(k).count());
        madeItems(result.getCount());
        if (r.needsDie()) {
            ItemStack die = items.get(DIE);
            if (die.hurt(1, level.random, null)) { die.shrink(1); die.setDamageValue(0); }
        }
        ItemStack out = items.get(OUT);
        if (out.isEmpty()) items.set(OUT, result); else out.grow(result.getCount());
    }

    @Override public void serverTick() {
        super.serverTick();
        if (working && !driven()) { working = false; syncToClients(); }
    }

    // ---- client animation ----
    @Override public void clientTick() {
        prevClientProgress = clientProgress;
        if (working && time > 0) {
            clientProgress += rate / time;
            if (clientProgress >= 1) { clientProgress -= 1; prevClientProgress = clientProgress - rate / time; }
        }
        // the stroke sits at the end of each cycle: the ram lands as the item is made (anim/PressStroke)
        if (motion.tickPress(working && time > 0, clientProgress, rate > 0 ? time / rate : 0)) impact();
        // the head starts rising when the impact hold ends (anim/PressStroke: strike ends at 10, hold at 13)
        if (liftIn > 0 && --liftIn == 0 && level != null)
            level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() + 0.6, worldPosition.getZ() + 0.5,
                    com.aof.industry.Registry.PRESS_LIFT.get(), SoundSource.BLOCKS, 0.7f, 0.95f + level.random.nextFloat() * 0.1f, false);
    }

    /** Client: ticks until the lift sound, counted from the impact. */
    private int liftIn;

    public boolean isWorking() { return working; }
    public ItemStack shownItem() { return shown; }

    private void impact() {
        if (level == null) return;
        double x = worldPosition.getX() + 0.5, y = worldPosition.getY() + 6 / 16.0, z = worldPosition.getZ() + 0.5;
        Direction f = getBlockState().getValue(MachineBlock.FACING);
        double[] c = HearthSmelterBlockEntity.rotate(0, -1.5 / 16.0, f);   // the bed sits a little toward the front
        x += c[0]; z += c[1];
        level.playLocalSound(x, y, z, com.aof.industry.Registry.PRESS_STAMP.get(), SoundSource.BLOCKS, 0.7f, 0.95f + level.random.nextFloat() * 0.1f, false);
        liftIn = (int) (com.aof.industry.anim.PressStroke.HOLD_END - com.aof.industry.anim.PressStroke.STRIKE_END);
        for (int i = 0; i < 6; i++)
            level.addParticle(ParticleTypes.POOF, x + (level.random.nextDouble() - 0.5) * 0.3, y, z + (level.random.nextDouble() - 0.5) * 0.3,
                    (level.random.nextDouble() - 0.5) * 0.06, 0.01, (level.random.nextDouble() - 0.5) * 0.06);
        if (!shown.isEmpty())
            for (int i = 0; i < 6; i++)
                level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, shown), x, y, z,
                        (level.random.nextDouble() - 0.5) * 0.15, 0.08, (level.random.nextDouble() - 0.5) * 0.15);
    }

    @Override protected void writeClientData(CompoundTag t) {
        super.writeClientData(t);
        t.putBoolean("Working", working); t.putDouble("Rate", rate); t.putInt("Time", time);
        t.putDouble("Progress", time > 0 ? progress / time : 0);
        ItemStack s = ItemStack.EMPTY;
        for (int i = 0; i < 3; i++) if (!items.get(i).isEmpty()) { s = items.get(i); break; }
        t.put("Shown", s.copyWithCount(1).save(new CompoundTag()));
    }
    @Override protected void readClientData(CompoundTag t) {
        super.readClientData(t);
        boolean w = t.getBoolean("Working");
        rate = t.getDouble("Rate"); time = t.getInt("Time");
        double p = t.getDouble("Progress");
        if (!w) { clientProgress = prevClientProgress = 0; }
        else if (!working || Math.abs(p - clientProgress) > 0.25) { clientProgress = prevClientProgress = p; }
        working = w;
        shown = ItemStack.of(t.getCompound("Shown"));
    }

    @Override public void setItem(int i, ItemStack s) { super.setItem(i, s); if (i <= DIE) syncToClients(); }
    @Override public ItemStack removeItem(int i, int n) { ItemStack r = super.removeItem(i, n); if (i <= DIE) syncToClients(); return r; }

    @Override protected int fuelSlot() { return FUEL; }
    @Override protected int[] outputSlots() { return new int[]{OUT}; }
    @Override protected int upgradeSlot(Upgrade u) {
        return switch (u) { case SPEED -> 6; case EFFICIENCY -> 7; case OUTPUT -> 8; default -> -1; };
    }

    private boolean pressable(ItemStack s) {
        if (level == null) return false;
        for (PressingRecipe r : level.getRecipeManager().getAllRecipesFor(Registry.PRESSING.get()))
            for (PressingRecipe.Counted c : r.inputs()) if (c.ingredient().test(s)) return true;
        return false;
    }

    /** Only what some recipe for this die uses together with everything already in the inputs. Fuel counts as an ingredient
     *  only once its partner is here (coal joins Ember Dust; on its own it's for the firebox). */
    @Override public boolean goesWithInputs(ItemStack s) {
        if (level == null || feedFuel(s) && !hasInputs()) return false;
        ItemStack die = items.get(DIE);
        for (PressingRecipe r : level.getRecipeManager().getAllRecipesFor(Registry.PRESSING.get())) {
            if (r.needsDie() ? !r.die().test(die) : !die.isEmpty()) continue;
            if (r.inputs().stream().noneMatch(c -> c.ingredient().test(s))) continue;
            if (inputs().stream().allMatch(in -> in.isEmpty() || r.inputs().stream().anyMatch(c -> c.ingredient().test(in)))) return true;
        }
        return false;
    }

    @Override public int[] getSlotsForFace(Direction d) { return d == Direction.UP ? TOP : d == Direction.DOWN ? BOTTOM : SIDES; }
    @Override public boolean canPlaceItem(int i, ItemStack s) {
        if (i < DIE) return true;
        if (i == DIE) return s.is(DIES);
        if (i == FUEL) return burnTime(s) > 0;
        if (i == 6) return Upgrade.SPEED.is(s);
        if (i == 7) return Upgrade.EFFICIENCY.is(s);
        if (i == 8) return Upgrade.OUTPUT.is(s);
        return false;
    }
    @Override public boolean canPlaceItemThroughFace(int i, ItemStack s, Direction d) {
        if (i < DIE) {
            // keep each kind of item in one slot: hoppers would otherwise spread a stack over all three inputs
            ItemStack cur = items.get(i);
            if (!cur.isEmpty()) return ItemStack.isSameItemSameTags(cur, s);
            for (int j = 0; j < DIE; j++) if (j != i && ItemStack.isSameItemSameTags(items.get(j), s)) return false;
            return pressable(s);
        }
        return i == FUEL && burnTime(s) > 0;
    }
    @Override public boolean canTakeItemThroughFace(int i, ItemStack s, Direction d) { return d == Direction.DOWN && i == OUT; }

    @Override protected Component getDefaultName() { return getBlockState().getBlock().getName(); }
    @Override protected AbstractContainerMenu createMenu(int id, Inventory inv) { return new PressMenu(id, inv, this, data); }

    @Override protected void saveAdditional(CompoundTag tag) { super.saveAdditional(tag); tag.putDouble("Progress", progress); }
    @Override public void load(CompoundTag tag) { super.load(tag); progress = tag.getDouble("Progress"); }
}
