package com.aof.mysticalbees.compat;

import com.aof.mysticalbees.MysticalBees;
import com.aof.mysticalbees.net.ClientCache;
import com.aof.mysticalbees.net.MBNetwork;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IEntityComponentProvider;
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
        // Productive Bees' own Jade lines already show genes and nest contents; ours add what the species does.
        reg.registerEntityComponent(BeeProvider.INSTANCE, com.aof.mysticalbees.species.MysticalBee.class);
        reg.registerBlockComponent(MisterProvider.INSTANCE, com.aof.mysticalbees.combos.MisterBlock.class);
        reg.registerBlockComponent(SwarmProvider.INSTANCE, com.aof.mysticalbees.swarm.SwarmBlock.class);
    }

    @Override
    public void register(snownee.jade.api.IWailaCommonRegistration reg) {
        reg.registerBlockDataProvider(MisterProvider.INSTANCE, com.aof.mysticalbees.combos.MisterBlockEntity.class);
        reg.registerBlockDataProvider(SwarmProvider.INSTANCE, com.aof.mysticalbees.swarm.SwarmBlockEntity.class);
    }

    /** The Mister: how much Mist Pollen it holds and how long it keeps its patch Thriving. */
    public enum MisterProvider implements IBlockComponentProvider, snownee.jade.api.IServerDataProvider<BlockAccessor> {
        INSTANCE;
        private static final ResourceLocation UID = new ResourceLocation(MysticalBees.MODID, "mister");

        @Override
        public ResourceLocation getUid() { return UID; }

        @Override
        public void appendServerData(net.minecraft.nbt.CompoundTag data, BlockAccessor acc) {
            if (acc.getBlockEntity() instanceof com.aof.mysticalbees.combos.MisterBlockEntity m) {
                data.putInt("MistPollen", m.stored());
                data.putLong("MistLeft", m.ticksLeft());
            }
        }

        @Override
        public void appendTooltip(ITooltip tip, BlockAccessor acc, IPluginConfig cfg) {
            var d = acc.getServerData();
            if (!d.contains("MistLeft")) return;
            long left = d.getLong("MistLeft");
            tip.add(left > 0
                    ? Component.translatable("jade.mysticalbees.mister", d.getInt("MistPollen"), minutes(left)).withStyle(ChatFormatting.AQUA)
                    : Component.translatable("jade.mysticalbees.mister_empty").withStyle(ChatFormatting.GRAY));
        }
    }

    /** A swarm: whose it is, how many bees are left and when it flies off. */
    public enum SwarmProvider implements IBlockComponentProvider, snownee.jade.api.IServerDataProvider<BlockAccessor> {
        INSTANCE;
        private static final ResourceLocation UID = new ResourceLocation(MysticalBees.MODID, "swarm");

        @Override
        public ResourceLocation getUid() { return UID; }

        @Override
        public void appendServerData(net.minecraft.nbt.CompoundTag data, BlockAccessor acc) {
            if (acc.getBlockEntity() instanceof com.aof.mysticalbees.swarm.SwarmBlockEntity s) {
                data.putString("SwarmOf", s.species());
                data.putInt("SwarmBees", s.left());
                data.putLong("SwarmLeft", s.ticksLeft(acc.getLevel().getGameTime()));
            }
        }

        @Override
        public void appendTooltip(ITooltip tip, BlockAccessor acc, IPluginConfig cfg) {
            var d = acc.getServerData();
            if (!d.contains("SwarmOf")) return;
            ResourceLocation of = new ResourceLocation(d.getString("SwarmOf"));
            tip.add(Component.translatable("jade.mysticalbees.swarm", Component.translatable("entity." + of.getNamespace() + "." + of.getPath()), d.getInt("SwarmBees"),
                    minutes(d.getLong("SwarmLeft"))).withStyle(ChatFormatting.YELLOW));
        }
    }

    /** One plain line per species from the language file ("jade.mysticalbees.bee.<species path>"); client-side only. */
    public enum BeeProvider implements IEntityComponentProvider {
        INSTANCE;
        private static final ResourceLocation UID = new ResourceLocation(MysticalBees.MODID, "species");

        @Override
        public ResourceLocation getUid() { return UID; }

        @Override
        public void appendTooltip(ITooltip tip, EntityAccessor acc, IPluginConfig cfg) {
            if (!(acc.getEntity() instanceof com.aof.mysticalbees.species.MysticalBee bee)) return;
            String key = speciesKey(bee.speciesId());
            if (net.minecraft.locale.Language.getInstance().has(key)) {
                tip.add(Component.translatable(key).withStyle(ChatFormatting.GOLD));
            }
            // comfort and every reason for it (bible: "the reason is shown on sight"); the server's answer is synced
            var likes = bee.likedClimate();
            var mood = bee.mood();
            if (likes == null && bee.likesAnywhere() && mood.problems().isEmpty())
                tip.add(Component.translatable("jade.mysticalbees.comfort.anywhere").withStyle(ChatFormatting.GREEN));
            else {
                String here = bee.climateHere().name().toLowerCase(java.util.Locale.ROOT);
                var hereC = Component.translatable("jade.mysticalbees.climate." + here);
                var likesC = likes == null ? hereC : Component.translatable("jade.mysticalbees.climate." + likes.name().toLowerCase(java.util.Locale.ROOT));
                switch (mood.comfort()) {
                    case CONTENT -> tip.add(Component.translatable("jade.mysticalbees.comfort.content").withStyle(ChatFormatting.GREEN));
                    case EASED -> tip.add(Component.translatable("jade.mysticalbees.comfort.eased", hereC, likesC).withStyle(ChatFormatting.YELLOW));
                    case UNEASY -> tip.add(Component.translatable("jade.mysticalbees.comfort.uneasy").withStyle(ChatFormatting.RED));
                    case UNHAPPY -> tip.add(Component.translatable("jade.mysticalbees.comfort.unhappy").withStyle(ChatFormatting.DARK_RED));
                }
                for (var p : mood.problems()) {
                    String k = "jade.mysticalbees.problem." + p.name().toLowerCase(java.util.Locale.ROOT);
                    tip.add(p == com.aof.mysticalbees.species.Relations.Problem.CLIMATE
                            ? Component.translatable(k, hereC, likesC) : Component.translatable(k));
                }
                if (mood.calmUpgrade()) tip.add(Component.translatable("jade.mysticalbees.help.calm").withStyle(ChatFormatting.AQUA));
                else if (mood.moonCalm() && !mood.problems().isEmpty())
                    tip.add(Component.translatable("jade.mysticalbees.help.moon").withStyle(ChatFormatting.LIGHT_PURPLE));
                else if (mood.moonpetalCalm() && !mood.problems().isEmpty())
                    tip.add(Component.translatable("jade.mysticalbees.help.moonpetal").withStyle(ChatFormatting.LIGHT_PURPLE));
            }
        }
    }

    /** "mysticalbees:meadow_bee" becomes "jade.mysticalbees.bee.meadow_bee". */
    public static String speciesKey(String speciesId) {
        return "jade.mysticalbees.bee." + speciesId.substring(speciesId.indexOf(':') + 1);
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
            if (!i.species().isEmpty()) {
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
