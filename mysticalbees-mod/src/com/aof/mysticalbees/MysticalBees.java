package com.aof.mysticalbees;

import com.aof.mysticalbees.net.MBNetwork;
import com.mojang.logging.LogUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.slf4j.Logger;

import java.util.List;

@Mod(MysticalBees.MODID)
public class MysticalBees {
    public static final String MODID = "mysticalbees";
    public static final Logger LOG = LogUtils.getLogger();

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final DeferredRegister<net.minecraft.core.particles.ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, MODID);
    /** The sparkle a Thriving crop gives off (garden/GardenFx, client/ThriveGlintParticle). */
    public static final RegistryObject<net.minecraft.core.particles.SimpleParticleType> THRIVE_GLINT =
            PARTICLES.register("thrive_glint", () -> new net.minecraft.core.particles.SimpleParticleType(false) {});   // {}: the constructor is protected without Forge's access transformer

    public static final RegistryObject<Block> CROSS_STAKE = BLOCKS.register("cross_stake", CrossStakeBlock::new);
    public static final RegistryObject<Item> CROSS_STAKE_ITEM = ITEMS.register("cross_stake",
            () -> new TipBlockItem(CROSS_STAKE.get(), new Item.Properties(), "tooltip.mysticalbees.cross_stake"));
    public static final RegistryObject<Item> BLOOM_POLLEN = ITEMS.register("bloom_pollen",
            () -> new TipItem(new Item.Properties(), "tooltip.mysticalbees.bloom_pollen"));
    public static final RegistryObject<Item> CHARGED_POLLEN = ITEMS.register("charged_pollen",
            () -> new TipItem(new Item.Properties().rarity(Rarity.UNCOMMON), "tooltip.mysticalbees.charged_pollen"));
    public static final RegistryObject<Item> WARDING_POLLEN = ITEMS.register("warding_pollen",
            () -> new TipItem(new Item.Properties().rarity(Rarity.UNCOMMON), "tooltip.mysticalbees.warding_pollen"));
    public static final RegistryObject<Item> SOVEREIGN_POLLEN = ITEMS.register("sovereign_pollen",
            () -> new TipItem(new Item.Properties().rarity(Rarity.RARE), "tooltip.mysticalbees.sovereign_pollen"));

    // Cultivar flowers: what the new bees breed on and visit. Crafted from 1 crop essence + 1 dandelion.
    public static final RegistryObject<Block> HONEYBLOOM_FLOWER = flower("honeybloom_flower");
    public static final RegistryObject<Block> STORMBLOOM_FLOWER = flower("stormbloom_flower");
    public static final RegistryObject<Block> WARDLACE_FLOWER = flower("wardlace_flower");
    public static final RegistryObject<Block> CROWNFLOWER_FLOWER = flower("crownflower_flower");

    // Comb products (Centrifuge).
    public static final RegistryObject<Item> NURSERY_WAX = simple("nursery_wax", Rarity.COMMON);
    public static final RegistryObject<Item> STORM_RESIN = simple("storm_resin", Rarity.UNCOMMON);
    public static final RegistryObject<Item> WARD_RESIN = simple("ward_resin", Rarity.UNCOMMON);
    public static final RegistryObject<Item> ROYAL_RESIN = simple("royal_resin", Rarity.RARE);

    // Stormforged parts.
    public static final RegistryObject<Item> STORMFORGED_PLATE = simple("stormforged_plate", Rarity.RARE);
    public static final RegistryObject<Item> WARDWEAVE = simple("wardweave", Rarity.RARE);
    public static final RegistryObject<Item> ROYAL_SEAL = simple("royal_seal", Rarity.RARE);
    public static final RegistryObject<Item> CROWN_SIGIL = simple("crown_sigil", Rarity.EPIC);
    public static final RegistryObject<Item> STORM_CORE = ITEMS.register("storm_core",
            () -> new TipItem(new Item.Properties().rarity(Rarity.EPIC), "tooltip.mysticalbees.storm_core") {
                @Override public boolean isFoil(ItemStack s) { return true; }
            });
    public static final RegistryObject<Item> HELMET_PLATING = plating("stormforged_helmet_plating");
    public static final RegistryObject<Item> CHESTPLATE_PLATING = plating("stormforged_chestplate_plating");
    public static final RegistryObject<Item> LEGGINGS_PLATING = plating("stormforged_leggings_plating");
    public static final RegistryObject<Item> BOOTS_PLATING = plating("stormforged_boots_plating");
    public static final RegistryObject<Item> SWORD_PLATING = plating("stormforged_sword_plating");
    public static final RegistryObject<Item> BOW_PLATING = plating("stormforged_bow_plating");
    public static final RegistryObject<Item> AXE_PLATING = plating("stormforged_axe_plating");
    public static final RegistryObject<Item> SHOVEL_PLATING = plating("stormforged_shovel_plating");
    public static final RegistryObject<Item> SHIELD_PLATING = plating("stormforged_shield_plating");

    public static final RegistryObject<Item> STORMFORGED_HELMET = ITEMS.register("stormforged_helmet", com.aof.mysticalbees.storm.StormArmor.Helmet::new);
    public static final RegistryObject<Item> STORMFORGED_CHESTPLATE = ITEMS.register("stormforged_chestplate", com.aof.mysticalbees.storm.StormArmor.Chestplate::new);
    public static final RegistryObject<Item> STORMFORGED_LEGGINGS = ITEMS.register("stormforged_leggings", com.aof.mysticalbees.storm.StormArmor.Leggings::new);
    public static final RegistryObject<Item> STORMFORGED_BOOTS = ITEMS.register("stormforged_boots", com.aof.mysticalbees.storm.StormArmor.Boots::new);
    public static final RegistryObject<Item> STORMFORGED_SWORD = ITEMS.register("stormforged_sword", com.aof.mysticalbees.storm.StormWeapons.Sword::new);
    public static final RegistryObject<Item> STORMFORGED_BOW = ITEMS.register("stormforged_bow", com.aof.mysticalbees.storm.StormWeapons.Bow::new);
    public static final RegistryObject<Item> STORMFORGED_AXE = ITEMS.register("stormforged_axe", com.aof.mysticalbees.storm.StormWeapons.Axe::new);
    public static final RegistryObject<Item> STORMFORGED_SHOVEL = ITEMS.register("stormforged_shovel", com.aof.mysticalbees.storm.StormWeapons.Shovel::new);
    public static final RegistryObject<Item> STORMFORGED_SHIELD = ITEMS.register("stormforged_shield", com.aof.mysticalbees.storm.StormWeapons.Shield::new);

    public static final RegistryObject<Item> STORM_CHARGE = ITEMS.register("storm_charge",
            () -> new TipItem(new Item.Properties().rarity(Rarity.UNCOMMON), "tooltip.mysticalbees.storm_charge"));
    public static final RegistryObject<Item> STORMCHARGED_ARROW = ITEMS.register("stormcharged_arrow",
            () -> new com.aof.mysticalbees.storm.StormchargedArrowItem(new Item.Properties()));

    private static RegistryObject<Item> simple(String name, Rarity r) {
        return ITEMS.register(name, () -> new TipItem(new Item.Properties().rarity(r), "tooltip.mysticalbees." + name));
    }

    private static RegistryObject<Item> plating(String name) {
        return ITEMS.register(name, () -> new TipItem(new Item.Properties().rarity(Rarity.RARE), "tooltip.mysticalbees.plating"));
    }

    private static RegistryObject<Block> flower(String name) {
        RegistryObject<Block> b = BLOCKS.register(name, () -> new net.minecraft.world.level.block.FlowerBlock(
                () -> net.minecraft.world.effect.MobEffects.GLOWING, 5,
                net.minecraft.world.level.block.state.BlockBehaviour.Properties.copy(net.minecraft.world.level.block.Blocks.DANDELION)));
        ITEMS.register(name, () -> new TipBlockItem(b.get(), new Item.Properties(), "tooltip.mysticalbees.cultivar_flower"));
        return b;
    }

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.mysticalbees"))
            .icon(() -> new ItemStack(BLOOM_POLLEN.get()))
            .displayItems((params, out) -> {
                ITEMS.getEntries().forEach(i -> out.accept(i.get().getDefaultInstance()));
                // the four cultivars' seeds and essences (registered by Mystical Agriculture)
                for (String c : BeeList.CULTIVARS)
                    for (String suffix : new String[]{"_seeds", "_essence"}) {
                        Item it = ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("mysticalagriculture", c + suffix));
                        if (it != null && it != net.minecraft.world.item.Items.AIR) out.accept(it);
                    }
                // a spawn egg for every Mystical Bees bee, in Productive Bees' own egg style and colours
                Item egg = ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("productivebees", "spawn_egg_configurable_bee"));
                if (egg != null && egg != net.minecraft.world.item.Items.AIR)
                    for (String b : BeeList.BEES) {
                        ItemStack st = new ItemStack(egg);
                        net.minecraft.nbt.CompoundTag et = new net.minecraft.nbt.CompoundTag();
                        et.putString("type", MODID + ":" + b);
                        st.getOrCreateTag().put("EntityTag", et);
                        out.accept(st);
                    }
            }).build());

    public MysticalBees() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        PARTICLES.register(bus);
        bus.addListener(this::setup);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, MBConfig.SPEC);
        MinecraftForge.EVENT_BUS.register(new ForgeEvents());
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.garden.GardenEvents.class);
        MinecraftForge.EVENT_BUS.register(com.aof.mysticalbees.garden.GardenFx.class);
        MinecraftForge.EVENT_BUS.register(new com.aof.mysticalbees.storm.StormAbilities());
        MinecraftForge.EVENT_BUS.register(new com.aof.mysticalbees.storm.StormEffects());
        net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT,
                () -> () -> { bus.addListener(com.aof.mysticalbees.client.ClientSetup::init); bus.addListener(com.aof.mysticalbees.client.ClientSetup::layers); bus.addListener(com.aof.mysticalbees.client.ClientSetup::particles); });
    }

    private void setup(FMLCommonSetupEvent e) {
        e.enqueueWork(MBNetwork::init);
    }

    static void tip(List<Component> list, String key) {
        list.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
    }

    public static class TipItem extends Item {
        private final String key;
        public TipItem(Properties p, String key) { super(p); this.key = key; }
        @Override
        public void appendHoverText(ItemStack stack, Level level, List<Component> list, TooltipFlag flag) { tip(list, key); }
    }

    public static class TipBlockItem extends BlockItem {
        private final String key;
        public TipBlockItem(Block b, Properties p, String key) { super(b, p); this.key = key; }
        @Override
        public void appendHoverText(ItemStack stack, Level level, List<Component> list, TooltipFlag flag) { tip(list, key); }
    }
}
