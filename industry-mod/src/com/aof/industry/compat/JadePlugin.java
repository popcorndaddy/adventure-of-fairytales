package com.aof.industry.compat;

import com.aof.industry.crate.SortingCrateBlock;
import com.aof.industry.crate.SortingCrateBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/** Jade (only loaded when Jade is): "Channel: Red / Blue" on a tuned Moonsilver crate. */
@WailaPlugin
public final class JadePlugin implements IWailaPlugin {
    @Override public void registerClient(IWailaClientRegistration r) { r.registerBlockComponent(Channel.INSTANCE, SortingCrateBlock.class); }

    enum Channel implements IBlockComponentProvider {
        INSTANCE;
        @Override public void appendTooltip(ITooltip t, BlockAccessor a, IPluginConfig c) {
            if (a.getBlockEntity() instanceof SortingCrateBlockEntity crate && crate.channel() != null)
                t.add(Component.translatable("tooltip.aof_industry.crate.channel",
                        Component.translatable("color.minecraft." + crate.channel().a().getName()),
                        Component.translatable("color.minecraft." + crate.channel().b().getName())).withStyle(ChatFormatting.AQUA));
        }
        @Override public ResourceLocation getUid() { return new ResourceLocation("aof_industry", "crate_channel"); }
    }
}
