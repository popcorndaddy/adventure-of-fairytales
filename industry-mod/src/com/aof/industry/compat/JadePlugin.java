package com.aof.industry.compat;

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

/** Jade (only loaded when Jade is): the fuel reading on machines, and the filters on pipes and chests. */
@WailaPlugin
public final class JadePlugin implements IWailaPlugin {
    @Override public void register(snownee.jade.api.IWailaCommonRegistration r) {
        r.registerBlockDataProvider(Power.INSTANCE, com.aof.industry.machine.MachineBlockEntity.class);
        r.registerBlockDataProvider(Power.INSTANCE, com.aof.industry.engine.EmberEngineBlockEntity.class);
        r.registerBlockDataProvider(Tanks.INSTANCE, com.aof.industry.tank.TankBlockEntity.class);
        r.registerBlockDataProvider(Quarry.INSTANCE, com.aof.industry.quarry.QuarryControllerBlockEntity.class);
        r.registerBlockDataProvider(CoreFill.INSTANCE, com.aof.industry.runecore.CorePylonBlockEntity.class);
        r.registerBlockDataProvider(CoreFill.INSTANCE, com.aof.industry.runecore.RuneCoreBlockEntity.class);
    }
    @Override public void registerClient(IWailaClientRegistration r) {
        r.registerEntityComponent(ChestFilters.INSTANCE, com.aof.industry.filter.ChestFilter.class);
        r.registerBlockComponent(Filters.INSTANCE, com.aof.industry.pipe.ItemPipeBlock.class);
        r.registerBlockComponent(Power.INSTANCE, com.aof.industry.machine.MachineBlock.class);
        r.registerBlockComponent(Power.INSTANCE, com.aof.industry.engine.EmberEngineBlock.class);
        r.registerBlockComponent(Tanks.INSTANCE, com.aof.industry.tank.TankBlock.class);
        r.registerBlockComponent(Quarry.INSTANCE, com.aof.industry.quarry.QuarryControllerBlock.class);
        r.registerBlockComponent(CoreFill.INSTANCE, com.aof.industry.runecore.CorePylonBlock.class);
        r.registerBlockComponent(CoreFill.INSTANCE, com.aof.industry.runecore.RuneCoreBlock.class);
        // owner, 25 Dec: Jade shows a Drive Belt when you look at it, not the block behind it. A belt isn't a block, so the aim is
        // checked here (the same test as hitting a belt) and Jade is shown the belt's wheel or post dressed as the belt
        r.addRayTraceCallback((hit, accessor, original) -> com.aof.industry.client.JadeBeltAim.aim(r, accessor));   // client classes live there, so a server can load this plugin
        r.registerBlockComponent(Belt.INSTANCE, com.aof.industry.belt.BeltPostBlock.class);
        r.registerBlockComponent(Belt.INSTANCE, com.aof.industry.wheel.WaterWheelBlock.class);
    }

