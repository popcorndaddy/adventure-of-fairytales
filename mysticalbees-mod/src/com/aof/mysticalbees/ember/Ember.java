package com.aof.mysticalbees.ember;

import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.sets.SetRules;
import com.aof.mysticalbees.sets.SetShield;
import com.aof.mysticalbees.species.MBEntities;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.RegistryObject;

/** Phase 7b: the Emberforged set, its Heat and the Firebomb. */
public final class Ember {
    public static final RegistryObject<Item> INGOT = MysticalBees.ITEMS.register("emberforged_ingot",
            () -> new MysticalBees.TipItem(new Item.Properties().rarity(Rarity.EPIC), "tooltip.mysticalbees.emberforged_ingot"));
    public static final RegistryObject<Item> HELMET = MysticalBees.ITEMS.register("emberforged_helmet", EmberArmor.Helmet::new);
    public static final RegistryObject<Item> CHESTPLATE = MysticalBees.ITEMS.register("emberforged_chestplate", EmberArmor.Chestplate::new);
    public static final RegistryObject<Item> LEGGINGS = MysticalBees.ITEMS.register("emberforged_leggings", EmberArmor.Leggings::new);
    public static final RegistryObject<Item> BOOTS = MysticalBees.ITEMS.register("emberforged_boots", EmberArmor.Boots::new);
    public static final RegistryObject<Item> AXE = MysticalBees.ITEMS.register("ember_axe", EmberAxe::new);
    public static final RegistryObject<Item> STAFF = MysticalBees.ITEMS.register("brazier_staff", BrazierStaff::new);
    public static final RegistryObject<Item> SHIELD = MysticalBees.ITEMS.register("hearth_shield", () -> new SetShield(SetRules.SetId.EMBER, "tooltip.mysticalbees.hearth_shield"));
    public static final RegistryObject<Item> FIREBOMB = MysticalBees.ITEMS.register("firebomb", FirebombItem::new);

    public static final RegistryObject<EntityType<BrazierEmber>> BRAZIER_EMBER = MBEntities.ENTITIES.register("brazier_ember",
            () -> EntityType.Builder.<BrazierEmber>of(BrazierEmber::new, MobCategory.MISC).sized(0.3f, 0.3f).clientTrackingRange(6).updateInterval(2)
                    .fireImmune().build(MysticalBees.MODID + ":brazier_ember"));
    public static final RegistryObject<EntityType<FirePatch>> FIRE_PATCH = MBEntities.ENTITIES.register("fire_patch",
            () -> EntityType.Builder.<FirePatch>of(FirePatch::new, MobCategory.MISC).sized(0.5f, 0.1f).clientTrackingRange(6).updateInterval(20)
                    .fireImmune().build(MysticalBees.MODID + ":fire_patch"));
    public static final RegistryObject<EntityType<ThrownFirebomb>> THROWN_FIREBOMB = MBEntities.ENTITIES.register("firebomb",
            () -> EntityType.Builder.<ThrownFirebomb>of(ThrownFirebomb::new, MobCategory.MISC).sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10)
                    .build(MysticalBees.MODID + ":firebomb"));

    /** Lists the entries in the shared registers (call before they go on the bus) and puts the set's events on the game bus. */
    public static void register(IEventBus bus) {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new EmberAbilities());
        bus.addListener(Ember::setup);
    }

    /** Dispensers throw Firebombs, as they throw splash potions. */
    private static void setup(FMLCommonSetupEvent e) {
        e.enqueueWork(() -> DispenserBlock.registerBehavior(FIREBOMB.get(), new AbstractProjectileDispenseBehavior() {
            @Override protected Projectile getProjectile(Level level, Position at, ItemStack st) {
                ThrownFirebomb b = new ThrownFirebomb(level, at.x(), at.y(), at.z());
                b.setItem(st);
                return b;
            }
            @Override protected float getUncertainty() { return 3.0F; }
            @Override protected float getPower() { return 0.75F; }
        }));
    }

    private Ember() {}
}
