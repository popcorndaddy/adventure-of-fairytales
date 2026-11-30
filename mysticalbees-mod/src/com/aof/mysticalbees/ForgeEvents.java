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
        GoalSelector g = goals(bee);
        if (g == null) return;
        if (g.getAvailableGoals().stream().anyMatch(w -> w.getGoal() instanceof CropVisitGoal)) return;
        g.addGoal(4, new CropVisitGoal(bee));
    }

    @SubscribeEvent
    public void onCommands(net.minecraftforge.event.RegisterCommandsEvent e) {
        SelfTest.register(e.getDispatcher());
    }

    @SubscribeEvent
    public void onReload(AddReloadListenerEvent e) {
        e.addListener(new BeeMatches());
    }
}
