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
        for (Class<?> c : new Class<?>[]{RotationTests.class, PipeTests.class, CrucibleTests.class, OreTests.class, PressTests.class, FullPassTests.class, MagicTests.class, VoidTests.class, GearTests.class, FarmTests.class, DiscoveryTests.class, DecorTests.class, ConveyorTests.class, CompatTests.class, FilterTests.class, AssemblerTests.class, ReclaimerTests.class, VatTests.class, ResonanceTests.class, HumTests.class, RuneTests.class, CoreTests.class, QuarryTests.class, OrbTests.class, BlueprintTests.class})
            for (var m : c.getDeclaredMethods()) {
                InGame t = m.getAnnotation(InGame.class);
                if (t == null) continue;
                // tests whose machines reach far (the Rune Core, sigils, the Quarry, Assemblers finding machines 24 blocks off) each run alone
                String batch = SOLO.contains(c) ? m.getName() : t.batch();
                GameTestRegistry.getAllTestFunctions().add(new TestFunction(batch, m.getName().toLowerCase(java.util.Locale.ROOT),
                        "aof_industry_tests:empty", t.ticks(), 0L, true, h -> {
                    watch(batch, h);
                    try { m.invoke(null, h); }
                    catch (java.lang.reflect.InvocationTargetException e) { throw e.getCause() instanceof RuntimeException r ? r : new RuntimeException(e.getCause()); }
                    catch (IllegalAccessException e) { throw new RuntimeException(e); }
                }));
            }
    }

    // HumTests: the Attuner's stream reaches 12 blocks and would find a neighbouring test's tank
    private static final java.util.Set<Class<?>> SOLO = java.util.Set.of(MagicTests.class, FarmTests.class, DiscoveryTests.class, CoreTests.class, RuneTests.class, QuarryTests.class, AssemblerTests.class, HumTests.class);
    private static final java.util.Map<String, java.util.List<net.minecraft.gametest.framework.GameTestHelper>> RUNNING = new java.util.HashMap<>();
    private static final java.util.Map<String, Integer> ENDED = new java.util.HashMap<>();
    private static java.lang.reflect.Field info;

    /** When a batch ends (each test passed or failed) its rigs are taken down, so a machine left running (a Rune Core joins every chest in 24 blocks)
     *  can't reach into later tests. The test's record is found by type, as its name changes when the tests are converted. */
    /** Hears when each test ends; once every test in its batch has ended, the batch's rigs come down, before the next batch is built
     *  (which may stand in the same place). */
    private static void watch(String batch, net.minecraft.gametest.framework.GameTestHelper h) {
        RUNNING.computeIfAbsent(batch, k -> new java.util.ArrayList<>()).add(h);
        try {
            if (info == null) for (var f : net.minecraft.gametest.framework.GameTestHelper.class.getDeclaredFields())
                if (f.getType() == net.minecraft.gametest.framework.GameTestInfo.class) { f.setAccessible(true); info = f; }
            ((net.minecraft.gametest.framework.GameTestInfo) info.get(h)).addListener(new net.minecraft.gametest.framework.GameTestListener() {
                @Override public void testStructureLoaded(net.minecraft.gametest.framework.GameTestInfo t) { }
                @Override public void testPassed(net.minecraft.gametest.framework.GameTestInfo t) { ended(batch); }
                @Override public void testFailed(net.minecraft.gametest.framework.GameTestInfo t) { ended(batch); }
            });
        } catch (ReflectiveOperationException | RuntimeException ex) { System.out.println("[aof-tests] no watch on " + batch + ": " + ex); }
    }
    private static void ended(String batch) {
        var all = RUNNING.get(batch); if (all == null) return;
        if (ENDED.merge(batch, 1, Integer::sum) < all.size()) return;
        RUNNING.remove(batch); ENDED.remove(batch);
        for (var h : all) try {
            var l = h.getLevel();                                   // the test's own 7x7x7 (run.sh's empty structure), in world positions
            net.minecraft.core.BlockPos lo = h.absolutePos(net.minecraft.core.BlockPos.ZERO), hi = h.absolutePos(new net.minecraft.core.BlockPos(6, 6, 6));
            var b = new net.minecraft.world.phys.AABB(lo, hi).expandTowards(1, 1, 1);
            for (var p : net.minecraft.core.BlockPos.betweenClosed(lo, hi)) {
                var be = l.getBlockEntity(p);
                if (be == null || be instanceof net.minecraft.world.level.block.entity.StructureBlockEntity) continue;
                l.removeBlockEntity(p);                             // first, so a chest's contents don't spill out
                l.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
            }
            for (var item : l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, b)) item.discard();
        } catch (RuntimeException ex) { System.out.println("[aof-tests] could not take down " + batch + ": " + ex); }
    }

}
