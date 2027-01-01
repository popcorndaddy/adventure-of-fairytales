package com.aof.industry.ore;

import com.aof.industry.anim.AnimState;
import com.aof.industry.machine.HearthSmelterBlockEntity;
import com.aof.industry.machine.MachineBlock;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.machine.Upgrade;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What the Crusher and the Sifter share: one ore in, one or two things out, two upgrades. No fire of their own (walkthrough, 23 Dec):
 * an Ember Generator's heat or rotation drives them. Slots: 0 ore, 1 (unused, was fuel), 2 (and 3) results, then Speed, Efficiency.
 */
public abstract class OreMachineBlockEntity extends MachineBlockEntity {
    public static final int IN = 0, FUEL = 1, OUT = 2;
    private static final int[] TOP = {IN};
    /** One piece of work: what it takes the room of, and how long it takes. */
    public record Job(ItemStack first, ItemStack second, int time) {}

    private final int outs;
    private final int[] bottom;
    private Job job;
    private ItemStack working = ItemStack.EMPTY;
    private double progress;
    // what clients see in the hopper and the trays
    private final ItemStack[] shown = {ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};

    public final ContainerData data = new ContainerData() {
        @Override public int get(int i) { return i == 0 ? burnPermille() : job == null ? 0 : (int) (1000 * progress / job.time()); }
        @Override public void set(int i, int v) {}
        @Override public int getCount() { return 2; }
    };

