package com.aof.industry.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * Shared machine core: a vanilla-style container (so hoppers, pipes and commands work), a fire-box that burns any
 * furnace fuel, and the upgrade panel's counts. Subclasses define their slots and their work.
 */
public abstract class MachineBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, com.aof.industry.wrench.Wrenchable, com.aof.industry.power.PowerReading.Source {
    // ---- faces set with the Artificer's Wrench (Both, In, Out, Closed), in world directions ----
    private com.aof.industry.wrench.Faces faces = new com.aof.industry.wrench.Faces();
    @Override public com.aof.industry.wrench.Faces faces() { return faces; }
    @Override public void facesChanged() {
        setChanged();
        invalidateCaps(); reviveCaps();
        if (level != null) { level.updateNeighborsAt(worldPosition, getBlockState().getBlock()); syncToClients(); releaseShafts(); }
    }

    protected final NonNullList<ItemStack> items;
    /** Fuel left and the size of the last fuel item, in burn ticks (doubles: upgrades burn fractional amounts). */
    protected double burnLeft, burnTotal;
    private int pushCooldown;
    /** What the machine is doing, for animation (design bible §8). The server sets it from what already happens and
     *  sends only changes; clients play the motion. Not saved: it's worked out again on the first tick. */
    private com.aof.industry.anim.AnimState animState = com.aof.industry.anim.AnimState.IDLE;
    private long stateStart, litAt = Long.MIN_VALUE / 2, outAt = Long.MIN_VALUE / 2;
    public static final int ACTIVATE_TICKS = 16, SHUTDOWN_TICKS = 30;
    /** Client only: the motion the renderers draw (state clock, flywheel, press stroke). */
    public final com.aof.industry.anim.MachineMotion motion = new com.aof.industry.anim.MachineMotion();