    /** A tank (Ch 14): Jade lists the liquid and amount itself; this adds the levels of experience it holds, its Wisdom Sigil, and how
     *  much Resonance its Resonance comes to. */
    enum Tanks implements IBlockComponentProvider, snownee.jade.api.IServerDataProvider<BlockAccessor> {
        INSTANCE;
        @Override public void appendServerData(net.minecraft.nbt.CompoundTag t, BlockAccessor a) {
            if (!(a.getBlockEntity() instanceof com.aof.industry.tank.TankBlockEntity tank)) return;
            t.putInt("AofXp", tank.experience()); t.putBoolean("AofWisdom", tank.wisdom());
            if (tank.tank().getFluid().getFluid().isSame(com.aof.industry.resonance.ResonanceFluid.STILL_FLUID.get()))
                t.putLong("AofResonance", (long) tank.tank().getFluidAmount() * com.aof.industry.resonance.ResonanceStore.PER_MB);
        }
        @Override public void appendTooltip(ITooltip t, BlockAccessor a, IPluginConfig c) {
            var d = a.getServerData();
            if (d.getInt("AofXp") > 0) t.add(Component.translatable("tooltip.aof_industry.tank.jade_levels",
                    com.aof.industry.tank.TankRules.levelsIn(d.getInt("AofXp")), String.format("%,d", d.getInt("AofXp"))).withStyle(ChatFormatting.GREEN));
            if (d.getBoolean("AofWisdom")) t.add(Component.translatable("tooltip.aof_industry.tank.wisdom").withStyle(ChatFormatting.DARK_GREEN));
            // Jade lists the liquid and its mB itself; for Resonance it also says how much Resonance that is (25 to the mB)
            if (d.contains("AofResonance")) t.add(Component.translatable("tooltip.aof_industry.tank.resonance", String.format("%,d", d.getLong("AofResonance"))).withStyle(ChatFormatting.AQUA));
        }
        @Override public ResourceLocation getUid() { return new ResourceLocation("aof_industry", "tank"); }
    }
    /** A Core Pylon or the Rune Core (owner, 25 Dec): how full the Core's storage is, and the room this pylon's gem adds. */
    enum CoreFill implements IBlockComponentProvider, snownee.jade.api.IServerDataProvider<BlockAccessor> {
        INSTANCE;
        @Override public void appendServerData(net.minecraft.nbt.CompoundTag t, BlockAccessor a) {
            com.aof.industry.runecore.RuneCoreBlockEntity core = null;
            if (a.getBlockEntity() instanceof com.aof.industry.runecore.RuneCoreBlockEntity c) core = c;
            if (a.getBlockEntity() instanceof com.aof.industry.runecore.CorePylonBlockEntity p) {
                if (p.gem().getItem() instanceof com.aof.industry.runecore.GemItem g) t.putLong("AofGemRoom", g.capacity());
                if (p.core() != null && a.getLevel().getBlockEntity(p.core()) instanceof com.aof.industry.runecore.RuneCoreBlockEntity c) core = c;
            }
            if (core == null || !core.awake()) return;
            var l = core.ledger();
            t.putLong("AofHeld", l.total()); t.putLong("AofRoom", l.capacity()); t.putInt("AofKinds", l.kinds()); t.putInt("AofMaxKinds", l.maxKinds());
        }
        @Override public void appendTooltip(ITooltip t, BlockAccessor a, IPluginConfig c) {
            var d = a.getServerData();
            if (d.contains("AofRoom")) {
                long held = d.getLong("AofHeld"), room = d.getLong("AofRoom");
                int pct = room <= 0 ? 100 : (int) Math.min(100, held * 100 / room);
                t.add(Component.translatable("tooltip.aof_industry.core.jade_fill", String.format("%,d", held), String.format("%,d", room), pct)
                        .withStyle(pct >= 90 ? ChatFormatting.RED : pct >= 60 ? ChatFormatting.GOLD : ChatFormatting.GREEN));
                t.add(Component.translatable("tooltip.aof_industry.core.jade_kinds", d.getInt("AofKinds"), d.getInt("AofMaxKinds")).withStyle(ChatFormatting.GRAY));
            }
            if (d.contains("AofGemRoom")) t.add(Component.translatable("tooltip.aof_industry.core.jade_gem", String.format("%,d", d.getLong("AofGemRoom"))).withStyle(ChatFormatting.GRAY));
        }
        @Override public ResourceLocation getUid() { return new ResourceLocation("aof_industry", "core_fill"); }
    }
    /** A Drive Belt you're looking at (dressed as one by the ray trace callback): what it joins. */
    enum Belt implements IBlockComponentProvider {
        INSTANCE;
        @Override public void appendTooltip(ITooltip t, BlockAccessor a, IPluginConfig c) {
            if (!a.isFakeBlock() || !a.getFakeBlock().is(com.aof.industry.Registry.DRIVE_BELT.get())) return;
            var aim = com.aof.industry.client.BeltPick.aimed(); if (aim == null) return;
            var level = a.getLevel();
            t.add(Component.translatable("tooltip.aof_industry.belt.joins", level.getBlockState(aim.node().getBlockPos()).getBlock().getName(),
                    level.getBlockState(aim.to()).getBlock().getName()).withStyle(ChatFormatting.GRAY));
        }
        @Override public ResourceLocation getUid() { return new ResourceLocation("aof_industry", "drive_belt"); }
    }
    /** The Quarry Controller (Ch 14): what it's doing and the layer it's on. */
    enum Quarry implements IBlockComponentProvider, snownee.jade.api.IServerDataProvider<BlockAccessor> {
        INSTANCE;
        @Override public void appendServerData(net.minecraft.nbt.CompoundTag t, BlockAccessor a) {
            if (!(a.getBlockEntity() instanceof com.aof.industry.quarry.QuarryControllerBlockEntity q)) return;
            t.putInt("AofQStatus", q.status().ordinal()); t.putInt("AofQLayer", q.layer() + 1);
            var ar = q.area(); t.putInt("AofQLayers", ar == null ? q.depth() : q.layers(ar)); t.putInt("AofQPillars", q.pillarsPlaced());
        }
        @Override public void appendTooltip(ITooltip t, BlockAccessor a, IPluginConfig c) {
            var d = a.getServerData(); if (!d.contains("AofQStatus")) return;
            var all = com.aof.industry.quarry.QuarryControllerBlockEntity.Status.values();
            var st = all[Math.min(all.length - 1, d.getInt("AofQStatus"))];
            if (st == com.aof.industry.quarry.QuarryControllerBlockEntity.Status.DIGGING)
                t.add(Component.translatable(st.key(), d.getInt("AofQLayer"), d.getInt("AofQLayers")).withStyle(ChatFormatting.GOLD));
            else if (st == com.aof.industry.quarry.QuarryControllerBlockEntity.Status.PILLARS)
                t.add(Component.translatable(st.key(), d.getInt("AofQPillars")).withStyle(ChatFormatting.RED));
            else if (st != com.aof.industry.quarry.QuarryControllerBlockEntity.Status.READY)
                t.add(Component.translatable(st.key()).withStyle(ChatFormatting.GRAY));
        }
        @Override public ResourceLocation getUid() { return new ResourceLocation("aof_industry", "quarry"); }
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

