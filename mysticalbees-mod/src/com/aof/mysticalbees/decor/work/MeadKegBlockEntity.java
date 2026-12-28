package com.aof.mysticalbees.decor.work;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** What is in a Mead Keg: honey and water waiting, a brew under way, and mead ready to draw. */
public class MeadKegBlockEntity extends SyncedBlockEntity {
    public static final int MAX = 4, BREW_TICKS = 6000;
    /** The bung lifts once every POP_EVERY ticks (staggered per keg) while the brew works. */
    public static final int POP_EVERY = 160;
    public int honey, water, mead, brew;
    public long brewStart, drawnAt = -100;
    /** Client only: the tap handle's spring. */
    public final Motion.Spring handle = new Motion.Spring(0.35f, 0.55f);

    public MeadKegBlockEntity(BlockPos pos, BlockState s) { super(Work.KEG_BE.get(), pos, s); }

    public boolean brewing() { return brew > 0; }
    public float progress() { return brewing() ? Math.min(1f, (now() - brewStart) / (float) BREW_TICKS) : 0f; }
    public static int popPhase(long t, BlockPos pos) { return (int) Math.floorMod(t + pos.asLong() * 37, POP_EVERY); }

    boolean use(Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        boolean client = level == null || level.isClientSide;
        if (held.is(Items.HONEY_BOTTLE)) {
            if (brewing() || honey + mead >= MAX) return false;
            if (client) return true;
            honey++;
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.GLASS_BOTTLE)));
            level.playSound(null, worldPosition, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS, 1f, 0.7f);
            changed(); return true;
        }
        boolean waterBottle = held.is(Items.POTION) && PotionUtils.getPotion(held) == Potions.WATER;
        if (waterBottle || held.is(Items.WATER_BUCKET)) {
            if (brewing() || water >= MAX) return false;
            if (client) return true;
            if (waterBottle) { water++; player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.GLASS_BOTTLE))); }
            else { water = MAX; player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(Items.BUCKET))); }
            level.playSound(null, worldPosition, waterBottle ? SoundEvents.BOTTLE_EMPTY : SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1f, 1f);
            changed(); return true;
        }
        if (held.is(Items.GLASS_BOTTLE)) {
            if (mead <= 0) return false;
            if (client) return true;
            mead--; drawnAt = now();
            var m = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("mysticalbees", "mead"));
            player.setItemInHand(hand, ItemUtils.createFilledResult(held, player, new ItemStack(m)));
            level.playSound(null, worldPosition, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1f, 0.9f);
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            changed(); return true;
        }
        if (held.isEmpty() && player.isShiftKeyDown()) {
            if (!client) player.displayClientMessage(status(), true);
            return true;
        }
        return false;
    }

    Component status() {
        if (brewing()) return Component.translatable("message.mysticalbees.mead_keg.brewing", brew, (int) Math.ceil((1 - progress()) * BREW_TICKS / 1200f));
        if (mead > 0) return Component.translatable("message.mysticalbees.mead_keg.ready", mead);
        return Component.translatable("message.mysticalbees.mead_keg.waiting", honey, water);
    }

    void serverTick(ServerLevel level) {
        if (!brewing()) {
            if (honey > 0 && water >= honey && mead == 0) { brew = honey; brewStart = level.getGameTime(); changed(); }
            return;
        }
        if (level.getGameTime() - brewStart >= BREW_TICKS) {
            mead = brew; honey -= brew; water -= brew; brew = 0;
            level.playSound(null, worldPosition, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.6f, 0.7f);
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            changed();
        }
    }

    /** The bung's soft "blup" as it lifts. */
    void clientTick(Level level, BlockPos pos) {
        if (brewing() && popPhase(level.getGameTime(), pos) == 0)
            level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.5f, 0.6f, false);
    }

    @Override public void load(CompoundTag t) {
        super.load(t);
        honey = t.getInt("Honey"); water = t.getInt("Water"); mead = t.getInt("Mead"); brew = t.getInt("Brew");
        brewStart = t.getLong("BrewStart"); drawnAt = t.getLong("DrawnAt");
    }
    @Override protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        t.putInt("Honey", honey); t.putInt("Water", water); t.putInt("Mead", mead); t.putInt("Brew", brew);
        t.putLong("BrewStart", brewStart); t.putLong("DrawnAt", drawnAt);
    }
}
