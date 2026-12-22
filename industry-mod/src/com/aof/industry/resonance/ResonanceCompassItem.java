package com.aof.industry.resonance;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * The Resonance Compass: points to the nearest Budding Resonance within its reach (6 chunks by default), like a lodestone compass,
 * and hums in your hand or hotbar, faster as you close in (the hum is client-side, in ResonanceClient). Out of reach the needle
 * wanders. The server looks once a second, only while the compass is carried where you can use it.
 */
public class ResonanceCompassItem extends Item {
    public static final String POCKET = "Pocket", DIM = "PocketDim";

    public ResonanceCompassItem(Properties p) { super(p.stacksTo(1)); }

    @Override public void inventoryTick(ItemStack stack, Level level, Entity e, int slot, boolean selected) {
        if (!(level instanceof ServerLevel sl) || !(e instanceof Player p) || level.getGameTime() % 20 != 0) return;
        if (!(slot < 9 || p.getOffhandItem() == stack)) return;               // hotbar or off hand
        aim(stack, find(sl, p.blockPosition(), ServerConfig.COMPASS_REACH.get() * 16), sl.dimension());
    }

    /** The nearest Budding Resonance within reach blocks, from the points of interest of loaded chunks; null if none. */
    @Nullable public static BlockPos find(ServerLevel level, BlockPos from, int reach) {
        return level.getPoiManager().findClosest(h -> h.is(Registry.BUDDING_RESONANCE_POI.getKey()), from, reach, PoiManager.Occupancy.ANY).orElse(null);
    }

    /** Writes the target only when it changes, so the item doesn't twitch in the hand. */
    static void aim(ItemStack stack, @Nullable BlockPos pos, ResourceKey<Level> dim) {
        CompoundTag tag = stack.getTag();
        if (pos == null) {
            if (tag != null && tag.contains(POCKET)) { tag.remove(POCKET); tag.remove(DIM); }
            return;
        }
        GlobalPos now = target(stack);
        if (now != null && now.pos().equals(pos) && now.dimension().equals(dim)) return;
        CompoundTag t = stack.getOrCreateTag();
        t.put(POCKET, NbtUtils.writeBlockPos(pos));
        t.putString(DIM, dim.location().toString());
    }

    /** Where the compass points, or null when no pocket is in reach. */
    @Nullable public static GlobalPos target(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(POCKET) || !tag.contains(DIM)) return null;
        ResourceLocation dim = ResourceLocation.tryParse(tag.getString(DIM));
        return dim == null ? null : GlobalPos.of(ResourceKey.create(Registries.DIMENSION, dim), NbtUtils.readBlockPos(tag.getCompound(POCKET)));
    }

    @Override public boolean shouldCauseReequipAnimation(ItemStack old, ItemStack now, boolean slotChanged) { return slotChanged || !old.is(now.getItem()); }

    @Override public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.aof_industry.resonance_compass.tip", ServerConfig.COMPASS_REACH.get()).withStyle(net.minecraft.ChatFormatting.GRAY));
        tip.add(Component.translatable(target(stack) == null ? "item.aof_industry.resonance_compass.none" : "item.aof_industry.resonance_compass.near")
                .withStyle(net.minecraft.ChatFormatting.DARK_AQUA));
    }
}
