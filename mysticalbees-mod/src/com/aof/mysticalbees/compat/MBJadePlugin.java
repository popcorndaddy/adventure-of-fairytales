package com.aof.mysticalbees.compat;

import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.net.ClientCache;
import com.aof.mysticalbees.net.MBNetwork;
import com.blakebr0.mysticalagriculture.block.MysticalCropBlock;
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
        reg.registerBlockComponent(Provider.INSTANCE, MysticalCropBlock.class);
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

    static Component beeName(String species) {
        ResourceLocation id = new ResourceLocation(species);
        if (id.getNamespace().equals("minecraft")) return Component.translatable("entity.minecraft." + id.getPath());
        String path = id.getPath().endsWith("_bee") ? id.getPath() : id.getPath() + "_bee";
        return Component.translatable("entity.productivebees." + path);
    }
}
