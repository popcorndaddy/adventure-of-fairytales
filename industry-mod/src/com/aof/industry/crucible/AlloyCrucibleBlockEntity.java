package com.aof.industry.crucible;

import com.aof.industry.Registry;
import com.aof.industry.anim.CrucibleMotion;
import com.aof.industry.machine.HearthSmelterBlockEntity;
import com.aof.industry.machine.MachineBlock;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.machine.Upgrade;
import com.aof.industry.press.PressingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;

/**
 * The Alloy Crucible: melts up to three metals together, then waits with the metal ready. The mould holds one ingot (Colten,
 * 20 Dec): pull the lever to pour one, let it cool, right-click to pop it out, then pour the next, until the pot is empty.
 * A redstone pulse or the Auto-output upgrade can pull the lever too. A pour takes {@link CrucibleMotion#DONE} ticks. Slots: 0-2 ingredients, 3 fuel, 4 result, 5-7 Speed, Efficiency, Auto-output.
 */
public final class AlloyCrucibleBlockEntity extends MachineBlockEntity {
    public static final int IN = 0, FUEL = 3, OUT = 4, UPG = 5, SIZE = 8;
    private static final int[] TOP = {0, 1, 2}, BOTTOM = {4}, SIDES = {3};

    private PressingRecipe current;
    private double progress;
    private int time;
    /** Molten metal waiting in the pot, or on its way into the mould ({@code pourTicks} above 0 while it pours). */
    private ItemStack molten = ItemStack.EMPTY;
    private int pourTicks;
    /** Ingots in the batch that was melted, so the pot shows how much is left. */
    private int batch;
    private boolean castShown;
    // the mould as clients see it
    private ItemStack cast = ItemStack.EMPTY;
    private boolean powered;
    private int shownStep = -1;
    // client
    private long pourStart = Long.MIN_VALUE / 2;
    private double level01, prevLevel01, target01;
    private int lastBeat;

    public final ContainerData data = new ContainerData() {
        @Override public int get(int i) { return i == 0 ? burnPermille() : i == 1 ? (!molten.isEmpty() ? 1000 : time <= 0 ? 0 : (int) (1000 * progress / time)) : ready() ? 1 : 0; }
        @Override public void set(int i, int v) {}
        @Override public int getCount() { return 3; }
    };

    public AlloyCrucibleBlockEntity(BlockPos pos, BlockState state) { super(Registry.ALLOY_CRUCIBLE_BE.get(), pos, state, SIZE); }

    private List<ItemStack> inputs() { return List.of(items.get(0), items.get(1), items.get(2)); }
    private List<PressingRecipe> recipes() { return level == null ? List.of() : level.getRecipeManager().getAllRecipesFor(Registry.ALLOYING.get()); }
    private PressingRecipe find() {
        if (current != null && current.matches(inputs(), ItemStack.EMPTY)) return current;
        for (PressingRecipe r : recipes()) if (r.matches(inputs(), ItemStack.EMPTY)) return r;
        return null;
    }

    // ---- melting ----
    @Override protected boolean hasWork() {
        PressingRecipe r = molten.isEmpty() ? find() : null;
        if (r != current) { current = r; progress = 0; }
        return r != null;
    }
    @Override protected void work(double amount) {
        time = current.time();
        progress += amount;
        if (progress < time) return;
        int[] pick = current.assignment(inputs(), ItemStack.EMPTY);
        for (int k = 0; k < pick.length; k++) items.get(pick[k]).shrink(current.inputs().get(k).count());
        molten = current.result().copy(); batch = molten.getCount();
        progress = 0; current = null;
        level.playSound(null, worldPosition, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 0.9f, 0.7f);
        syncToClients();
    }
    @Override protected double unitsEach() { return current == null ? 0 : current.time() / (double) Math.max(1, current.result().getCount()); }
    @Override protected boolean hasInputs() { return !inputs().stream().allMatch(ItemStack::isEmpty); }

