package com.aof.industry.anvil;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.anim.AnvilWork;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The metal on the anvil and how far it has been worked. A strike adds points (double on the beat); the shape the
 * client draws follows the points (AnvilWork.step), and when they reach the target the plate pops off.
 * Strikes reach clients as block event 1: bit 0 = on the beat, bits 1-3 = shape before, bits 4-6 = shape after,
 * bit 7 = the plate is done. The client plays the strike from that (renderer and sparks).
 */
public class ArtificersAnvilBlockEntity extends BlockEntity {
    private ItemStack metal = ItemStack.EMPTY;
    /** Parts of a piece of gear, when more than one thing (or something that can't be hammered by itself) lies here. */
    private final java.util.List<ItemStack> parts = new java.util.ArrayList<>();
    private int points;

    public ArtificersAnvilBlockEntity(BlockPos pos, BlockState state) { super(Registry.ARTIFICERS_ANVIL_BE.get(), pos, state); }

    public ItemStack metal() { return metal; }
    public java.util.List<ItemStack> parts() { return parts; }
    public boolean bare() { return metal.isEmpty() && parts.isEmpty(); }
    /** Everything lying here, whatever it's for. */
    private java.util.List<ItemStack> laid() { return metal.isEmpty() ? parts : java.util.List.of(metal); }
    /** Whether {@code s} can be laid down now: by itself, or with what's here as part of a piece of gear. */
    public boolean takes(ItemStack s) {
        if (s.isEmpty()) return false;
        if (bare() && !AnvilResults.resultFor(level, s).isEmpty()) return true;
        java.util.List<ItemStack> with = new java.util.ArrayList<>(laid()); with.add(s);
        return AnvilResults.gear(level, with) != null;
    }
    /** Lays one thing down; a Parts Pouch the player carries gives the rest once it's clear what is being made. */
    public void lay(ItemStack one, net.minecraft.world.entity.player.Player who) {
        if (bare() && !AnvilResults.resultFor(level, one).isEmpty()) { lay(one); return; }
        if (!metal.isEmpty()) { parts.add(metal); metal = ItemStack.EMPTY; }
        parts.add(one); points = 0;
        var could = AnvilResults.gears(level, parts);
        if (could.size() == 1 && who != null) {
            var r = could.get(0); boolean[] have = new boolean[r.cells().size()]; for (int i : r.fit(parts)) have[i] = true;
            for (int i = 0; i < have.length; i++) if (!have[i] && !r.cells().get(i).isEmpty()) { ItemStack s = com.aof.industry.pouch.Pouches.take(who, r.cells().get(i), 1); if (!s.isEmpty()) parts.add(s); }
        }
        changed(); level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.7f, 1f);
    }
    public int points() { return points; }
    /** The shape now, 0 (ingot) to 4 (plate), scaled to the configured points. */
    public int step() { return AnvilWork.step(points * AnvilWork.POINTS / Math.max(1, target())); }
    private static int target() { return ServerConfig.ANVIL_POINTS.get(); }

    public void lay(ItemStack one) {
        metal = one; points = 0; changed();
        level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.CHAIN_PLACE, SoundSource.BLOCKS, 0.8f, 0.8f);
    }

    public ItemStack takeBack() {
        if (!parts.isEmpty()) { ItemStack last = parts.remove(parts.size() - 1); points = 0; changed(); return last; }
        ItemStack out = metal;   // a part-worked ingot comes back as the ingot: nothing is lost
        metal = ItemStack.EMPTY; points = 0; changed();
        return out;
    }

    public void strike(AnvilWork.Hammer hammer) {
        if (bare() || level == null) return;
        GearForgingRecipe gear = parts.isEmpty() ? null : AnvilResults.gear(level, parts);
        if (!parts.isEmpty() && (gear == null || parts.size() < gear.parts())) { level.playSound(null, worldPosition, net.minecraft.sounds.SoundEvents.ANVIL_HIT, SoundSource.BLOCKS, 0.3f, 1.6f); return; }   // something's still missing
        boolean beat = ServerConfig.ANVIL_BEAT.get() && AnvilWork.onBeat(level.getGameTime());
        int before = step();
        points += AnvilWork.points(hammer, beat);
        boolean done = points >= target();
        int after = done ? 4 : step();
        level.playSound(null, worldPosition, (beat ? Registry.ANVIL_STRIKE_BEAT : Registry.ANVIL_STRIKE).get(), SoundSource.BLOCKS, 1.0f,
                0.95f + level.random.nextFloat() * 0.1f);
        level.blockEvent(worldPosition, getBlockState().getBlock(), 1, (beat ? 1 : 0) | before << 1 | after << 4 | (done ? 1 << 7 : 0));
        if (done) {
            ItemStack plate = gear != null ? gear.make(parts) : AnvilResults.resultFor(level, metal); parts.clear();
            metal = ItemStack.EMPTY; points = 0;
            ItemEntity e = new ItemEntity(level, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05, worldPosition.getZ() + 0.5, plate);
            e.setDeltaMovement((level.random.nextDouble() - 0.5) * 0.08, 0.32, (level.random.nextDouble() - 0.5) * 0.08);
            e.setDefaultPickUpDelay();
            level.addFreshEntity(e);
            level.playSound(null, worldPosition, Registry.ANVIL_DONE.get(), SoundSource.BLOCKS, 0.9f, 1.0f);
        }
        changed();
    }

    private void changed() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    // ---- client: the strike to play, and the beat tick ----
    public long strikeTick = Long.MIN_VALUE / 2;
    public boolean strikeBeat, strikeDone;
    public int strikeFrom, strikeTo;
    /** What the last strike was working (kept after the plate is done, so the flash and sparks still have a colour). */
    public ItemStack strikeMetal = ItemStack.EMPTY;

    @Override public boolean triggerEvent(int id, int param) {
        if (id != 1) return super.triggerEvent(id, param);
        if (level != null && level.isClientSide) {
            strikeTick = level.getGameTime();
            strikeBeat = (param & 1) != 0; strikeFrom = param >> 1 & 7; strikeTo = param >> 4 & 7; strikeDone = (param & 1 << 7) != 0;
            strikeMetal = metal.copy();
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                    () -> () -> com.aof.industry.client.AnvilRenderer.onStrike(this));
        }
        return true;
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, ArtificersAnvilBlockEntity anvil) {
        if (anvil.bare() || Math.floorMod(level.getGameTime(), AnvilWork.BEAT) != 0) return;
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> com.aof.industry.client.AnvilRenderer.beatTick(anvil));
    }

    // ---- saving and syncing ----
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!metal.isEmpty()) tag.put("Metal", metal.save(new CompoundTag()));
        if (!parts.isEmpty()) { var l = new net.minecraft.nbt.ListTag(); for (ItemStack s : parts) l.add(s.save(new CompoundTag())); tag.put("Parts", l); }
        if (points > 0) tag.putInt("Points", points);
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        metal = tag.contains("Metal") ? ItemStack.of(tag.getCompound("Metal")) : ItemStack.EMPTY;
        parts.clear(); for (var t : tag.getList("Parts", 10)) parts.add(ItemStack.of((CompoundTag) t));
        points = tag.getInt("Points");
    }
    @Override public CompoundTag getUpdateTag() { CompoundTag t = new CompoundTag(); saveAdditional(t); return t; }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
