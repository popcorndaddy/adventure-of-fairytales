package com.aof.mysticalbees;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.animal.Bee;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Field;

public class ForgeEvents {
    private static Field goalField;

    private static GoalSelector goals(Mob mob) {
        try {
            if (goalField == null) goalField = ObfuscationReflectionHelper.findField(Mob.class, "f_21345_");
            return (GoalSelector) goalField.get(mob);
        } catch (Exception e) {
            MysticalBees.LOG.error("Could not reach bee goals", e);
            return null;
        }
    }

    @SubscribeEvent
    public void onJoin(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide() || !(e.getEntity() instanceof Bee bee)) return;
        if (bee instanceof com.aof.mysticalbees.species.MysticalBee) return;   // our species tend from their hive's list
        GoalSelector g = goals(bee);
        if (g == null) return;
        if (g.getAvailableGoals().stream().anyMatch(w -> w.getGoal() instanceof CropVisitGoal)) return;
        g.addGoal(4, new CropVisitGoal(bee));
        String job = com.aof.mysticalbees.species.jobs.CropBeeJobGoal.jobFor(bee);   // our crop bees' jobs (owner, 27 Dec)
        if (job != null) g.addGoal(5, new com.aof.mysticalbees.species.jobs.CropBeeJobGoal(bee, job));
    }

    @SubscribeEvent
    public void onCommands(net.minecraftforge.event.RegisterCommandsEvent e) {
        SelfTest.register(e.getDispatcher());
    }

    @SubscribeEvent
    public void onReload(AddReloadListenerEvent e) {
        e.addListener(new BeeMatches());
        e.addListener(new com.aof.mysticalbees.species.SpeciesLoader());
    }

    /**
     * Old worlds: the Thunder Bell (removed in 1.2.0) turns into a vanilla bell, and the Cross Stake (phase 2)
     * turns into the Garden Post. The post keeps the stake's part and facing properties, so placed stakes keep their shape.
     */
    @SubscribeEvent
    public void onMissingItems(net.minecraftforge.registries.MissingMappingsEvent e) {
        for (net.minecraftforge.registries.MissingMappingsEvent.Mapping<net.minecraft.world.item.Item> m
                : e.getMappings(net.minecraft.core.registries.Registries.ITEM, MysticalBees.MODID)) {
            String id = remapTarget(m.getKey().getPath());
            if (id == null) continue;
            m.remap(id.equals("bell") ? net.minecraft.world.item.Items.BELL : MysticalBees.GARDEN_POST_ITEM.get());
        }
        for (net.minecraftforge.registries.MissingMappingsEvent.Mapping<net.minecraft.world.level.block.Block> m
                : e.getMappings(net.minecraft.core.registries.Registries.BLOCK, MysticalBees.MODID)) {
            if ("garden_post".equals(remapTarget(m.getKey().getPath()))) m.remap(MysticalBees.GARDEN_POST.get());
        }
    }

    /** What a removed id becomes ("bell", "garden_post"), or null when it isn't one this mod remaps. */
    public static String remapTarget(String oldPath) {
        return switch (oldPath) {
            case "thunder_bell" -> "bell";
            case "cross_stake" -> "garden_post";
            default -> null;
        };
    }
}
