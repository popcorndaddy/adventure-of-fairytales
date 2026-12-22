package com.aof.mysticalbees.garden;

import com.aof.mysticalbees.MBConfig;
import com.aof.mysticalbees.Pollination;
import com.aof.mysticalbees.garden.CrossRules.Hybrid;
import com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI;
import com.blakebr0.mysticalagriculture.api.crop.Crop;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Crossing in the open field: when a bee pollinates a Thriving crop right after a different kind of Thriving crop
 * side by side with it, a hybrid seed can drop between them (spec 2.3). Each crop gives at most one seed until it is
 * harvested or broken. A Hybrid Pollen charm on a post in range makes crossing toward its hybrid more likely.
 */
public final class Hybrids {
    /** Every hybrid: phase 2's four (Crownflower needs two Thriving hybrids) and phase 4's set hybrids. A parent starting with # is a block tag (other packs can add their flowers to it). */
    public static final List<Hybrid> TABLE = List.of(
            new Hybrid("mysticalbees:honeybloom", "mysticalagriculture:inferium", "#mysticalbees:flower_crops"),
            new Hybrid("mysticalbees:wardlace", "mysticalagriculture:iron", "mysticalagriculture:obsidian"),
            new Hybrid("mysticalbees:stormbloom", "mysticalagriculture:air", "mysticalagriculture:redstone"),
            // Colten, 14 Dec: Crownflower comes from crossing the two hybrids (the old pollen-from-a-stake route is gone)
            new Hybrid("mysticalbees:crownflower", "mysticalbees:stormbloom", "mysticalbees:wardlace"),
            // phase 4 (owner, 22 Dec): one hybrid for each set path, crossed in the field only
            new Hybrid("mysticalbees:cinderbloom", "mysticalagriculture:fire", "mysticalagriculture:nether"),
            new Hybrid("mysticalbees:rimebloom", "mysticalagriculture:water", "mysticalagriculture:ice"),
            new Hybrid("mysticalbees:mossbloom", "mysticalagriculture:nature", "mysticalagriculture:wood"),
            new Hybrid("mysticalbees:duskshade", "mysticalagriculture:soulium", "mysticalagriculture:zombie"));

    static final String LAST_CROP = "mysticalbees:last_crop", LAST_POS = "mysticalbees:last_pos", LAST_TIME = "mysticalbees:last_time";

    /** Test hooks for /mysticalbees selftest: the chance override (null in play) and the chance the last roll used. */
    public static Double chanceOverride;
    public static double lastChance = -1;

    private Hybrids() {}

    /** What makes two crops "different kinds" for crossing: the Mystical Agriculture crop id, otherwise the block id. */
    public static String kindId(BlockState state) {
        Crop c = Pollination.crop(state);
        if (c != null) return c.getId().toString();
        ResourceLocation id = ForgeRegistries.BLOCKS.getKey(state.getBlock());
        return id == null ? "" : id.toString();
    }

    static Set<String> tags(BlockState state) {
        return state.getTags().map(t -> t.location().toString()).collect(Collectors.toSet());
    }

    /**
     * Called after a bee's visit to the crop at {@code pos}. Rolls a cross when the bee's previous Thriving crop is a
     * different kind side by side with this one and within the time window, then remembers this crop on the bee.
     * Only Thriving crops count, on both sides.
     */
    public static void afterVisit(ServerLevel level, BlockPos pos, BlockState state, Bee bee, long now) {
        GardenData garden = GardenData.get(level);
        if (!garden.thriving(pos, now)) return;
        String kind = kindId(state);
        CompoundTag d = bee.getPersistentData();
        if (d.contains(LAST_CROP)) {
            BlockPos last = BlockPos.of(d.getLong(LAST_POS));
            if (!last.equals(pos)
                    && CrossRules.inWindow(d.getLong(LAST_TIME), now, MBConfig.CROSS_WINDOW.get())
                    && CrossRules.sideBySide(last.getX(), last.getY(), last.getZ(), pos.getX(), pos.getY(), pos.getZ(), MBConfig.CROSS_GAP.get()))
                tryCross(level, garden, last, pos, state, d.getString(LAST_CROP), kind, now);
        }
        d.putString(LAST_CROP, kind);
        d.putLong(LAST_POS, pos.asLong());
        d.putLong(LAST_TIME, now);
    }

    private static void tryCross(ServerLevel level, GardenData garden, BlockPos a, BlockPos b, BlockState bState, String aKind, String bKind, long now) {
        BlockState aState = level.getBlockState(a);
        if (!kindId(aState).equals(aKind) || !garden.thriving(a, now)) return;   // the first crop changed or stopped Thriving
        if (garden.crossed(a) || garden.crossed(b)) return;                     // one seed per crop per growth
        Hybrid h = CrossRules.match(TABLE, aKind, tags(aState), bKind, tags(bState));
        if (h == null) return;
        Crop hybrid = MysticalAgricultureAPI.getCropRegistry().getCropById(new ResourceLocation(h.result()));
        if (hybrid == null || !hybrid.isEnabled() || hybrid.getSeedsItem() == null) return;
        boolean pollen = Charms.pollenHybrids(PostIndex.charmsReaching(level, a)).contains(h.result())
                || Charms.pollenHybrids(PostIndex.charmsReaching(level, b)).contains(h.result());
        double base = chanceOverride != null ? chanceOverride : MBConfig.CROSS_CHANCE.get();
        double chance = CrossRules.crossChance(base, pollen, MBConfig.POLLEN_MULTIPLIER.get());
        chance = com.aof.mysticalbees.combos.ComboRules.stormCrossChance(chance,   // three times as often in a storm-fed field
                com.aof.mysticalbees.combos.StormField.inField(level, a) || com.aof.mysticalbees.combos.StormField.inField(level, b));
        lastChance = chance;
        if (level.getRandom().nextDouble() >= chance) return;
        garden.markCrossed(a);
        garden.markCrossed(b);
        double x = (a.getX() + b.getX()) / 2.0 + 0.5, y = Math.max(a.getY(), b.getY()) + 0.4, z = (a.getZ() + b.getZ()) / 2.0 + 0.5;
        ItemEntity seed = new ItemEntity(level, x, y, z, new ItemStack(hybrid.getSeedsItem()));
        seed.setDeltaMovement(0, 0.15, 0);
        level.addFreshEntity(seed);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y + 0.2, z, 12, 0.35, 0.2, 0.35, 0.0);
        level.playSound(null, x, y, z, net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, net.minecraft.sounds.SoundSource.BLOCKS, 0.8f, 1.3f);
    }

    /** The Hybrid Pollen a Thriving hybrid crop can drop at harvest, or empty for other crops. */
    public static ItemStack pollenFor(Crop crop) {
        String id = crop.getId().toString();
        for (var e : Charms.HYBRID_POLLENS.entrySet())
            if (id.equals(e.getValue())) return new ItemStack(e.getKey().get());
        return ItemStack.EMPTY;
    }
}
