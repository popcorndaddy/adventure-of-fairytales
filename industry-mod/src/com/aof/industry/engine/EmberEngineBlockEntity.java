package com.aof.industry.engine;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.belt.BeltPostBlockEntity;
import com.aof.industry.belt.Belts;
import com.aof.industry.belt.Turner;
import com.aof.industry.machine.HearthSmelterBlockEntity;
import com.aof.industry.machine.MachineBlockEntity;
import com.aof.industry.anim.WheelMotion;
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
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;

/** Burns fuel to turn every machine its Drive Belts lead to, faster than a Water Wheel does. The fire only burns while one
 *  of them has something to do, so nothing is wasted. */
public final class EmberEngineBlockEntity extends Turner {
    private static final int CHECK = 10;
    public static final double TOP_SPEED = 9;
    private final ItemStackHandler fuel = new ItemStackHandler(1) {
        @Override public boolean isItemValid(int i, ItemStack s) { return MachineBlockEntity.burnTime(s) > 0 && !s.hasCraftingRemainingItem(); }
        @Override protected void onContentsChanged(int i) { linksChanged(); }
    };
    private LazyOptional<IItemHandler> handler = LazyOptional.of(() -> fuel);
    private int burnLeft, check;
    private boolean wanted;

    public EmberEngineBlockEntity(BlockPos p, BlockState s) { super(Registry.EMBER_ENGINE_BE.get(), p, s); }
    /** The flywheel's axle: 2.8 pixels to the side of the middle. */
    @Override public Vec3 axle() {
        Direction side = front().getCounterClockWise();
        return Vec3.atCenterOf(worldPosition).add(side.getStepX() * 2.8 / 16, 0, side.getStepZ() * 2.8 / 16);
    }

    // ---- fuel ----
    public ItemStack fuel() { return fuel.getStackInSlot(0); }
    public boolean lit() { return getBlockState().getValue(EmberEngineBlock.LIT); }
    void stoke(Player p, ItemStack held) {
        ItemStack left = fuel.insertItem(0, held.copy(), false); int n = held.getCount() - left.getCount();
        if (n <= 0) return;
        if (!p.getAbilities().instabuild) held.shrink(n);
        level.playSound(null, worldPosition, SoundEvents.GRAVEL_PLACE, SoundSource.BLOCKS, 0.7f, 0.8f);
    }
    void takeFuel(Player p) { ItemStack s = fuel(); fuel.setStackInSlot(0, ItemStack.EMPTY); p.getInventory().placeItemBackInInventory(s); }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> c, Direction side) { return c == ForgeCapabilities.ITEM_HANDLER && !remove ? handler.cast() : super.getCapability(c, side); }
    @Override public void invalidateCaps() { super.invalidateCaps(); handler.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); handler = LazyOptional.of(() -> fuel); }

    // ---- turning ----
    public static void serverTick(Level level, BlockPos pos, BlockState state, EmberEngineBlockEntity be) {
        if (--be.check <= 0) {
            be.check = CHECK;
            be.checkEnds();
            be.wanted = false;
            if (!be.links.isEmpty()) {
                Belts.Net net = Belts.net(level, pos);
                for (BlockPos p : net.nodes) if (level.getBlockEntity(p) instanceof BeltPostBlockEntity post) post.turnedBy(pos);
                for (Belts.End m : net.machines)
                    if (level.isLoaded(m.pos()) && level.getBlockEntity(m.pos()) instanceof MachineBlockEntity k && k.canTurnFrom(m.face()) && k.wantsTurning()) be.wanted = true;
                if (be.wanted && (be.burnLeft > 0 || be.light())) for (Belts.End m : net.machines)
                    if (level.isLoaded(m.pos()) && level.getBlockEntity(m.pos()) instanceof MachineBlockEntity k) k.turn(m.face(), CHECK + 2, ServerConfig.ENGINE_SPEED.get());
            }
        }
        boolean on = be.wanted && (be.burnLeft > 0 || be.light());
        if (on) { be.burnLeft--; be.setChanged(); }
        if (on != state.getValue(EmberEngineBlock.LIT)) level.setBlock(pos, state.setValue(EmberEngineBlock.LIT, on), 3);
    }
    private boolean light() {
        int t = MachineBlockEntity.burnTime(fuel());
        if (t <= 0) return false;
        burnLeft = t; fuel.extractItem(0, 1, false);
        return true;
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, EmberEngineBlockEntity be) {
        be.prevAngle = be.angle;
        boolean on = state.getValue(EmberEngineBlock.LIT);
        be.speed = on ? be.speed + (TOP_SPEED - be.speed) * 0.04 : Math.max(0, be.speed * 0.955 - 0.02);      // a heavy wheel: slow to start, slow to stop
        be.angle += be.speed;
        if (be.speed > 1 && Math.floor(be.angle / 180) != Math.floor(be.prevAngle / 180)) {               // a puff at each end of the piston's stroke
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.06f, 1.7f + level.random.nextFloat() * 0.2f, false);
            at(level, pos, state, 2.5, 16.5, 11.5, ParticleTypes.CAMPFIRE_COSY_SMOKE, 0.03);
        }
        if (on && level.random.nextInt(6) == 0) at(level, pos, state, (level.random.nextDouble() - 0.5) * 6, 2.5, 1, ParticleTypes.SMALL_FLAME, 0.002);
        if (on && level.random.nextInt(40) == 0) level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.2, pos.getZ() + 0.5, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 0.7f, 0.9f, false);
    }
    /** A particle at {@code x} pixels to the side of the middle, {@code y} up and {@code z} from the front. */
    private static void at(Level level, BlockPos pos, BlockState state, double x, double y, double z, net.minecraft.core.particles.ParticleOptions p, double up) {
        double[] c = HearthSmelterBlockEntity.rotate(x / 16, z / 16 - 0.5, state.getValue(EmberEngineBlock.FACING));
        level.addParticle(p, pos.getX() + 0.5 + c[0], pos.getY() + y / 16, pos.getZ() + 0.5 + c[1], 0, up, 0);
    }

    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); t.put("Fuel", fuel.serializeNBT()); t.putInt("BurnLeft", burnLeft); }
    @Override public void load(CompoundTag t) { super.load(t); fuel.deserializeNBT(t.getCompound("Fuel")); burnLeft = t.getInt("BurnLeft"); }
}
