package com.aof.industry.tests;

import com.aof.industry.Registry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The Reclaimer: gear goes on the anvil, the hammer works, and the parts and experience pop out onto the ground. */
public class ReclaimerTests {
    private static final BlockPos AT = new BlockPos(2, 1, 2);
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    private static Player offer(GameTestHelper h, ItemStack s) {
        if (!h.getBlockState(AT).is(Registry.RECLAIMER.get())) h.setBlock(AT, Registry.RECLAIMER.get());
        Player p = h.makeMockPlayer(); p.setItemInHand(InteractionHand.MAIN_HAND, s);
        BlockPos at = h.absolutePos(AT);
        h.getLevel().getBlockState(at).use(h.getLevel(), p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
        return p;
    }
    private static int dropped(GameTestHelper h, Item i) {
        int n = 0;
        for (ItemEntity e : h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(AT)).inflate(4))) if (e.getItem().is(i)) n += e.getItem().getCount();
        return n;
    }
    private static java.util.List<ItemEntity> all(GameTestHelper h) { return h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(AT)).inflate(4)); }

    @InGame(ticks = 120, batch = "reclaimer")
    public static void aPickaxeComesApart(GameTestHelper h) {
        Player p = offer(h, new ItemStack(Items.IRON_PICKAXE));
        is(p.getMainHandItem().isEmpty(), "the pickaxe should go onto the anvil");
        h.runAfterDelay(30, () -> is(dropped(h, Items.IRON_INGOT) == 0, "nothing before the last blow"));
        h.runAfterDelay(100, () -> {
            is(dropped(h, Items.IRON_INGOT) == 2 && dropped(h, Items.STICK) == 1, "three quarters back: " + dropped(h, Items.IRON_INGOT) + " iron, " + dropped(h, Items.STICK) + " sticks");
            is(dropped(h, Items.IRON_PICKAXE) == 0, "the pickaxe itself is gone"); h.succeed();
        });
    }

    @InGame(ticks = 120, batch = "reclaimer2")
    public static void wornGearGivesLess(GameTestHelper h) {
        ItemStack s = new ItemStack(Items.IRON_PICKAXE); s.setDamageValue(s.getMaxDamage() / 2);
        offer(h, s);
        h.runAfterDelay(100, () -> { is(dropped(h, Items.IRON_INGOT) == 1 && dropped(h, Items.STICK) == 0, "half worn: " + dropped(h, Items.IRON_INGOT) + " iron"); h.succeed(); });
    }

    @InGame(ticks = 120, batch = "reclaimer3")
    public static void enchantmentsComeBackAsExperience(GameTestHelper h) {
        ItemStack s = new ItemStack(Items.IRON_SWORD); s.enchant(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS, 3);
        offer(h, s);
        h.runAfterDelay(100, () -> {
            int xp = 0; for (ExperienceOrb o : h.getLevel().getEntitiesOfClass(ExperienceOrb.class, new AABB(h.absolutePos(AT)).inflate(4))) xp += o.getValue();
            is(xp > 0 && dropped(h, Items.IRON_INGOT) == 1, "raw experience and the iron: xp " + xp + ", iron " + dropped(h, Items.IRON_INGOT)); h.succeed();
        });
    }

    @InGame(ticks = 120, batch = "reclaimer4")
    public static void netheriteGivesItsIngotAndTheDiamondGear(GameTestHelper h) {
        offer(h, new ItemStack(Items.NETHERITE_PICKAXE));
        h.runAfterDelay(100, () -> {
            is(dropped(h, Items.NETHERITE_INGOT) == 1 && dropped(h, Items.DIAMOND) == 2 && dropped(h, Items.STICK) == 1,
                    "netherite " + dropped(h, Items.NETHERITE_INGOT) + ", diamonds " + dropped(h, Items.DIAMOND) + ", sticks " + dropped(h, Items.STICK));
            h.succeed();
        });
    }

    @InGame(ticks = 40, batch = "reclaimer5")
    public static void itRefusesWhatItCantTakeApart(GameTestHelper h) {
        Player p = offer(h, new ItemStack(Items.DIRT, 5));
        Player q = offer(h, new ItemStack(Items.ELYTRA));                       // no recipe, no enchantments: nothing to get back
        is(p.getMainHandItem().getCount() == 5 && q.getMainHandItem().is(Items.ELYTRA), "it should hand those back"); h.succeed();
    }

    @InGame(ticks = 140, batch = "reclaimer6")
    public static void wornGearWithGemsWarnsFirst(GameTestHelper h) {
        ItemStack sword = new ItemStack(Items.IRON_SWORD); sword.setDamageValue(sword.getMaxDamage() * 9 / 10);
        ItemStack gem = new ItemStack(Items.EMERALD); gem.getOrCreateTagElement("affix_data").putString("rarity", "apotheosis:rare");
        ListTag gems = new ListTag(); gems.add(gem.save(new CompoundTag()));
        CompoundTag afx = sword.getOrCreateTagElement("affix_data"); afx.put("gems", gems); afx.putString("rarity", "apotheosis:rare");
        Player p = offer(h, sword);
        is(p.getMainHandItem().is(Items.IRON_SWORD), "the first offer should only warn");
        BlockPos at = h.absolutePos(AT);
        h.getLevel().getBlockState(at).use(h.getLevel(), p, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
        is(p.getMainHandItem().isEmpty(), "offering it again goes ahead");
        h.runAfterDelay(110, () -> {
            var back = all(h).stream().filter(e -> e.getItem().is(Items.EMERALD)).findFirst();
            is(back.isPresent(), "the gem should come back");
            String r = back.get().getItem().getTagElement("affix_data").getString("rarity");
            is(r.equals("apotheosis:uncommon"), "a step lower: " + r); h.succeed();
        });
    }
}
