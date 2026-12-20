package com.aof.industry.machine;

import com.aof.industry.Registry;
import com.aof.industry.press.PressingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/**
 * The Mechanical Press (reworked with the owner, 20 Dec). It has no screen and no firebox: you lay metal on the bed, and a
 * Hand Crank, Water Wheel, Ember Engine or Create shaft drives it. With a bare bed it makes plates; a shape plate on the
 * bed makes that shape instead. Slots: 0 metal, 1 shape plate, 2 finished parts, 3 Speed, 4 Auto-output.
 *
 * Motion: the server tells clients when a stroke runs and how fast; each client advances the stroke itself every tick
 * and the renderer interpolates between ticks, so the ram glides instead of stepping.
 */
public final class MechanicalPressBlockEntity extends MachineBlockEntity {
    public static final int IN = 0, SHAPE = 1, OUT = 2, SPEED = 3, AUTO = 4, SIZE = 5;
    public static final TagKey<Item> SHAPES = ItemTags.create(new ResourceLocation("aof_industry", "shapes"));
    private static final int[] INPUT = {IN}, OUTPUT = {OUT};
    /** Parts per stroke for each tier. */
    public static final int[] BATCH = {1, 3, 5, 7};

    private PressingRecipe current;
    private double progress;
    private int time;
    private boolean working;
    private double rate;
    // client
    private double clientProgress, prevClientProgress;
    private ItemStack making = ItemStack.EMPTY;
    /** Things from a press saved before 20 Dec that have no place in this one. They drop out once. */
    private final List<ItemStack> leftovers = new ArrayList<>();

    public MechanicalPressBlockEntity(BlockPos pos, BlockState state) { super(Registry.MECHANICAL_PRESS_BE.get(), pos, state, SIZE); }
    @Override public boolean acceptsRotation() { return true; }
    @Override public boolean acceptsHeat() { return false; }
    /** The crank turns the screw, so it goes on top (owner, 20 Dec). A belt's pulley bolts to the solid back. */
    @Override public boolean takesCrank(Direction face) { return face == Direction.UP; }
    @Override public boolean takesBelt(Direction face) { return face == getBlockState().getValue(MachineBlock.FACING).getOpposite(); }

