package com.aof.industry.discovery;

import com.aof.industry.Registry;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

/** A rolled-up drawing with a rare press shape folded inside: one you aren't carrying yet, if there is one. */
public class LostBlueprintItem extends Item {
    public LostBlueprintItem(Properties p) { super(p); }
    @Override public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand h) {
        ItemStack s = p.getItemInHand(h);
        if (!l.isClientSide) {
            List<RegistryObject<Item>> all = List.of(Registry.CLOCKWORK_SHAPE, Registry.CHAIN_SHAPE, Registry.LENS_SHAPE), not = new ArrayList<>(); for (var i : all) if (p.getInventory().countItem(i.get()) == 0) not.add(i); if (not.isEmpty()) not.addAll(all);
            ItemStack got = new ItemStack(not.get(l.random.nextInt(not.size())).get()); if (!p.getAbilities().instabuild) s.shrink(1); l.playSound(null, p.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1, .8f);
            p.displayClientMessage(Component.translatable("item.aof_industry.lost_blueprint.found", got.getHoverName()), true); if (s.isEmpty()) return InteractionResultHolder.success(got); net.minecraftforge.items.ItemHandlerHelper.giveItemToPlayer(p, got);
        }
        return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }
}
