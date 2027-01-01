package com.aof.industry.tests;

import com.aof.industry.Registry;
import com.aof.industry.ServerConfig;
import com.aof.industry.ore.CrusherBlockEntity;
import com.aof.industry.ore.OreMachineBlockEntity;
import com.aof.industry.ore.SifterBlockEntity;
import com.aof.industry.ore.SiftingRecipe;
import com.aof.industry.ore.SiftingTableBlockEntity;
import com.aof.industry.pipe.ItemPipeBlockEntity;
import com.aof.industry.pipe.SideMode;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Chapter 6: the Crusher, the Sifting Table and the Sifter. */
public class OreTests {
    private static final BlockPos AT = new BlockPos(3, 2, 3);
    private static void is(boolean ok, String what) { if (!ok) throw new GameTestAssertException(what); }
    private static int dropped(GameTestHelper h, Item i) {
        int n = 0;
        for (ItemEntity e : h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(AT)).inflate(5))) if (e.getItem().is(i)) n += e.getItem().getCount();
        return n;
    }
    /** In the machine, or popped out of it. */
    private static int got(GameTestHelper h, net.minecraft.world.Container m, Item i) { return m.countItem(i) + dropped(h, i); }
    private static CrusherBlockEntity crusher(GameTestHelper h, ItemStack in, boolean coal) {
        h.setBlock(AT, Registry.CRUSHER.get()); var c = (CrusherBlockEntity) h.getBlockEntity(AT);
        c.setItem(0, in); if (coal) generator(h, AT.west()); return c;
    }
    /** An Ember Generator with coal at {@code at}: it heats the machines touching it. */
    static void generator(GameTestHelper h, BlockPos at) {
        h.setBlock(at, Registry.EMBER_BOILER.get()); ((Container) h.getBlockEntity(at)).setItem(com.aof.industry.heat.EmberBoilerBlockEntity.FUEL, new ItemStack(Items.COAL, 8));
        // turning machines take no heat (the full pass): what stands beside it is turned instead, as a Flywheel would
        h.onEachTick(() -> { for (var d : net.minecraft.core.Direction.values()) if (h.getBlockEntity(at.relative(d)) instanceof com.aof.industry.machine.MachineBlockEntity m && m.acceptsRotation()) m.turn(d.getOpposite(), 3, 1); });
    }

    /** Walkthrough, 23 Dec: one Crushed Ore a raw ore, and a 35% chance of a second. */
    @InGame(ticks = 400)
    public static void crusherCrushesIronWithABonus(GameTestHelper h) {
        var c = crusher(h, new ItemStack(Items.RAW_IRON, 3), true);
        h.runAfterDelay(90, () -> is(got(h, c, Registry.CRUSHED_IRON.get()) == 0, "too fast"));
        h.runAfterDelay(330, () -> { int n = got(h, c, Registry.CRUSHED_IRON.get()); is(n >= 3 && n <= 6, "3 to 6 crushed iron, got " + n); is(c.getItem(0).isEmpty(), "raw iron left"); h.succeed(); });
    }
    @InGame(ticks = 100)
    public static void theBonusComesAboutOneTimeInThree(GameTestHelper h) {
        var c = crusher(h, ItemStack.EMPTY, false); int extra = 0;
        for (int i = 0; i < 1000; i++) { c.setItem(0, new ItemStack(Items.RAW_COPPER)); extra += c.crushOnce().getCount() - 1; }
        is(extra > 290 && extra < 410, "about 350 of 1000 should give a second: " + extra); h.succeed();
    }

    @InGame(ticks = 300)
    public static void crusherTurnsEmberstoneIntoTwoDust(GameTestHelper h) {
        var c = crusher(h, new ItemStack(Registry.RAW_EMBERSTONE.get()), true);
        h.runAfterDelay(130, () -> { is(got(h, c, Registry.EMBER_DUST.get()) == 2, "got " + c.getItem(OreMachineBlockEntity.OUT)); h.succeed(); });
    }

    /** Owner, 20 Dec: no dead ends. The Crusher grinds everyday things too, for more than the vanilla way gives. */
    @InGame(ticks = 300)
    public static void crusherGrindsMoreThanOre(GameTestHelper h) {
        var c = crusher(h, new ItemStack(Items.BONE, 2), true);
        for (var i : new Item[]{Items.COBBLESTONE, Items.GRAVEL, Items.BLAZE_ROD, Items.POPPY, Items.WHEAT})
            is(c.goesWithInputs(new ItemStack(i)), i + " should go into the Crusher");
        is(!c.goesWithInputs(new ItemStack(Items.DIRT)), "dirt has no grinding");
        h.runAfterDelay(160, () -> { is(got(h, c, Items.BONE_MEAL) == 10, "2 bones should make 10 bone meal, got " + got(h, c, Items.BONE_MEAL)); h.succeed(); });
    }

    @InGame(ticks = 400)
    public static void crankTurnsTheCrusherWithNoFuel(GameTestHelper h) {
        var c = crusher(h, new ItemStack(Items.RAW_GOLD), false);
        h.runAfterDelay(50, () -> { is(got(h, c, Registry.CRUSHED_GOLD.get()) == 0 && !c.isBurning(), "it ran on nothing"); is(c.turn(Direction.EAST, 200), "it should take turning"); });
        h.runAfterDelay(210, () -> { is(got(h, c, Registry.CRUSHED_GOLD.get()) >= 1, "turning should crush it (a second crushed ore 35% of the time): "); is(!c.isBurning(), "no fire needed"); h.succeed(); });
    }

    @InGame(ticks = 700)
    public static void sifterGivesTheOreBackAndThreeNuggets(GameTestHelper h) {
        h.setBlock(AT, Registry.SIFTER.get()); var s = (SifterBlockEntity) h.getBlockEntity(AT);
        s.setItem(0, new ItemStack(Registry.CRUSHED_IRON.get(), 2)); generator(h, AT.west());
        is(s.acceptsRotation(), "walkthrough, 23 Dec: a Water Wheel can run any machine");
        h.runAfterDelay(120, () -> { int n = got(h, s, Items.IRON_NUGGET); is(got(h, s, Registry.SIFTED_IRON.get()) == 2 && n >= 6 && n <= 8, "got " + s.getItem(2) + " and " + s.getItem(3)); h.succeed(); });
    }

    @InGame(ticks = 400)
    public static void aFullTrayStopsTheSifter(GameTestHelper h) {
        h.setBlock(AT, Registry.SIFTER.get()); var s = (SifterBlockEntity) h.getBlockEntity(AT);
        h.setBlock(AT.below(), Blocks.CHEST); var full = (net.minecraft.world.Container) h.getBlockEntity(AT.below()); for (int i = 0; i < 27; i++) full.setItem(i, new ItemStack(Blocks.DIRT, 64));     // a full chest below: what's made waits for it
        s.setItem(0, new ItemStack(Registry.CRUSHED_MOONSILVER.get())); generator(h, AT.west()); s.setItem(3, new ItemStack(Registry.MOONSILVER_NUGGET.get(), 62));
        h.runAfterDelay(230, () -> { is(got(h, s, Registry.SIFTED_MOONSILVER.get()) == 0 && !s.isHeated(), "no room for 3 more nuggets: it should wait, unheated"); s.setItem(3, ItemStack.EMPTY); });
        h.runAfterDelay(390, () -> { is(got(h, s, Registry.SIFTED_MOONSILVER.get()) == 1, "with room it should sift"); h.succeed(); });
    }

    /** Nothing may go round twice, or ore would be endless. */
    @InGame(ticks = 100)
    public static void siftedOreCannotBeSiftedOrCrushedAgain(GameTestHelper h) {
        var c = crusher(h, ItemStack.EMPTY, false);
        for (var r : new Item[]{Registry.SIFTED_IRON.get(), Registry.SIFTED_GOLD.get(), Registry.SIFTED_COPPER.get(), Registry.SIFTED_MOONSILVER.get()}) {
            is(SiftingRecipe.find(h.getLevel(), new ItemStack(r)) == null, r + " can be sifted again"); is(!c.goesWithInputs(new ItemStack(r)), r + " can be crushed again");
        }
        for (var r : new Item[]{Registry.CRUSHED_IRON.get(), Registry.CRUSHED_GOLD.get(), Registry.CRUSHED_COPPER.get(), Registry.CRUSHED_MOONSILVER.get()}) {
            var s = SiftingRecipe.find(h.getLevel(), new ItemStack(r)); is(s != null, r + " can't be sifted"); is(!c.goesWithInputs(new ItemStack(r)), r + " can be crushed again");
            is(!s.nugget().isEmpty(), r + " has no nugget (Create is installed here)");
            for (ItemStack k : new ItemStack[]{new ItemStack(r), s.result()})
                is(h.getLevel().getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SimpleContainer(k), h.getLevel()).map(x -> x.getResultItem(h.getLevel().registryAccess()).getCount() == 1).orElse(false), k + " should smelt into 1 ingot");
        }
        var bare = new SiftingRecipe(new ResourceLocation("t:t"), Ingredient.EMPTY, new ItemStack(Registry.SIFTED_COPPER.get()), Ingredient.EMPTY).sift(900, 6, h.getLevel().random);
        is(bare[1].isEmpty() && bare[0].getCount() > 1400 && bare[0].getCount() < 1600, "with no nugget, about two in three should give a second: " + bare[0].getCount());
        h.succeed();
    }

    private static Player player(GameTestHelper h, ItemStack held) {
        for (int z = 0; z < 3; z++) h.setBlock(new BlockPos(3, 1, z), Blocks.STONE);
        Player p = h.makeMockPlayer(); Vec3 t = Vec3.atBottomCenterOf(h.absolutePos(AT));
        p.setPos(t.x, t.y, t.z - 1.6); p.lookAt(EntityAnchorArgument.Anchor.EYES, t.add(0, 0.75, 0)); p.setItemInHand(InteractionHand.MAIN_HAND, held); p.xRotO = p.getXRot(); p.yRotO = p.getYRot(); p.yHeadRotO = p.yHeadRot;
        return p;
    }

    /** A real brush, held down over the table, as a player would. */
    @InGame(ticks = 300)
    public static void brushingTheTable(GameTestHelper h) {
        h.setBlock(AT, Registry.SIFTING_TABLE.get()); var t = (SiftingTableBlockEntity) h.getBlockEntity(AT);
        Player p = player(h, new ItemStack(Registry.CRUSHED_GOLD.get(), 10)); h.useBlock(AT, p);
        is(t.ore().getCount() == 8 && p.getMainHandItem().getCount() == 2, "8 should go on the table: " + t.ore() + ", " + p.getMainHandItem());
        ItemStack brush = new ItemStack(Items.BRUSH); p.setItemInHand(InteractionHand.MAIN_HAND, brush); h.useBlock(AT, p);
        is(p.isUsingItem(), "the brush should start brushing"); is(t.ore().getCount() == 8, "the brush took the ore");
        int[] seen = {0};
        for (int i = 1; i <= 120; i++) h.runAfterDelay(i, () -> { if (p.isUsingItem()) p.tick(); seen[0] |= 1 << t.stage(); });
        h.runAfterDelay(60, () -> is(!t.ore().isEmpty(), "cleared too soon"));
        h.runAfterDelay(125, () -> {
            is(t.ore().isEmpty() && t.stage() == 0, "it should be clear: " + t.ore() + " stage " + t.stage()); is(seen[0] == 15, "all four looks should show: " + Integer.toBinaryString(seen[0]));
            int ore = dropped(h, Registry.SIFTED_GOLD.get()) + p.getInventory().countItem(Registry.SIFTED_GOLD.get()), n = dropped(h, Items.GOLD_NUGGET) + p.getInventory().countItem(Items.GOLD_NUGGET);       // the player picks up what hops over
            is(ore == 8 && n >= 32 && n <= 40, "4 nuggets an ore (a find may add one): got " + ore + " and " + n);
            is(brush.getDamageValue() == 1, "brush wear " + brush.getDamageValue()); p.discard(); h.succeed();
        });
    }

    @InGame(ticks = 100)
    public static void theTableGivesOreBack(GameTestHelper h) {
        h.setBlock(AT, Registry.SIFTING_TABLE.get()); var t = (SiftingTableBlockEntity) h.getBlockEntity(AT);
        Player p = player(h, new ItemStack(Registry.CRUSHED_IRON.get(), 5)); h.useBlock(AT, p); is(p.getMainHandItem().isEmpty() && t.ore().getCount() == 5, "laid " + t.ore());
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Registry.CRUSHED_GOLD.get())); h.useBlock(AT, p); is(t.ore().getCount() == 5, "two ores mixed");
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIRT)); is(!t.accepts(p.getMainHandItem()), "it takes dirt");
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); h.useBlock(AT, p); is(t.ore().isEmpty() && p.getInventory().countItem(Registry.CRUSHED_IRON.get()) == 5, "an empty hand should take it back");
        t.lay(new ItemStack(Registry.CRUSHED_IRON.get(), 4), false); var d = new SiftingTableBlockEntity(h.absolutePos(AT), h.getBlockState(AT)); d.load(t.saveWithoutMetadata()); is(d.ore().getCount() == 4 && d.nugget().is(Items.IRON_NUGGET), "not saved");
        h.setBlock(AT, Blocks.AIR); is(dropped(h, Registry.CRUSHED_IRON.get()) == 4, "breaking it should drop the ore"); p.discard(); h.succeed();
    }

    @InGame(ticks = 100, batch = "config_sift")   // changes a server setting: alone, so another test's setting change can't reload it mid-run
    public static void brushingTurnsUpFinds(GameTestHelper h) {
        h.setBlock(AT, Registry.SIFTING_TABLE.get()); var t = (SiftingTableBlockEntity) h.getBlockEntity(AT); Player p = player(h, ItemStack.EMPTY);
        var seen = new StringBuilder(); double was = ServerConfig.SIFT_FINDS.get(); ServerConfig.SIFT_FINDS.set(1.0);
        try { t.lay(new ItemStack(Registry.CRUSHED_IRON.get(), 8), false); ItemStack b = new ItemStack(Items.BRUSH); for (int i = 0; i < 8; i++) { ServerConfig.SIFT_FINDS.set(1.0); t.stroke(p, b);   /* set again each stroke: Forge reloads the file on its own thread after a save */ seen.append(ServerConfig.SIFT_FINDS.get()).append(" "); } } finally { ServerConfig.SIFT_FINDS.set(was); }
        int finds = -32; for (ItemEntity e : h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(AT)).inflate(3))) if (!e.getItem().is(Registry.SIFTED_IRON.get())) finds += e.getItem().getCount();   // all but the 32 nuggets
        is(finds == 8, "a find for every ore at 100%: " + finds + "; chance seen " + seen + "; around " + h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(h.absolutePos(AT)).inflate(3)).stream().map(x -> x.getItem().toString()).toList()); p.discard(); h.succeed();
    }

    /** Raw ore in a barrel, crusher, pipe, sifter: nuggets at the end with nobody touching it. */
    @InGame(ticks = 900)
    public static void aLineRunsByItself(GameTestHelper h) {
        var c = crusher(h, new ItemStack(Items.RAW_COPPER, 2), true); BlockPos below = AT.below();
        h.setBlock(below, Registry.ITEM_PIPE.get()); h.setBlock(below.east(), Registry.ITEM_PIPE.get()); h.setBlock(below.east().above(), Registry.ITEM_PIPE.get()); h.setBlock(AT.east(2), Registry.SIFTER.get());
        ((ItemPipeBlockEntity) h.getBlockEntity(below)).setMode(Direction.UP, SideMode.OUTPUT);
        var s = (SifterBlockEntity) h.getBlockEntity(AT.east(2)); generator(h, AT.east(3));
        h.runAfterDelay(800, () -> { is(got(h, s, Registry.SIFTED_COPPER.get()) >= 2, "sifted " + s.getItem(2) + ", crusher " + c.getItem(0) + c.getItem(2) + ", sifter in " + s.getItem(0)); h.succeed(); });
    }
}
