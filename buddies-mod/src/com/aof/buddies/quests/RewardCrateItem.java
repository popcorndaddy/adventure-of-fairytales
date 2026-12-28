package com.aof.buddies.quests;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Quest reward crates in four tiers. Use one to open it: it rolls its loot table (data/aof_buddies/loot_tables/crates/
 * <tier>.json, edit freely in a datapack) and hands you what's inside, with a sound that grows with the tier.
 */
public class RewardCrateItem extends Item {
    public enum Tier {
        COMMON("common", Rarity.COMMON, ChatFormatting.GRAY), RARE("rare", Rarity.UNCOMMON, ChatFormatting.AQUA),
        EPIC("epic", Rarity.RARE, ChatFormatting.LIGHT_PURPLE), LEGENDARY("legendary", Rarity.EPIC, ChatFormatting.GOLD);
        public final String id; final Rarity rarity; final ChatFormatting colour;
        Tier(String id, Rarity r, ChatFormatting c) { this.id = id; this.rarity = r; this.colour = c; }
    }

    final Tier tier;

    public RewardCrateItem(Tier tier) {
        super(new Item.Properties().stacksTo(16).rarity(tier.rarity));
        this.tier = tier;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel sl) || !(player instanceof ServerPlayer sp)) return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        var table = sl.getServer().getLootData().getLootTable(new ResourceLocation("aof_buddies", "crates/" + tier.id));
        LootParams params = new LootParams.Builder(sl).withParameter(LootContextParams.ORIGIN, player.position())
                .withParameter(LootContextParams.THIS_ENTITY, player).withLuck(player.getLuck()).create(LootContextParamSets.GIFT);
        List<ItemStack> loot = table.getRandomItems(params);
        if (!player.getAbilities().instabuild) stack.shrink(1);
        for (ItemStack it : loot) if (!player.getInventory().add(it)) player.drop(it, false);
        // the moment of opening: a lid sound, then more for better crates
        sl.playSound(null, player.blockPosition(), SoundEvents.CHEST_OPEN, SoundSource.PLAYERS, 0.8f, 1.1f);
        sl.playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.6f, 0.9f);
        if (tier.ordinal() >= 1) sl.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1f, 1.2f);
        if (tier.ordinal() >= 3) sl.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.8f, 1.0f);
        var pt = tier.ordinal() >= 3 ? ParticleTypes.TOTEM_OF_UNDYING : tier.ordinal() >= 2 ? ParticleTypes.WITCH : ParticleTypes.HAPPY_VILLAGER;
        sl.sendParticles(pt, player.getX(), player.getY() + 1.2, player.getZ(), 10 + tier.ordinal() * 10, 0.4, 0.4, 0.4, 0.1);
        sp.displayClientMessage(Component.literal("Opened: " + loot.stream().map(i -> i.getCount() + "x " + i.getHoverName().getString())
                .reduce((a, b) -> a + ", " + b).orElse("nothing")).withStyle(tier.colour), true);
        player.getCooldowns().addCooldown(this, 10);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Use to open.").withStyle(ChatFormatting.GRAY));
    }
}
