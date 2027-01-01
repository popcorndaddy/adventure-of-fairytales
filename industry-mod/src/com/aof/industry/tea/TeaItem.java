package com.aof.industry.tea;

import com.aof.industry.Registry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** A cup of tea. "Sugar" makes what it does last half as long again; "Milk" also clears bad effects. The Teacup comes back. */
public class TeaItem extends Item {
    /** What one kind of tea does: an effect (or none), what it's replaced by when its mod isn't there, how long in seconds, how strong, and what it cures. */
    public record Kind(Supplier<MobEffect> effect, int seconds, int level, List<Supplier<MobEffect>> cures) {}
    private static Kind of(MobEffect e, int seconds) { return new Kind(() -> e, seconds, 0, List.of()); }
    /** Farmer's Delight's effect when it's there. */
    private static Supplier<MobEffect> fd(String id, MobEffect or) { return () -> { MobEffect e = ForgeRegistries.MOB_EFFECTS.getValue(new ResourceLocation("farmersdelight", id)); return e == null ? or : e; }; }
    public static final java.util.Map<String, Kind> KINDS = new java.util.LinkedHashMap<>();
    static {
        KINDS.put("leaf", of(MobEffects.DIG_SPEED, 120)); KINDS.put("blossom", of(MobEffects.REGENERATION, 20)); KINDS.put("berry", of(MobEffects.MOVEMENT_SPEED, 120)); KINDS.put("glowberry", of(MobEffects.NIGHT_VISION, 180));
        KINDS.put("kelp", of(MobEffects.WATER_BREATHING, 120)); KINDS.put("cactus", of(MobEffects.DAMAGE_RESISTANCE, 60)); KINDS.put("fern", of(MobEffects.JUMP, 60)); KINDS.put("mushroom", new Kind(fd("nourishment", MobEffects.SATURATION), 120, 0, List.of()));
        KINDS.put("azalea", new Kind(fd("comfort", MobEffects.REGENERATION), 180, 0, List.of())); KINDS.put("honey", new Kind(() -> MobEffects.REGENERATION, 10, 0, List.of(() -> MobEffects.POISON))); KINDS.put("spore", of(MobEffects.ABSORPTION, 60)); KINDS.put("grain", new Kind(() -> null, 0, 0, List.of()));
        KINDS.put("crimson", of(MobEffects.FIRE_RESISTANCE, 120)); KINDS.put("warped", new Kind(() -> null, 0, 0, List.of(() -> MobEffects.DIG_SLOWDOWN, () -> MobEffects.MOVEMENT_SLOWDOWN))); KINDS.put("chorus", of(MobEffects.SLOW_FALLING, 60)); KINDS.put("torchflower", of(MobEffects.LUCK, 120));
        KINDS.put("golden", new Kind(() -> MobEffects.REGENERATION, 15, 1, List.of())); KINDS.put("herbal", new Kind(() -> null, 0, 0, List.of(() -> MobEffects.WEAKNESS, () -> MobEffects.HUNGER, () -> MobEffects.CONFUSION)));
    }
    private final Kind kind; private final String name;
    public TeaItem(String name, Properties p) { super(p.stacksTo(16).food(new FoodProperties.Builder().nutrition(name.equals("grain") ? 4 : 1).saturationMod(.2f).alwaysEat().build())); this.name = name; kind = KINDS.get(name); }
    public static boolean has(ItemStack s, String k) { return s.getTag() != null && s.getTag().getBoolean(k); }
    /** What drinking it gives, or null. Without Farmer's Delight, Mushroom Tea fills you at once and Azalea Tea heals for a shorter while. */
    private MobEffectInstance gives(ItemStack s) {
        MobEffect e = kind.effect.get(); if (e == null) return null;
        int t = e == MobEffects.SATURATION ? 3 : (e == MobEffects.REGENERATION && name.equals("azalea") ? 20 : kind.seconds) * 20; return new MobEffectInstance(e, has(s, "Sugar") ? t * 3 / 2 : t, kind.level);
    }
    @Override public ItemStack finishUsingItem(ItemStack s, Level l, LivingEntity who) {
        if (!l.isClientSide) {
            if (has(s, "Milk")) for (MobEffectInstance i : new ArrayList<>(who.getActiveEffects())) if (i.getEffect().getCategory() == MobEffectCategory.HARMFUL && i.isCurativeItem(new ItemStack(Items.MILK_BUCKET))) who.removeEffect(i.getEffect());
            for (var c : kind.cures) who.removeEffect(c.get());
            MobEffectInstance e = gives(s); if (e != null) who.addEffect(e);
        }
        boolean keep = who instanceof Player p && p.getAbilities().instabuild; ItemStack left = super.finishUsingItem(s, l, who), cup = new ItemStack(Registry.TEACUP.get());
        if (keep) return left; if (left.isEmpty()) return cup;
        if (who instanceof Player p && !p.getInventory().add(cup)) p.drop(cup, false); return left;
    }
    @Override public UseAnim getUseAnimation(ItemStack s) { return UseAnim.DRINK; }
    @Override public int getUseDuration(ItemStack s) { return 32; }
    @Override public SoundEvent getEatingSound() { return SoundEvents.GENERIC_DRINK; }
    @Override public SoundEvent getDrinkingSound() { return SoundEvents.GENERIC_DRINK; }
    @Override public void appendHoverText(ItemStack s, Level l, List<Component> tip, TooltipFlag f) {
        MobEffectInstance e = gives(s);
        if (e != null) { var n = Component.translatable(e.getDescriptionId()); if (e.getAmplifier() > 0) n = Component.translatable("potion.withAmplifier", n, Component.translatable("potion.potency." + e.getAmplifier())); tip.add((e.getDuration() > 20 ? Component.translatable("potion.withDuration", n, MobEffectUtil.formatDuration(e, 1)) : n).withStyle(ChatFormatting.BLUE)); }
        for (var c : kind.cures) tip.add(Component.translatable("item.aof_industry.tea.cures", c.get().getDisplayName()).withStyle(ChatFormatting.BLUE));
        if (has(s, "Milk")) tip.add(Component.translatable("item.aof_industry.tea.milk").withStyle(ChatFormatting.GRAY)); if (has(s, "Sugar")) tip.add(Component.translatable("item.aof_industry.tea.sugar").withStyle(ChatFormatting.GRAY));
    }
}
