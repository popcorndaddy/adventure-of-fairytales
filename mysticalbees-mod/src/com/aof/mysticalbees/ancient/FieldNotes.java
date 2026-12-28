package com.aof.mysticalbees.ancient;

import com.aof.mysticalbees.MysticalBees;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.village.WandererTradesEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

/**
 * Field Notes (phase 6, owner 23 Dec: "keep the field notes open"): pages from an old beekeeper's notebook, found in
 * structure chests (NotesLoot) and now and then sold by the wandering trader. Reading one adds the next note the
 * player hasn't read to the Field Guide's Beekeeper's Notes entry (each note is a page there, shown once its
 * advancement is earned). Nothing in the Field Guide is hidden by them; they are lore and small tips.
 */
public class FieldNotes extends Item {
    /** The notes in the order they are found; each is a page of the Field Guide's Beekeeper's Notes entry. */
    public static final List<String> NOTES = List.of("lightning", "lava", "cold", "amber", "clouds", "full_moon", "quiet",
            "steam", "wrapped",
            // batch 8: hints at four of the rare look-alikes
            "pumpkin_rider", "green_knight", "keening", "crowned");

    public FieldNotes(Properties p) {
        super(p);
    }

    public static ResourceLocation advancement(String note) {
        return new ResourceLocation(MysticalBees.MODID, "notes/" + note);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer sp)) return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        for (String note : NOTES) {
            Advancement adv = sp.server.getAdvancements().getAdvancement(advancement(note));
            if (adv == null || sp.getAdvancements().getOrStartProgress(adv).isDone()) continue;
            sp.getAdvancements().award(adv, "read");
            sp.displayClientMessage(Component.translatable("message.mysticalbees.field_notes.read",
                    Component.translatable("note.mysticalbees." + note)).withStyle(ChatFormatting.GOLD), false);
            level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 1.0F);
            if (!player.getAbilities().instabuild) stack.shrink(1);
            return InteractionResultHolder.consume(stack);
        }
        sp.displayClientMessage(Component.translatable("message.mysticalbees.field_notes.all").withStyle(ChatFormatting.GRAY), true);
        return InteractionResultHolder.fail(stack);
    }

    /** The wandering trader now and then has a page for sale: 3 emeralds, up to 2 a visit. */
    @SubscribeEvent
    public static void wanderer(WandererTradesEvent e) {
        e.getRareTrades().add((VillagerTrades.ItemListing) (trader, random) ->
                new MerchantOffer(new ItemStack(Items.EMERALD, 3), new ItemStack(Ancient.NOTES.get()), 2, 5, 0.05F));
    }
}
