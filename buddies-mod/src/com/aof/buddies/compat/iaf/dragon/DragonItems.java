/*
 * Parts of this file (the tooltips, the armour model choice and the material numbers) are adapted from Ice and Fire's item classes (ItemSummoningCrystal, ItemDragonsteelArmor, IafItemRegistry) (https://github.com/AlexModGuy/Ice_and_Fire),
 * licensed under the GNU Lesser General Public License v3.0. This file is therefore also available under the LGPL v3.0.
 * See CREDITS-ART.md.
 */
package com.aof.buddies.compat.iaf.dragon;

import com.github.alexthe666.citadel.server.item.CustomToolMaterial;
import com.github.alexthe666.iceandfire.IafConfig;
import com.github.alexthe666.iceandfire.block.BlockDragonScales;
import com.github.alexthe666.iceandfire.block.BlockDragonforgeBricks;
import com.github.alexthe666.iceandfire.block.BlockDragonforgeCore;
import com.github.alexthe666.iceandfire.block.BlockDragonforgeInput;
import com.github.alexthe666.iceandfire.client.model.armor.ModelDragonsteelFireArmor;
import com.github.alexthe666.iceandfire.client.model.armor.ModelDragonsteelIceArmor;
import com.github.alexthe666.iceandfire.client.model.armor.ModelDragonsteelLightningArmor;
import com.github.alexthe666.iceandfire.enums.EnumDragonArmor;
import com.github.alexthe666.iceandfire.enums.EnumDragonEgg;
import com.github.alexthe666.iceandfire.item.DragonSteelTier;
import com.github.alexthe666.iceandfire.item.DragonsteelArmorMaterial;
import com.github.alexthe666.iceandfire.item.IafArmorMaterial;
import com.github.alexthe666.iceandfire.item.ItemAlchemySword;
import com.github.alexthe666.iceandfire.item.ItemDragonFlesh;
import com.github.alexthe666.iceandfire.item.ItemDragonSkull;
import com.github.alexthe666.iceandfire.item.ItemDragonsteelArmor;
import com.github.alexthe666.iceandfire.item.ItemModAxe;
import com.github.alexthe666.iceandfire.item.ItemModHoe;
import com.github.alexthe666.iceandfire.item.ItemModPickaxe;
import com.github.alexthe666.iceandfire.item.ItemModShovel;
import com.github.alexthe666.iceandfire.item.ItemModSword;
import com.github.alexthe666.iceandfire.item.ItemScaleArmor;
import com.github.alexthe666.iceandfire.item.ItemSummoningCrystal;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.common.TierSortingRegistry;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.Consumer;

/**
 * The item and block classes for our dragon types. Each extends Ice and Fire's own class for the same thing, so it gets
 * Ice and Fire's stats, attributes, dragon-breath protection and loot handling, and only changes what names the type
 * (tooltips, textures, which armour model). Ice and Fire numbers its own types 0 to 2; ours start at 10 (DragonKind).
 */
public final class DragonItems {
    private DragonItems() {}

    static Style colour(DragonKind k) { return Style.EMPTY.withColor(k.chatColour); }

