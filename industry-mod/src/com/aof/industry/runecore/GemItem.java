package com.aof.industry.runecore;

import com.aof.industry.ServerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * A pylon gem (Ch 12, owner 22 Dec: "upgrading the gem on them ... work the same way the AE2 ones do"): it holds up to 63 kinds of
 * item up to a total count by grade, sits on one of the Core's four pylons, and keeps what it holds when taken out, like an AE2
 * storage cell. Upgrading it at the Rune Table carries its contents over.
 */
public class GemItem extends Item {
    public final CoreRules.Grade grade;
    public GemItem(CoreRules.Grade grade, Properties p) { super(p.stacksTo(1)); this.grade = grade; }

    public long capacity() {
        return switch (grade) {
            case ROUGH -> ServerConfig.GEM_ROUGH.get(); case CUT -> ServerConfig.GEM_CUT.get();
            case POLISHED -> ServerConfig.GEM_POLISHED.get(); case RADIANT -> ServerConfig.GEM_RADIANT.get();
        };
    }

    /** Reads the gem's contents; keys are single items (count 1) compared by item and tags. */
    public static CoreRules.Ledger<ItemStack> ledger(ItemStack gem) {
        GemItem g = (GemItem) gem.getItem();
        CoreRules.Ledger<ItemStack> l = new CoreRules.Ledger<>(g.capacity(), CoreRules.KINDS, ItemStack::isSameItemSameTags);
        CompoundTag t = gem.getTag();
        if (t != null) for (Tag x : t.getList("Held", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x; ItemStack key = ItemStack.of(c.getCompound("Item"));
            if (!key.isEmpty()) l.load(key.copyWithCount(1), c.getLong("Count"));
        }
        return l;
    }
    /** Writes the contents back onto the gem (an empty gem carries no tag, so empty gems stack and match recipes). */
    public static void save(ItemStack gem, CoreRules.Ledger<ItemStack> l) {
        if (l.kinds() == 0) { gem.removeTagKey("Held"); if (gem.getTag() != null && gem.getTag().isEmpty()) gem.setTag(null); return; }
        ListTag list = new ListTag();
        for (var e : l.entries()) { CompoundTag c = new CompoundTag(); c.put("Item", e.key().save(new CompoundTag())); c.putLong("Count", e.count()); list.add(c); }
        gem.getOrCreateTag().put("Held", list);
        gem.getOrCreateTag().putLong("Total", l.total());                       // for the tooltip and the glow, without reading the list
        gem.getOrCreateTag().putInt("Kinds", l.kinds());
    }
    public static long total(ItemStack gem) { return gem.hasTag() ? gem.getTag().getLong("Total") : 0; }
    public static int kinds(ItemStack gem) { return gem.hasTag() ? gem.getTag().getInt("Kinds") : 0; }
    /** 0 empty .. 1 full, for the gem's glow on its pylon. */
    public static float fill(ItemStack gem) { return gem.getItem() instanceof GemItem g ? (float) Math.min(1, total(gem) / (double) g.capacity()) : 0; }

    @Override public void appendHoverText(ItemStack s, @Nullable Level level, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.aof_industry.gem.holds", String.format("%,d", total(s)), String.format("%,d", capacity()),
                kinds(s), CoreRules.KINDS).withStyle(ChatFormatting.GRAY));
        tip.add(Component.translatable("item.aof_industry.gem.tip").withStyle(ChatFormatting.DARK_GRAY));
    }
    @Override public boolean isFoil(ItemStack s) { return grade == CoreRules.Grade.RADIANT; }
}