    // ---- pouring ----
    /** The metal has melted and nobody has poured it yet. */
    public boolean ready() { return !molten.isEmpty() && pourTicks == 0; }
    public ItemStack molten() { return molten; }
    /** The ingot in the mould (cold once it's there), or empty. */
    public ItemStack cast() { return level != null && level.isClientSide ? cast : items.get(OUT); }
    public boolean isPouring() { return pourTicks > 0; }
    /** How much of the batch is in the pot, counting one that's being poured (0 to 1). */
    public double potFill() { return molten.isEmpty() ? 0 : molten.getCount() / (double) Math.max(batch, molten.getCount()); }
    public double oneIngot() { return 1.0 / Math.max(1, Math.max(batch, molten.getCount())); }
    /** Knock the cooled ingot out of the mould; it hops up off the shelf towards whoever did it. */
    public boolean popOut(net.minecraft.world.entity.player.Player p) {
        ItemStack s = items.get(OUT);
        if (s.isEmpty() || level == null) return false;
        items.set(OUT, ItemStack.EMPTY);
        double[] c = HearthSmelterBlockEntity.rotate(0, -5.5 / 16, getBlockState().getValue(MachineBlock.FACING));
        double x = worldPosition.getX() + 0.5 + c[0], y = worldPosition.getY() + 0.62, z = worldPosition.getZ() + 0.5 + c[1];
        var e = new net.minecraft.world.entity.item.ItemEntity(level, x, y, z, s, (p.getX() - x) * 0.04, 0.22, (p.getZ() - z) * 0.04);
        e.setPickUpDelay(8);
        level.addFreshEntity(e);
        level.playSound(null, worldPosition, SoundEvents.CHAIN_HIT, SoundSource.BLOCKS, 0.9f, 1.3f);
        setChanged(); syncToClients();
        return true;
    }
    /** Pull the lever: one ingot's worth runs into the mould. False while the mould is full. */
    public boolean pour() {
        if (!ready() || !items.get(OUT).isEmpty()) return false;
        pourTicks = 1; pourStart = level.getGameTime();
        level.playSound(null, worldPosition, SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.8f, 0.7f);
        setChanged(); syncToClients();
        return true;
    }
    void signal(boolean on) { if (on && !powered) pour(); powered = on; }

    @Override public void serverTick() {
        super.serverTick();
        if (pourTicks > 0 && ++pourTicks > CrucibleMotion.DONE) {
            items.set(OUT, molten.copyWithCount(1));
            molten.shrink(1); if (molten.isEmpty()) batch = 0;
            pourTicks = 0; castShown = true;
            madeItems(1);
            syncToClients();
        } else if (ready() && upgrades(Upgrade.OUTPUT) > 0) pour();
        if (castShown == items.get(OUT).isEmpty()) { castShown = !castShown; syncToClients(); }          // a hopper or pipe took it
        int step = !molten.isEmpty() ? 8 : time > 0 && current != null ? (int) (8 * progress / time) : 0;
        if (step != shownStep) { shownStep = step; syncToClients(); }
    }

    // ---- crates and pipes ----
    @Override protected boolean takeIngredients(net.minecraftforge.items.IItemHandler src) {
        if (level == null || hasInputs()) return false;
        for (PressingRecipe r : recipes()) {
            int[] from = new int[r.inputs().size()]; boolean[] used = new boolean[src.getSlots()]; boolean ok = true;
            for (int k = 0; k < from.length && ok; k++) {
                var c = r.inputs().get(k); from[k] = -1;
                for (int i = 0; i < src.getSlots(); i++)
                    if (!used[i] && c.ingredient().test(src.getStackInSlot(i)) && src.getStackInSlot(i).getCount() >= c.count()) { from[k] = i; used[i] = true; break; }
                ok = from[k] >= 0;
            }
            if (!ok) continue;
            for (int k = 0; k < from.length; k++) items.set(k, src.extractItem(from[k], r.inputs().get(k).count(), false));
            return true;
        }
        return false;
    }
    /** Only metals some alloy uses together with everything already here, so a pipe can't jam it. */
    @Override public boolean goesWithInputs(ItemStack s) {
        if (feedFuel(s) && !hasInputs()) return false;
        for (PressingRecipe r : recipes())
            if (r.inputs().stream().anyMatch(c -> c.ingredient().test(s))
                    && inputs().stream().allMatch(in -> in.isEmpty() || r.inputs().stream().anyMatch(c -> c.ingredient().test(in)))) return true;
        return false;
    }

    @Override protected int fuelSlot() { return FUEL; }
    @Override protected int[] outputSlots() { return new int[]{OUT}; }
    @Override protected int upgradeSlot(Upgrade u) { return UPG + u.ordinal(); }
    @Override public int[] getSlotsForFace(Direction d) { return d == Direction.UP ? TOP : d == Direction.DOWN ? BOTTOM : SIDES; }
    @Override public boolean canPlaceItem(int i, ItemStack s) {
        return i < FUEL || i == FUEL && burnTime(s) > 0 || i >= UPG && Upgrade.values()[i - UPG].is(s);
    }
    @Override public boolean canPlaceItemThroughFace(int i, ItemStack s, Direction d) {
        if (i == FUEL) return burnTime(s) > 0;
        if (i > FUEL || !goesWithInputs(s)) return false;
        for (int k = 0; k < FUEL; k++) if (k != i && ItemStack.isSameItemSameTags(items.get(k), s)) return false;     // one slot for each metal
        return items.get(i).isEmpty() || ItemStack.isSameItemSameTags(items.get(i), s);
    }
    @Override public boolean canTakeItemThroughFace(int i, ItemStack s, Direction d) { return d == Direction.DOWN && i == OUT; }
    @Override protected Component getDefaultName() { return getBlockState().getBlock().getName(); }
    @Override protected AbstractContainerMenu createMenu(int id, Inventory inv) { return new CrucibleMenu(id, inv, this, data); }

