package com.aof.industry.rune;

import com.aof.industry.Registry;
import com.aof.industry.machine.MachineBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Helpers for the sigils: their items, and paying Resonance for what they do. */
public final class Sigils {
    private Sigils() {}

    public static Item item(SigilType t) {
        return switch (t) {
            case KINDLING -> Registry.KINDLING_SIGIL.get(); case WISDOM -> Registry.WISDOM_SIGIL.get(); case GATHERING -> Registry.GATHERING_SIGIL.get();
            case PLENTY -> Registry.PLENTY_SIGIL.get(); case MENDING -> Registry.MENDING_SIGIL.get();
        };
    }

    /** Pay Resonance from the Cells within Kindling's reach of pos, or, in a Rune Core's range, from the Cells by the Core; false (and
     *  nothing taken) when there isn't enough. */
    public static boolean pay(Level level, BlockPos pos, long cost) {
        if (com.aof.industry.resonance.CellBlockEntity.draw(level, pos, com.aof.industry.ServerConfig.KINDLING_REACH.get(), cost, true) >= cost) return true;
        var core = com.aof.industry.runecore.RuneCoreBlockEntity.covering(level, pos);
        return core != null && com.aof.industry.resonance.CellBlockEntity.draw(level, core.getBlockPos(), com.aof.industry.ServerConfig.CORE_RANGE.get(), cost, true) >= cost;
    }
    /** The Plenty Sigil's roll: true when this result should come out one larger (and its Resonance is paid). */
    public static boolean plenty(Level level, BlockPos pos) {
        return level.random.nextDouble() < com.aof.industry.ServerConfig.PLENTY_CHANCE.get() && pay(level, pos, com.aof.industry.ServerConfig.PLENTY_COST.get());
    }

    public static boolean isSigil(ItemStack s) { return s.getItem() instanceof SigilItem; }
}
