package com.aof.buddies.courier;

import com.aof.buddies.BuddiesMod;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Blow it and Bramble comes running: with a finished quest he'll take it in for you, otherwise he brings what he has. */
public class CourierHornItem extends Item {
    private static final int COOLDOWN = 20 * 60;

    public CourierHornItem() { super(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack st = player.getItemInHand(hand);
        level.playSound(null, player.getX(), player.getY(), player.getZ(), BuddiesMod.COURIER_HORN.get(), SoundSource.PLAYERS, 1.0f, 1.0f);
        player.getCooldowns().addCooldown(this, COOLDOWN);
        if (player instanceof ServerPlayer p) call(p);
        return InteractionResultHolder.sidedSuccess(st, level.isClientSide);
    }

    private static void call(ServerPlayer p) {
        if (p.level() != p.server.overworld()) { p.displayClientMessage(Errands.bramble("(far away, faintly) ...I can't reach you there!"), true); return; }
        if (p.getLastHurtByMob() != null && p.tickCount - p.getLastHurtByMobTimestamp() < 100) {
            p.displayClientMessage(Errands.bramble("Not while something's trying to eat you!"), true); return;
        }
        if (Couriers.onTheWay(p)) { p.displayClientMessage(Errands.bramble("I'm coming, I'm coming!"), true); return; }
        if (QuestRelay.away(p.getUUID())) { p.displayClientMessage(Errands.bramble("Still out on your errand. Back soon!"), true); return; }
        long now = p.server.overworld().getGameTime();
        if (QuestRelay.ready(p)) Errands.queue(p, QuestRelay.pickup(p).due(now));
        else if (!Errands.hasQueued(p)) Errands.queue(p, new Errands.Errand().due(now).say(Errands.bramble("Nothing for you today. Just wanted to say hello!")));
        Errands.sendNext(p, true);
    }

    @Override
    public void appendHoverText(ItemStack s, Level l, List<Component> tips, TooltipFlag f) {
        tips.add(Component.literal("Blow it to call Bramble, the courier.").withStyle(ChatFormatting.GRAY));
        tips.add(Component.literal("He'll run a finished quest back to its villager for you.").withStyle(ChatFormatting.DARK_GRAY));
    }
}
