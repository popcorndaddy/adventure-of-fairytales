package com.aof.mysticalbees.dragon;

import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.ancient.Ancient;
import com.aof.mysticalbees.sets.SetArmor;
import com.aof.mysticalbees.sets.SetRules;
import com.mojang.serialization.Codec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Dragon Upgrade Templates (rework batch 5): found in dragon hoards (Ice and Fire's caves, the Umbral cave, the Thorn roost), copied with diamonds and a scale, and used
 * at a smithing table with dragonsteel on a set armour piece of the same dragon. Each upgraded piece takes 25% off that
 * dragon's breath (four: none at all) and adds 15% to the set's gauge from every kill (SetGauges). Dune and Astral
 * templates fit any set and make a desert or the night count as the set's own place instead.
 */
public final class Dragon {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, MysticalBees.MODID);

    public static final RegistryObject<Item> FIRE_TEMPLATE = MysticalBees.ITEMS.register("fire_dragon_upgrade_smithing_template", () -> new DragonUpgradeTemplate("fire"));
    public static final RegistryObject<Item> ICE_TEMPLATE = MysticalBees.ITEMS.register("ice_dragon_upgrade_smithing_template", () -> new DragonUpgradeTemplate("ice"));
    public static final RegistryObject<Item> LIGHTNING_TEMPLATE = MysticalBees.ITEMS.register("lightning_dragon_upgrade_smithing_template", () -> new DragonUpgradeTemplate("lightning"));
    public static final RegistryObject<Item> THORN_TEMPLATE = MysticalBees.ITEMS.register("thorn_dragon_upgrade_smithing_template", () -> new DragonUpgradeTemplate("thorn"));
    public static final RegistryObject<Item> UMBRAL_TEMPLATE = MysticalBees.ITEMS.register("umbral_dragon_upgrade_smithing_template", () -> new DragonUpgradeTemplate("umbral"));
    public static final RegistryObject<Item> DUNE_TEMPLATE = MysticalBees.ITEMS.register("dune_dragon_upgrade_smithing_template", () -> new DragonUpgradeTemplate("dune"));
    public static final RegistryObject<Item> ASTRAL_TEMPLATE = MysticalBees.ITEMS.register("astral_dragon_upgrade_smithing_template", () -> new DragonUpgradeTemplate("astral"));

    // rework batch 6: the seven Seeker Bees, thrown like an Eye of Ender toward a stage 5 dragon of their kind
    public static final java.util.Map<String, RegistryObject<Item>> SEEKERS = new java.util.LinkedHashMap<>();
    static {
        int[] colours = { 0xF07A2A, 0x9EC8EF, 0xB088EE, 0xF0C45A, 0xE8E0C0, 0xA9B14C, 0x8C84A8 };
        String[] kinds = { "fire", "ice", "lightning", "dune", "astral", "thorn", "umbral" };
        for (int i = 0; i < kinds.length; i++) {
            String k = kinds[i]; int c = colours[i];
            SEEKERS.put(k, MysticalBees.ITEMS.register(k + "_seeker_bee", () -> new SeekerBeeItem(k, c)));
        }
    }
    public static final RegistryObject<net.minecraft.world.entity.EntityType<SeekerBee>> SEEKER_BEE =
            com.aof.mysticalbees.species.MBEntities.ENTITIES.register("seeker_bee", () -> net.minecraft.world.entity.EntityType.Builder
                    .<SeekerBee>of(SeekerBee::new, net.minecraft.world.entity.MobCategory.MISC).sized(0.25F, 0.25F)
                    .clientTrackingRange(4).updateInterval(4).build(MysticalBees.MODID + ":seeker_bee"));

    public static final RegistryObject<RecipeSerializer<DragonUpgradeRecipe>> UPGRADE_SERIALIZER = SERIALIZERS.register("dragon_upgrade", DragonUpgradeRecipe.Serializer::new);
    public static final RegistryObject<Codec<DragonLoot>> LOOT = Ancient.LOOT.register("dragon_templates", () -> DragonLoot.CODEC);

    public static Item template(String kind) {
        return switch (kind) { case "fire" -> FIRE_TEMPLATE.get(); case "ice" -> ICE_TEMPLATE.get(); case "thorn" -> THORN_TEMPLATE.get();
            case "umbral" -> UMBRAL_TEMPLATE.get(); case "dune" -> DUNE_TEMPLATE.get(); case "astral" -> ASTRAL_TEMPLATE.get();
            default -> LIGHTNING_TEMPLATE.get(); };
    }

    /** Pieces worn, of any set, that carry this dragon's upgrade. */
    public static int upgraded(ServerPlayer p, String kind) {
        int n = 0;
        for (EquipmentSlot s : new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET }) {
            ItemStack st = p.getItemBySlot(s);
            if (st.getItem() instanceof SetArmor.Piece && kind.equals(SetArmor.dragon(st))) n++;
        }
        return n;
    }

    /** Each upgraded piece takes a quarter off its own dragon's breath. */
    @SubscribeEvent
    public static void onHurt(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        ResourceLocation type = e.getSource().typeHolder().unwrapKey().map(k -> k.location()).orElse(null);
        String kind = type == null ? null : DragonRules.breathDragon(type.getNamespace(), type.getPath());
        if (kind == null) return;
        int n = upgraded(p, kind);
        if (n > 0) e.setAmount(SetRules.dragonBreathTaken(e.getAmount(), n));
    }

    public static void register(IEventBus bus) { SERIALIZERS.register(bus); }

    private Dragon() {}
}
