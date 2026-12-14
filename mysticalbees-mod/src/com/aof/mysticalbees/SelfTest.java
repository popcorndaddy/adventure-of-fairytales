package com.aof.mysticalbees;

import com.aof.mysticalbees.storm.StormArmor;
import com.aof.mysticalbees.storm.StormchargedArrowItem;
import com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI;
import com.blakebr0.mysticalagriculture.api.crop.Crop;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * /mysticalbees selftest — builds a small test rig in empty air above the player, checks every feature
 * that can be checked on the server, prints PASS/WARN/FAIL lines, then removes everything it placed.
 */
public final class SelfTest {
    private final CommandSourceStack src;
    private final ServerLevel level;
    private int pass, warn, fail;
    private final List<BlockPos> placed = new ArrayList<>();
    private final List<Entity> spawned = new ArrayList<>();

    private SelfTest(CommandSourceStack src) {
        this.src = src;
        this.level = src.getLevel();
    }

    public static void register(CommandDispatcher<CommandSourceStack> d) {
        d.register(Commands.literal("mysticalbees").requires(s -> s.hasPermission(2))
                .then(Commands.literal("selftest").executes(c -> new SelfTest(c.getSource()).run()))
                // bench helper: one bee visit by the given species, as if a bee had hovered there
                .then(Commands.literal("tend")
                        .then(Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                                .then(Commands.argument("species", com.mojang.brigadier.arguments.StringArgumentType.greedyString())
                                        .executes(c -> {
                                            BlockPos p = net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(c, "pos");
                                            Pollination.visit(c.getSource().getLevel(), p, com.mojang.brigadier.arguments.StringArgumentType.getString(c, "species"));
                                            return 1;
                                        })))));
    }

    // ---------------------------------------------------------------- output
    private void ok(String what) { pass++; line(ChatFormatting.GREEN, "PASS", what); }
    private void warn(String what) { warn++; line(ChatFormatting.GOLD, "WARN", what); }
    private void bad(String what) { fail++; line(ChatFormatting.RED, "FAIL", what); }
    private void check(boolean good, String what, String why) { if (good) ok(what); else bad(what + (why == null ? "" : ": " + why)); }
    private void head(String s) { src.sendSystemMessage(Component.literal("— " + s).withStyle(ChatFormatting.AQUA)); }
    private void line(ChatFormatting c, String tag, String what) {
        src.sendSystemMessage(Component.literal("[" + tag + "] ").withStyle(c).append(Component.literal(what).withStyle(ChatFormatting.WHITE)));
        MysticalBees.LOG.info("[selftest] [{}] {}", tag, what);
    }

    private int run() {
        src.sendSystemMessage(Component.literal("Mystical Bees self-test").withStyle(ChatFormatting.YELLOW, ChatFormatting.BOLD));
        BlockPos origin = findAir(BlockPos.containing(src.getPosition()));
        try {
            step("Items and blocks", this::registry);
            step("Recipes", this::recipes);
            step("Bees", () -> bees(origin));
            step("Mystical Agriculture crops", () -> cultivars(origin));
            step("Garden health", () -> garden(origin));
            step("Garden shimmer", () -> shimmer(origin));
            step("Cross Stake crosses", () -> crosses(origin));
            step("Stormforged gear", () -> storm(origin));
        } finally {
            for (Entity e : spawned) e.discard();
            for (BlockPos p : placed) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
            com.aof.mysticalbees.garden.GardenData garden = com.aof.mysticalbees.garden.GardenData.get(level);
            for (BlockPos p : placed) { garden.remove(p); PollinationData.get(level).remove(p, level.getGameTime()); }
        }
        ChatFormatting c = fail > 0 ? ChatFormatting.RED : warn > 0 ? ChatFormatting.GOLD : ChatFormatting.GREEN;
        src.sendSystemMessage(Component.literal("Done: " + pass + " passed, " + warn + " warnings, " + fail + " failed. Test rig removed.").withStyle(c, ChatFormatting.BOLD));
        return fail == 0 ? 1 : 0;
    }

    private void step(String name, Runnable r) {
        head(name);
        try { r.run(); } catch (Throwable t) {
            bad(name + " crashed: " + t);
            MysticalBees.LOG.error("[selftest] " + name + " crashed", t);
        }
    }

