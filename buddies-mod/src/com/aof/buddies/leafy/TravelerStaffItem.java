package com.aof.buddies.leafy;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/** Right-click one of your Leafy Travelers to switch him between Follow, Stay and Organize. */
public class TravelerStaffItem extends Item {
    public TravelerStaffItem(Properties p) { super(p.stacksTo(1)); }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof LeafyTravelerEntity leafy) || !leafy.isTame() || !leafy.isOwnedBy(player)) return InteractionResult.PASS;
        if (player.level().isClientSide) return InteractionResult.SUCCESS;
        LeafyTravelerEntity.Mode next = LeafyTravelerEntity.Mode.values()[(leafy.getMode().ordinal() + 1) % LeafyTravelerEntity.Mode.values().length];
        leafy.setMode(next);
        leafy.playSound(SoundEvents.AZALEA_LEAVES_STEP, 1f, 1.3f);
        player.displayClientMessage(Component.translatable("message.aof_buddies.leafy.mode." + next.name().toLowerCase())
                .withStyle(ChatFormatting.GREEN), true);
        return InteractionResult.SUCCESS;
    }

    /** Sneak-use in the air: open the Storage Ledger. */
    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(net.minecraft.world.level.Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!player.isShiftKeyDown()) return net.minecraft.world.InteractionResultHolder.pass(stack);
        if (player instanceof net.minecraft.server.level.ServerPlayer sp) com.aof.buddies.leafy.ledger.LedgerServer.open(sp);
        return net.minecraft.world.InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** Show a Sorting Crate to your Leafys: use the staff on it, and every tamed Leafy of yours within 32 blocks remembers it. */
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, net.minecraft.world.item.context.UseOnContext c) { return useOn(c); }

    @Override
    public InteractionResult useOn(net.minecraft.world.item.context.UseOnContext c) {
        var level = c.getLevel();
        Player who = c.getPlayer();
        if (!CrateFaces.isCrate(level.getBlockEntity(c.getClickedPos())) || (who != null && who.isShiftKeyDown())) {
            // storage (owner, 13 Dec): sneak-use on a chest marks or unmarks it; use on a block draws a room's box corner.
            // Sneak-use anywhere else is the ledger's.
            if (level.isClientSide) return InteractionResult.SUCCESS;
            var sl = (net.minecraft.server.level.ServerLevel) level;
            if (who != null && who.isShiftKeyDown()) {
                if (StoreroomTool.toggleMark(sl, c.getClickedPos(), who)) return InteractionResult.CONSUME;
                if (who instanceof net.minecraft.server.level.ServerPlayer sp) com.aof.buddies.leafy.ledger.LedgerServer.open(sp);   // not a chest: the ledger
                return InteractionResult.CONSUME;
            }
            StoreroomTool.corner(sl, c.getClickedPos(), who, c.getItemInHand());
            return InteractionResult.CONSUME;
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;
        Player p = c.getPlayer();
        int n = showCrate((net.minecraft.server.level.ServerLevel) level, c.getClickedPos(), p == null ? null : p.getUUID(),
                p == null ? c.getClickedPos() : p.blockPosition(), 32);
        level.playSound(null, c.getClickedPos(), SoundEvents.AZALEA_LEAVES_STEP, net.minecraft.sounds.SoundSource.PLAYERS, 1f, n > 0 ? 1.5f : 0.8f);
        if (p != null) p.displayClientMessage(Component.translatable(n > 0 ? "message.aof_buddies.leafy.shown_crate" : "message.aof_buddies.leafy.no_leafy_near", n)
                .withStyle(n > 0 ? ChatFormatting.GREEN : ChatFormatting.GRAY), true);
        return InteractionResult.CONSUME;
    }

    /** Every tamed Leafy (of {@code owner}, or anyone's when null) within {@code range} of {@code around} remembers the crate. */
    public static int showCrate(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos crate, java.util.UUID owner,
                                net.minecraft.core.BlockPos around, int range) {
        int n = 0;
        for (LeafyTravelerEntity l : level.getEntitiesOfClass(LeafyTravelerEntity.class, new net.minecraft.world.phys.AABB(around).inflate(range))) {
            if (!l.isTame() || (owner != null && !owner.equals(l.getOwnerUUID()))) continue;
            l.rememberCrate(crate); n++;
        }
        return n;
    }

    @Override
    public void appendHoverText(ItemStack s, Level l, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.aof_buddies.traveler_staff").withStyle(ChatFormatting.GRAY));
    }
}
