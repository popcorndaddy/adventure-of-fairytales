package com.aof.industry.tests;

import net.minecraft.gametest.framework.GameTestRegistry;
import net.minecraft.gametest.framework.TestFunction;

/** Holds the in-game tests. Never shipped: only tools/bench/gametest/run.sh builds it. Add each new test class to the list. */
@net.minecraftforge.fml.common.Mod("aof_industry_tests")
public final class TestMod {
    public TestMod() {
        // the game only runs its test clock in a development setup, so run it here
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TickEvent.ServerTickEvent e) -> {
            if (e.phase == net.minecraftforge.event.TickEvent.Phase.END) net.minecraft.gametest.framework.GameTestTicker.SINGLETON.tick();
        });
        for (Class<?> c : new Class<?>[]{RotationTests.class, PipeTests.class, CrucibleTests.class, OreTests.class, PressTests.class, ConveyorTests.class, CompatTests.class, FilterTests.class, AssemblerTests.class, SortingStationTests.class, ReclaimerTests.class, VatTests.class, ResonanceTests.class, HumTests.class, RuneTests.class, CoreTests.class, QuarryTests.class, OrbTests.class, BlueprintTests.class})
            for (var m : c.getDeclaredMethods()) {
                InGame t = m.getAnnotation(InGame.class);
                if (t == null) continue;
                GameTestRegistry.getAllTestFunctions().add(new TestFunction(t.batch(), m.getName().toLowerCase(java.util.Locale.ROOT),
                        "aof_industry_tests:empty", t.ticks(), 0L, true, h -> {
                    try { m.invoke(null, h); }
                    catch (java.lang.reflect.InvocationTargetException e) { throw e.getCause() instanceof RuntimeException r ? r : new RuntimeException(e.getCause()); }
                    catch (IllegalAccessException e) { throw new RuntimeException(e); }
                }));
            }
    }
}
