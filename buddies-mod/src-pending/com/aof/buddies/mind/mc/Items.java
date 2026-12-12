package com.aof.buddies.mind.mc;

import com.aof.buddies.mind.sort.ItemFacts;
import com.aof.buddies.mind.sort.ItemFacts.Kind;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.*;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.*;

/** Reads an ItemStack into the plain facts the sorting engine works from. Cached per item (not per stack). */
public final class Items {
    private Items() {}

    private static final Map<Item, ItemFacts> CACHE = new IdentityHashMap<>();

    /** Clears the cache; call on tag reload (tags can change what an item is). */
    public static void clear() { synchronized (CACHE) { CACHE.clear(); } }

    public static ItemFacts facts(ItemStack s) {
        ItemFacts base;
        synchronized (CACHE) { base = CACHE.computeIfAbsent(s.getItem(), i -> read(s)); }
        if (s.isEnchanted() && !base.enchanted()) {
            return new ItemFacts(base.id(), base.tags(), base.kinds(), base.block(), base.fullCube(), base.collides(), base.light(),
                    base.edible(), base.harmfulFood(), base.damageable(), base.attacks(), true);
        }
        return base;
    }

    @SuppressWarnings("deprecation")
    private static ItemFacts read(ItemStack s) {
        Item item = s.getItem();
        var key = ForgeRegistries.ITEMS.getKey(item);
        Set<String> tags = new HashSet<>();
        s.getTags().forEach(t -> tags.add(t.location().toString()));
        EnumSet<Kind> k = EnumSet.noneOf(Kind.class);
        if (item instanceof EnchantedBookItem) k.add(Kind.ENCHANTED_BOOK);
        if (item instanceof BookItem || item instanceof KnowledgeBookItem) k.add(Kind.BOOK);
        if (item instanceof WritableBookItem || item instanceof WrittenBookItem) k.add(Kind.WRITTEN_BOOK);
        if (item instanceof ArmorItem) k.add(Kind.ARMOR);
        if (item instanceof ShieldItem) k.add(Kind.SHIELD);
        if (item instanceof ElytraItem) k.add(Kind.ELYTRA);
        if (item instanceof HorseArmorItem) k.add(Kind.HORSE_ARMOR);
        if (item instanceof SwordItem) k.add(Kind.SWORD);
        if (item instanceof ProjectileWeaponItem) k.add(Kind.RANGED);
        if (item instanceof TridentItem) k.add(Kind.TRIDENT);
        if (item instanceof ArrowItem) k.add(Kind.ARROW);
        if (item instanceof DiggerItem) k.add(Kind.DIGGER);
        if (item instanceof HoeItem) k.add(Kind.HOE);
        if (item instanceof ShearsItem) k.add(Kind.SHEARS);
        if (item instanceof FishingRodItem) k.add(Kind.FISHING_ROD);
        if (item instanceof FlintAndSteelItem || item instanceof FireChargeItem) k.add(Kind.FIRE_STARTER);
        if (item instanceof BrushItem) k.add(Kind.BRUSH);
        if (item instanceof SpyglassItem) k.add(Kind.SPYGLASS);
        if (item instanceof CompassItem) k.add(Kind.COMPASS);
        if (item instanceof PotionItem) k.add(Kind.POTION);
        if (item instanceof MinecartItem) k.add(Kind.MINECART);
        if (item instanceof BoatItem) k.add(Kind.BOAT);
        if (item instanceof SaddleItem) k.add(Kind.SADDLE);
        if (item instanceof SignItem || item instanceof HangingSignItem) k.add(Kind.SIGN);
        if (item instanceof BannerItem) k.add(Kind.BANNER);
        if (item instanceof HangingEntityItem) k.add(Kind.HANGING);
        if (item instanceof ArmorStandItem) k.add(Kind.ARMOR_STAND);
        if (item instanceof RecordItem) k.add(Kind.MUSIC_DISC);
        if (item instanceof SpawnEggItem) k.add(Kind.SPAWN_EGG);
        if (item instanceof BucketItem || item instanceof MilkBucketItem) k.add(Kind.BUCKET);
        for (String t : tags) if (t.startsWith("curios:")) { k.add(Kind.CURIO); break; }

        Block block = item instanceof BlockItem bi ? bi.getBlock() : null;
        boolean full = true, collides = true; int light = 0;
        if (block != null) {
            try {
                var st = block.defaultBlockState();
                full = st.isCollisionShapeFullBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
                collides = !st.getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty();
                light = st.getLightEmission();
            } catch (RuntimeException ignored) { }
            if (block instanceof TorchBlock || block instanceof EndRodBlock) k.add(Kind.TORCH);
            if (block instanceof LanternBlock) k.add(Kind.LANTERN);
            if (block instanceof CandleBlock) k.add(Kind.CANDLE);
            if (block instanceof CakeBlock || block instanceof CandleCakeBlock) k.add(Kind.CAKE);
            if (block instanceof DiodeBlock || block instanceof RedstoneTorchBlock || block instanceof LeverBlock || block instanceof ButtonBlock
                    || block instanceof BasePressurePlateBlock || block instanceof net.minecraft.world.level.block.piston.PistonBaseBlock
                    || block instanceof ObserverBlock || block instanceof DispenserBlock || block instanceof HopperBlock || block instanceof TargetBlock
                    || block instanceof DaylightDetectorBlock || block instanceof RedstoneLampBlock || block instanceof TripWireHookBlock
                    || block instanceof NoteBlock || block instanceof TntBlock || block instanceof RedStoneWireBlock || block instanceof BaseRailBlock)
                k.add(Kind.REDSTONE);
            if (block instanceof CraftingTableBlock || block instanceof EnchantmentTableBlock || block instanceof AnvilBlock
                    || block instanceof AbstractFurnaceBlock || block instanceof GrindstoneBlock || block instanceof StonecutterBlock
                    || block instanceof LoomBlock || block instanceof BrewingStandBlock || block instanceof BeaconBlock || block instanceof LecternBlock
                    || block instanceof ComposterBlock || block instanceof CampfireBlock || block instanceof AbstractCauldronBlock
                    || block instanceof JukeboxBlock || block instanceof RespawnAnchorBlock || block instanceof ConduitBlock
                    || block instanceof SmithingTableBlock || block instanceof CartographyTableBlock || block instanceof FletchingTableBlock)
                k.add(Kind.WORKSTATION);
            if (block instanceof SignBlock || block instanceof BannerBlock || block instanceof FlowerPotBlock || block instanceof SkullBlock
                    || block instanceof BellBlock || block instanceof CarpetBlock || block instanceof ChainBlock || block instanceof DecoratedPotBlock)
                k.add(Kind.DECOR);
        }

        boolean edible = s.isEdible(), harmful = false;
        if (edible) {
            var fp = s.getFoodProperties(null);
            harmful = fp != null && fp.getEffects().stream().anyMatch(e -> e.getSecond() >= 0.5f
                    && e.getFirst().getEffect().getCategory() == MobEffectCategory.HARMFUL);
        }
        boolean damageable = s.isDamageableItem();
        boolean attacks = damageable && s.getAttributeModifiers(EquipmentSlot.MAINHAND).containsKey(Attributes.ATTACK_DAMAGE);
        String id = key == null ? "minecraft:air" : key.toString();
        return new ItemFacts(id, tags, k, block != null, full, collides, light, edible, harmful, damageable, attacks, false);
    }
}