    /** First spot at least 20 blocks up with a 27x6x9 box of air, so nothing the player built is touched. */
    private BlockPos findAir(BlockPos start) {
        int top = level.getMaxBuildHeight() - 8;
        for (int y = Math.min(start.getY() + 20, top); y <= top; y += 4) {
            BlockPos o = new BlockPos(start.getX(), y, start.getZ());
            boolean clear = true;
            for (BlockPos p : BlockPos.betweenClosed(o.offset(-2, -1, -2), o.offset(24, 4, 6)))
                if (!level.getBlockState(p).isAir()) { clear = false; break; }
            if (clear) return o;
        }
        return new BlockPos(start.getX(), top, start.getZ());
    }

    private void set(BlockPos p, BlockState s) {
        level.setBlock(p, s, 2 | 16);
        placed.add(p.immutable());
    }

    // ---------------------------------------------------------------- 1. registry
    private void registry() {
        int items = 0, blocks = 0;
        List<String> missing = new ArrayList<>();
        for (RegistryObject<Item> o : MysticalBees.ITEMS.getEntries()) { if (o.isPresent()) items++; else missing.add(o.getId().toString()); }
        for (RegistryObject<Block> o : MysticalBees.BLOCKS.getEntries()) { if (o.isPresent()) blocks++; else missing.add(o.getId().toString()); }
        check(missing.isEmpty(), items + " items and " + blocks + " blocks registered", "missing " + missing);
        for (String c : BeeList.CULTIVARS) {
            boolean seeds = ForgeRegistries.ITEMS.containsKey(new ResourceLocation("mysticalagriculture", c + "_seeds"));
            boolean ess = ForgeRegistries.ITEMS.containsKey(new ResourceLocation("mysticalagriculture", c + "_essence"));
            check(seeds && ess, c + " seeds and essence registered", (seeds ? "" : "no seeds ") + (ess ? "" : "no essence"));
        }
        check(ForgeRegistries.ITEMS.containsKey(new ResourceLocation("productivebees", "spawn_egg_configurable_bee")),
                "Productive Bees spawn egg item present (used by all 27 bee eggs)", "Productive Bees missing?");
        check(!ForgeRegistries.ITEMS.containsKey(new ResourceLocation(MysticalBees.MODID, "thunder_bell")),
                "Thunder Bell is gone", "mysticalbees:thunder_bell is still registered");
    }

    // ---------------------------------------------------------------- 2. recipes
    private void recipes() {
        var rm = level.getServer().getResourceManager();
        var recipes = level.getServer().getRecipeManager();
        var files = rm.listResources("recipes", rl -> rl.getNamespace().equals(MysticalBees.MODID) && rl.getPath().endsWith(".json"));
        int loaded = 0;
        for (var e : files.entrySet()) {
            String path = e.getKey().getPath();
            ResourceLocation id = new ResourceLocation(MysticalBees.MODID, path.substring("recipes/".length(), path.length() - 5));
            if (recipes.byKey(id).isPresent()) { loaded++; continue; }
            boolean conditional = false;
            try (var in = e.getValue().openAsReader()) {
                conditional = com.google.gson.JsonParser.parseReader(in).getAsJsonObject().has("conditions");
            } catch (Exception ignored) {}
            if (conditional) warn("recipe " + id + " skipped (needs a mod that isn't installed)");
            else bad("recipe " + id + " did not load (check the log for a parse error)");
        }
        check(loaded > 0, loaded + " of " + files.size() + " recipes loaded", "none loaded");
    }

