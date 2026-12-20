package com.aof.industry.belt;

import com.aof.industry.ServerConfig;
import com.aof.industry.belt.Belts.End;
import com.aof.industry.machine.MachineBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * The Drive Belt (owner, 20 Dec). Right-click a machine, Water Wheel or Belt Post and the belt pulls out after you
 * (client/BeltPreview), one belt a block, until you right-click what it should run to, or you run out. Sneak-right-click
 * to let go.
 */
public class DriveBeltItem extends Item {
    private static final String END = "BeltEnd", FACE = "BeltFace", DIM = "BeltWorld";
    public DriveBeltItem(Properties p) { super(p); }

    /** Where the belt in this hand starts, or null when it isn't tied to anything. */
    public static End first(ItemStack s, Level level) {
        CompoundTag t = s.getTag();
        if (t == null || !t.contains(END) || !t.getString(DIM).equals(level.dimension().location().toString())) return null;
        return new End(BlockPos.of(t.getLong(END)), Direction.from3DDataValue(t.getByte(FACE)));
    }
    private static void forget(ItemStack s) { s.removeTagKey(END); s.removeTagKey(FACE); s.removeTagKey(DIM); }

    /** Belts this player can use: all of them in their inventory, or no limit in creative. */
    public static int has(Player p) {
        if (p.getAbilities().instabuild) return Integer.MAX_VALUE;
        int n = 0;
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (p.getInventory().getItem(i).getItem() instanceof DriveBeltItem) n += p.getInventory().getItem(i).getCount();
        return n;
    }
    private static void use(Player p, int n) {
        if (p.getAbilities().instabuild) return;
        for (int i = 0; i < p.getInventory().getContainerSize() && n > 0; i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (s.getItem() instanceof DriveBeltItem) { int k = Math.min(n, s.getCount()); s.shrink(k); n -= k; }
        }
    }
    public static Component message(String key) { return Component.translatable("message.aof_industry.belt." + key, ServerConfig.BELT_LENGTH.get()).withStyle(ChatFormatting.RED); }
    public static Component noMore(int has, int need) { return Component.translatable("message.aof_industry.belt.no_more", has, need).withStyle(ChatFormatting.RED); }

    /** Before the block's own right-click, so a machine's screen doesn't open. */
    @Override public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
        Level level = ctx.getLevel(); BlockPos pos = ctx.getClickedPos(); Player p = ctx.getPlayer();
        if (p == null || p.isShiftKeyDown()) return InteractionResult.PASS;
        if (!Belts.canTie(level, pos)) {                          // owner, 20 Dec: a machine's screen opened instead
            var be = level.getBlockEntity(pos);
            if (!(be instanceof MachineBlockEntity) && !(be instanceof com.aof.industry.engine.EmberEngineBlockEntity)) return InteractionResult.PASS;
            if (!level.isClientSide) p.displayClientMessage(message(be instanceof com.aof.industry.engine.EmberEngineBlockEntity ? "engine" : "not_turned"), true);
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (level.isClientSide) return InteractionResult.SUCCESS;
        End a = first(stack, level), b = new End(pos, ctx.getClickedFace());
        if (a == null || !Belts.canTie(level, a.pos())) {
            if (!Belts.grips(level, b)) { p.displayClientMessage(message("no_grip"), true); return InteractionResult.CONSUME; }
            CompoundTag t = stack.getOrCreateTag();
            t.putLong(END, pos.asLong()); t.putByte(FACE, (byte) b.face().get3DDataValue()); t.putString(DIM, level.dimension().location().toString());
            level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.BLOCKS, 0.6f, 1.2f);
            return InteractionResult.CONSUME;
        }
        String why = Belts.problem(level, a, b);
        int need = Belts.cost(Belts.path(level, a, b).length()), has = has(p);
        if (why != null || has < need) {
            p.displayClientMessage(why != null ? message(why) : noMore(has, need), true);
            return InteractionResult.CONSUME;
        }
        Belts.tie(level, a, b, p.getAbilities().instabuild ? 0 : need);
        forget(stack); use(p, need);
        level.playSound(null, pos, SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.BLOCKS, 1f, 0.8f);
        for (End e : new End[]{a, b})
            if (level.getBlockEntity(e.pos()) instanceof MachineBlockEntity m && !m.face(e.face()).in()) p.displayClientMessage(message("closed_face"), true);
        return InteractionResult.CONSUME;
    }

    @Override public InteractionResult useOn(UseOnContext c) { return c.getPlayer() != null && let(c.getLevel(), c.getPlayer(), c.getItemInHand()) ? InteractionResult.sidedSuccess(c.getLevel().isClientSide) : InteractionResult.PASS; }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand hand) {
        ItemStack s = p.getItemInHand(hand);
        return let(level, p, s) ? InteractionResultHolder.sidedSuccess(s, level.isClientSide) : InteractionResultHolder.pass(s);
    }
    private static boolean let(Level level, Player p, ItemStack s) { if (!p.isShiftKeyDown() || first(s, level) == null) return false; forget(s); return true; }

    @Override public boolean isFoil(ItemStack s) { return false; }
    @Override public void appendHoverText(ItemStack s, Level l, List<Component> tip, TooltipFlag f) {
        tip.add(Component.translatable("tooltip.aof_industry.drive_belt").withStyle(ChatFormatting.GRAY));
    }
}
