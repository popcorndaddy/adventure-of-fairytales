package com.aof.industry.engine;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.machine.HearthSmelterBlockEntity;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.anim.WheelMotion;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.Container;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

/** Burns fuel to turn every machine it stands next to (owner, 20 Dec: no belts), faster than a Water Wheel does. The fire only
 *  burns while one of them has something to do, so nothing is wasted. */
public final class EmberEngineBlockEntity extends BlockEntity implements MenuProvider, com.aof.industry.power.PowerReading.Source {
    private static final int CHECK = 10;
    public static final double TOP_SPEED = 9;
    private final Box fuel = new Box();
    /** Its fuel slot. */
    public final class Box extends SimpleContainer implements com.aof.industry.power.PowerReading.Source {
        private Box() { super(1); }
        @Override public com.aof.industry.power.PowerReading power() { return EmberEngineBlockEntity.this.power(); }
        @Override public boolean canPlaceItem(int i, ItemStack s) { return isFuel(s); }
        @Override public void setChanged() { super.setChanged(); fuelChanged(); }
        @Override public boolean stillValid(Player p) { return Container.stillValidBlockEntity(EmberEngineBlockEntity.this, p); }
    }
    /** For hoppers and pipes: fuel goes in, and only what's left of it (an empty bucket) comes out. */
    private LazyOptional<IItemHandler> handler = LazyOptional.of(this::slot);
    private IItemHandler slot() {
        return new InvWrapper(fuel) { @Override public ItemStack extractItem(int i, int n, boolean simulate) { return isFuel(getStackInSlot(i)) ? ItemStack.EMPTY : super.extractItem(i, n, simulate); } };
    }
    private int burnLeft, burnTotal, check;
    private boolean wanted;