    // ---------------------------------------------------------------- 3. bees
    private void bees(BlockPos o) {
        if (!ModList.get().isLoaded("productivebees")) { warn("Productive Bees not installed: bee checks skipped"); return; }
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("productivebees", "configurable_bee"));
        if (type == null) { bad("productivebees:configurable_bee entity missing"); return; }
        int good = 0;
        for (String b : BeeList.BEES) {
            String id = MysticalBees.MODID + ":" + b;
            if (!PBBees.known(id)) { warn(id + " bee not loaded (its data needs a mod that isn't installed)"); continue; }
            Entity e = type.create(level);
            if (!(e instanceof Bee bee)) { bad(id + " could not be created"); continue; }
            PBBees.setType(bee, id);
            bee.moveTo(o.getX() + 0.5, o.getY() + 2, o.getZ() + 0.5);
            bee.setNoAi(true);
            level.addFreshEntity(bee);
            spawned.add(bee);
            String name = bee.getName().getString();
            boolean typeOk = id.equals(Pollination.species(bee));
            boolean nameOk = !name.isEmpty();
            if (name.startsWith("entity.") && !level.getServer().isDedicatedServer()) nameOk = false;
            boolean goalOk = hasVisitGoal(bee);
            if (typeOk && nameOk && goalOk) good++;
            else bad(id + ": " + (typeOk ? "" : "wrong type ") + (nameOk ? "" : "no name (" + name + ") ") + (goalOk ? "" : "no crop-visit goal"));
            bee.discard();
        }
        check(good > 0, good + " bees spawn with their type, name and crop-visit goal", "none did");
    }

    private static boolean hasVisitGoal(Mob m) {
        try {
            var f = net.minecraftforge.fml.util.ObfuscationReflectionHelper.findField(Mob.class, "f_21345_");
            var g = (net.minecraft.world.entity.ai.goal.GoalSelector) f.get(m);
            return g.getAvailableGoals().stream().anyMatch(w -> w.getGoal() instanceof CropVisitGoal);
        } catch (Exception e) { return false; }
    }

    // ---------------------------------------------------------------- 4. cultivar crops
    private static Crop crop(ResourceLocation id) {
        Crop c = MysticalAgricultureAPI.getCropRegistry().getCropById(id);
        return c != null && c.isEnabled() && c.getCropBlock() != null ? c : null;
    }

    private BlockState grown(CropBlock b) { return b.getStateForAge(b.getMaxAge()); }

    private void cultivars(BlockPos o) {
        int x = 0;
        for (String c : BeeList.CULTIVARS) {
            Crop crop = crop(new ResourceLocation(MysticalBees.MODID, c));
            if (crop == null) { bad(c + " crop not registered or disabled"); continue; }
            BlockPos p = o.offset(x, 0, 6); x += 2;
            set(p.below(), Blocks.FARMLAND.defaultBlockState());
            BlockState s = grown(crop.getCropBlock());
            set(p, s);
            List<ItemStack> drops = Block.getDrops(s, level, p, null);
            boolean seeds = drops.stream().anyMatch(d -> d.is(crop.getSeedsItem()));
            boolean ess = drops.stream().anyMatch(d -> d.is(crop.getEssenceItem()));
            check(seeds && ess, c + " crop drops seeds and essence when grown", "dropped " + drops);
        }
    }

    // ---------------------------------------------------------------- 4b. garden health (Thriving crops)
    /** Crops one layer up (y+3) so the variety count never sees the cultivar row below. */
    private BlockState planted(BlockPos p, CropBlock b, int age) {
        set(p.below(), Blocks.FARMLAND.defaultBlockState());
        BlockState s = b.getStateForAge(age);
        set(p, s);
        return s;
    }

    private static int count(List<ItemStack> drops, net.minecraft.world.item.Item item) {
        int n = 0;
        for (ItemStack d : drops) if (d.is(item)) n += d.getCount();
        return n;
    }

    private void garden(BlockPos o) {
        com.aof.mysticalbees.garden.GardenData g = com.aof.mysticalbees.garden.GardenData.get(level);
        long now = level.getGameTime();
        Crop inferium = crop(new ResourceLocation("mysticalagriculture", "inferium"));
        Crop iron = crop(new ResourceLocation("mysticalagriculture", "iron"));
        if (inferium == null || iron == null) { warn("Inferium or Iron crop disabled in this pack, garden checks skipped"); return; }
        CropBlock ib = iron.getCropBlock();
        String plain = Pollination.VANILLA_BEE, match = "productivebees:iron";

        BlockPos a = o.offset(0, 3, 0);
        planted(a, inferium.getCropBlock(), inferium.getCropBlock().getMaxAge() / 2 + 1);
        check(Pollination.visitable(level, a, match), "Any bee can visit a half-grown Inferium crop", "an Iron Bee was refused");

        BlockPos b = o.offset(6, 3, 0);
        planted(b, ib, ib.getMaxAge());
        Pollination.visit(level, b, plain);
        check(!g.thriving(b, now), "One plain-bee visit is not enough", "Thriving after one plain visit");
        Pollination.visit(level, b, plain);
        long left = g.ticksLeft(b, now);
        check(g.thriving(b, now) && left >= MBConfig.THRIVE_TICKS.get() - 10 && left <= MBConfig.THRIVE_TICKS.get(),
                "Two visits make it Thriving for " + MBConfig.THRIVE_TICKS.get() + " ticks", "thriving " + g.thriving(b, now) + ", " + left + " ticks left");

        BlockPos c = o.offset(10, 3, 0);
        planted(c, ib, ib.getMaxAge());
        Pollination.visit(level, c, match);
        check(g.thriving(c, now), "The matching bee makes it Thriving in one visit", "not Thriving");
        BlockPos markPos = o.offset(4, 3, 2);
        planted(markPos, inferium.getCropBlock(), inferium.getCropBlock().getMaxAge());
        String inferiumBee = "productivebees:inferium";
        Pollination.visit(level, markPos, inferiumBee);
        Pollination.visit(level, markPos, plain);
        PollinationData.Mark markHere = PollinationData.get(level).get(markPos, now);
        check(markHere != null && markHere.species.equals(inferiumBee), "A plain bee after the matching bee keeps the essence bonus on Inferium",
                "mark is " + (markHere == null ? "gone" : markHere.species));
        check(!Pollination.visitable(level, markPos, plain), "Plain bees skip an Inferium crop the matching bee has marked", "still visitable");

        BlockPos y = o.offset(8, 3, 2);
        planted(y, ib, 0);
        check(Pollination.visitable(level, y, plain), "Bees tend a freshly planted crop", "a plain bee was refused");
        Pollination.visit(level, y, match);
        check(g.thriving(y, now), "The matching bee makes a young crop Thriving", "not Thriving");
        check(PollinationData.get(level).get(y, now) == null, "A young crop gets no harvest-bonus mark", "a mark was left");
        check(!Pollination.visitable(level, y, plain), "Bees leave a young Thriving crop alone", "still visitable");
        com.aof.mysticalbees.net.MBNetwork.Info ci = com.aof.mysticalbees.net.MBNetwork.infoFor(level, c);
        com.aof.mysticalbees.net.MBNetwork.Info ai = com.aof.mysticalbees.net.MBNetwork.infoFor(level, a);
        long thriveTicks = MBConfig.THRIVE_TICKS.get();
        check(ci != null && ci.thriveLeft() >= thriveTicks - 10 && ci.thriveLeft() <= thriveTicks && !ci.vanilla() && ai != null && ai.thriveLeft() == 0,
                "Crop info reports Thriving time", "Thriving crop " + (ci == null ? "no info" : ci.thriveLeft() + " ticks")
                        + ", Healthy crop " + (ai == null ? "no info" : ai.thriveLeft() + " ticks"));

        BlockPos v = o.offset(16, 3, 0);
        planted(v, ib, ib.getMaxAge());
        List<Crop> others = new ArrayList<>();
        for (Crop k : MysticalAgricultureAPI.getCropRegistry().getCrops())
            if (others.size() < 2 && k.isEnabled() && k.getCropBlock() != null && !k.getId().equals(iron.getId()) && !k.getId().equals(inferium.getId())) others.add(k);
        if (others.size() < 2) warn("Fewer than 3 crop kinds enabled, variety check skipped");
        else {
            planted(v.offset(-2, 0, 0), others.get(0).getCropBlock(), 0);
            planted(v.offset(2, 0, 0), others.get(1).getCropBlock(), 0);
            check(Pollination.distinctKinds(level, v) == 3, "Variety counts 3 crop kinds", "counted " + Pollination.distinctKinds(level, v));
            Pollination.visit(level, v, match);
            long vl = g.ticksLeft(v, now);
            long want = Math.round(MBConfig.THRIVE_TICKS.get() * MBConfig.VARIETY_MULTIPLIER.get());
            check(vl >= want - 10 && vl <= want, "Three kinds nearby make Thriving last " + want + " ticks", vl + " ticks left");
        }

        BlockPos m = o.offset(22, 3, 0);
        planted(m, ib, ib.getMaxAge());
        Pollination.visit(level, m, match);
        Pollination.visit(level, m, plain);
        PollinationData.Mark mark = PollinationData.get(level).get(m, now);
        check(mark != null && mark.species.equals(match), "A plain bee after the matching bee keeps the essence bonus",
                "mark is " + (mark == null ? "gone" : mark.species));

        // growth: the extra stage, forced to always happen so the check is not left to chance
        com.aof.mysticalbees.garden.GardenEvents.chanceOverride = 1.0;
        com.aof.mysticalbees.garden.GardenEvents.essenceChanceOverride = 1.0;
        try {
            BlockPos t = o.offset(0, 3, 2);
            planted(t, ib, 2);
            Pollination.visit(level, t, match);
            com.aof.mysticalbees.garden.GardenEvents.onCropGrown(new net.minecraftforge.event.level.BlockEvent.CropGrowEvent.Post(level, t, level.getBlockState(t), level.getBlockState(t)));
            check(ib.getAge(level.getBlockState(t)) == 3, "A Thriving crop can grow an extra stage (and only one)", "age is " + ib.getAge(level.getBlockState(t)));

            BlockPos h = o.offset(12, 3, 2);
            planted(h, ib, 2);
            com.aof.mysticalbees.garden.GardenEvents.onCropGrown(new net.minecraftforge.event.level.BlockEvent.CropGrowEvent.Post(level, h, level.getBlockState(h), level.getBlockState(h)));
            check(ib.getAge(level.getBlockState(h)) == 2, "A Healthy crop never gets an extra stage", "age is " + ib.getAge(level.getBlockState(h)));

            com.aof.mysticalbees.garden.GardenEvents.onCropGrown(new net.minecraftforge.event.level.BlockEvent.CropGrowEvent.Post(level, c, level.getBlockState(c), level.getBlockState(c)));
            check(ib.isMaxAge(level.getBlockState(c)), "A Thriving crop at max age is not changed", "state changed");

            // essence: the same one-essence drop list through the harvest code, Thriving against Healthy
            net.minecraft.world.item.Item ess = iron.getEssenceItem();
            BlockState grown = grown(ib);
            BlockPos tt = o.offset(18, 3, 4);   // made Thriving straight in the record, so no bee mark adds its own chance
            planted(tt, ib, ib.getMaxAge());
            com.aof.mysticalbees.garden.GardenData.get(level).visit(tt, 2, now, 12000);
            int thriving = count(Pollination.harvest(level, tt, grown, new ArrayList<>(List.of(new ItemStack(ess)))), ess);
            BlockPos hh = o.offset(12, 3, 4);
            planted(hh, ib, ib.getMaxAge());
            int healthy = count(Pollination.harvest(level, hh, grown, new ArrayList<>(List.of(new ItemStack(ess)))), ess);
            check(thriving == healthy + 1, "A Thriving MA crop can drop bonus essence", "Thriving " + thriving + ", Healthy " + healthy);
        } finally {
            com.aof.mysticalbees.garden.GardenEvents.chanceOverride = null;
            com.aof.mysticalbees.garden.GardenEvents.essenceChanceOverride = null;
        }

        if (!MBConfig.VANILLA_CROPS.get()) { warn("vanillaCrops is off in the config, wheat checks skipped"); return; }
        CropBlock wheat = (CropBlock) Blocks.WHEAT;
        BlockPos w = o.offset(0, 3, 4);
        planted(w, wheat, 3);
        check(Pollination.visitable(level, w, plain), "Vanilla wheat can be tended", "a plain bee was refused");
        Pollination.visit(level, w, plain);
        Pollination.visit(level, w, plain);
        check(g.thriving(w, now), "Two visits make wheat grow faster for a while", "not pollinated");
        com.aof.mysticalbees.net.MBNetwork.Info wi = com.aof.mysticalbees.net.MBNetwork.infoFor(level, w);
        check(wi != null && wi.vanilla() && wi.thriveLeft() > 0, "Crop info marks wheat as a vanilla crop", wi == null ? "no info" : "vanilla " + wi.vanilla());
        BlockPos w2 = o.offset(6, 3, 4);
        planted(w2, wheat, wheat.getMaxAge());
        check(!Pollination.visitable(level, w2, plain), "Fully grown wheat is left alone", "still visitable");
        com.aof.mysticalbees.garden.GardenData.get(level).visit(w2, 2, now, 12000);
        List<ItemStack> wheatDrops = new ArrayList<>(List.of(new ItemStack(net.minecraft.world.item.Items.WHEAT)));
        check(Pollination.harvest(level, w2, level.getBlockState(w2), wheatDrops).size() == 1, "Vanilla crops get no essence bonus", "drops changed");
    }

    /** The Thrive Glint pass: one Thriving crop near the player shimmers, a huge farm is capped, a broken crop is forgotten. */
    private void shimmer(BlockPos o) {
        com.aof.mysticalbees.garden.GardenData g = com.aof.mysticalbees.garden.GardenData.get(level);
        long now = level.getGameTime();
        net.minecraft.world.phys.Vec3 me = src.getPosition();
        double r2 = com.aof.mysticalbees.garden.GardenFx.RANGE * com.aof.mysticalbees.garden.GardenFx.RANGE;
        CropBlock wheat = (CropBlock) Blocks.WHEAT;
        BlockPos a = o.offset(2, 3, 2);   // the rig's corner nearest the player, so it is within 32 blocks
        planted(a, wheat, 2);
        g.visit(a, 2, now, 12000);
        Set<BlockPos> fakes = new HashSet<>();
        try {
            com.aof.mysticalbees.garden.GardenFx.chanceOverride = 1.0;
            if (src.getPlayer() == null) warn("Run from a player to check the shimmer's 32-block range");
            else if (a.distToCenterSqr(me) > r2) warn("The test rig is more than 32 blocks above you, shimmer range checks skipped");
            else {
                // the same player check the real pass uses
                com.aof.mysticalbees.garden.GardenFx.pass(level, now,
                        p -> p.equals(a) && com.aof.mysticalbees.garden.GardenFx.nearPlayer(level, p), p -> true);
                check(com.aof.mysticalbees.garden.GardenFx.lastEligible == 1, "Thriving crops shimmer",
                        "found " + com.aof.mysticalbees.garden.GardenFx.lastEligible + " plots near you, expected 1");
                BlockPos far = a.above(64);
                check(!com.aof.mysticalbees.garden.GardenFx.nearPlayer(level, far) || far.distToCenterSqr(me) <= r2,
                        "Crops with no player nearby don't shimmer", "a crop 64 blocks away counted as near a player");
            }

            for (int i = 0; i < 500; i++) {
                BlockPos f = o.offset(i % 25, 40 + i / 250, (i / 25) % 10);   // records only, no blocks
                fakes.add(f);
                g.visit(f, 2, now, 12000);
            }
            int sent = com.aof.mysticalbees.garden.GardenFx.pass(level, now, fakes::contains, p -> true);
            check(sent <= com.aof.mysticalbees.garden.GardenFx.MAX_PER_PASS, "The shimmer is capped",
                    sent + " particles in one pass, the cap is " + com.aof.mysticalbees.garden.GardenFx.MAX_PER_PASS);
            for (BlockPos f : fakes) g.remove(f);

            BlockPos b = o.offset(24, 3, 2);
            planted(b, wheat, 2);
            g.visit(b, 2, now, 12000);
            set(b, Blocks.AIR.defaultBlockState());
            com.aof.mysticalbees.garden.GardenFx.chanceOverride = 0.0;
            com.aof.mysticalbees.garden.GardenFx.pass(level, now);
            check(g.plot(b, now) == null, "A broken crop's plot is cleaned up", "the record is still there");
        } finally {
            com.aof.mysticalbees.garden.GardenFx.chanceOverride = null;
            for (BlockPos f : fakes) g.remove(f);
        }
    }

    // ---------------------------------------------------------------- 5. crosses
    private void crosses(BlockPos o) {
        int x = 0;
        for (Pollination.Cross cr : Pollination.CROSSES) {
            String label = cr.bee() + " on " + cr.crop();
            Crop crop = crop(cr.crop());
            if (crop == null) { warn(label + ": crop disabled in this pack, cross skipped"); continue; }
            BlockPos p = o.offset(x, 0, 2); x += 4;
            set(p.below(), Blocks.FARMLAND.defaultBlockState());
            set(p.offset(2, -1, 0), Blocks.FARMLAND.defaultBlockState());
            set(p.offset(2, 0, 0), MysticalBees.CROSS_STAKE.get().defaultBlockState());
            BlockState s = grown(crop.getCropBlock());
            set(p, s);

            check(Pollination.stakeNear(level, p), label + ": crop sees the Cross Stake", "stake not detected");
            check(!Pollination.visitable(level, p, "minecraft:bee"), label + ": other bees are kept off the crossing crop", "a plain bee could visit");
            check(Pollination.visitable(level, p, cr.bee()), label + ": the right bee can visit", "the named bee is refused");

            // one visit short: no pollen yet
            for (int i = 0; i < cr.visits() - 1; i++) Pollination.visit(level, p, cr.bee());
            List<ItemStack> early = Block.getDrops(s, level, p, null);
            check(early.stream().noneMatch(d -> d.is(cr.output().get())), label + ": no pollen before " + cr.visits() + " visits", "pollen came early");

            for (int i = 0; i < cr.visits(); i++) Pollination.visit(level, p, cr.bee());
            check(!Pollination.visitable(level, p, cr.bee()), label + ": crop stops accepting visits once complete", "still visitable");
            List<ItemStack> drops = Block.getDrops(s, level, p, null);
            check(drops.stream().anyMatch(d -> d.is(cr.output().get())),
                    label + ": harvest gives " + ForgeRegistries.ITEMS.getKey(cr.output().get()).getPath() + " after " + cr.visits() + " visits",
                    "harvest dropped " + drops);
        }
    }

    // ---------------------------------------------------------------- 6. storm gear
    private Husk dummy(Vec3 at) {
        Husk h = EntityType.HUSK.create(level);
        h.moveTo(at.x, at.y, at.z, 0, 0);
        h.setNoAi(true);
        h.setNoGravity(true);
        h.setSilent(true);
        h.setPersistenceRequired();
        h.getAttribute(Attributes.MAX_HEALTH).setBaseValue(500);
        h.setHealth(500);
        level.addFreshEntity(h);
        spawned.add(h);
        return h;
    }

    private void heal(List<Husk> hs) { for (Husk h : hs) { h.setHealth(500); h.invulnerableTime = 0; h.hurtTime = 0; h.setDeltaMovement(Vec3.ZERO); } }

    private static int hurtCount(List<Husk> hs) { int n = 0; for (Husk h : hs) if (h.getHealth() < 500) n++; return n; }

    private void storm(BlockPos o) {
        Vec3 base = Vec3.atBottomCenterOf(o.offset(6, 1, 4));
        List<Husk> mobs = List.of(dummy(base), dummy(base.add(1.5, 0, 0)), dummy(base.add(3, 0, 0)));
        Husk first = mobs.get(0);
        List<Husk> others = mobs.subList(1, 3);

        FakePlayer fp = FakePlayerFactory.getMinecraft(level);
        fp.moveTo(base.x - 1.5, base.y, base.z, 0, 0);
        ItemStack[] saved = new ItemStack[EquipmentSlot.values().length];
        for (EquipmentSlot sl : EquipmentSlot.values()) saved[sl.ordinal()] = fp.getItemBySlot(sl).copy();
        try {
            // sword
            reset(fp);
            fp.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(MysticalBees.STORMFORGED_SWORD.get()));
            heal(mobs);
            first.hurt(level.damageSources().playerAttack(fp), 1);
            check(hurtCount(others) == 2, "Sword hit chains lightning to the 2 nearby mobs", "chained to " + hurtCount(others) + " of 2");

            // shared cooldown
            heal(mobs);
            first.hurt(level.damageSources().playerAttack(fp), 1);
            check(hurtCount(others) == 0, "Sword/bow cooldown blocks an instant second chain", "chained again");

            // bow + stormcharged arrow
            reset(fp);
            fp.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(MysticalBees.STORMFORGED_BOW.get()));
            ItemStack ammo = new ItemStack(MysticalBees.STORMCHARGED_ARROW.get());
            AbstractArrow arrow = ((StormchargedArrowItem) ammo.getItem()).createArrow(level, ammo, fp);
            arrow.moveTo(base.x - 1, base.y + 1, base.z);
            arrow.setDeltaMovement(1, 0, 0);
            arrow.setNoGravity(true);
            level.addFreshEntity(arrow);
            spawned.add(arrow);
            check(arrow.getPersistentData().getBoolean(StormchargedArrowItem.TAG), "Stormcharged Arrow is marked as storm ammo", "tag missing");
            check(arrow.getPersistentData().getBoolean("mysticalbees_bow"), "Arrow fired while holding the Stormforged Longbow is armed", "not armed");
            heal(mobs);
            first.hurt(level.damageSources().arrow(arrow, fp), 2);
            check(hurtCount(others) == 2, "Arrow hit chains lightning to the 2 nearby mobs", "chained to " + hurtCount(others) + " of 2");
            arrow.discard();

            // plain bow shot of the same arrow without the longbow: must not chain
            reset(fp);
            fp.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(net.minecraft.world.item.Items.BOW));
            AbstractArrow plain = ((StormchargedArrowItem) ammo.getItem()).createArrow(level, ammo, fp);
            plain.moveTo(base.x - 1, base.y + 1, base.z);
            plain.setNoGravity(true);
            level.addFreshEntity(plain);
            spawned.add(plain);
            heal(mobs);
            first.hurt(level.damageSources().arrow(plain, fp), 2);
            check(hurtCount(others) == 0, "Stormcharged Arrow from a normal bow does not chain", "it chained");
            plain.discard();

            // full armour set (fake players ignore damage, so the hurt event is fired directly)
            reset(fp);
            fp.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            fp.setItemSlot(EquipmentSlot.HEAD, new ItemStack(MysticalBees.STORMFORGED_HELMET.get()));
            fp.setItemSlot(EquipmentSlot.CHEST, new ItemStack(MysticalBees.STORMFORGED_CHESTPLATE.get()));
            fp.setItemSlot(EquipmentSlot.LEGS, new ItemStack(MysticalBees.STORMFORGED_LEGGINGS.get()));
            fp.setItemSlot(EquipmentSlot.FEET, new ItemStack(MysticalBees.STORMFORGED_BOOTS.get()));
            check(StormArmor.fullSet(fp), "Full Stormforged set is recognised", "not recognised");
            heal(mobs);
            MinecraftForge.EVENT_BUS.post(new LivingHurtEvent(fp, level.damageSources().mobAttack(first), 1));
            check(hurtCount(mobs) == 3, "Being hit in the full set strikes the 3 nearby mobs", "struck " + hurtCount(mobs) + " of 3");

            fp.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
            reset(fp);
            heal(mobs);
            MinecraftForge.EVENT_BUS.post(new LivingHurtEvent(fp, level.damageSources().mobAttack(first), 1));
            check(hurtCount(mobs) == 0, "Missing one armour piece turns the armour lightning off", "it still struck");

            // built-in enchantments and armour resistances
            ItemStack helm = MysticalBees.STORMFORGED_HELMET.get().getDefaultInstance();
            check(helm.getEnchantmentLevel(net.minecraft.world.item.enchantment.Enchantments.ALL_DAMAGE_PROTECTION) == 5
                    && helm.getEnchantmentLevel(net.minecraft.world.item.enchantment.Enchantments.BLAST_PROTECTION) == 5,
                    "Stormforged armor has Protection V and Blast Protection V built in", null);
            check(MysticalBees.STORMFORGED_AXE.get().getDefaultInstance().getEnchantmentLevel(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS) == 5,
                    "Stormforged Battleaxe has Sharpness V built in", null);
            check(MysticalBees.STORMFORGED_SHOVEL.get().getDefaultInstance().getEnchantmentLevel(net.minecraft.world.item.enchantment.Enchantments.BLOCK_FORTUNE) == 3,
                    "Stormforged Spade has Fortune III built in", null);
            check(MysticalBees.STORMFORGED_BOW.get().getDefaultInstance().getEnchantmentLevel(net.minecraft.world.item.enchantment.Enchantments.POWER_ARROWS) == 5,
                    "Stormforged Longbow has Power V built in", null);
            check(com.aof.mysticalbees.storm.StormAbilities.isMagicPublic(level.damageSources().magic()),
                    "Magic damage counts for the armor's magic resistance", null);
            fp.setItemSlot(EquipmentSlot.HEAD, helm);
            fp.setItemSlot(EquipmentSlot.CHEST, MysticalBees.STORMFORGED_CHESTPLATE.get().getDefaultInstance());
            fp.setItemSlot(EquipmentSlot.LEGS, MysticalBees.STORMFORGED_LEGGINGS.get().getDefaultInstance());
            fp.setItemSlot(EquipmentSlot.FEET, MysticalBees.STORMFORGED_BOOTS.get().getDefaultInstance());
            double kb = fp.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE);
            check(kb >= 0.99, "Full Stormforged set gives full knockback resistance", "got " + kb);
        } finally {
            for (EquipmentSlot sl : EquipmentSlot.values()) fp.setItemSlot(sl, saved[sl.ordinal()]);
            reset(fp);
        }
    }

    private static void reset(FakePlayer fp) {
        fp.getPersistentData().remove("mysticalbees_weapon_cd");
        fp.getPersistentData().remove("mysticalbees_armor_cd");
    }

    /** Productive Bees calls, kept apart so this class loads without it. */
    static final class PBBees {
        static boolean known(String id) {
            return cy.jdkdigital.productivebees.setup.BeeReloadListener.INSTANCE.getData(id) != null;
        }
        static void setType(Bee bee, String id) {
            ((cy.jdkdigital.productivebees.common.entity.bee.ConfigurableBee) bee).setBeeType(id);
        }
    }
}
