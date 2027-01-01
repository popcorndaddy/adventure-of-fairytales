package com.aof.industry.gear;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * The Grapple Gun (owner, 29 to 30 Dec): it fires a Grapple Rope (or a Chain Line) from your inventory and hauls you to where the
 * claw bites. Right-click again to let go, and the rope comes back to you; if the line is cut (you put the gun away), it stays where
 * it was hooked. The Voidstone one also pulls mobs and items to you.
 */
public final class GrappleGunItem extends Item {
    public static final EnchantmentCategory GUNS = EnchantmentCategory.create("aof_grapple", i -> i instanceof GrappleGunItem);
    public final boolean voidstone;
    public GrappleGunItem(boolean voidstone, Properties p) { super(p.durability(voidstone ? 2000 : 750)); this.voidstone = voidstone; }
    @Override public int getMaxDamage(ItemStack s) { return !ServerConfig.SPEC.isLoaded() ? super.getMaxDamage(s) : (voidstone ? ServerConfig.VOID_GRAPPLE_SHOTS : ServerConfig.GRAPPLE_SHOTS).get(); }
    @Override public int getEnchantmentValue() { return 14; }
    @Override public boolean canApplyAtEnchantingTable(ItemStack s, Enchantment e) { return e.category == GUNS || e == Enchantments.UNBREAKING || e == Enchantments.MENDING; }
    @Override public boolean isValidRepairItem(ItemStack s, ItemStack with) { return with.is(voidstone ? Registry.VOIDSTONE_SHARD.get() : net.minecraft.world.item.Items.IRON_INGOT); }

    /** How long a line this is, in blocks; 0 for anything else. */
    public static int line(ItemStack s) { return s.is(Registry.GRAPPLE_ROPE.get()) ? ServerConfig.ROPE_REACH.get() : s.is(Registry.CHAIN_LINE.get()) ? ServerConfig.CHAIN_REACH.get() : 0; }
    /** The longest line you carry. */
    public static ItemStack rope(Player p) {
        ItemStack best = ItemStack.EMPTY;
        for (ItemStack s : p.getInventory().items) if (line(s) > line(best)) best = s;
        return line(p.getOffhandItem()) > line(best) ? p.getOffhandItem() : best;
    }
    public static int reach(ItemStack gun, ItemStack rope) { return Math.min(line(rope), ServerConfig.GUN_REACH.get() + 8 * EnchantmentHelper.getItemEnchantmentLevel(Registry.REACH.get(), gun)); }
    /** The claw this player has out, or null. */
    public static GrappleHook out(Player p) {
        for (GrappleHook h : p.level().getEntitiesOfClass(GrappleHook.class, p.getBoundingBox().inflate(128), h -> h.ownerId() == p.getId() && !h.isRemoved())) return h;
        return null;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand hand) {
        ItemStack gun = p.getItemInHand(hand); GrappleHook h = out(p);
        if (h != null) { if (!l.isClientSide) h.release(); return InteractionResultHolder.sidedSuccess(gun, l.isClientSide); }
        ItemStack rope = p.getAbilities().instabuild && GrappleGunItem.rope(p).isEmpty() ? new ItemStack(Registry.CHAIN_LINE.get()) : rope(p);
        if (rope.isEmpty()) { if (l.isClientSide) p.displayClientMessage(Component.translatable("item.aof_industry.grapple_gun.no_rope"), true); return InteractionResultHolder.fail(gun); }
        if (!l.isClientSide) {
            int far = reach(gun, rope); ItemStack one = rope.copyWithCount(1); if (!p.getAbilities().instabuild) rope.shrink(1);
            l.addFreshEntity(new GrappleHook(p, hand, p.getAbilities().instabuild ? ItemStack.EMPTY : one, one.is(Registry.CHAIN_LINE.get()), voidstone, far, EnchantmentHelper.getItemEnchantmentLevel(Registry.SWIFT_REEL.get(), gun)));
            l.playSound(null, p.blockPosition(), SoundEvents.CROSSBOW_SHOOT, SoundSource.PLAYERS, 0.9f, 0.8f);
            l.playSound(null, p.blockPosition(), SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 0.5f, 1.4f);
            gun.hurtAndBreak(1, p, x -> x.broadcastBreakEvent(hand)); p.awardStat(Stats.ITEM_USED.get(this));
        }
        p.getCooldowns().addCooldown(this, 6);
        return InteractionResultHolder.sidedSuccess(gun, l.isClientSide);
    }
    @Override public void appendHoverText(ItemStack s, Level l, List<Component> tip, TooltipFlag f) {
        tip.add(Component.translatable("item.aof_industry.grapple_gun.tip").withStyle(ChatFormatting.GRAY));
        if (voidstone) tip.add(Component.translatable("item.aof_industry.grapple_gun.void").withStyle(ChatFormatting.DARK_AQUA));
    }

    /** Reach (I to III): 8 blocks further a level, up to the rope's own length. */
    public static final class Reach extends Enchantment {
        public Reach() { super(Rarity.UNCOMMON, GUNS, new net.minecraft.world.entity.EquipmentSlot[]{net.minecraft.world.entity.EquipmentSlot.MAINHAND}); }
        @Override public int getMaxLevel() { return 3; }
        @Override public int getMinCost(int n) { return 5 + 9 * (n - 1); }
        @Override public int getMaxCost(int n) { return getMinCost(n) + 20; }
    }
    /** Swift Reel (I and II): hauls a quarter faster a level. */
    public static final class SwiftReel extends Enchantment {
        public SwiftReel() { super(Rarity.RARE, GUNS, new net.minecraft.world.entity.EquipmentSlot[]{net.minecraft.world.entity.EquipmentSlot.MAINHAND}); }
        @Override public int getMaxLevel() { return 2; }
        @Override public int getMinCost(int n) { return 12 + 12 * (n - 1); }
        @Override public int getMaxCost(int n) { return getMinCost(n) + 25; }
    }
}