    public EmberEngineBlockEntity(BlockPos p, BlockState s) { super(Registry.EMBER_ENGINE_BE.get(), p, s); }
    /** Client only: the flywheel's angle and speed, in degrees. */
    public double angle, prevAngle, speed;
    private int puff = 20;
    public double angle(float partial) { return prevAngle + (angle - prevAngle) * partial; }
    private void fuelChanged() { setChanged(); if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 2); }

    // ---- fuel ----
    /** One fire turns everything it touches, so each finished item takes its share. */
    @Override public com.aof.industry.power.PowerReading power() {
        double perTick = 0, speed = ServerConfig.ENGINE_SPEED.get();
        for (Direction d : Direction.values()) {
            MachineBlockEntity m = beside(level, worldPosition, d);
            double t = m == null || !m.canTurnFrom(d.getOpposite()) ? 0 : m.ticksEach(speed);
            if (t > 0) perTick += 1 / t;
        }
        ItemStack f = fuel(); int t = MachineBlockEntity.burnTime(f); double left = burnLeft + (double) t * f.getCount();
        var s = lit() ? com.aof.industry.power.PowerReading.State.BURNING : wanted && left <= 0 ? com.aof.industry.power.PowerReading.State.EMPTY : com.aof.industry.power.PowerReading.State.IDLE;
        return new com.aof.industry.power.PowerReading(left, t > 0 ? burnLeft + (double) t * f.getMaxStackSize() : Math.max(burnTotal, burnLeft), lit() ? 20 : 0, perTick <= 0 ? 0 : 1 / perTick, s);
    }
    public static boolean isFuel(ItemStack s) { return MachineBlockEntity.burnTime(s) > 0; }
    public ItemStack fuel() { return fuel.getItem(0); }
    public SimpleContainer container() { return fuel; }
    public boolean lit() { return getBlockState().getValue(EmberEngineBlock.LIT); }
    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) {
        return new EngineMenu(id, inv, fuel, new ContainerData() {
            @Override public int get(int i) { return burnTotal <= 0 ? 0 : (int) Math.ceil(1000.0 * burnLeft / burnTotal); }
            @Override public void set(int i, int v) {}
            @Override public int getCount() { return 1; }
        });
    }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> c, Direction side) { return c == ForgeCapabilities.ITEM_HANDLER && !remove ? handler.cast() : super.getCapability(c, side); }
    @Override public void invalidateCaps() { super.invalidateCaps(); handler.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); handler = LazyOptional.of(this::slot); }

    // ---- turning ----
    public static void serverTick(Level level, BlockPos pos, BlockState state, EmberEngineBlockEntity be) {
        if (--be.check <= 0) {
            be.check = CHECK;
            be.wanted = false;
            for (Direction d : Direction.values()) { MachineBlockEntity m = beside(level, pos, d); if (m != null && m.canTurnFrom(d.getOpposite()) && m.wantsTurning()) be.wanted = true; }
            if (be.wanted && (be.burnLeft > 0 || be.light())) for (Direction d : Direction.values()) {
                MachineBlockEntity m = beside(level, pos, d);
                if (m != null) m.turn(d.getOpposite(), CHECK + 2, ServerConfig.ENGINE_SPEED.get());
            }
        }
        boolean on = be.wanted && (be.burnLeft > 0 || be.light());
        if (on) { be.burnLeft--; be.setChanged(); }
        if (on != state.getValue(EmberEngineBlock.LIT)) level.setBlock(pos, state.setValue(EmberEngineBlock.LIT, on), 3);
    }
    private static MachineBlockEntity beside(Level level, BlockPos pos, Direction d) {
        BlockPos at = pos.relative(d);
        return level.isLoaded(at) && level.getBlockEntity(at) instanceof MachineBlockEntity m ? m : null;
    }
    private boolean light() {
        int t = MachineBlockEntity.burnTime(fuel());
        if (t <= 0) return false;
        burnLeft = burnTotal = t;
        ItemStack s = fuel(), left = s.getCraftingRemainingItem();
        if (s.getCount() == 1 && !left.isEmpty()) fuel.setItem(0, left); else fuel.removeItem(0, 1);      // a lava bucket leaves its bucket
        return true;
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, EmberEngineBlockEntity be) {
        be.prevAngle = be.angle;
        boolean on = state.getValue(EmberEngineBlock.LIT);
        be.speed = on ? be.speed + (TOP_SPEED - be.speed) * 0.04 : Math.max(0, be.speed * 0.955 - 0.02);      // a heavy wheel: slow to start, slow to stop
        be.angle += be.speed;
        if (be.speed > 1 && Math.floor(be.angle / 180) != Math.floor(be.prevAngle / 180)) {               // a puff at each end of the piston's stroke
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.06f, 1.7f + level.random.nextFloat() * 0.2f, false);
        }
        if (on && --be.puff <= 0) {                                                                         // every few seconds, a small puff of black smoke
            be.puff = 50 + level.random.nextInt(50);
            for (int i = 0; i < 5; i++) at(level, pos, state, 2.5 + level.random.nextGaussian() * 0.6, 16.3 + i * 0.7, 11.5 + level.random.nextGaussian() * 0.6, i < 2 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE, 0.02 + i * 0.008);
        }
        if (on && level.random.nextInt(6) == 0) at(level, pos, state, (level.random.nextDouble() - 0.5) * 6, 2.5, 1, ParticleTypes.SMALL_FLAME, 0.002);
        if (on && level.random.nextInt(40) == 0) level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.7f, 0.9f, false);
    }
    /** A particle at {@code x} pixels to the side of the middle, {@code y} up and {@code z} from the front. */
    private static void at(Level level, BlockPos pos, BlockState state, double x, double y, double z, net.minecraft.core.particles.ParticleOptions p, double up) {
        double[] c = HearthSmelterBlockEntity.rotate(x / 16, z / 16 - 0.5, state.getValue(EmberEngineBlock.FACING));
        level.addParticle(p, pos.getX() + 0.5 + c[0], pos.getY() + y / 16, pos.getZ() + 0.5 + c[1], 0, up, 0);
    }

    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); t.put("Fuel", fuel().save(new CompoundTag())); t.putInt("BurnLeft", burnLeft); t.putInt("BurnTotal", burnTotal); }
    @Override public void load(CompoundTag t) { super.load(t); fuel.setItem(0, ItemStack.of(t.getCompound("Fuel"))); burnLeft = t.getInt("BurnLeft"); burnTotal = t.getInt("BurnTotal"); }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
