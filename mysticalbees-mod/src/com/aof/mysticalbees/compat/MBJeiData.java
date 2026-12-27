package com.aof.mysticalbees.compat;

import com.aof.mysticalbees.MBConfig;
import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.garden.Charms;
import com.aof.mysticalbees.garden.CrossRules.Hybrid;
import com.aof.mysticalbees.garden.Hybrids;
import com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI;
import com.blakebr0.mysticalagriculture.api.crop.Crop;
import com.blakebr0.mysticalagriculture.block.MysticalCropBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

/**
 * What the JEI pages show, built without touching JEI so /mysticalbees selftest can check it on a server too.
 * Every line reads the live config, so the pages match the numbers the game uses.
 */
public final class MBJeiData {
    /** One charm and what it does on a Garden Post. */
    public record CharmPage(ItemStack charm, Component effect) {}

    /** One hybrid: the seeds of each parent (several for a tag) and the hybrid's seed. */
    public record CrossPage(List<ItemStack> parentA, List<ItemStack> parentB, ItemStack result, ItemStack pollen) {}

    private MBJeiData() {}

    static String pct(double chance) {
        double p = chance * 100;
        return p == Math.rint(p) ? Long.toString(Math.round(p)) : String.format("%.1f", p);
    }

    static String times(double m) {
        return m == Math.rint(m) ? Long.toString(Math.round(m)) : Double.toString(m);
    }

    public static List<CharmPage> charms() {
        List<CharmPage> out = new ArrayList<>();
        out.add(new CharmPage(new ItemStack(MysticalBees.HONEYCOMB_WREATH.get()),
                Component.translatable("jei.mysticalbees.effect.wreath", pct(MBConfig.WREATH_CHANCE.get()))));
        out.add(new CharmPage(new ItemStack(MysticalBees.BLOOM_BUNDLE.get()),
                Component.translatable("jei.mysticalbees.effect.bloom", times(MBConfig.BLOOM_MULTIPLIER.get()))));
        out.add(new CharmPage(new ItemStack(MysticalBees.GREATER_HONEYCOMB_WREATH.get()),
                Component.translatable("jei.mysticalbees.effect.wreath", pct(MBConfig.GREATER_WREATH_CHANCE.get()))));
        out.add(new CharmPage(new ItemStack(MysticalBees.GREATER_BLOOM_BUNDLE.get()),
                Component.translatable("jei.mysticalbees.effect.bloom", times(MBConfig.GREATER_BLOOM_MULTIPLIER.get()))));
        // rework batch 1: farming charms (their numbers live in CharmRules)
        for (RegistryObject<net.minecraft.world.item.Item> c : List.of(MysticalBees.SEASON_CHARM, MysticalBees.ORCHARD_CHARM,
                MysticalBees.REED_CHARM, MysticalBees.HERBALISTS_CHARM, MysticalBees.SHEPHERDS_CHARM, MysticalBees.RICH_SOIL_CHARM))
            out.add(new CharmPage(new ItemStack(c.get()), Component.translatable("jei.mysticalbees.effect." + c.getId().getPath())));
        int tier = 0;
        for (RegistryObject<net.minecraft.world.item.Item> c : MysticalBees.ESSENCE_CHARMS) {
            ItemStack s = new ItemStack(c.get());
            tier = Charms.essenceTier(s);
            out.add(new CharmPage(s, Component.translatable("jei.mysticalbees.effect.essence", pct(tier * MBConfig.ESSENCE_PER_TIER.get()))));
        }
        for (RegistryObject<net.minecraft.world.item.Item> p : Charms.HYBRID_POLLENS.keySet()) {
            ItemStack s = new ItemStack(p.get());
            String hybrid = Charms.pollenHybrid(s);
            if (hybrid == null) continue;
            ResourceLocation id = new ResourceLocation(hybrid);
            out.add(new CharmPage(s, Component.translatable("jei.mysticalbees.effect.pollen",
                    Component.translatable("crop." + id.getNamespace() + "." + id.getPath()), times(MBConfig.POLLEN_MULTIPLIER.get()))));
        }
        return out;
    }

    /** The seeds a crossing parent stands for: an MA crop's seeds, or every seed whose crop block is in the tag. */
    static List<ItemStack> seeds(String parent) {
        List<ItemStack> out = new ArrayList<>();
        if (parent.startsWith("#")) {
            TagKey<Block> tag = TagKey.create(Registries.BLOCK, new ResourceLocation(parent.substring(1)));
            for (Block b : ForgeRegistries.BLOCKS.tags().getTag(tag)) {
                ItemStack s = b instanceof MysticalCropBlock m && m.getCrop().getSeedsItem() != null
                        ? new ItemStack(m.getCrop().getSeedsItem())
                        : b.getCloneItemStack(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, b.defaultBlockState());
                if (!s.isEmpty()) out.add(s);
            }
        } else {
            Crop c = MysticalAgricultureAPI.getCropRegistry().getCropById(new ResourceLocation(parent));
            if (c != null && c.isEnabled() && c.getSeedsItem() != null) out.add(new ItemStack(c.getSeedsItem()));
        }
        return out;
    }

    public static List<CrossPage> crossings() {
        List<CrossPage> out = new ArrayList<>();
        for (Hybrid h : Hybrids.TABLE) {
            Crop result = MysticalAgricultureAPI.getCropRegistry().getCropById(new ResourceLocation(h.result()));
            if (result == null || !result.isEnabled() || result.getSeedsItem() == null) continue;
            List<ItemStack> a = seeds(h.parentA()), b = seeds(h.parentB());
            if (a.isEmpty() || b.isEmpty()) continue;
            ItemStack pollen = ItemStack.EMPTY;
            for (var e : Charms.HYBRID_POLLENS.entrySet())
                if (h.result().equals(e.getValue())) pollen = new ItemStack(e.getKey().get());
            out.add(new CrossPage(a, b, new ItemStack(result.getSeedsItem()), pollen));
        }
        return out;
    }

    /** "5% a visit, 25% with Warding Pollen on a Garden Post in range" */
    public static Component chanceLine(CrossPage p) {
        double base = MBConfig.CROSS_CHANCE.get();
        if (p.pollen().isEmpty()) return Component.translatable("jei.mysticalbees.cross_chance", pct(base));
        return Component.translatable("jei.mysticalbees.cross_chance_pollen", pct(base),
                pct(Math.min(1, base * MBConfig.POLLEN_MULTIPLIER.get())), p.pollen().getHoverName());
    }
}
