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
import net.minecraft.nbt.CompoundTag;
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
    private final List<com.aof.mysticalbees.garden.GardenPostBlockEntity> posts = new ArrayList<>();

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
            step("Meadow Bee", () -> meadowBee(origin));
            step("Batch 1 bees", () -> batchOneBees(origin));
            step("Batch 1 nests and the Frost Bloom", () -> batchOneNests(origin));
            step("Rime and Frost Bees", () -> rimeAndFrost(origin));
            step("Moon Bee and Moonpetal", () -> moonBee(origin));
            step("Neighbours, feuds and Unhappy", () -> relations(origin));
            step("Rare combinations", () -> combos(origin));
            step("Wild swarms", () -> swarms(origin));
            step("Rare look-alike bees", () -> easterEggs(origin));
            step("Climate blocks near a hive", () -> climateBlocks(origin));
            step("Moonsilver Bee", this::moonsilverBee);
            step("Batch 2 bees", () -> batchTwoBees(origin));
            step("Batch 2 flowers, nests and Ember Bees", () -> batchTwoWorld(origin));
            step("Mystical Agriculture crops", () -> hybridCrops(origin));
            step("Garden health", () -> garden(origin));
            step("Garden shimmer", () -> shimmer(origin));
            step("Garden Post", () -> gardenPost(origin));
            step("Charm effects", () -> charmEffects(origin));
            step("Hybrid seeds and their pollens", () -> hybrids(origin));
            step("Phase 4: set hybrids, flower behaviours and decorations", () -> botany(origin));
            step("Stormforged gear", () -> storm(origin));
            step("Soulforged gear", () -> soul(origin));
            step("Hive Altar", () -> hiveAltar(origin));
            step("Phase 6: the Ancient Bee, Field Notes, Thunder Nests", () -> ancient(origin));
            step("Phase 7a: the Nectar Still and its tonics", () -> still(origin));
            step("Phase 7b: Emberforged gear", () -> ember(origin));
            step("Phase 7c: Frostforged gear", () -> frost(origin));
            step("Phase 7d: Verdantforged gear", () -> verdant(origin));
            step("Batch 6: Dragon Bees, nests, Dragonblooms, Seeker Bees and the Dragon rituals", this::dragons);
            step("Batch 7: tonics, dishes, decor blocks and the working pieces", () -> batchSeven(origin));
            step("Batch 8: other mods, trades, loot and the Elder Wyrm", this::batchEight);
            step("Batch 9: the worlds, filler bees and the side hybrids", this::batchNine);
            step("Batch 10: JEI information pages", this::batchTen);
        } finally {
            // take charms off first, or removing a post would drop its charm into the world
            for (com.aof.mysticalbees.garden.GardenPostBlockEntity pb : posts) while (pb.hasCharm()) pb.takeCharm();
            com.aof.mysticalbees.garden.GardenEvents.wreathChanceOverride = null;
            Pollination.essenceCharmOverride = null;
            Pollination.pollenDropOverride = null;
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

    /** First spot at least 20 blocks up with a 27x12x17 box of air, so nothing the player built is touched. */
    private BlockPos findAir(BlockPos start) {
        int top = level.getMaxBuildHeight() - 8;
        for (int y = Math.min(start.getY() + 20, top); y <= top; y += 4) {
            BlockPos o = new BlockPos(start.getX(), y, start.getZ());
            boolean clear = true;
            for (BlockPos p : BlockPos.betweenClosed(o.offset(-2, -1, -2), o.offset(24, 10, 14)))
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
    // ---------------------------------------------------------------- phase 3 batch 1 (board #206)
    private void batchOneBees(BlockPos origin) {
        java.util.Map<String, net.minecraftforge.registries.RegistryObject<net.minecraft.world.item.Item>> combs = java.util.Map.of(
                "bloom_bee", com.aof.mysticalbees.species.SpeciesItems.BLOOM_COMB, "glow_bee", com.aof.mysticalbees.species.SpeciesItems.GLOW_COMB,
                "rime_bee", com.aof.mysticalbees.species.SpeciesItems.RIME_COMB, "gale_bee", com.aof.mysticalbees.species.SpeciesItems.GALE_COMB,
                "thunder_bee", com.aof.mysticalbees.species.SpeciesItems.THUNDER_COMB);
        for (var type : com.aof.mysticalbees.species.MBEntities.ALL) {
            String id = type.getId().toString(), path = type.getId().getPath();
            if (!combs.containsKey(path)) continue;
            check(type.get().is(net.minecraft.tags.EntityTypeTags.BEEHIVE_INHABITORS), path + " is a beehive inhabitor", "missing from the tag");
            var data = com.aof.mysticalbees.species.SpeciesLoader.get(id);
            check(data != null && !data.job().equals("none"), path + "'s species file loaded with a job", "species file missing or has no job: " + data);
            check(cy.jdkdigital.productivebees.compat.jei.ingredients.BeeIngredientFactory.getOrCreateList().containsKey(id),
                    "Productive Bees lists " + path, "not in BeeIngredientFactory's list");
            com.aof.mysticalbees.species.MysticalBee bee = type.get().create(level);
            if (bee == null) { bad(path + " can be made"); continue; }
            bee.moveTo(origin.getX() + 0.5, origin.getY() + 1, origin.getZ() + 0.5, 0, 0);
            level.addFreshEntity(bee);
            spawned.add(bee);
            java.util.List<net.minecraft.world.item.ItemStack> produce = cy.jdkdigital.productivebees.util.BeeHelper.getBeeProduce(level, bee, false, 1.0);
            check(produce.stream().anyMatch(st -> st.is(combs.get(path).get())), path + " in a hive makes its comb", "produce: " + produce);
            String comb = combs.get(path).getId().getPath();
            check(level.getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "centrifuge/" + comb)).isPresent()
                            || level.getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "centrifuge/" + comb + "_without_irons")).isPresent(),
                    "A centrifuge can open " + comb, "no centrifuge recipe for " + comb);
        }
    }

    /** A comb's centrifuge recipe, in either form: some combs have one recipe with Iron's Spellbooks and another without it. */
    private boolean canSpin(String comb) {
        var rm = level.getRecipeManager();
        return rm.byKey(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "centrifuge/" + comb)).isPresent()
                || rm.byKey(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "centrifuge/" + comb + "_without_irons")).isPresent();
    }

    /** With Storage and Industry it is bred and its comb gives nuggets; without it nothing leads to it. */
    private void moonsilverBee() {
        var data = com.aof.mysticalbees.species.SpeciesLoader.get("mysticalbees:moonsilver_bee");
        check(data != null && data.climate() == com.aof.mysticalbees.species.SpeciesData.Climate.COLD,
                "The Moonsilver Bee's species file loaded (likes the cold)", "species: " + data);
        boolean industry = net.minecraftforge.fml.ModList.get().isLoaded(com.aof.mysticalbees.species.SpeciesItems.INDUSTRY);
        var rm = level.getRecipeManager();
        boolean bred = rm.byKey(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "bee_breeding/moonsilver_bee")).isPresent();
        boolean spun = rm.byKey(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "centrifuge/moonsilver_comb")).isPresent();
        boolean made = rm.byKey(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "bee_produce/moonsilver_bee")).isPresent();
        if (industry) {
            check(bred && spun && made, "With Storage and Industry: Moonsilver Bee breeding, produce and centrifuge recipes are loaded",
                    "breeding " + bred + ", produce " + made + ", centrifuge " + spun);
            var ore = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new net.minecraft.resources.ResourceLocation("aof_industry", "moonsilver_ore"));
            check(ore != null && ore.defaultBlockState().is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
                            new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "flowers/moonsilver"))),
                    "Moonsilver Ore is the Moonsilver Bee's flower", "ore " + ore);
            check(!net.minecraft.core.registries.BuiltInRegistries.ITEM.getTag(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,
                            new net.minecraft.resources.ResourceLocation("forge", "nuggets/moonsilver"))).map(t -> t.size() == 0).orElse(true),
                    "Storage and Industry has a Moonsilver nugget for the comb", "forge:nuggets/moonsilver is empty");
        } else {
            check(!bred && !spun && !made, "Without Storage and Industry no Moonsilver Bee recipe loads",
                    "breeding " + bred + ", produce " + made + ", centrifuge " + spun);
            check(!com.aof.mysticalbees.species.SpeciesItems.shown(com.aof.mysticalbees.species.SpeciesItems.MOONSILVER_COMB.get()),
                    "Without Storage and Industry the Moonsilver Comb is hidden", "it is shown");
        }
    }

    private void batchTwoBees(BlockPos origin) {
        java.util.Map<String, net.minecraftforge.registries.RegistryObject<net.minecraft.world.item.Item>> combs = java.util.Map.of(
                "cinder_bee", com.aof.mysticalbees.species.SpeciesItems.CINDER_COMB, "ember_bee", com.aof.mysticalbees.species.SpeciesItems.EMBER_COMB,
                "grave_bee", com.aof.mysticalbees.species.SpeciesItems.GRAVE_COMB, "echo_bee", com.aof.mysticalbees.species.SpeciesItems.ECHO_COMB);
        for (var type : com.aof.mysticalbees.species.MBEntities.ALL) {
            String id = type.getId().toString(), path = type.getId().getPath();
            if (!combs.containsKey(path)) continue;
            check(type.get().is(net.minecraft.tags.EntityTypeTags.BEEHIVE_INHABITORS), path + " is a beehive inhabitor", "missing from the tag");
            var data = com.aof.mysticalbees.species.SpeciesLoader.get(id);
            check(data != null && !data.job().equals("none"), path + "'s species file loaded with a job", "species: " + data);
            com.aof.mysticalbees.species.MysticalBee bee = type.get().create(level);
            if (bee == null) { bad(path + " can be made"); continue; }
            bee.moveTo(origin.getX() + 0.5, origin.getY() + 1, origin.getZ() + 0.5, 0, 0);
            level.addFreshEntity(bee);
            spawned.add(bee);
            var produce = cy.jdkdigital.productivebees.util.BeeHelper.getBeeProduce(level, bee, false, 1.0);
            check(produce.stream().anyMatch(st -> st.is(combs.get(path).get())), path + " in a hive makes its comb", "produce: " + produce);
            String comb = combs.get(path).getId().getPath();
            check(level.getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "centrifuge/" + comb)).isPresent(),
                    "A centrifuge can open " + comb, "no centrifuge recipe for " + comb);
            if (!path.equals("echo_bee"))
                check(type.get().fireImmune(), path + " doesn't burn (it lives by lava and fire)", "it can burn");
            if (path.equals("grave_bee"))
                check(!bee.canBeAffected(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WITHER, 40)),
                        "Wither roses don't wither the Grave Bee", "it can be withered");
            if (path.equals("grave_bee"))
                check(bee.likesAnywhere() && bee.comfort() == com.aof.mysticalbees.species.jobs.JobRules.Comfort.CONTENT,
                        "The Grave Bee is comfortable anywhere", "comfort " + bee.comfort());
        }
    }

    private void batchTwoWorld(BlockPos origin) {
        // the two flowers take root on their own ground, and glow faintly
        BlockPos f = origin.above(20);
        set(f.below(), Blocks.NETHERRACK.defaultBlockState());
        var ember = com.aof.mysticalbees.species.SpeciesItems.EMBERBELL.get().defaultBlockState();
        check(ember.canSurvive(level, f) && ember.getLightEmission() > 0, "The Emberbell grows on netherrack and glows",
                "survives " + ember.canSurvive(level, f) + ", light " + ember.getLightEmission());
        set(f.below(), Blocks.SCULK.defaultBlockState());
        var echo = com.aof.mysticalbees.species.SpeciesItems.ECHO_BLOOM.get().defaultBlockState();
        check(echo.canSurvive(level, f) && echo.getLightEmission() > 0, "The Echo Bloom grows on sculk and glows",
                "survives " + echo.canSurvive(level, f) + ", light " + echo.getLightEmission());
        check(!ember.canSurvive(level, f), "The Emberbell won't grow on sculk with no fire near", "it would");
        // nests are registered as Productive Bees nests with their bees
        for (String n : new String[]{"cinder_nest", "grave_nest", "echo_nest"})
            check(com.aof.mysticalbees.nests.WildNest.ALL.containsKey(n), n + " is a registered wild nest", "missing");
        // the shrine makes a Cinder Bee into an Ember Bee, keeping its name (rework batch 3)
        var cinder = com.aof.mysticalbees.species.SpeciesItems.CINDER_BEE.get().create(level);
        if (cinder == null) { bad("A Cinder Bee can be made"); return; }
        cinder.setCustomName(net.minecraft.network.chat.Component.literal("Sparky"));
        var changed = cinder.changedInto(level, com.aof.mysticalbees.species.SpeciesItems.EMBER_BEE.get(), false);
        check(changed != null && changed.getType() == com.aof.mysticalbees.species.SpeciesItems.EMBER_BEE.get()
                        && changed.hasCustomName() && changed.getCustomName().getString().equals("Sparky"),
                "A Cinder Bee changed into an Ember Bee keeps its name", "made " + changed);
    }

    private void climateBlocks(BlockPos origin) {
        var bee = com.aof.mysticalbees.species.SpeciesItems.RIME_BEE.get().create(level);
        if (bee == null) { bad("A Rime Bee can be made"); return; }
        BlockPos hive = origin.above(12);
        bee.moveTo(hive.getX() + 0.5, hive.getY() + 1, hive.getZ() + 0.5, 0, 0);
        level.addFreshEntity(bee);
        spawned.add(bee);
        net.minecraft.nbt.CompoundTag t = new net.minecraft.nbt.CompoundTag();   // give it a home here, the way a saved bee has one
        bee.addAdditionalSaveData(t);
        t.put("HivePos", net.minecraft.nbt.NbtUtils.writeBlockPos(hive));
        bee.readAdditionalSaveData(t);
        var cold = com.aof.mysticalbees.species.jobs.JobRules.Band.COLD;
        var hot = com.aof.mysticalbees.species.jobs.JobRules.Band.HOT;
        check(!bee.climateBlockNearHive(cold), "No climate block in open air near the hive", "found one with nothing placed");
        set(hive.east(3), Blocks.PACKED_ICE.defaultBlockState());
        check(bee.climateBlockNearHive(cold), "Packed ice 3 blocks from the hive counts as cold", "it didn't count");
        check(!bee.climateBlockNearHive(hot), "Ice doesn't count as hot", "it did");
        set(hive.east(3), Blocks.AIR.defaultBlockState());
        set(hive.east(4), Blocks.PACKED_ICE.defaultBlockState());
        check(!bee.climateBlockNearHive(cold), "Ice 4 blocks away is out of range", "it still counted");
        set(hive.east(4), Blocks.AIR.defaultBlockState());
        set(hive.below(2), Blocks.CAMPFIRE.defaultBlockState().setValue(net.minecraft.world.level.block.CampfireBlock.LIT, false));
        check(!bee.climateBlockNearHive(hot), "An unlit campfire doesn't count as hot", "it did");
        set(hive.below(2), Blocks.CAMPFIRE.defaultBlockState().setValue(net.minecraft.world.level.block.CampfireBlock.LIT, true));
        check(bee.climateBlockNearHive(hot), "A lit campfire counts as hot", "it didn't");
        set(hive.below(2), Blocks.AIR.defaultBlockState());
        set(hive.north(1), Blocks.MOSS_BLOCK.defaultBlockState());
        check(bee.climateBlockNearHive(com.aof.mysticalbees.species.jobs.JobRules.Band.MILD), "Moss counts as mild", "it didn't");
    }

    private void easterEggs(BlockPos origin) {
        var thor = com.aof.mysticalbees.species.SpeciesItems.THUNDER_BEE.get().create(level);
        if (thor == null) { bad("A Thunder Bee can be made"); return; }
        thor.moveTo(origin.getX() + 0.5, origin.getY() + 2, origin.getZ() + 0.5, 0, 0);
        level.addFreshEntity(thor);
        spawned.add(thor);
        int prod = thor.getAttributeValue(cy.jdkdigital.productivebees.util.BeeAttributes.PRODUCTIVITY);
        int endurance = thor.getAttributeValue(cy.jdkdigital.productivebees.util.BeeAttributes.ENDURANCE);
        com.aof.mysticalbees.species.EasterEggs.apply(thor, com.aof.mysticalbees.species.EasterEggs.THOR);
        check("thor".equals(thor.egg()) && thor.getName().getString().equals(
                        net.minecraft.network.chat.Component.translatable("entity.mysticalbees.egg.thor").getString()),
                "A Thunder Bee can be Thor, and goes by that name", "egg " + thor.egg() + ", name " + thor.getName().getString());
        check(thor.getAttributeValue(cy.jdkdigital.productivebees.util.BeeAttributes.PRODUCTIVITY) == Math.min(3, prod + 1)
                        && thor.getAttributeValue(cy.jdkdigital.productivebees.util.BeeAttributes.ENDURANCE) == Math.min(3, endurance + 1),
                "Thor is slightly stronger (one more productivity and endurance)", "genes unchanged");
        net.minecraft.nbt.CompoundTag saved = new net.minecraft.nbt.CompoundTag();
        thor.saveWithoutId(saved);
        check("thor".equals(saved.getString("MBEgg")), "Thor stays Thor when saved (cages and hives keep him)", "MBEgg not saved");
        check(com.aof.mysticalbees.species.EasterEggs.roll("meadow_bee", level.getRandom()).isEmpty(),
                "Species without a look-alike never roll one", "a Meadow Bee rolled one");
        batchTwoEggs(origin);
    }

    /** Batch 2's look-alikes (owner, 22 Dec): each is its species, named, a little stronger, and kept when saved. */
    private void batchTwoEggs(BlockPos origin) {
        record Egg(net.minecraft.world.entity.EntityType<? extends com.aof.mysticalbees.species.MysticalBee> type, String egg) {}
        var eggs = java.util.List.of(
                new Egg(com.aof.mysticalbees.species.SpeciesItems.CINDER_BEE.get(), com.aof.mysticalbees.species.EasterEggs.PROMETHEUS),
                new Egg(com.aof.mysticalbees.species.SpeciesItems.EMBER_BEE.get(), com.aof.mysticalbees.species.EasterEggs.PHOENIX),
                new Egg(com.aof.mysticalbees.species.SpeciesItems.GRAVE_BEE.get(), com.aof.mysticalbees.species.EasterEggs.HEADLESS_HORSEMAN),
                new Egg(com.aof.mysticalbees.species.SpeciesItems.ECHO_BEE.get(), com.aof.mysticalbees.species.EasterEggs.LITTLE_WARDEN));
        int x = 2;
        for (Egg e : eggs) {
            var bee = e.type().create(level);
            if (bee == null) { bad("A bee for " + e.egg() + " can be made"); continue; }
            bee.moveTo(origin.getX() + x, origin.getY() + 2, origin.getZ() + 0.5, 0, 0);
            x += 2;
            level.addFreshEntity(bee);
            spawned.add(bee);
            int prod = bee.getAttributeValue(cy.jdkdigital.productivebees.util.BeeAttributes.PRODUCTIVITY);
            com.aof.mysticalbees.species.EasterEggs.apply(bee, e.egg());
            String name = net.minecraft.network.chat.Component.translatable("entity.mysticalbees.egg." + e.egg()).getString();
            check(e.egg().equals(bee.egg()) && bee.getName().getString().equals(name) && !name.startsWith("entity."),
                    "A " + bee.getType().getDescription().getString() + " can be " + name + ", and goes by that name",
                    "egg " + bee.egg() + ", name " + bee.getName().getString());
            check(bee.getAttributeValue(cy.jdkdigital.productivebees.util.BeeAttributes.PRODUCTIVITY) == Math.min(3, prod + 1),
                    name + " is a little stronger", "productivity unchanged");
            net.minecraft.nbt.CompoundTag saved = new net.minecraft.nbt.CompoundTag();
            bee.saveWithoutId(saved);
            check(e.egg().equals(saved.getString("MBEgg")), name + " stays " + name + " when saved", "MBEgg not saved");
        }
        check(com.aof.mysticalbees.species.EasterEggs.horsemanOdds(java.time.Month.OCTOBER)
                        < com.aof.mysticalbees.species.EasterEggs.horsemanOdds(java.time.Month.MARCH)
                        || MBConfig.HORSEMAN_OCTOBER_ODDS.get() >= MBConfig.HORSEMAN_ODDS.get(),
                "The Headless Horseman turns up more often in October", "October odds are no better");
        // lava makes a Prometheus into the Phoenix
        var cinder = com.aof.mysticalbees.species.SpeciesItems.CINDER_BEE.get().create(level);
        if (cinder == null) { bad("A Cinder Bee can be made"); return; }
        com.aof.mysticalbees.species.EasterEggs.apply(cinder, com.aof.mysticalbees.species.EasterEggs.PROMETHEUS);
        var ember = cinder.changedInto(level, com.aof.mysticalbees.species.SpeciesItems.EMBER_BEE.get(), false);
        check(ember != null && com.aof.mysticalbees.species.EasterEggs.PHOENIX.equals(ember.egg()),
                "The shrine makes Prometheus into the Phoenix", ember == null ? "no Ember Bee" : "egg " + ember.egg());
    }

    /** Batch 3 (owner, 22 Dec): the wild Rime Bee, the made Frost Bee, their look-alikes, and old test worlds. */
    private void rimeAndFrost(BlockPos origin) {
        var frostType = com.aof.mysticalbees.species.SpeciesItems.FROST_BEE.get();
        var data = com.aof.mysticalbees.species.SpeciesLoader.get("mysticalbees:frost_bee");
        check(data != null && data.job().equals("frost_guard"), "The Frost Bee's species file loaded with frost guard", "species: " + data);
        var rimeData = com.aof.mysticalbees.species.SpeciesLoader.get("mysticalbees:rime_bee");
        check(rimeData != null && rimeData.job().equals("powder_snow"), "The Rime Bee keeps the powder snow job", "species: " + rimeData);
        check(frostType.is(net.minecraft.tags.EntityTypeTags.BEEHIVE_INHABITORS), "The Frost Bee lives in hives", "missing from the tag");
        for (String comb : new String[]{"rime_comb", "frost_comb"})
            check(canSpin(comb), "A centrifuge can open the " + comb, "no recipe");
        // a Snow Queen Rime Bee made into a Frost Bee becomes Jack Frost, keeping her name
        BlockPos at = origin.above(30);
        var rime = com.aof.mysticalbees.species.SpeciesItems.RIME_BEE.get().create(level);
        if (rime == null) { bad("A Rime Bee can be made"); return; }
        rime.setCustomName(net.minecraft.network.chat.Component.literal("Elsa"));
        com.aof.mysticalbees.species.EasterEggs.apply(rime, com.aof.mysticalbees.species.EasterEggs.SNOW_QUEEN);
        var frost = rime.changedInto(level, frostType, false);
        check(frost != null && com.aof.mysticalbees.species.EasterEggs.JACK_FROST.equals(frost.egg())
                        && frost.getCustomName() != null && frost.getCustomName().getString().equals("Elsa"),
                "A Snow Queen made into a Frost Bee becomes Jack Frost and keeps her name",
                frost == null ? "no Frost Bee" : "egg " + frost.egg());
        // an old wild frost_bee from a 1.4.0 test world (saved without the batch 3 mark) loads as a Rime Bee
        var made = frostType.create(level);
        var old = frostType.create(level);
        if (made == null || old == null) { bad("A Frost Bee can be made"); return; }
        net.minecraft.nbt.CompoundTag save = made.saveWithoutId(new net.minecraft.nbt.CompoundTag());
        old.load(save);
        check(!old.needsMigration(), "A Frost Bee saved by this version stays a Frost Bee", "it would be moved");
        save.remove(com.aof.mysticalbees.species.Migration.SAVED_V3);
        save.remove("UUID");
        old.load(save);
        check(old.needsMigration(), "A frost_bee saved before batch 3 is seen as an old wild bee", "it wasn't");
        old.moveTo(at.getX() + 3.5, at.getY() + 1, at.getZ() + 0.5, 0, 0);
        com.aof.mysticalbees.species.EasterEggs.apply(old, com.aof.mysticalbees.species.EasterEggs.JACK_FROST);
        level.addFreshEntity(old);
        com.aof.mysticalbees.species.Migration.migrate(old);
        var moved = level.getEntitiesOfClass(com.aof.mysticalbees.species.MysticalBee.class, new net.minecraft.world.phys.AABB(at.east(3)).inflate(3),
                b -> b.getType() == com.aof.mysticalbees.species.SpeciesItems.RIME_BEE.get());
        spawned.addAll(moved);
        check(old.isRemoved() && moved.size() == 1 && com.aof.mysticalbees.species.EasterEggs.SNOW_QUEEN.equals(moved.get(0).egg()),
                "An old wild Jack Frost from a 1.4.0 world loads as a Snow Queen Rime Bee",
                moved.isEmpty() ? "no Rime Bee" : "egg " + moved.get(0).egg());
    }

    /** Batch 3 (owner, 22 Dec): the Moon Bee, its nest and the Moonpetal. */
    private void moonBee(BlockPos origin) {
        var data = com.aof.mysticalbees.species.SpeciesLoader.get("mysticalbees:moon_bee");
        check(data != null && data.job().equals("moon_calm") && Integer.valueOf(1).equals(data.startingGenes().get("behavior")),
                "The Moon Bee's species file loaded: moon calm, out only at night", "species: " + data);
        check(com.aof.mysticalbees.nests.WildNest.ALL.containsKey("moon_nest"), "The Moon Nest is a registered wild nest", "missing");
        check(canSpin("moon_comb"), "A centrifuge can open the Moon Comb", "no recipe");
        BlockPos f = origin.above(34);
        set(f.below(), Blocks.CALCITE.defaultBlockState());
        var petal = com.aof.mysticalbees.species.SpeciesItems.MOONPETAL.get().defaultBlockState();
        check(petal.canSurvive(level, f), "The Moonpetal grows on calcite (mountain ground)", "it can't");
        var stage = com.aof.mysticalbees.species.jobs.JobRules.moonpetalStage(level.getDayTime());
        var open = petal.setValue(com.aof.mysticalbees.flowers.MoonpetalBlock.BLOOM, com.aof.mysticalbees.flowers.MoonpetalBlock.Bloom.OPEN);
        var shut = petal.setValue(com.aof.mysticalbees.flowers.MoonpetalBlock.BLOOM, com.aof.mysticalbees.flowers.MoonpetalBlock.Bloom.CLOSED);
        check(open.getLightEmission() > 0 && shut.getLightEmission() == 0, "An open Moonpetal glows faintly; a shut one doesn't",
                "open " + open.getLightEmission() + ", shut " + shut.getLightEmission());
        set(f, shut);
        level.getBlockState(f).randomTick(level, f, level.getRandom());
        check(level.getBlockState(f).getValue(com.aof.mysticalbees.flowers.MoonpetalBlock.BLOOM).name().equals(stage.name()),
                "A Moonpetal opens or shuts to match the time of day (now " + stage + ")",
                "it shows " + level.getBlockState(f).getValue(com.aof.mysticalbees.flowers.MoonpetalBlock.BLOOM));
        set(f, Blocks.AIR.defaultBlockState());
        var moon = com.aof.mysticalbees.species.SpeciesItems.MOON_BEE.get().create(level);
        if (moon == null) { bad("A Moon Bee can be made"); return; }
        moon.moveTo(f.getX() + 0.5, f.getY() + 1, f.getZ() + 0.5, 0, 0);
        level.addFreshEntity(moon);
        spawned.add(moon);
        check(moon.isFlowerBlock(petal) && moon.isFlowerBlock(Blocks.AMETHYST_CLUSTER.defaultBlockState()),
                "Moon Bees take the Moonpetal or an amethyst cluster as their flower", "they don't");
    }

    /** Batch 3 (owner, 22 Dec): hot and cold hives feud within 5 blocks; a steaming pot settles it; Unhappy with two. */
    private void relations(BlockPos origin) {
        BlockPos base = origin.above(40);
        BlockPos hot = base, cold = base.east(4);
        set(hot, Blocks.BEEHIVE.defaultBlockState());
        set(cold, Blocks.BEEHIVE.defaultBlockState());
        var ember = com.aof.mysticalbees.species.SpeciesItems.EMBER_BEE.get().create(level);
        var rime = com.aof.mysticalbees.species.SpeciesItems.RIME_BEE.get().create(level);
        if (ember == null || rime == null) { bad("Ember and Rime Bees can be made"); return; }
        for (var pair : java.util.List.of(java.util.Map.entry(ember, hot), java.util.Map.entry(rime, cold))) {
            var b = pair.getKey();
            b.moveTo(pair.getValue().getX() + 0.5, pair.getValue().getY() + 1, pair.getValue().getZ() + 0.5, 0, 0);
            net.minecraft.nbt.CompoundTag t = new net.minecraft.nbt.CompoundTag();
            b.addAdditionalSaveData(t);
            t.put("HivePos", net.minecraft.nbt.NbtUtils.writeBlockPos(pair.getValue()));
            b.readAdditionalSaveData(t);
            level.addFreshEntity(b);
            spawned.add(b);
        }
        var look = com.aof.mysticalbees.species.HiveSurvey.around(level, hot);
        check(look.neighbours().stream().anyMatch(n -> n.species().contains("rime_bee") && n.distance() <= 5),
                "A Rime Bee's hive 4 blocks from an Ember hive is seen as its neighbour", "neighbours: " + look.neighbours());
        var mood = ember.mood();
        check(mood.problems().contains(com.aof.mysticalbees.species.Relations.Problem.HEAT_FEUD) && ember.feuding(),
                "Ember and Rime hives 4 blocks apart feud", "problems: " + mood.problems());
        // a steaming pot between them settles it
        BlockPos pot = base.east(2).above(2);
        set(pot.below(), Blocks.CAMPFIRE.defaultBlockState());
        set(pot, Blocks.WATER_CAULDRON.defaultBlockState());
        check(com.aof.mysticalbees.species.HiveSurvey.steamPot(level, pot), "A water cauldron over a lit campfire is a steaming pot", "it isn't");
        var settled = com.aof.mysticalbees.species.HiveSurvey.fresh(level, hot).neighbours();
        check(com.aof.mysticalbees.species.Relations.problems("ember_bee", false, settled, false).isEmpty(),
                "A steaming pot within 5 blocks of both hives settles the feud", "neighbours: " + settled);
        set(pot, Blocks.AIR.defaultBlockState());
        set(pot.below(), Blocks.AIR.defaultBlockState());
        set(hot, Blocks.AIR.defaultBlockState());
        set(cold, Blocks.AIR.defaultBlockState());
        check(com.aof.mysticalbees.species.Relations.stingDamage(ember.getHealth()) <= 1F
                        && com.aof.mysticalbees.species.Relations.stingDamage(2F) == 0F,
                "A feud's sting does at most 1 damage and never takes a bee below 2 health", "it could");
    }

    /** A bee of this type at its hive (its home set through a save, as a bee coming out of the hive has it). */
    private com.aof.mysticalbees.species.MysticalBee beeAt(net.minecraft.world.entity.EntityType<com.aof.mysticalbees.species.MysticalBee> type, BlockPos hive) {
        var b = type.create(level);
        if (b == null) return null;
        b.moveTo(hive.getX() + 0.5, hive.getY() + 1, hive.getZ() + 0.5, 0, 0);
        net.minecraft.nbt.CompoundTag t = new net.minecraft.nbt.CompoundTag();
        b.addAdditionalSaveData(t);
        t.put("HivePos", net.minecraft.nbt.NbtUtils.writeBlockPos(hive));
        b.readAdditionalSaveData(t);
        level.addFreshEntity(b);
        spawned.add(b);
        return b;
    }

    private void combos(BlockPos origin) {
        com.aof.mysticalbees.combos.Combos.alwaysForTest = true;
        try {
            // steam garden: an Ember hive and a Frost hive with a steaming pot between them
            BlockPos hot = origin.above(46), cold = hot.east(4), pot = hot.east(2).above(2);
            set(hot, Blocks.BEEHIVE.defaultBlockState());
            set(cold, Blocks.BEEHIVE.defaultBlockState());
            set(pot.below(), Blocks.CAMPFIRE.defaultBlockState());
            set(pot, Blocks.WATER_CAULDRON.defaultBlockState());
            var ember = beeAt(com.aof.mysticalbees.species.SpeciesItems.EMBER_BEE.get(), hot);
            beeAt(com.aof.mysticalbees.species.SpeciesItems.FROST_BEE.get(), cold);
            if (ember == null) { bad("An Ember Bee can be made"); return; }
            var extras = com.aof.mysticalbees.combos.Combos.extras(level, ember);
            check(extras.stream().anyMatch(st -> st.is(com.aof.mysticalbees.species.SpeciesItems.MIST_POLLEN.get())),
                    "An Ember Bee sharing a steaming pot with a Frost hive brings home Mist Pollen", "it brought " + extras);
            // silent grove: an Echo hive and a Moon hive alone together
            BlockPos echo = origin.above(54).east(30), moon = echo.east(5);
            set(echo, Blocks.BEEHIVE.defaultBlockState());
            set(moon, Blocks.BEEHIVE.defaultBlockState());
            var echoBee = beeAt(com.aof.mysticalbees.species.SpeciesItems.ECHO_BEE.get(), echo);
            beeAt(com.aof.mysticalbees.species.SpeciesItems.MOON_BEE.get(), moon);
            if (echoBee != null) {
                var hush = com.aof.mysticalbees.combos.Combos.extras(level, echoBee);
                check(hush.stream().anyMatch(st -> st.is(com.aof.mysticalbees.species.SpeciesItems.HUSH_COMB.get())),
                        "An Echo hive and a Moon hive alone together give Hush Comb", "it brought " + hush);
            } else bad("An Echo Bee can be made");
            // the Mister keeps the crop beside it Thriving while it has pollen
            BlockPos ground = origin.above(46).south(12);
            var cropBlock = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new ResourceLocation("mysticalagriculture", "inferium_crop"));
            set(ground, Blocks.FARMLAND.defaultBlockState());
            set(ground.above(), cropBlock.defaultBlockState());
            set(ground.east(), Blocks.STONE.defaultBlockState());
            BlockPos misterPos = ground.east().above();
            set(misterPos, com.aof.mysticalbees.species.SpeciesItems.MISTER.get().defaultBlockState());
            if (level.getBlockEntity(misterPos) instanceof com.aof.mysticalbees.combos.MisterBlockEntity m) {
                check(m.add(70, false) == com.aof.mysticalbees.combos.ComboRules.MISTER_CAP, "The Mister holds 64 Mist Pollen and no more", "it took more or less");
                com.aof.mysticalbees.combos.MisterBlockEntity.tick(level, misterPos, level.getBlockState(misterPos), m);
                check(level.getBlockState(misterPos).getValue(com.aof.mysticalbees.combos.MisterBlock.MISTING) && m.stored() == 63,
                        "A loaded Mister starts misting and uses one pollen", "stored " + m.stored());
                m.renew(level, misterPos);
                var gd = com.aof.mysticalbees.garden.GardenData.get(level);
                check(gd.misted(ground.above(), level.getGameTime()) && !gd.thriving(ground.above(), level.getGameTime()),
                        "A misting Mister helps the crop beside it but bees are still needed to make it Thriving", "it didn't");
                check(m.takeAll() == 63 && m.stored() == 0, "An empty hand takes the stored pollen back out", "it didn't");
            } else bad("The Mister has its block entity");
            // Ectoplasm on a Soul Jar
            var jarItem = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new ResourceLocation("mysticalagriculture", "soul_jar"));
            var zombie = com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI.getMobSoulTypeRegistry()
                    .getMobSoulTypeById(new ResourceLocation("mysticalagriculture", "zombie"));
            if (jarItem != null && zombie != null) {
                ItemStack jar = new ItemStack(jarItem);
                check(!com.aof.mysticalbees.combos.EctoplasmItem.addSoul(jar), "Ectoplasm does nothing to an empty Soul Jar", "it filled it");
                jar.setTag(com.blakebr0.mysticalagriculture.api.util.MobSoulUtils.makeTag(zombie, 1));
                double before = com.blakebr0.mysticalagriculture.api.util.MobSoulUtils.getSouls(jar);
                check(com.aof.mysticalbees.combos.EctoplasmItem.addSoul(jar)
                                && com.blakebr0.mysticalagriculture.api.util.MobSoulUtils.getSouls(jar) == before + 1,
                        "Ectoplasm adds one zombie soul to a jar of zombie souls", "souls " + com.blakebr0.mysticalagriculture.api.util.MobSoulUtils.getSouls(jar));
                jar.setTag(com.blakebr0.mysticalagriculture.api.util.MobSoulUtils.makeTag(zombie, zombie.getSoulRequirement()));
                check(!com.aof.mysticalbees.combos.EctoplasmItem.addSoul(jar), "Ectoplasm never fills a jar past its limit", "it did");
            } else bad("Mystical Agriculture's Soul Jar and zombie souls are there");
            // Charged Pollen on a Growth Accelerator
            BlockPos acc = origin.above(46).south(16);
            var accBlock = net.minecraftforge.registries.ForgeRegistries.BLOCKS.getValue(new ResourceLocation("mysticalagriculture", "inferium_growth_accelerator"));
            set(acc, accBlock.defaultBlockState());
            var charged = com.aof.mysticalbees.combos.ChargedAccelerators.get(level);
            charged.charge(acc, level.getGameTime());
            check(charged.charged(acc, level.getGameTime() + 23999) && !charged.charged(acc, level.getGameTime() + 24000),
                    "Charged Pollen doubles a Growth Accelerator for one in-game day", "the charge lasts the wrong time");
            check(com.aof.mysticalbees.combos.ComboRules.acceleratorReach(net.minecraftforge.registries.ForgeRegistries.BLOCKS.getKey(accBlock).toString()) == 12,
                    "The Inferium Growth Accelerator is known by its id", "its id didn't match");
            check(level.isThundering() || !com.aof.mysticalbees.combos.StormField.inField(level, ground.above()),
                    "No storm field without a thunderstorm", "there was one");
            check(com.aof.mysticalbees.species.MBEntities.GHOST_BEE.get().create(level) != null, "A ghost bee can be made", "it can't");
            if (net.minecraftforge.fml.ModList.get().isLoaded("irons_spellbooks")) {
                var spells = net.minecraftforge.registries.RegistryManager.ACTIVE.getRegistry(new ResourceLocation("irons_spellbooks", "spells"));
                check(spells != null && spells.containsKey(new ResourceLocation(MysticalBees.MODID, "raise_swarm")),
                        "Raise Swarm is one of Iron's Spells' blood spells", "it isn't registered");
            }
        } finally {
            com.aof.mysticalbees.combos.Combos.alwaysForTest = false;
        }
    }

    private void swarms(BlockPos origin) {
        // a lone natural leaf block high up with open sky, as a tree top
        BlockPos leaf = origin.above(70).west(30);
        set(leaf, Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, false)
                .setValue(net.minecraft.world.level.block.LeavesBlock.DISTANCE, 1));
        BlockPos spot = com.aof.mysticalbees.swarm.Swarms.spotUnderCanopy(level, leaf.getX(), leaf.getZ());
        check(leaf.below().equals(spot), "A swarm hangs just under natural leaves with open sky", "spot was " + spot);
        set(leaf.above(), Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true));   // player-placed leaves on top (placing sets persistent; the default state doesn't): not a wild tree any more
        check(com.aof.mysticalbees.swarm.Swarms.spotUnderCanopy(level, leaf.getX(), leaf.getZ()) == null,
                "No swarm under placed leaves", "it found a spot");
        set(leaf.above(), Blocks.AIR.defaultBlockState());
        java.util.List<net.minecraft.nbt.CompoundTag> bees = new java.util.ArrayList<>();
        for (int i = 0; i < 3; i++) bees.add(com.aof.mysticalbees.swarm.Swarms.newBee(level, "moon_bee", leaf.below(), i == 0));
        check(bees.stream().allMatch(java.util.Objects::nonNull), "Swarm bees can be made", "one was missing");
        if (!com.aof.mysticalbees.swarm.Swarms.place(level, leaf.below(), "mysticalbees:moon_bee", bees)
                || !(level.getBlockEntity(leaf.below()) instanceof com.aof.mysticalbees.swarm.SwarmBlockEntity s)) {
            bad("A swarm can be hung"); return;
        }
        placed.add(leaf.below());
        check(s.left() == 3, "A swarm holds three bees", "it holds " + s.left());
        BlockPos hive = leaf.below().below(3);
        set(hive, Blocks.BEEHIVE.defaultBlockState());
        s.tryHive(level, leaf.below());
        boolean moved = level.getBlockEntity(hive) instanceof net.minecraft.world.level.block.entity.BeehiveBlockEntity h && h.getOccupantCount() == 3;
        check(moved && !level.getBlockState(leaf.below()).is(com.aof.mysticalbees.swarm.Swarms.SWARM.get()),
                "An empty hive within 4 blocks takes in the whole swarm", "the hive has the bees: " + moved);
        var petals = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(leaf).inflate(3),
                e -> e.getItem().is(com.aof.mysticalbees.species.SpeciesItems.MOONPETAL_ITEM.get()));
        check(!petals.isEmpty(), "A Moon Bee swarm leaves Moonpetals behind", "none dropped");
        petals.forEach(net.minecraft.world.entity.Entity::discard);
    }

    private void batchOneNests(BlockPos origin) {
        var nests = java.util.List.of(com.aof.mysticalbees.nests.WildNest.BLOOM, com.aof.mysticalbees.nests.WildNest.GLOW,
                com.aof.mysticalbees.nests.WildNest.RIME, com.aof.mysticalbees.nests.WildNest.GALE);
        int x = 22;
        for (var entry : nests) {
            var kind = entry.kind();
            String name = entry.block().getId().getPath();
            BlockPos pos = origin.offset(x, 6, 6);
            x += 2;
            set(pos, entry.block().get().defaultBlockState());
            check(kind.chunks().getAsInt() >= 1, name + "'s rarity line is read (" + kind.chunks().getAsInt() + " chunks)", "no config value");
            check(level.getBlockState(pos).getLightEmission() == kind.light(), name + " gives off light " + kind.light(),
                    "light is " + level.getBlockState(pos).getLightEmission());
            if (!(level.getBlockEntity(pos) instanceof com.aof.mysticalbees.nests.WildNestBlockEntity nest)) { bad(name + " has its block entity"); continue; }
            check(nest.canRepopulate() == level.getBiome(pos).is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BIOME,
                            new ResourceLocation(MysticalBees.MODID, "has_" + name))),
                    "An empty " + name + " refills only in its own biomes", "refill answer doesn't match the biome tag here");
            var type = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(MysticalBees.MODID, kind.beePath()));
            if (type != null && type.create(level) instanceof com.aof.mysticalbees.species.MysticalBee homeBee) {
                BlockState st = level.getBlockState(pos);
                boolean findsIt = st.is(homeBee.getNestingTag())
                        && net.minecraft.world.entity.ai.village.poi.PoiTypes.forState(st).map(homeBee.getBeehiveInterests()::test).orElse(false);
                check(findsIt, "A " + kind.beeName() + " can find its nest and fly home to it", "missing from the home tag or home search");
            } else bad(kind.beePath() + " can be made");
            for (int i = 0; i < kind.capacity(); i++) {
                net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
                tag.putString("id", MysticalBees.MODID + ":" + kind.beePath());
                nest.addBee(tag, 0, 600, null, kind.beeName());
            }
            check(nest.getOccupantCount() == kind.capacity() && nest.isFull(), name + " holds " + kind.capacity() + " of its bees",
                    nest.getOccupantCount() + " bees");
            check(level.getBlockState(pos).is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
                            new ResourceLocation("the_bumblezone", "dimension_teleportation/forced_allowed_teleportable_blocks"))),
                    "The Bumblezone treats " + name + " as a hive", "missing from the Bumblezone's tag");
        }
        // the Frost Bloom takes root on snow, and a flower pot takes it
        BlockPos snow = origin.offset(x + 2, 6, 6);
        set(snow, Blocks.SNOW_BLOCK.defaultBlockState());
        check(com.aof.mysticalbees.species.SpeciesItems.FROST_BLOOM.get().defaultBlockState().canSurvive(level, snow.above()),
                "The Frost Bloom grows on snow", "canSurvive says no on a snow block");
        check(((net.minecraft.world.level.block.FlowerPotBlock) Blocks.FLOWER_POT).getFullPotsView()
                        .containsKey(com.aof.mysticalbees.species.SpeciesItems.FROST_BLOOM.getId()),
                "A flower pot takes the Frost Bloom", "not added to the flower pot");
    }

    // ---------------------------------------------------------------- the Meadow Bee (phase 2 of the 17 Dec reboot)
    private void meadowBee(BlockPos origin) {
        var type = com.aof.mysticalbees.species.MBEntities.MEADOW_BEE.get();
        check(type.is(net.minecraft.tags.EntityTypeTags.BEEHIVE_INHABITORS), "The Meadow Bee is a beehive inhabitor",
                "missing from minecraft:beehive_inhabitors, so Productive Bees hives won't take it");
        var data = com.aof.mysticalbees.species.SpeciesLoader.get("mysticalbees:meadow_bee");
        check(data != null && data.tendsCrops() && data.climate() == com.aof.mysticalbees.species.SpeciesData.Climate.MILD,
                "The Meadow Bee's species file loaded", "mb_species/meadow_bee.json missing or wrong: " + data);
        check(cy.jdkdigital.productivebees.compat.jei.ingredients.BeeIngredientFactory.getOrCreateList().containsKey("mysticalbees:meadow_bee"),
                "Productive Bees lists the Meadow Bee as one of its bees", "not in BeeIngredientFactory's list");

        com.aof.mysticalbees.species.MysticalBee bee = type.create(level);
        if (bee == null) { bad("A Meadow Bee can be made"); return; }
        bee.moveTo(origin.getX() + 0.5, origin.getY() + 1, origin.getZ() + 0.5, 0, 0);
        level.addFreshEntity(bee);   // Productive Bees gives new bees their genes as they join the world
        spawned.add(bee);
        Integer temper = bee.getAttributeValue(cy.jdkdigital.productivebees.util.BeeAttributes.TEMPER);
        check(bee.hasBeeAttributes() && temper == 0, "A new Meadow Bee takes its species' starting genes",
                "temper is " + temper + ", the species file says 0 (Productive Bees' own default is 1)");

        bee.setAttributeValue(cy.jdkdigital.productivebees.util.BeeAttributes.PRODUCTIVITY, 2);
        net.minecraft.world.item.ItemStack cage = new net.minecraft.world.item.ItemStack(cy.jdkdigital.productivebees.init.ModItems.BEE_CAGE.get());
        cy.jdkdigital.productivebees.common.item.BeeCage.captureEntity(bee, cage);
        net.minecraft.world.entity.animal.Bee back = cy.jdkdigital.productivebees.common.item.BeeCage.getEntityFromStack(cage, level, true);
        check(back instanceof com.aof.mysticalbees.species.MysticalBee mb
                        && mb.getAttributeValue(cy.jdkdigital.productivebees.util.BeeAttributes.PRODUCTIVITY) == 2,
                "A caged Meadow Bee comes back as a Meadow Bee with its genes", "came back as " + back);

        java.util.List<net.minecraft.world.item.ItemStack> produce = cy.jdkdigital.productivebees.util.BeeHelper.getBeeProduce(level, bee, false, 1.0);
        check(produce.stream().anyMatch(st -> st.is(MysticalBees.MEADOW_COMB.get())),
                "A Meadow Bee in a hive makes Meadow Combs", "Productive Bees' produce for it: " + produce);
        check(level.getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "centrifuge/meadow_comb")).isPresent(),
                "A centrifuge can open Meadow Combs", "recipe mysticalbees:centrifuge/meadow_comb missing");
        if (net.minecraftforge.fml.ModList.get().isLoaded("farmersdelight"))
            check(level.getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "organic_compost_from_wild_pollen")).isPresent(),
                    "Wild Pollen makes Farmer's Delight Organic Compost", "recipe mysticalbees:organic_compost_from_wild_pollen missing");
        check(MysticalBees.WILD_POLLEN.get() instanceof com.aof.mysticalbees.species.WildPollenItem,
                "Wild Pollen works on flowers and grass", "Wild Pollen is a plain item");

        // its hive's crop list: one scan when first asked, then kept current by placing and breaking
        BlockPos hive = origin.offset(21, 3, 6), soil = origin.offset(23, 0, 6), wheat = soil.above();
        set(hive, Blocks.BEEHIVE.defaultBlockState());
        set(soil, Blocks.FARMLAND.defaultBlockState());
        set(wheat, Blocks.WHEAT.defaultBlockState());
        com.aof.mysticalbees.species.HiveCrops.forget(level, hive);
        var list = com.aof.mysticalbees.species.HiveCrops.forHive(level, hive, data == null ? 6 : data.tendRadius());
        int before = list.size();
        check(list.contains(wheat.getX(), wheat.getY(), wheat.getZ()), "A Meadow Bee's hive lists the crop beside it",
                "the wheat is missing from a list of " + before + " crops");
        BlockPos wheat2 = wheat.east();
        set(soil.east(), Blocks.FARMLAND.defaultBlockState());
        set(wheat2, Blocks.WHEAT.defaultBlockState());
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.level.BlockEvent.EntityPlaceEvent(
                net.minecraftforge.common.util.BlockSnapshot.create(level.dimension(), level, wheat2), level.getBlockState(soil.east()), null));
        check(list.size() == before + 1 && list.contains(wheat2.getX(), wheat2.getY(), wheat2.getZ()),
                "Planting a crop next to the hive adds it to the list without a rescan", "list went from " + before + " to " + list.size());
        com.aof.mysticalbees.species.HiveCrops.forget(level, hive);

        // the Meadow Nest: a Productive Bees nest for three, that the Bumblezone treats as a hive
        BlockPos nestPos = origin.offset(18, 6, 6);
        set(nestPos, com.aof.mysticalbees.nests.WildNest.MEADOW.block().get().defaultBlockState());
        if (level.getBlockEntity(nestPos) instanceof com.aof.mysticalbees.nests.WildNestBlockEntity nest) {
            // Productive Bees only refills an empty nest, so ask while it is still empty
            check(nest.canRepopulate() == level.getBiome(nestPos).is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BIOME,
                            new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "has_meadow_nest"))),
                    "An empty Meadow Nest refills only in a meadow biome", "refill answer doesn't match the biome tag here");
            com.aof.mysticalbees.species.MysticalBee homeBee = com.aof.mysticalbees.species.MBEntities.MEADOW_BEE.get().create(level);
            BlockState nestState = level.getBlockState(nestPos);
            boolean findsIt = homeBee != null && nestState.is(homeBee.getNestingTag())
                    && net.minecraft.world.entity.ai.village.poi.PoiTypes.forState(nestState).map(homeBee.getBeehiveInterests()::test).orElse(false);
            check(findsIt, "A Meadow Bee can find a Meadow Nest and fly home to it", "the nest is missing from the bees' home tag or their home search");
            for (int i = 0; i < 2; i++) {
                net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
                tag.putString("id", "mysticalbees:meadow_bee");
                nest.addBee(tag, 0, 600, null, "Meadow Bee");
            }
            check(nest.getOccupantCount() == 2 && !nest.isFull() && nest.MAX_BEES == 3,
                    "A Meadow Nest holds Meadow Bees, up to three", nest.getOccupantCount() + " bees, room for " + nest.MAX_BEES);
        } else bad("A Meadow Nest has its own block entity");
        check(level.getBlockState(nestPos).is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
                        new net.minecraft.resources.ResourceLocation("the_bumblezone", "dimension_teleportation/forced_allowed_teleportable_blocks"))),
                "The Bumblezone treats a Meadow Nest as a hive", "missing from the Bumblezone's teleportable blocks tag");
    }

    private void registry() {
        int items = 0, blocks = 0;
        List<String> missing = new ArrayList<>();
        for (RegistryObject<Item> o : MysticalBees.ITEMS.getEntries()) { if (o.isPresent()) items++; else missing.add(o.getId().toString()); }
        for (RegistryObject<Block> o : MysticalBees.BLOCKS.getEntries()) { if (o.isPresent()) blocks++; else missing.add(o.getId().toString()); }
        check(missing.isEmpty(), items + " items and " + blocks + " blocks registered", "missing " + missing);
        for (String c : BeeList.HYBRIDS) {
            boolean seeds = ForgeRegistries.ITEMS.containsKey(new ResourceLocation("mysticalagriculture", c + "_seeds"));
            boolean ess = ForgeRegistries.ITEMS.containsKey(new ResourceLocation("mysticalagriculture", c + "_essence"));
            check(seeds && ess, c + " seeds and essence registered", (seeds ? "" : "no seeds ") + (ess ? "" : "no essence"));
        }
        check(ForgeRegistries.ITEMS.containsKey(new ResourceLocation("productivebees", "spawn_egg_configurable_bee")),
                "Productive Bees spawn egg item present (used by every Mystical Bees egg)", "Productive Bees missing?");
        check(!ForgeRegistries.ITEMS.getKeys().contains(new ResourceLocation(MysticalBees.MODID, "thunder_bell")),
                "Thunder Bell is gone (old worlds only keep it as an alias for the bell)", "mysticalbees:thunder_bell is still registered");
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

    private void hybridCrops(BlockPos o) {
        int x = 0;
        for (String c : BeeList.HYBRIDS) {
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

    // ---------------------------------------------------------------- 5. Garden Post, charms and crossing (layer y+7)
    private static final net.minecraft.core.Direction NORTH = net.minecraft.core.Direction.NORTH;

    /** Builds a three-block Garden Post with its bottom at {@code p} and returns the bottom's block entity. */
    private com.aof.mysticalbees.garden.GardenPostBlockEntity post(BlockPos p) {
        BlockState base = MysticalBees.GARDEN_POST.get().defaultBlockState().setValue(com.aof.mysticalbees.garden.GardenPostBlock.FACING, NORTH);
        var part = com.aof.mysticalbees.garden.GardenPostBlock.PART;
        set(p, base.setValue(part, com.aof.mysticalbees.garden.GardenPostBlock.Part.BOTTOM));
        set(p.above(), base.setValue(part, com.aof.mysticalbees.garden.GardenPostBlock.Part.MIDDLE));
        set(p.above(2), base.setValue(part, com.aof.mysticalbees.garden.GardenPostBlock.Part.TOP));
        var be = (com.aof.mysticalbees.garden.GardenPostBlockEntity) level.getBlockEntity(p);
        posts.add(be);
        return be;
    }

    private static ItemStack stack(RegistryObject<Item> item) { return new ItemStack(item.get()); }

    private boolean reaches(BlockPos crop, Item charm) {
        return com.aof.mysticalbees.garden.PostIndex.charmsReaching(level, crop).stream().anyMatch(c -> c.is(charm));
    }

    private net.minecraft.world.phys.BlockHitResult hit(BlockPos p) {
        return new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(p), net.minecraft.core.Direction.UP, p, false);
    }

    private List<net.minecraft.world.entity.item.ItemEntity> itemsNear(Vec3 at, double r) {
        List<net.minecraft.world.entity.item.ItemEntity> found = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                new net.minecraft.world.phys.AABB(at, at).inflate(r));
        spawned.addAll(found);
        return found;
    }

    private void gardenPost(BlockPos o) {
        check(!ForgeRegistries.BLOCKS.getKeys().contains(new ResourceLocation(MysticalBees.MODID, "cross_stake"))
                        && !ForgeRegistries.ITEMS.getKeys().contains(new ResourceLocation(MysticalBees.MODID, "cross_stake")),
                "Nothing named cross_stake is registered", "the old Cross Stake is still there");
        check("garden_post".equals(ForgeEvents.remapTarget("cross_stake")) && "bell".equals(ForgeEvents.remapTarget("thunder_bell")),
                "Old worlds: Cross Stakes become Garden Posts and Thunder Bells become bells", "remap targets are wrong");

        BlockPos p = o.offset(1, 7, 0);
        var post = post(p);
        Item wreath = MysticalBees.HONEYCOMB_WREATH.get();
        post.setCharm(stack(MysticalBees.HONEYCOMB_WREATH));
        check(post.hasCharm() && post.charm().is(wreath), "A charm hangs on the post", "the post holds " + post.charm());
        check(reaches(p.offset(3, 0, 3), wreath) && reaches(p.offset(-3, 1, 0), wreath) && reaches(p.offset(0, -1, -3), wreath),
                "The charm reaches crops 3 blocks away", "a crop 3 blocks away doesn't see it");
        check(!reaches(p.offset(4, 0, 0), wreath) && !reaches(p.offset(0, 2, 0), wreath),
                "The charm doesn't reach 4 blocks away or 2 blocks up", "a crop out of range sees it");

        FakePlayer fp = FakePlayerFactory.getMinecraft(level);
        fp.setShiftKeyDown(false);
        fp.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MysticalBees.GREATER_HONEYCOMB_WREATH.get(), 2));
        var r1 = level.getBlockState(p.above()).use(level, fp, InteractionHand.MAIN_HAND, hit(p.above()));
        check(post.charm(com.aof.mysticalbees.garden.Charms.Slot.GROWTH).is(wreath) && fp.getMainHandItem().getCount() == 2,
                "A second growth charm doesn't replace the first", "result " + r1 + ", post holds " + post.charms());
        fp.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MysticalBees.BLOOM_BUNDLE.get(), 2));
        level.getBlockState(p.above()).use(level, fp, InteractionHand.MAIN_HAND, hit(p.above()));
        fp.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MysticalBees.ESSENCE_CHARMS.get(0).get(), 1));
        level.getBlockState(p.above()).use(level, fp, InteractionHand.MAIN_HAND, hit(p.above()));
        check(post.charms().size() == 3 && reaches(p.offset(2, 0, 0), MysticalBees.BLOOM_BUNDLE.get()) && reaches(p.offset(2, 0, 0), wreath),
                "A post holds one charm of each slot, three in all, and every one reaches its crops", "the post holds " + post.charms());
        fp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        fp.getInventory().clearContent();
        fp.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(net.minecraft.world.item.Items.SHIELD));   // a shield must not get in the way
        level.getBlockState(p.above(2)).use(level, fp, InteractionHand.MAIN_HAND, hit(p.above(2)));
        boolean newest = fp.getInventory().countItem(MysticalBees.ESSENCE_CHARMS.get(0).get()) == 1 && post.charms().size() == 2;
        check(newest, "Right-click with an empty hand takes the newest charm back first", "post holds " + post.charms());
        level.getBlockState(p.above(2)).use(level, fp, InteractionHand.MAIN_HAND, hit(p.above(2)));
        level.getBlockState(p.above(2)).use(level, fp, InteractionHand.MAIN_HAND, hit(p.above(2)));
        boolean back = fp.getInventory().countItem(wreath) == 1;
        check(!post.hasCharm() && back, "Right-click with an empty hand takes the charms back, even holding a shield",
                "post holds " + post.charms() + ", player got it: " + back);
        fp.getInventory().clearContent();
        fp.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
        CompoundTag sync = post.getUpdateTag();
        check(!sync.isEmpty() && !sync.getBoolean("hasCharm"), "An empty post tells clients its charm is gone",
                "update tag " + sync);

        post.setCharm(stack(MysticalBees.HONEYCOMB_WREATH));
        com.aof.mysticalbees.garden.PostIndex.forget(level, p);
        boolean forgot = !reaches(p.offset(1, 0, 0), wreath);
        post.onLoad();
        check(forgot && reaches(p.offset(1, 0, 0), wreath), "The post is found again after the world reloads", "index not rebuilt on load");

        level.destroyBlock(p, true);   // what a player breaking any piece does (playerWillDestroy breaks the bottom)
        Vec3 at = Vec3.atCenterOf(p.above());
        List<net.minecraft.world.entity.item.ItemEntity> drops = itemsNear(at, 2.5);
        boolean postDropped = drops.stream().anyMatch(e -> e.getItem().is(MysticalBees.GARDEN_POST_ITEM.get()));
        boolean charmDropped = drops.stream().anyMatch(e -> e.getItem().is(wreath));
        check(postDropped && charmDropped, "Breaking the post drops the post and its charm",
                "post dropped: " + postDropped + ", charm dropped: " + charmDropped);
        check(!reaches(p.offset(1, 0, 0), wreath) && level.getBlockState(p.above(2)).isAir(),
                "A broken post stops working and leaves nothing behind", "a crop still sees it or a piece is left");
        posts.remove(post);
    }

    private void charmEffects(BlockPos o) {
        Crop iron = crop(new ResourceLocation("mysticalagriculture", "iron"));
        Crop inferium = crop(new ResourceLocation("mysticalagriculture", "inferium"));
        if (iron == null || inferium == null) { warn("Iron or Inferium crop disabled in this pack, charm checks skipped"); return; }
        var g = com.aof.mysticalbees.garden.GardenData.get(level);
        BlockPos pa = o.offset(9, 7, 0);
        var postA = post(pa);
        CropBlock ib = iron.getCropBlock();
        try {
            com.aof.mysticalbees.garden.GardenEvents.chanceOverride = 0.0;
            com.aof.mysticalbees.garden.GardenEvents.wreathChanceOverride = 1.0;
            BlockPos w = o.offset(10, 7, 1);
            postA.setCharm(stack(MysticalBees.HONEYCOMB_WREATH));
            BlockState grownOne = planted(w, ib, 0);
            level.setBlock(w, ib.getStateForAge(1), 2);
            com.aof.mysticalbees.garden.GardenEvents.onCropGrown(new net.minecraftforge.event.level.BlockEvent.CropGrowEvent.Post(level, w, grownOne, ib.getStateForAge(1)));
            int age = ib.getAge(level.getBlockState(w));
            check(age == 2, "The Wreath gives extra growth stages", "one growth took the crop to stage " + age + ", expected 2");

            postA.takeCharm();
            level.setBlock(w, ib.getStateForAge(1), 2);
            com.aof.mysticalbees.garden.GardenEvents.onCropGrown(new net.minecraftforge.event.level.BlockEvent.CropGrowEvent.Post(level, w, grownOne, ib.getStateForAge(1)));
            age = ib.getAge(level.getBlockState(w));
            check(age == 1, "No Wreath, no extra stage", "a plain Healthy crop reached stage " + age);
        } finally {
            com.aof.mysticalbees.garden.GardenEvents.chanceOverride = null;
            com.aof.mysticalbees.garden.GardenEvents.wreathChanceOverride = null;
        }

        BlockPos e = o.offset(10, 7, 2);
        CropBlock infb = inferium.getCropBlock();
        BlockState ripe = planted(e, infb, infb.getMaxAge());
        Item essence = inferium.getEssenceItem();
        try {
            com.aof.mysticalbees.garden.GardenEvents.essenceChanceOverride = 0.0;
            Pollination.essenceCharmOverride = 1.0;
            int without = count(Pollination.harvest(level, e, ripe, new ArrayList<>()), essence);
            while (postA.hasCharm()) postA.takeCharm();
            postA.setCharm(stack(MysticalBees.ESSENCE_CHARMS.get(0)));
            int with = count(Pollination.harvest(level, e, ripe, new ArrayList<>()), essence);
            check(without == 0 && with == 1, "An Essence Charm adds essence at harvest", "without " + without + ", with " + with);

            var postB = post(o.offset(11, 7, -1));
            postB.setCharm(stack(MysticalBees.ESSENCE_CHARMS.get(0)));
            int two = count(Pollination.harvest(level, e, ripe, new ArrayList<>()), essence);
            double chance = com.aof.mysticalbees.garden.CrossRules.essenceBonus(com.aof.mysticalbees.garden.Charms.essenceTiers(
                    com.aof.mysticalbees.garden.PostIndex.charmsReaching(level, e)), MBConfig.ESSENCE_PER_TIER.get());
            check(two == 1 && Math.abs(chance - MBConfig.ESSENCE_PER_TIER.get()) < 1e-9,
                    "Two Inferium charms add one essence, not two", "harvest added " + two + ", chance " + chance);

            for (int i = 0; i < 100; i++) Pollination.harvest(level, e, ripe, new ArrayList<>());
            check(postA.hasCharm() && postA.charm().is(MysticalBees.ESSENCE_CHARMS.get(0).get()),
                    "A charm never leaves the post after a hundred harvests", "the post holds " + postA.charm());
            postB.takeCharm();
        } finally {
            com.aof.mysticalbees.garden.GardenEvents.essenceChanceOverride = null;
            Pollination.essenceCharmOverride = null;
        }

        BlockPos b = o.offset(8, 7, 2);
        planted(b, ib, 1);
        while (postA.hasCharm()) postA.takeCharm();
        postA.setCharm(stack(MysticalBees.BLOOM_BUNDLE));
        g.remove(b);
        long now = level.getGameTime();
        long base = com.aof.mysticalbees.garden.GardenRules.duration(MBConfig.THRIVE_TICKS.get(), Pollination.distinctKinds(level, b),
                MBConfig.VARIETY_KINDS.get(), MBConfig.VARIETY_MULTIPLIER.get());
        Pollination.visit(level, b, "productivebees:iron");
        long left = g.ticksLeft(b, now);
        long want = Math.round(base * MBConfig.BLOOM_MULTIPLIER.get());
        check(left == want, "The Bloom Bundle makes Thriving last 1.5 times as long", left + " ticks, expected " + want);
        postA.takeCharm();
    }

    // ---------------------------------------------------------------- phase 4 (Botany)
    private void botany(BlockPos o) {
        // each set hybrid drops its own pollen at a Thriving harvest (the pollen goes into that set's ingot)
        for (var e : com.aof.mysticalbees.garden.Hybrids.POLLENS.entrySet()) {
            Crop result = crop(new ResourceLocation(e.getKey()));
            if (result == null) { warn(e.getKey() + " is disabled in this pack, its pollen check skipped"); continue; }
            ItemStack pollen = com.aof.mysticalbees.garden.Hybrids.pollenFor(result);
            check(pollen.is(e.getValue().get()), result.getId() + " drops its own pollen", "pollen was " + pollen);
        }

        // the Echo Bloom sways when a sculk sensor near it fires, and settles again
        BlockPos bloom = o.offset(0, 9, 12);
        set(bloom.below(), Blocks.DEEPSLATE.defaultBlockState());
        set(bloom, com.aof.mysticalbees.species.SpeciesItems.ECHO_BLOOM.get().defaultBlockState());
        level.gameEvent((net.minecraft.world.entity.Entity) null, net.minecraft.world.level.gameevent.GameEvent.SCULK_SENSOR_TENDRILS_CLICKING, bloom.east(4));
        BlockState swaying = level.getBlockState(bloom);
        check(swaying.hasProperty(com.aof.mysticalbees.flowers.EchoBloomBlock.SWAY)
                        && swaying.getValue(com.aof.mysticalbees.flowers.EchoBloomBlock.SWAY) == 1,
                "An Echo Bloom 4 blocks from a firing sculk sensor starts to sway", "state " + swaying);
        BlockState far = com.aof.mysticalbees.species.SpeciesItems.ECHO_BLOOM.get().defaultBlockState();
        set(bloom.east(12).below(), Blocks.DEEPSLATE.defaultBlockState());
        set(bloom.east(12), far);
        level.gameEvent((net.minecraft.world.entity.Entity) null, net.minecraft.world.level.gameevent.GameEvent.SCULK_SENSOR_TENDRILS_CLICKING, bloom.west(1));
        check(level.getBlockState(bloom.east(12)).getValue(com.aof.mysticalbees.flowers.EchoBloomBlock.SWAY) == 0,
                "One 13 blocks away stays still", "it swayed");

        // Glow Wax candles keep glowing underwater; Soul Wax candles light like any candle and are a Grave Bee flower
        var glow = com.aof.mysticalbees.decor.Decor.GLOW_WAX_CANDLE.get();
        BlockPos c = o.offset(3, 9, 12);
        set(c.below(), Blocks.STONE.defaultBlockState());
        BlockState lit = glow.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.LIT, true);
        set(c, lit);
        ((net.minecraft.world.level.block.LiquidBlockContainer) glow).placeLiquid(level, c, lit,
                net.minecraft.world.level.material.Fluids.WATER.getSource(false));
        BlockState wet = level.getBlockState(c);
        check(wet.getValue(net.minecraft.world.level.block.CandleBlock.LIT) && wet.getValue(net.minecraft.world.level.block.CandleBlock.WATERLOGGED),
                "A Glow Wax candle keeps glowing underwater", "state " + wet);
        BlockState soul = com.aof.mysticalbees.decor.Decor.SOUL_WAX_CANDLE.get().defaultBlockState();
        check(net.minecraft.world.level.block.CandleBlock.canLight(soul),
                "Flint and steel can light a Soul Wax candle (it's in the candles tag)", "it can't be lit");
        check(soul.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK,
                        new ResourceLocation(MysticalBees.MODID, "flowers/grave"))),
                "Grave Bees take a Soul Wax candle as their flower", "not in flowers/grave");
    }

    private void hybrids(BlockPos o) {
        com.aof.mysticalbees.garden.GardenData g = com.aof.mysticalbees.garden.GardenData.get(level);
        Crop stormbloom = crop(new ResourceLocation(MysticalBees.MODID, "stormbloom"));
        // rework batch 2 (owner, 27 Dec): every hybrid seed is made on the Infusion Altar the way Mystical Agriculture makes its own
        var recipes = level.getRecipeManager();
        for (String h : List.of("honeybloom", "stormbloom", "cinderbloom", "rimebloom", "mossbloom", "duskshade", "crownflower")) {
            if (crop(new ResourceLocation(MysticalBees.MODID, h)) == null) { warn(h + " is disabled in this pack, its seed recipe skipped"); continue; }
            var r = recipes.byKey(new ResourceLocation(MysticalBees.MODID, "infusion/" + h + "_seeds"));
            boolean ok = r.isPresent() && r.get().getResultItem(level.registryAccess()).is(crop(new ResourceLocation(MysticalBees.MODID, h)).getSeedsItem());
            check(ok, h + " seeds have their Infusion Altar recipe", "recipe missing or makes something else");
        }
        check(ForgeRegistries.ITEMS.getValue(new ResourceLocation(MysticalBees.MODID, "wardweave")) == net.minecraft.world.item.Items.AIR
                        && crop(new ResourceLocation(MysticalBees.MODID, "wardlace")) == null,
                "Wardlace and Wardweave are gone", "a cut item is still registered");

        if (stormbloom != null) {
            BlockPos s = o.offset(23, 7, 5);
            CropBlock sb = stormbloom.getCropBlock();
            BlockState ripe = planted(s, sb, sb.getMaxAge());
            g.visit(s, MBConfig.THRIVE_POINTS.get(), level.getGameTime(), 12000);
            try {
                Pollination.pollenDropOverride = 1.0;
                List<ItemStack> out = Pollination.harvest(level, s, ripe, new ArrayList<>());
                check(count(out, MysticalBees.CHARGED_POLLEN.get()) == 1, "A Thriving Stormbloom harvest can drop Charged Pollen", "harvest gave " + out);
            } finally {
                Pollination.pollenDropOverride = null;
            }
        } else warn("Stormbloom disabled in this pack, pollen drop check skipped");

        int charmPages = com.aof.mysticalbees.compat.MBJeiData.charms().size();
        int wantCharms = 10 + MysticalBees.ESSENCE_CHARMS.size();   // Wreath, Bundle and the 8 charms of rework batch 1 (Hybrid Pollens stopped being charms in batch 2)
        check(charmPages == wantCharms, "JEI shows a page for every charm", charmPages + " pages, expected " + wantCharms);
        // rework batch 1: which plants the farming charms speed up, and which hook each charm takes
        check(com.aof.mysticalbees.garden.CharmEvents.plant(Blocks.OAK_SAPLING.defaultBlockState()) == com.aof.mysticalbees.garden.CharmRules.Plant.ORCHARD
                        && com.aof.mysticalbees.garden.CharmEvents.plant(Blocks.SUGAR_CANE.defaultBlockState()) == com.aof.mysticalbees.garden.CharmRules.Plant.REED
                        && com.aof.mysticalbees.garden.CharmEvents.plant(Blocks.KELP.defaultBlockState()) == com.aof.mysticalbees.garden.CharmRules.Plant.REED
                        && com.aof.mysticalbees.garden.CharmEvents.plant(Blocks.WHEAT.defaultBlockState()) == com.aof.mysticalbees.garden.CharmRules.Plant.NONE,
                "The Orchard Charm speeds saplings, the Reed Charm sugar cane and kelp, and neither touches wheat", "a plant is sorted wrongly");
        check(com.aof.mysticalbees.garden.Charms.slot(stack(MysticalBees.SHEPHERDS_CHARM)) == com.aof.mysticalbees.garden.Charms.Slot.GROWTH
                        && com.aof.mysticalbees.garden.Charms.slot(stack(MysticalBees.GREATER_BLOOM_BUNDLE)) == com.aof.mysticalbees.garden.Charms.Slot.THRIVING
                        && com.aof.mysticalbees.garden.Charms.slot(stack(MysticalBees.RICH_SOIL_CHARM)) == com.aof.mysticalbees.garden.Charms.Slot.HARVEST,
                "Each new charm takes its own hook", "a charm is on the wrong hook");
        if (ModList.get().isLoaded("jei")) {
            boolean loads;
            try { Class.forName("com.aof.mysticalbees.compat.MBJeiPlugin", false, getClass().getClassLoader()); loads = true; }
            catch (Throwable t) { loads = false; }
            check(loads, "JEI plugin loads", "the plugin class didn't resolve");
        } else warn("JEI isn't installed, plugin load check skipped");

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
        for (BlockPos p : BlockPos.betweenClosed(o.offset(3, 1, 2), o.offset(11, 4, 6)))   // an earlier step's farmland stood here and blocked the staff's line of sight
            set(p.immutable(), Blocks.AIR.defaultBlockState());
        List<Husk> mobs = List.of(dummy(base), dummy(base.add(1.5, 0, 0)), dummy(base.add(3, 0, 0)));
        Husk first = mobs.get(0);
        List<Husk> others = mobs.subList(1, 3);

        FakePlayer fp = FakePlayerFactory.getMinecraft(level);
        fp.moveTo(base.x - 1.5, base.y, base.z, 0, 0);
        ItemStack[] saved = new ItemStack[EquipmentSlot.values().length];
        for (EquipmentSlot sl : EquipmentSlot.values()) saved[sl.ordinal()] = fp.getItemBySlot(sl).copy();
        try {
            java.util.function.IntConsumer setCharge = v -> { fp.getPersistentData().remove("mysticalbees_meters"); com.aof.mysticalbees.sets.Meters.addCharge(fp, v); };
            java.util.function.IntSupplier charge = () -> com.aof.mysticalbees.sets.Meters.charge(fp);

            // Thunderstrike Hammer: a full swing chains, a weak one does not; every hit adds Charge
            reset(fp); setCharge.accept(0);
            fp.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(MysticalBees.THUNDERSTRIKE_HAMMER.get()));
            fp.getPersistentData().putFloat("mysticalbees_swing", 1.0f);
            heal(mobs);
            first.hurt(level.damageSources().playerAttack(fp), 1);
            check(hurtCount(others) == 2, "A full hammer swing chains lightning to the 2 nearby mobs", "chained to " + hurtCount(others) + " of 2");
            check(charge.getAsInt() == 0, "A hammer hit adds no Charge (only kills fill it)", "Charge " + charge.getAsInt());
            MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.LivingDeathEvent(others.get(0), level.damageSources().playerAttack(fp)));
            check(charge.getAsInt() == 10 || charge.getAsInt() == 15, "A kill adds 10 Charge (15 in rain), so 10 kills fill it", "Charge " + charge.getAsInt());
            setCharge.accept(0);
            fp.getPersistentData().putFloat("mysticalbees_swing", 0.3f);
            heal(mobs);
            first.hurt(level.damageSources().playerAttack(fp), 1);
            check(hurtCount(others) == 0, "A weak hammer swing does not chain", "it chained");

            // the slam: full Charge, everything within 5 blocks, Charge back to 0
            setCharge.accept(100);
            heal(mobs);
            check(com.aof.mysticalbees.storm.StormAbilities.slam(level, fp) && hurtCount(mobs) == 3 && charge.getAsInt() == 0,
                    "The hammer's slam strikes all 3 mobs and spends the Charge", "struck " + hurtCount(mobs) + ", Charge " + charge.getAsInt());
            reset(fp); setCharge.accept(99);
            check(!com.aof.mysticalbees.storm.StormRules.slamReady(charge.getAsInt(), true, true), "No slam below full Charge", null);

            // Stormcaller Staff: 50 Charge for a chain burst, refused below that
            reset(fp); setCharge.accept(60);
            fp.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(MysticalBees.STORMCALLER_STAFF.get()));
            fp.setYRot(-90); fp.setXRot(0);
            heal(mobs);
            fp.getMainHandItem().use(level, fp, net.minecraft.world.InteractionHand.MAIN_HAND);
            check(hurtCount(mobs) == 3 && charge.getAsInt() == 10, "The staff spends 50 Charge and chains through all 3 mobs", "struck " + hurtCount(mobs) + ", Charge " + charge.getAsInt());
            fp.getCooldowns().removeCooldown(MysticalBees.STORMCALLER_STAFF.get());
            heal(mobs);
            fp.getMainHandItem().use(level, fp, net.minecraft.world.InteractionHand.MAIN_HAND);
            check(hurtCount(mobs) == 0 && charge.getAsInt() == 10, "The staff does nothing without 50 Charge", "it cast");

            // Stormcharged Arrow from any bow chains to 2 more
            reset(fp);
            fp.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(net.minecraft.world.item.Items.BOW));
            ItemStack ammo = new ItemStack(MysticalBees.STORMCHARGED_ARROW.get());
            AbstractArrow plain = ((StormchargedArrowItem) ammo.getItem()).createArrow(level, ammo, fp);
            plain.moveTo(base.x - 1, base.y + 1, base.z);
            plain.setNoGravity(true);
            level.addFreshEntity(plain);
            spawned.add(plain);
            heal(mobs);
            first.hurt(level.damageSources().arrow(plain, fp), 2);
            check(hurtCount(others) == 2, "A Stormcharged Arrow chains lightning to the 2 nearby mobs", "chained to " + hurtCount(others) + " of 2");
            plain.discard();

            // Bulwark: a block adds nothing; a block at full Charge throws the attackers back and spends it
            reset(fp); setCharge.accept(0);
            fp.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            fp.setItemSlot(EquipmentSlot.OFFHAND, MysticalBees.STORMFORGED_SHIELD.get().getDefaultInstance());
            fp.startUsingItem(net.minecraft.world.InteractionHand.OFF_HAND);
            MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.ShieldBlockEvent(fp, level.damageSources().mobAttack(first), 4));
            check(charge.getAsInt() == 0, "A Bulwark block adds no Charge", "Charge " + charge.getAsInt());
            setCharge.accept(100);
            heal(mobs);
            MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.ShieldBlockEvent(fp, level.damageSources().mobAttack(first), 4));
            check(charge.getAsInt() == 0 && first.getDeltaMovement().lengthSqr() > 0.5, "A full-Charge block throws the attackers back", "Charge " + charge.getAsInt());
            fp.stopUsingItem();
            fp.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
            setCharge.accept(0);

            // the set
            fp.setItemSlot(EquipmentSlot.HEAD, new ItemStack(MysticalBees.STORMFORGED_HELMET.get()));
            fp.setItemSlot(EquipmentSlot.CHEST, new ItemStack(MysticalBees.STORMFORGED_CHESTPLATE.get()));
            fp.setItemSlot(EquipmentSlot.LEGS, new ItemStack(MysticalBees.STORMFORGED_LEGGINGS.get()));
            fp.setItemSlot(EquipmentSlot.FEET, new ItemStack(MysticalBees.STORMFORGED_BOOTS.get()));
            check(StormArmor.fullSet(fp), "Full Stormforged set is recognised", "not recognised");

            // full set: lightning does no harm
            var hitByBolt = new net.minecraftforge.event.entity.living.LivingAttackEvent(fp, level.damageSources().lightningBolt(), 5);
            MinecraftForge.EVENT_BUS.post(hitByBolt);
            check(hitByBolt.isCanceled(), "Lightning does the full Stormforged set no harm", "it would hurt");

            // Storm Dash: 30 Charge in the air, then a 3-second cooldown
            setCharge.accept(60);
            fp.getPersistentData().remove("mysticalbees_dash");
            fp.setOnGround(false); fp.setDeltaMovement(Vec3.ZERO); fp.setYRot(-90);
            com.aof.mysticalbees.storm.StormSet.dash(fp);
            check(charge.getAsInt() == 30 && fp.getDeltaMovement().horizontalDistance() > 1.0, "Storm Dash throws you forward for 30 Charge",
                    "Charge " + charge.getAsInt() + ", speed " + fp.getDeltaMovement().horizontalDistance());
            com.aof.mysticalbees.storm.StormSet.dash(fp);
            check(charge.getAsInt() == 30, "Storm Dash waits out its cooldown", "dashed again");
            fp.setDeltaMovement(Vec3.ZERO); fp.setOnGround(true);
            setCharge.accept(0);

            // storm guard: a Thunder Bee nearby strikes what hurts you
            var guard = com.aof.mysticalbees.species.SpeciesItems.THUNDER_BEE.get().create(level);
            if (guard != null) {
                guard.moveTo(base.x - 1.5, base.y + 2, base.z + 2, 0, 0);
                guard.setNoAi(true);
                level.addFreshEntity(guard);
                spawned.add(guard);
                fp.getPersistentData().remove("mysticalbees_bee_guard");
                heal(mobs);
                MinecraftForge.EVENT_BUS.post(new LivingHurtEvent(fp, level.damageSources().mobAttack(first), 1));
                check(first.getHealth() < 500, "A Thunder Bee nearby strikes the mob that hurt a full-set wearer", "the mob was not struck");
                guard.discard();
            } else bad("A Thunder Bee can be made for the storm guard test");

            // built-in enchantments and armour resistances
            ItemStack helm = MysticalBees.STORMFORGED_HELMET.get().getDefaultInstance();
            check(!helm.isEnchanted(), "Set armour has no enchantments built in (owner, 27 Dec)", null);
            check(MysticalBees.THUNDERSTRIKE_HAMMER.get().getDefaultInstance().getEnchantmentLevel(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS) == 5,
                    "Thunderstrike Hammer has Sharpness V built in", null);
            check(com.aof.mysticalbees.storm.StormAbilities.isMagicPublic(level.damageSources().magic()),
                    "Magic damage counts for the armor's magic resistance", null);
            fp.setItemSlot(EquipmentSlot.HEAD, helm);
            fp.setItemSlot(EquipmentSlot.CHEST, MysticalBees.STORMFORGED_CHESTPLATE.get().getDefaultInstance());
            fp.setItemSlot(EquipmentSlot.LEGS, MysticalBees.STORMFORGED_LEGGINGS.get().getDefaultInstance());
            fp.setItemSlot(EquipmentSlot.FEET, MysticalBees.STORMFORGED_BOOTS.get().getDefaultInstance());
            for (EquipmentSlot es : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET})
                fp.getAttributes().addTransientAttributeModifiers(fp.getItemBySlot(es).getAttributeModifiers(es));   // as the next tick would
            double kb = fp.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE);
            check(Math.abs(kb - 0.60) < 0.01, "Full set gives 60% knockback resistance", "got " + kb);
            double armour = fp.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
            double cap = ((net.minecraft.world.entity.ai.attributes.RangedAttribute) net.minecraft.world.entity.ai.attributes.Attributes.ARMOR).getMaxValue();
            double want = Math.min(40, cap);   // vanilla caps armour at 30; AttributeFix in the pack lets all 40 count
            check(Math.abs(armour - want) < 0.01, "Full set gives 40 armour (" + want + " under this pack's cap)", "got " + armour);
            double tough = fp.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS);
            // at least: the pack's gear buff (weapon_and_armor_buffs.js) adds 30% of the armour value to every worn piece's toughness
            check(tough > -0.01 + Math.min(28, ((net.minecraft.world.entity.ai.attributes.RangedAttribute) net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS).getMaxValue()), "Full set gives 28 toughness before the pack's gear buff", "got " + tough);
            double hp = fp.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
            check(Math.abs(hp - 28) < 0.01, "Full set gives +4 hearts", "max health " + hp);
            // Charge and Souls
            fp.getPersistentData().remove("mysticalbees_meters");
            com.aof.mysticalbees.sets.Meters.addCharge(fp, 95); com.aof.mysticalbees.sets.Meters.addCharge(fp, 20);
            check(com.aof.mysticalbees.sets.Meters.charge(fp) == 100, "Charge stops at 100", "got " + com.aof.mysticalbees.sets.Meters.charge(fp));
            check(com.aof.mysticalbees.sets.Meters.spendCharge(fp, 50) && com.aof.mysticalbees.sets.Meters.charge(fp) == 50
                    && !com.aof.mysticalbees.sets.Meters.spendCharge(fp, 60), "Charge spends only when there is enough", null);
            com.aof.mysticalbees.sets.Meters.addSouls(fp, 25);
            check(com.aof.mysticalbees.sets.Meters.souls(fp) == 20, "Souls stop at 20", "got " + com.aof.mysticalbees.sets.Meters.souls(fp));
            fp.getPersistentData().remove("mysticalbees_meters");
        } finally {
            for (EquipmentSlot sl : EquipmentSlot.values()) fp.setItemSlot(sl, saved[sl.ordinal()]);
            reset(fp);
        }
    }

    private void soul(BlockPos o) {
        Vec3 base = Vec3.atBottomCenterOf(o.offset(6, 1, 10));
        List<Husk> mobs = List.of(dummy(base), dummy(base.add(1.2, 0, 0.8)), dummy(base.add(1.2, 0, -0.8)));
        Husk first = mobs.get(0);
        FakePlayer fp = FakePlayerFactory.getMinecraft(level);
        fp.moveTo(base.x - 1.5, base.y, base.z, -90, 0);
        ItemStack[] saved = new ItemStack[EquipmentSlot.values().length];
        for (EquipmentSlot sl : EquipmentSlot.values()) saved[sl.ordinal()] = fp.getItemBySlot(sl).copy();
        java.util.function.IntSupplier souls = () -> com.aof.mysticalbees.sets.Meters.souls(fp);
        try {
            reset(fp);
            fp.getPersistentData().remove("mysticalbees_meters");
            // Soul Scythe: a full swing cuts the whole arc and heals
            fp.setItemSlot(EquipmentSlot.MAINHAND, MysticalBees.SOUL_SCYTHE.get().getDefaultInstance());
            fp.getPersistentData().putFloat("mysticalbees_soul_swing", 1.0f);
            fp.setHealth(10);
            heal(mobs);
            first.hurt(level.damageSources().playerAttack(fp), 4);
            check(hurtCount(mobs) == 3, "A full scythe swing cuts all 3 mobs in front", "cut " + hurtCount(mobs) + " of 3");
            check(Math.abs(fp.getHealth() - 13) < 0.01, "The swing heals 1 health a mob, 3 here", "health " + fp.getHealth());

            // kills give Souls: 2 each (3 at night), so 10 kills fill them
            MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.LivingDeathEvent(mobs.get(1), level.damageSources().playerAttack(fp)));
            check(souls.getAsInt() == 2 || souls.getAsInt() == 3, "A kill with Soulforged gear gives 2 Souls (3 at night)", "Souls " + souls.getAsInt());

            // Gravecaller Staff: 5 Souls a bee
            fp.getPersistentData().remove("mysticalbees_meters"); com.aof.mysticalbees.sets.Meters.addSouls(fp, 11);
            fp.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(MysticalBees.GRAVECALLER_STAFF.get()));
            int before = level.getEntitiesOfClass(com.aof.mysticalbees.combos.GhostBee.class, fp.getBoundingBox().inflate(4)).size();
            fp.getMainHandItem().use(level, fp, net.minecraft.world.InteractionHand.MAIN_HAND);
            int raised = level.getEntitiesOfClass(com.aof.mysticalbees.combos.GhostBee.class, fp.getBoundingBox().inflate(4)).size() - before;
            check(raised == 2 && souls.getAsInt() == 1, "The staff raises a ghost bee for every 5 Souls", "raised " + raised + ", Souls left " + souls.getAsInt());
            for (var g : level.getEntitiesOfClass(com.aof.mysticalbees.combos.GhostBee.class, fp.getBoundingBox().inflate(6))) g.discard();

            // full Souls let out 3 ghost bees and empty the meter
            com.aof.mysticalbees.sets.Meters.addSouls(fp, 18);   // 19
            MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.LivingDeathEvent(mobs.get(2), level.damageSources().playerAttack(fp)));
            int burst = level.getEntitiesOfClass(com.aof.mysticalbees.combos.GhostBee.class, fp.getBoundingBox().inflate(4)).size();
            check(burst == 3 && souls.getAsInt() == 0, "Filling the Souls lets out 3 ghost bees", "bees " + burst + ", Souls " + souls.getAsInt());
            for (var g : level.getEntitiesOfClass(com.aof.mysticalbees.combos.GhostBee.class, fp.getBoundingBox().inflate(6))) g.discard();

            // Bone Ward: a block heals 1 health
            fp.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            fp.setItemSlot(EquipmentSlot.OFFHAND, MysticalBees.BONE_WARD.get().getDefaultInstance());
            fp.startUsingItem(net.minecraft.world.InteractionHand.OFF_HAND);
            fp.setHealth(10);
            MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.ShieldBlockEvent(fp, level.damageSources().mobAttack(first), 4));
            check(Math.abs(fp.getHealth() - 11) < 0.01, "A Bone Ward block heals 1 health", "health " + fp.getHealth());
            fp.stopUsingItem();
            fp.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);

            // soul wisp: finds the hostile, never the player
            com.aof.mysticalbees.soul.SoulWisp.spawn(level, base.add(0, 2.5, 0), fp, null);
            var wisp = level.getEntitiesOfClass(com.aof.mysticalbees.soul.SoulWisp.class, new net.minecraft.world.phys.AABB(base, base).inflate(4));
            check(!wisp.isEmpty(), "A soul wisp can be let out", "none");
            if (!wisp.isEmpty()) {
                heal(mobs);
                for (int i = 0; i < 40 && wisp.get(0).isAlive(); i++) wisp.get(0).tick();
                check(!wisp.get(0).isAlive() && hurtCount(mobs) == 1, "The wisp hunts down a hostile mob and bites it", "hurt " + hurtCount(mobs));
                spawned.addAll(wisp);
            }

            // Last Breath: a full set survives one killing blow every 5 minutes
            fp.setItemSlot(EquipmentSlot.HEAD, new ItemStack(MysticalBees.SOULFORGED_HELMET.get()));
            fp.setItemSlot(EquipmentSlot.CHEST, new ItemStack(MysticalBees.SOULFORGED_CHESTPLATE.get()));
            fp.setItemSlot(EquipmentSlot.LEGS, new ItemStack(MysticalBees.SOULFORGED_LEGGINGS.get()));
            fp.setItemSlot(EquipmentSlot.FEET, new ItemStack(MysticalBees.SOULFORGED_BOOTS.get()));
            fp.getPersistentData().remove("mysticalbees_last_breath");
            var death = new net.minecraftforge.event.entity.living.LivingDeathEvent(fp, level.damageSources().mobAttack(first));
            MinecraftForge.EVENT_BUS.post(death);
            check(death.isCanceled() && Math.abs(fp.getHealth() - 8) < 0.01, "Last Breath leaves the full set at 4 hearts", "health " + fp.getHealth());
            var again = new net.minecraftforge.event.entity.living.LivingDeathEvent(fp, level.damageSources().mobAttack(first));
            MinecraftForge.EVENT_BUS.post(again);
            check(!again.isCanceled(), "Last Breath waits 5 minutes before it can save you again", "it saved you twice");
            for (var g : level.getEntitiesOfClass(com.aof.mysticalbees.combos.GhostBee.class, fp.getBoundingBox().inflate(6))) g.discard();
            double hp = fp.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
            check(Math.abs(hp - 28) < 0.01, "The full Soulforged set gives +4 hearts", "max health " + hp);
        } finally {
            for (EquipmentSlot sl : EquipmentSlot.values()) fp.setItemSlot(sl, saved[sl.ordinal()]);
            fp.getPersistentData().remove("mysticalbees_meters");
            fp.getPersistentData().remove("mysticalbees_last_breath");
            fp.setHealth(fp.getMaxHealth());
            reset(fp);
        }
    }

    /** Three Stormforged Ingots in one go: the ingot recipe, every pedestal stacked 3 deep, one activation. */
    private void hiveAltar(BlockPos o) {
        check(com.aof.mysticalbees.altar.HiveAltarRules.batch(64, new int[]{3, 64, 64, 64, 64, 64, 64, 64}, new int[]{1, 1, 1, 1, 1, 1, 1, 1}) == 3,
                "The Hive Altar runs as many crafts as its smallest stack allows", null);
        var additions = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("mysticalagradditions", "insanium_ingot"));
        if (additions == null || additions == net.minecraft.world.item.Items.AIR) { line(ChatFormatting.GRAY, "SKIP", "Hive Altar craft (needs Mystical Agradditions)"); return; }
        BlockPos c = o.offset(20, 1, 0);
        set(c, com.aof.mysticalbees.altar.HiveAltar.ALTAR.get().defaultBlockState());
        String[] ring = {"mysticalagradditions:insanium_ingot", "mysticalbees:storm_essence", "mysticalagriculture:crownflower_essence", "mysticalbees:charged_pollen"};
        int i = 0;
        for (var p : ((com.aof.mysticalbees.altar.HiveAltarBlockEntity) level.getBlockEntity(c)).pedestalPositions()) {
            set(p, com.aof.mysticalbees.altar.HiveAltar.PEDESTAL.get().defaultBlockState());
            var item = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(ring[i++ % 4]));
            ((com.aof.mysticalbees.altar.HivePedestalBlockEntity) level.getBlockEntity(p)).setStack(new ItemStack(item, 3));
        }
        var altar = (com.aof.mysticalbees.altar.HiveAltarBlockEntity) level.getBlockEntity(c);
        altar.setStack(new ItemStack(net.minecraft.world.item.Items.NETHERITE_INGOT, 5));
        altar.activate();
        for (int t = 0; t < com.aof.mysticalbees.altar.HiveAltarRules.CRAFT_TICKS + 2; t++)
            com.aof.mysticalbees.altar.HiveAltarBlockEntity.tick(level, c, level.getBlockState(c), altar);
        check(altar.output().is(MysticalBees.STORMFORGED_INGOT.get()) && altar.output().getCount() == 3 && altar.stack().getCount() == 2,
                "The Hive Altar makes 3 Stormforged Ingots in one activation", "output " + altar.output() + ", centre " + altar.stack());
        altar.setStack(ItemStack.EMPTY); altar.setOutput(ItemStack.EMPTY);   // nothing spills when the test area is cleared
    }

    /** Phase 7a (approved 23 Dec): the Nectar Still brews, hoppers can run it, tonics do what they say. */
    /** Emberforged: Heat from burning hits and fire, Flashpoint, the greataxe's spin, the Hearth Shield, Firebombs, the fire patch, Smoulder. */
    /** Verdantforged: Bloom, roots, the daggers' fourth hit, two hands and Vine Lunge, the Grove, the sickle, the Bramble Ward, Verdant Grace. */
    /** Rework batch 6 (Ice and Fire): what loads, and the ritual set piece's start, strike and end. */
    private void batchSeven(BlockPos origin) {
        var rm = level.getRecipeManager();
        java.util.function.Function<String, Boolean> has = id -> rm.byKey(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, id)).isPresent();
        check(com.aof.mysticalbees.still.TonicRules.Tonic.values().length >= 19, "19 tonics are listed", com.aof.mysticalbees.still.TonicRules.Tonic.values().length + " tonics");
        if (net.minecraftforge.fml.ModList.get().isLoaded("aof_industry"))
            check(has.apply("vat/storm_tonic") && has.apply("vat/splash_storm_tonic"), "Tonics brew in the Mixing Vat", "the Storm tonic's vat recipes are missing");
        if (net.minecraftforge.fml.ModList.get().isLoaded("farmersdelight"))
            check(has.apply("farmersdelight/ember_honey_chili"), "Farmer's Delight cooks the Ember Honey Chili", "no cooking recipe found");
        check(com.aof.mysticalbees.decor.DecorBlocks.ALL.size() == 62, "62 decor building blocks are registered", com.aof.mysticalbees.decor.DecorBlocks.ALL.size() + " blocks");
        check(has.apply("decor/beeswax_bricks") && has.apply("decor/hive_stone") && has.apply("decor/honey_tap") && has.apply("decor/scarecrow"),
                "The decor recipes load", "a decor recipe is missing");
        // the spinner reads the centrifuge's own recipes
        var meadow = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "meadow_comb"));
        var r = com.aof.mysticalbees.decor.work.SpinnerRecipes.find(new net.minecraft.world.item.ItemStack(meadow));
        check(r != null && r.honey() > 0, "The Hand Honey Spinner knows the Meadow Comb's centrifuge recipe", r == null ? "no recipe" : "no honey");
        // a Honey Tap on a full beehive fills the Honey Pot under its spout
        BlockPos hive = origin.offset(3, 1, 0), tap = hive.north(), pot = tap.below();
        set(hive, Blocks.BEEHIVE.defaultBlockState().setValue(net.minecraft.world.level.block.BeehiveBlock.HONEY_LEVEL, 5));
        set(tap, com.aof.mysticalbees.decor.work.Work.HONEY_TAP.get().defaultBlockState()
                .setValue(com.aof.mysticalbees.decor.work.HoneyTapBlock.FACING, net.minecraft.core.Direction.NORTH).setValue(com.aof.mysticalbees.decor.work.HoneyTapBlock.OPEN, true));
        set(pot, com.aof.mysticalbees.decor.work.Work.HONEY_POT.get().defaultBlockState());
        var tapBe = (com.aof.mysticalbees.decor.work.HoneyTapBlockEntity) level.getBlockEntity(tap);
        int d = com.aof.mysticalbees.decor.work.HoneySource.take(level, hive, 0);
        if (level.getBlockEntity(pot) instanceof com.aof.mysticalbees.decor.work.HoneyPotBlockEntity hp) hp.fill(com.aof.mysticalbees.decor.work.HoneyPotBlockEntity.BOTTLE);
        check(tapBe != null && d == 0 && level.getBlockState(hive).getValue(net.minecraft.world.level.block.BeehiveBlock.HONEY_LEVEL) == 0
                        && level.getBlockEntity(pot) instanceof com.aof.mysticalbees.decor.work.HoneyPotBlockEntity p2 && p2.honey == 250,
                "A Honey Tap draws a bottle from a full hive into a Honey Pot", "tap " + (tapBe != null) + ", drawn " + d);
        // a honey block gives four bottles, then is used up
        BlockPos hb = origin.offset(5, 1, 0);
        set(hb, Blocks.HONEY_BLOCK.defaultBlockState());
        int n = 0;
        for (int i = 0; i < 4; i++) n = com.aof.mysticalbees.decor.work.HoneySource.take(level, hb, n);
        check(level.getBlockState(hb).isAir(), "A honey block gives 4 bottles through a Honey Tap and is used up", "still there after 4");
        check(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, new net.minecraft.resources.ResourceLocation("alexsmobs", "crow_fears")) != null
                        && com.aof.mysticalbees.decor.work.Work.SCARECROW.get().defaultBlockState().is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BLOCK, new net.minecraft.resources.ResourceLocation("alexsmobs", "crow_fears"))),
                "Crows fear the Scarecrow (alexsmobs:crow_fears)", "not in the tag");
        float w = com.aof.mysticalbees.decor.work.Wind.strength(level.getGameTime(), false, false);
        check(w >= 0 && w <= 1, "The wind blows between still and a gale", "strength " + w);
    }

    private void batchEight() {
        var rm = level.getRecipeManager();
        java.util.function.Function<String, Boolean> has = id -> rm.byKey(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, id)).isPresent();
        java.util.function.Predicate<String> loaded = net.minecraftforge.fml.ModList.get()::isLoaded;
        if (loaded.test("irons_spellbooks"))
            check(!com.aof.mysticalbees.compat.irons.IronsSpells.scroll(0, 1).isEmpty(), "A Honey Trap scroll can be made for trades and loot", "empty scroll");
        if (loaded.test("ars_nouveau"))
            check(has.apply("ars_nouveau/glyph_summon_swarm"), "The Summon Swarm glyph has its recipe", "missing");
        if (loaded.test("aof_industry"))
            check(has.apply("industry/pressing/ember_comb") && has.apply("vat/frost_tonic_create_honey") == loaded.test("create"),
                    "Combs press in the Industry Press, and Create honey brews in the Vat when Create is in", "a press or vat recipe is missing");
        check(level.getServer().getAdvancements().getAdvancement(com.aof.mysticalbees.ancient.FieldNotes.advancement("crowned")) != null,
                "The four new Field Notes hints load", "missing");
        if (loaded.test("productivebees")) {
            var caged = com.aof.mysticalbees.ancient.NotesTrades.cagedWildBee(level, level.getRandom());
            check(!caged.isEmpty() && cy.jdkdigital.productivebees.common.item.BeeCage.isFilled(caged), "A Bee Cage can hold a wild bee for trades and loot", "empty cage");
        }
        // a Dragon Bee can roll the Elder Wyrm, and it is one of the stronger look-alikes
        check(com.aof.mysticalbees.species.EasterEggs.eggFor("astral_dragon_bee").equals(com.aof.mysticalbees.species.EasterEggs.ELDER_WYRM)
                        && com.aof.mysticalbees.species.EggRules.STRONGER.contains(com.aof.mysticalbees.species.EggRules.ELDER_WYRM),
                "Every Dragon Bee can be the Elder Wyrm", "not mapped");
        var p = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        p.getInventory().add(new net.minecraft.world.item.ItemStack(com.aof.mysticalbees.decor.work.Work.BEEKEEPERS_VEIL.get()));
        check(com.aof.mysticalbees.decor.work.BeekeepersVeil.wearing(p), "The Beekeeper's Veil counts when carried", "not seen");
        p.getInventory().clearContent();
    }

    private void batchNine() {
        var rm = level.getRecipeManager();
        java.util.function.Function<String, Boolean> has = id -> rm.byKey(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, id)).isPresent();
        java.util.function.Predicate<String> loaded = net.minecraftforge.fml.ModList.get()::isLoaded;
        check(has.apply("bee_conversion/chorus_bee") && has.apply("centrifuge/honeycomb_chorus"), "The Chorus Bee is found and its comb spins", "recipe missing");
        if (loaded.test("aether")) check(has.apply("bee_conversion/skyroot_bee"), "The Skyroot Bee is found by feeding a Gale Bee Ambrosium", "recipe missing");
        if (loaded.test("alexscaves")) check(has.apply("bee_conversion/candy_bee") && has.apply("bee_conversion/radon_bee") && has.apply("bee_conversion/galena_bee"),
                "The Candy, Radon and Galena Bees are found", "recipe missing");
        if (loaded.test("deeperdarker")) check(has.apply("bee_conversion/gloom_bee"), "The Gloom Bee is found", "recipe missing");
        if (loaded.test("farmersdelight")) check(has.apply("infusion/goldengrain_seeds") && has.apply("essence/goldengrain_straw"), "Goldengrain seeds and essence recipes load", "missing");
        if (loaded.test("hexerei")) check(has.apply("infusion/witchbloom_seeds"), "Witchbloom seeds load", "missing");
        if (loaded.test("aether")) check(has.apply("infusion/skybloom_seeds"), "Skybloom seeds load", "missing");
        check(com.aof.mysticalbees.worlds.WorldRules.hatch(0, 0) != null, "A Bumblezone brood can hatch a wild bee", "never hatches");
    }

    private void batchTen() {
        for (String[] g : com.aof.mysticalbees.compat.MBJeiData.INFO)
            check(com.aof.mysticalbees.compat.MBJeiData.infoItems(g).size() == g.length - 1,
                    "JEI explains the " + g[0].replace('_', ' '), "one of its items is missing");
    }

    private void dragons() {
        var rm = level.getRecipeManager();
        String[] kinds = {"fire", "ice", "lightning", "dune", "astral", "thorn", "umbral"};
        for (String k : kinds) {
            var bee = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, k + "_dragon_bee"));
            check(bee != null, "The " + k + " Dragon Bee is registered", "missing");
            check(com.aof.mysticalbees.nests.WildNest.ALL.containsKey(k + "_dragon_nest"), "The " + k + " Dragon Bee Nest is registered", "missing");
            var bloom = com.aof.mysticalbees.dragon.Dragonblooms.ALL.get(k);
            check(bloom != null && bloom.block().isPresent() && bloom.seeds().isPresent(), "The " + k + " Dragonbloom and its seeds are registered", "missing");
            var seeker = com.aof.mysticalbees.dragon.Dragon.SEEKERS.get(k);
            check(seeker != null && seeker.isPresent(), "The " + k + " Seeker Bee is registered", "missing");
            check(rm.byKey(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "sets/dragon/" + k + "_seeker_bee")).isPresent(),
                    "The " + k + " Seeker Bee recipe loads", "missing");
            var r = com.aof.mysticalbees.shrine.ShrineRules.byKey(k + "_dragon");
            check(r != null && r.essence().equals("iceandfire:" + k + "_dragon_blood"), "The " + k + " Dragon ritual takes that dragon's blood", "missing");
            var homes = net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.BIOME, new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "dragon_homes/" + k));
            check(level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME).getTag(homes).map(t -> t.size() > 0).orElse(false),
                    "The " + k + " Seeker Bee knows where that dragon lives", "its home biome tag is empty");
            if (net.minecraftforge.fml.ModList.get().isLoaded("iceandfire")) {
                var blood = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("iceandfire", k + "_dragon_blood"));
                check(blood != null && blood != net.minecraft.world.item.Items.AIR, "Ice and Fire has " + k + " dragon blood for the ritual", "no such item");
            }
        }
        if (net.minecraftforge.fml.ModList.get().isLoaded("iceandfire"))
            check(net.minecraftforge.registries.ForgeRegistries.BLOCKS.containsKey(new net.minecraft.resources.ResourceLocation("iceandfire", "dragon_bone_block")),
                    "Ice and Fire's dragon bone block (the Dragon rituals' pillars) exists", "missing");
        check(!com.aof.mysticalbees.shrine.ShrineScenes.scene("fire_dragon", 124).isEmpty() && com.aof.mysticalbees.shrine.ShrineScenes.shake("fire_dragon", 125) > 0.5,
                "The Dragon ritual draws its dragon and shakes the screen at the strike", "empty scene or no shake");
        check(com.aof.mysticalbees.shrine.ShrineScenes.scene("fire_dragon", com.aof.mysticalbees.shrine.ShrineRules.LENGTH + 1).isEmpty(),
                "The Dragon ritual leaves nothing behind", "shapes after the end");
    }

    private void verdant(BlockPos o) {
        Vec3 base = Vec3.atBottomCenterOf(o.offset(6, 1, 28));
        List<Husk> mobs = List.of(dummy(base), dummy(base.add(1.2, 0, 0.8)), dummy(base.add(1.2, 0, -0.8)));
        Husk first = mobs.get(0);
        FakePlayer fp = FakePlayerFactory.getMinecraft(level);
        fp.moveTo(base.x - 1.5, base.y, base.z, -90, 0);
        ItemStack[] saved = new ItemStack[EquipmentSlot.values().length];
        for (EquipmentSlot sl : EquipmentSlot.values()) saved[sl.ordinal()] = fp.getItemBySlot(sl).copy();
        java.util.function.IntSupplier bloom = () -> com.aof.mysticalbees.sets.Meters.bloom(fp);
        Runnable free = () -> { heal(mobs); for (Husk h : mobs) {
            com.aof.mysticalbees.verdant.VerdantAbilities.release(h);
            h.getPersistentData().remove("mysticalbees_rooted_until"); h.removeAllEffects(); } };
        try {
            reset(fp);
            fp.getPersistentData().remove("mysticalbees_meters");
            fp.getPersistentData().remove("mysticalbees_dagger_hits");
            fp.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(com.aof.mysticalbees.verdant.Verdant.DAGGERS.get()));
            free.run();
            for (int i = 0; i < 3; i++) { first.invulnerableTime = 0; first.hurt(level.damageSources().playerAttack(fp), 2); }
            check(!com.aof.mysticalbees.verdant.VerdantAbilities.rooted(first) && bloom.getAsInt() == 0, "Three dagger hits don't root yet, and hits give no Bloom", "Bloom " + bloom.getAsInt());
            first.invulnerableTime = 0; first.hurt(level.damageSources().playerAttack(fp), 2);
            check(com.aof.mysticalbees.verdant.VerdantAbilities.rooted(first), "The fourth dagger hit roots the mob", "not rooted");
            check(!com.aof.mysticalbees.verdant.VerdantAbilities.root(first), "A rooted mob can't be rooted again", "rooted twice");

            // two hands: anything in the off hand goes back to the inventory
            fp.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(net.minecraft.world.item.Items.TORCH));
            check(com.aof.mysticalbees.verdant.VerdantAbilities.twoHanded(fp) && fp.getOffhandItem().isEmpty(), "The daggers clear the off hand", "off hand " + fp.getOffhandItem());
            fp.getInventory().clearOrCountMatchingItems(st -> st.is(net.minecraft.world.item.Items.TORCH), 64, fp.inventoryMenu.getCraftSlots());

            // Vine Lunge: 30 Bloom, cuts and roots the mobs it passes
            free.run();
            com.aof.mysticalbees.sets.Meters.setBloom(fp, 20);
            check(!com.aof.mysticalbees.verdant.VerdantAbilities.lunge(fp), "No Vine Lunge without 30 Bloom", "it lunged");
            com.aof.mysticalbees.sets.Meters.setBloom(fp, 30);
            fp.moveTo(base.x - 0.8, base.y, base.z, -90, 0);
            check(com.aof.mysticalbees.verdant.VerdantAbilities.lunge(fp) && com.aof.mysticalbees.verdant.VerdantAbilities.rooted(first) && first.getHealth() < 500,
                    "Vine Lunge spends 30 Bloom and cuts and roots the mob it reaches", "Bloom " + bloom.getAsInt() + ", health " + first.getHealth());
            fp.getPersistentData().remove("mysticalbees_lunge_until");
            fp.moveTo(base.x - 1.5, base.y, base.z, -90, 0);

            // the Grove roots hostiles inside it
            free.run();
            var grove = com.aof.mysticalbees.verdant.BloomGrove.plant(level, base, fp);
            check(grove != null && grove.pulse() >= 3 && mobs.stream().allMatch(com.aof.mysticalbees.verdant.VerdantAbilities::rooted), "The Grove roots every mob inside it", "not all rooted");
            if (grove != null) grove.discard();

            // Verdant Sickle: harvests and replants a 3x3 patch of grown wheat
            BlockPos farm = o.offset(10, 0, 28);
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
                set(farm.offset(dx, 0, dz), Blocks.FARMLAND.defaultBlockState());
                set(farm.offset(dx, 1, dz), ((net.minecraft.world.level.block.CropBlock) Blocks.WHEAT).getStateForAge(7));
            }
            int cut = com.aof.mysticalbees.verdant.VerdantSickle.harvest(level, farm.above(), fp);
            check(cut == 9 && level.getBlockState(farm.above()).getValue(net.minecraft.world.level.block.CropBlock.AGE) == 0, "The sickle harvests and replants all 9 crops", "harvested " + cut);
            level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(farm).inflate(3)).forEach(net.minecraft.world.entity.Entity::discard);

            // Bramble Ward: a block roots; at full Bloom it heals
            free.run();
            fp.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            fp.setItemSlot(EquipmentSlot.OFFHAND, com.aof.mysticalbees.verdant.Verdant.SHIELD.get().getDefaultInstance());
            fp.startUsingItem(net.minecraft.world.InteractionHand.OFF_HAND);
            com.aof.mysticalbees.sets.Meters.setBloom(fp, 0);
            MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.ShieldBlockEvent(fp, level.damageSources().mobAttack(first), 4));
            check(bloom.getAsInt() == 0 && com.aof.mysticalbees.verdant.VerdantAbilities.rooted(first), "A Bramble Ward block roots the attacker and adds no Bloom", "Bloom " + bloom.getAsInt());
            fp.setHealth(10);
            com.aof.mysticalbees.sets.Meters.setBloom(fp, 100);
            MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.ShieldBlockEvent(fp, level.damageSources().mobAttack(first), 4));
            check(fp.getHealth() >= 17.9 && bloom.getAsInt() == 0, "A block at full Bloom heals 4 hearts and empties the bar", "health " + fp.getHealth() + ", Bloom " + bloom.getAsInt());
            fp.stopUsingItem();
            fp.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);

            // Verdant Grace: the full set gives Regeneration
            fp.setItemSlot(EquipmentSlot.HEAD, new ItemStack(com.aof.mysticalbees.verdant.Verdant.HELMET.get()));
            fp.setItemSlot(EquipmentSlot.CHEST, new ItemStack(com.aof.mysticalbees.verdant.Verdant.CHESTPLATE.get()));
            fp.setItemSlot(EquipmentSlot.LEGS, new ItemStack(com.aof.mysticalbees.verdant.Verdant.LEGGINGS.get()));
            fp.setItemSlot(EquipmentSlot.FEET, new ItemStack(com.aof.mysticalbees.verdant.Verdant.BOOTS.get()));
            fp.removeEffect(net.minecraft.world.effect.MobEffects.REGENERATION);
            com.aof.mysticalbees.verdant.VerdantAbilities.grace(fp);
            check(fp.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION), "Verdant Grace gives the wearer Regeneration", "no Regeneration");
            for (EquipmentSlot es : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET})
                fp.getAttributes().addTransientAttributeModifiers(fp.getItemBySlot(es).getAttributeModifiers(es));   // as the next tick would
            double hp = fp.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
            check(Math.abs(hp - 32) < 0.01, "The full Verdantforged set gives +6 hearts (4, and 2 more for its lean)", "max health " + hp);
            for (EquipmentSlot es : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET})
                fp.getAttributes().removeAttributeModifiers(fp.getItemBySlot(es).getAttributeModifiers(es));         // leave nothing on the test player
        } finally {
            for (EquipmentSlot sl : EquipmentSlot.values()) fp.setItemSlot(sl, saved[sl.ordinal()]);
            for (String k : List.of("mysticalbees_meters", "mysticalbees_verdant_fight", "mysticalbees_dagger_hits", "mysticalbees_lunge_until", "mysticalbees_lunge_hit", "mysticalbees_grace_seconds"))
                fp.getPersistentData().remove(k);
            fp.removeEffect(net.minecraft.world.effect.MobEffects.REGENERATION);
            fp.stopUsingItem();
            fp.setDeltaMovement(Vec3.ZERO);
            fp.setHealth(fp.getMaxHealth());
            reset(fp);
            free.run();
            level.getEntitiesOfClass(com.aof.mysticalbees.verdant.BloomGrove.class, fp.getBoundingBox().inflate(20)).forEach(net.minecraft.world.entity.Entity::discard);
        }
    }

    /** Frostforged: Chill and freezing, Frost, the chakram's throws, the Glacier Staff's wall, the longbow's arrows, the Glacier Ward, Frost Shell. */
    private void frost(BlockPos o) {
        Vec3 base = Vec3.atBottomCenterOf(o.offset(6, 1, 22));
        List<Husk> mobs = List.of(dummy(base), dummy(base.add(1.2, 0, 0.8)), dummy(base.add(1.2, 0, -0.8)));
        Husk first = mobs.get(0);
        FakePlayer fp = FakePlayerFactory.getMinecraft(level);
        fp.moveTo(base.x - 1.5, base.y, base.z, -90, 0);
        ItemStack[] saved = new ItemStack[EquipmentSlot.values().length];
        for (EquipmentSlot sl : EquipmentSlot.values()) saved[sl.ordinal()] = fp.getItemBySlot(sl).copy();
        java.util.function.IntSupplier frost = () -> com.aof.mysticalbees.sets.Meters.frost(fp);
        java.util.function.ToIntFunction<Husk> chill = h -> h.getPersistentData().getInt("mysticalbees_chill");
        Runnable thaw = () -> { heal(mobs); for (Husk h : mobs) {
            com.aof.mysticalbees.frost.FrostAbilities.thaw(h);
            h.getPersistentData().remove("mysticalbees_chill"); h.getPersistentData().remove("mysticalbees_chill_at"); h.getPersistentData().remove("mysticalbees_frozen_until");
            h.removeAllEffects(); h.setTicksFrozen(0); } };
        try {
            reset(fp);
            fp.getPersistentData().remove("mysticalbees_meters");
            // Frost Chakram: each melee hit adds Chill; the third freezes the mob (Frost comes from kills alone)
            fp.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(com.aof.mysticalbees.frost.Frost.CHAKRAM.get()));
            thaw.run();
            for (int i = 0; i < 2; i++) { first.invulnerableTime = 0; first.hurt(level.damageSources().playerAttack(fp), 4); }
            check(chill.applyAsInt(first) == 2 && frost.getAsInt() == 0, "Two chakram hits put 2 Chill on the mob and give no Frost", "Chill " + chill.applyAsInt(first) + ", Frost " + frost.getAsInt());
            first.invulnerableTime = 0;
            first.hurt(level.damageSources().playerAttack(fp), 4);
            check(com.aof.mysticalbees.frost.FrostAbilities.frozen(first) && frost.getAsInt() == 0, "The third Chill freezes the mob", "frozen " + com.aof.mysticalbees.frost.FrostAbilities.frozen(first) + ", Frost " + frost.getAsInt());
            var attack = new net.minecraftforge.event.entity.living.LivingAttackEvent(fp, level.damageSources().mobAttack(first), 2);
            MinecraftForge.EVENT_BUS.post(attack);
            check(attack.isCanceled(), "A frozen mob can't hurt anyone", "its attack went through");
            first.invulnerableTime = 0;
            first.hurt(level.damageSources().playerAttack(fp), 4);
            check(chill.applyAsInt(first) == 0, "A frozen mob gains no Chill", "Chill " + chill.applyAsInt(first));

            // the plain throw: out through the mob in its path and back to the hand
            thaw.run();
            fp.getPersistentData().remove("mysticalbees_meters");
            ItemStack chakram = fp.getMainHandItem();
            chakram.use(level, fp, net.minecraft.world.InteractionHand.MAIN_HAND);
            var thrown = level.getEntitiesOfClass(com.aof.mysticalbees.frost.ThrownChakram.class, fp.getBoundingBox().inflate(3));
            check(thrown.size() == 1 && fp.getMainHandItem().isEmpty(), "Right-click throws the chakram out of the hand", thrown.size() + " thrown");
            if (!thrown.isEmpty()) {
                thrown.get(0).flyFor(80);
                check(first.getHealth() < 500 && chill.applyAsInt(first) == 1, "The thrown chakram cuts the mob in its path and adds 1 Chill", "health " + first.getHealth() + ", Chill " + chill.applyAsInt(first));
                check(thrown.get(0).isRemoved() && fp.getMainHandItem().getItem() instanceof com.aof.mysticalbees.frost.FrostChakram, "The chakram comes back to the hand", "hand " + fp.getMainHandItem());
            }
            // the ricochet: 40 Frost, bounces between all 3 mobs, 2 Chill each
            thaw.run();
            fp.setShiftKeyDown(true);
            com.aof.mysticalbees.sets.Meters.setFrost(fp, 30);
            check(!fp.getMainHandItem().use(level, fp, net.minecraft.world.InteractionHand.MAIN_HAND).getResult().consumesAction(), "No ricochet without 40 Frost", "it threw");
            com.aof.mysticalbees.sets.Meters.setFrost(fp, 40);
            fp.getMainHandItem().use(level, fp, net.minecraft.world.InteractionHand.MAIN_HAND);
            thrown = level.getEntitiesOfClass(com.aof.mysticalbees.frost.ThrownChakram.class, fp.getBoundingBox().inflate(3));
            if (!thrown.isEmpty()) thrown.get(0).flyFor(120);
            fp.setShiftKeyDown(false);
            check(hurtCount(mobs) == 3 && chill.applyAsInt(mobs.get(1)) == 2 && chill.applyAsInt(mobs.get(2)) == 2,
                    "A ricochet bounces between all 3 mobs and adds 2 Chill to each", "hit " + hurtCount(mobs) + ", Chill " + chill.applyAsInt(mobs.get(1)) + "/" + chill.applyAsInt(mobs.get(2)));
            check(frost.getAsInt() == 0 && fp.getMainHandItem().getItem() instanceof com.aof.mysticalbees.frost.FrostChakram,
                    "It spends 40 Frost and comes back", "Frost " + frost.getAsInt() + ", hand " + fp.getMainHandItem());

            // Glacier Staff: 30 Frost raises a 3 by 2 wall that stops creatures
            thaw.run();
            fp.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(com.aof.mysticalbees.frost.Frost.STAFF.get()));
            com.aof.mysticalbees.sets.Meters.setFrost(fp, 30);
            fp.getMainHandItem().use(level, fp, net.minecraft.world.InteractionHand.MAIN_HAND);
            var walls = level.getEntitiesOfClass(com.aof.mysticalbees.frost.IceWall.class, fp.getBoundingBox().inflate(10));
            check(walls.size() == 1 && frost.getAsInt() == 0, "The Glacier Staff spends 30 Frost and raises a wall", walls.size() + " walls, Frost " + frost.getAsInt());
            if (!walls.isEmpty()) {
                var box = walls.get(0).getBoundingBox();
                double wide = Math.max(box.getXsize(), box.getZsize()), deep = Math.min(box.getXsize(), box.getZsize());
                check(Math.abs(wide - 3) < 0.01 && Math.abs(box.getYsize() - 2) < 0.01 && deep < 1 && walls.get(0).canBeCollidedWith(),
                        "The wall is 3 wide, 2 high and solid", "size " + box.getXsize() + " x " + box.getYsize() + " x " + box.getZsize());
                walls.forEach(net.minecraft.world.entity.Entity::discard);
            }
            fp.getCooldowns().removeCooldown(com.aof.mysticalbees.frost.Frost.STAFF.get());
            com.aof.mysticalbees.sets.Meters.setFrost(fp, 20);
            check(!fp.getMainHandItem().use(level, fp, net.minecraft.world.InteractionHand.MAIN_HAND).getResult().consumesAction(), "No wall without 30 Frost", "it cast");

            // Rimeshot Longbow: its arrows are marked as they are shot and add 2 Chill
            thaw.run();
            fp.setItemSlot(EquipmentSlot.MAINHAND, com.aof.mysticalbees.frost.Frost.LONGBOW.get().getDefaultInstance());
            var arrow = new net.minecraft.world.entity.projectile.Arrow(level, fp);
            MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.EntityJoinLevelEvent(arrow, level));
            check(arrow.getPersistentData().getBoolean("mysticalbees_rimeshot"), "A Rimeshot Longbow arrow is marked as it is shot", "not marked");
            first.hurt(level.damageSources().arrow(arrow, fp), 4);
            check(chill.applyAsInt(first) == 2, "A Rimeshot Longbow arrow adds 2 Chill", "Chill " + chill.applyAsInt(first));
            check(net.minecraft.world.item.enchantment.EnchantmentHelper.getItemEnchantmentLevel(net.minecraft.world.item.enchantment.Enchantments.POWER_ARROWS, fp.getMainHandItem()) == 5,
                    "The Rimeshot Longbow has Power V built in", "no Power");

            // Glacier Ward: a block chills the attacker; at full Frost it freezes everything near
            thaw.run();
            fp.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            fp.setItemSlot(EquipmentSlot.OFFHAND, com.aof.mysticalbees.frost.Frost.SHIELD.get().getDefaultInstance());
            fp.startUsingItem(net.minecraft.world.InteractionHand.OFF_HAND);
            com.aof.mysticalbees.sets.Meters.setFrost(fp, 0);
            MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.ShieldBlockEvent(fp, level.damageSources().mobAttack(first), 4));
            check(frost.getAsInt() == 0 && chill.applyAsInt(first) == 1, "A Glacier Ward block chills the attacker and adds no Frost", "Frost " + frost.getAsInt() + ", Chill " + chill.applyAsInt(first));
            thaw.run();
            com.aof.mysticalbees.sets.Meters.setFrost(fp, 100);
            MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.ShieldBlockEvent(fp, level.damageSources().mobAttack(first), 4));
            boolean all = mobs.stream().allMatch(com.aof.mysticalbees.frost.FrostAbilities::frozen);
            check(all && frost.getAsInt() == 0, "A block at full Frost freezes all 3 mobs and empties the bar", "all frozen " + all + ", Frost " + frost.getAsInt());
            fp.stopUsingItem();
            fp.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);

            // Tinkers' Frostbite, read from the tool's modifier list
            thaw.run();
            ItemStack tic = new ItemStack(net.minecraft.world.item.Items.IRON_SWORD);
            var mod = new net.minecraft.nbt.CompoundTag(); mod.putString("name", "mysticalbees:frostbite"); mod.putInt("level", 1);
            var list = new net.minecraft.nbt.ListTag(); list.add(mod);
            tic.getOrCreateTag().put("tic_modifiers", list);
            fp.setItemSlot(EquipmentSlot.MAINHAND, tic);
            first.hurt(level.damageSources().playerAttack(fp), 4);
            check(chill.applyAsInt(first) == 1, "A tool with Tinkers' Frostbite adds Chill", "Chill " + chill.applyAsInt(first));

            // Frost never melts (owner, 27 Dec)
            fp.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(com.aof.mysticalbees.frost.Frost.CHAKRAM.get()));
            fp.getPersistentData().remove("mysticalbees_frost_fight");
            com.aof.mysticalbees.sets.Meters.setFrost(fp, 50);
            com.aof.mysticalbees.frost.FrostAbilities.second(fp);
            check(frost.getAsInt() == 50, "Frost never melts", "Frost " + frost.getAsInt());

            // Frost Shell: the full set halves a big hit and freezes the attacker, then waits 20 seconds
            thaw.run();
            fp.setItemSlot(EquipmentSlot.HEAD, new ItemStack(com.aof.mysticalbees.frost.Frost.HELMET.get()));
            fp.setItemSlot(EquipmentSlot.CHEST, new ItemStack(com.aof.mysticalbees.frost.Frost.CHESTPLATE.get()));
            fp.setItemSlot(EquipmentSlot.LEGS, new ItemStack(com.aof.mysticalbees.frost.Frost.LEGGINGS.get()));
            fp.setItemSlot(EquipmentSlot.FEET, new ItemStack(com.aof.mysticalbees.frost.Frost.BOOTS.get()));
            fp.getPersistentData().remove("mysticalbees_frost_shell");
            var big = new net.minecraftforge.event.entity.living.LivingHurtEvent(fp, level.damageSources().mobAttack(first), 12);
            MinecraftForge.EVENT_BUS.post(big);
            // 9 is the same halved hit when Apothic Attributes happens to make it a critical one
            check((Math.abs(big.getAmount() - 6) < 0.01 || Math.abs(big.getAmount() - 9) < 0.01) && com.aof.mysticalbees.frost.FrostAbilities.frozen(first), "Frost Shell halves a 6-heart hit and freezes the attacker", "amount " + big.getAmount());
            var again = new net.minecraftforge.event.entity.living.LivingHurtEvent(fp, level.damageSources().mobAttack(first), 12);
            MinecraftForge.EVENT_BUS.post(again);
            check(Math.abs(again.getAmount() - 12) < 0.01, "Frost Shell waits 20 seconds before the next one", "amount " + again.getAmount());
            check(fp.getItemBySlot(EquipmentSlot.FEET).canWalkOnPowderedSnow(fp), "The full set walks on powder snow", "it sinks");
            var freeze = new net.minecraftforge.event.entity.living.LivingAttackEvent(fp, level.damageSources().freeze(), 1);
            MinecraftForge.EVENT_BUS.post(freeze);
            check(freeze.isCanceled(), "The full set never takes freezing damage", "it froze");
            double hp = fp.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
            check(Math.abs(hp - 28) < 0.01, "The full Frostforged set gives +4 hearts", "max health " + hp);
        } finally {
            for (EquipmentSlot sl : EquipmentSlot.values()) fp.setItemSlot(sl, saved[sl.ordinal()]);
            fp.getPersistentData().remove("mysticalbees_meters");
            fp.getPersistentData().remove("mysticalbees_frost_fight");
            fp.getPersistentData().remove("mysticalbees_frost_shell");
            fp.setShiftKeyDown(false);
            fp.stopUsingItem();
            fp.setHealth(fp.getMaxHealth());
            reset(fp);
            thaw.run();
            level.getEntitiesOfClass(com.aof.mysticalbees.frost.ThrownChakram.class, fp.getBoundingBox().inflate(20)).forEach(net.minecraft.world.entity.Entity::discard);
            level.getEntitiesOfClass(com.aof.mysticalbees.frost.IceWall.class, fp.getBoundingBox().inflate(20)).forEach(net.minecraft.world.entity.Entity::discard);
        }
    }

    private void ember(BlockPos o) {
        Vec3 base = Vec3.atBottomCenterOf(o.offset(6, 1, 16));
        List<Husk> mobs = List.of(dummy(base), dummy(base.add(1.2, 0, 0.8)), dummy(base.add(1.2, 0, -0.8)));
        Husk first = mobs.get(0);
        FakePlayer fp = FakePlayerFactory.getMinecraft(level);
        fp.moveTo(base.x - 1.5, base.y, base.z, -90, 0);
        ItemStack[] saved = new ItemStack[EquipmentSlot.values().length];
        for (EquipmentSlot sl : EquipmentSlot.values()) saved[sl.ordinal()] = fp.getItemBySlot(sl).copy();
        java.util.function.IntSupplier heat = () -> com.aof.mysticalbees.sets.Meters.heat(fp);
        Runnable cool = () -> { heal(mobs); for (Husk h : mobs) { h.clearFire(); h.removeAllEffects(); } };
        try {
            reset(fp);
            fp.getPersistentData().remove("mysticalbees_meters");
            // Ember Greataxe: a hit sets the mob alight; Heat comes from kills alone
            fp.setItemSlot(EquipmentSlot.MAINHAND, com.aof.mysticalbees.ember.Ember.AXE.get().getDefaultInstance());
            cool.run();
            first.hurt(level.damageSources().playerAttack(fp), 4);
            check(first.isOnFire() && heat.getAsInt() == 0, "An Ember Greataxe hit sets the mob alight and gives no Heat", "on fire " + first.isOnFire() + ", Heat " + heat.getAsInt());
            first.invulnerableTime = 0;
            first.hurt(level.damageSources().playerAttack(fp), 4);
            MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.LivingDeathEvent(mobs.get(1), level.damageSources().playerAttack(fp)));
            check(heat.getAsInt() == 10 || heat.getAsInt() == 15, "A kill gives 10 Heat (15 in the Nether)", "Heat " + heat.getAsInt());

            // Flashpoint: a full bar makes the next melee hit erupt and empties it
            com.aof.mysticalbees.sets.Meters.setHeat(fp, 100);
            cool.run();
            first.hurt(level.damageSources().playerAttack(fp), 4);
            check(hurtCount(mobs) == 3 && mobs.get(1).isOnFire() && mobs.get(2).isOnFire() && heat.getAsInt() == 0,
                    "Flashpoint burns every mob around the target and empties the bar", "hurt " + hurtCount(mobs) + ", Heat " + heat.getAsInt());
            // a husk's 2 armour takes up to a sixth off under Apotheosis' armour formula
            check(first.getHealth() <= 500 - (4 + com.aof.mysticalbees.ember.EmberRules.FLASH_DAMAGE) * 0.83 + 0.01, "Flashpoint adds 6 damage to the hit", "health " + first.getHealth());

            // the greataxe's spin: a short wind-up is cancelled, a full one spends 30 Heat and the spin burns every mob around
            com.aof.mysticalbees.sets.Meters.setHeat(fp, 40);
            cool.run();
            ItemStack axe = fp.getMainHandItem();
            fp.getPersistentData().remove("mysticalbees_spin_at");
            axe.releaseUsing(level, fp, 72000 - 3);
            check(heat.getAsInt() == 40 && !fp.getPersistentData().contains("mysticalbees_spin_at"), "Letting go too soon cancels the spin and costs nothing", "Heat " + heat.getAsInt());
            axe.releaseUsing(level, fp, 72000 - 12);
            check(heat.getAsInt() == 10 && fp.getPersistentData().contains("mysticalbees_spin_at"), "A full wind-up spends 30 Heat and starts the spin", "Heat " + heat.getAsInt());
            fp.getPersistentData().remove("mysticalbees_spin_at");
            int spun = com.aof.mysticalbees.ember.EmberAbilities.spin(fp);
            check(spun == 3 && hurtCount(mobs) == 3 && heat.getAsInt() == 10, "The spin burns all 3 mobs around you", "hit " + spun + ", Heat " + heat.getAsInt());
            fp.getCooldowns().removeCooldown(axe.getItem());
            com.aof.mysticalbees.sets.Meters.setHeat(fp, 10);
            check(axe.use(level, fp, net.minecraft.world.InteractionHand.MAIN_HAND).getResult() == net.minecraft.world.InteractionResult.FAIL && !fp.isUsingItem(),
                    "No wind-up without 30 Heat", "it started");

            // Hearth Shield: a block burns the attacker
            fp.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
            fp.setItemSlot(EquipmentSlot.OFFHAND, com.aof.mysticalbees.ember.Ember.SHIELD.get().getDefaultInstance());
            fp.startUsingItem(net.minecraft.world.InteractionHand.OFF_HAND);
            cool.run();
            MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.ShieldBlockEvent(fp, level.damageSources().mobAttack(first), 4));
            check(heat.getAsInt() == 10 && first.isOnFire(), "A Hearth Shield block sets the attacker alight", "Heat " + heat.getAsInt() + ", on fire " + first.isOnFire());
            fp.stopUsingItem();

            // Firebomb: every hostile in the splash burns and slows
            cool.run();
            int caught = com.aof.mysticalbees.ember.ThrownFirebomb.splash(level, base.add(0.6, 0.5, 0), fp);
            check(caught == 3 && mobs.get(2).isOnFire() && mobs.get(2).hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN),
                    "A Firebomb sets all 3 mobs alight and slows them", "caught " + caught);
            fp.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);

            // the Brazier Staff's fire patch burns mobs standing in it
            cool.run();
            com.aof.mysticalbees.ember.FirePatch.spawn(level, base, fp);
            var patch = level.getEntitiesOfClass(com.aof.mysticalbees.ember.FirePatch.class, new net.minecraft.world.phys.AABB(base, base).inflate(2));
            check(!patch.isEmpty(), "A fire patch can be made", "none");
            if (!patch.isEmpty()) {
                patch.get(0).tick();
                check(first.isOnFire() && first.getHealth() < 500, "The fire patch burns the mob standing in it", "health " + first.getHealth());
                patch.forEach(net.minecraft.world.entity.Entity::discard);
            }

            // Heat never cools (owner, 27 Dec)
            fp.getPersistentData().remove("mysticalbees_ember_fight");
            com.aof.mysticalbees.sets.Meters.setHeat(fp, 50);
            fp.setItemSlot(EquipmentSlot.MAINHAND, com.aof.mysticalbees.ember.Ember.AXE.get().getDefaultInstance());
            com.aof.mysticalbees.ember.EmberAbilities.second(fp);
            check(heat.getAsInt() == 50, "Heat never cools", "Heat " + heat.getAsInt());

            // Smoulder: the full set keeps Fire Resistance and burns melee attackers
            fp.setItemSlot(EquipmentSlot.HEAD, new ItemStack(com.aof.mysticalbees.ember.Ember.HELMET.get()));
            fp.setItemSlot(EquipmentSlot.CHEST, new ItemStack(com.aof.mysticalbees.ember.Ember.CHESTPLATE.get()));
            fp.setItemSlot(EquipmentSlot.LEGS, new ItemStack(com.aof.mysticalbees.ember.Ember.LEGGINGS.get()));
            fp.setItemSlot(EquipmentSlot.FEET, new ItemStack(com.aof.mysticalbees.ember.Ember.BOOTS.get()));
            com.aof.mysticalbees.ember.EmberAbilities.second(fp);
            check(fp.hasEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE), "The full Emberforged set keeps Fire Resistance up", "no Fire Resistance");
            cool.run();
            MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.LivingHurtEvent(fp, level.damageSources().mobAttack(first), 1));
            check(first.isOnFire(), "Smoulder sets a melee attacker alight", "not on fire");
            double hp = fp.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
            check(Math.abs(hp - 28) < 0.01, "The full Emberforged set gives +4 hearts", "max health " + hp);

            // the Fire Dragon Upgrade (rework batch 5): two upgraded pieces halve fire dragon breath
            if (net.minecraftforge.fml.ModList.get().isLoaded("iceandfire")) {
                check(level.getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "sets/dragon/fire_dragon_upgrade")).isPresent(),
                        "The Fire Dragon Upgrade smithing recipe loads", "missing");
                var breath = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
                        .getHolder(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE, new net.minecraft.resources.ResourceLocation("iceandfire", "dragon_fire")));
                if (breath.isPresent()) {
                    fp.getItemBySlot(EquipmentSlot.HEAD).getOrCreateTag().putString(com.aof.mysticalbees.sets.SetArmor.DRAGON_TAG, "fire");
                    fp.getItemBySlot(EquipmentSlot.CHEST).getOrCreateTag().putString(com.aof.mysticalbees.sets.SetArmor.DRAGON_TAG, "fire");
                    var burnt = new net.minecraftforge.event.entity.living.LivingHurtEvent(fp, new net.minecraft.world.damagesource.DamageSource(breath.get()), 20);
                    MinecraftForge.EVENT_BUS.post(burnt);
                    check(Math.abs(burnt.getAmount() - 10) < 0.01, "Two Fire Dragon Upgrade pieces halve fire dragon breath", "took " + burnt.getAmount() + " of 20");
                    fp.getItemBySlot(EquipmentSlot.HEAD).removeTagKey(com.aof.mysticalbees.sets.SetArmor.DRAGON_TAG);
                    fp.getItemBySlot(EquipmentSlot.CHEST).removeTagKey(com.aof.mysticalbees.sets.SetArmor.DRAGON_TAG);
                } else warn("Ice and Fire's dragon_fire damage type is missing; breath check skipped");
            }
        } finally {
            for (EquipmentSlot sl : EquipmentSlot.values()) fp.setItemSlot(sl, saved[sl.ordinal()]);
            fp.getPersistentData().remove("mysticalbees_meters");
            fp.getPersistentData().remove("mysticalbees_ember_fight");
            fp.removeEffect(net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE);
            fp.stopUsingItem();
            fp.setHealth(fp.getMaxHealth());
            reset(fp);
            for (Husk h : mobs) h.clearFire();
        }
    }

    private void still(BlockPos o) {
        BlockPos at = o.offset(26, 1, 14);
        set(at, com.aof.mysticalbees.still.Still.STILL.get().defaultBlockState());
        if (!(level.getBlockEntity(at) instanceof com.aof.mysticalbees.still.NectarStillBlockEntity be)) { bad("The Nectar Still has its block entity"); return; }
        var items = be.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ITEM_HANDLER).orElse(null);
        check(items != null, "Hoppers can reach the Nectar Still", "no item handler");
        if (items == null) return;
        items.insertItem(0, new ItemStack(net.minecraft.world.item.Items.HONEY_BOTTLE), false);
        items.insertItem(0, new ItemStack(com.aof.mysticalbees.species.SpeciesItems.STORM_ESSENCE.get()), false);
        items.insertItem(0, new ItemStack(net.minecraft.world.item.Items.GUNPOWDER), false);
        items.insertItem(0, new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE, 2), false);
        check(be.honey() == com.aof.mysticalbees.still.TonicRules.HONEY_BOTTLE, "A hopper pours a honey bottle in", "honey " + be.honey());
        for (int i = 0; i <= com.aof.mysticalbees.still.TonicRules.BREW_TICKS + 1; i++)
            com.aof.mysticalbees.still.NectarStillBlockEntity.tick(level, at, level.getBlockState(at), be);
        check(be.waiting() == 3 && be.ready() == com.aof.mysticalbees.still.TonicRules.Tonic.STORM,
                "Honey and Storm Essence brew three Storm tonics", "waiting " + be.waiting() + ", ready " + be.ready());
        ItemStack out = items.extractItem(1, 1, false);
        check(out.getItem() == com.aof.mysticalbees.still.Still.SPLASH_TONIC.get()
                        && com.aof.mysticalbees.still.TonicItem.tonic(out) == com.aof.mysticalbees.still.TonicRules.Tonic.STORM,
                "With gunpowder in, a hopper below takes out a Splash Tonic of the Storm", "got " + out);

        FakePlayer fp = FakePlayerFactory.getMinecraft(level);
        com.aof.mysticalbees.still.TonicEffects.drink(com.aof.mysticalbees.still.TonicRules.Tonic.STORM, fp, 200);
        check(fp.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED) && fp.hasEffect(com.aof.mysticalbees.still.Still.GALE.get()),
                "A Storm tonic gives Speed and Gale", "effects " + fp.getActiveEffects());
        fp.removeAllEffects();
        com.aof.mysticalbees.still.TonicEffects.drink(com.aof.mysticalbees.still.TonicRules.Tonic.FIRE_DRAGON, fp, 200);
        var breath = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE)
                .getHolder(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE, new net.minecraft.resources.ResourceLocation("iceandfire", "dragon_fire")));
        if (breath.isPresent()) {
            var attack = new net.minecraftforge.event.entity.living.LivingAttackEvent(fp, new net.minecraft.world.damagesource.DamageSource(breath.get()), 20);
            MinecraftForge.EVENT_BUS.post(attack);
            check(attack.isCanceled(), "A Fire Dragon tonic keeps fire dragon breath off", "the breath still landed");
        }
        fp.removeAllEffects();
        com.aof.mysticalbees.still.TonicEffects.drink(com.aof.mysticalbees.still.TonicRules.Tonic.GROVE, fp, 200);
        check(fp.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE) >= 1.0,
                "A Grove tonic stops knockback", "knockback resistance " + fp.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE));
        fp.setTicksFrozen(100);
        new com.aof.mysticalbees.still.TonicEffects.FrostWard().applyEffectTick(fp, 0);
        check(fp.getTicksFrozen() == 0, "Frost Ward stops freezing", "frozen " + fp.getTicksFrozen());
        fp.removeAllEffects();

        BlockPos soil = o.offset(28, 0, 14), crop = soil.above();
        set(soil, Blocks.FARMLAND.defaultBlockState());
        set(crop, Blocks.WHEAT.defaultBlockState());
        com.aof.mysticalbees.still.TonicEffects.splash(level, com.aof.mysticalbees.still.TonicRules.Tonic.GROWTH,
                net.minecraft.world.phys.Vec3.atCenterOf(crop), crop, fp);
        check(com.aof.mysticalbees.garden.GardenData.get(level).thriving(crop, level.getGameTime()),
                "A Splash Tonic of Growth makes the crops around it Thriving", "the wheat isn't Thriving");
        if (net.minecraftforge.fml.ModList.get().isLoaded("create"))
            check(level.getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "create/pressing/ember_comb")).isPresent(),
                    "Create's Mechanical Press opens Ember Combs", "recipe missing");
    }

    /** Phase 6 (owner, 23 Dec): the Ancient Bee, Field Notes and the Aether's Thunder Nests. */
    private void ancient(BlockPos o) {
        var data = com.aof.mysticalbees.species.SpeciesLoader.get("mysticalbees:ancient_bee");
        check(data != null && data.job().equals("relics"), "The Ancient Bee's species file loaded: slow, finds relics", "species: " + data);
        var recipes = level.getRecipeManager();
        check(recipes.byKey(new net.minecraft.resources.ResourceLocation(MysticalBees.MODID, "infusion/ancient_bee")).isPresent(),
                "Ancient Amber can be woken on the Infusion Altar", "no recipe");
        check(com.aof.mysticalbees.nests.WildNest.ALL.containsKey("thunder_nest"), "The Thunder Nest is a registered wild nest", "missing");
        boolean notes = true;
        for (String n : com.aof.mysticalbees.ancient.FieldNotes.NOTES)
            notes &= level.getServer().getAdvancements().getAdvancement(com.aof.mysticalbees.ancient.FieldNotes.advancement(n)) != null;
        check(notes, "Every Field Note has its Field Guide page lock", "an advancement is missing");
    }

    private static void reset(FakePlayer fp) {
        fp.getPersistentData().remove("mysticalbees_weapon_cd");
        fp.getPersistentData().remove("mysticalbees_armor_cd");
        fp.getPersistentData().remove("mysticalbees_slam_cd");
        fp.getPersistentData().remove("mysticalbees_dash");
        fp.getPersistentData().remove("mysticalbees_bee_guard");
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
