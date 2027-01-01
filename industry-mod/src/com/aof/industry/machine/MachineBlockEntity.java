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
        if (hasScreen()) {                                                  // like a furnace: right-click opens it
            if (!client && p instanceof net.minecraft.server.level.ServerPlayer sp) net.minecraftforge.network.NetworkHooks.openScreen(sp, this, buf -> MachineMenu.write(this, buf));
            return done;
        }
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
    /** Only the Hearth Smelter and the Ember Generator have a screen (walkthrough, 23 Dec); the others are used by hand in the world. */
    public boolean hasScreen() { return false; }
    @Override protected net.minecraft.world.inventory.AbstractContainerMenu createMenu(int id, net.minecraft.world.entity.player.Inventory inv) { return hasScreen() ? new MachineMenu(id, inv, this) : null; }
    /** Whether a generator or rotation powers it now (server side). */
    public boolean isDrivenElsewhere() { return heatTicks > 0 || turnTicks > 0 || linkTicks > 0; }
    private int linkTicks;
    /** An Ember Generator with fuel counts this machine as one of its own, even while neither of them works. */
    public void linked(int ticks) { linkTicks = Math.max(linkTicks, ticks); }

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
    /** Every machine can be turned (walkthrough, 23 Dec: a Water Wheel powers any machine that needs it); the generator can't. */
    public boolean acceptsRotation() { return true; }
    private boolean turnByHand;
    /** True while it's being turned. */
    public boolean isTurning() { return turnTicks > 0; }
    /** Whether rotation can come in through {@code face}: the machine takes it, its wrench setting lets things in, and
     *  rotation is switched on. */
    public boolean canTurnFrom(Direction face) {
        return acceptsRotation() && face(face).in() && com.aof.industry.ServerConfig.ROTATION.get();
    }
    /** Something turns this machine through face {@code face} (whose wrench setting must let things in). */
    public boolean turn(Direction face, int ticks) { return turn(face, ticks, com.aof.industry.ServerConfig.ROTATION_SPEED.get()); }
    /** A Hand Crank: always the plain rotation speed, and Speed upgrades do nothing while it's cranked (walkthrough, 23 Dec). */
    public boolean turnByHand(Direction face, int ticks) {
        if (!canTurnFrom(face)) return false;
        if (turnTicks > 0 && !turnByHand) return true;                     // something faster already turns it
        turnByHand = true; turnSpeed = com.aof.industry.ServerConfig.ROTATION_SPEED.get(); turnTicks = Math.max(turnTicks, ticks);
        return true;
    }
    /** The same at {@code speed} (1 = as fast as burning fuel). Two things turning it don't add up: the faster one counts. */
    public boolean turn(Direction face, int ticks, double speed) {
        if (!canTurnFrom(face)) return false;
        if (turnTicks > 0 && speed < turnSpeed && !turnByHand) return true;
        turnSpeed = speed; turnByHand = false;
        turnTicks = Math.max(turnTicks, ticks);
        return true;
    }
    /** Faces with something solid for a Hand Crank to clamp on. */
    public boolean takesCrank(Direction face) { return acceptsRotation(); }
    /** Faces with something solid for a belt's pulley to bolt on. */
    public boolean takesBelt(Direction face) { return acceptsRotation(); }
    /** Our shafts run into the iron bearing on a turning machine's back (owner, 29 Dec). */
    public boolean takesShaft(Direction face) {
        return acceptsRotation() && getBlockState().hasProperty(MachineBlock.FACING) && face == getBlockState().getValue(MachineBlock.FACING).getOpposite();
    }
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
        if (linkTicks > 0) linkTicks--;
        if (!isBurning() && work && !turnFirst && !heated && fuelSlot() >= 0 && (kindle() || corePower() && coreLit())) { /* a Kindling sigil or the Rune Core lit it, on Resonance */ }
        else if (!isBurning() && work && !turnFirst && !heated && fuelSlot() >= 0) {
            ItemStack fuel = items.get(fuelSlot());
            int t = burnTime(fuel);
            if (t > 0) {
                burnLeft = burnTotal = t;
                if (fuel.hasCraftingRemainingItem() && fuel.getCount() == 1) items.set(fuelSlot(), fuel.getCraftingRemainingItem());
                else fuel.shrink(1);
            }
        }
        else if (!isBurning() && work && !turning && !heated && coreTicks <= 0 && fuelSlot() < 0 && corePower()) coreTicks = CORE_TICKS;
        drive = Drive.NONE;
        boolean byCore = coreTicks > 0; if (byCore && work) coreTicks--;
        if (isBurning()) {
            drive = work && turnFirst ? Drive.TURN : Drive.FIRE;
            burnLeft = Math.max(0, burnLeft - Upgrade.fuelRate(upgrades(Upgrade.SPEED), upgrades(Upgrade.EFFICIENCY)));
            if (work) work(workRate() * (turnFirst ? turnSpeed : 1));
        } else if (heated && work && !turnFirst) {
            drive = Drive.HEAT;
            work(workRate());                                          // the boiler pays for the fuel
        } else if (turning && work) {
            drive = Drive.TURN;
            work((turnByHand ? baseRate() : workRate()) * turnSpeed);  // turned: no fuel of its own; a crank ignores Speed upgrades
        } else if (byCore && work) {
            drive = Drive.TURN; turning = true;
            work(workRate());                                          // the Rune Core turns it, on Resonance
        }
        if (autoOutput && pushesOutputs() && --pushCooldown <= 0) { pushCooldown = 8; pushOutputs(); }
        if (catchesThrown() && level.getGameTime() % 5 == 0) catchThrown();
        sigilTick();
        boolean hot = isBurning() || heated;
        if (wasHot != hot) level.setBlock(worldPosition, getBlockState().setValue(MachineBlock.LIT, hot), 3);
        updateAnimState(wasHot, hot, work, turning);
        setChanged();
    }

    /** Machines you can throw ingredients into (the Crusher, Sifter and Alloy Crucible; walkthrough, 23 Dec). Fuel still goes in by hand. */
    protected boolean catchesThrown() { return false; }
    /** Items lying on top of the machine go into its input slots, as far as they fit. */
    private void catchThrown() {
        var box = new net.minecraft.world.phys.AABB(worldPosition.getX(), worldPosition.getY() + .5, worldPosition.getZ(), worldPosition.getX() + 1, worldPosition.getY() + 1.6, worldPosition.getZ() + 1);
        boolean took = false;
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box)) {
            ItemStack st = e.getItem(); int before = st.getCount();
            if (!goesWithInputs(st)) continue;
            for (int i : inputSlots()) {
                if (st.isEmpty()) break;
                if (!canPlaceItem(i, st) || !canPlaceItemThroughFace(i, st, Direction.UP)) continue;
                ItemStack in = items.get(i); int cap = Math.min(st.getMaxStackSize(), getMaxStackSize());
                if (in.isEmpty()) { int n = Math.min(cap, st.getCount()); items.set(i, st.copyWithCount(n)); st.shrink(n); }
                else if (ItemStack.isSameItemSameTags(in, st) && in.getCount() < cap) { int n = Math.min(cap - in.getCount(), st.getCount()); in.grow(n); st.shrink(n); }
            }
            if (st.getCount() == before) continue;
            took = true;
            if (st.isEmpty()) e.discard(); else e.setItem(st.copy());
        }
        if (took) { setChanged(); syncToClients(); pling(0.9f); }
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

    /** Fuel a pipe will put in a firebox: coal-strength fuel that leaves nothing behind (never saplings, sticks or tools). */
    public static boolean feedFuel(ItemStack s) {
        return burnTime(s) >= 1600 && !s.hasCraftingRemainingItem() && !s.isDamageableItem();
    }

    // ---- machines wear in (redesign §9.3, mechanic 3) ----
    /** Everything this machine has made, over its whole life (kept on the item when it's broken). */
    protected long made;
    public long made() { return made; }
    public int seasoning() { return com.aof.industry.ServerConfig.seasoning(made); }
    /** Work speed: Speed upgrades times the machine's own speed (seasoning, and the smelter's tier). */
    public double workRate() { return Upgrade.workRate(upgrades(Upgrade.SPEED)) * baseRate(); }
    /** The machine's own speed without upgrades: the seasoning bonus (+5% a step, +15% at most); tiers may add to it. */
    public double baseRate() {
        return com.aof.industry.ServerConfig.SEASONING.get() ? 1 + seasoning() * com.aof.industry.ServerConfig.SEASONING_BONUS.get() : 1;
    }
    /** Called when the machine finishes items. */
    public void madeItems(int n) { made += n; wisdom(n * xpEach()); }
    /** Experience one finished item is worth, for a tank with a Wisdom Sigil nearby (the smelter gives the recipe's own, like a furnace). */
    protected float xpEach() { return 0.1f; }

    /** Whether any input slot holds something (so fuel is only taken when there's work to burn it on). */
    protected abstract boolean hasInputs();

    /** Machines that keep their results until taken (the smelter) push them into a touching pipe or container while the switch on
     *  their screen is on (walkthrough, 23 Dec: the Output upgrade is cut); the others always send what they make on (eject). */
    protected boolean pushesOutputs() { return false; }
    /** The screen's output switch (on by default). */
    protected boolean autoOutput = true;
    public boolean autoOutput() { return autoOutput; }
    public void setAutoOutput(boolean on) { autoOutput = on; setChanged(); syncToClients(); }
    /** Move results into any neighbouring container or pipe that accepts them. */
    private void pushOutputs() {
        for (int slot : outputSlots()) {
            ItemStack st = items.get(slot);
            if (st.isEmpty()) continue;
            for (Direction d : Direction.values()) {
                if (d == Direction.UP || !face(d).out()) continue;
                BlockEntity be = level.getBlockEntity(worldPosition.relative(d));
                if (be instanceof com.aof.industry.pipe.ItemPipeBlockEntity pipe) { st = pipe.accept(st, d.getOpposite(), true); items.set(slot, st); if (st.isEmpty()) break; continue; }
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
        if (!autoOutput) tag.putBoolean("NoAutoOut", true);
        saveSigils(tag);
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
        autoOutput = !tag.getBoolean("NoAutoOut");
        loadSigils(tag);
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
        t.putBoolean("AutoOut", autoOutput);
        saveSigils(t);
    }
    protected void readClientData(CompoundTag t) {
        burnLeft = t.getDouble("BurnLeft"); burnTotal = t.getDouble("BurnTotal");
        faces = com.aof.industry.wrench.Faces.unpack(t.getInt("Faces"));
        autoOutput = !t.contains("AutoOut") || t.getBoolean("AutoOut");
        if (t.contains("Anim")) {
            animState = com.aof.industry.anim.AnimState.byId(t.getByte("Anim")); stateStart = t.getLong("AnimStart");
            motion.onState(animState, stateStart);
        }
        loadSigils(t);
        if (sigils.isEmpty()) com.aof.industry.rune.SigilBound.CLIENT.remove(this); else com.aof.industry.rune.SigilBound.CLIENT.add(this);
    }

    // ---- sigils (Ch 11; walkthrough 23 Dec): bound to a face, glowing there. Kindling, Plenty and Mending go on machines; the Wisdom
    // and Gathering sigils go on tanks and chests ----
    public record Sigil(com.aof.industry.rune.SigilType type, Direction face) {}
    private final java.util.List<Sigil> sigils = new java.util.ArrayList<>();
    private float xpOwed;
    public java.util.List<Sigil> sigils() { return sigils; }
    public boolean hasSigil(com.aof.industry.rune.SigilType t) { for (Sigil s : sigils) if (s.type() == t) return true; return false; }
    /** Smelters and presses come in tiers (one more slot each); the other machines get 2. */
    protected boolean tiered() { return false; }
    public int sigilSlots() {
        int tier = getBlockState().getBlock() instanceof MachineBlock b ? b.tier() : 0;
        return com.aof.industry.rune.RuneRules.slots(tiered(), tier);
    }
    /** Binds a sigil to a face; returns why not, or null when it's bound. */
    @javax.annotation.Nullable public net.minecraft.network.chat.Component bindSigil(com.aof.industry.rune.SigilType t, Direction face) {
        if (hasSigil(t)) return net.minecraft.network.chat.Component.translatable("machine.aof_industry.sigil.already");
        if (t == com.aof.industry.rune.SigilType.WISDOM) return net.minecraft.network.chat.Component.translatable("machine.aof_industry.sigil.on_tank");
        if (t == com.aof.industry.rune.SigilType.GATHERING || t == com.aof.industry.rune.SigilType.MENDING)
            return net.minecraft.network.chat.Component.translatable("machine.aof_industry.sigil.wrong_block." + t.id());
        if (t == com.aof.industry.rune.SigilType.PLENTY && !(this instanceof com.aof.industry.ore.OreMachineBlockEntity))
            return net.minecraft.network.chat.Component.translatable("machine.aof_industry.sigil.wrong_block.plenty");
        if (sigils.size() >= sigilSlots()) return net.minecraft.network.chat.Component.translatable("machine.aof_industry.sigil.full", sigilSlots());
        if (t == com.aof.industry.rune.SigilType.KINDLING && fuelSlot() < 0)
            return net.minecraft.network.chat.Component.translatable("machine.aof_industry.sigil.no_fire");
        sigils.add(new Sigil(t, face)); setChanged(); syncToClients();
        return null;
    }
    /** Takes the last sigil off a face (sneak-right-click it with an empty hand); empty if that face has none. */
    public ItemStack unbindSigil(Direction face) {
        for (int i = sigils.size() - 1; i >= 0; i--) if (sigils.get(i).face() == face) {
            Sigil s = sigils.remove(i); setChanged(); syncToClients();
            return new ItemStack(com.aof.industry.rune.Sigils.item(s.type()));
        }
        return ItemStack.EMPTY;
    }
    /** Broken: its sigils drop whole. */
    public void dropSigils() {
        if (level == null || level.isClientSide) return;
        for (Sigil s : sigils) net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + .5, worldPosition.getY() + .5, worldPosition.getZ() + .5,
                new ItemStack(com.aof.industry.rune.Sigils.item(s.type())));
        sigils.clear();
    }

    /** How long one draw of Resonance runs a machine in a Rune Core's range. */
    private static final int CORE_TICKS = 100;
    private int coreTicks;
    /** Whether a Rune Core may run this machine. */
    protected boolean coreRuns() { return true; }
    /** In an awake Rune Core's range: pays for the next stretch of work from the Resonance by the Core. Heat and turning that reach
     *  the machine come first (they cost nothing); its own fuel is kept for when there's no Resonance. */
    private boolean corePower() {
        if (level == null || !coreRuns() || !com.aof.industry.ServerConfig.CORE_POWERS_MACHINES.get()) return false;
        var core = com.aof.industry.runecore.RuneCoreBlockEntity.covering(level, worldPosition); if (core == null) return false;
        long cost = com.aof.industry.rune.RuneRules.kindleCost(CORE_TICKS, com.aof.industry.ServerConfig.KINDLING_PER_TICK.get());
        return com.aof.industry.resonance.ResonanceStore.draw(level, core.getBlockPos(), core.reach(), cost, true) >= cost;
    }
    private boolean coreLit() { burnLeft = burnTotal = CORE_TICKS; return true; }
    /** Kindling: light the fire from the Cells within reach, a stretch at a time; false with no sigil or not enough Resonance. */
    protected boolean kindle() {
        if (!hasSigil(com.aof.industry.rune.SigilType.KINDLING) || level == null) return false;
        int ticks = 100;
        long cost = com.aof.industry.rune.RuneRules.kindleCost(ticks, com.aof.industry.ServerConfig.KINDLING_PER_TICK.get());
        if (com.aof.industry.resonance.ResonanceStore.draw(level, worldPosition, com.aof.industry.ServerConfig.KINDLING_REACH.get(), cost, true) < cost) {
            // Ch 13: in a Rune Core's range, the Cells near the Core feed it too
            var core = com.aof.industry.runecore.RuneCoreBlockEntity.covering(level, worldPosition);
            if (core == null || com.aof.industry.resonance.ResonanceStore.draw(level, core.getBlockPos(), core.reach(), cost, true) < cost) return false;
        }
        burnLeft = burnTotal = ticks;
        return true;
    }

    /** Ch 14: the experience its work makes goes to a tank with a Wisdom Sigil within reach (whole points; the rest waits). */
    protected void wisdom(float xp) {
        if (level == null || level.isClientSide || xp <= 0) return;
        xpOwed += xp;
        if (xpOwed >= 1) {
            int whole = (int) xpOwed;
            if (com.aof.industry.tank.TankBlockEntity.giveWisdom(level, worldPosition, whole)) xpOwed -= whole;
            else xpOwed = 0;                                                   // no tank in reach: it's lost, as a machine never kept it before
        }
    }

    /** Every tick: what the machine's sigils do on their own (Plenty and Mending act when an item is made; Kindling when it lights). */
    protected void sigilTick() {}

    /** Only this machine's finished results, for the Rune Core to take from. */
    public IItemHandler resultsOnly() {
        return new IItemHandler() {
            @Override public int getSlots() { return outputSlots().length; }
            @Override public ItemStack getStackInSlot(int k) { return items.get(outputSlots()[k]); }
            @Override public ItemStack insertItem(int k, ItemStack s, boolean sim) { return s; }
            @Override public ItemStack extractItem(int k, int n, boolean sim) {
                int slot = outputSlots()[k]; ItemStack in = items.get(slot);
                if (in.isEmpty() || n <= 0) return ItemStack.EMPTY;
                ItemStack out = in.copyWithCount(Math.min(n, in.getCount()));
                if (!sim) { in.shrink(out.getCount()); setChanged(); syncToClients(); }
                return out;
            }
            @Override public int getSlotLimit(int k) { return 64; }
            @Override public boolean isItemValid(int k, ItemStack s) { return false; }
        };
    }

    private void saveSigils(CompoundTag t) {
        if (!sigils.isEmpty()) {
            net.minecraft.nbt.ListTag l = new net.minecraft.nbt.ListTag();
            for (Sigil s : sigils) { CompoundTag c = new CompoundTag(); c.putString("Type", s.type().id()); c.putByte("Face", (byte) s.face().get3DDataValue()); l.add(c); }
            t.put("Sigils", l);
        }
    }
    private void loadSigils(CompoundTag t) {
        sigils.clear();
        for (var x : t.getList("Sigils", net.minecraft.nbt.Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x; var ty = com.aof.industry.rune.SigilType.byId(c.getString("Type"));
            if (ty != null) sigils.add(new Sigil(ty, Direction.from3DDataValue(c.getByte("Face"))));
        }
    }
    protected void syncToClients() { if (level != null && !level.isClientSide) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2); }
}