    protected OreMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int outs) {
        super(type, pos, state, size(outs));
        this.outs = outs; bottom = outs == 1 ? new int[]{OUT} : new int[]{OUT, OUT + 1};
    }
    public static int size(int outs) { return OUT + outs + 2; }
    public static int upg(int outs) { return OUT + outs; }

    /** The work for this ore (the most it can make), or null when the machine can't use it. */
    protected abstract Job find(ItemStack ore);
    /** What this one ore really gives (by default, what the job says). */
    protected ItemStack[] finish(ItemStack ore) { return new ItemStack[]{job.first().copy(), job.second().copy()}; }

    private boolean fits(int slot, ItemStack s) {
        ItemStack o = items.get(slot);
        return s.isEmpty() || o.isEmpty() || ItemStack.isSameItemSameTags(o, s) && o.getCount() + s.getCount() <= o.getMaxStackSize();
    }
    protected boolean room(Job j) { return fits(OUT, j.first()) && (outs < 2 || fits(OUT + 1, j.second())); }

    @Override protected boolean hasWork() {
        ItemStack in = items.get(IN);
        if (!ItemStack.isSameItemSameTags(in, working)) { working = in.copyWithCount(1); progress = 0; }
        job = in.isEmpty() ? null : find(in);
        return job != null && room(job);
    }
    @Override protected void work(double amount) {
        progress += amount;
        if (progress < job.time()) return;
        progress = 0;
        ItemStack[] made = finish(items.get(IN));
        items.get(IN).shrink(1);
        // a Plenty Sigil: now and then one more of the first result, paid in Resonance (walkthrough, 23 Dec)
        if (!made[0].isEmpty() && hasSigil(com.aof.industry.rune.SigilType.PLENTY)
                && (items.get(OUT).isEmpty() ? made[0].getCount() : items.get(OUT).getCount() + made[0].getCount()) < made[0].getMaxStackSize()
                && com.aof.industry.rune.Sigils.plenty(level, worldPosition)) made[0].grow(1);
        int n = 0;
        for (int i = 0; i < outs; i++) {
            if (made[i].isEmpty()) continue;
            n += made[i].getCount();
            if (items.get(OUT + i).isEmpty()) items.set(OUT + i, made[i]); else items.get(OUT + i).grow(made[i].getCount());
        }
        madeItems(n);
    }
    @Override protected double unitsEach() { return job == null ? 0 : job.time() / (double) Math.max(1, job.first().getCount()); }
    @Override protected boolean hasInputs() { return !items.get(IN).isEmpty(); }
    @Override protected AnimState stalledState() { return job != null ? AnimState.PAUSE : AnimState.STARVED; }

    @Override public void serverTick() {
        super.serverTick();
        if (level.getGameTime() % 4 == 0) for (int o : outputSlots()) if (!items.get(o).isEmpty()) eject(o);       // owner, 20 Dec: made things leave, as at the press
        boolean changed = false;
        for (int i = 0; i <= outs; i++) {
            ItemStack s = items.get(i == 0 ? IN : OUT + i - 1);
            if (!ItemStack.isSameItemSameTags(s, shown[i])) { shown[i] = s.copyWithCount(1); changed = true; }
        }
        if (changed) syncToClients();
    }

    // ---- crates, hoppers and pipes ----
    @Override public boolean goesWithInputs(ItemStack s) { return !s.isEmpty() && find(s) != null; }
    /** Turning machines (owner, 29 Dec): no fire and no heat. */
    @Override public boolean acceptsHeat() { return false; }
    @Override protected int fuelSlot() { return -1; }
    @Override protected boolean catchesThrown() { return true; }
    @Override protected int[] outputSlots() { return bottom; }
    @Override protected int upgradeSlot(Upgrade u) { return upg(outs) + u.ordinal(); }
    @Override public int[] getSlotsForFace(Direction d) { return d == Direction.DOWN ? bottom : TOP; }
    @Override public boolean canPlaceItem(int i, ItemStack s) {
        return i == IN ? goesWithInputs(s) : i >= upg(outs) && i - upg(outs) < Upgrade.values().length && Upgrade.values()[i - upg(outs)].is(s);
    }
    @Override public boolean canPlaceItemThroughFace(int i, ItemStack s, Direction d) { return i == IN && canPlaceItem(i, s); }
    @Override public boolean canTakeItemThroughFace(int i, ItemStack s, Direction d) { return d == Direction.DOWN && isOutputSlot(i); }
    @Override protected Component getDefaultName() { return getBlockState().getBlock().getName(); }

    // ---- saving and sending ----
    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); if (progress > 0) t.putDouble("Progress", progress); }
    @Override public void load(CompoundTag t) { super.load(t); progress = t.getDouble("Progress"); working = items.get(IN).copyWithCount(1); }
    @Override protected void writeClientData(CompoundTag t) {
        super.writeClientData(t);
        for (int i = 0; i <= outs; i++) t.put("Shown" + i, shown[i].save(new CompoundTag()));
    }
    @Override protected void readClientData(CompoundTag t) {
        super.readClientData(t);
        for (int i = 0; i <= outs; i++) shown[i] = ItemStack.of(t.getCompound("Shown" + i));
    }

    // ---- client ----
    /** 0 the hopper, 1 and 2 the trays. */
    public ItemStack shown(int i) { return shown[i]; }
    protected abstract SoundEvent workSound();
    /** Where crumbs fly from, in pixels, as the block faces north: height and distance from the front. */
    protected abstract double[] crumbs();
    @Override public void clientTick() {
        motion.flywheel.tick(animState() == AnimState.OPERATE, 4);
        if (level == null || animState() != AnimState.OPERATE || shown[0].isEmpty()) return;
        var r = level.random;
        if (level.getGameTime() % 9 == 0)
            level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5, workSound(), SoundSource.BLOCKS, 0.35f, 0.7f + r.nextFloat() * 0.2f, false);
        if (r.nextInt(3) == 0) {
            double[] at = crumbs(), c = HearthSmelterBlockEntity.rotate((r.nextDouble() - 0.5) * 0.5, at[1] / 16 - 0.5, getBlockState().getValue(MachineBlock.FACING));
            level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, shown[0]), worldPosition.getX() + 0.5 + c[0], worldPosition.getY() + at[0] / 16, worldPosition.getZ() + 0.5 + c[1],
                    (r.nextDouble() - 0.5) * 0.04, 0.02, (r.nextDouble() - 0.5) * 0.04);
        }
    }
    @Override public void animate(BlockState state, net.minecraft.util.RandomSource r) {
        if (!state.getValue(MachineBlock.LIT)) return;
        double[] c = HearthSmelterBlockEntity.rotate((r.nextDouble() - 0.5) * 0.4, -5.5 / 16, state.getValue(MachineBlock.FACING));
        level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + 0.5 + c[0], worldPosition.getY() + 0.14, worldPosition.getZ() + 0.5 + c[1], 0, 0.01, 0);
        if (r.nextInt(8) == 0)
            level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() + 0.2, worldPosition.getZ() + 0.5, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.6f, 0.9f, false);
    }
}