    // ---- saving and sending ----
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        if (progress > 0) t.putDouble("Progress", progress);
        if (!molten.isEmpty()) { t.put("Molten", molten.save(new CompoundTag())); t.putInt("Pour", pourTicks); t.putInt("Batch", batch); }
        if (powered) t.putBoolean("Powered", true);
    }
    @Override public void load(CompoundTag t) {
        super.load(t);
        progress = t.getDouble("Progress"); molten = ItemStack.of(t.getCompound("Molten")); pourTicks = t.getInt("Pour"); batch = t.getInt("Batch"); powered = t.getBoolean("Powered");
        if (progress > 0 && level != null) current = find();
    }
    @Override public void onLoad() { super.onLoad(); double p = progress; current = find(); progress = current == null ? 0 : p; }
    @Override protected void writeClientData(CompoundTag t) {
        super.writeClientData(t);
        t.put("Molten", molten.save(new CompoundTag())); t.putInt("Pour", pourTicks); t.putInt("Batch", batch); t.put("Cast", items.get(OUT).save(new CompoundTag())); t.putByte("Step", (byte) Math.max(0, shownStep));
    }
    @Override protected void readClientData(CompoundTag t) {
        super.readClientData(t);
        molten = ItemStack.of(t.getCompound("Molten")); batch = t.getInt("Batch"); cast = ItemStack.of(t.getCompound("Cast"));
        target01 = molten.isEmpty() ? t.getByte("Step") / 8.0 : potFill();
        int was = pourTicks; pourTicks = t.getInt("Pour");
        if (pourTicks > 0 && was == 0 && level != null) { pourStart = level.getGameTime() - pourTicks; lastBeat = pourTicks; }
        if (pourTicks == 0 && was > 0) level01 = prevLevel01 = target01;
    }

    // ---- client ----
    /** Ticks into the pour, or -1. */
    public double pouring(float pt) { return pourTicks <= 0 || level == null ? -1 : Math.min(CrucibleMotion.DONE, level.getGameTime() - pourStart + pt); }
    /** How full of molten metal the pot is while it melts and waits (0 to 1). */
    public double melted(float pt) { return prevLevel01 + (level01 - prevLevel01) * pt; }

    @Override public void clientTick() {
        prevLevel01 = level01;
        level01 += (target01 - level01) * 0.08;
        if (level == null) return;
        if (pourTicks <= 0) {                                                        // a bubble now and then while it's hot
            if (level01 > 0.5 && getBlockState().getValue(MachineBlock.LIT) | ready() && level.random.nextInt(50) == 0) sound(SoundEvents.LAVA_POP, 0.35f, 0.8f, 0);
            return;
        }
        int t = (int) pouring(0);
        for (int b = lastBeat + 1; b <= t; b++) beat(b);
        lastBeat = t;
    }
    private void beat(int t) {
        if (t == CrucibleMotion.FALL + 1) sound(SoundEvents.BUCKET_EMPTY_LAVA, 0.6f, 1.1f, -0.35);
        if (t > CrucibleMotion.FALL + 3 && t < CrucibleMotion.STOP && t % 4 == 0) drop(ParticleTypes.LAVA, 0);
        if (t == CrucibleMotion.HOME) sound(SoundEvents.ANVIL_PLACE, 0.15f, 1.5f, 0);
        if (t == 58) sound(SoundEvents.LAVA_EXTINGUISH, 0.35f, 1.2f, -0.35);
        if (t > 54 && t < CrucibleMotion.DONE - 8 && t % 5 == 0) drop(ParticleTypes.SMOKE, 0.02);
    }
    private void drop(net.minecraft.core.particles.ParticleOptions p, double up) {
        double[] c = HearthSmelterBlockEntity.rotate((level.random.nextDouble() - 0.5) * 0.3, -5.5 / 16, getBlockState().getValue(MachineBlock.FACING));
        level.addParticle(p, worldPosition.getX() + 0.5 + c[0], worldPosition.getY() + 0.58, worldPosition.getZ() + 0.5 + c[1], 0, up, 0);
    }
    private void sound(SoundEvent s, float volume, float pitch, double front) {
        level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() + 0.6, worldPosition.getZ() + 0.5, s, SoundSource.BLOCKS, volume, pitch + level.random.nextFloat() * 0.1f, false);
    }
    @Override public void animate(BlockState state, net.minecraft.util.RandomSource r) {
        if (!state.getValue(MachineBlock.LIT)) return;
        double[] c = HearthSmelterBlockEntity.rotate((r.nextDouble() - 0.5) * 0.3, -7.2 / 16, state.getValue(MachineBlock.FACING));
        double x = worldPosition.getX() + 0.5 + c[0], y = worldPosition.getY() + 0.25 + r.nextDouble() * 0.1, z = worldPosition.getZ() + 0.5 + c[1];
        level.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0, 0.005, 0);
        if (r.nextInt(8) == 0) sound(SoundEvents.FURNACE_FIRE_CRACKLE, 0.7f, 0.9f, 0);
    }
}