    /** The items set on a clipped-on Item Filter, all of them (the plate shows three at a time). */
    enum Filters implements IBlockComponentProvider {
        INSTANCE;
        @Override public void appendTooltip(ITooltip t, BlockAccessor a, IPluginConfig c) {
            com.aof.industry.filter.ItemFilter f = null;
            if (a.getBlockEntity() instanceof com.aof.industry.pipe.ItemPipeBlockEntity p) {
                var d = com.aof.industry.pipe.ItemPipeBlock.nearestEnd(a.getBlockState(), a.getPosition(), a.getHitResult().getLocation());
                if (d != null) f = p.filter(d);
            }
            if (f == null) return;
            if (f.isEmpty()) { t.add(Component.translatable("tooltip.aof_industry.filter.empty").withStyle(ChatFormatting.GRAY)); return; }
            t.add(Component.translatable("tooltip.aof_industry.filter.allows").withStyle(ChatFormatting.GOLD));
            for (var i : f.items()) t.add(Component.literal(" ").append(f.describe(i)).withStyle(ChatFormatting.GRAY));
        }
        @Override public ResourceLocation getUid() { return new ResourceLocation("aof_industry", "item_filter"); }
    }
    /** A filter clipped on a chest: what it takes. */
    enum ChestFilters implements snownee.jade.api.IEntityComponentProvider {
        INSTANCE;
        @Override public void appendTooltip(ITooltip t, snownee.jade.api.EntityAccessor a, IPluginConfig c) {
            if (!(a.getEntity() instanceof com.aof.industry.filter.ChestFilter cf)) return;
            var f = cf.filter();
            if (f.isEmpty()) { t.add(Component.translatable("tooltip.aof_industry.filter.empty").withStyle(ChatFormatting.GRAY)); return; }
            t.add(Component.translatable("tooltip.aof_industry.filter.allows").withStyle(ChatFormatting.GOLD));
            for (var i : f.items()) t.add(Component.literal(" ").append(f.describe(i)).withStyle(ChatFormatting.GRAY));
        }
        @Override public ResourceLocation getUid() { return new ResourceLocation("aof_industry", "chest_filter"); }
    }
}
