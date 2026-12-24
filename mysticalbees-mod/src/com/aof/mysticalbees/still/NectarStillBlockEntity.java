package com.aof.mysticalbees.still;

import com.aof.mysticalbees.still.TonicRules.Tonic;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The Nectar Still: honey (bottles, or honey piped in), an essence and, for a splash batch, gunpowder go in; about
 * 20 seconds later three tonics wait inside to be bottled with glass bottles. Hoppers can do all of it: what goes in
 * from any side is sorted to its place, and a hopper below takes bottled tonics while the still has empty bottles.
 */
public class NectarStillBlockEntity extends BlockEntity {
    public static final TagKey<Fluid> HONEY = FluidTags.create(new ResourceLocation("forge", "honey"));

    int honey, gunpowder, bottles, progress, waiting;
    /** Client only: the liquid level the renderer shows, eased toward the real one. */
    public float shownLevel;
    ItemStack essence = ItemStack.EMPTY;
    Tonic brewing, ready;
    boolean splashBrewing, splashReady;

    public NectarStillBlockEntity(BlockPos p, BlockState s) { super(Still.STILL_BE.get(), p, s); }

    public int honey() { return honey; }
    public int waiting() { return waiting; }
    public Tonic brewing() { return brewing; }
    public Tonic ready() { return ready; }
    public float progress() { return brewing == null ? 0 : progress / (float) TonicRules.BREW_TICKS; }

    /** How full the glass head looks, 0 to 1: honey waiting, the batch brewing, and tonics not yet bottled. */
    public float level() {
        int mb = honey + (brewing != null ? TonicRules.HONEY_PER_BREW : 0) + waiting * TonicRules.HONEY_PER_BREW / TonicRules.TONICS_PER_BREW;
        return Math.min(1f, mb / (float) TonicRules.HONEY_CAP);
    }

