package com.aof.mysticalbees.altar;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/**
 * Turning altars into Hive Altars, played out by HiveAltarForming, and the Awakened Hive Altar's two routes (owner, 27 Dec:
 * "Yes, build it"). Both routes cost the same in total:
 * <ul>
 *   <li>From a Hive Altar: right-click it holding a Sempiternal Sanctum Essence, with the ingredients of Mystical
 *       Agriculture's own Awakening Altar recipe on the pedestals (read from the recipe manager, so it follows any change).</li>
 *   <li>From Mystical Agriculture's Awakening Altar: right-click it with a Hive Altar Core, a Sanctum Essence on the altar,
 *       and the Hive offering (HiveAltarCoreItem.offering) round the ring.</li>
 * </ul>
 */
public final class AwakenedUpgrade {
    private AwakenedUpgrade() {}

    public static final TagKey<net.minecraft.world.item.Item> SANCTUM_ESSENCE =
            TagKey.create(net.minecraft.core.registries.Registries.ITEM, new ResourceLocation("mysticalbees", "sanctum_essence"));

    static BlockPos at(BlockPos altar, int i) { return altar.offset(HiveAltarForming.RING[i][0], 0, HiveAltarForming.RING[i][1]); }
    static String id(Block b) { var k = ForgeRegistries.BLOCKS.getKey(b); return k == null ? "" : k.toString(); }

    /** Swaps the altar and its 8 pedestals for the new blocks and starts the upgrade. {@code left} is what stays on each
     *  pedestal, {@code offering} the one item of each that dissolves; refunds are what breaking each gives back. */
    static void begin(Level level, BlockPos pos, Block altar, Block pedestal, ItemStack centre, ItemStack done,
                      ItemStack[] left, ItemStack[] offering, List<ItemStack> altarRefund, List<List<ItemStack>> pedRefund) {
        String altarFrom = id(level.getBlockState(pos).getBlock());
        String[] from = new String[8];
        for (int i = 0; i < 8; i++) from[i] = id(level.getBlockState(at(pos, i)).getBlock());
        long start = level.getGameTime();
        HiveAltarCoreItem.SWAPPING = true;
        try {   // the new blocks from now on, drawn by their renderer as the old ones until each reshapes
            level.setBlock(pos, altar.defaultBlockState().setValue(HiveAltarBlock.FORMING, true), 3);
            for (int i = 0; i < 8; i++) level.setBlock(at(pos, i), pedestal.defaultBlockState().setValue(HivePedestalBlock.FORMING, true), 3);
        } finally {
            HiveAltarCoreItem.SWAPPING = false;
        }
        if (level.getBlockEntity(pos) instanceof HiveAltarBlockEntity be) {
            be.upgraded = true; be.refund.clear(); be.refund.addAll(altarRefund); be.formingFrom = altarFrom;
            be.setStack(centre); be.setOutput(done); be.beginForming(start);
        }
        for (int i = 0; i < 8; i++)
            if (level.getBlockEntity(at(pos, i)) instanceof HivePedestalBlockEntity pe) {
                pe.upgraded = true; pe.refund.clear(); pe.refund.addAll(pedRefund.get(i)); pe.formingFrom = from[i];
                pe.setStack(left[i]);
                pe.beginForming(start, i, offering[i]);
            }
        level.playSound(null, pos, SoundEvents.BEEHIVE_ENTER, SoundSource.BLOCKS, 1.0f, 1.2f);
    }

    /** Mystical Agriculture's Awakening Altar recipe's ingredients, the empty slots left out (null if it can't be found). */
    static List<Ingredient> awakeningRecipe(Level level) {
        for (Recipe<?> r : level.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
            var out = r.getResultItem(level.registryAccess());
            var k = ForgeRegistries.ITEMS.getKey(out.getItem());
            if (k != null && k.toString().equals("mysticalagriculture:awakening_altar")) {
                List<Ingredient> l = new ArrayList<>();
                for (Ingredient i : r.getIngredients()) if (!i.isEmpty()) l.add(i);
                return l;
            }
        }
        return null;
    }

    /** Which pedestal answers each ingredient, every ingredient once (a small matching, tried in order with backtracking). */
    static int[] match(List<Ingredient> need, ItemStack[] on) {
        int[] who = new int[need.size()];
        boolean[] used = new boolean[on.length];
        return assign(need, on, 0, who, used) ? who : null;
    }
    private static boolean assign(List<Ingredient> need, ItemStack[] on, int k, int[] who, boolean[] used) {
        if (k == need.size()) return true;
        for (int i = 0; i < on.length; i++)
            if (!used[i] && !on[i].isEmpty() && need.get(k).test(on[i])) {
                used[i] = true; who[k] = i;
                if (assign(need, on, k + 1, who, used)) return true;
                used[i] = false;
            }
        return false;
    }

    /** Route 1: a finished Hive Altar, a Sanctum Essence in hand, the Awakening Altar's ingredients on the pedestals. */
    static boolean tryFromHiveAltar(Level level, BlockPos pos, Player p, ItemStack held) {
        if (!held.is(SANCTUM_ESSENCE) || !(level.getBlockEntity(pos) instanceof HiveAltarBlockEntity altar) || altar.formingStart >= 0) return false;
        HivePedestalBlockEntity[] peds = new HivePedestalBlockEntity[8];
        for (int i = 0; i < 8; i++) {
            if (!(level.getBlockEntity(at(pos, i)) instanceof HivePedestalBlockEntity pe) || pe.formingStart >= 0) { say(p, "awakening_needs_pedestals"); return true; }
            peds[i] = pe;
        }
        List<Ingredient> need = awakeningRecipe(level);
        if (need == null || need.size() > 8) { say(p, "awakening_recipe_missing"); return true; }
        ItemStack[] on = new ItemStack[8];
        for (int i = 0; i < 8; i++) on[i] = peds[i].stack();
        int[] who = match(need, on);
        if (who == null) { say(p, "awakening_needs_offering"); return true; }
        ItemStack[] left = new ItemStack[8], offering = new ItemStack[8];
        for (int i = 0; i < 8; i++) { left[i] = on[i].copy(); offering[i] = ItemStack.EMPTY; }
        for (int i : who) { offering[i] = on[i].copyWithCount(1); left[i].shrink(1); }
        List<ItemStack> altarRefund = new ArrayList<>(altar.refund);
        List<List<ItemStack>> pedRefund = new ArrayList<>();
        for (int i = 0; i < 8; i++) pedRefund.add(new ArrayList<>(peds[i].refund));
        if (!p.getAbilities().instabuild) held.shrink(1);
        begin(level, pos, HiveAltar.AWAKENED_ALTAR.get(), HiveAltar.AWAKENED_PEDESTAL.get(), altar.stack().copy(), altar.output().copy(), left, offering, altarRefund, pedRefund);
        return true;
    }

    static void say(Player p, String what) { if (p != null) p.displayClientMessage(Component.translatable("message.mysticalbees." + what), true); }

    static boolean isMa(BlockState s, String path) { Block b = HiveAltar.maBlock(path); return b != null && s.is(b); }
}
