package com.aof.industry.ward;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.resonance.ResonanceStore;
import com.aof.industry.runecore.RuneCoreBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Pays for its shelter every five seconds, from tanks of Resonance near it or near the Rune Core whose range it's in. */
public final class WeatherWardBlockEntity extends BlockEntity {
    private int tier = 1; private boolean on = true; private double owed; private int pay;
    public WeatherWardBlockEntity(BlockPos p, BlockState s) { super(Registry.WEATHER_WARD_BE.get(), p, s); }
    public int tier() { return tier; }
    void tier(int t) { tier = Math.max(1, Math.min(3, t)); setChanged(); }
    public boolean on() { return on; }
    Component flip() { on = !on; pay = 0; setChanged(); return Component.translatable(on ? "block.aof_industry.weather_ward.on" : "block.aof_industry.weather_ward.off"); }
    void tick() {
        boolean lit = getBlockState().getValue(WeatherWardBlock.LIT);
        if (level.isClientSide) { if (lit) Wards.set(level, worldPosition, tier - 1); else Wards.clear(level, worldPosition); return; }
        if (--pay > 0) return; pay = 100;
        boolean runs = on && ServerConfig.WARD_ENABLED.get() && paid();
        if (runs) Wards.set(level, worldPosition, tier - 1); else Wards.clear(level, worldPosition);
        if (runs != lit) level.setBlock(worldPosition, getBlockState().setValue(WeatherWardBlock.LIT, runs), 3);
    }
    private boolean paid() {
        double due = owed + ServerConfig.WARD_COST.get() * tier / 12.0; long whole = (long) due;
        if (whole > 0 && ResonanceStore.draw(level, worldPosition, ServerConfig.KINDLING_REACH.get(), whole, true) < whole) {
            var c = RuneCoreBlockEntity.covering(level, worldPosition); if (c == null || ResonanceStore.draw(level, c.getBlockPos(), c.reach(), whole, true) < whole) return false;
        }
        owed = due - whole; return true;
    }
    @Override public void setRemoved() { if (level != null) Wards.clear(level, worldPosition); super.setRemoved(); }
    @Override public void onChunkUnloaded() { if (level != null) Wards.clear(level, worldPosition); super.onChunkUnloaded(); }
    @Override protected void saveAdditional(CompoundTag t) { super.saveAdditional(t); t.putInt("Tier", tier); t.putBoolean("On", on); }
    @Override public void load(CompoundTag t) { super.load(t); tier = Math.max(1, t.getInt("Tier")); on = !t.contains("On") || t.getBoolean("On"); }
    @Override public CompoundTag getUpdateTag() { return saveWithoutMetadata(); }
    @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
}
