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

/** Jade (only loaded when Jade is): "Channel: Red / Blue" on a tuned Moonsilver crate, and the fuel reading on machines. */
@WailaPlugin
public final class JadePlugin implements IWailaPlugin {
    @Override public void register(snownee.jade.api.IWailaCommonRegistration r) {
        r.registerBlockDataProvider(Power.INSTANCE, com.aof.industry.machine.MachineBlockEntity.class);
        r.registerBlockDataProvider(Power.INSTANCE, com.aof.industry.engine.EmberEngineBlockEntity.class);
    }
    @Override public void registerClient(IWailaClientRegistration r) {
        r.registerBlockComponent(Channel.INSTANCE, SortingCrateBlock.class);
        r.registerBlockComponent(Filters.INSTANCE, com.aof.industry.conveyor.ConveyorBlock.class);
        r.registerBlockComponent(Filters.INSTANCE, com.aof.industry.pipe.ItemPipeBlock.class);
        r.registerBlockComponent(Filters.INSTANCE, com.aof.industry.arm.TransferArmBlock.class);
        r.registerBlockComponent(Power.INSTANCE, com.aof.industry.machine.MachineBlock.class);
        r.registerBlockComponent(Power.INSTANCE, com.aof.industry.engine.EmberEngineBlock.class);
    }

    /** Fuel left, what it's burning and what each item takes. A press has no fuel of its own, so it says what an engine would use. */
    enum Power implements IBlockComponentProvider, snownee.jade.api.IServerDataProvider<BlockAccessor> {
        INSTANCE;
        @Override public void appendServerData(net.minecraft.nbt.CompoundTag t, BlockAccessor a) {
            if (a.getBlockEntity() instanceof com.aof.industry.power.PowerReading.Source s) t.putIntArray("AofPower", s.power().pack());
            if (a.getBlockEntity() instanceof com.aof.industry.machine.MechanicalPressBlockEntity m) t.putDouble("AofEngine", m.ticksEach(com.aof.industry.ServerConfig.ENGINE_SPEED.get()));
        }
        @Override public void appendTooltip(ITooltip t, BlockAccessor a, IPluginConfig c) {
            var d = a.getServerData();
            if (!d.contains("AofPower")) return;
            int[] v = d.getIntArray("AofPower"); if (v.length != com.aof.industry.power.PowerReading.SIZE) return;
            var data = new net.minecraft.world.inventory.SimpleContainerData(v.length); for (int i = 0; i < v.length; i++) data.set(i, v[i]);
            var p = com.aof.industry.power.PowerReading.read(data);
            t.add(Component.translatable(p.state().key()).withStyle(p.state() == com.aof.industry.power.PowerReading.State.EMPTY && !d.contains("AofEngine") ? ChatFormatting.RED : ChatFormatting.GOLD));
            if (d.contains("AofEngine")) {
                if (d.getDouble("AofEngine") > 0) t.add(Component.translatable("tooltip.aof_industry.power.engine", com.aof.industry.power.PowerReading.number(d.getDouble("AofEngine"))));
                return;
            }
            t.add(Component.translatable("tooltip.aof_industry.power.left", com.aof.industry.power.PowerReading.number(p.left()), com.aof.industry.power.PowerReading.number(p.perSecond())));
            if (p.each() > 0) t.add(Component.translatable("tooltip.aof_industry.power.each", com.aof.industry.power.PowerReading.number(p.each()), p.makes()));
        }
        @Override public ResourceLocation getUid() { return new ResourceLocation("aof_industry", "power"); }
    }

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

    /** The items set on a clipped-on Item Filter, all of them (the plate shows three at a time). */
    enum Filters implements IBlockComponentProvider {
        INSTANCE;
        @Override public void appendTooltip(ITooltip t, BlockAccessor a, IPluginConfig c) {
            com.aof.industry.filter.ItemFilter f = null;
            if (a.getBlockEntity() instanceof com.aof.industry.conveyor.ConveyorBlockEntity b) f = b.filter();
            else if (a.getBlockEntity() instanceof com.aof.industry.arm.TransferArmBlockEntity arm) f = arm.filter();
            else if (a.getBlockEntity() instanceof com.aof.industry.pipe.ItemPipeBlockEntity p) {
                var d = com.aof.industry.pipe.ItemPipeBlock.nearestEnd(a.getBlockState(), a.getPosition(), a.getHitResult().getLocation());
                if (d != null) f = p.filter(d);
            }
            if (f == null) return;
            if (f.isEmpty()) { t.add(Component.translatable("tooltip.aof_industry.filter.empty").withStyle(ChatFormatting.GRAY)); return; }
            t.add(Component.translatable("tooltip.aof_industry.filter.allows").withStyle(ChatFormatting.GOLD));
            for (var i : f.items()) t.add(Component.literal(" ").append(new net.minecraft.world.item.ItemStack(i).getHoverName()).withStyle(ChatFormatting.GRAY));
        }
        @Override public ResourceLocation getUid() { return new ResourceLocation("aof_industry", "item_filter"); }
    }
}
