package com.aof.mysticalbees.compat;

import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.net.ClientCache;
import com.aof.mysticalbees.net.MBNetwork;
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

@WailaPlugin
public class MBJadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration reg) {
        // CropBlock covers Mystical Agriculture's crops too; the server answers only for crops the bees tend.
        reg.registerBlockComponent(Provider.INSTANCE, net.minecraft.world.level.block.CropBlock.class);
        reg.registerBlockComponent(Provider.INSTANCE, net.minecraft.world.level.block.StemBlock.class);
    }

    public enum Provider implements IBlockComponentProvider {
        INSTANCE;
        private static final ResourceLocation UID = new ResourceLocation(MysticalBees.MODID, "pollination");

        @Override
        public ResourceLocation getUid() { return UID; }

        @Override
        public void appendTooltip(ITooltip tip, BlockAccessor acc, IPluginConfig cfg) {
            ClientCache.request(acc.getPosition());
            MBNetwork.Info i = ClientCache.get(acc.getPosition());
            if (i == null) return;
            String mins = Long.toString(minutes(i.thriveLeft()));
            if (i.vanilla()) {
                if (i.thriveLeft() > 0) tip.add(Component.translatable("jade.mysticalbees.vanilla_thriving", mins).withStyle(ChatFormatting.LIGHT_PURPLE));
                return;
            }
            tip.add(i.thriveLeft() > 0
                    ? Component.translatable("jade.mysticalbees.thriving", mins).withStyle(ChatFormatting.LIGHT_PURPLE)
                    : Component.translatable("jade.mysticalbees.healthy").withStyle(ChatFormatting.GRAY));
            if (!i.crossBee().isEmpty()) {
                Component bee = beeName(i.crossBee());
                int have = i.species().equals(i.crossBee()) ? Math.min(i.visits(), i.crossVisits()) : 0;
                tip.add(Component.translatable("jade.mysticalbees.cross", bee, have, i.crossVisits())
                        .withStyle(have >= i.crossVisits() ? ChatFormatting.AQUA : ChatFormatting.GOLD));
            } else if (!i.species().isEmpty()) {
                tip.add(Component.translatable("jade.mysticalbees.pollinated", beeName(i.species())).withStyle(ChatFormatting.YELLOW));
            }
        }
    }

    /** Whole minutes, rounded up, so the last few seconds still read as 1 min. */
    public static long minutes(long ticks) { return (ticks + 1199) / 1200; }

    static Component beeName(String species) {
        ResourceLocation id = new ResourceLocation(species);
        if (id.getNamespace().equals("minecraft")) return Component.translatable("entity.minecraft." + id.getPath());
        String path = id.getPath().endsWith("_bee") ? id.getPath() : id.getPath() + "_bee";
        return Component.translatable("entity.productivebees." + path);
    }
}