    /** The liquid's colour: the tonic once an essence is in, honey before. */
    public int liquidColour() {
        if (brewing != null) return brewing.colour;
        if (ready != null && waiting > 0) return ready.colour;
        return 0xE8A33A;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, NectarStillBlockEntity be) {
        if (be.brewing == null) {
            Tonic t = TonicRules.byEssence(id(be.essence));
            if (t == null || !TonicRules.canBrew(be.honey, be.essence.getCount(), be.waiting)) return;
            be.brewing = t;
            be.honey -= TonicRules.HONEY_PER_BREW;
            be.essence.shrink(1);
            if (be.essence.isEmpty()) be.essence = ItemStack.EMPTY;
            be.splashBrewing = TonicRules.splash(t, be.gunpowder > 0);
            if (be.splashBrewing && TonicRules.usesGunpowder(t)) be.gunpowder--;
            be.progress = 0;
            level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.6f, 0.8f);
            be.changed();
            return;
        }
        if (++be.progress < TonicRules.BREW_TICKS) {
            if (be.progress % 40 == 0) level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_UPWARDS_AMBIENT, SoundSource.BLOCKS, 0.4f, 1.2f);
            return;
        }
        be.ready = be.brewing; be.splashReady = be.splashBrewing; be.waiting = TonicRules.TONICS_PER_BREW;
        be.brewing = null; be.progress = 0;
        level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.8f, 1.4f);
        be.changed();
    }

    static String id(ItemStack s) {
        if (s.isEmpty()) return "";
        var k = ForgeRegistries.ITEMS.getKey(s.getItem());
        return k == null ? "" : k.toString();
    }

    /** One tonic out, or empty when none is waiting. */
    public ItemStack takeTonic() {
        if (waiting <= 0 || ready == null) return ItemStack.EMPTY;
        ItemStack out = TonicItem.of(ready, splashReady);
        if (--waiting == 0) ready = null;
        changed();
        return out;
    }

    /** Puts what it can of {@code stack} in its place; returns what is left. Honey bottles leave their bottle inside. */
    public ItemStack insert(ItemStack stack, boolean simulate, boolean keepBottles) {
        if (stack.isEmpty()) return stack;
        ItemStack rest = stack.copy();
        if (stack.is(Items.HONEY_BOTTLE)) {
            int n = 0;
            while (n < rest.getCount() && TonicRules.canTakeHoney(honey + n * TonicRules.HONEY_BOTTLE)
                    && (!keepBottles || bottles + n < TonicRules.STACK_CAP)) n++;
            if (n == 0) return stack;
            if (!simulate) { honey += n * TonicRules.HONEY_BOTTLE; if (keepBottles) bottles += n; changed(); }
            rest.shrink(n);
            return rest;
        }
        if (stack.is(Items.GUNPOWDER)) return fill(rest, TonicRules.STACK_CAP - gunpowder, simulate, n -> gunpowder += n);
        if (stack.is(Items.GLASS_BOTTLE)) return fill(rest, TonicRules.STACK_CAP - bottles, simulate, n -> bottles += n);
        if (TonicRules.byEssence(id(stack)) != null && (essence.isEmpty() || ItemStack.isSameItemSameTags(essence, stack))) {
            int room = TonicRules.STACK_CAP - essence.getCount();
            int n = Math.min(room, rest.getCount());
            if (n <= 0) return stack;
            if (!simulate) {
                if (essence.isEmpty()) { essence = rest.copy(); essence.setCount(n); } else essence.grow(n);
                changed();
            }
            rest.shrink(n);
            return rest;
        }
        return stack;
    }

    private ItemStack fill(ItemStack rest, int room, boolean simulate, java.util.function.IntConsumer add) {
        int n = Math.min(room, rest.getCount());
        if (n <= 0) return rest;
        if (!simulate) { add.accept(n); changed(); }
        rest.shrink(n);
        return rest;
    }

    /** Sneak with an empty hand: the essence comes back first, then the gunpowder, then spare bottles. */
    public ItemStack takeBack() {
        ItemStack out = ItemStack.EMPTY;
        if (!essence.isEmpty()) { out = essence; essence = ItemStack.EMPTY; }
        else if (gunpowder > 0) { out = new ItemStack(Items.GUNPOWDER, gunpowder); gunpowder = 0; }
        else if (bottles > 0) { out = new ItemStack(Items.GLASS_BOTTLE, bottles); bottles = 0; }
        if (!out.isEmpty()) changed();
        return out;
    }

    /** Everything inside, for breaking the still (honey in it is lost, as in a cauldron). */
    public java.util.List<ItemStack> contents() {
        java.util.List<ItemStack> l = new java.util.ArrayList<>();
        if (!essence.isEmpty()) l.add(essence);
        if (gunpowder > 0) l.add(new ItemStack(Items.GUNPOWDER, gunpowder));
        if (bottles > 0) l.add(new ItemStack(Items.GLASS_BOTTLE, bottles));
        return l;
    }

    // ---- hoppers and pipes: slot 0 takes anything the still uses, slot 1 gives bottled tonics
    private final IItemHandler items = new IItemHandler() {
        @Override public int getSlots() { return 2; }
        @Override public ItemStack getStackInSlot(int slot) {
            return slot == 1 && waiting > 0 && bottles > 0 && ready != null ? TonicItem.of(ready, splashReady) : ItemStack.EMPTY;
        }
        @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return slot == 0 ? insert(stack, simulate, true) : stack; }
        @Override public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot != 1 || amount <= 0 || waiting <= 0 || bottles <= 0 || ready == null) return ItemStack.EMPTY;
            if (simulate) return TonicItem.of(ready, splashReady);
            bottles--;
            return takeTonic();
        }
        @Override public int getSlotLimit(int slot) { return TonicRules.STACK_CAP; }
        @Override public boolean isItemValid(int slot, ItemStack stack) { return slot == 0 && !insert(stack, true, true).equals(stack); }
    };

    private final IFluidHandler fluids = new IFluidHandler() {
        @Override public int getTanks() { return 1; }
        @Override public FluidStack getFluidInTank(int tank) { return FluidStack.EMPTY; }
        @Override public int getTankCapacity(int tank) { return TonicRules.HONEY_CAP; }
        @Override public boolean isFluidValid(int tank, FluidStack stack) { return stack.getFluid().is(HONEY); }
        @Override public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty() || !resource.getFluid().is(HONEY)) return 0;
            int n = Math.min(resource.getAmount(), TonicRules.HONEY_CAP - honey);
            if (n > 0 && action.execute()) { honey += n; changed(); }
            return Math.max(0, n);
        }
        @Override public FluidStack drain(FluidStack resource, FluidAction action) { return FluidStack.EMPTY; }
        @Override public FluidStack drain(int maxDrain, FluidAction action) { return FluidStack.EMPTY; }
    };
    private final LazyOptional<IItemHandler> itemCap = LazyOptional.of(() -> items);
    private final LazyOptional<IFluidHandler> fluidCap = LazyOptional.of(() -> fluids);

    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        if (cap == ForgeCapabilities.ITEM_HANDLER) return itemCap.cast();
        if (cap == ForgeCapabilities.FLUID_HANDLER) return fluidCap.cast();
        return super.getCapability(cap, side);
    }

    @Override public void invalidateCaps() { super.invalidateCaps(); itemCap.invalidate(); fluidCap.invalidate(); }

    void changed() {
        setChanged();
        if (level instanceof ServerLevel sl) sl.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override public void load(CompoundTag t) {
        super.load(t);
        honey = t.getInt("Honey"); gunpowder = t.getInt("Gunpowder"); bottles = t.getInt("Bottles");
        progress = t.getInt("Progress"); waiting = t.getInt("Waiting");
        essence = ItemStack.of(t.getCompound("Essence"));
        brewing = Tonic.byId(t.getString("Brewing")); ready = Tonic.byId(t.getString("Ready"));
        splashBrewing = t.getBoolean("SplashBrewing"); splashReady = t.getBoolean("SplashReady");
    }

    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        t.putInt("Honey", honey); t.putInt("Gunpowder", gunpowder); t.putInt("Bottles", bottles);
        t.putInt("Progress", progress); t.putInt("Waiting", waiting);
        t.put("Essence", essence.save(new CompoundTag()));
        if (brewing != null) t.putString("Brewing", brewing.id);
        if (ready != null) t.putString("Ready", ready.id);
        t.putBoolean("SplashBrewing", splashBrewing); t.putBoolean("SplashReady", splashReady);
    }

    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