    // ---------------- scales, blood, heart, flesh, stew ----------------
    /** Dragon Scales: Ice and Fire's scales item, with our colour's name in the tooltip ("Sandstone"). */
    public static class Scales extends com.github.alexthe666.iceandfire.item.ItemDragonScales {
        final DragonKind kind; final String colour;
        public Scales(DragonKind k, String colour) { super(EnumDragonEgg.RED); this.kind = k; this.colour = colour; }
        @Override public String getDescriptionId() { return "item.iceandfire.dragonscales"; }
        @Override public void appendHoverText(ItemStack s, @Nullable Level l, List<Component> tip, TooltipFlag f) {
            tip.add(Component.translatable("dragon." + colour).withStyle(colour(kind)));
        }
    }
    /** Block of Dragon Scales. */
    public static class ScaleBlock extends BlockDragonScales {
        final DragonKind kind; final String colour;
        public ScaleBlock(DragonKind k, String colour) { super(EnumDragonEgg.RED); this.kind = k; this.colour = colour; }
        @Override public void appendHoverText(ItemStack s, @Nullable BlockGetter l, List<Component> tip, TooltipFlag f) {
            tip.add(Component.translatable("dragon." + colour).withStyle(colour(kind)));
        }
    }
    /** Dragon flesh: Ice and Fire's dragon meat (8 hunger). Eating fire dragon flesh sets you alight for 5 seconds and
     *  ice flesh freezes you; ours: Dune leaves you Sand-Blind, Astral lifts you off your feet for a moment, Thorn
     *  poisons you, Umbral brings a short Darkness (5 seconds each). */
    public static class Flesh extends ItemDragonFlesh {
        final DragonKind kind;
        public Flesh(DragonKind k) { super(k.body.iafInt()); this.kind = k; }
        @Override public void onFoodEaten(ItemStack stack, Level level, LivingEntity e) {
            if (level.isClientSide) return;
            if (kind == DragonKind.DUNE) e.addEffect(new MobEffectInstance(NewDragons.SAND_BLIND.get(), 100, 0));
            else if (kind == DragonKind.ASTRAL) e.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.LEVITATION, 30, 0));
            else if (kind == DragonKind.THORN) e.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 100, 0));
            else if (kind == DragonKind.UMBRAL) e.addEffect(new MobEffectInstance(net.minecraft.world.effect.MobEffects.DARKNESS, 100, 0));
        }
    }

    // ---------------- eggs, skull, summoning crystal ----------------
    /** Dragon Egg of one colour: placed, it becomes our egg entity, which hatches by its own type's rule. */
    public static class Egg extends Item {
        final DragonKind kind; final int colour;
        public Egg(DragonKind k, int colour) { super(new Item.Properties().stacksTo(1)); this.kind = k; this.colour = colour; }
        @Override public String getDescriptionId() { return "item.iceandfire.dragonegg"; }
        @Override public void appendHoverText(ItemStack s, @Nullable Level l, List<Component> tip, TooltipFlag f) {
            tip.add(Component.translatable("dragon." + kind.colours.get(colour)).withStyle(colour(kind)));
            tip.add(Component.translatable("item.iceandfire." + kind.id + "_dragonegg.hatch").withStyle(ChatFormatting.GRAY));
        }
        @Override public net.minecraft.world.InteractionResult useOn(UseOnContext c) {
            ItemStack stack = c.getItemInHand();
            net.minecraft.core.BlockPos at = c.getClickedPos().relative(c.getClickedFace());
            EntityNewDragonEgg egg = new EntityNewDragonEgg(NewDragons.EGG.get(), c.getLevel());
            egg.setKind(kind, colour);
            egg.moveTo(at.getX() + .5, at.getY(), at.getZ() + .5, 0, 0);
            if (c.getPlayer() != null) egg.onPlayerPlace(c.getPlayer());
            if (stack.hasCustomHoverName()) egg.setCustomName(stack.getHoverName());
            String skin = stack.hasTag() ? stack.getTag().getString(com.aof.buddies.compat.iaf.DragonSkins.TAG) : "";
            if (!skin.isEmpty()) egg.getPersistentData().putString(com.aof.buddies.compat.iaf.DragonSkins.TAG, skin);
            if (!c.getLevel().isClientSide) c.getLevel().addFreshEntity(egg);
            stack.shrink(1);
            return net.minecraft.world.InteractionResult.SUCCESS;
        }
    }
    /** Dragon Skull: Ice and Fire's trophy skull, numbered for our type so it places our skull (see the skull mixins). */
    public static class Skull extends ItemDragonSkull {
        final DragonKind kind;
        public Skull(DragonKind k) { super(k.code); this.kind = k; }
        @Override public void appendHoverText(ItemStack stack, @Nullable Level l, List<Component> tip, TooltipFlag f) {
            tip.add(Component.translatable("dragon." + kind.id).withStyle(ChatFormatting.GRAY));
            if (stack.getTag() != null) tip.add(Component.translatable("dragon.stage").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(" " + stack.getTag().getInt("Stage"))));
        }
    }
    /** Summoning crystal: Ice and Fire's, bound to our dragon. */
    public static class Crystal extends ItemSummoningCrystal {
        final DragonKind kind;
        public Crystal(DragonKind k) { this.kind = k; }
        @Override public void appendHoverText(ItemStack stack, @Nullable Level l, List<Component> tip, TooltipFlag f) {
            boolean bound = false;
            if (stack.getTag() != null) for (String key : stack.getTag().getAllKeys()) {
                if (!key.contains("Dragon")) continue;
                net.minecraft.nbt.CompoundTag t = stack.getTag().getCompound(key);
                Component name = t.getString("CustomName").isEmpty() ? Component.translatable("entity.iceandfire." + kind.id + "_dragon") : Component.literal(t.getString("CustomName"));
                tip.add(Component.translatable("item.iceandfire.summoning_crystal.bound", name).withStyle(ChatFormatting.GRAY)); bound = true;
            }
            if (!bound) {
                tip.add(Component.translatable("item.iceandfire.summoning_crystal.desc_0").withStyle(ChatFormatting.GRAY));
                tip.add(Component.translatable("item.iceandfire.summoning_crystal.desc_1").withStyle(ChatFormatting.GRAY));
            }
        }
    }

    // ---------------- dragonsteel ----------------
    /** Ice and Fire's dragonsteel tier (level 4, 8000 uses, above netherite), repaired with our ingot. */
    static Tier steelTier(DragonKind k, java.util.function.Supplier<Item> ingot) {
        return TierSortingRegistry.registerTier(new ForgeTier(4, 8000, 10.0f, 21.0f, 10, DragonSteelTier.DRAGONSTEEL_TIER_TAG, () -> Ingredient.of(ingot.get())),
                new ResourceLocation("iceandfire", "dragonsteel_tier_" + k.id), List.of(Tiers.NETHERITE), List.of());
    }
    static DragonsteelArmorMaterial steelArmour(DragonKind k) {
        int base = IafConfig.dragonsteelBaseArmor;
        return new DragonsteelArmorMaterial("dragonsteel_" + k.id, (int) (0.02 * IafConfig.dragonsteelBaseDurabilityEquipment),
                new int[]{base - 6, base - 3, base, base - 5}, 30, SoundEvents.ARMOR_EQUIP_NETHERITE, IafConfig.dragonsteelBaseArmorToughness);
    }
    interface Steel { DragonKind kind(); }
    static void steelHit(DragonKind k, LivingEntity target, LivingEntity attacker) { k.weaponHit(target, attacker, true); }

    public static class SteelSword extends ItemModSword implements Steel {
        final DragonKind kind; public SteelSword(DragonKind k, Tier t) { super(t); kind = k; } public DragonKind kind() { return kind; }
        @Override public boolean hurtEnemy(ItemStack s, LivingEntity t, LivingEntity a) { steelHit(kind, t, a); return super.hurtEnemy(s, t, a); }
        @Override public void appendHoverText(ItemStack s, @Nullable Level l, List<Component> tip, TooltipFlag f) { super.appendHoverText(s, l, tip, f); DragonWeapons.tooltip(kind, tip); }
    }
    public static class SteelAxe extends ItemModAxe implements Steel {
        final DragonKind kind; public SteelAxe(DragonKind k, Tier t) { super(t); kind = k; } public DragonKind kind() { return kind; }
        @Override public boolean hurtEnemy(ItemStack s, LivingEntity t, LivingEntity a) { steelHit(kind, t, a); return super.hurtEnemy(s, t, a); }
        @Override public void appendHoverText(ItemStack s, @Nullable Level l, List<Component> tip, TooltipFlag f) { super.appendHoverText(s, l, tip, f); DragonWeapons.tooltip(kind, tip); }
    }
    public static class SteelPickaxe extends ItemModPickaxe implements Steel {
        final DragonKind kind; public SteelPickaxe(DragonKind k, Tier t) { super(t); kind = k; } public DragonKind kind() { return kind; }
        @Override public boolean hurtEnemy(ItemStack s, LivingEntity t, LivingEntity a) { steelHit(kind, t, a); return super.hurtEnemy(s, t, a); }
        @Override public void appendHoverText(ItemStack s, @Nullable Level l, List<Component> tip, TooltipFlag f) { super.appendHoverText(s, l, tip, f); DragonWeapons.tooltip(kind, tip); }
    }
    public static class SteelShovel extends ItemModShovel implements Steel {
        final DragonKind kind; public SteelShovel(DragonKind k, Tier t) { super(t); kind = k; } public DragonKind kind() { return kind; }
        @Override public boolean hurtEnemy(ItemStack s, LivingEntity t, LivingEntity a) { steelHit(kind, t, a); return super.hurtEnemy(s, t, a); }
        @Override public void appendHoverText(ItemStack s, @Nullable Level l, List<Component> tip, TooltipFlag f) { super.appendHoverText(s, l, tip, f); DragonWeapons.tooltip(kind, tip); }
    }
    public static class SteelHoe extends ItemModHoe implements Steel {
        final DragonKind kind; public SteelHoe(DragonKind k, Tier t) { super(t); kind = k; } public DragonKind kind() { return kind; }
        @Override public boolean hurtEnemy(ItemStack s, LivingEntity t, LivingEntity a) { steelHit(kind, t, a); return super.hurtEnemy(s, t, a); }
        @Override public void appendHoverText(ItemStack s, @Nullable Level l, List<Component> tip, TooltipFlag f) { super.appendHoverText(s, l, tip, f); DragonWeapons.tooltip(kind, tip); }
    }

    /** Dragonsteel armour: Ice and Fire's, worn with the armour model of the body our type borrows. */
    public static class SteelArmour extends ItemDragonsteelArmor {
        final DragonKind kind;
        public SteelArmour(DragonKind k, DragonsteelArmorMaterial m, int index, ArmorItem.Type slot) { super(m, index, slot); kind = k; }
        @Override public void initializeClient(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(new IClientItemExtensions() {
                @Override public HumanoidModel<?> getHumanoidArmorModel(LivingEntity e, ItemStack s, EquipmentSlot slot, HumanoidModel<?> def) {
                    boolean inner = slot == EquipmentSlot.LEGS || slot == EquipmentSlot.HEAD;
                    return switch (kind.body) { case ICE -> new ModelDragonsteelIceArmor(inner); case LIGHTNING -> new ModelDragonsteelLightningArmor(inner); default -> new ModelDragonsteelFireArmor(inner); };
                }
            });
        }
        @Override public String getArmorTexture(ItemStack s, Entity e, EquipmentSlot slot, String type) {
            return "iceandfire:textures/models/armor/armor_dragonsteel_" + kind.id + (slot == EquipmentSlot.LEGS ? "_legs.png" : ".png");
        }
    }

    /** Dragon scale armour: Ice and Fire's (and so its 10/30/20/10 % cut to dragon breath), drawn with our colour.
     *  It is made as one of Ice and Fire's scale sets of the same body, so Ice and Fire picks the matching armour model. */
    public static class ScaleArmour extends ItemScaleArmor {
        final DragonKind kind; final String colour;
        public ScaleArmour(DragonKind k, String colour, IafArmorMaterial m, ArmorItem.Type slot) {
            super(k.body == DragonKind.Body.ICE ? EnumDragonEgg.BLUE : k.body == DragonKind.Body.LIGHTNING ? EnumDragonEgg.ELECTRIC : EnumDragonEgg.RED,
                  k.body == DragonKind.Body.ICE ? EnumDragonArmor.armor_blue : k.body == DragonKind.Body.LIGHTNING ? EnumDragonArmor.armor_electric : EnumDragonArmor.armor_red, m, slot);
            this.kind = k; this.colour = colour;
        }
        @Override public String getArmorTexture(ItemStack s, Entity e, EquipmentSlot slot, String type) {
            return "iceandfire:textures/models/armor/armor_" + colour + (slot == EquipmentSlot.LEGS ? "_legs.png" : ".png");
        }
        @Override public void appendHoverText(ItemStack s, @Nullable Level l, List<Component> tip, TooltipFlag f) {
            tip.add(Component.translatable("dragon." + colour).withStyle(colour(kind)));
            tip.add(Component.translatable("item.dragonscales_armor.desc").withStyle(ChatFormatting.GRAY));
        }
    }
    static IafArmorMaterial scaleArmour(DragonKind k, String colour) {   // the same numbers as Ice and Fire's scale armour
        return new IafArmorMaterial("iceandfire:armor_dragon_scales_" + colour, 36, new int[]{5, 7, 9, 5}, 15, SoundEvents.ARMOR_EQUIP_GENERIC, 2.0f);
    }

    // ---------------- blood-dipped dragonbone sword ----------------
    /** Ice and Fire's legendary bone sword dipped in our blood: the same stats as its flamed sword (5.5 damage, 2000 uses). */
    static CustomToolMaterial boneTier(DragonKind k) { return new CustomToolMaterial(k.id + "Dragonbone", 3, 2000, 5.5f, 10.0f, 22); }
    public static class BoneSword extends ItemAlchemySword {
        final DragonKind kind;
        public BoneSword(DragonKind k, CustomToolMaterial t) { super(t); kind = k; }
        @Override public boolean hurtEnemy(ItemStack s, LivingEntity t, LivingEntity a) { kind.weaponHit(t, a, false); return super.hurtEnemy(s, t, a); }
        @Override public void appendHoverText(ItemStack s, @Nullable Level l, List<Component> tip, TooltipFlag f) {
            tip.add(Component.translatable("item.iceandfire.legendary_weapon.desc").withStyle(ChatFormatting.GRAY));
            DragonWeapons.boneTooltip(kind, tip);
        }
    }

    // ---------------- dragonsteel block, the forge ----------------
    static Block steelBlock() {   // Ice and Fire's: iron-like, 10 hardness, 1000 resistance
        return new Block(BlockBehaviour.Properties.of().mapColor(MapColor.METAL).strength(10.0f, 1000.0f).sound(SoundType.METAL).requiresCorrectToolForDrops());
    }
    public static class ForgeBricks extends BlockDragonforgeBricks { public ForgeBricks(DragonKind k) { super(k.code); } }
    public static class ForgeCore extends BlockDragonforgeCore { public ForgeCore(DragonKind k, boolean on) { super(k.code, on); } }
    public static class ForgeInput extends BlockDragonforgeInput { public ForgeInput(DragonKind k) { super(k.code); } }

    /** Everything registered for one type, kept so the forge mixins and the dragon can find them. */
    public static final class Set {
        public final DragonKind kind;
        public final java.util.List<RegistryObject<Item>> scales = new java.util.ArrayList<>(), eggs = new java.util.ArrayList<>();
        public final java.util.List<RegistryObject<Block>> scaleBlocks = new java.util.ArrayList<>();
        public RegistryObject<Item> blood, heart, flesh, skull, crystal, stew, ingot, boneSword;
        public RegistryObject<Block> steelBlock, bricks, core, coreOff, input;
        Set(DragonKind k) { kind = k; }
    }
    public static final java.util.Map<DragonKind, Set> SETS = new java.util.HashMap<>();
    public static Set of(DragonKind k) { return SETS.get(k); }
}