    // ---- by hand ----
    /** Right-click: lay metal, a shape plate or an upgrade on it; an empty hand takes the finished parts, or else the metal
     *  back; sneaking with an empty hand takes off the shape plate, then the upgrades. */
    public InteractionResult use(Player p, InteractionHand hand) {
        ItemStack held = p.getItemInHand(hand);
        boolean client = level == null || level.isClientSide;
        if (held.isEmpty()) {
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            for (int i : p.isShiftKeyDown() ? new int[]{SHAPE, AUTO, SPEED} : new int[]{OUT, IN}) {
                if (items.get(i).isEmpty()) continue;
                if (!client) { give(p, i); sound(i == SHAPE ? SoundEvents.CHAIN_PLACE : SoundEvents.ITEM_PICKUP, i == SHAPE ? 0.9f : 0.5f); }
                return InteractionResult.sidedSuccess(client);
            }
            return InteractionResult.PASS;
        }
        for (int i : new int[]{SPEED, AUTO}) if (canPlaceItem(i, held)) {
            int max = i == SPEED ? Upgrade.SPEED.max : Upgrade.OUTPUT.max;
            if (!client) {
                if (items.get(i).getCount() < max) { put(p, held, i, 1); sound(SoundEvents.SMITHING_TABLE_USE, 0.5f); }
                p.displayClientMessage(Component.translatable("message.aof_industry.press.upgrade", held.isEmpty() ? items.get(i).getHoverName() : held.getHoverName(), items.get(i).getCount(), max), true);
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (held.is(SHAPES)) {
            if (!client && !ItemStack.isSameItem(items.get(SHAPE), held)) {
                ItemStack was = items.get(SHAPE), now = held.split(1);
                items.set(SHAPE, now); setChanged();
                p.getInventory().placeItemBackInInventory(was);
                if (!items.get(IN).isEmpty() && !goes(items.get(IN), now)) give(p, IN);       // it can't be made of this metal
                sound(SoundEvents.CHAIN_PLACE, 0.7f); syncToClients();
            }
            return InteractionResult.sidedSuccess(client);
        }
        if (goes(held, items.get(SHAPE))) {
            ItemStack in = items.get(IN);
            if (in.isEmpty() || ItemStack.isSameItemSameTags(in, held) && in.getCount() < in.getMaxStackSize()) {
                if (!client) { put(p, held, IN, 1); sound(SoundEvents.METAL_PLACE, 0.8f + items.get(IN).getCount() * 0.01f); }       // one a click (owner, 20 Dec)
                return InteractionResult.sidedSuccess(client);
            }
            return InteractionResult.CONSUME;
        }
        // a metal the press does know, but not in this shape: say so instead of doing nothing
        if (known(held)) {
            if (!client) p.displayClientMessage(Component.translatable(items.get(SHAPE).isEmpty() ? "message.aof_industry.press.needs_shape" : "message.aof_industry.press.wrong_shape", held.getHoverName(), items.get(SHAPE).getHoverName()), true);
            return InteractionResult.sidedSuccess(client);
        }
        return InteractionResult.PASS;
    }
    private void give(Player p, int slot) { ItemStack s = items.get(slot); items.set(slot, ItemStack.EMPTY); setChanged(); syncToClients(); p.getInventory().placeItemBackInInventory(s); }
    private void put(Player p, ItemStack held, int slot, int n) {
        ItemStack in = items.get(slot); n = Math.min(n, held.getMaxStackSize() - in.getCount());
        items.set(slot, held.copyWithCount(in.getCount() + n));
        if (!p.getAbilities().instabuild) held.shrink(n);
        setChanged(); syncToClients();
    }
    private void sound(SoundEvent s, float pitch) { level.playSound(null, worldPosition, s, SoundSource.BLOCKS, 0.7f, pitch); }

    // ---- recipes ----
    private List<PressingRecipe> recipes() { return level == null ? List.of() : level.getRecipeManager().getAllRecipesFor(Registry.PRESSING.get()); }
    /** Whether this metal can be pressed with this shape plate (or none), however few there are. */
    private boolean goes(ItemStack metal, ItemStack shape) {
        if (!metal.isEmpty()) for (PressingRecipe r : recipes())
            if ((r.needsShape() ? r.shape().test(shape) : shape.isEmpty()) && r.inputs().get(0).ingredient().test(metal)) return true;
        return false;
    }
    private boolean known(ItemStack s) { for (PressingRecipe r : recipes()) if (r.inputs().get(0).ingredient().test(s)) return true; return false; }
    private PressingRecipe find() {
        List<ItemStack> in = List.of(items.get(IN));
        if (items.get(IN).isEmpty()) return null;
        if (current != null && current.matches(in, items.get(SHAPE))) return current;
        for (PressingRecipe r : recipes()) if (r.matches(in, items.get(SHAPE))) return r;
        return null;
    }
    private boolean fits(ItemStack result) {
        ItemStack out = items.get(OUT);
        return out.isEmpty() || ItemStack.isSameItemSameTags(out, result) && out.getCount() + result.getCount() <= out.getMaxStackSize();
    }

    @Override protected boolean hasInputs() { return !items.get(IN).isEmpty(); }
    @Override protected boolean hasWork() {
        PressingRecipe r = find();
        boolean ok = r != null && fits(r.result());
        if (r != current || !ok) {
            if (r != current) progress = 0;
            current = ok ? r : null;
            if (!ok) { progress = 0; if (working) { working = false; syncToClients(); } }
        }
        return ok;
    }
    @Override protected void work(double amount) {
        time = current.time();
        boolean starting = progress == 0;
        progress += amount;
        if (starting || !working || amount != rate) { working = true; rate = amount; syncToClients(); }
        if (progress < time) return;
        PressingRecipe r = current;
        int batch = batch();
        for (int n = 0; n < batch && r.matches(List.of(items.get(IN)), items.get(SHAPE)) && fits(r.result()); n++) {
            items.get(IN).shrink(r.inputs().get(0).count());
            ItemStack out = items.get(OUT);
            if (out.isEmpty()) items.set(OUT, r.result().copy()); else out.grow(r.result().getCount());
            madeItems(r.result().getCount());
        }
        progress = 0;
        syncToClients();
    }

    private int batch() { return BATCH[getBlockState().getBlock() instanceof MachineBlock b ? Math.min(3, b.tier()) : 0]; }
    /** A stroke presses several at once on the better tiers, as long as there's metal for them. */
    @Override protected double unitsEach() {
        if (current == null) return 0;
        int n = Math.max(1, Math.min(batch(), items.get(IN).getCount() / Math.max(1, current.inputs().get(0).count())));
        return current.time() / (double) (n * Math.max(1, current.result().getCount()));
    }

    @Override public com.aof.industry.power.PowerReading power() {
        com.aof.industry.power.PowerReading r = super.power();
        return r.state() == com.aof.industry.power.PowerReading.State.EMPTY ? new com.aof.industry.power.PowerReading(0, 0, 0, r.each(), com.aof.industry.power.PowerReading.State.IDLE) : r;
    }

    @Override public void serverTick() {
        for (ItemStack s : leftovers) net.minecraft.world.level.block.Block.popResource(level, worldPosition, s);
        leftovers.clear();
        super.serverTick();
        if (working && !driven()) { working = false; syncToClients(); }
        if (!items.get(OUT).isEmpty() && level.getGameTime() % 4 == 0) eject();
    }

    /** Finished parts don't wait on the bed (owner, 20 Dec): a belt, pipe or container touching the press takes them; with none, they
     *  pop out of the front. If one is there but full, they wait for it. */
    private void eject() {
        ItemStack s = items.get(OUT); boolean waiting = false;
        for (Direction d : Direction.values()) {
            if (d == Direction.UP || s.isEmpty()) continue;
            var be = level.getBlockEntity(worldPosition.relative(d));
            if (be instanceof com.aof.industry.conveyor.ConveyorBlockEntity belt) { waiting = true; if (belt.put(s, false)) s = ItemStack.EMPTY; }
            else if (be instanceof com.aof.industry.pipe.ItemPipeBlockEntity pipe) { waiting |= pipe.joined(d.getOpposite()); s = pipe.accept(s, d.getOpposite(), true); }
            else if (d == Direction.DOWN && be != null && !(be instanceof MachineBlockEntity)) {
                var h = be.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER, Direction.UP).orElse(null);
                if (h != null) { waiting = true; s = net.minecraftforge.items.ItemHandlerHelper.insertItemStacked(h, s, false); }
            }
        }
        if (!s.isEmpty() && !waiting) {
            Direction f = getBlockState().getValue(MachineBlock.FACING);
            var e = new net.minecraft.world.entity.item.ItemEntity(level, worldPosition.getX() + 0.5 + f.getStepX() * 0.45, worldPosition.getY() + 0.4, worldPosition.getZ() + 0.5 + f.getStepZ() * 0.45, s,
                    f.getStepX() * 0.08, 0.15, f.getStepZ() * 0.08);
            e.setDefaultPickUpDelay(); level.addFreshEntity(e); s = ItemStack.EMPTY;
            level.playSound(null, worldPosition, SoundEvents.ITEM_PICKUP, SoundSource.BLOCKS, 0.4f, 0.8f);
        }
        if (s.getCount() != items.get(OUT).getCount() || s.isEmpty()) { items.set(OUT, s); setChanged(); syncToClients(); }
    }

    // ---- crates, hoppers and pipes: metal goes in anywhere but the bottom, parts come out of the bottom ----
    @Override protected boolean takeIngredients(net.minecraftforge.items.IItemHandler src) {
        if (level == null || hasInputs()) return false;
        for (int i = 0; i < src.getSlots(); i++)
            for (PressingRecipe r : recipes())
                if (r.matches(List.of(src.getStackInSlot(i)), items.get(SHAPE)) && fits(r.result())) {
                    items.set(IN, src.extractItem(i, r.inputs().get(0).count(), false));
                    syncToClients();
                    return true;
                }
        return false;
    }
    @Override public boolean goesWithInputs(ItemStack s) { return goes(s, items.get(SHAPE)); }
    @Override protected int fuelSlot() { return -1; }
    @Override protected int[] outputSlots() { return OUTPUT; }
    @Override protected int upgradeSlot(Upgrade u) { return switch (u) { case SPEED -> SPEED; case OUTPUT -> AUTO; default -> -1; }; }
    @Override public int[] getSlotsForFace(Direction d) { return d == Direction.DOWN ? OUTPUT : INPUT; }
    @Override public boolean canPlaceItem(int i, ItemStack s) {
        return switch (i) { case IN -> goesWithInputs(s); case SHAPE -> s.is(SHAPES); case SPEED -> Upgrade.SPEED.is(s); case AUTO -> Upgrade.OUTPUT.is(s); default -> false; };
    }
    @Override public boolean canPlaceItemThroughFace(int i, ItemStack s, Direction d) { return i == IN && goesWithInputs(s); }
    @Override public boolean canTakeItemThroughFace(int i, ItemStack s, Direction d) { return d == Direction.DOWN && i == OUT; }
    @Override public void setItem(int i, ItemStack s) { super.setItem(i, s); syncToClients(); }
    @Override public ItemStack removeItem(int i, int n) { ItemStack r = super.removeItem(i, n); syncToClients(); return r; }

    @Override protected Component getDefaultName() { return getBlockState().getBlock().getName(); }
    /** No screen. */
    @Override protected AbstractContainerMenu createMenu(int id, Inventory inv) { return null; }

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
    /** Client: how far the stroke that's running has got, 0 to 1. */
    public double progress(float pt) { return prevClientProgress + (clientProgress - prevClientProgress) * pt; }

    private void impact() {
        if (level == null) return;
        double x = worldPosition.getX() + 0.5, y = worldPosition.getY() + 5.5 / 16.0, z = worldPosition.getZ() + 0.5;
        level.playLocalSound(x, y, z, com.aof.industry.Registry.PRESS_STAMP.get(), SoundSource.BLOCKS, 0.7f, 0.95f + level.random.nextFloat() * 0.1f, false);
        liftIn = (int) (com.aof.industry.anim.PressStroke.HOLD_END - com.aof.industry.anim.PressStroke.STRIKE_END);
        for (int i = 0; i < 6; i++)
            level.addParticle(ParticleTypes.POOF, x + (level.random.nextDouble() - 0.5) * 0.3, y, z + (level.random.nextDouble() - 0.5) * 0.3,
                    (level.random.nextDouble() - 0.5) * 0.06, 0.01, (level.random.nextDouble() - 0.5) * 0.06);
        if (!items.get(IN).isEmpty())
            for (int i = 0; i < 6; i++)
                level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, items.get(IN)), x, y, z,
                        (level.random.nextDouble() - 0.5) * 0.15, 0.08, (level.random.nextDouble() - 0.5) * 0.15);
    }

    // ---- what the renderer shows ----
    public ItemStack metal() { return items.get(IN); }
    public ItemStack shape() { return items.get(SHAPE); }
    public ItemStack finished() { return items.get(OUT); }
    /** What the stroke that's running makes. */
    public ItemStack making() { return making; }

    @Override protected void writeClientData(CompoundTag t) {
        super.writeClientData(t);
        t.putBoolean("Working", working); t.putDouble("Rate", rate); t.putInt("Time", time);
        t.putDouble("Progress", time > 0 ? progress / time : 0);
        for (int i : new int[]{IN, SHAPE, OUT}) t.put("On" + i, items.get(i).save(new CompoundTag()));
        t.put("Making", (current == null ? ItemStack.EMPTY : current.result()).save(new CompoundTag()));
    }
    @Override protected void readClientData(CompoundTag t) {
        super.readClientData(t);
        boolean w = t.getBoolean("Working");
        rate = t.getDouble("Rate"); time = t.getInt("Time");
        double p = t.getDouble("Progress");
        if (!w) { clientProgress = prevClientProgress = 0; }
        else if (!working || Math.abs(p - clientProgress) > 0.25) { clientProgress = prevClientProgress = p; }
        working = w;
        for (int i : new int[]{IN, SHAPE, OUT}) items.set(i, ItemStack.of(t.getCompound("On" + i)));
        making = ItemStack.of(t.getCompound("Making"));
    }

    @Override protected void saveAdditional(CompoundTag tag) { super.saveAdditional(tag); tag.putDouble("Progress", progress); tag.putInt("Layout", 2); }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        progress = tag.getDouble("Progress");
        if (tag.contains("Layout") || !tag.contains("Items")) return;
        // saved before 20 Dec: three inputs, a die, fuel, the result, then Speed, Efficiency and Auto-output
        items.clear(); burnLeft = burnTotal = 0; progress = 0;
        for (Tag x : tag.getList("Items", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x; ItemStack s = ItemStack.of(c); int to = switch (c.getByte("Slot")) { case 5 -> OUT; case 6 -> SPEED; case 8 -> AUTO; default -> -1; };
            if (s.isEmpty()) continue;
            if (to >= 0) items.set(to, s); else leftovers.add(s);
        }
    }
}