    protected MachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int size) {
        super(type, pos, state);
        items = NonNullList.withSize(size, ItemStack.EMPTY);
    }

    // ---- layout supplied by each machine ----
    protected abstract int fuelSlot();                      // -1 when it has no firebox of its own
    protected abstract int upgradeSlot(Upgrade u);          // -1 when the machine doesn't take that upgrade
    protected abstract int[] outputSlots();
    /** Whether a pipe should put {@code s} in with the ingredients that are already here (so it never jams the machine). */
    public boolean goesWithInputs(ItemStack s) { return true; }
    public boolean isFuelSlot(int i) { return i == fuelSlot(); }
    public boolean isOutputSlot(int i) { for (int o : outputSlots()) if (o == i) return true; return false; }
    /** True when there is something to work on right now (inputs with a valid recipe and room for the result). */
    protected abstract boolean hasWork();
    /** Advance the work by {@code amount} units (1 = one vanilla tick at base speed). */
    protected abstract void work(double amount);

    // ---- the fuel panel ----
    /** Units of work one finished item takes right now, or 0 with nothing to make. */
    protected double unitsEach() { return 0; }
    /** Ticks one finished item takes when driven at {@code speed}, or 0 with nothing to make. */
    public double ticksEach(double speed) { double u = unitsEach(); return u <= 0 ? 0 : u / (workRate() * speed); }
    /** Everything in the fuel slot and the fire, in ticks of burning. */
    protected double fuelLeft() { return burnLeft + (fuelSlot() < 0 ? 0 : (double) burnTime(items.get(fuelSlot())) * items.get(fuelSlot()).getCount()); }
    protected double fuelFull() {
        ItemStack f = fuelSlot() < 0 ? ItemStack.EMPTY : items.get(fuelSlot()); int t = burnTime(f);
        return t > 0 ? Math.max(burnLeft, 0) + (double) t * f.getMaxStackSize() : Math.max(burnTotal, burnLeft);
    }
    @Override public com.aof.industry.power.PowerReading power() {
        double rate = Upgrade.fuelRate(upgrades(Upgrade.SPEED), upgrades(Upgrade.EFFICIENCY)), each = ticksEach(1) * rate;
        var s = drive == Drive.FIRE ? com.aof.industry.power.PowerReading.State.BURNING : drive == Drive.HEAT ? com.aof.industry.power.PowerReading.State.HEATED : drive == Drive.TURN ? com.aof.industry.power.PowerReading.State.TURNED
                : each > 0 && fuelLeft() <= 0 ? com.aof.industry.power.PowerReading.State.EMPTY : com.aof.industry.power.PowerReading.State.IDLE;
        return new com.aof.industry.power.PowerReading(fuelLeft(), fuelFull(), drive == Drive.FIRE ? rate * 20 : 0, each, s);
    }

    // ---- by hand (owner, 20 Dec: "i dont like always having a UI system ... interact with things naturally in the world") ----
    /** Slots an ingredient goes in. */
    protected java.util.List<Integer> inputSlots() {
        java.util.List<Integer> out = new java.util.ArrayList<>();
        for (int i : getSlotsForFace(Direction.UP)) if (!isFuelSlot(i) && !isOutputSlot(i)) out.add(i);
        return out;
    }
    /**
     * Right-click: an ingredient goes in one a click; fuel goes in all at once; an upgrade is fitted one a click. An empty hand takes
     * what's been made, or else the ingredients back; sneaking with an empty hand takes the upgrades off, then the fuel.
     */
    public net.minecraft.world.InteractionResult handUse(net.minecraft.world.entity.player.Player p, net.minecraft.world.InteractionHand hand) {
        ItemStack held = p.getItemInHand(hand); boolean client = level == null || level.isClientSide;
        var done = net.minecraft.world.InteractionResult.sidedSuccess(client);
        if (held.isEmpty()) {
            if (hand != net.minecraft.world.InteractionHand.MAIN_HAND) return net.minecraft.world.InteractionResult.PASS;
            java.util.List<Integer> order = new java.util.ArrayList<>();
            if (p.isShiftKeyDown()) { for (Upgrade u : Upgrade.values()) if (upgradeSlot(u) >= 0) order.add(0, upgradeSlot(u)); if (fuelSlot() >= 0) order.add(fuelSlot()); }
            else { for (int o : outputSlots()) order.add(o); var in = inputSlots(); java.util.Collections.reverse(in); order.addAll(in); }
            for (int i : order) {
                if (items.get(i).isEmpty()) continue;
                if (!client) { ItemStack s = items.get(i); items.set(i, ItemStack.EMPTY); p.getInventory().placeItemBackInInventory(s); setChanged(); syncToClients(); pling(0.6f); }
                return done;
            }
            return net.minecraft.world.InteractionResult.PASS;
        }
        for (Upgrade u : Upgrade.values()) if (upgradeSlot(u) >= 0 && u.is(held)) {
            int s = upgradeSlot(u);
            if (!client) {
                if (items.get(s).getCount() < u.max) { items.set(s, held.copyWithCount(items.get(s).getCount() + 1)); if (!p.getAbilities().instabuild) held.shrink(1); setChanged(); pling(1.1f); }
                p.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.aof_industry.press.upgrade", u.item().getDescription(), items.get(s).getCount(), u.max), true);
            }
            return done;
        }
        if (goesWithInputs(held)) {
            int to = -1;
            for (int i : inputSlots()) {
                ItemStack in = items.get(i);
                if (!canPlaceItem(i, held) || !canPlaceItemThroughFace(i, held, Direction.UP)) continue;
                if (!in.isEmpty() && ItemStack.isSameItemSameTags(in, held) && in.getCount() < Math.min(in.getMaxStackSize(), getMaxStackSize())) { to = i; break; }
                if (in.isEmpty() && to < 0) to = i;
            }
            if (to >= 0) {
                if (!client) { ItemStack in = items.get(to); items.set(to, held.copyWithCount(in.getCount() + 1)); if (!p.getAbilities().instabuild) held.shrink(1); setChanged(); syncToClients(); pling(0.9f); }
                return done;
            }
        }
        int f = fuelSlot();
        if (f >= 0 && burnTime(held) > 0 && canPlaceItem(f, held)) {
            ItemStack in = items.get(f);
            if (in.isEmpty() || ItemStack.isSameItemSameTags(in, held)) {
                int n = Math.min(held.getCount(), held.getMaxStackSize() - in.getCount());
                if (n > 0 && !client) { items.set(f, held.copyWithCount(in.getCount() + n)); if (!p.getAbilities().instabuild) held.shrink(n); setChanged(); syncToClients(); level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.GRAVEL_PLACE, net.minecraft.sounds.SoundSource.BLOCKS, 0.7f, 0.8f); }
                if (n > 0) return done;
            }
        }
        return goesWithInputs(held) ? net.minecraft.world.InteractionResult.CONSUME : net.minecraft.world.InteractionResult.PASS;
    }
    private void pling(float pitch) { level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.ITEM_FRAME_ADD_ITEM, net.minecraft.sounds.SoundSource.BLOCKS, 0.6f, pitch); }

    /** Owner, 20 Dec: what a machine makes doesn't wait in it. A belt, pipe or container touching it takes it; with none, it pops out of
     *  the front. If one is there but full, it waits for it. */
    protected void eject(int slot) {
        ItemStack s = items.get(slot); boolean waiting = false;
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
            level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.ITEM_PICKUP, net.minecraft.sounds.SoundSource.BLOCKS, 0.4f, 0.8f);
        }
        if (s.getCount() != items.get(slot).getCount() || s.isEmpty()) { items.set(slot, s); setChanged(); syncToClients(); }
    }
    /** No screens on our machines. */
    @Override protected final net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inv) { return null; }

    public int upgrades(Upgrade u) {
        int s = upgradeSlot(u);
        if (s < 0) return 0;
        ItemStack st = items.get(s);
        return u.is(st) ? Math.min(st.getCount(), u.max) : 0;
    }

    public boolean isBurning() { return burnLeft > 0; }
    public int burnPermille() { return burnTotal <= 0 ? 0 : (int) Math.ceil(1000 * burnLeft / burnTotal); }

    public static int burnTime(ItemStack s) { return s.isEmpty() ? 0 : ForgeHooks.getBurnTime(s, RecipeType.SMELTING); }

    /** Client tick: only animation state (renderers interpolate between ticks). */
    public void clientTick() {}
    /** Client: particles and sounds, called by the block's animateTick. */
    public void animate(BlockState state, net.minecraft.util.RandomSource rand) {}

    // ---- rotation (redesign v2 §3): a Hand Crank, our Water Wheel, or a Create shaft running into a face ----
    private int turnTicks;
    private double turnSpeed;
    /** Machines that can be turned instead of fuelled override this (the press and Crusher now; Vat and Assembler later). */
    public boolean acceptsRotation() { return false; }
    /** True while it's being turned. */
    public boolean isTurning() { return turnTicks > 0; }
    /** Whether rotation can come in through {@code face}: the machine takes it, its wrench setting lets things in, and
     *  rotation is switched on. */
    public boolean canTurnFrom(Direction face) {
        return acceptsRotation() && face(face).in() && com.aof.industry.ServerConfig.ROTATION.get();
    }
    /** Something turns this machine through face {@code face} (whose wrench setting must let things in). */
    public boolean turn(Direction face, int ticks) { return turn(face, ticks, com.aof.industry.ServerConfig.ROTATION_SPEED.get()); }
    /** The same at {@code speed} (1 = as fast as burning fuel). Two things turning it don't add up: the faster one counts. */
    public boolean turn(Direction face, int ticks, double speed) {
        if (!canTurnFrom(face)) return false;
        if (turnTicks > 0 && speed < turnSpeed) return true;
        turnSpeed = speed;
        turnTicks = Math.max(turnTicks, ticks);
        return true;
    }
    /** Faces with something solid for a Hand Crank to clamp on. */
    public boolean takesCrank(Direction face) { return acceptsRotation(); }
    /** Faces with something solid for a belt's pulley to bolt on. */
    public boolean takesBelt(Direction face) { return acceptsRotation(); }
    /** Whether turning it now would get something done (an Ember Engine saves its fuel otherwise). */
    public boolean wantsTurning() { return acceptsRotation() && hasWork(); }

    // ---- shared heat (redesign v2 §3, Ch 4): an Ember Boiler heats machines touching it or its heat pipes ----
    private int heatTicks;
    /** Whether a boiler may heat this machine (boilers themselves say no). */
    public boolean acceptsHeat() { return true; }
    /** Fuel this machine needs from the boiler this tick, if it has work and isn't using something faster; else 0. */
    public double takeHeatDemand() {
        if (!acceptsHeat() || isBurning() || turnTicks > 0 && turningIsFastest() || !hasWork()) return 0;
        return Upgrade.fuelRate(upgrades(Upgrade.SPEED), upgrades(Upgrade.EFFICIENCY));
    }
    /** A boiler heats this machine for {@code ticks} ticks. */
    public void heat(int ticks) { heatTicks = Math.max(heatTicks, ticks); }
    public boolean isHeated() { return heatTicks > 0; }

    /** What did the work this tick. Heat and rotation never add up: the machine uses whichever is faster. */
    private enum Drive { NONE, FIRE, HEAT, TURN }
    private Drive drive = Drive.NONE;
    private boolean turningIsFastest() { return turnSpeed >= 1; }
    /** Whether anything drove the machine this tick (its own fire, a boiler, or rotation). */
    protected boolean driven() { return drive != Drive.NONE; }
    private int shaftCheck;
    private static final boolean CREATE = net.minecraftforge.fml.ModList.get().isLoaded("create");
    /** Create (optional): a turning shaft that runs into one of our faces drives the machine. */
    private void turnFromShafts() {
        if (!CREATE || !acceptsRotation() || --shaftCheck > 0) return;
        shaftCheck = 5;
        for (Direction d : Direction.values())
            if (com.aof.industry.compat.CreateShafts.drives(this, d)) turn(d, 8);
    }
    /** The machine is gone or its faces changed: shafts next to it stop paying for it. */
    public void releaseShafts() {
        if (CREATE && acceptsRotation() && level != null && !level.isClientSide)
            for (Direction d : Direction.values()) com.aof.industry.compat.CreateShafts.recharge(level, worldPosition.relative(d));
    }

    /** Server tick. Does nothing at all when there is no fuel burning and no work to do. */
    public void serverTick() {
        boolean wasHot = getBlockState().hasProperty(MachineBlock.LIT) && getBlockState().getValue(MachineBlock.LIT);   // the block remembers
        boolean work = hasWork();
        turnFromShafts();
        boolean turning = turnTicks > 0, heated = heatTicks > 0, turnFirst = turning && turningIsFastest();
        if (turning) turnTicks--;
        if (heated) heatTicks--;
        if (!isBurning() && work && !turnFirst && !heated && fuelSlot() >= 0) {
            ItemStack fuel = items.get(fuelSlot());
            int t = burnTime(fuel);
            if (t > 0) {
                burnLeft = burnTotal = t;
                if (fuel.hasCraftingRemainingItem() && fuel.getCount() == 1) items.set(fuelSlot(), fuel.getCraftingRemainingItem());
                else fuel.shrink(1);
            }
        }
        drive = Drive.NONE;
        if (isBurning()) {
            drive = work && turnFirst ? Drive.TURN : Drive.FIRE;
            burnLeft = Math.max(0, burnLeft - Upgrade.fuelRate(upgrades(Upgrade.SPEED), upgrades(Upgrade.EFFICIENCY)));
            if (work) work(workRate() * (turnFirst ? turnSpeed : 1));
        } else if (heated && work && !turnFirst) {
            drive = Drive.HEAT;
            work(workRate());                                          // the boiler pays for the fuel
        } else if (turning && work) {
            drive = Drive.TURN;
            work(workRate() * turnSpeed);                              // turned: no fuel of its own
        }
        if (upgrades(Upgrade.OUTPUT) > 0 && --pushCooldown <= 0) { pushCooldown = 8; pushOutputs(); }
        if (--feedCooldown <= 0) { feedCooldown = 10; feedFromCrates(); }
        boolean hot = isBurning() || heated;
        if (wasHot != hot) level.setBlock(worldPosition, getBlockState().setValue(MachineBlock.LIT, hot), 3);
        updateAnimState(wasHot, hot, work, turning);
        setChanged();
    }

    /** Works out the animation state from the tick that just ran; syncs only when it changes. */
    private void updateAnimState(boolean wasHot, boolean hot, boolean work, boolean turning) {
        long now = level.getGameTime();
        if (!wasHot && hot) litAt = now;
        if (wasHot && !hot) outAt = now;
        com.aof.industry.anim.AnimState s;
        if (turning && !hot) s = work ? com.aof.industry.anim.AnimState.OPERATE : com.aof.industry.anim.AnimState.IDLE;
        else if (hot) s = now - litAt < ACTIVATE_TICKS ? com.aof.industry.anim.AnimState.ACTIVATE
                : work ? com.aof.industry.anim.AnimState.OPERATE : stalledState();
        else s = now - outAt < SHUTDOWN_TICKS ? com.aof.industry.anim.AnimState.SHUTDOWN
                : work ? com.aof.industry.anim.AnimState.STARVED : com.aof.industry.anim.AnimState.IDLE;
        setAnimState(s, now);
    }

    /** Burning but not working: why. Machines override to tell a full output (PAUSE) or a missing die (JAMMED)
     *  from plain lack of input (STARVED). */
    protected com.aof.industry.anim.AnimState stalledState() { return com.aof.industry.anim.AnimState.STARVED; }

    protected void setAnimState(com.aof.industry.anim.AnimState s, long now) {
        if (s == animState) return;
        animState = s; stateStart = now;
        syncToClients();
    }

    public com.aof.industry.anim.AnimState animState() { return animState; }
    public long stateStart() { return stateStart; }

    /** Auto-output: move results into any neighbouring container that accepts them. */
    // ---- crates feed the factory (redesign §9.3, mechanic 1) ----
    private int feedCooldown;

    /** Every half second: from each touching crate that feeds this machine, take one craft's worth and return results. */
    private void feedFromCrates() {
        if (level == null || !com.aof.industry.ServerConfig.CRATE_FEEDING.get()) return;
        for (Direction d : Direction.values()) {
            if (!(level.getBlockEntity(worldPosition.relative(d)) instanceof com.aof.industry.crate.SortingCrateBlockEntity crate)
                    || !crate.feeds(worldPosition)) continue;
            net.minecraftforge.items.IItemHandler src = crate.feedSource();
            var crateFace = crate.face(d.getOpposite());
            boolean moved = false;
            if (com.aof.industry.wrench.FaceMode.flows(crateFace, face(d))) { moved = takeIngredients(src); if (turnTicks <= 0) moved |= takeFuel(src); }
            if (com.aof.industry.wrench.FaceMode.flows(face(d), crateFace)) moved |= returnResults(crate.feedResults());
            if (moved) setChanged();
        }
    }

    /** Move one craft's worth of ingredients from {@code src} into this machine's inputs, if it can start one. */
    protected abstract boolean takeIngredients(net.minecraftforge.items.IItemHandler src);

    /** Fuel a fed machine will take: coal-strength fuel that leaves nothing behind (never saplings, sticks or tools). */
    public static boolean feedFuel(ItemStack s) {
        return burnTime(s) >= 1600 && !s.hasCraftingRemainingItem() && !s.isDamageableItem();
    }

    /** When it's out of fuel and has something to work on, take one piece of fuel. */
    private boolean takeFuel(net.minecraftforge.items.IItemHandler src) {
        int f = fuelSlot();
        if (f < 0 || burnLeft > 0 || !items.get(f).isEmpty() || !hasInputs()) return false;
        for (int i = 0; i < src.getSlots(); i++) {
            ItemStack s = src.getStackInSlot(i);
            if (!s.isEmpty() && feedFuel(s)) {
                ItemStack got = src.extractItem(i, 1, false);
                if (!got.isEmpty()) { items.set(f, got); return true; }
            }
        }
        return false;
    }

    // ---- machines wear in (redesign §9.3, mechanic 3) ----
    /** Everything this machine has made, over its whole life (kept on the item when it's broken). */
    protected long made;
    public long made() { return made; }
    public int seasoning() { return com.aof.industry.ServerConfig.seasoning(made); }
    /** Work speed: Speed upgrades times the seasoning bonus (+5% a step, +15% at most). */
    public double workRate() {
        double r = Upgrade.workRate(upgrades(Upgrade.SPEED));
        if (com.aof.industry.ServerConfig.SEASONING.get()) r *= 1 + seasoning() * com.aof.industry.ServerConfig.SEASONING_BONUS.get();
        return r;
    }
    /** Called when the machine finishes items. */
    protected void madeItems(int n) { made += n; }

    /** Whether any input slot holds something (so fuel is only taken when there's work to burn it on). */
    protected abstract boolean hasInputs();

    /** Put finished items into the crate's inbox; what doesn't fit stays in the machine. */
    private boolean returnResults(net.minecraftforge.items.IItemHandler to) {
        boolean moved = false;
        for (int slot : outputSlots()) {
            ItemStack st = items.get(slot);
            if (st.isEmpty()) continue;
            ItemStack left = net.minecraftforge.items.ItemHandlerHelper.insertItemStacked(to, st.copy(), false);
            if (left.getCount() != st.getCount()) { items.set(slot, left); moved = true; }
        }
        return moved;
    }

    private void pushOutputs() {
        for (int slot : outputSlots()) {
            ItemStack st = items.get(slot);
            if (st.isEmpty()) continue;
            for (Direction d : Direction.values()) {
                if (d == Direction.UP || !face(d).out()) continue;
                BlockEntity be = level.getBlockEntity(worldPosition.relative(d));
                if (be == null || be instanceof MachineBlockEntity) continue;
                IItemHandler h = be.getCapability(ForgeCapabilities.ITEM_HANDLER, d.getOpposite()).orElse(null);
                if (h == null) continue;
                st = ItemHandlerHelper.insertItemStacked(h, st, false);
                items.set(slot, st);
                if (st.isEmpty()) break;
            }
        }
    }

    // ---- container plumbing ----
    @Override public int getContainerSize() { return items.size(); }
    @Override public boolean isEmpty() { for (ItemStack s : items) if (!s.isEmpty()) return false; return true; }
    @Override public ItemStack getItem(int i) { return items.get(i); }
    @Override public ItemStack removeItem(int i, int n) { ItemStack r = ContainerHelper.removeItem(items, i, n); if (!r.isEmpty()) setChanged(); return r; }
    @Override public ItemStack removeItemNoUpdate(int i) { return ContainerHelper.takeItem(items, i); }
    @Override public void setItem(int i, ItemStack s) {
        items.set(i, s);
        if (s.getCount() > getMaxStackSize()) s.setCount(getMaxStackSize());
        setChanged();
    }
    @Override public boolean stillValid(Player p) { return Container_stillValid(p); }
    private boolean Container_stillValid(Player p) {
        return level != null && level.getBlockEntity(worldPosition) == this && p.distanceToSqr(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5) <= 64;
    }
    @Override public void clearContent() { items.clear(); }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, items);
        if (!faces.plain()) tag.putInt("Faces", faces.pack());
        tag.putDouble("BurnLeft", burnLeft);
        tag.putDouble("BurnTotal", burnTotal);
        if (made > 0) tag.putLong("Made", made);       // only when used, so unused machines still stack as items
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        items.clear();
        ContainerHelper.loadAllItems(tag, items);
        faces = com.aof.industry.wrench.Faces.unpack(tag.getInt("Faces"));
        burnLeft = tag.getDouble("BurnLeft");
        burnTotal = tag.getDouble("BurnTotal");
        made = tag.getLong("Made");
    }

    // ---- other mods' pipes see the same faces as hoppers (top = inputs, sides = fuel, bottom = outputs), each one
    // passed through the face's wrench setting ----
    private net.minecraftforge.common.util.LazyOptional<IItemHandler>[] faceHandlers = makeFaceHandlers();

    @SuppressWarnings("unchecked")
    private net.minecraftforge.common.util.LazyOptional<IItemHandler>[] makeFaceHandlers() {
        net.minecraftforge.common.util.LazyOptional<IItemHandler>[] out = new net.minecraftforge.common.util.LazyOptional[6];
        for (Direction d : Direction.values()) {
            Direction as = d == Direction.UP || d == Direction.DOWN ? d : Direction.NORTH;
            out[d.get3DDataValue()] = net.minecraftforge.common.util.LazyOptional.of(() ->
                    new com.aof.industry.wrench.FaceGate(new net.minecraftforge.items.wrapper.SidedInvWrapper(this, as), () -> face(d)));
        }
        return out;
    }

    @Override
    public <T> net.minecraftforge.common.util.LazyOptional<T> getCapability(net.minecraftforge.common.capabilities.Capability<T> cap, Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER && side != null && !remove) return faceHandlers[side.get3DDataValue()].cast();
        return super.getCapability(cap, side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); for (var h : faceHandlers) h.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); faceHandlers = makeFaceHandlers(); }

    // ---- client sync for renderers (machines keep it small) ----
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
    @Override public CompoundTag getUpdateTag() { CompoundTag t = new CompoundTag(); writeClientData(t); return t; }
    @Override public void handleUpdateTag(CompoundTag tag) { readClientData(tag); }
    @Override public void onDataPacket(net.minecraft.network.Connection net, ClientboundBlockEntityDataPacket pkt) { if (pkt.getTag() != null) readClientData(pkt.getTag()); }
    protected void writeClientData(CompoundTag t) {
        t.putDouble("BurnLeft", burnLeft); t.putDouble("BurnTotal", burnTotal);
        t.putInt("Faces", faces.pack());
        t.putByte("Anim", (byte) animState.id()); t.putLong("AnimStart", stateStart);
    }
    protected void readClientData(CompoundTag t) {
        burnLeft = t.getDouble("BurnLeft"); burnTotal = t.getDouble("BurnTotal");
        faces = com.aof.industry.wrench.Faces.unpack(t.getInt("Faces"));
        if (t.contains("Anim")) {
            animState = com.aof.industry.anim.AnimState.byId(t.getByte("Anim")); stateStart = t.getLong("AnimStart");
            motion.onState(animState, stateStart);
        }
    }
    protected void syncToClients() { if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2); }
}
